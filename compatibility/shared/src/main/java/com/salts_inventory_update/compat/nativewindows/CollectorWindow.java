package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Core Lib supplies an empty menu title. Either tier can expose the
 * filtered widget depending on the publisher's collector settings. */
final class CollectorWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private Component caption;

    static void install() {
        NativeWindowPolish.installTemplate(CollectorControls.MOD, CollectorControls.MENU, CollectorWindow::new);
    }

    @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
        if (caption == null) {
            // One template per opening. Resolve the publisher's block name once,
            // keeping the component translatable when the language changes.
            var pos = (BlockPos) ForeignMenuAccess.invoke(context.model(), CollectorControls.POSITION);
            caption = context.minecraft().level.getBlockState(pos).getBlock().getName();
        }
        return caption;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        // The title sits above y=23. End after the filter buttons at y=108
        // and before the native inventory caption at y=112.
        var body = new DesktopWindowBounds(4, 23, 216, 87);
        var layout = DesktopNativeLayout.builder().keep("machine", body, 0, 0).build();
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 72);
    }

    @Override public boolean nativeSlotBackground(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
        return true;
    }
}
