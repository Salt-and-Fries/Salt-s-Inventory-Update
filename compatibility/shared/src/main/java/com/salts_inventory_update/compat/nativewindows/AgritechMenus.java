package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;

/** Each publisher menu reconstructs its own block entity from the opening position. */
enum AgritechMenus {
    BASIC("planter_block"),
    ADVANCED("advanced_planter_block"),
    COMPOSTER("composter"),
    BURNER("burner"),
    CAPACITOR("capacitor"),
    SILO("silo"),
    SPREADER("fertilizer_spreader");

    static final String MOD = "agritechevolved";
    final String id;

    AgritechMenus(String path) {
        id = MOD + ":" + path + "_menu";
    }

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        if (!DesktopEnvironment.isModLoaded(MOD)) return;
        CompatibilityRegistrations.register(MOD, () -> {
            for (var machine : values()) NativeMenuSupport.bindNative(NativeMenuSupport.type(machine.id), true);
        });
    }
}
