package com.salts_inventory_update.compat.oritech;

import net.minecraft.server.level.ServerPlayer;
import rearth.oritech.client.ui.OritechScreenHandler;
import rearth.oritech.client.ui.OritechScreenHandler.FluidContainerInteractionPacket;

final class FluidTransfer {
    private FluidTransfer() {}

    static void apply(FluidContainerInteractionPacket action, ServerPlayer player) {
        OritechScreenHandler.handleFluidContainerInteraction(action, player, player.registryAccess());
    }
}
