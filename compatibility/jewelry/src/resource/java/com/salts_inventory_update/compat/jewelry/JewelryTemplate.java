package com.salts_inventory_update.compat.jewelry;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class JewelryTemplate extends JewelryWindow {
    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        receive(context, channel, data);
    }
}
