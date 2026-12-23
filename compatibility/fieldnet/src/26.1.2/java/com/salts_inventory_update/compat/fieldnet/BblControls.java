package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.api.NamedRouter;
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
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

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

    static Component title(AbstractContainerMenu menu, Component original, Level level) {
        var title = menu instanceof ImporterExporterMenu hybrid
                ? Component.translatable("gui.routers.importer_exporter.title." + (hybrid.importerSide ? "importer" : "exporter"))
                : original;
        // Keep the publisher's "(custom name)" suffix live, but let the host
        // truncate the whole label against the actual available title bar.
        var pos = position(menu);
        if (pos == null || level == null || !(level.getBlockEntity(pos) instanceof NamedRouter named)) return title;
        String name = named.getRouterName();
        return name.isEmpty() ? title : title.copy().append(" (").append(name).append(")");
    }

    private static boolean endpoint(AbstractContainerMenu menu, BlockPos pos) {
        return pos.equals(position(menu));
    }

    private static BlockPos position(AbstractContainerMenu menu) {
        return switch (menu) {
            case ExporterMenu exporter -> exporter.getBlockPos();
            case ImporterMenu importer -> importer.getBlockPos();
            case ImporterExporterMenu hybrid -> hybrid.getBlockPos();
            case DistributorMenu distributor -> distributor.getBlockPos();
            default -> null;
        };
    }
}
