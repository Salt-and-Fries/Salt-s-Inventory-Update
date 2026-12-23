package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import me.almana.logisticsnetworks.menu.ClipboardMenu;
import me.almana.logisticsnetworks.menu.FilterMenu;
import me.almana.logisticsnetworks.menu.NodeMenu;
import me.almana.logisticsnetworks.network.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Vanilla replies target the current global screen. Keep the publisher's codecs,
 * but route replies only to the live editor that issued the request. */
public final class LogisticsUpdates {
    private LogisticsUpdates() {}

    public static boolean capture(ServerPlayer player, Object packet) {
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (menu == null || menu != player.containerMenu) return false;
        boolean accepts;
        if (packet instanceof SyncNetworkListPayload || packet instanceof SyncNetworkLabelsPayload)
            accepts = menu instanceof ClipboardMenu || menu instanceof NodeMenu;
        else if (packet instanceof SyncChannelListPayload) accepts = menu instanceof ClipboardMenu;
        else if (packet instanceof SyncStorageUpgradeCatalogPayload catalog)
            accepts = menu instanceof NodeMenu node && node.getNodeId() == catalog.entityId()
                    && node.containerId == catalog.containerId();
        else if (packet instanceof SyncFilterScanResultPayload)
            accepts = menu instanceof FilterMenu filter && filter.canScanAttachedStorage();
        else return false;
        if (!accepts) return false;
        send(player, DesktopSessions.activeNetworkSessionId(player), packet);
        return true;
    }

    static void send(ServerPlayer player, int session, Object packet) {
        var buffer = LogisticsWire.buffer(Unpooled.buffer(), player);
        try {
            if (packet instanceof SyncNetworkListPayload p) {
                buffer.writeByte(1);
                SyncNetworkListPayload.STREAM_CODEC.encode(buffer, p);
            } else if (packet instanceof SyncNetworkLabelsPayload p) {
                buffer.writeByte(2);
                SyncNetworkLabelsPayload.STREAM_CODEC.encode(buffer, p);
            } else if (packet instanceof SyncChannelListPayload p) {
                buffer.writeByte(3);
                SyncChannelListPayload.STREAM_CODEC.encode(buffer, p);
            } else if (packet instanceof SyncStorageUpgradeCatalogPayload p) {
                buffer.writeByte(4);
                SyncStorageUpgradeCatalogPayload.STREAM_CODEC.encode(buffer, p);
            } else if (packet instanceof SyncFilterScanResultPayload p) {
                buffer.writeByte(5);
                SyncFilterScanResultPayload.STREAM_CODEC.encode(buffer, p);
            } else if (packet instanceof SyncChannelDataPayload p) {
                buffer.writeByte(6);
                SyncChannelDataPayload.STREAM_CODEC.encode(buffer, p);
            } else LogisticsWire.encodeDeferred(buffer, packet);
            byte[] data = new byte[buffer.readableBytes()];
            buffer.readBytes(data);
            SessionFragments.send(data, part -> DesktopSessions.sendSessionPayload(player, session,
                    SyncNetworkListPayload.TYPE.id(), part));
        } finally {
            buffer.release();
        }
    }

    static Object decode(Player player, byte[] data) {
        var buffer = LogisticsWire.buffer(Unpooled.wrappedBuffer(data), player);
        try {
            int id = buffer.readUnsignedByte();
            Object packet = switch (id) {
                case 1 -> SyncNetworkListPayload.STREAM_CODEC.decode(buffer);
                case 2 -> SyncNetworkLabelsPayload.STREAM_CODEC.decode(buffer);
                case 3 -> SyncChannelListPayload.STREAM_CODEC.decode(buffer);
                case 4 -> SyncStorageUpgradeCatalogPayload.STREAM_CODEC.decode(buffer);
                case 5 -> SyncFilterScanResultPayload.STREAM_CODEC.decode(buffer);
                case 6 -> SyncChannelDataPayload.STREAM_CODEC.decode(buffer);
                default -> LogisticsWire.decodeDeferred(id, buffer);
            };
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing logistics data");
            return packet;
        } finally {
            buffer.release();
        }
    }
}
