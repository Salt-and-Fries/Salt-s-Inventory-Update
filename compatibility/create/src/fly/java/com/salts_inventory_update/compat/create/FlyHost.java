package com.salts_inventory_update.compat.create;

import net.minecraft.world.inventory.MenuType;

/** State belongs to this menu, including the client screen created alongside it. */
public interface FlyHost {
    void siu$attach(MenuType<?> type, Object screen);
    Object siu$screen();
}
