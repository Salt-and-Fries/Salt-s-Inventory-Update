package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;

public final class DynamicsMenus {
    static final String MOD = "integrateddynamics";
    static final List<String> BLOCKS = List.of("mechanical_squeezer", "mechanical_drying_basin", "coal_generator",
            "materializer", "delay", "proxy", "variablestore", "logic_programmer");
    static final List<String> ITEMS = List.of("labeller", "logic_programmer_portable", "on_the_dynamics_of_integration",
            "wrench_config");
    static final String PORTABLE = "integratedterminals:part_terminal_storage_item";
    static final String STORAGE = "integratedterminals:part_terminal_storage_part";
    static final String JOBS = "integratedterminals:part_terminal_crafting_jobs";
    static final String JOB_DETAIL = "integratedterminals:part_terminal_crafting_jobs_plan";
    static final String PART_AMOUNT = "integratedterminals:part_terminal_storage_crafting_option_amount_part";
    static final String ITEM_AMOUNT = "integratedterminals:part_terminal_storage_crafting_option_amount_item";
    static final String PART_PLAN = "integratedterminals:part_terminal_storage_crafting_plan_part";
    static final String ITEM_PLAN = "integratedterminals:part_terminal_storage_crafting_plan_item";
    static final List<String> PARTS = List.of("integrateddynamics:part_reader", "integrateddynamics:part_writer",
            "integrateddynamics:part_display", "integrateddynamics:part_settings", "integrateddynamics:part_offset",
            "integrateddynamics:aspect_settings", "integratedcrafting:part_interface_crafting",
            "integratedcrafting:part_interface_crafting_settings",
            "integratedcrafting:part_interface_crafting_attuned_recipes",
            "integratedcrafting:part_interface_crafting_attuned_offsets",
            STORAGE, JOBS, JOB_DETAIL,
            PART_AMOUNT, ITEM_AMOUNT, PART_PLAN, ITEM_PLAN, "integratedscripting:part_terminal_scripting");
    static final String DRIVE = "integratedscripting:scripting_drive";

    private DynamicsMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            BLOCKS.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, false, type -> DynamicsWire.register(type, name)));
            ITEMS.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, true, type -> DynamicsWire.register(type, name)));
            // Both Integrated Tunnels and the Crafting Writer open the stock
            // part_writer. Only standalone addon editors need another binding.
            PARTS.forEach(id -> CyclopsMenus.bind(id, true, type -> DynamicsWire.register(type, id)));
            CyclopsMenus.bind(PORTABLE, true, type -> DynamicsWire.register(type, PORTABLE));
            CyclopsMenus.bind(DRIVE, false, type -> DynamicsWire.register(type, DRIVE));
        });
    }
}
