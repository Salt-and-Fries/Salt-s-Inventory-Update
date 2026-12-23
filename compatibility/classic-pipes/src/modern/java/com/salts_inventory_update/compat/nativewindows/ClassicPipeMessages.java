package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.nativewindows.ClassicPipeActions.Binding;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import io.netty.buffer.Unpooled;
import jagm.classicpipes.network.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class ClassicPipeMessages {
    private ClassicPipeMessages() {}

    static boolean send(ServerPlayer player, int session, byte[] fragment) {
        return DesktopSessions.sendSessionPayload(player, session, ClientBoundItemListPayload.TYPE.id(), fragment);
    }

    static boolean list(Object channel) { return ClientBoundItemListPayload.TYPE.id().equals(channel); }

    static final Binding SAMPLE = bind(ServerBoundSetFilterPayload.TYPE, ServerBoundSetFilterPayload.STREAM_CODEC);
    static final Binding MATCH = bind(ServerBoundMatchComponentsPayload.TYPE, ServerBoundMatchComponentsPayload.STREAM_CODEC);
    static final Binding DEFAULT = bind(ServerBoundDefaultRoutePayload.TYPE, ServerBoundDefaultRoutePayload.STREAM_CODEC);
    static final Binding STOCK = bind(ServerBoundActiveStockingPayload.TYPE, ServerBoundActiveStockingPayload.STREAM_CODEC);
    static final Binding LEAVE = bind(ServerBoundLeaveOnePayload.TYPE, ServerBoundLeaveOnePayload.STREAM_CODEC);
    static final Binding BLOCKING = bind(ServerBoundBlockingModePayload.TYPE, ServerBoundBlockingModePayload.STREAM_CODEC);
    static final Binding DIRECTION = bind(ServerBoundSlotDirectionPayload.TYPE, ServerBoundSlotDirectionPayload.STREAM_CODEC);
    static final Binding TRANSFER = bind(ServerBoundTransferRecipePayload.TYPE, ServerBoundTransferRecipePayload.STREAM_CODEC);
    static final Binding SORT = bind(ServerBoundSortingModePayload.TYPE, ServerBoundSortingModePayload.STREAM_CODEC);
    static final Binding REQUEST = bind(ServerBoundRequestPayload.TYPE, ServerBoundRequestPayload.STREAM_CODEC);

    private static <P extends SelfHandler> Binding bind(CustomPacketPayload.Type<P> id,
                                                       StreamCodec<? super RegistryFriendlyByteBuf, P> codec) {
        return type -> DesktopServerApi.registerNativePayload(type, id.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data());
            ClassicPipeActions.apply(context, packet, () -> packet.handle(context.player()));
        });
    }

    // Network snapshots can exceed the single-message payload limit. The desktop
    // transport splits and reassembles these bytes at the session boundary.
    static byte[] encode(Player player, ClientBoundItemListPayload payload) {
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(), player.registryAccess());
        try {
            ClientBoundItemListPayload.STREAM_CODEC.encode(buffer, payload);
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return bytes;
        } finally {
            buffer.release();
        }
    }

    static ClientBoundItemListPayload decode(Player player, byte[] data) {
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(data), player.registryAccess());
        try {
            var payload = ClientBoundItemListPayload.STREAM_CODEC.decode(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing Classic Pipes network items");
            return payload;
        } finally {
            buffer.release();
        }
    }
}
