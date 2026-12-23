package com.salts_inventory_update.compat.drawers;

import com.buuz135.functionalstorage.block.tile.ControllableDrawerTile;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

public final class DrawerWindows {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private DrawerWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("functionalstorage", DrawerWindows::install));
    }

    static boolean owns(AbstractContainerMenu menu) {
        return menu instanceof BasicAddonContainer addon && addon.getProvider() instanceof ControllableDrawerTile<?>;
    }

    static synchronized MenuType<?> install() {
        DrawerVersion.installArmory();
        var type = NativeMenuSupport.type("titanium:addon_container");
        if (type != null && BOUND.add(type)) {
            // Other Titanium consumers share this menu. Retain the default
            // policy for every provider outside the drawer family.
            DesktopMenuBindings.register(type, menu -> menu.slots.size(), false, null, null,
                    new DesktopMenuBindings.GesturePolicy() {
                        @Override public boolean useNativeQuickMove(AbstractContainerMenu menu) {
                            return owns(menu);
                        }
                        @Override public boolean allowsTargetedQuickMoveSource(AbstractContainerMenu menu, Slot slot) {
                            return !owns(menu);
                        }
                    });
        }
        return type;
    }
}
