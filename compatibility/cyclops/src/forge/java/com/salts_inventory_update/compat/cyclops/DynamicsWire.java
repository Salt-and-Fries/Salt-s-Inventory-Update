package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.DynamicsMenus.*;
import static com.salts_inventory_update.compat.cyclops.CyclopsWire.route;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.packet.ValueNotifyPacket;
import org.cyclops.integrateddynamics.network.packet.ItemStackRenamePacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerActivateElementPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerLabelPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerSetElementInventory;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeBooleanValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeIngredientsValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeListValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeOperatorValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeRecipeSlotPropertiesChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeRecipeValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeStringValueChangedPacket;

final class DynamicsWire {
    private DynamicsWire() {}

    static void register(MenuType<AbstractContainerMenu> type, String name) {
        switch (name) {
            case STORAGE, PORTABLE -> TerminalWire.storage(type);
            case JOBS, JOB_DETAIL -> TerminalWire.jobs(type, name.equals(JOB_DETAIL));
            case PART_AMOUNT, ITEM_AMOUNT, PART_PLAN, ITEM_PLAN ->
                    TerminalWire.register(type, name.equals(PART_PLAN) || name.equals(ITEM_PLAN),
                            name.equals(ITEM_AMOUNT) || name.equals(ITEM_PLAN));
            case "integratedscripting:part_terminal_scripting" -> ScriptWire.register(type);
            case "integratedcrafting:part_interface_crafting_settings" ->
                    route(type, ValueNotifyPacket::new, CraftingSettings::allows);
            case "delay", "integrateddynamics:part_settings", "integrateddynamics:part_offset",
                    "integrateddynamics:aspect_settings" ->
                    route(type, ValueNotifyPacket::new, PartValues::allows);
            case "labeller" -> route(type, ItemStackRenamePacket::new);
            case "logic_programmer", "logic_programmer_portable" -> {
                route(type, LogicProgrammerActivateElementPacket::new);
                route(type, LogicProgrammerLabelPacket::new);
                route(type, LogicProgrammerSetElementInventory::new);
                route(type, LogicProgrammerValueTypeBooleanValueChangedPacket::new);
                route(type, LogicProgrammerValueTypeIngredientsValueChangedPacket::new);
                route(type, LogicProgrammerValueTypeListValueChangedPacket::new);
                route(type, LogicProgrammerValueTypeOperatorValueChangedPacket::new);
                route(type, LogicProgrammerValueTypeRecipeSlotPropertiesChangedPacket::new);
                route(type, LogicProgrammerValueTypeRecipeValueChangedPacket::new);
                route(type, LogicProgrammerValueTypeStringValueChangedPacket::new);
            }
        }
    }
}
