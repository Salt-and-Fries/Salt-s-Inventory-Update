package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The lantern's eye uses the native menu button and ContainerData. */
final class LanternWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> c) {
        return Component.translatable("screen.torchmaster.feral_flare_lantern.title");
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> c) {
        // Retain the live description and complete eye button. The original
        // y=8 title is now on the desktop frame rather than the native panel.
        return DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(7, 18, 162, 62), 0, 0)
                .scrollable(true).build();
    }
}
