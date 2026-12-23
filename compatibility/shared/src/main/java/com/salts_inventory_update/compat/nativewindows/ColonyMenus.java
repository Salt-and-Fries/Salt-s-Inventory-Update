package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import net.minecraft.world.inventory.MenuType;

/** Physical MineColonies storage and the independently usable Architect's Cutter. */
final class ColonyMenus {
    static final String COLONY = "minecolonies", DOMUM = "domum_ornamentum";
    static final String RACK = COLONY + ":rack_inv", GRAVE = COLONY + ":grave_inv";
    static final String CUTTER = DOMUM + ":architects_cutter";
    private static final String CONTAINER = "com.minecolonies.api.inventory.container.Container";
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();

    private ColonyMenus() {}

    static void initialize() {
        if (DesktopEnvironment.isModLoaded(COLONY) || DesktopEnvironment.isModLoaded(DOMUM))
            DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        CompatibilityRegistrations.register(COLONY, () -> {
            storage(RACK, "Rack");
            storage(GRAVE, "Grave");
        });
        CompatibilityRegistrations.register(DOMUM, () -> {
            var type = NativeMenuSupport.type(CUTTER);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.support(type, "com.ldtteam.domumornamentum.container.ArchitectsCutterContainer", false);
            // Dynamic component inputs and a recipe result are not a sortable inventory.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        });
    }

    private static void storage(String name, String kind) {
        var type = NativeMenuSupport.type(name);
        if (type == null || !BOUND.add(type)) return;
        NativeMenuSupport.support(type, CONTAINER + kind, true);
        // MineColonies appends the 36 player cells after either a single or joined rack.
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> slot.index < menu.slots.size() - 36);
    }
}
