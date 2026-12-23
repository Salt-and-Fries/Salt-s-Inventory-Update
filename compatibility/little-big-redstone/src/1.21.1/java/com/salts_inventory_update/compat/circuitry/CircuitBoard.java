package com.salts_inventory_update.compat.circuitry;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.OrderedFrames;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class CircuitBoard extends BoardWindow {
    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, OrderedFrames> context,
                                        ResourceLocation channel, byte[] data) {
        receive(context, channel, data);
    }
}
