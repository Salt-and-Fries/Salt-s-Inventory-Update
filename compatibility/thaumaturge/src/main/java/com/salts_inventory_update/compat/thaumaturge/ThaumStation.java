package com.salts_inventory_update.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.registry.TTMenus;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Original panels, including the border and shadow, above the separate player tray. */
enum ThaumStation {
    SPA(TTMenus.SPA, 54, 5, 68, 68),
    SMELTER(TTMenus.SMELTER, 48, 0, 80, 72),
    SPRAYER(TTMenus.POTION_SPRAYER, 28, 4, 136, 136),
    SIPHON(TTMenus.VOID_SIPHON, 69, 21, 38, 38),
    GRINDSTONE(TTMenus.ARCANE_GRINDSTONE, 29, 15, 118, 56),
    WORKBENCH(TTMenus.ARCANE_WORKBENCH, 4, 4, 184, 136),
    DECONSTRUCTION(TTMenus.DECONSTRUCTION_TABLE, 44, 5, 85, 67),
    RESEARCH(TTMenus.RESEARCH_TABLE, 6, 3, 245, 161),
    THAUMATORIUM(TTMenus.THAUMATORIUM, 29, 5, 118, 118),
    GOLEM(TTMenus.GOLEM_BUILDER, 4, 0, 200, 136);

    final DeferredHolder<MenuType<?>, ? extends MenuType<?>> type;
    final int x, y, width, height;

    ThaumStation(DeferredHolder<MenuType<?>, ? extends MenuType<?>> type, int x, int y, int width, int height) {
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    static void bind() {
        for (var station : values()) {
            var menu = station.type.get();
            // The grindstone has no opening data. Every other provider writes
            // the position of its actual tile, including the double table.
            NativeMenuSupport.bindNative(menu, station != GRINDSTONE);
            DesktopMenuBindings.registerStorage(menu, (owner, slot) -> false);
        }
        ThaumActions.bind();
    }
}
