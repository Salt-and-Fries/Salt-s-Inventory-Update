package com.salts_inventory_update.compat.ironslib;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.redspace.ironslib.transmog.block.transmog_table.TransmogTableMenu;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import java.util.function.Consumer;

public final class IronMenus {
    static final String MOD = "irons_lib";
    static final String TABLE = MOD + ":transmog_menu";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private IronMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register(null));
    }

    static synchronized void register(Consumer<MenuType<AbstractContainerMenu>> extra) {
        DesktopEnvironment.registerIntegration(MOD, () -> {
            var type = NativeMenuSupport.type(TABLE);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.support(type, TransmogTableMenu.class.getName(), false);
            // Equipment and the single work slot never participate in storage sorting.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            if (extra != null) extra.accept(type);
        });
    }
}
