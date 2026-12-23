package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsMenus.route;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerValueTypeSlottedValueChangedPacket;

final class LogicChannels {
    private LogicChannels() {}

    static void register(MenuType<AbstractContainerMenu> type, String name) {
        if (name.equals("logic_programmer") || name.equals("logic_programmer_portable"))
            route(type, LogicProgrammerValueTypeSlottedValueChangedPacket.ID,
                    LogicProgrammerValueTypeSlottedValueChangedPacket.CODEC);
    }
}
