package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.networking.packets.JEISyncToMenu;
import com.benbenlaw.routers.networking.packets.JEISyncToMenuChemical;
import com.benbenlaw.routers.networking.packets.JEISyncToMenuFluid;
import com.benbenlaw.routers.networking.packets.RouterSwitchTab;
import com.benbenlaw.routers.screen.RouterExportMenu;
import com.benbenlaw.routers.screen.RouterImportMenu;
import com.benbenlaw.routers.screen.util.GhostSlot;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

final class BblControls {
    private BblControls() {}

    static Component title(AbstractContainerMenu menu, Component original, Level level) {
        return original;
    }

    static boolean virtual(Slot slot) { return slot instanceof GhostSlot; }

    static void install(String page, MenuType<AbstractContainerMenu> type) {
        if (!page.equals("importer") && !page.equals("exporter")) return;
        // Single-sided blocks and the two pages of a combined router share menu IDs.
        BblMenus.route(type, RouterSwitchTab.TYPE, RouterSwitchTab.STREAM_CODEC, RouterSwitchTab.HANDLER,
                (menu, request) -> request.importTab() ? menu instanceof RouterExportMenu : menu instanceof RouterImportMenu);
        BblMenus.route(type, JEISyncToMenu.TYPE, JEISyncToMenu.STREAM_CODEC, JEISyncToMenu.HANDLER,
                (menu, request) -> BblMenus.matches(menu, request.slot(), GhostSlot.class));
        BblMenus.route(type, JEISyncToMenuFluid.TYPE, JEISyncToMenuFluid.STREAM_CODEC, JEISyncToMenuFluid.HANDLER,
                (menu, request) -> BblMenus.matches(menu, request.slot(), GhostSlot.class));
        if (DesktopEnvironment.isModLoaded("mekanism")) {
            BblMenus.route(type, JEISyncToMenuChemical.TYPE, JEISyncToMenuChemical.STREAM_CODEC,
                    JEISyncToMenuChemical.HANDLER, (menu, request) -> BblMenus.matches(menu, request.slot(), GhostSlot.class));
        }
    }
}
