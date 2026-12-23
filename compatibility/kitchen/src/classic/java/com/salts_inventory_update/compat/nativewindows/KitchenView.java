package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class KitchenView extends KitchenClient.Template {
    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        receive(context, channel.toString(), data);
    }
}
