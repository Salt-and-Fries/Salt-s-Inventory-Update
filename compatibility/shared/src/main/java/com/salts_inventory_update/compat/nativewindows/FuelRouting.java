package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.MenuType;

/** Use Fuel Goes Here's patched native quick-move with the authorized player slot.
 * The menu owns smelting eligibility, the reloadable forced-fuel tag and occupied-slot fallback. */
final class FuelRouting {
    static void install() {
        useNativeTransfer(MenuType.FURNACE);
        useNativeTransfer(MenuType.SMOKER);
        useNativeTransfer(MenuType.BLAST_FURNACE);
    }

    private static <T extends AbstractFurnaceMenu> void useNativeTransfer(MenuType<T> type) {
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<T, Void>() {
            @Override public boolean usesNativePlayerInventoryQuickMove(T menu) { return true; }
        });
    }
}
