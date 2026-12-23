package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.mekanism.mixin.QioUpdateAccess;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.nio.ByteBuffer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import mekanism.common.lib.inventory.HashedItem.UUIDAwareHashedItem;
import mekanism.common.network.to_client.qio.PacketUpdateItemViewer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerPlayer;

/** Send the native viewer codec in ordered session-sized pieces. Decode and sort only once per update. */
final class QioStream {
    private static final int PART = DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES - Integer.BYTES;
    private static final int LIMIT = 64 * 1024 * 1024;
    private ByteBuffer pending;

    static void initial(QioDashboard.Viewer viewer) {
        var frequency = viewer.frequency();
        var items = new Object2LongOpenHashMap<UUIDAwareHashedItem>(frequency.getItemDataMap().size());
        for (var data : frequency.getItemDataMap().values()) {
            items.put(new UUIDAwareHashedItem(data.getItemType(), data.getItemUUID()), data.getCount());
        }
        viewer.update(new PacketUpdateItemViewer(frequency.getTotalItemCountCapacity(), frequency.getTotalItemTypeCapacity(), items));
    }

    static void send(ServerPlayer player, int session, PacketUpdateItemViewer update) {
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(256, LIMIT), player.registryAccess());
        try {
            PacketUpdateItemViewer.STREAM_CODEC.encode(buffer, update);
            int length = buffer.readableBytes();
            while (buffer.isReadable()) {
                int count = Math.min(PART, buffer.readableBytes());
                var message = ByteBuffer.allocate(Integer.BYTES + count);
                message.putInt(length);
                buffer.readBytes(message);
                if (!DesktopSessions.sendSessionPayload(player, session, update.type().id(), message.array())) return;
            }
        } finally {
            buffer.release();
        }
    }

    void receive(QIODashboardContainer menu, RegistryAccess registries, byte[] data) {
        var part = ByteBuffer.wrap(data);
        int length = part.getInt();
        if (length <= 0 || length > LIMIT || pending != null && pending.capacity() != length) {
            throw new IllegalArgumentException("Invalid QIO snapshot length");
        }
        if (part.remaining() != Math.min(PART, pending == null ? length : pending.remaining())) {
            throw new IllegalArgumentException("Invalid QIO snapshot part");
        }
        if (pending != null || length > PART) {
            if (pending == null) pending = ByteBuffer.allocate(length);
            pending.put(part);
            if (pending.hasRemaining()) return;
            part = pending.flip();
            pending = null;
        }
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(part), registries);
        try {
            var update = (QioUpdateAccess) PacketUpdateItemViewer.STREAM_CODEC.decode(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing QIO update bytes");
            menu.handleUpdate(update.siu$items(), update.siu$countCapacity(), update.siu$typeCapacity());
        } finally {
            buffer.release();
        }
    }
}
