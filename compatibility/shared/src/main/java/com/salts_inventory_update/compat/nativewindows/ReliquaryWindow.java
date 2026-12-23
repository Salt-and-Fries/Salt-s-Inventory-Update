package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The native belt positions its occupied slots on a radius of 44 around
 * (88,40) and keeps a free socket at (80,-12). Preserve the whole moving
 * ring and center icon above the original player's frame at y=105. */
record ReliquaryWindow(DesktopWindowBounds artwork) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    static void install(boolean legacy) {
        if (!DesktopEnvironment.isModLoaded(ReliquaryMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> ReliquaryMenus.register(legacy));
        NativeWindowPolish.installTemplate(ReliquaryMenus.MOD, ReliquaryMenus.BELT,
                () -> new ReliquaryWindow(new DesktopWindowBounds(31, -17, 114, 114)));
        // The reader centers a 146x179 page independently of the declared
        // 176x166 container. Include odd/even centering at different scales.
        NativeWindowPolish.installTemplate(ReliquaryMenus.MOD, ReliquaryMenus.tome(legacy),
                () -> new ReliquaryWindow(new DesktopWindowBounds(14, -8, 148, 182)));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        int width = Math.max(artwork.width(), context.fontWidth(context.originalTitle()) + 36);
        return DesktopNativeLayout.builder().canvas(width, artwork.height())
                .keep("reliquary", artwork, (width - artwork.width()) / 2, 0).build();
    }
}
