package com.salts_inventory_update.api.server.desktop;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;

import com.salts_inventory_update.integration.DesktopRegistrationScope;

import org.jspecify.annotations.Nullable;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;

public final class DesktopServerApi {
    private static final Map<MenuType<?>, OpeningDataWriter<?>> OPENING_DATA = new LinkedHashMap<>();
    private static final Map<MenuType<?>, Map<ResourceLocation, DesktopServerPayloadHandler<?>>> PAYLOAD_HANDLERS = new LinkedHashMap<>();
    private static final Map<MenuType<?>, Map<ResourceLocation, DesktopServerPayloadHandler<?>>> NATIVE_PAYLOAD_HANDLERS = new LinkedHashMap<>();
    private static final Map<MenuType<?>, DesktopServerWindowHandler<?, ?>> WINDOW_HANDLERS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, BiConsumer<ServerPlayer, byte[]>> PLAYER_ACTIONS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, DesktopStorageAction> STORAGE_ACTIONS = new LinkedHashMap<>();
    private static final Map<ResourceLocation, Predicate<MenuProvider>> PLAYER_MENUS = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, Function<AbstractContainerMenu, String>> MENU_IDENTITIES = new ConcurrentHashMap<>();
    private static final Map<String, LinkedMenuOpener> LINKED_MENUS = new ConcurrentHashMap<>();
    private static final java.util.List<DropHandler> DROP_HANDLERS = new java.util.concurrent.CopyOnWriteArrayList<>();
    private static final java.util.List<java.util.function.BiPredicate<ServerPlayer, BlockPos>> LINK_ACCESS =
        new java.util.concurrent.CopyOnWriteArrayList<>();

    private DesktopServerApi() {
    }

    /**
     * Identify a launcher that owns exactly one menu per player. Repeat opens
     * focus the existing session before createMenu runs. Match only the actual
     * provider, never a title or a generic chest type shared by other sources.
     */
    public static void registerPlayerMenu(ResourceLocation id, Predicate<MenuProvider> provider) {
        if (PLAYER_MENUS.putIfAbsent(id, provider) != null)
            throw DesktopRegistrationScope.conflict("Player menu already registered for " + id);
        DesktopRegistrationScope.onRollback(() -> PLAYER_MENUS.remove(id, provider));
    }

    public static @Nullable ResourceLocation findPlayerMenu(MenuProvider provider) {
        if (provider instanceof DesktopMenuProviderIdentity identified) {
            ResourceLocation owner = identified.desktopMenuIdentity();
            if (owner != null) return owner;
        }
        for (var entry : PLAYER_MENUS.entrySet()) {
            if (entry.getValue().test(provider)) return entry.getKey();
        }
        return null;
    }

    /** Identify otherwise anonymous launchers by a stable server-side logical owner, e.g. an
     * inspected inventory UUID. Return null to leave an independent instance unkeyed.
     * Physical block, entity and item identities take precedence. */
    public static void registerMenuIdentity(ResourceLocation menuId, Function<AbstractContainerMenu, String> identity) {
        if (MENU_IDENTITIES.putIfAbsent(menuId, identity) != null)
            throw DesktopRegistrationScope.conflict("Menu identity already registered for " + menuId);
        DesktopRegistrationScope.onRollback(() -> MENU_IDENTITIES.remove(menuId, identity));
    }

    public static @Nullable String menuIdentity(ResourceLocation menuId, AbstractContainerMenu menu) {
        var resolver = MENU_IDENTITIES.get(menuId);
        return resolver == null ? null : resolver.apply(menu);
    }

    /** Recreate a block menu through its publisher after Core verifies the original physical
     * backing and current access. Generate fresh opening data. Never replay a held item or
     * retain an old player, menu or opening buffer. */
    @FunctionalInterface
    public interface LinkedMenuOpener {
        /** Return true for a recognized route, including permission denial. False allows normal provider lookup. */
        boolean open(ServerPlayer player, BlockPos pos, ResourceLocation menuId);
    }

    public static void registerLinkedMenus(String menuNamespace, LinkedMenuOpener opener) {
        if (LINKED_MENUS.putIfAbsent(menuNamespace, opener) != null)
            throw DesktopRegistrationScope.conflict("Linked menu opener already registered for " + menuNamespace);
        DesktopRegistrationScope.onRollback(() -> LINKED_MENUS.remove(menuNamespace, opener));
    }

    public static @Nullable LinkedMenuOpener linkedMenuOpener(ResourceLocation menuId) {
        return LINKED_MENUS.get(menuId.getNamespace());
    }

    /** Veto a synthetic linked open or hidden-menu restore, e.g. for a loader protection event. */
    public static void registerLinkedAccess(java.util.function.BiPredicate<ServerPlayer, BlockPos> check) {
        LINK_ACCESS.add(Objects.requireNonNull(check));
        DesktopRegistrationScope.onRollback(() -> LINK_ACCESS.remove(check));
    }

    public static boolean allowsLinkedAccess(ServerPlayer player, BlockPos pos) {
        for (var check : LINK_ACCESS) if (!check.test(player, pos)) return false;
        return true;
    }

    /** An authenticated throw from a slot, or from the carried stack when slot is null.
     * Return true to consume the gesture, including when an alternate destination is full. */
    @FunctionalInterface
    public interface DropHandler {
        boolean handle(ServerPlayer player, AbstractContainerMenu menu,
            @Nullable net.minecraft.world.inventory.Slot slot, boolean wholeStack);
    }

    public static void registerDropHandler(DropHandler handler) {
        DROP_HANDLERS.add(Objects.requireNonNull(handler));
        DesktopRegistrationScope.onRollback(() -> DROP_HANDLERS.remove(handler));
    }

    public static boolean handleDrop(ServerPlayer player, AbstractContainerMenu menu,
            @Nullable net.minecraft.world.inventory.Slot slot, boolean wholeStack) {
        for (var handler : DROP_HANDLERS) if (handler.handle(player, menu, slot, wholeStack)) return true;
        return false;
    }

    /**
     * Handles a built-in inventory attachment's sendPayload on the authenticated player menu.
     * The server publishes slot and cursor changes after the callback. The handler must check
     * its own action shape, slot permissions and DesktopItemSources locks before changing items.
     */
    public static synchronized void registerPlayerPayload(ResourceLocation channel, BiConsumer<ServerPlayer, byte[]> action) {
        Objects.requireNonNull(channel);
        Objects.requireNonNull(action);
        if (PLAYER_ACTIONS.putIfAbsent(channel, action) != null) {
            throw DesktopRegistrationScope.conflict("Player action already registered for " + channel);
        }
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopServerApi.class) {
                PLAYER_ACTIONS.remove(channel, action);
            }
        });
    }

    public static synchronized @Nullable BiConsumer<ServerPlayer, byte[]> findPlayerPayload(ResourceLocation channel) {
        return PLAYER_ACTIONS.get(channel);
    }

    /** Bind an authenticated action on sortable storage menus. Core owns the actual slot changes. */
    public static synchronized void registerStorageAction(ResourceLocation channel, DesktopStorageAction resolver) {
        Objects.requireNonNull(channel);
        Objects.requireNonNull(resolver);
        if (PAYLOAD_HANDLERS.values().stream().anyMatch(map -> map.containsKey(channel))
                || NATIVE_PAYLOAD_HANDLERS.values().stream().anyMatch(map -> map.containsKey(channel))
                || STORAGE_ACTIONS.putIfAbsent(channel, resolver) != null) {
            throw DesktopRegistrationScope.conflict("Storage action channel already in use: " + channel);
        }
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopServerApi.class) {
                STORAGE_ACTIONS.remove(channel, resolver);
            }
        });
    }

    public static synchronized @Nullable DesktopStorageAction findStorageAction(ResourceLocation channel) {
        return STORAGE_ACTIONS.get(channel);
    }

    public static synchronized <T extends AbstractContainerMenu, S> void registerWindow(
        MenuType<T> menuType,
        DesktopServerWindowHandler<T, S> handler
    ) {
        Objects.requireNonNull(menuType, "menuType");
        Objects.requireNonNull(handler, "handler");
        if (WINDOW_HANDLERS.containsKey(menuType)) {
            throw DesktopRegistrationScope.conflict("Server window already registered for " + menuType);
        }
        replaceWindow(menuType, handler);
    }

    public static synchronized <T extends AbstractContainerMenu, S> void replaceWindow(
        MenuType<T> menuType, DesktopServerWindowHandler<T, S> handler
    ) {
        Objects.requireNonNull(menuType, "menuType");
        Objects.requireNonNull(handler, "handler");
        DesktopServerWindowHandler<?, ?> previous = WINDOW_HANDLERS.put(menuType, handler);
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopServerApi.class) {
                if (WINDOW_HANDLERS.get(menuType) != handler) return;
                if (previous == null) WINDOW_HANDLERS.remove(menuType);
                else WINDOW_HANDLERS.put(menuType, previous);
            }
        });
    }

    public static synchronized <T extends AbstractContainerMenu> void registerPayload(
        MenuType<T> menuType,
        ResourceLocation channel,
        DesktopServerPayloadHandler<T> handler
    ) {
        registerPayload(PAYLOAD_HANDLERS,menuType,channel,handler);
    }

    /** Adds an authenticated action to a native template without replacing its original opening transport. */
    public static synchronized <T extends AbstractContainerMenu> void registerNativePayload(
        MenuType<T> menuType, ResourceLocation channel, DesktopServerPayloadHandler<T> handler
    ) {
        registerPayload(NATIVE_PAYLOAD_HANDLERS,menuType,channel,handler);
    }

    private static <T extends AbstractContainerMenu> void registerPayload(
        Map<MenuType<?>,Map<ResourceLocation,DesktopServerPayloadHandler<?>>> registry,
        MenuType<T> menuType,ResourceLocation channel,DesktopServerPayloadHandler<T> handler
    ) {
        Objects.requireNonNull(menuType, "menuType");
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(handler, "handler");
        if (STORAGE_ACTIONS.containsKey(channel) || findPayloadHandler(menuType,channel)!=null) {
            throw DesktopRegistrationScope.conflict("Server payload already registered for " + menuType + " / " + channel);
        }
        Map<ResourceLocation, DesktopServerPayloadHandler<?>> handlers =
            registry.computeIfAbsent(menuType, ignored -> new LinkedHashMap<>());
        handlers.put(channel, handler);
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopServerApi.class) {
                handlers.remove(channel, handler);
                if (handlers.isEmpty()) registry.remove(menuType, handlers);
            }
        });
    }

    public static synchronized <T extends AbstractContainerMenu, P> void registerPayload(
        MenuType<T> menuType,
        ResourceLocation channel,
        StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
        DesktopTypedServerPayloadHandler<T, P> handler
    ) {
        Objects.requireNonNull(menuType, "menuType");
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(codec, "codec");
        Objects.requireNonNull(handler, "handler");
        registerPayload(menuType, channel, context ->
            handler.handle(context, DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data()))
        );
    }

    @SuppressWarnings("unchecked")
    public static synchronized @Nullable DesktopServerPayloadHandler<AbstractContainerMenu> findPayloadHandler(MenuType<?> menuType, ResourceLocation channel) {
        Map<ResourceLocation, DesktopServerPayloadHandler<?>> handlers = PAYLOAD_HANDLERS.get(menuType);
        var handler=handlers==null?null:handlers.get(channel);
        if(handler==null){handlers=NATIVE_PAYLOAD_HANDLERS.get(menuType);handler=handlers==null?null:handlers.get(channel);}
        return (DesktopServerPayloadHandler<AbstractContainerMenu>) handler;
    }

    @SuppressWarnings("unchecked")
    public static synchronized @Nullable DesktopServerWindowHandler<AbstractContainerMenu, Object> findWindowHandler(MenuType<?> menuType) {
        return (DesktopServerWindowHandler<AbstractContainerMenu, Object>) WINDOW_HANDLERS.get(menuType);
    }

    /** Serializes data for the client menu factory when normal menu opening is captured. */
    public static synchronized <T extends AbstractContainerMenu> void registerOpeningData(MenuType<T> type, OpeningDataWriter<T> writer) {
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(writer, "writer");
        if (OPENING_DATA.putIfAbsent(type, writer) != null) {
            throw DesktopRegistrationScope.conflict("Opening data writer already registered for " + type);
        }
        DesktopRegistrationScope.onRollback(() -> {
            synchronized (DesktopServerApi.class) { OPENING_DATA.remove(type, writer); }
        });
    }

    @SuppressWarnings("unchecked")
    public static synchronized @Nullable OpeningDataWriter<AbstractContainerMenu> findOpeningDataWriter(MenuType<?> type) {
        return (OpeningDataWriter<AbstractContainerMenu>) OPENING_DATA.get(type);
    }

    @FunctionalInterface
    public interface OpeningDataWriter<T extends AbstractContainerMenu> {
        void write(net.minecraft.server.level.ServerPlayer player, T menu, net.minecraft.network.RegistryFriendlyByteBuf buffer);
    }

    /** Checks both registration and mod-specific per-instance eligibility. */
    public static boolean supportsWindow(net.minecraft.server.level.ServerPlayer player, AbstractContainerMenu menu) {
        if (!hasWindowSupport(menu.getType())) return false;
        DesktopServerWindowHandler<AbstractContainerMenu, Object> handler = findWindowHandler(menu.getType());
        try {
            return handler == null || handler.supports(player, menu);
        } catch (RuntimeException failure) {
            com.salts_inventory_update.api.integration.DesktopDiagnostics.report(
                com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR,
                String.valueOf(menu.getType()), "supports-window", "Eligibility check failed; using normal UI", failure);
            return false;
        }
    }

    public static synchronized boolean hasWindowSupport(MenuType<?> menuType) {
        return WINDOW_HANDLERS.containsKey(menuType) || PAYLOAD_HANDLERS.containsKey(menuType);
    }
}
