package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class QuarryPlatform {
    static final String BASE = "quarry_module";
    static void bind(MenuType<AbstractContainerMenu> type) {
        // The module rack only accepts native inventory gestures.
    }
}
