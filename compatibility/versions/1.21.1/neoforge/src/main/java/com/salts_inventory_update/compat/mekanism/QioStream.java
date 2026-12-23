package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.compat.OrderedFrames;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.mekanism.mixin.QioUpdateAccess;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.lib.inventory.HashedItem.UUIDAwareHashedItem;
import mekanism.common.network.to_client.qio.PacketUpdateItemViewer;
import net.minecraft.core.RegistryAccess;

/** Send the native viewer codec in ordered session-sized pieces. Decode and sort only once per update. */
public final class QioStream {
    private final OrderedFrames frames = new OrderedFrames();

    static void initial(QioDashboard.Viewer viewer) {
        var frequency = viewer.frequency();
        var items = new Object2LongOpenHashMap<UUIDAwareHashedItem>(frequency.getItemDataMap().size());
        for (var data : frequency.getItemDataMap().values()) {
            items.put(new UUIDAwareHashedItem(data.getItemType(), data.getItemUUID()), data.getCount());
        }
        send(viewer, new PacketUpdateItemViewer(frequency.getTotalItemCountCapacity(), frequency.getTotalItemTypeCapacity(), items));
    }

    public static void send(QioDashboard.Viewer viewer, PacketUpdateItemViewer update) {
        var player = viewer.player();
        int session = viewer.sessionId();
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(256, OrderedFrames.LIMIT), player.registryAccess());
        try {
            PacketUpdateItemViewer.STREAM_CODEC.encode(buffer, update);
            var channel = update.type().id();
            OrderedFrames.send(buffer.nioBuffer(), bytes -> DesktopSessions.sendSessionPayload(player, session, channel, bytes));
        } finally {
            buffer.release();
        }
    }

    void receive(QIOItemViewerContainer menu, RegistryAccess registries, byte[] data) {
        var part = frames.accept(data);
        if (part == null) return;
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
