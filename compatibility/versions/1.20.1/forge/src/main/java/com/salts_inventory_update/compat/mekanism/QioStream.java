package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.mekanism.mixin.QioUpdateAccess;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.nio.ByteBuffer;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.lib.inventory.HashedItem.UUIDAwareHashedItem;
import mekanism.common.network.to_client.PacketQIOItemViewerGuiSync;
import mekanism.common.content.qio.QIOGlobalItemLookup;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

/** Send the native viewer codec in ordered session-sized pieces. Decode and sort only once per update. */
final class QioStream {
    private static final int PART = DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES - Integer.BYTES;
    private static final int LIMIT = 64 * 1024 * 1024;
    private ByteBuffer pending;
    private boolean initialized;

    static void initial(QioDashboard.Viewer viewer) {
        var frequency = viewer.frequency();
        var items = new Object2LongOpenHashMap<UUIDAwareHashedItem>(frequency.getItemDataMap().size());
        frequency.getItemDataMap().forEach((type, data) -> items.put(
                new UUIDAwareHashedItem(type, QIOGlobalItemLookup.INSTANCE.getOrTrackUUID(type)), data.getCount()));
        viewer.update(PacketQIOItemViewerGuiSync.batch(items, frequency.getTotalItemCountCapacity(), frequency.getTotalItemTypeCapacity()));
    }

    static void send(ServerPlayer player, int session, PacketQIOItemViewerGuiSync update) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer(256, LIMIT));
        try {
            update.encode(buffer);
            int length = buffer.readableBytes();
            while (buffer.isReadable()) {
                int count = Math.min(PART, buffer.readableBytes());
                var message = ByteBuffer.allocate(Integer.BYTES + count);
                message.putInt(length);
                buffer.readBytes(message);
                if (!DesktopSessions.sendSessionPayload(player, session, MachinePackets.channel(PacketQIOItemViewerGuiSync.class), message.array())) return;
            }
        } finally {
            buffer.release();
        }
    }

    void receive(QIOItemViewerContainer menu, byte[] data) {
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
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(part));
        try {
            var update = (QioUpdateAccess) PacketQIOItemViewerGuiSync.decode(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing QIO update bytes");
            if (!initialized) {
                menu.handleBatchUpdate(update.siu$items(), update.siu$countCapacity(), update.siu$typeCapacity());
                initialized = true;
            } else menu.handleUpdate(update.siu$items(), update.siu$countCapacity(), update.siu$typeCapacity());
        } finally {
            buffer.release();
        }
    }
}
