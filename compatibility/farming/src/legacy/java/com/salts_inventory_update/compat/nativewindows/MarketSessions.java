package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.blay09.mods.farmingforblockheads.network.MarketListMessage;
import net.blay09.mods.farmingforblockheads.network.MarketSelectMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class MarketSessions {
    static final ResourceLocation SELECT = new ResourceLocation("salts_inventory_compat", "market/select");
    static final ResourceLocation LIST = new ResourceLocation("salts_inventory_compat", "market/list");

    private MarketSessions() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
            var player = context.player();
            if (context.menu().getClass() != MarketMenu.class || context.menu().getType() != type || player.isSpectator()) {
                context.reject("Invalid market session");
                return;
            }
            var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                var message = MarketSelectMessage.decode(data);
                if (data.isReadable()) {
                    context.reject("Trailing market selection bytes");
                    return;
                }
                DesktopSessions.withSessionTransition(player, context.sessionId(),
                        () -> MarketSelectMessage.handle(player, message));
                context.broadcastChanges();
            } finally {
                data.release();
            }
        };
        DesktopServerApi.registerNativePayload(type, SELECT, handler);
    }

    static byte[] encode(Consumer<FriendlyByteBuf> write) {
        var data = new FriendlyByteBuf(Unpooled.buffer(256, 16 * 1024 * 1024));
        try {
            write.accept(data);
            byte[] bytes = new byte[data.readableBytes()];
            data.readBytes(bytes);
            return bytes;
        } finally {
            data.release();
        }
    }

    public static boolean route(ServerPlayer player, Object message) {
        if (!(message instanceof MarketListMessage list)) return false;
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        int session = DesktopSessions.activeNetworkSessionId(player);
        if (menu == null || menu.getClass() != MarketMenu.class || menu.containerId != session
                || !DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) return false;
        var data = encode(buf -> MarketListMessage.encode(list, buf));
        SessionFragments.send(data, fragment -> DesktopSessions.sendSessionPayload(player, session, LIST, fragment));
        return true;
    }
}
