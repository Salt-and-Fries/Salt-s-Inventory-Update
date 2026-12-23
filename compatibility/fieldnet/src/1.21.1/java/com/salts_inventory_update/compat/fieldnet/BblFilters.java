package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.item.FilterItem;
import com.benbenlaw.routers.networking.packets.FilterItemUpdate;
import com.benbenlaw.routers.screen.ConfigMenu;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

/** Both the 1.2.0 text box and its original packet target the main hand. */
final class BblFilters implements DesktopServerWindowHandler<AbstractContainerMenu, ItemStack> {
    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerWindow(type, new BblFilters());
        DesktopItemSources.register(type, (player, menu) -> {
            var stack = player.getMainHandItem();
            if (!(stack.getItem() instanceof FilterItem)) return null;
            int slot = player.getInventory().selected;
            var item = stack.getItem();
            return new DesktopItemSources.Source(slot, "routers:config_menu/" + slot, stack,
                    candidate -> candidate.is(item));
        });
        var channel = FilterItemUpdate.TYPE.id();
        DesktopServerApi.registerNativePayload(type, channel,
                (DesktopServerPayloadHandler.LatestValue<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !(context.menu() instanceof ConfigMenu)
                    || context.state() != player.getMainHandItem() || !context.menu().stillValid(player)) return;
            var request = DesktopPayloadCodecs.decode(player.registryAccess(), FilterItemUpdate.STREAM_CODEC, context.data());
            // NeoForge executes enqueueWork inline on this server thread. The publisher
            // checks tags against this world's registry and mod IDs against the loader.
            FilterItemUpdate.HANDLER.handle(request, new ServerPayloadContext(player.connection, channel));
            context.broadcastChanges();
        });
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof ConfigMenu && player.getMainHandItem().getItem() instanceof FilterItem;
    }

    @Override public boolean usesNativeOpening() { return true; }

    @Override public ItemStack createState(DesktopServerSessionContext<AbstractContainerMenu, ItemStack> context) {
        return context.player().getMainHandItem();
    }
}
