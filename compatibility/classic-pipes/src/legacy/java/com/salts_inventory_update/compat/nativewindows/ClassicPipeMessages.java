package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.nativewindows.ClassicPipeActions.Binding;
import io.netty.buffer.Unpooled;
import jagm.classicpipes.network.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class ClassicPipeMessages {
    private ClassicPipeMessages() {}

    static final Binding SAMPLE = bind(ServerBoundSetFilterPayload.TYPE, ServerBoundSetFilterPayload.HANDLER);
    static final Binding MATCH = bind(ServerBoundMatchComponentsPayload.TYPE, ServerBoundMatchComponentsPayload.HANDLER);
    static final Binding DEFAULT = bind(ServerBoundDefaultRoutePayload.TYPE, ServerBoundDefaultRoutePayload.HANDLER);
    static final Binding STOCK = bind(ServerBoundActiveStockingPayload.TYPE, ServerBoundActiveStockingPayload.HANDLER);
    static final Binding LEAVE = bind(ServerBoundLeaveOnePayload.TYPE, ServerBoundLeaveOnePayload.HANDLER);
    static final Binding BLOCKING = bind(ServerBoundBlockingModePayload.TYPE, ServerBoundBlockingModePayload.HANDLER);
    static final Binding DIRECTION = bind(ServerBoundSlotDirectionPayload.TYPE, ServerBoundSlotDirectionPayload.HANDLER);
    static final Binding TRANSFER = bind(ServerBoundTransferRecipePayload.TYPE, ServerBoundTransferRecipePayload.HANDLER);
    static final Binding SORT = bind(ServerBoundSortingModePayload.TYPE, ServerBoundSortingModePayload.HANDLER);
    static final Binding REQUEST = bind(ServerBoundRequestPayload.TYPE, ServerBoundRequestPayload.HANDLER);

    static boolean send(ServerPlayer player, int session, byte[] fragment) {
        return DesktopSessions.sendSessionPayload(player, session, ClientBoundItemListPayload.TYPE, fragment);
    }

    static boolean list(Object channel) { return ClientBoundItemListPayload.TYPE.equals(channel); }

    private static <T> Binding bind(ResourceLocation id, SelfHandler<T> handler) {
        return type -> DesktopServerApi.registerNativePayload(type, id,
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var packet = read(handler, context.data());
            ClassicPipeActions.apply(context, packet, () -> handler.handle(packet, context.player()));
        });
    }

    private static <T> T read(SelfHandler<T> handler, byte[] data) {
        var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            var payload = handler.decode(buf);
            if (buf.isReadable()) throw new IllegalArgumentException("Trailing Classic Pipes data");
            return payload;
        } finally {
            buf.release();
        }
    }

    public static <T extends PayloadWrapper<T>> byte[] bytes(T payload) {
        var buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            payload.getHandler().encode(payload, buf);
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return bytes;
        } finally {
            buf.release();
        }
    }

    static byte[] encode(Player player, ClientBoundItemListPayload payload) { return bytes(payload); }

    static ClientBoundItemListPayload decode(Player player, byte[] data) {
        return read(ClientBoundItemListPayload.HANDLER, data);
    }
}
