package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class ArsenalWindows {
    private ArsenalWindows() {}

    static void install() {
        if (!DesktopEnvironment.isModLoaded(ArsenalMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> ArsenalMenus.install());
        NativeWindowPolish.install(ArsenalMenus.MOD, ArsenalMenus.CLASSIC, view -> classic());
        NativeWindowPolish.installTemplate(ArsenalMenus.MOD, ArsenalMenus.STORAGE, Parts::new);
    }

    private static final class Parts implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
        @Override public Component title(DesktopWindowContext<AbstractContainerMenu, Void> context) {
            // Preserve the original occupancy readout in the single SIU header.
            var menu = context.model();
            int count = 0;
            for (int i = 0; i < 54; i++) if (menu.getSlot(i).hasItem()) count++;
            return context.originalTitle().copy().append("  " + count + " / 54");
        }

        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
            return storage(context.nativeView());
        }
    }

    static DesktopNativeLayout classic() {
        // The original 384-wide canvas draws its player drawer at y=149.
        // Keep all three tabs and both interactive wings, including the
        // expanded statistics panel, outside that drawer.
        int right = DesktopInsets.SALT.left() + 192 + DesktopInsets.SALT.right();
        return DesktopNativeLayout.builder()
                .keep("assembly", new DesktopWindowBounds(96, 26, 192, 123), 0, 0)
                // Modify and Mastery replace the 80-pixel palette with a 96-pixel stat panel.
                .exterior("tools", new DesktopWindowBounds(0, 26, 96, 144), -96, DesktopInsets.SALT.top())
                .exterior("stats", new DesktopWindowBounds(288, 42, 96, 128), right, DesktopInsets.SALT.top() + 16)
                .build();
    }

    static DesktopNativeLayout storage(DesktopNativeView view) {
        int rows = 1;
        for (var cell : view.slots()) {
            if (cell.active() && !cell.player() && cell.menuSlotId() < 54)
                rows = Math.max(rows, cell.menuSlotId() / 9 + 1);
        }
        // Preserve the entire row as slots become available.
        return DesktopNativeLayout.builder()
                .keep("parts", new DesktopWindowBounds(10, 25, 162, 18 * rows), 0, 0).build();
    }
}
