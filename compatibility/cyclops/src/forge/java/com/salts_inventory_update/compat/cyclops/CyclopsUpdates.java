package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.OrderedFrames;
import io.netty.buffer.Unpooled;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;

public final class CyclopsUpdates {
    private static final Map<Key, Supplier<? extends PacketBase>> REPLIES = new ConcurrentHashMap<>();
    static final ResourceLocation VALUES = CyclopsWire.channel(new ValueNotifyPacket());

    private record Key(MenuType<?> menu, ResourceLocation channel) {}

    private CyclopsUpdates() {}

    static void allow(MenuType<?> menu, Supplier<? extends PacketBase> factory) {
        REPLIES.put(new Key(menu, CyclopsWire.channel(factory.get())), factory);
    }

    public record Viewer(ServerPlayer owner, int session, MenuType<?> type) {
        public void value(ServerPlayer recipient, ValueNotifyPacket update) {
            if (recipient != owner) throw new IllegalStateException("Unexpected Cyclops value recipient");
            DesktopSessions.sendSessionPayload(owner, session, VALUES, CyclopsWire.encode(update));
        }

        public void send(ServerPlayer recipient, Object message) {
            if (recipient != owner || !(message instanceof PacketBase packet))
                throw new IllegalStateException("Unexpected Cyclops reply for " + type);
            var id = CyclopsWire.channel(packet);
            if (!REPLIES.containsKey(new Key(type, id)))
                throw new IllegalStateException("Unexpected Cyclops reply " + id);
            // A network observer may report from its serializer thread.
            var server = owner.getServer();
            if (server != null) server.execute(() -> {
                var buf = new FriendlyByteBuf(Unpooled.buffer(256, OrderedFrames.LIMIT));
                try {
                    packet.encode(buf);
                    OrderedFrames.send(buf.nioBuffer(), data -> DesktopSessions.sendSessionPayload(owner, session, id, data));
                } finally {
                    buf.release();
                }
            });
        }
    }

    public interface Listener {
        Viewer siu$viewer();
    }

    public interface Reply {
        void siu$address(AbstractContainerMenu menu);
    }

    static void receive(AbstractContainerMenu menu, Player player, OrderedFrames frames, ResourceLocation id, byte[] data) {
        var factory = REPLIES.get(new Key(menu.getType(), id));
        if (factory == null) return;
        var part = frames.accept(data);
        if (part == null) return;
        var packet = CyclopsWire.read(new FriendlyByteBuf(Unpooled.wrappedBuffer(part)), factory);
        ((Reply) packet).siu$address(menu);
        packet.actionClient(player.level(), player);
    }
}
