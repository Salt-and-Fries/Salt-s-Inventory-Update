package com.salts_inventory_update.platform;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import com.salts_inventory_update.SaltsInventoryRuntime;
import com.salts_inventory_update.client.CreativeCatalog;
import com.salts_inventory_update.client.InventoryDesktopScreen;
import com.salts_inventory_update.client.WindowedInventoryClient;
import com.salts_inventory_update.debug.DesktopDebug;

import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.CreativeModeTabSearchRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import com.salts_inventory_update.platform.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import com.salts_inventory_update.platform.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import com.salts_inventory_update.platform.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import com.salts_inventory_update.platform.fabric.api.client.keybinding.v1.KeyBindingHelper;
import com.salts_inventory_update.platform.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class NeoForgeClientPlatform {
    private static final int MOVEMENT_LOG_INTERVAL = 20;

    private static boolean initialized;
    private static boolean clientStartedPending;
    private static Field keyPressesField;
    private static Constructor<?> keyPressesConstructor;
    private static Field moveVectorField;
    private static Field minecraftScreenField;
    private static Field minecraftGuiField;
    private static Method guiScreenMethod;
    private static boolean movementInputWarningLogged;
    private static boolean recordMovementShapeLogged;
    private static boolean legacyMovementShapeLogged;
    private static boolean recordMovementUnavailableLogged;
    private static int movementInputEvents;
    private static int movementInputPatches;
    private static int movementInputSkips;
    private static String lastMovementInputSummary = "";
    private static String lastMovementInputSkipSummary = "";

    private NeoForgeClientPlatform() {
    }

    static void initialize(IEventBus modBus, ModContainer container) {
        if (initialized) {
            return;
        }
        initialized = true;
        InventoryEffects.visible = effect -> net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions
            .of(effect).isVisibleInInventory(effect);

        registerResourceReloadListener(modBus);
        modBus.addListener(NeoForgeClientPlatform::onRegisterKeyMappings);
        modBus.addListener(KeyMappingHelper::onRegisterKeyMappings);
        modBus.addListener(NeoForgeClientPlatform::onClientSetup);
        NeoForge.EVENT_BUS.addListener(ClientTickEvents::onStartClientTick);
        NeoForge.EVENT_BUS.addListener(NeoForgeClientPlatform::onClientStartedTick);
        NeoForge.EVENT_BUS.addListener(ClientTickEvents::onEndClientTick);
        NeoForge.EVENT_BUS.addListener(ClientCommandRegistrationCallback.EVENT::onRegisterClientCommands);
        NeoForge.EVENT_BUS.addListener(NeoForgeClientPlatform::onMovementInputUpdate);
        NeoForge.EVENT_BUS.addListener(NeoForgeClientPlatform::onHudLayer);
        registerConfigScreen(container);
    }

    private static void onHudLayer(RenderGuiLayerEvent.Pre event) {
        if (!WindowedInventoryClient.shouldHideHotbar() || !event.getName().getNamespace().equals("minecraft")) {
            return;
        }
        // Layer identifiers span the legacy XP/jump bars and the newer contextual bar.
        switch (event.getName().getPath()) {
            case "hotbar", "player_health", "armor_level", "food_level", "air_level", "vehicle_health",
                "jump_meter", "experience_bar", "experience_level", "contextual_info_bar_background",
                "contextual_info_bar", "selected_item_name", "spectator_tooltip" -> event.setCanceled(true);
            default -> { }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void registerResourceReloadListener(IEventBus modBus) {
        // NeoForge changed the event name and added keyed listeners after 1.21.1.
        // Register on the mod bus before Minecraft freezes the reload listener list.
        try {
            Class eventType;
            try {
                eventType = Class.forName("net.neoforged.neoforge.client.event.AddClientReloadListenersEvent");
            } catch (ClassNotFoundException legacy) {
                eventType = Class.forName("net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent");
            }
            modBus.addListener(eventType, event -> {
                net.minecraft.server.packs.resources.ResourceManagerReloadListener listener = manager ->
                    Minecraft.getInstance().execute(InventoryDesktopScreen::resourcesReloaded);
                try {
                    for (Method method : event.getClass().getMethods()) {
                        if (method.getName().equals("addListener") && method.getParameterCount() == 2) {
                            method.invoke(event, WindowedInventoryClient.id("desktop_resources"), listener);
                            return;
                        }
                        if (method.getName().equals("registerReloadListener") && method.getParameterCount() == 1) {
                            method.invoke(event, listener);
                            return;
                        }
                    }
                    throw new IllegalStateException("Unsupported NeoForge resource reload event " + event.getClass().getName());
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Could not register desktop resource reload listener", error);
                }
            });
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException("NeoForge client resource reload event is unavailable", error);
        }
    }

    private static void registerConfigScreen(ModContainer container) {
        container.registerExtensionPoint(
            IConfigScreenFactory.class,
            (mod, modListScreen) -> WindowedInventoryClient.createConfigScreen(modListScreen)
        );
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        WindowedInventoryClient.registerKeyMappings();
        KeyBindingHelper.onRegisterKeyMappings(event);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            CreativeCatalog.installCategorySearch(new CategorySearch());
            WindowedInventoryClient.initialize();
            clientStartedPending = true;
        });
    }

    private static final class CategorySearch implements CreativeCatalog.CategorySearch {
        @Override public boolean supports(CreativeModeTab tab) { return tab.hasSearchBar(); }

        @Override public List<ItemStack> find(CreativeModeTab tab, String query, boolean tags) {
            var connection = Minecraft.getInstance().getConnection();
            if (connection == null) return List.of();
            var trees = connection.searchTrees();
            return tags ? trees.creativeTagSearch(CreativeModeTabSearchRegistry.getTagSearchKey(tab)).search(query)
                        : trees.creativeNameSearch(CreativeModeTabSearchRegistry.getNameSearchKey(tab)).search(query);
        }

        @Override public void rebuild() {
            // Native CreativeModeInventoryScreen would update the search trees here.
            // The desktop can be the first screen to rebuild the published tabs.
            var client = Minecraft.getInstance();
            var connection = client.getConnection();
            if (client.level == null || connection == null) return;
            var trees = connection.searchTrees();
            for (var tab : CreativeModeTabs.allTabs()) {
                if (tab.getType() != CreativeModeTab.Type.CATEGORY || !supports(tab)) continue;
                var items = List.copyOf(tab.getDisplayItems());
                trees.updateCreativeTooltips(client.level.registryAccess(), items, CreativeModeTabSearchRegistry.getNameSearchKey(tab));
                trees.updateCreativeTags(items, CreativeModeTabSearchRegistry.getTagSearchKey(tab));
            }
        }
    }

    private static void onClientStartedTick(ClientTickEvent.Post ignored) {
        if (!clientStartedPending) return;
        // Compatibility callbacks are registered by other mods' setup work.
        // The first runtime tick runs after every setup task has completed.
        clientStartedPending = false;
        ClientLifecycleEvents.fireStarted(Minecraft.getInstance());
    }

    private static void onMovementInputUpdate(MovementInputUpdateEvent event) {
        movementInputEvents++;
        syncDesktopMovementInput(Minecraft.getInstance(), event.getInput());
    }

    private static void syncDesktopMovementInput(Minecraft minecraft, Object movementInput) {
        if (!SaltsInventoryRuntime.isEnabled()) {
            traceMovementSkip("runtime-disabled", movementInput, null);
            return;
        }

        if (movementInput == null) {
            traceMovementSkip("null-input", null, null);
            return;
        }

        Screen screen = activeScreen(minecraft);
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
        applyMovementInput(minecraft, desktop, movementInput, enabled, allowShift);
    }

    private static void applyMovementInput(Minecraft minecraft, InventoryDesktopScreen desktop, Object movementInput, boolean enabled, boolean allowShift) {
        Options options = minecraft.options;
        boolean forward = WindowedInventoryClient.syncMovementKey(minecraft, options.keyUp, enabled);
        boolean backward = WindowedInventoryClient.syncMovementKey(minecraft, options.keyDown, enabled);
        boolean left = WindowedInventoryClient.syncMovementKey(minecraft, options.keyLeft, enabled);
        boolean right = WindowedInventoryClient.syncMovementKey(minecraft, options.keyRight, enabled);
        boolean jump = WindowedInventoryClient.syncMovementKey(minecraft, options.keyJump, enabled);
        boolean shift = WindowedInventoryClient.syncMovementKey(minecraft, options.keyShift, enabled && allowShift);
        boolean sprint = WindowedInventoryClient.syncMovementKey(minecraft, options.keySprint, enabled);
        float forwardImpulse = forward == backward ? 0.0F : (forward ? 1.0F : -1.0F);
        float leftImpulse = left == right ? 0.0F : (left ? 1.0F : -1.0F);

        try {
            if (applyRecordMovementInput(movementInput, forward, backward, left, right, jump, shift, sprint, leftImpulse, forwardImpulse)) {
                logMovementPatch(desktop, movementInput, enabled, allowShift, forward, backward, left, right, jump, shift, sprint, leftImpulse, forwardImpulse, "record");
                return;
            }

            setField(movementInput, "up", forward);
            setField(movementInput, "down", backward);
            setField(movementInput, "left", left);
            setField(movementInput, "right", right);
            setField(movementInput, "jumping", jump);
            setField(movementInput, "shiftKeyDown", shift);
            setField(movementInput, "forwardImpulse", forwardImpulse);
            setField(movementInput, "leftImpulse", leftImpulse);
            logMovementPatch(desktop, movementInput, enabled, allowShift, forward, backward, left, right, jump, shift, sprint, leftImpulse, forwardImpulse, "legacy");
        } catch (ReflectiveOperationException | RuntimeException exception) {
            if (!movementInputWarningLogged) {
                movementInputWarningLogged = true;
                WindowedInventoryClient.syncMovementKeys(minecraft, false);
                DesktopDebug.warn(
                    "NeoForge movement input sync failed input={} screen={} enabled={} allowShift={} reason={}",
                    className(movementInput),
                    className(desktop),
                    enabled,
                    allowShift,
                    exception.toString()
                );
                com.salts_inventory_update.SaltsInventoryUpdate.LOGGER.warn("NeoForge movement input sync failed", exception);
            }
        }
    }

    private static Screen activeScreen(Minecraft minecraft) {
        try {
            Field screenField = minecraftScreenField();
            if (screenField != null) {
                Object screen = screenField.get(minecraft);
                // A present legacy field may legitimately be null while playing.
                // Only versions without that field need the newer Gui accessor.
                return screen instanceof Screen typed ? typed : null;
            }

            Field guiField = minecraftGuiField();
            if (guiField != null) {
                Object gui = guiField.get(minecraft);
                Method screenMethod = guiScreenMethod(gui.getClass());
                Object screen = screenMethod.invoke(gui);
                if (screen instanceof Screen typed) {
                    return typed;
                }
            }
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            DesktopDebug.trace("NeoForge movement active screen lookup failed reason={}", ignored.toString());
        }
        return null;
    }

    private static Field minecraftScreenField() {
        if (minecraftScreenField == null) {
            minecraftScreenField = findField(Minecraft.class, "screen");
        }
        return minecraftScreenField;
    }

    private static Field minecraftGuiField() {
        if (minecraftGuiField == null) {
            minecraftGuiField = findField(Minecraft.class, "gui");
        }
        return minecraftGuiField;
    }

    private static Method guiScreenMethod(Class<?> type) throws NoSuchMethodException {
        if (guiScreenMethod == null) {
            guiScreenMethod = type.getMethod("screen");
        }
        return guiScreenMethod;
    }

    private static boolean applyRecordMovementInput(
        Object movementInput,
        boolean forward,
        boolean backward,
        boolean left,
        boolean right,
        boolean jump,
        boolean shift,
        boolean sprint,
        float leftImpulse,
        float forwardImpulse
    ) throws ReflectiveOperationException {
        Field keyPresses = keyPressesField(movementInput.getClass());
        if (keyPresses == null) {
            if (!recordMovementUnavailableLogged) {
                recordMovementUnavailableLogged = true;
                DesktopDebug.log("NeoForge movement input record fields unavailable input={} fallback=legacy", className(movementInput));
            }
            return false;
        }

        Constructor<?> constructor = keyPressesConstructor(keyPresses.getType());
        Object value = constructor.newInstance(forward, backward, left, right, jump, shift, sprint);
        keyPresses.set(movementInput, value);

        Field moveVector = moveVectorField(movementInput.getClass());
        if (moveVector != null) {
            moveVector.set(movementInput, new Vec2(leftImpulse, forwardImpulse).normalized());
        }
        if (!recordMovementShapeLogged) {
            recordMovementShapeLogged = true;
            DesktopDebug.log(
                "NeoForge movement input record fields detected input={} keyPresses={} moveVector={}",
                className(movementInput),
                keyPresses.getType().getName(),
                moveVector != null
            );
        }
        return true;
    }

    private static Field keyPressesField(Class<?> type) {
        if (keyPressesField == null) {
            keyPressesField = findField(type, "keyPresses");
        }
        return keyPressesField;
    }

    private static Constructor<?> keyPressesConstructor(Class<?> type) throws NoSuchMethodException {
        if (keyPressesConstructor == null) {
            keyPressesConstructor = type.getConstructor(
                boolean.class,
                boolean.class,
                boolean.class,
                boolean.class,
                boolean.class,
                boolean.class,
                boolean.class
            );
        }
        return keyPressesConstructor;
    }

    private static Field moveVectorField(Class<?> type) {
        if (moveVectorField == null) {
            moveVectorField = findField(type, "moveVector");
        }
        return moveVectorField;
    }

    private static void setField(Object target, String name, boolean value) throws ReflectiveOperationException {
        Field field = requireField(target.getClass(), name);
        field.setBoolean(target, value);
    }

    private static void setField(Object target, String name, float value) throws ReflectiveOperationException {
        Field field = requireField(target.getClass(), name);
        field.setFloat(target, value);
    }

    private static Field requireField(Class<?> type, String name) throws NoSuchFieldException {
        Field field = findField(type, name);
        if (field == null) {
            throw new NoSuchFieldException(type.getName() + "." + name);
        }
        return field;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }

    private static void logMovementPatch(
        InventoryDesktopScreen desktop,
        Object movementInput,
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
        float forwardImpulse,
        String shape
    ) {
        movementInputPatches++;
        if (!DesktopDebug.enabled()) {
            return;
        }

        if ("legacy".equals(shape) && !legacyMovementShapeLogged) {
            legacyMovementShapeLogged = true;
            DesktopDebug.log("NeoForge movement input legacy fields patched input={}", className(movementInput));
        }

        String summary = shape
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
                "NeoForge movement input apply event={} patch={} shape={} input={} windows={} hotbarOnly={} textInput={} camera={} enabled={} allowShift={} keys=[forward:{} backward:{} left:{} right:{} jump:{} shift:{} sprint:{}] impulses=[left:{} forward:{}]",
                movementInputEvents,
                movementInputPatches,
                shape,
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
                "NeoForge movement input skip event={} skip={} reason={} runtime={} input={} screen={}",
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
