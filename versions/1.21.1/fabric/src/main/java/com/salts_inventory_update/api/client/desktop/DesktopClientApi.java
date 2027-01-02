package com.salts_inventory_update.api.client.desktop;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;

import com.salts_inventory_update.api.integration.DesktopSubscription;
import com.salts_inventory_update.integration.DesktopClientEvents;
import com.salts_inventory_update.integration.DesktopRegistrationScope;

import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import com.mojang.blaze3d.platform.InputConstants;


public final class DesktopClientApi {
    /** Menu shortcuts are independent of which player panels are visible. Return false for
     * ordinary slot handling, e.g. navigation into a nested inventory. */
    @FunctionalInterface public interface MenuShortcut {
        boolean press(@Nullable AbstractContainerMenu hoveredMenu, @Nullable Slot hoveredSlot, MenuToggle toggle);
    }

    @FunctionalInterface public interface MenuToggle {
        /** Close the matching visible window or restore a hidden one. False means no such menu. */
        boolean toggle(Predicate<AbstractContainerMenu> matches);
    }

    private static final Map<Predicate<InputConstants.Key>, MenuShortcut> MENU_SHORTCUTS = new LinkedHashMap<>();

    public static void registerMenuShortcut(Predicate<InputConstants.Key> binding, MenuShortcut action) {
        if (MENU_SHORTCUTS.putIfAbsent(Objects.requireNonNull(binding), Objects.requireNonNull(action)) != null)
            throw DesktopRegistrationScope.conflict("Menu binding already registered");
        DesktopRegistrationScope.onRollback(() -> MENU_SHORTCUTS.remove(binding, action));
    }

    public static @Nullable MenuShortcut menuShortcut(InputConstants.Key key) {
        if (key == InputConstants.UNKNOWN) return null;
        for (var shortcut : MENU_SHORTCUTS.entrySet()) if (shortcut.getKey().test(key)) return shortcut.getValue();
        return null;
    }

    /** Let an inventory launcher share the same close/restore behavior as a menu shortcut. */
    public static boolean toggleHostedMenu(MenuType<?> type) {
        Objects.requireNonNull(type);
        var desktop = com.salts_inventory_update.client.InventoryDesktopScreen.current(net.minecraft.client.Minecraft.getInstance());
        return desktop != null && desktop.toggleHostedMenu(menu ->
            com.salts_inventory_update.client.NativeContainerView.registeredMenuType(menu) == type);
    }

    /** Native inventory buttons should keep their original action while the player is maximized. */
    public static boolean isMaximized() {
        return com.salts_inventory_update.client.NativeContainerView.isActive(net.minecraft.client.Minecraft.getInstance());
    }

    /**
     * Queue a registered native action during input from the exact original screen.
     * Only UNHOSTED permits the caller to use the ordinary transport. Refused
     * actions must not be replayed against another screen or session. QUEUED
     * means accepted for dispatch, subject to server validation.
     */
    public static DesktopNativePayload routeNativePayload(
            net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> owner, ResourceLocation channel, byte[] data) {
        return DesktopNativePayload.route(owner, input -> channel != null && data != null
                && com.salts_inventory_update.api.server.desktop.DesktopServerApi
                    .findPayloadHandler(owner.getMenu().getType(), channel) != null && input.sendPayload(channel, data));
    }

    /**
     * Resolve a clientbound native update addressed to a hosted menu. Only the currently authorized
     * desktop instance with the given container id and exact menu type is returned. Call on the
     * client thread and discard the result after handling the update. This grants no server access.
     */
    public static @Nullable AbstractContainerMenu findHostedMenu(int containerId, MenuType<?> expectedType) {
        java.util.Objects.requireNonNull(expectedType, "expectedType");
        if (containerId <= 0) return null;
        var menu = com.salts_inventory_update.client.DesktopContainerClient.hostedMenu(containerId);
        return menu != null && menu.containerId == containerId && menu.getType() == expectedType ? menu : null;
    }


    private static DesktopWorkspaceHost workspaceHost;
    private static final Set<MenuType<?>> BUILTIN_MERCHANT_TYPES = new java.util.HashSet<>();
    private static final Map<MenuType<?>,NativeScreenFactory<?>> NATIVE_SCREENS=new LinkedHashMap<>();

    /** Native constructors for entity menus whose upstream opener bypasses MenuScreens. */
    public static synchronized <T extends AbstractContainerMenu> void registerNativeScreen(MenuType<T> type,NativeScreenFactory<T> factory) {
        Objects.requireNonNull(type);Objects.requireNonNull(factory);
        if(NATIVE_SCREENS.putIfAbsent(type,factory)!=null)throw DesktopRegistrationScope.conflict("Native screen already registered: "+type);
        DesktopRegistrationScope.onRollback(()->{synchronized(DesktopClientApi.class){NATIVE_SCREENS.remove(type,factory);}});
    }
    @SuppressWarnings({"rawtypes","unchecked"})
    public static net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> createNativeScreen(
            AbstractContainerMenu menu,net.minecraft.world.entity.player.Inventory inventory,net.minecraft.network.chat.Component title) {
        MenuType<?> type = menu.getType();
        NativeScreenFactory factory;
        synchronized (DesktopClientApi.class) { factory = NATIVE_SCREENS.get(type); }
        return factory == null ? null : factory.create(menu, inventory, title);
    }
    @FunctionalInterface public interface NativeScreenFactory<T extends AbstractContainerMenu> {
        net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> create(T menu,net.minecraft.world.entity.player.Inventory inventory,
            net.minecraft.network.chat.Component title);
    }

    /** Announces a mod-owned menu implementing DesktopMerchantAccess, using the built-in trading UI. */
    public static synchronized void registerBuiltinMerchant(MenuType<?> type) {
        Objects.requireNonNull(type);
        if(!BUILTIN_MERCHANT_TYPES.add(type))throw DesktopRegistrationScope.conflict("Merchant already registered: "+type);
        DesktopRegistrationScope.onRollback(()->{synchronized(DesktopClientApi.class){BUILTIN_MERCHANT_TYPES.remove(type);}});
    }

    /** Explicit native-template families; the original native factory and menu remain in charge. */
    public static void registerNativeMatcher(ResourceLocation id, int priority, Set<MenuType<?>> menuTypes,
            DesktopWindowMatcher matcher, java.util.function.Function<DesktopWindowLookupContext, DesktopNativeTemplate<?, ?>> factory) {
        DesktopWindowRegistry.registerMatcher(id.toString(), priority, menuTypes, matcher, factory::apply, true);
    }

    /** Menu types explicitly opting into native geometry; ordinary API definitions are excluded. */
    public static List<String> nativeTemplateMenuIds() {
        return DesktopWindowRegistry.nativeTypes().stream().map(BuiltInRegistries.MENU::getKey).filter(Objects::nonNull).map(Object::toString).sorted().toList();
    }

    /** Installs one client-thread presentation owner. Pass null to release it. */
    public static void setWorkspaceHost(DesktopWorkspaceHost host) {
        DesktopWorkspaceHost previous = workspaceHost;
        workspaceHost = host;
        DesktopRegistrationScope.onRollback(() -> {
            if (workspaceHost == host) workspaceHost = previous;
        });
    }

    public static DesktopWorkspaceHost workspaceHost() { return workspaceHost; }

    /** Opens the existing player workspace through the same native inventory lifecycle. */
    public static void openPlayerWorkspace() {
        com.salts_inventory_update.client.InventoryDesktopScreen.openOrToggleInventory(net.minecraft.client.Minecraft.getInstance());
    }

    public static DesktopSubscription onClientTick(java.util.function.Consumer<net.minecraft.client.Minecraft> action) {
        return DesktopClientEvents.END_TICK.subscribe(action);
    }

    public static java.util.Optional<DesktopWorkspace> currentWorkspace() {
        var screen = com.salts_inventory_update.client.InventoryDesktopScreen.current(net.minecraft.client.Minecraft.getInstance());
        return screen == null ? java.util.Optional.empty() : java.util.Optional.of(screen.workspaceAccess());
    }

    private static final Map<ResourceLocation, ViewRegistration<?, ?>> VIEWS = new LinkedHashMap<>();

    public static boolean isDesktopAvailable() {
        return com.salts_inventory_update.SaltsInventoryRuntime.isEnabled()
            && com.salts_inventory_update.client.DesktopContainerClient.canUseServerSessions();
    }

    /**
     * True only while a native screen is being drawn inside a desktop window on this thread.
     * Screen-wide overlays belong to the outer screen, even when the hosted screen temporarily
     * occupies Minecraft's current-screen field during offscreen rendering.
     */
    public static boolean isRenderingHostedScreen() {
        var frame = com.salts_inventory_update.client.automatic.AutomaticNativeScope.current();
        return frame != null && frame.rendering() != null;
    }

    /** Hide duplicate sort and transfer widgets only on a hosted inventory with both
     * SIU operations available. Native screens and specialized controls retain their own UI. */
    public static boolean replacesInventoryControls(AbstractContainerMenu menu) {
        return com.salts_inventory_update.client.SaltsInventoryConfig.get().forceRemoveRedundantInventoryFunctions
            && com.salts_inventory_update.client.DesktopContainerClient.canSortInventory()
            && (menu instanceof net.minecraft.world.inventory.InventoryMenu
                || com.salts_inventory_update.internal.desktop.DesktopSortSlots.isStorage(menu));
    }

    /** Readiness for an optimistic mutation. Pending acknowledgements must settle first. */
    public static boolean canDispatchOptimisticMutationNow() {
        return com.salts_inventory_update.client.DesktopContainerClient.canDispatchOptimisticMutationNow();
    }
    public static net.minecraft.client.gui.screens.Screen createConfigScreen(net.minecraft.client.gui.screens.Screen parent) {
        return com.salts_inventory_update.client.WindowedInventoryClient.createConfigScreen(parent);
    }
    public static DesktopSubscription onClientStarted(java.util.function.Consumer<net.minecraft.client.Minecraft> action) {
        return DesktopClientEvents.STARTED.subscribe(action);
    }

    private static final Map<ResourceLocation, DesktopHelpPage> HELP_PAGES = new LinkedHashMap<>();
    private static List<DesktopHelpPage> helpSnapshot = List.of();

    public static synchronized void registerHelpPage(ResourceLocation id, DesktopHelpPage page) {
        Objects.requireNonNull(id); Objects.requireNonNull(page);
        if (HELP_PAGES.putIfAbsent(id, page) != null) throw DesktopRegistrationScope.conflict("Help page already registered for " + id);
        helpSnapshot = List.copyOf(HELP_PAGES.values());
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopClientApi.class) {
                HELP_PAGES.remove(id, page);
                helpSnapshot = List.copyOf(HELP_PAGES.values());
            }
        });
    }

    public static synchronized List<DesktopHelpPage> helpPages() { return helpSnapshot; }

    private static final Map<ResourceLocation, BuiltinRegistration> BUILTIN_ATTACHMENTS = new LinkedHashMap<>();

    /** Each supplier creates one contribution owned by one built-in window's lifetime. */
    public static void registerBuiltinAttachment(ResourceLocation id, DesktopWorkspaceWindow.Kind kind,
            java.util.function.Supplier<DesktopBuiltinAttachment> factory) {
        registerBuiltinAttachment(id, kind, null, factory);
    }

    /** The menu predicate runs before constructing the attachment and is required for OTHER. */
    public static synchronized void registerBuiltinAttachment(ResourceLocation id, DesktopWorkspaceWindow.Kind kind,
            @Nullable Predicate<AbstractContainerMenu> accepts,
            java.util.function.Supplier<DesktopBuiltinAttachment> factory) {
        Objects.requireNonNull(id); Objects.requireNonNull(kind); Objects.requireNonNull(factory);
        if (kind == DesktopWorkspaceWindow.Kind.OTHER && accepts == null)
            throw new IllegalArgumentException("Other container windows require an explicit menu predicate");
        var registration = new BuiltinRegistration(kind, accepts, factory);
        if (BUILTIN_ATTACHMENTS.putIfAbsent(id, registration) != null)
            throw DesktopRegistrationScope.conflict("Built-in attachment already registered: " + id);
        DesktopRegistrationScope.onRollback(() -> BUILTIN_ATTACHMENTS.remove(id, registration));
    }

    public static List<DesktopBuiltinAttachment> createBuiltinAttachments(DesktopWorkspaceWindow.Kind kind,
            @Nullable AbstractContainerMenu menu) {
        List<BuiltinRegistration> snapshot;
        synchronized (DesktopClientApi.class) { snapshot = List.copyOf(BUILTIN_ATTACHMENTS.values()); }
        return snapshot.stream().filter(r -> r.kind == kind
                && (r.accepts == null || menu != null && r.accepts.test(menu)))
            .map(r -> Objects.requireNonNull(r.factory.get())).toList();
    }
    private record BuiltinRegistration(DesktopWorkspaceWindow.Kind kind,
            @Nullable Predicate<AbstractContainerMenu> accepts,
            java.util.function.Supplier<DesktopBuiltinAttachment> factory) { }

    private static final Map<net.minecraft.world.inventory.MenuType<?>, DesktopEmbeddedSessionHandler<?>> EMBEDDED_SESSIONS = new java.util.IdentityHashMap<>();
    private static final Map<ResourceLocation, java.util.function.Predicate<java.util.UUID>> GEOMETRY_RESET_POLICIES = new LinkedHashMap<>();

    /** Opt in to synchronized sessions displayed by an existing built-in attachment. */
    public static synchronized <T extends AbstractContainerMenu> void registerEmbeddedSession(
            net.minecraft.world.inventory.MenuType<T> type, DesktopEmbeddedSessionHandler<T> handler) {
        Objects.requireNonNull(type); Objects.requireNonNull(handler);
        if (EMBEDDED_SESSIONS.putIfAbsent(type, handler) != null)
            throw DesktopRegistrationScope.conflict("Embedded session already registered: " + type);
        DesktopRegistrationScope.onRollback(() -> { synchronized (DesktopClientApi.class) { EMBEDDED_SESSIONS.remove(type, handler); } });
    }

    /** Dispatcher lookup; exposes the registered contract, never a Core implementation. */
    public static synchronized DesktopEmbeddedSessionHandler<?> embeddedSessionHandler(AbstractContainerMenu menu) {
        try { return EMBEDDED_SESSIONS.get(menu.getType()); }
        catch (UnsupportedOperationException noType) { return null; }
    }

    /** Preserve grouped geometry when an ordinary lock action would reset one member. */
    public static synchronized void registerGeometryResetPolicy(ResourceLocation id, java.util.function.Predicate<java.util.UUID> allowsReset) {
        Objects.requireNonNull(id); Objects.requireNonNull(allowsReset);
        if (GEOMETRY_RESET_POLICIES.putIfAbsent(id, allowsReset) != null)
            throw DesktopRegistrationScope.conflict("Geometry reset policy already registered: " + id);
        DesktopRegistrationScope.onRollback(() -> { synchronized (DesktopClientApi.class) { GEOMETRY_RESET_POLICIES.remove(id, allowsReset); } });
    }

    /** Pure client-thread query. A failing policy preserves current geometry. */
    public static boolean allowsGeometryReset(java.util.UUID instanceId) {
        Map<ResourceLocation, java.util.function.Predicate<java.util.UUID>> snapshot;
        synchronized (DesktopClientApi.class) { snapshot = new LinkedHashMap<>(GEOMETRY_RESET_POLICIES); }
        for (var entry : snapshot.entrySet()) {
            try { if (!entry.getValue().test(instanceId)) return false; }
            catch (RuntimeException failure) {
                com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                    com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                    entry.getKey().toString(), "geometry-reset", "Window geometry policy failed", failure);
                return false;
            }
        }
        return true;
    }

    private DesktopClientApi() {
    }

    public static <T extends AbstractContainerMenu, S> void registerWindow(MenuType<T> menuType, DesktopWindowDefinition<T, S> definition) {
        DesktopWindowRegistry.register(menuType, definition, false);
    }

    public static <T extends AbstractContainerMenu, S> void replaceWindow(MenuType<T> menuType, DesktopWindowDefinition<T, S> definition) {
        DesktopWindowRegistry.register(menuType, definition, true);
    }

    public static void registerMatcher(ResourceLocation id, int priority, Set<MenuType<?>> menuTypes,
            DesktopWindowMatcher matcher, DesktopWindowDefinitionFactory factory) {
        DesktopWindowRegistry.registerMatcher(id.toString(), priority, menuTypes, matcher, factory, false);
    }

    public static @Nullable DesktopWindowDefinition<?, ?> findDefinition(DesktopWindowLookupContext context) {
        return DesktopWindowRegistry.find(context);
    }

    /** Menu capabilities announced to the server. Matchers must cover all declared menu instances. */
    public static List<String> supportedMenuIds() {
        Set<MenuType<?>> types = DesktopWindowRegistry.supportedTypes();
        synchronized (DesktopClientApi.class) {
            types.addAll(EMBEDDED_SESSIONS.keySet());
            types.addAll(BUILTIN_MERCHANT_TYPES);
        }
        List<String> ids = types.stream().map(BuiltInRegistries.MENU::getKey)
            .filter(Objects::nonNull).map(Object::toString).distinct().sorted().toList();
        com.salts_inventory_update.protocol.DesktopProtocol.requireCount("supported menu ids", ids.size(),
            com.salts_inventory_update.protocol.DesktopProtocol.MAX_SUPPORTED_MENU_IDS);
        return ids;
    }

    /** Registers a client-only view. The model can be any mod-owned object; no menu is created. */
    public static synchronized <M, S> void registerView(ResourceLocation id, Class<M> modelType, DesktopWindowDefinition<M, S> definition) {
        Objects.requireNonNull(id, "id");
        ViewRegistration<M, S> registration = new ViewRegistration<>(Objects.requireNonNull(modelType), Objects.requireNonNull(definition));
        if (VIEWS.putIfAbsent(id, registration) != null) {
            throw DesktopRegistrationScope.conflict("Client view already registered for " + id);
        }
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopClientApi.class) { VIEWS.remove(id, registration); }
        });
    }

    /** Reusing an instance key focuses that instance. Different keys create independent windows. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static java.util.Optional<DesktopWindowHandle> openView(ResourceLocation id, String instanceKey, Object model,
                                                                  net.minecraft.network.chat.Component title) {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(instanceKey, "instanceKey");
        Objects.requireNonNull(title, "title");
        if (instanceKey.isBlank()) throw new IllegalArgumentException("View instanceKey is blank");
        ViewRegistration registration;
        synchronized (DesktopClientApi.class) { registration = VIEWS.get(id); }
        if (registration == null) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.WARNING,
                id.toString(), "open-view", "No client view registered", null);
            return java.util.Optional.empty();
        }
        if (model != null && !registration.modelType().isInstance(model)) {
            throw new IllegalArgumentException("View " + id + " requires model " + registration.modelType().getName());
        }
        String key = "view:" + id + ":" + instanceKey;
        return java.util.Optional.ofNullable(com.salts_inventory_update.client.InventoryDesktopScreen.openApiView(
            net.minecraft.client.Minecraft.getInstance(), key, model, title, registration.definition()));
    }

    private record ViewRegistration<M, S>(Class<M> modelType, DesktopWindowDefinition<M, S> definition) { }
}
