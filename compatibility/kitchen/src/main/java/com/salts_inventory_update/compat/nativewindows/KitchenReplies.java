package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import java.util.Map;
import net.blay09.mods.cookingforblockheads.menu.KitchenMenu;
import net.blay09.mods.cookingforblockheads.menu.OvenMenu;
import net.blay09.mods.cookingforblockheads.network.message.*;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Route publisher snapshots only while the exact owning menu is doing network work.
 * Global preferences and favorite lists retain Balm's normal player-wide delivery. */
public final class KitchenReplies {
    private static final Map<String, Reply<?>> REPLIES = Map.of(
            AvailableCraftablesListMessage.TYPE.id().toString(),
            new Reply<>(KitchenMenu.class, AvailableCraftablesListMessage.class, KitchenCodecs.LIST),
            SelectionRecipesListMessage.TYPE.id().toString(),
            new Reply<>(KitchenMenu.class, SelectionRecipesListMessage.class, KitchenCodecs.RECIPES),
            KitchenFeedbackMessage.TYPE.id().toString(),
            new Reply<>(KitchenMenu.class, KitchenFeedbackMessage.class, KitchenCodecs.FEEDBACK),
            ClientboundOvenResultsPacket.TYPE.id().toString(),
            new Reply<>(OvenMenu.class, ClientboundOvenResultsPacket.class, KitchenCodecs.OVEN));

    private KitchenReplies() {}

    private record Reply<P extends CustomPacketPayload>(Class<?> menu, Class<P> packet, StreamCodec<RegistryFriendlyByteBuf, P> codec) {
        // A loaded pack's full recipe list can exceed one desktop message.
        byte[] encode(RegistryAccess registries, CustomPacketPayload payload) {
            var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(256, 16 * 1024 * 1024), registries);
            try {
                codec.encode(buffer, packet.cast(payload));
                var bytes = new byte[buffer.readableBytes()];
                buffer.readBytes(bytes);
                return bytes;
            } finally {
                buffer.release();
            }
        }

        P decode(RegistryAccess registries, byte[] data) {
            var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), registries);
            try {
                var message = codec.decode(buffer);
                if (buffer.isReadable()) throw new IllegalArgumentException("Trailing cooking snapshot bytes");
                return message;
            } finally {
                buffer.release();
            }
        }
    }

    public static boolean route(ServerPlayer player, CustomPacketPayload payload) {
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (menu == null) return false;
        var channel = payload.type().id();
        var reply = REPLIES.get(channel.toString());
        if (reply == null || menu.getClass() != reply.menu || payload.getClass() != reply.packet) return false;
        int session = DesktopSessions.activeNetworkSessionId(player);
        if (session != menu.containerId || !DesktopSessions.hasOpenSessionMatching(player, owner -> owner == menu)) return false;
        SessionFragments.send(reply.encode(player.registryAccess(), payload),
                fragment -> DesktopSessions.sendSessionPayload(player, session, channel, fragment));
        return true;
    }

    static CustomPacketPayload decode(RegistryAccess registries, AbstractContainerMenu menu,
            SessionFragments stream, String channel, byte[] fragment) {
        var reply = REPLIES.get(channel);
        if (reply == null || menu.getClass() != reply.menu) return null;
        var data = stream.receive(fragment);
        return data == null ? null : reply.decode(registries, data);
    }
}
