package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.mekanism.mixin.QioUpdateAccess;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.lib.inventory.HashedItem.UUIDAwareHashedItem;
import mekanism.common.network.to_client.PacketQIOItemViewerGuiSync;
import mekanism.common.content.qio.QIOGlobalItemLookup;
import net.minecraft.network.FriendlyByteBuf;

/** Send the native viewer codec in ordered session-sized pieces. Decode and sort only once per update. */
public final class QioStream {
    private final OrderedFrames frames = new OrderedFrames();
    private boolean initialized;

    static void initial(QioDashboard.Viewer viewer) {
        var frequency = viewer.frequency();
        var items = new Object2LongOpenHashMap<UUIDAwareHashedItem>(frequency.getItemDataMap().size());
        frequency.getItemDataMap().forEach((type, data) -> items.put(
                new UUIDAwareHashedItem(type, QIOGlobalItemLookup.INSTANCE.getOrTrackUUID(type)), data.getCount()));
        send(viewer, PacketQIOItemViewerGuiSync.batch(items, frequency.getTotalItemCountCapacity(), frequency.getTotalItemTypeCapacity()));
    }

    public static void send(QioDashboard.Viewer viewer, PacketQIOItemViewerGuiSync update) {
        var player = viewer.player();
        int session = viewer.sessionId();
        var buffer = new FriendlyByteBuf(Unpooled.buffer(256, OrderedFrames.LIMIT));
        try {
            update.encode(buffer);
            var channel = MachinePackets.channel(PacketQIOItemViewerGuiSync.class);
            OrderedFrames.send(buffer.nioBuffer(), bytes -> DesktopSessions.sendSessionPayload(player, session, channel, bytes));
        } finally {
            buffer.release();
        }
    }

    void receive(QIOItemViewerContainer menu, byte[] data) {
        var part = frames.accept(data);
        if (part == null) return;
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
