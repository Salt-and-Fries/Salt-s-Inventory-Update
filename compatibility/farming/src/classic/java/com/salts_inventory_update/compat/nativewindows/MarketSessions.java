package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.blay09.mods.farmingforblockheads.network.MarketPutInBasketMessage;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class MarketSessions {
    private static final StreamCodec<RegistryFriendlyByteBuf, MarketPutInBasketMessage> CODEC =
            StreamCodec.of(MarketPutInBasketMessage::encode, MarketPutInBasketMessage::decode);

    private MarketSessions() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        // Categories are registered on login. Each MarketMenu reconstructs its own
        // filtered recipes from the opening data. Only the selected recipe travels.
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
            var player = context.player();
            if (context.menu().getClass() != MarketMenu.class || context.menu().getType() != type || player.isSpectator()) {
                context.reject("Invalid market session");
                return;
            }
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), CODEC, context.data());
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> MarketPutInBasketMessage.handle(player, packet));
            context.broadcastChanges();
        };
        DesktopServerApi.registerNativePayload(type, MarketPutInBasketMessage.TYPE.id(), handler);
    }
}
