package com.salts_inventory_update.compat.thaumaturge;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;
import net.minecraft.world.inventory.AbstractContainerMenu;

record ThaumWindow(DesktopWindowBounds panel) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install() {
        for (var station : ThaumStation.values()) {
            var bounds = new DesktopWindowBounds(station.x, station.y, station.width, station.height);
            NativeWindowPolish.installTemplate("thaumaturge", station.type.getId().toString(),
                    () -> new ThaumWindow(bounds));
        }
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        int width = Math.max(panel.width(), context.fontWidth(context.originalTitle()) + 36);
        return DesktopNativeLayout.builder().canvas(width, panel.height())
                .keep("station", panel, (width - panel.width()) / 2, 0).build();
    }
}
