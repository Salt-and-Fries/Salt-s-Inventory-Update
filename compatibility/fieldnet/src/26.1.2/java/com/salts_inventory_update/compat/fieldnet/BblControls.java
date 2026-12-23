package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.api.screen.IdFilterSlot;
import com.benbenlaw.routers.networking.packets.BackMenu;
import com.benbenlaw.routers.networking.packets.OpenMenu;
import com.benbenlaw.routers.networking.packets.RenameRouter;
import com.benbenlaw.routers.networking.packets.SetFilterSlotById;
import com.benbenlaw.routers.networking.packets.ToggleHybridSide;
import com.benbenlaw.routers.screen.DistributorMenu;
import com.benbenlaw.routers.screen.ExporterMenu;
import com.benbenlaw.routers.screen.ImporterExporterMenu;
import com.benbenlaw.routers.screen.ImporterMenu;
import com.benbenlaw.routers.screen.upgrade.FilterMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

final class BblControls {
    private BblControls() {}

    static boolean virtual(Slot slot) { return CoreFilters.virtual(slot) || slot instanceof IdFilterSlot; }

    static void install(String page, MenuType<AbstractContainerMenu> type) {
        switch (page) {
            case "router_manager" -> ManagerUpdates.install(type);
            case "item_filter" -> {
                CoreFilters.install(type);
                BblMenus.route(type, SetFilterSlotById.TYPE, SetFilterSlotById.STREAM_CODEC, SetFilterSlotById.HANDLER,
                        (menu, request) -> BblMenus.matches(menu, request.slot(), IdFilterSlot.class));
                BblMenus.route(type, BackMenu.TYPE, BackMenu.STREAM_CODEC, BackMenu.HANDLER,
                        (menu, request) -> menu instanceof FilterMenu filter && request.blockPos().equals(filter.blockPos));
            }
            case "exporter", "importer", "importer_exporter", "distributor" -> {
                BblMenus.route(type, RenameRouter.TYPE, RenameRouter.STREAM_CODEC, RenameRouter.HANDLER,
                        (menu, request) -> endpoint(menu, request.pos()));
                BblMenus.route(type, OpenMenu.TYPE, OpenMenu.STREAM_CODEC, OpenMenu.HANDLER,
                        (menu, request) -> endpoint(menu, request.blockPos()) && request.buttonType() != null);
                if (page.equals("importer_exporter")) {
                    BblMenus.route(type, ToggleHybridSide.TYPE, ToggleHybridSide.STREAM_CODEC, ToggleHybridSide.HANDLER,
                            (menu, request) -> endpoint(menu, request.blockPos()));
                }
            }
        }
    }

    private static boolean endpoint(AbstractContainerMenu menu, BlockPos pos) {
        return switch (menu) {
            case ExporterMenu exporter -> pos.equals(exporter.getBlockPos());
            case ImporterMenu importer -> pos.equals(importer.getBlockPos());
            case ImporterExporterMenu hybrid -> pos.equals(hybrid.getBlockPos());
            case DistributorMenu distributor -> pos.equals(distributor.getBlockPos());
            default -> false;
        };
    }
}
