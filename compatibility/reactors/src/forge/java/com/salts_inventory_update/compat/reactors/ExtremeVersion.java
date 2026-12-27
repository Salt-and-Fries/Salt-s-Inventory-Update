package com.salts_inventory_update.compat.reactors;

import it.zerono.mods.zerocore.lib.item.inventory.container.ModTileContainer;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.fml.LogicalSide;

final class ExtremeVersion {
    static final boolean REQUIRES_ACK = false;

    private ExtremeVersion() {}

    static Runnable publish(ModTileContainer<?> menu) {
        // ZeroCore 2.1 decodes alongside delivery and needs no separate registration.
        return () -> {};
    }

    static void ready(ModTileContainer<?> menu) {
        // ZeroCore 2.1 sends its initial packet without waiting for a client response.
    }

    static void dispatch(ModTileContainer<?> menu, String command, CompoundTag options) {
        // Forge ZeroCore's AbstractModTileMessage passes getOriginationSide().
        // The server dispatcher runs these handlers only for a client sender.
        menu.getTileEntity().handleCommand(LogicalSide.CLIENT, command, options);
    }
}
