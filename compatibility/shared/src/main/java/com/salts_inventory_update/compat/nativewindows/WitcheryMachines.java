package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

/** The Fabric wheel has a different registry name. Both generations open
 * each machine from a position and keep all their own slot policies. */
enum WitcheryMachines {
    OVEN("oven_menu"), DISTILLERY("distillery_menu"),
    WHEEL("spinning_wheel"), FABRIC_WHEEL("spinning_wheel_menu");

    static final String MOD = "witchery";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    final String id;

    WitcheryMachines(String path) {
        id = MOD + ":" + path;
    }

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        if (!DesktopEnvironment.isModLoaded(MOD)) return;
        CompatibilityRegistrations.register(MOD, () -> {
            for (var trader : WitcheryTraders.values()) trader.bind();
            for (var machine : values()) {
                var type = NativeMenuSupport.type(machine.id);
                if (type == null || !BOUND.add(type)) continue;
                NativeMenuSupport.bindNative(type, true);
                DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            }
        });
    }
}
