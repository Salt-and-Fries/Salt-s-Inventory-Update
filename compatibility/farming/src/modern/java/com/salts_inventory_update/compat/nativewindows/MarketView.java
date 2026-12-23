package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.compat.SessionFragments;
import io.netty.buffer.Unpooled;
import net.blay09.mods.farmingforblockheads.client.gui.screen.MarketScreen;
import net.blay09.mods.farmingforblockheads.menu.MarketMenu;
import net.blay09.mods.farmingforblockheads.network.MarketCategoriesMessage;
import net.blay09.mods.farmingforblockheads.network.MarketPlaceRecipeMessage;
import net.blay09.mods.farmingforblockheads.network.MarketRecipesMessage;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class MarketView extends FarmWindows.Market {
    private final SessionFragments stream = new SessionFragments();

    @Override public void closed(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        stream.clear();
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] fragment) {
        var player = context.minecraft().player;
        if (player == null || !(context.model() instanceof MarketMenu market) || context.sessionId() != market.containerId)
            return;
        if (MarketPlaceRecipeMessage.TYPE.id().equals(channel) && context instanceof DesktopNativeContext<?, ?> nativeContext) {
            var selection = DesktopPayloadCodecs.decode(player.registryAccess(), MarketPlaceRecipeMessage.STREAM_CODEC, fragment);
            if (selection.containerId() == market.containerId)
                ((MarketSessions.Catalog) market).siu$recipes().stream().filter(entry -> entry.id().equals(selection.recipe()))
                        .findFirst().ifPresent(entry -> nativeContext.runNativeAction(screen ->
                                ((MarketScreen) screen).fillGhostRecipe(entry.display())));
            return;
        }
        if (!MarketRecipesMessage.TYPE.id().equals(channel)) return;
        var bytes = stream.receive(fragment);
        if (bytes == null) return;
        var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(bytes), player.registryAccess());
        try {
            var categories = MarketCategoriesMessage.STREAM_CODEC.decode(buffer);
            var recipes = MarketRecipesMessage.STREAM_CODEC.decode(buffer);
            if (buffer.isReadable()) throw new IllegalArgumentException("Trailing market catalog bytes");
            market.setCategories(categories.categories());
            market.setRecipes(recipes.recipes());
        } finally {
            buffer.release();
        }
    }
}
