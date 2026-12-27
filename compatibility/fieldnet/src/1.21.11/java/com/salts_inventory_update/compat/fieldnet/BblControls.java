package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.item.FilterItem;
import com.benbenlaw.routers.networking.packets.BackMenu;
import com.benbenlaw.routers.networking.packets.OpenMenu;
import com.benbenlaw.routers.screen.ConfigMenu;
import com.benbenlaw.routers.screen.ExporterMenu;
import com.benbenlaw.routers.screen.upgrade.FilterMenu;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.compat.fieldnet.mixin.RouterPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

final class BblControls {
    private BblControls() {}

    static Component title(AbstractContainerMenu menu, Component original, Level level) {
        // Routers 1.3.0 omits these keys. Keep resource-pack translations if present.
        if (menu instanceof ConfigMenu && original.getString().equals("screen.routers.config_screen"))
            return Component.translatableWithFallback("screen.routers.config_screen", "Filter Preview");
        if (!(menu instanceof FilterMenu)) return original;
        return switch (original.getString()) {
            case "tooltip.routers.menu.item" -> Component.translatableWithFallback("tooltip.routers.menu.item", "Item Filter");
            case "tooltip.routers.menu.fluid" -> Component.translatableWithFallback("tooltip.routers.menu.fluid", "Fluid Filter");
            case "tooltip.routers.menu.energy" -> Component.translatableWithFallback("tooltip.routers.menu.energy", "Energy");
            default -> original;
        };
    }

    static boolean virtual(Slot slot) { return CoreFilters.virtual(slot); }

    static void install(String page, MenuType<AbstractContainerMenu> type) {
        switch (page) {
            // 1.3.0 previews these unfinished upgrades from the main hand.
            // A different stack must not become the editor's sample.
            case "config" -> DesktopItemSources.register(type, (player, menu) -> {
                var stack = player.getMainHandItem();
                if (!(stack.getItem() instanceof FilterItem item)) return null;
                int slot = player.getInventory().getSelectedSlot();
                return new DesktopItemSources.Source(slot, "routers:config_menu/" + slot, stack, s -> s.is(item));
            });
            case "importer" -> CoreFilters.install(type);
            case "exporter" -> BblMenus.route(type, OpenMenu.TYPE, OpenMenu.STREAM_CODEC, OpenMenu.HANDLER,
                    (menu, request) -> menu instanceof ExporterMenu && menu instanceof RouterPosition source
                            && request.blockPos().equals(source.siu$pos()));
            case "item_filter" -> {
                CoreFilters.install(type);
                BblMenus.route(type, BackMenu.TYPE, BackMenu.STREAM_CODEC, BackMenu.HANDLER,
                        (menu, request) -> menu instanceof FilterMenu && menu instanceof RouterPosition source
                                && request.blockPos().equals(source.siu$pos()));
            }
        }
    }
}
