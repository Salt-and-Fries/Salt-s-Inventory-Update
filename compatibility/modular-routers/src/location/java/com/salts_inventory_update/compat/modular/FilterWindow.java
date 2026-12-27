package com.salts_inventory_update.compat.modular;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class FilterWindow extends FilterSync {
    static void install(String id) {
        NativeWindowPolish.installTemplate("modularrouters", id, FilterWindow::new);
    }

    @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Void> context,
                                        ResourceLocation channel, byte[] data) {
        if (channel.toString().equals("modularrouters:gui_sync")) receive(context, data);
    }
}
