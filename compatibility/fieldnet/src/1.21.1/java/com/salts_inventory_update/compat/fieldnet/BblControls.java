package com.salts_inventory_update.compat.fieldnet;

import com.benbenlaw.routers.block.entity.RouterBlockEntity;
import com.benbenlaw.routers.networking.packets.JEISyncToMenu;
import com.benbenlaw.routers.networking.packets.JEISyncToMenuChemical;
import com.benbenlaw.routers.networking.packets.JEISyncToMenuFluid;
import com.benbenlaw.routers.networking.packets.RouterSwitchTab;
import com.benbenlaw.routers.screen.ConfigMenu;
import com.benbenlaw.routers.screen.RouterExportMenu;
import com.benbenlaw.routers.screen.RouterImportMenu;
import com.benbenlaw.routers.screen.util.GhostSlot;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;

final class BblControls {
    private BblControls() {}

    static Component title(AbstractContainerMenu menu, Component original, Level level) {
        if (menu instanceof ConfigMenu && original.getContents() instanceof TranslatableContents text
                && text.getKey().equals("config_screen") && !Language.getInstance().has(text.getKey()))
            return Component.translatable("screen.routers.config_screen");
        return original;
    }

    static boolean virtual(Slot slot) { return slot instanceof GhostSlot; }

    static void install(String page, MenuType<AbstractContainerMenu> type) {
        if (page.equals("config")) BblFilters.bind(type);
        if (!page.equals("importer") && !page.equals("exporter")) return;
        com.salts_inventory_update.api.server.desktop.DesktopServerApi.registerWindow(type, new RouterContents());
        // Single-sided blocks and the two pages of a combined router share menu IDs.
        // The packaged handler queues another task, then calls doCloseContainer.
        // Keep the sender's menu attached until its replacement is opened.
        BblMenus.route(type, RouterSwitchTab.TYPE, RouterSwitchTab.STREAM_CODEC, (request, context) -> {
                    var player = (ServerPlayer) context.player();
                    var pos = request.importTab() ? ((RouterExportMenu) player.containerMenu).getBlockPos()
                            : ((RouterImportMenu) player.containerMenu).getBlockPos();
                    if (player.level().getBlockEntity(pos) instanceof RouterBlockEntity router)
                        router.openMenu(player, request.importTab());
                },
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
