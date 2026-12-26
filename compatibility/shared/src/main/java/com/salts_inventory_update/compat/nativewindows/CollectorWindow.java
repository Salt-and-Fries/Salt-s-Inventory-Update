package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class CollectorWindow extends CoreLibWidget {
    private CollectorWindow() {
        // End after both filter buttons and before the inventory caption at y=112.
        super(23, 110);
    }

    static void install() {
        NativeWindowPolish.installTemplate(CollectorControls.MOD, CollectorControls.MENU, CollectorWindow::new);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        return blockCaption(context, CollectorControls.POSITION);
    }
}
