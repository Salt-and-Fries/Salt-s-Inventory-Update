package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Route a validated physical slot through the menu's full QUICK_MOVE click.
 * A partially filled fuel stack can take some logs, then Fuel Goes Here re-evaluates
 * the remainder as smelting input on the next quickMoveStack call in that click. */
final class FuelRouting {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final DesktopMenuBindings.GesturePolicy NATIVE = new DesktopMenuBindings.GesturePolicy() {
        @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) { return true; }
    };

    static void install() {
        for (var type : java.util.List.of(MenuType.FURNACE, MenuType.SMOKER, MenuType.BLAST_FURNACE))
            bind(type);
    }

    static void bind(MenuType<?> type) {
        if (type != null && BOUND.add(type))
            DesktopMenuBindings.register(type, menu -> menu.slots.size(), false, null, null, NATIVE);
    }
}
