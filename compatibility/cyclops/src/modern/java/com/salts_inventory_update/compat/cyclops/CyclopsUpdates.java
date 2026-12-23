package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.OrderedFrames;
import io.netty.buffer.Unpooled;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;

/** A terminal's network observer may publish after input handling has ended,
 * even on its own serializer thread. Bind it at initialization, then deliver
 * complete messages on the server thread through that original session. */
public final class CyclopsUpdates {
    private static final Map<Key, StreamCodec<RegistryFriendlyByteBuf, ? extends PacketBase<?>>> REPLIES =
            new ConcurrentHashMap<>();

    private record Key(MenuType<?> menu, String channel) {}

    private CyclopsUpdates() {}

    static <P extends PacketBase<?>> void allow(MenuType<?> menu, CustomPacketPayload.Type<P> channel,
                                                StreamCodec<RegistryFriendlyByteBuf, P> codec) {
        REPLIES.put(new Key(menu, channel.id().toString()), codec);
    }

    public record Viewer(ServerPlayer owner, int session, MenuType<?> type) {
        public void value(ServerPlayer recipient, ValueNotifyPacket update) {
            if (recipient != owner) throw new IllegalStateException("Unexpected Cyclops value recipient");
            DesktopSessions.sendSessionPayload(owner, session, ValueNotifyPacket.TYPE.id(),
                    DesktopPayloadCodecs.encode(owner.registryAccess(), ValueNotifyPacket.CODEC, update));
        }

        public void send(ServerPlayer recipient, Object message) {
            if (recipient != owner || !(message instanceof PacketBase<?> packet)
                    || !REPLIES.containsKey(new Key(type, packet.type().id().toString())))
                throw new IllegalStateException("Unexpected Cyclops reply for " + type);
            var server = owner.level().getServer();
            if (server != null) server.execute(() -> {
                var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(256, OrderedFrames.LIMIT), owner.registryAccess());
                try {
                    packet.write(buffer);
                    OrderedFrames.send(buffer.nioBuffer(), bytes ->
                            DesktopSessions.sendSessionPayload(owner, session, packet.type().id(), bytes));
                } finally {
                    buffer.release();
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

    static void receive(AbstractContainerMenu menu, Player player, OrderedFrames frames, String channel, byte[] bytes) {
        var codec = REPLIES.get(new Key(menu.getType(), channel));
        if (codec == null) return;
        var part = frames.accept(bytes);
        if (part == null) return;
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(part), player.registryAccess());
        try {
            var packet = codec.decode(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Cyclops reply bytes");
            ((Reply) packet).siu$address(menu);
            packet.actionClient(player.level(), player);
        } finally {
            buffer.release();
        }
    }
}
