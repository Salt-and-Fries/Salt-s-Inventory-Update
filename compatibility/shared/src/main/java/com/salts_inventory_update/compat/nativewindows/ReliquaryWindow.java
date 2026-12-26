package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Preserve the native radius-44 ring, free socket at (80,-12) and center icon.
 * Extra columns grow sideways above the original player frame at y=105. */
record ReliquaryWindow(DesktopWindowBounds artwork) implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private static final DesktopWindowBounds BELT = new DesktopWindowBounds(31, -17, 114, 114);

    static void install(boolean legacy) {
        if (!DesktopEnvironment.isModLoaded(ReliquaryMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> ReliquaryMenus.register(legacy));
        NativeWindowPolish.installTemplate(ReliquaryMenus.MOD, ReliquaryMenus.BELT,
                () -> new ReliquaryWindow(BELT));
        // The reader centers a 146x179 page independently of the declared
        // 176x166 container. Include odd/even centering at different scales.
        NativeWindowPolish.installTemplate(ReliquaryMenus.MOD, ReliquaryMenus.tome(legacy),
                () -> new ReliquaryWindow(new DesktopWindowBounds(14, -8, 148, 182)));
    }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var source = artwork;
        if (artwork == BELT) {
            int extra = 0;
            // The native menu packs occupied cells first, then the free cell and 36 player slots.
            var menu = context.model();
            for (int i = ReliquaryBeltLayout.RING; i < menu.slots.size() - 37 && menu.getSlot(i).hasItem(); i += ReliquaryBeltLayout.PAIR)
                extra += ReliquaryBeltLayout.COLUMN;
            if (extra > 0) source = new DesktopWindowBounds(BELT.x() - extra, BELT.y(), BELT.width() + 2 * extra, BELT.height());
        }
        int width = Math.max(source.width(), context.fontWidth(context.originalTitle()) + 36);
        return DesktopNativeLayout.builder().canvas(width, source.height()).scrollable(source != artwork)
                .keep("reliquary", source, (width - source.width()) / 2, 0).build();
    }
}
