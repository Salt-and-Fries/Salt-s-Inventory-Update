package com.salts_inventory_update.compat.reactors;

import it.zerono.mods.zerocore.lib.item.inventory.container.ModTileContainer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.PacketFlow;

final class ExtremeVersion {
    static final boolean REQUIRES_ACK = true;

    private ExtremeVersion() {}

    static Runnable publish(ModTileContainer<?> menu) {
        return SyncOwner.publish(menu);
    }

    static void ready(ModTileContainer<?> menu) {
        menu.getContainerDataHandler()._canSendUpdates = true;
    }

    static void dispatch(ModTileContainer<?> menu, String command, CompoundTag options) {
        menu.getTileEntity().handleCommand(PacketFlow.SERVERBOUND, command, options);
    }
}
