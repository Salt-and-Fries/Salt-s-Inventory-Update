package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Only opted-in Cucumber menus expose their block position and wrapped slots. */
public final class CucumberMenus {
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private CucumberMenus() {}

    public static boolean hosted(MenuType<?> type) { return INSTALLED.contains(type); }

    static synchronized MenuType<AbstractContainerMenu> bind(String id, DesktopMenuBindings.SlotAccess slots) {
        var type = NativeMenuSupport.type(id);
        if (type == null || !INSTALLED.add(type)) return null;
        NativeMenuSupport.bindNative(type, true, slots, null);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        return type;
    }
}
