package com.salts_inventory_update.controlify.input;

import dev.isxander.controlify.api.ControlifyApi;
import com.salts_inventory_update.controlify.WorkspacePlatform;
import com.salts_inventory_update.controlify.RadialInventoryScreen;
import com.salts_inventory_update.controlify.WorkspaceActionGuide;
import com.salts_inventory_update.controlify.WorkspaceControlifyEntrypoint;
import dev.isxander.controlify.api.ControlifyEvents;
import dev.isxander.controlify.api.action.Action;
import dev.isxander.controlify.api.controller.Controller;
import dev.isxander.controlify.api.controllermanager.ControllerEvents;
import dev.isxander.controlify.api.screenop.ScreenBehaviour;
import dev.isxander.controlify.api.screenop.ScreenContext;
import dev.isxander.controlify.api.screenop.SnapPoint;
import dev.isxander.controlify.api.screenop.VirtualMouseMode;
import dev.isxander.controlify.impl.action.ControlifyActions;
import dev.isxander.controlify.impl.input.mapping.GamepadInputs;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import com.salts_inventory_update.controlify.model.RadialStickDirection;
import com.salts_inventory_update.controlify.WorkspaceUiSounds;
import com.salts_inventory_update.controlify.WorkspaceSearchKeyboard;

import java.util.Objects;

/** Routes the configured Controlify bindings to the active workspace. */
public final class ControlifyInputBridge {
    private static ControllerWorkspaceActions actions;
    private static WorkspaceInputRouter router;
    private static final com.salts_inventory_update.controlify.model.TriggerToggle windowTrigger = new com.salts_inventory_update.controlify.model.TriggerToggle();
    private static final com.salts_inventory_update.controlify.model.TriggerToggle recipeTrigger = new com.salts_inventory_update.controlify.model.TriggerToggle();

    private ControlifyInputBridge() {
    }

    public static <M extends AbstractContainerMenu, T extends AbstractContainerScreen<M> & WorkspaceContainerScreen> void initialize(
            ControllerWorkspaceActions workspace, Class<T> screenClass) {
        if (actions != null) {
            throw new IllegalStateException("Controlify companion inputs already initialized");
        }
        actions = Objects.requireNonNull(workspace, "workspace");
        router = new WorkspaceInputRouter(workspace);
        ControllerEvents.CURRENT_CONTROLLER_CHANGED.subscribeForever(event -> {
            reset();
            WorkspaceInputState.attach(event.controller());
        });
        ControllerEvents.CONTROLLER_DISCONNECTED.subscribeForever(event -> {
            if (router.ownsController(event.controller().uid())) reset();
            WorkspaceInputState.attach(ControlifyApi.get().getCurrentController().orElse(null));
        });
        ControlifyEvents.INPUT_MODE_CHANGED.subscribeForever(event -> {
            if (!event.mode().isController()) reset();
        });
        WorkspaceInputState.attach(ControlifyApi.get().getCurrentController().orElse(null));
    }

    public static ScreenBehaviour behaviour(ScreenContext<?> context) {
        var screen = (RadialInventoryScreen) context.screen();
        context.virtualMouse().setMode(VirtualMouseMode.CURSOR_SCROLL);
        return new ScreenBehaviour() {
            @Override public void collectSnapPoints(java.util.function.Consumer<SnapPoint> points, Runnable next) {
                screen.collectWorkspaceSnapPoints(points);
            }

            @Override public void handleNavigation(Controller controller, Runnable next) {
                if (!suppressVirtualMouseRendering()) next.run();
            }

            @Override public void handleInteraction(Controller controller, Runnable next) {
                // The vanilla container behaviour uses the player's menu slot indices.
                // SIU owns the hovered slot, which may belong to a different menu.
                WorkspaceInputState.attach(controller);
                try {
                    if (ControlifyInputBridge.update(controller) || WorkspacePlatform.screen() != screen || closeOwnsButtons(controller)) return;
                    var guide = screen.controllerGuideState();
                    if (guide != null && guide.creativeCatalogItem()) return;
                    var slot = screen.controllerHoveredSlot();
                    if (slot == null) context.virtualMouse().emulateClicks(controller);
                    else if (ControlifyActions.INV_SELECT.on(controller).pulse().consumeAllPulses())
                        screen.controllerClickSlot(slot, slot.index, 0, ContainerInput.PICKUP);
                    else if (slot.hasItem() && ControlifyActions.INV_QUICK_MOVE.on(controller).pulse().consumeAllPulses())
                        screen.controllerClickSlot(slot, slot.index, 0, ContainerInput.QUICK_MOVE);
                    else if (ControlifyActions.INV_TAKE_HALF.on(controller).pulse().consumeAllPulses())
                        screen.controllerClickSlot(slot, slot.index, 1, ContainerInput.PICKUP);
                    else if (ControlifyActions.INV_SWAP_OFFHAND.on(controller).pulse().consumeAllPulses())
                        screen.controllerClickSlot(slot, slot.index, 40, ContainerInput.SWAP);
                    if (ControlifyActions.DROP_INVENTORY.on(controller).pulse().consumeAllPulses())
                        screen.controllerClickSlot(null, -999, 0, ContainerInput.PICKUP);
                } finally {
                    WorkspaceInputState.advance();
                    if (WorkspacePlatform.screen() == screen) WorkspaceActionGuide.update(screen, controller);
                }
            }
        };
    }

    public static void hoveredSlotChanged(AbstractContainerScreen<?> screen, Slot current, Slot previous) {
        if (current != previous && current != null && usingController())
            WorkspaceUiSounds.play(WorkspaceUiSounds.Action.HOVER);
    }

    public static boolean usingController() {
        return ControlifyApi.get().currentInputMode().isController()
                && ControlifyApi.get().getCurrentController().isPresent();
    }

    static boolean update(Controller controller) {
        var current = WorkspaceInputState.current;
        var previous = WorkspaceInputState.previous;
        float threshold = WorkspacePlatform.threshold(controller);
        Action close = ControlifyActions.GUI_BACK.on(controller);
        Action recipe = WorkspaceControlifyEntrypoint.recipeWheel.on(controller);
        boolean leftTriggerHeld = current.getAxisState(GamepadInputs.LEFT_TRIGGER_AXIS) > threshold;
        boolean closeHeld = current.down(close, threshold);
        boolean recipePressed = current.down(recipe, threshold);
        if (router.attachController(controller.uid(), leftTriggerHeld, closeHeld)) {
            // A device switch need not generate a disconnect. Consume this sample before
            // either SIU or the native processor can interpret existing buttons as edges.
            WorkspaceUiSounds.reset();
            windowTrigger.cancel(leftTriggerHeld);
            recipeTrigger.cancel(recipePressed);
            return true;
        }
        if (WorkspaceSearchKeyboard.suppressWorkspaceInput(current, threshold)) {
            cancelWheelToggles();
            return true;
        }
        Action inventory = ControlifyActions.INVENTORY.on(controller);
        var nativeScreen = WorkspacePlatform.screen();
        var workspaceScreen = nativeScreen instanceof WorkspaceContainerScreen screen ? screen : null;
        boolean contextual = workspaceScreen != null && workspaceScreen.contextualRadialActive();
        router.observeOpeningTrigger(leftTriggerHeld);
        boolean openingRecipeBlocked = router.awaitingOpeningTriggerRelease()
                && WorkspaceInputState.uses(recipe, GamepadInputs.LEFT_TRIGGER_AXIS);
        boolean recipeAllowed = !openingRecipeBlocked && workspaceScreen != null
                && (contextual || recipePressed && !actions.radialActive() && workspaceScreen.controllerCanOpenContextual());
        boolean recipeHeld = recipeTrigger.update(recipePressed, actions.toggleRecipeWheel(), recipeAllowed);
        boolean windowWheelHeld = windowTrigger.update(leftTriggerHeld, actions.toggleWindowWheel(),
                !recipeHeld && actions.workspaceActive() && !actions.tuckedAway() && !router.awaitingOpeningTriggerRelease());
        if (contextual && !recipeHeld) {
            // Hand the release sample back before workspace routing too, so fresh bumpers/LT
            // and native inventory actions all apply in SIDE mode immediately.
            workspaceScreen.controllerContextualInput(false, 0, 0, 0, 0,
                    false, false, false, false, false, false, false);
            contextual = false;
        }
        boolean recipeOwns = contextual || recipeHeld;
        Action select = ControlifyActions.INV_SELECT.on(controller);
        Action quickMove = ControlifyActions.INV_QUICK_MOVE.on(controller);
        boolean craftStackPressed = current.down(quickMove, threshold) && !previous.down(quickMove, threshold);
        boolean confirmPressed = current.down(select, threshold) && !previous.down(select, threshold);
        boolean closeOwns = closeHeld || previous.down(close, threshold);
        if (!closeOwns && !contextual && !actions.radialActive() && workspaceScreen != null) {
            Action search = WorkspaceControlifyEntrypoint.creativeSearch.on(controller);
            boolean openingSearchBlocked = router.awaitingOpeningTriggerRelease()
                && WorkspaceInputState.uses(search, GamepadInputs.LEFT_TRIGGER_AXIS);
            boolean searchPressed = !openingSearchBlocked && current.down(search, threshold)
                && !previous.down(search, threshold);
            if (searchPressed && workspaceScreen.controllerCreativeSearch(false)) return true;
            if (confirmPressed && workspaceScreen.controllerCreativeSearch(true)) return true;
        }
        boolean consumed = router.update(new ControllerInputFrame(
                !recipeOwns && windowWheelHeld,
                current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_RIGHT) - current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_LEFT),
                current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_DOWN) - current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_UP),
                !recipeOwns && WorkspacePlatform.justPressed(current, previous, GamepadInputs.LEFT_SHOULDER_BUTTON),
                !recipeOwns && WorkspacePlatform.justPressed(current, previous, GamepadInputs.RIGHT_SHOULDER_BUTTON),
                !contextual && confirmPressed,
                closeHeld,
                System.nanoTime() / 1_000_000L
        ), current.down(inventory, threshold),
                previous.down(inventory, threshold));
        if (consumed || workspaceScreen == null || WorkspacePlatform.screen() != nativeScreen) return consumed;
        // Independent axis deadzones distort angles and can make dense wheel sectors unreachable.
        // rawStateNow is already device-mapped; retain its angle with the configured processed magnitude.
        var raw = WorkspaceInputState.raw;
        var right = RadialStickDirection.from(
                raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_RIGHT) - raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_LEFT),
                raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_DOWN) - raw.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_UP),
                current.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_RIGHT) - current.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_LEFT),
                current.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_DOWN) - current.getAxisState(GamepadInputs.RIGHT_STICK_AXIS_UP));
        var left = RadialStickDirection.from(
                raw.getAxisState(GamepadInputs.LEFT_STICK_AXIS_RIGHT) - raw.getAxisState(GamepadInputs.LEFT_STICK_AXIS_LEFT),
                raw.getAxisState(GamepadInputs.LEFT_STICK_AXIS_DOWN) - raw.getAxisState(GamepadInputs.LEFT_STICK_AXIS_UP),
                current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_RIGHT) - current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_LEFT),
                current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_DOWN) - current.getAxisState(GamepadInputs.LEFT_STICK_AXIS_UP));
        if (workspaceScreen.controllerContextualInput(
                recipeHeld,
                right.x(), right.y(), left.x(), left.y(),
                WorkspacePlatform.justPressed(current, previous, GamepadInputs.DPAD_LEFT_BUTTON),
                WorkspacePlatform.justPressed(current, previous, GamepadInputs.DPAD_RIGHT_BUTTON),
                WorkspacePlatform.justPressed(current, previous, GamepadInputs.DPAD_UP_BUTTON), confirmPressed,
                current.isButtonDown(GamepadInputs.LEFT_SHOULDER_BUTTON),
                current.isButtonDown(GamepadInputs.RIGHT_SHOULDER_BUTTON), craftStackPressed)) return true;
        // Native Quick Move and cursor-drop can share Y and both run in one native sample.
        // A creative hotbar deletion must own that sample, preserving any carried stack.
        if (craftStackPressed && workspaceScreen.controllerCreativeDeleteHotbar()) return true;
        // Catalog actions use the same configured bindings as their native guide rows.
        // The full-stack action wins when both bindings share an input or fire together.
        if (current.down(inventory, threshold) && !previous.down(inventory, threshold)
                && workspaceScreen.controllerCreativeHotbar(true)) return true;
        return confirmPressed && workspaceScreen.controllerCreativeHotbar(false);
    }

    public static boolean awaitingOpeningTriggerRelease() {
        return router != null && router.awaitingOpeningTriggerRelease();
    }

    public static void workspaceOpened() {
        if (router == null) return;
        var controller = ControlifyApi.get().getCurrentController().orElse(null);
        cancelWheelToggles();
        WorkspaceInputState.attach(controller);
        if (controller == null) {
            router.controllerLost();
            return;
        }
        // The opening USE can arrive before this controller's first screen update.
        float threshold = WorkspacePlatform.threshold(controller);
        boolean leftTriggerHeld = WorkspaceInputState.current.getAxisState(GamepadInputs.LEFT_TRIGGER_AXIS) > threshold;
        boolean closeHeld = WorkspaceInputState.current.down(ControlifyActions.GUI_BACK.on(controller), threshold);
        if (!router.attachController(controller.uid(), leftTriggerHeld, closeHeld)) {
            router.workspaceOpened(leftTriggerHeld, closeHeld);
        }
    }

    static boolean radialActive() {
        return actions.radialActive();
    }

    /** Hides only the cursor image; its native state/position survives radial selection. */
    public static boolean suppressVirtualMouseRendering() {
        return actions != null && WorkspacePlatform.screen() instanceof WorkspaceContainerScreen screen
                && (actions.radialActive() || screen.contextualRadialActive());
    }

    static boolean closeOwnsButtons(Controller controller) {
        var close = ControlifyActions.GUI_BACK.on(controller);
        float threshold = WorkspacePlatform.threshold(controller);
        return WorkspaceInputState.current.down(close, threshold) || WorkspaceInputState.previous.down(close, threshold);
    }

    public static void restoreBeforeGameplayInput() {
        if (actions == null || !actions.tuckedAway() || WorkspacePlatform.screen() != null) return;
        var controller = ControlifyApi.get().getCurrentController().orElse(null);
        if (controller != null && ControlifyActions.INVENTORY.on(controller).pulse().consumeAllPulses())
            actions.restoreWorkspace();
    }

    public static void cancelWheelToggles() {
        // Require a neutral sample after screen/modal changes, even if the processor missed an input.
        windowTrigger.cancel(true);
        recipeTrigger.cancel(true);
    }

    public static void reset() {
        cancelWheelToggles();
        WorkspaceUiSounds.reset();
        if (router != null) router.controllerLost();
    }
}
