package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;

/** EvilCraft can run with Cyclops Core alone. Keep optional Dynamics types outside this path. */
public final class EvilMenus {
    static final String MOD = "evilcraft";
    static final List<String> MACHINES = List.of("blood_infuser", "blood_chest", "spirit_reanimator",
            "sanguinary_environmental_accumulator", "spirit_furnace", "colossal_blood_chest");
    static final List<String> ITEMS = List.of("primed_pendant", "exalted_crafter", "origins_of_darkness");

    private EvilMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            MACHINES.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, false, type -> {}));
            ITEMS.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, true, type -> {}));
        });
    }
}
