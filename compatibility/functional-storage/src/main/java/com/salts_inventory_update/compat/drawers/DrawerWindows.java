package com.salts_inventory_update.compat.drawers;

import com.buuz135.functionalstorage.block.tile.ControllableDrawerTile;
import com.hrznstudio.titanium.container.BasicAddonContainer;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.titanium.TitaniumWindows;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class DrawerWindows {
    private DrawerWindows() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("functionalstorage", DrawerWindows::install));
    }

    public static boolean owns(AbstractContainerMenu menu) {
        return menu instanceof BasicAddonContainer addon && addon.getProvider() instanceof ControllableDrawerTile<?>;
    }

    static synchronized MenuType<?> install() {
        DrawerVersion.installArmory();
        return TitaniumWindows.install();
    }
}
