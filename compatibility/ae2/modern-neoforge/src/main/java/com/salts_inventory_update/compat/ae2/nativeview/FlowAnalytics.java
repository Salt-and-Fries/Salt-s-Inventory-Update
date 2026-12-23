package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

/**
 * The native snapshot service posts its work back to the server thread.
 * Keep its request tracker, registry codec and scheduling, binding both the
 * request and the deferred reply to the original desktop session.
 */
public final class FlowAnalytics {
    private static final String FLOW = "com.ultramega.appliedflowanalytics.";
    private static final String STATE = FLOW + "network.MenuState";
    private static final String MENU = FLOW + "container.FlowTerminalContainerMenu";
    private static final String SCREEN = FLOW + "screen.FlowTerminalScreen";

    private FlowAnalytics() {}

    /** Leave the authored 190-pixel resource banner clear on the graph page. */
    static int controlGap(Object screen) {
        return SCREEN.equals(screen.getClass().getName()) ? 1 : 3;
    }

    /** AbstractFlowPartMenu sends client changes directly to NeoForge.
     * Replies already go through AE2's matching sendPacketToClient path. */
    public static boolean routeConfig(CustomPacketPayload payload) {
        if (!(payload instanceof appeng.core.network.bidirectional.ConfigValuePacket packet)
                || !(MenuPacketScope.current() instanceof AEBaseMenu menu) || menu.desktopSyncId() == null)
            return false;
        String name = menu.getClass().getName();
        if (!name.equals(FLOW + "container.FlowMonitorContainerMenu")
                && !name.equals(FLOW + "container.FlowLevelEmitterContainerMenu")) return false;
        menu.sendPacketToServer(packet);
        return true;
    }

    // Neither the optional message class nor the client screen is linked at
    // startup on installations without the addon.
    private static final class Native {
        static final Class<?> STATE_TYPE;
        static final CustomPacketPayload.Type<?> CHANNEL;
        static final StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload> CODEC;
        static final Constructor<?> MESSAGE;
        static final Method REQUEST_ID, CONTENTS, HANDLE;

        static {
            try {
                var type = Class.forName(FLOW + "network.MenuStateUpdateMessage");
                STATE_TYPE = Class.forName(STATE);
                CHANNEL = (CustomPacketPayload.Type<?>) type.getField("TYPE").get(null);
                @SuppressWarnings("unchecked")
                var codec = (StreamCodec<RegistryFriendlyByteBuf, CustomPacketPayload>) type.getField("STREAM_CODEC").get(null);
                CODEC = codec;
                MESSAGE = type.getConstructor(int.class, long.class, STATE_TYPE);
                REQUEST_ID = type.getMethod("requestId");
                CONTENTS = type.getMethod("state");
                HANDLE = type.getMethod("handleServer", ServerPlayer.class);
            } catch (ReflectiveOperationException failure) {
                throw new ExceptionInInitializerError(failure);
            }
        }

        static CustomPacketPayload message(AEBaseMenu menu, long id, Object state) {
            try {
                return (CustomPacketPayload) MESSAGE.newInstance(menu.containerId, id, state);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot create a Flow terminal update", failure);
            }
        }
    }

    public static void register(MenuType<AEBaseMenu> type) {
        if (!"appliedflowanalytics:flow_terminal".equals(String.valueOf(BuiltInRegistries.MENU.getKey(type)))) return;
        DesktopServerApi.registerPayload(type, Native.CHANNEL.id(), request -> {
            var player = request.player();
            var menu = request.menu();
            if (!menu.getClass().getName().equals(MENU) || !menu.stillValid(player)) {
                request.reject("Flow terminal is no longer valid");
                return;
            }
            var message = DesktopPayloadCodecs.decode(player.registryAccess(), Native.CODEC, request.data());
            try {
                var state = Native.CONTENTS.invoke(message);
                String kind = state.getClass().getName();
                if (!kind.equals(STATE + "$SnapshotRequest") && !kind.equals(STATE + "$DetailedRequest")) {
                    request.reject("Expected a Flow snapshot request");
                    return;
                }
                // Use only the menu authenticated by the desktop, never an id supplied by the client.
                var bound = Native.message(menu, (long) Native.REQUEST_ID.invoke(message), state);
                DesktopSessions.withSessionTransition(player, request.sessionId(), () -> {
                    try {
                        Native.HANDLE.invoke(bound, player);
                    } catch (ReflectiveOperationException failure) {
                        throw new IllegalStateException("Cannot request a Flow snapshot", failure);
                    }
                });
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read a Flow request", failure);
            }
        });
    }

    public static Runnable scopedTask(ServerPlayer player, Runnable action) {
        var owner = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (owner == null || !owner.getClass().getName().equals(MENU)
                || !DesktopSessions.hasActiveSessionTransition(player)) return action;
        int session = DesktopSessions.activeNetworkSessionId(player);
        // The session can be closed or rebound before the native task runs.
        return () -> DesktopSessions.withSessionTransition(player, session, () -> {
            if (player.containerMenu == owner) action.run();
        });
    }

    public static boolean send(AEBaseMenu menu, Player player, long requestId, Object state) {
        if (menu.desktopSyncId() == null || menu.getPlayer() != player) return false;
        if (player instanceof ServerPlayer server) {
            if (DesktopSessions.activeNetworkMenu(server).orElse(null) != menu) return false;
            int session = DesktopSessions.activeNetworkSessionId(server);
            var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(1024, AddonUpdateFragments.MAX_BYTES), player.registryAccess());
            try {
                Native.CODEC.encode(buffer, Native.message(menu, requestId, state));
                byte[] bytes = new byte[buffer.readableBytes()];
                buffer.readBytes(bytes);
                AddonUpdateFragments.send(bytes, part -> DesktopSessions.sendSessionPayload(server, session, Native.CHANNEL.id(), part));
            } finally {
                buffer.release();
            }
        } else {
            if (MenuPacketScope.current() != menu) return false;
            var bytes = DesktopPayloadCodecs.encode(player.registryAccess(), Native.CODEC, Native.message(menu, requestId, state));
            AEWindow.queueExtendedPayload(menu, Native.CHANNEL.id(), bytes, null);
        }
        return true;
    }

    static boolean receive(AEBaseMenu menu, Object screen, Object channel, byte[] part) {
        if (!screen.getClass().getName().equals(SCREEN) || !channel.equals(Native.CHANNEL.id())) return false;
        AddonUpdateFragments.receive(screen, part, data -> {
            var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), menu.getPlayer().registryAccess());
            try {
                var message = Native.CODEC.decode(buffer);
                if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Flow snapshot data");
                var contents = Native.CONTENTS.invoke(message);
                var requestId = Native.REQUEST_ID.invoke(message);
                var update = screen.getClass().getMethod("updateMenuState", long.class, Native.STATE_TYPE);
                MenuPacketScope.run(menu, () -> {
                    try {
                        update.invoke(screen, requestId, contents);
                    } catch (ReflectiveOperationException failure) {
                        throw new IllegalStateException("Cannot apply a Flow snapshot", failure);
                    }
                });
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read a Flow snapshot", failure);
            } finally {
                buffer.release();
            }
        });
        return true;
    }
}
