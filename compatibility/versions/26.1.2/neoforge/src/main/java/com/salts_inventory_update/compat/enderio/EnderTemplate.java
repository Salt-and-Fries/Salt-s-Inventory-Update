package com.salts_inventory_update.compat.enderio;

import com.enderio.core.common.network.menu.ClientboundSyncSlotDataPacket;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class EnderTemplate extends EnderClient.MachineTemplate {
    static final Identifier ID = Identifier.fromNamespaceAndPath("salts_inventory_compat", "enderio/machines");

    EnderTemplate(MachineLayer layer) {
        super(layer);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        Identifier channel, byte[] data) {
        if (ClientboundSyncSlotDataPacket.TYPE.id().equals(channel)) sync(context, data);
    }
}
