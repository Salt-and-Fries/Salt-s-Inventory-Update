package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.blay09.mods.farmingforblockheads.network.MarketCategoriesMessage;
import net.blay09.mods.farmingforblockheads.network.MarketPlaceRecipeMessage;
import net.blay09.mods.farmingforblockheads.network.MarketRecipesMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;

public final class MarketSessions {
    public interface Catalog {
        List<RecipeDisplayEntry> siu$recipes();
    }

    private MarketSessions() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
            var player = context.player();
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), MarketPlaceRecipeMessage.STREAM_CODEC, context.data());
            if (!(context.menu() instanceof MarketMenu market) || market.getType() != type || player.isSpectator()
                    || packet.containerId() != market.containerId || !market.containsRecipeDisplayId(packet.recipe())) {
                context.reject("Invalid market selection");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> MarketPlaceRecipeMessage.handle(player, packet));
            context.broadcastChanges();
        };
        DesktopServerApi.registerNativePayload(type, MarketPlaceRecipeMessage.TYPE.id(), handler);
    }

    /** Send the exact categories and displays selected for this player and stall
     * during createMenu. One bounded stream keeps the catalog in publisher order. */
    public static void catalog(ServerPlayer player, int session) {
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (!(menu instanceof MarketMenu market) || market.containerId != session || player.containerMenu != market) return;
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.buffer(256, 16 * 1024 * 1024), player.registryAccess());
        try {
            MarketCategoriesMessage.STREAM_CODEC.encode(buffer, new MarketCategoriesMessage(market.getCategories()));
            MarketRecipesMessage.STREAM_CODEC.encode(buffer, new MarketRecipesMessage(((Catalog) market).siu$recipes()));
            var bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            SessionFragments.send(bytes, part -> DesktopSessions.sendSessionPayload(player, session,
                    MarketRecipesMessage.TYPE.id(), part));
        } finally {
            buffer.release();
        }
    }

    public static boolean ghost(ServerPlayer player, MarketPlaceRecipeMessage selection) {
        var menu = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (!(menu instanceof MarketMenu) || menu != player.containerMenu || menu.containerId != selection.containerId()
                || !DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) return false;
        var data = DesktopPayloadCodecs.encode(player.registryAccess(), MarketPlaceRecipeMessage.STREAM_CODEC, selection);
        return DesktopSessions.sendSessionPayload(player, menu.containerId, MarketPlaceRecipeMessage.TYPE.id(), data);
    }
}
