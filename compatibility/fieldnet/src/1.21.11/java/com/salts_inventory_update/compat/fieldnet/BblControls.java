package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.networking.packets.BackMenu;
import com.benbenlaw.routers.networking.packets.OpenMenu;
import com.benbenlaw.routers.screen.ExporterMenu;
import com.benbenlaw.routers.screen.upgrade.FilterMenu;
import com.salts_inventory_update.compat.fieldnet.mixin.RouterPosition;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

final class BblControls {
    private BblControls() {}

    static boolean virtual(Slot slot) { return CoreFilters.virtual(slot); }

    static void install(String page, MenuType<AbstractContainerMenu> type) {
        switch (page) {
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
