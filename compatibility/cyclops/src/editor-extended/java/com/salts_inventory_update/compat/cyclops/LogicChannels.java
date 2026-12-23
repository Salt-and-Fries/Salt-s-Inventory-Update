package com.salts_inventory_update.compat.cyclops;

import static com.salts_inventory_update.compat.cyclops.CyclopsMenus.route;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerDecodeValueChangedPacket;
import org.cyclops.integrateddynamics.network.packet.LogicProgrammerExpressionActionPacket;
import org.cyclops.integrateddynamics.network.packet.MaterializerEncodeValuePacket;

final class LogicChannels {
    private LogicChannels() {}

    static void register(MenuType<AbstractContainerMenu> type, String name) {
        if (name.equals("materializer")) {
            route(type, MaterializerEncodeValuePacket.ID, MaterializerEncodeValuePacket.CODEC);
        } else if (name.equals("logic_programmer") || name.equals("logic_programmer_portable")) {
            route(type, LogicProgrammerDecodeValueChangedPacket.ID, LogicProgrammerDecodeValueChangedPacket.CODEC);
            route(type, LogicProgrammerExpressionActionPacket.ID, LogicProgrammerExpressionActionPacket.CODEC);
        }
    }
}
