package com.salts_inventory_update.client;

import com.mojang.blaze3d.platform.InputConstants;
import java.lang.reflect.Field;
import com.salts_inventory_update.internal.ResourceIds;
import com.salts_inventory_update.platform.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.salts_inventory_update.platform.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import com.salts_inventory_update.platform.fabric.api.client.command.v2.ClientCommandManager;
import com.salts_inventory_update.platform.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

import com.salts_inventory_update.SaltsInventoryUpdate;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.integration.DesktopClientEvents;
import com.salts_inventory_update.debug.DesktopDebug;
import com.salts_inventory_update.mixin.client.MouseHandlerAccessor;

public final class WindowedInventoryClient {
    private static final String KEY_CATEGORY = "key.categories.salts_inventory_update";
    private static KeyMapping characterWindowKey;
    private static KeyMapping jeiWindowKey;
    private static KeyMapping mouseFocusKey;
    private static final MovementControlState movementControl = new MovementControlState();
    private static boolean customMouseGrab;
    private static Field mouseGrabbedField;
    private static Field mouseXposField;
    private static Field mouseYposField;
    private static int pendingConfigScreenOpenTicks;
    private static int pendingInstructionsWindowOpenTicks;
    private static int pendingNativeInspectorTicks;

    private WindowedInventoryClient() {
    }

    public static void initialize() {
        DesktopDebug.log(
            "WindowedInventoryClient.initialize begin classLoader={} desktopDebug={} desktopTrace={}",
            WindowedInventoryClient.class.getClassLoader(),
            Boolean.getBoolean("salts_inventory_update.desktopDebug"),
            Boolean.getBoolean("salts_inventory_update.desktopTrace")
        );
        SaltsInventoryConfig.load();
        registerKeyMappings();

        com.salts_inventory_update.platform.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            DesktopClientResources.install(client);
            com.salts_inventory_update.integration.DesktopIntegrationBootstrap.load(
                com.salts_inventory_update.api.integration.DesktopIntegrationContext.Phase.COMMON);
            com.salts_inventory_update.integration.DesktopIntegrationBootstrap.load(
                com.salts_inventory_update.api.integration.DesktopIntegrationContext.Phase.CLIENT);
            com.salts_inventory_update.integration.DesktopClientEvents.STARTED.fireStartup(client);
        });
        InventoryDesktopScreen.registerInternalApiDefinitions();

        InventoryDesktopScreen.registerContainerScreens();
        DesktopContainerClient.initializeNetworking();
        registerClientCommands();
        initializeFunctionalTests();
        ClientTickEvents.START_CLIENT_TICK.register(WindowedInventoryClient::syncDesktopMovementKeys);
        ClientTickEvents.END_CLIENT_TICK.register(WindowedInventoryClient::onClientTick);
        ClientTickEvents.END_CLIENT_TICK.register(com.salts_inventory_update.integration.DesktopClientEvents.END_TICK::fire);
        DesktopDebug.log("WindowedInventoryClient.initialize complete");
    }

    /** Create bindings before the loader collects them for Minecraft Options. */
    public static void registerKeyMappings() {
        if (characterWindowKey != null) return;
        characterWindowKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.salts_inventory_update.character_window",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                KEY_CATEGORY
            )
        );
        jeiWindowKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.salts_inventory_update.jei_window",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_H,
                KEY_CATEGORY
            )
        );
        mouseFocusKey = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                "key.salts_inventory_update.mouse_focus",
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_LEFT_ALT,
                KEY_CATEGORY
            )
        );
    }

    public static KeyMapping characterWindowKey() {
        return characterWindowKey;
    }

    public static KeyMapping jeiWindowKey() {
        return jeiWindowKey;
    }

    public static KeyMapping mouseFocusKey() {
        return mouseFocusKey;
    }

    public static String inventoryKeyName() {
        return Minecraft.getInstance().options.keyInventory.getTranslatedKeyMessage().getString();
    }

    public static String mouseFocusKeyName() {
        return mouseFocusKey == null ? "Left Alt" : mouseFocusKey.getTranslatedKeyMessage().getString();
    }

    public static ResourceLocation id(String path) {
        return ResourceIds.of(SaltsInventoryUpdate.MOD_ID, path);
    }

    private static void registerClientCommands() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("saltsinventory")
                .then(ClientCommandManager.literal("config").executes(context -> {
                    scheduleConfigScreenOpen();
                    return 1;
                }))
                .then(ClientCommandManager.literal("help").executes(context -> {
                    scheduleInstructionsWindowOpen();
                    return 1;
                }))
                .then(ClientCommandManager.literal("nativeui")
                    .then(ClientCommandManager.literal("inspect").executes(context -> { pendingNativeInspectorTicks=2;return 1; }))
                    .then(ClientCommandManager.literal("reload").executes(context -> {
                        com.salts_inventory_update.client.automatic.NativeProfileFiles.reload();DesktopContainerClient.refreshNativeTemplates();
                        Minecraft.getInstance().player.displayClientMessage(net.minecraft.network.chat.Component.literal("Native UI profiles reloaded. Reopen the container to apply them."),false);return 1;
                    }))));
        });
    }

    public static void scheduleConfigScreenOpen() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> pendingConfigScreenOpenTicks = 2);
    }

    public static void scheduleInstructionsWindowOpen() {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.execute(() -> pendingInstructionsWindowOpenTicks = 2);
    }

    public static Screen createConfigScreen(Screen previousScreen) {
        SaltsInventoryConfig.reload();
        InventoryDesktopScreen.syncForcedContainerScreens();
        return new SaltsInventoryConfigScreen(previousScreen);
    }

    private static void initializeFunctionalTests() {
        if (!functionalTestsRequested()) {
            return;
        }

        try {
            Class.forName("com.salts_inventory_update.functionaltest.FunctionalTestHarness")
                .getMethod("tryInitialize")
                .invoke(null);
        } catch (ClassNotFoundException exception) {
            SaltsInventoryUpdate.LOGGER.warn("Functional tests requested, but test sources were not included. Re-run with -PincludeFunctionalTests=true.");
        } catch (ReflectiveOperationException exception) {
            SaltsInventoryUpdate.LOGGER.error("Functional test harness failed to initialize", exception);
        }
    }

    private static boolean functionalTestsRequested() {
        return Boolean.getBoolean("salts_inventory_update.functionalTests")
            || isTruthy(System.getenv("SIU_FUNCTIONAL_TESTS"));
    }

    private static boolean isTruthy(String value) {
        return value != null && (
            value.equalsIgnoreCase("true")
                || value.equalsIgnoreCase("1")
                || value.equalsIgnoreCase("yes")
                || value.equalsIgnoreCase("on")
        );
    }

    public static boolean isAltDown(Minecraft minecraft) {
        return InputConstants.isKeyDown(minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_LEFT_ALT)
            || InputConstants.isKeyDown(minecraft.getWindow().getWindow(), GLFW.GLFW_KEY_RIGHT_ALT);
    }

    static boolean reserved(Minecraft minecraft, int code, boolean mouse) {
        return DesktopClientEvents.hasFocusListeners() && minecraft.screen instanceof InventoryDesktopScreen desktop
            && DesktopClientEvents.reserveMouseFocus(code, mouse, desktop.mouseFocusItem());
    }

    private static boolean focusKeyDown(Minecraft minecraft, int code) {
        return InputConstants.isKeyDown(minecraft.getWindow().getWindow(), code) && !reserved(minecraft, code, false);
    }

    public static boolean isMouseFocusKeyDown(Minecraft minecraft) {
        if (mouseFocusKey == null) {
            return false;
        }
        if (!KeyBindingHelper.isKeyModifierActive(mouseFocusKey)) {
            return false;
        }
        if (mouseFocusKey.isDefault()) {
            return focusKeyDown(minecraft, GLFW.GLFW_KEY_LEFT_ALT) || focusKeyDown(minecraft, GLFW.GLFW_KEY_RIGHT_ALT);
        }
        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(mouseFocusKey);
        if (key.getValue() == InputConstants.UNKNOWN.getValue()) {
            return false;
        }
        if (key.getType() == InputConstants.Type.KEYSYM) {
            return focusKeyDown(minecraft, key.getValue());
        }
        if (key.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(minecraft.getWindow().getWindow(), key.getValue()) == GLFW.GLFW_PRESS
                && !reserved(minecraft, key.getValue(), true);
        }
        return false;
    }

    public static void resetMovementControl() {
        movementControl.reset();
    }

    private static boolean canControlWindows(Minecraft minecraft) {
        var host = DesktopClientApi.workspaceHost();
        return SaltsInventoryRuntime.isEnabled() && minecraft.player != null && minecraft.level != null
            && minecraft.isWindowActive() && (host == null || !host.enabled())
            && minecraft.screen instanceof InventoryDesktopScreen desktop
            && desktop.hasWindows() && !desktop.isTextInputActive();
    }

    public static void handleMovementKeyAction(Minecraft minecraft, int action, int key, int scancode) {
        if (action == GLFW.GLFW_PRESS && DesktopClientEvents.hasHotbarChords()
                && minecraft.screen instanceof InventoryDesktopScreen desktop
                && desktop.canCloseHotbarOnly() && minecraft.isWindowActive() && isMouseFocusKeyDown(minecraft)
                && DesktopClientEvents.yieldHotbar(InputConstants.getKey(key, scancode), desktop::modifierHeld)) {
            desktop.onClose();
            return; // Leave the physical event to the world's original key handler.
        }
        if (mouseFocusKey == null || action != GLFW.GLFW_PRESS || !canControlWindows(minecraft)
            || !KeyBindingHelper.isKeyModifierActive(mouseFocusKey)) return;
        if (mouseFocusKey.matches(key, scancode) || mouseFocusKey.isDefault() && (key == GLFW.GLFW_KEY_LEFT_ALT || key == GLFW.GLFW_KEY_RIGHT_ALT)) {
            if (reserved(minecraft, key, false)) return;
            movementControl.press(SaltsInventoryConfig.get().toggleMovementControl);
        }
    }

    public static boolean handleMovementMouseAction(Minecraft minecraft, int button, int action) {
        if (mouseFocusKey == null || !canControlWindows(minecraft)
            || !KeyBindingHelper.isKeyModifierActive(mouseFocusKey)) return false;
        InputConstants.Key bound = KeyBindingHelper.getBoundKeyOf(mouseFocusKey);
        if (bound.getType() != InputConstants.Type.MOUSE || bound.getValue() != button) return false;
        if (action == GLFW.GLFW_PRESS && !reserved(minecraft, button, true)) movementControl.press(SaltsInventoryConfig.get().toggleMovementControl);
        return true;
    }

    static void notifyLockedHotbar(Minecraft minecraft) {
        minecraft.gui.setOverlayMessage(net.minecraft.network.chat.Component.translatable(
                "message.salts_inventory_update.locked_hotbar"), false);
    }

    private static void onClientTick(Minecraft minecraft) {
        CreativeHotbarShortcut.afterWorldInput(minecraft, minecraft.screen == null);
        DesktopContainerClient.tick(minecraft);
        NativeContainerView.tick(minecraft);
        if(pendingNativeInspectorTicks>0&&--pendingNativeInspectorTicks==0&&minecraft.player!=null){
            var desktop=InventoryDesktopScreen.current(minecraft);
            if(desktop!=null&&desktop.inspectNativeWindow())minecraft.setScreen(desktop);
            else minecraft.player.displayClientMessage(net.minecraft.network.chat.Component.literal("Open an automatic or native-template container window first."),false);
        }
        openPendingConfigScreen(minecraft);
        if (!SaltsInventoryRuntime.isEnabled()) {
            movementControl.reset();
            InventoryKeyHoldController.reset();
            InventoryDesktopScreen.reset(minecraft);
            setCameraMouseGrab(minecraft, false);
            if (minecraft.screen instanceof InventoryDesktopScreen) {
                minecraft.setScreen(null);
            }
            return;
        }

        InventoryKeyHoldController.tick(minecraft);
        if (minecraft.player == null || minecraft.level == null) {
            movementControl.reset();
            InventoryKeyHoldController.reset();
            InventoryDesktopScreen.reset(minecraft);
            setCameraMouseGrab(minecraft, false);
            return;
        }

        if (NativeContainerView.isActive(minecraft)) {
            while (characterWindowKey.consumeClick()) { }
            while (jeiWindowKey.consumeClick()) { }
            movementControl.reset();
            setCameraMouseGrab(minecraft, false);
            return;
        }

        openPendingInstructionsWindow(minecraft);
        maybeOpenFirstRunInstructions(minecraft);

        Screen screen = minecraft.screen;
        boolean desktopTextInput = screen instanceof InventoryDesktopScreen inventoryScreen && inventoryScreen.isTextInputActive();
        while (characterWindowKey.consumeClick()) {
            if (!desktopTextInput) {
                InventoryDesktopScreen.openOrToggleCharacter(minecraft);
            }
        }
        while (jeiWindowKey.consumeClick()) {
            if (!desktopTextInput) {
                InventoryDesktopScreen.openOrToggleJei(minecraft);
            }
        }

        if (screen instanceof InventoryDesktopScreen inventoryScreen) {
            boolean mouseFocusDown = isMouseFocusKeyDown(minecraft);
            boolean hasWindows = inventoryScreen.hasWindows();
            boolean desktopActive = hasWindows || inventoryScreen.isHotbarOnly();
            inventoryScreen.setCameraControl(movementControl.active(mouseFocusDown,
                SaltsInventoryConfig.get().toggleMovementControl, canControlWindows(minecraft)));
            syncMovementKeys(minecraft, desktopActive && !inventoryScreen.isTextInputActive(), !hasWindows || inventoryScreen.isCameraControlActive());
            setCameraMouseGrab(minecraft, inventoryScreen.isCameraControlActive());

            if (inventoryScreen.isHotbarOnly() && !mouseFocusDown && inventoryScreen.canCloseHotbarOnly()) {
                inventoryScreen.onClose();
            }
        } else {
            movementControl.reset();
            setCameraMouseGrab(minecraft, false);

            if (screen == null && isMouseFocusKeyDown(minecraft) && !DesktopClientEvents.worldOverlayActive()) {
                InventoryDesktopScreen.openHotbarOnly(minecraft);
            }
        }
    }

    private static void openPendingConfigScreen(Minecraft minecraft) {
        if (pendingConfigScreenOpenTicks <= 0) {
            return;
        }

        pendingConfigScreenOpenTicks--;
        if (pendingConfigScreenOpenTicks > 0) {
            return;
        }

        Screen previousScreen = minecraft.screen instanceof ChatScreen || minecraft.screen instanceof SaltsInventoryConfigScreen ? null : minecraft.screen;
        minecraft.setScreen(createConfigScreen(previousScreen));
    }

    private static void openPendingInstructionsWindow(Minecraft minecraft) {
        if (pendingInstructionsWindowOpenTicks <= 0) {
            return;
        }

        pendingInstructionsWindowOpenTicks--;
        if (pendingInstructionsWindowOpenTicks > 0) {
            return;
        }

        if (!openInstructionsWindow(minecraft)) {
            pendingInstructionsWindowOpenTicks = 1;
        }
    }

    private static void maybeOpenFirstRunInstructions(Minecraft minecraft) {
        // An alternative workspace presentation owns its onboarding. Explicit help stays available.
        if (DesktopClientApi.workspaceHost() != null) {
            return;
        }
        if (!SaltsInventoryConfig.get().hasSeenInstructionsWindow) {
            openInstructionsWindow(minecraft);
        }
    }

    private static boolean openInstructionsWindow(Minecraft minecraft) {
        if (!InventoryDesktopScreen.openInstructions(minecraft)) {
            return false;
        }

        if (!SaltsInventoryConfig.get().hasSeenInstructionsWindow) {
            SaltsInventoryConfig.update(config -> config.hasSeenInstructionsWindow = true);
        }
        return true;
    }



    public static boolean shouldHideCrosshair() {
        if (!SaltsInventoryRuntime.isEnabled()) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.screen instanceof InventoryDesktopScreen screen
            && screen.hasWindows()
            && !screen.isCameraControlActive();
    }

    public static boolean shouldHideHotbar() {
        if (!SaltsInventoryRuntime.isEnabled() || !SaltsInventoryConfig.get().returnHotbarToInventory) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.screen instanceof InventoryDesktopScreen screen && screen.hasWindows() && !screen.isCameraControlActive();
    }

    private static void syncDesktopMovementKeys(Minecraft minecraft) {
        if (!SaltsInventoryRuntime.isEnabled()) {
            return;
        }

        if (minecraft.screen instanceof InventoryDesktopScreen screen && (screen.hasWindows() || screen.isHotbarOnly())) {
            syncMovementKeys(minecraft, !screen.isTextInputActive(), !screen.hasWindows() || screen.isCameraControlActive());
        }
    }

    public static void syncMovementKeys(Minecraft minecraft, boolean enabled) {
        syncMovementKeys(minecraft, enabled, true);
    }

    public static void syncMovementKeys(Minecraft minecraft, boolean enabled, boolean allowShift) {
        Options options = minecraft.options;
        syncMovementKey(minecraft, options.keyUp, enabled);
        syncMovementKey(minecraft, options.keyLeft, enabled);
        syncMovementKey(minecraft, options.keyDown, enabled);
        syncMovementKey(minecraft, options.keyRight, enabled);
        syncMovementKey(minecraft, options.keyJump, enabled);
        syncMovementKey(minecraft, options.keyShift, enabled && allowShift);
        syncMovementKey(minecraft, options.keySprint, enabled);
    }

    /** Loader movement events need the poll result because in-game mappings can report false in screens. */
    public static boolean syncMovementKey(Minecraft minecraft, KeyMapping keyMapping, boolean enabled) {
        if (!enabled) {
            keyMapping.setDown(false);
            return false;
        }

        InputConstants.Key key = KeyBindingHelper.getBoundKeyOf(keyMapping);
        if (key.getType() == InputConstants.Type.KEYSYM && key.getValue() != InputConstants.UNKNOWN.getValue()) {
            boolean down = focusKeyDown(minecraft, key.getValue());
            keyMapping.setDown(down);
            return down;
        }
        return keyMapping.isDown();
    }

    public static void setCameraMouseGrab(Minecraft minecraft, boolean grabbed) {
        MouseHandler mouseHandler = minecraft.mouseHandler;
        if (grabbed) {
            if (!customMouseGrab) {
                double x = minecraft.getWindow().getScreenWidth() / 2.0;
                double y = minecraft.getWindow().getScreenHeight() / 2.0;
                setMouseGrabState(mouseHandler, x, y, true);
                InputConstants.grabOrReleaseMouse(minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR_DISABLED, x, y);
                mouseHandler.setIgnoreFirstMove();
                customMouseGrab = true;
            }
            return;
        }

        if (customMouseGrab) {
            double x = minecraft.getWindow().getScreenWidth() / 2.0;
            double y = minecraft.getWindow().getScreenHeight() / 2.0;
            setMouseGrabState(mouseHandler, x, y, false);
            InputConstants.grabOrReleaseMouse(minecraft.getWindow().getWindow(), GLFW.GLFW_CURSOR_NORMAL, x, y);
            mouseHandler.setIgnoreFirstMove();
            customMouseGrab = false;
        }
    }

    private static void setMouseGrabState(MouseHandler mouseHandler, double x, double y, boolean grabbed) {
        if (mouseHandler instanceof MouseHandlerAccessor accessor) {
            accessor.salts_inventory_update$setXpos(x);
            accessor.salts_inventory_update$setYpos(y);
            accessor.salts_inventory_update$setMouseGrabbed(grabbed);
            return;
        }

        try {
            mouseXposField().setDouble(mouseHandler, x);
            mouseYposField().setDouble(mouseHandler, y);
            mouseGrabbedField().setBoolean(mouseHandler, grabbed);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("Unable to update mouse grab state", exception);
        }
    }

    private static Field mouseGrabbedField() {
        if (mouseGrabbedField == null) {
            mouseGrabbedField = mouseHandlerField("mouseGrabbed");
        }
        return mouseGrabbedField;
    }

    private static Field mouseXposField() {
        if (mouseXposField == null) {
            mouseXposField = mouseHandlerField("xpos");
        }
        return mouseXposField;
    }

    private static Field mouseYposField() {
        if (mouseYposField == null) {
            mouseYposField = mouseHandlerField("ypos");
        }
        return mouseYposField;
    }

    private static Field mouseHandlerField(String name) {
        try {
            Field field = MouseHandler.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            throw new IllegalStateException("Unable to access MouseHandler." + name, exception);
        }
    }
}
