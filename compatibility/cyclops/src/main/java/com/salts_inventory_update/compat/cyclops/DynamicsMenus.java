package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsMenus.route;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import java.util.List;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integrateddynamics.network.packet.ItemStackRenamePacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerActivateElementPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerDecodeValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerExpressionActionPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerLabelPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerSetElementInventory;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeBooleanValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeIngredientsValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeListValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeOperatorValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeRecipeSlotPropertiesChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeRecipeValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeStringValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.MaterializerEncodeValuePacket;

public final class DynamicsMenus {
    static final String MOD = "integrateddynamics";
    static final List<String> BLOCKS = List.of("mechanical_squeezer", "mechanical_drying_basin", "coal_generator",
            "materializer", "delay", "proxy", "variablestore", "logic_programmer");
    static final List<String> ITEMS = List.of("labeller", "logic_programmer_portable", "on_the_dynamics_of_integration",
            "wrench_config");
    static final String PORTABLE = "integratedterminals:part_terminal_storage_item";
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
            "integratedterminals:part_terminal_storage_part", "integratedterminals:part_terminal_crafting_jobs",
            PART_AMOUNT, ITEM_AMOUNT, PART_PLAN, ITEM_PLAN, "integratedscripting:part_terminal_scripting");
    static final String DRIVE = "integratedscripting:scripting_drive";

    private DynamicsMenus() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> bind());
    }

    static void bind() {
        CompatibilityRegistrations.register(MOD, () -> {
            BLOCKS.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, false, type -> controls(type, name)));
            ITEMS.forEach(name -> CyclopsMenus.bind(MOD + ":" + name, true, type -> controls(type, name)));
            // Both Integrated Tunnels and the Crafting Writer open the stock
            // part_writer. Only standalone addon editors need another binding.
            PARTS.forEach(id -> CyclopsMenus.bind(id, true, type -> controls(type, id)));
            CyclopsMenus.bind(PORTABLE, true, type -> controls(type, PORTABLE));
            CyclopsMenus.bind(DRIVE, false, type -> controls(type, DRIVE));
        });
    }

    private static void controls(MenuType<AbstractContainerMenu> type, String name) {
        switch (name) {
            case "integratedterminals:part_terminal_storage_part", PORTABLE -> TerminalControls.register(type);
            case PART_AMOUNT, ITEM_AMOUNT, PART_PLAN, ITEM_PLAN ->
                    TerminalPlanner.register(type, name.equals(PART_PLAN) || name.equals(ITEM_PLAN),
                            name.equals(ITEM_AMOUNT) || name.equals(ITEM_PLAN));
            case "integratedscripting:part_terminal_scripting" -> ScriptControls.register(type);
            case "integratedcrafting:part_interface_crafting_settings" ->
                    route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, CraftingSettings::allows);
            case "integratedcrafting:part_interface_crafting_attuned_recipes" ->
                    route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, AttunedRecipes::allows);
            case "delay", "integrateddynamics:part_settings", "integrateddynamics:part_offset",
                    "integratedcrafting:part_interface_crafting_attuned_offsets",
                    "integrateddynamics:aspect_settings" ->
                    route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, PartValues::allows);
            case "labeller" -> route(type, ItemStackRenamePacket.ID, ItemStackRenamePacket.CODEC);
            case "materializer" -> route(type, MaterializerEncodeValuePacket.ID, MaterializerEncodeValuePacket.CODEC);
            case "logic_programmer", "logic_programmer_portable" -> {
                route(type, LogicProgrammerActivateElementPacket.ID, LogicProgrammerActivateElementPacket.CODEC);
                route(type, LogicProgrammerDecodeValueChangedPacket.ID, LogicProgrammerDecodeValueChangedPacket.CODEC);
                route(type, LogicProgrammerExpressionActionPacket.ID, LogicProgrammerExpressionActionPacket.CODEC);
                route(type, LogicProgrammerLabelPacket.ID, LogicProgrammerLabelPacket.CODEC);
                route(type, LogicProgrammerSetElementInventory.ID, LogicProgrammerSetElementInventory.CODEC);
                route(type, LogicProgrammerValueTypeBooleanValueChangedPacket.ID, LogicProgrammerValueTypeBooleanValueChangedPacket.CODEC);
                route(type, LogicProgrammerValueTypeIngredientsValueChangedPacket.ID, LogicProgrammerValueTypeIngredientsValueChangedPacket.CODEC);
                route(type, LogicProgrammerValueTypeListValueChangedPacket.ID, LogicProgrammerValueTypeListValueChangedPacket.CODEC);
                route(type, LogicProgrammerValueTypeOperatorValueChangedPacket.ID, LogicProgrammerValueTypeOperatorValueChangedPacket.CODEC);
                route(type, LogicProgrammerValueTypeRecipeSlotPropertiesChangedPacket.ID, LogicProgrammerValueTypeRecipeSlotPropertiesChangedPacket.CODEC);
                route(type, LogicProgrammerValueTypeRecipeValueChangedPacket.ID, LogicProgrammerValueTypeRecipeValueChangedPacket.CODEC);
                route(type, LogicProgrammerValueTypeStringValueChangedPacket.ID, LogicProgrammerValueTypeStringValueChangedPacket.CODEC);
            }
        }
    }
}
