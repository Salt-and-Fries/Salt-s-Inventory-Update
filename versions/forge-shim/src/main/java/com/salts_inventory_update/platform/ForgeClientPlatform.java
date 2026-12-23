package com.salts_inventory_update.platform;

import com.mojang.blaze3d.platform.InputConstants;
import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.client.InventoryDesktopScreen;
import com.salts_inventory_update.client.WindowedInventoryClient;
import com.salts_inventory_update.debug.DesktopDebug;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.Input;
import net.minecraft.client.gui.screens.Screen;
import com.salts_inventory_update.platform.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import com.salts_inventory_update.platform.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import com.salts_inventory_update.platform.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.salts_inventory_update.platform.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

public final class ForgeClientPlatform {
    private static final int MOVEMENT_LOG_INTERVAL = 20;
    private static final java.util.Set<net.minecraft.resources.ResourceLocation> WINDOW_HOSTED_HUD = java.util.Set.of(
        VanillaGuiOverlay.HOTBAR.id(), VanillaGuiOverlay.PLAYER_HEALTH.id(), VanillaGuiOverlay.ARMOR_LEVEL.id(),
        VanillaGuiOverlay.FOOD_LEVEL.id(), VanillaGuiOverlay.AIR_LEVEL.id(), VanillaGuiOverlay.MOUNT_HEALTH.id(),
        VanillaGuiOverlay.JUMP_BAR.id(), VanillaGuiOverlay.EXPERIENCE_BAR.id(), VanillaGuiOverlay.ITEM_NAME.id()
    );

    private static boolean initialized;
    private static int movementInputEvents;
    private static int movementInputPatches;
    private static int movementInputSkips;
    private static String lastMovementInputSummary = "";
    private static String lastMovementInputSkipSummary = "";

    private ForgeClientPlatform() {
    }

    static void initialize(FMLJavaModLoadingContext context) {
        if (initialized) {
            DesktopDebug.log("Forge client platform already initialized");
            return;
        }
        initialized = true;
        InventoryEffects.visible = effect -> net.minecraftforge.client.extensions.common.IClientMobEffectExtensions
            .of(effect).isVisibleInInventory(effect);

        DesktopDebug.log("Forge client platform initializing");
        IEventBus modBus = context.getModEventBus();
        modBus.addListener(ForgeClientPlatform::onRegisterKeyMappings);
        modBus.addListener(ForgeClientPlatform::onClientSetup);
        modBus.addListener(ClientLifecycleEvents::onClientSetup);
        MinecraftForge.EVENT_BUS.addListener(ClientLifecycleEvents::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(ClientTickEvents::onClientTick);
        MinecraftForge.EVENT_BUS.addListener(ClientCommandRegistrationCallback.EVENT::onRegisterClientCommands);
        MinecraftForge.EVENT_BUS.addListener(ForgeClientPlatform::onMovementInputUpdate);
        MinecraftForge.EVENT_BUS.addListener(ForgeClientPlatform::onHudOverlay);
        registerConfigScreen(context);
        DesktopDebug.log("Forge client platform listeners registered");
    }

    private static void onHudOverlay(RenderGuiOverlayEvent.Pre event) {
        if (!WindowedInventoryClient.shouldHideHotbar()) {
            return;
        }
        // Forge renders these independently of the vanilla hotbar/decorations methods.
        if (WINDOW_HOSTED_HUD.contains(event.getOverlay().id())) {
            event.setCanceled(true);
        }
    }

    private static void registerConfigScreen(FMLJavaModLoadingContext context) {
        context.registerExtensionPoint(
            ConfigScreenHandler.ConfigScreenFactory.class,
            () -> new ConfigScreenHandler.ConfigScreenFactory(
                (minecraft, modsScreen) -> WindowedInventoryClient.createConfigScreen(modsScreen)
            )
        );
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        WindowedInventoryClient.registerKeyMappings();
        KeyBindingHelper.onRegisterKeyMappings(event);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        DesktopDebug.log("Forge client setup enqueue WindowedInventoryClient.initialize");
        event.enqueueWork(WindowedInventoryClient::initialize);
    }

    private static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        movementInputEvents++;
        syncDesktopMovementInput(Minecraft.getInstance(), event.getInput());
    }

    private static void syncDesktopMovementInput(Minecraft minecraft, Input movementInput) {
        if (!SaltsInventoryRuntime.isEnabled()) {
            traceMovementSkip("runtime-disabled", movementInput, null);
            return;
        }

        if (movementInput == null) {
            traceMovementSkip("null-input", null, null);
            return;
        }

        Screen screen = minecraft.screen;
        if (!(screen instanceof InventoryDesktopScreen desktop)) {
            traceMovementSkip("screen-not-desktop", movementInput, screen);
            return;
        }

        if (!desktop.hasWindows() && !desktop.isHotbarOnly()) {
            traceMovementSkip("desktop-inactive", movementInput, screen);
            return;
        }

        boolean enabled = !desktop.isTextInputActive();
        boolean allowShift = !desktop.hasWindows() || desktop.isCameraControlActive();
        WindowedInventoryClient.syncMovementKeys(minecraft, enabled, allowShift);
        applyMovementInput(minecraft, desktop, movementInput, enabled, allowShift);
    }

    private static void applyMovementInput(Minecraft minecraft, InventoryDesktopScreen desktop, Input movementInput, boolean enabled, boolean allowShift) {
        Options options = minecraft.options;
        boolean forward = isDown(minecraft, options.keyUp, enabled);
        boolean backward = isDown(minecraft, options.keyDown, enabled);
        boolean left = isDown(minecraft, options.keyLeft, enabled);
        boolean right = isDown(minecraft, options.keyRight, enabled);
        boolean jump = isDown(minecraft, options.keyJump, enabled);
        boolean shift = isDown(minecraft, options.keyShift, enabled && allowShift);
        boolean sprint = isDown(minecraft, options.keySprint, enabled);
        float forwardImpulse = forward == backward ? 0.0F : (forward ? 1.0F : -1.0F);
        float leftImpulse = left == right ? 0.0F : (left ? 1.0F : -1.0F);

        movementInput.up = forward;
        movementInput.down = backward;
        movementInput.left = left;
        movementInput.right = right;
        movementInput.jumping = jump;
        movementInput.shiftKeyDown = shift;
        movementInput.forwardImpulse = forwardImpulse;
        movementInput.leftImpulse = leftImpulse;
        logMovementPatch(desktop, movementInput, enabled, allowShift, forward, backward, left, right, jump, shift, sprint, leftImpulse, forwardImpulse);
    }

    private static boolean isDown(Minecraft minecraft, KeyMapping keyMapping, boolean enabled) {
        if (!enabled) {
            keyMapping.setDown(false);
            return false;
        }

        boolean down = keyMapping.isDown();
        try {
            InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(keyMapping);
            if (key.getType() == InputConstants.Type.KEYSYM && key.getValue() != InputConstants.UNKNOWN.getValue()) {
                down = GLFW.glfwGetKey(minecraft.getWindow().getWindow(), key.getValue()) != GLFW.GLFW_RELEASE;
            }
        } catch (RuntimeException ignored) {
            DesktopDebug.trace("Forge movement raw key lookup failed mapping={} reason={}", keyMapping.getName(), ignored.toString());
        }
        keyMapping.setDown(down);
        return down;
    }

    private static void logMovementPatch(
        InventoryDesktopScreen desktop,
        Input movementInput,
        boolean enabled,
        boolean allowShift,
        boolean forward,
        boolean backward,
        boolean left,
        boolean right,
        boolean jump,
        boolean shift,
        boolean sprint,
        float leftImpulse,
        float forwardImpulse
    ) {
        movementInputPatches++;
        if (!DesktopDebug.enabled()) {
            return;
        }

        String summary = "legacy"
            + "|enabled=" + enabled
            + "|allowShift=" + allowShift
            + "|forward=" + forward
            + "|backward=" + backward
            + "|left=" + left
            + "|right=" + right
            + "|jump=" + jump
            + "|shift=" + shift
            + "|sprint=" + sprint
            + "|windows=" + desktop.hasWindows()
            + "|hotbarOnly=" + desktop.isHotbarOnly()
            + "|textInput=" + desktop.isTextInputActive()
            + "|camera=" + desktop.isCameraControlActive();
        boolean changed = !summary.equals(lastMovementInputSummary);
        if (DesktopDebug.traceEnabled() || changed || movementInputPatches % MOVEMENT_LOG_INTERVAL == 1) {
            lastMovementInputSummary = summary;
            DesktopDebug.log(
                "Forge movement input apply event={} patch={} shape=legacy input={} windows={} hotbarOnly={} textInput={} camera={} enabled={} allowShift={} keys=[forward:{} backward:{} left:{} right:{} jump:{} shift:{} sprint:{}] impulses=[left:{} forward:{}]",
                movementInputEvents,
                movementInputPatches,
                className(movementInput),
                desktop.hasWindows(),
                desktop.isHotbarOnly(),
                desktop.isTextInputActive(),
                desktop.isCameraControlActive(),
                enabled,
                allowShift,
                forward,
                backward,
                left,
                right,
                jump,
                shift,
                sprint,
                leftImpulse,
                forwardImpulse
            );
        }
    }

    private static void traceMovementSkip(String reason, Object movementInput, Screen screen) {
        if (!DesktopDebug.traceEnabled()) {
            return;
        }

        movementInputSkips++;
        String summary = reason + "|input=" + className(movementInput) + "|screen=" + className(screen);
        boolean changed = !summary.equals(lastMovementInputSkipSummary);
        if (changed || movementInputSkips % MOVEMENT_LOG_INTERVAL == 1) {
            lastMovementInputSkipSummary = summary;
            DesktopDebug.trace(
                "Forge movement input skip event={} skip={} reason={} runtime={} input={} screen={}",
                movementInputEvents,
                movementInputSkips,
                reason,
                SaltsInventoryRuntime.isEnabled(),
                className(movementInput),
                className(screen)
            );
        }
    }

    private static String className(Object value) {
        return value == null ? "null" : value.getClass().getName();
    }
}
