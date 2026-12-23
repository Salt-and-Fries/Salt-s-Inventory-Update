package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;
import java.util.function.Consumer;

/** Registered station IDs, independent of block variants and material tiers. */
final class StellarMenus {
    static final String MOD = "stellaris";
    private static final List<String> COMMON = List.of(
            "coal_generator", "diesel_generator", "vacuumator", "fuel_refinery", "oxygen_distributor",
            "power_bank", "fluid_tank", "antenna_menu", "rocket_station",
            "rocket_menu", "rover_menu", "lander_menu");
    private static final List<String> LEGACY = List.of(
            "solar_panel", "pumpjack_menu", "radioactive_generator", "water_separator", "upgrade_station");
    private static final List<String> MODERN = List.of(
            "sky_panel", "pumpjack", "electrolyzer", "cargo_unloader", "blender",
            "laboratory_vaccine", "engine_upgrade", "space_station_planner");

    private StellarMenus() {}

    static void initialize(boolean modern) {
        if (DesktopEnvironment.isModLoaded(MOD)) DesktopEnvironment.onServerStarting(server -> bind(modern));
    }

    static void bind(boolean modern) {
        CompatibilityRegistrations.register(MOD, () -> forEach(modern, name -> {
            // Both landers intentionally write zero bytes and reconstruct
            // client cargo without an entity ID. Only the rover and rocket
            // require that ID. The two 1.4 workbenches also have no payload.
            boolean openingData = !name.equals("lander_menu")
                    && (modern || !(name.equals("rocket_station") || name.equals("upgrade_station")));
            NativeMenuSupport.bindNative(NativeMenuSupport.type(MOD + ":" + name), openingData);
        }));
    }

    static void forEach(boolean modern, Consumer<String> register) {
        COMMON.forEach(register);
        (modern ? MODERN : LEGACY).forEach(register);
    }
}
