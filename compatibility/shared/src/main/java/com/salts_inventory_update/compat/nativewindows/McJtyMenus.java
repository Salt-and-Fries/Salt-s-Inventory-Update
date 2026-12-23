package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.world.inventory.MenuType;

/** Placed machines only. The scanner tablet and other portable owners do not
 * share the validity or inventory contract of a block at the current position. */
public final class McJtyMenus {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final List<Family> FAMILIES = List.of(
            new Family("rftoolsbase", "machine_infuser"),
            new Family("rftoolspower", "coalgenerator", "blazing_generator", "blazing_agitator",
                    "blazing_infuser", "dimensionalcell", "ender_monitor", "endergenic",
                    "pearl_injector", "power_monitor"),
            new Family("rftoolsstorage", "modular_storage", "storage_scanner", "crafting_manager"),
            new Family("rftoolsbuilder", "builder", "composer", "scanner", "projector", "mover",
                    "mover_controller", "vehicle_builder", "shield"),
            new Family("rftoolsutility", "crafter", "tank", "analog", "counter", "timer", "invchecker",
                    "logic", "redstone_receiver", "redstone_transmitter", "sensor", "sequencer",
                    "environmental_controller", "matter_beamer", "spawner", "matter_receiver",
                    "matter_transmitter", "dialing_device", "screen_controller", "screen"),
            new Family("xnet", "controller", "router", "wireless_router", "connector"));

    private record Family(String mod, String... menus) {}

    private McJtyMenus() {}

    static void forInstalled(BiConsumer<String, String> register) {
        for (var family : FAMILIES) {
            if (!DesktopEnvironment.isModLoaded(family.mod)) continue;
            for (String menu : family.menus) register.accept(family.mod, menu);
        }
    }

    static void initializeCommon() {
        if (DesktopEnvironment.isModLoaded("mcjtylib"))
            DesktopEnvironment.onServerStarting(server -> install());
    }

    static void install() {
        forInstalled((mod, name) -> CompatibilityRegistrations.register(mod, () -> {
            var type = NativeMenuSupport.type(mod + ":" + name);
            if (type == null || !BOUND.add(type)) return;
            NativeMenuSupport.bindNative(type, true);
            // The native sort widgets know which displayed cells are real.
            // Never permute recipe templates, modules, filters or upgrades.
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        }));
    }

    public static boolean hosted(MenuType<?> type) { return BOUND.contains(type); }
}
