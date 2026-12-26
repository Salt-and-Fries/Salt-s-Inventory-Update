package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Core Lib's widget owns the heading and its menu has an empty title.
 * The filter setting selects the menu independently of the physical block. */
abstract class CoreLibWidget implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final int top, bottom;
    private Component caption;

    CoreLibWidget(int top, int bottom) {
        this.top = top;
        this.bottom = bottom;
    }

    final Component blockCaption(DesktopWindowContext<AbstractContainerMenu, Void> context, String positionGetter) {
        if (caption == null) {
            // One template per opening. Resolve the publisher's block name once,
            // keeping the component translatable when the language changes.
            var pos = (BlockPos) ForeignMenuAccess.invoke(context.model(), positionGetter);
            caption = context.minecraft().level.getBlockState(pos).getBlock().getName();
        }
        return caption;
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var body = new DesktopWindowBounds(4, top, context.nativeView().imageBounds().width() - 8, bottom - top);
        var layout = DesktopNativeLayout.builder().keep("machine", body, 0, 0).build();
        return NativeBatchLayouts.center(layout, context.fontWidth(title(context)) + 72);
    }

    @Override public boolean nativeSlotBackground(DesktopNativeContext<AbstractContainerMenu, Void> context, int id) {
        return true;
    }
}
