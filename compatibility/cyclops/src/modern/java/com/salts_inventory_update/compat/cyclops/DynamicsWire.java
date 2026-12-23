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
        LogicChannels.register(type, name);
        var additional = NetworkChannels.ADDITIONAL.get(name);
        if (additional != null) additional.accept(type);
        switch (name) {
            case STORAGE, PORTABLE -> TerminalWire.storage(type);
            case JOBS, JOB_DETAIL -> TerminalWire.jobs(type, name.equals(JOB_DETAIL));
            case PART_AMOUNT, ITEM_AMOUNT, PART_PLAN, ITEM_PLAN ->
                    TerminalWire.register(type, name.equals(PART_PLAN) || name.equals(ITEM_PLAN),
                            name.equals(ITEM_AMOUNT) || name.equals(ITEM_PLAN));
            case "integratedscripting:part_terminal_scripting" -> ScriptWire.register(type);
            case "integratedcrafting:part_interface_crafting_settings" ->
                    route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, CraftingSettings::allows);
            case "delay", "integrateddynamics:part_settings", "integrateddynamics:part_offset",
                    "integratedcrafting:part_interface_crafting_attuned_offsets",
                    "integrateddynamics:aspect_settings" ->
                    route(type, ValueNotifyPacket.TYPE, ValueNotifyPacket.CODEC, PartValues::allows);
            case "labeller" -> route(type, ItemStackRenamePacket.ID, ItemStackRenamePacket.CODEC);
            case "logic_programmer", "logic_programmer_portable" -> {
                route(type, LogicProgrammerActivateElementPacket.ID, LogicProgrammerActivateElementPacket.CODEC);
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
