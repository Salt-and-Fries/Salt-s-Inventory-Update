package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

public final class FramedWindows {
    private FramedWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> FramedMenus.install());
        NativeWindowPolish.install(FramedMenus.MOD, FramedMenus.CHEST, NativeWindowPolish::slots);
        if (!FramedMenus.LEGACY)
            NativeWindowPolish.install(FramedMenus.MOD, FramedMenus.DOUBLE, NativeWindowPolish::slots);
        NativeWindowPolish.install(FramedMenus.MOD, FramedMenus.SAW, FramedWindows::saw);
        NativeWindowPolish.install(FramedMenus.MOD, FramedMenus.POWERED, view -> DesktopNativeLayout.builder()
                .keep("saw", new DesktopWindowBounds(7, 16, 162, 64), 0, 0).build());
    }

    private static DesktopNativeLayout saw(DesktopNativeView view) {
        // The 9.x screen has no search field. Its recipe grid starts at y=18.
        if (FramedMenus.LEGACY) return DesktopNativeLayout.builder().scrollable(true)
                .keep("recipes", new DesktopWindowBounds(11, 16, 232, 116), 0, 0).build();
        // Keep the live search box clear of the replaced native caption.
        // Recipes, scrollbar, additive wells and hovered preview share one origin.
        var layout = DesktopNativeLayout.builder().scrollable(true)
                .keep("search", new DesktopWindowBounds(129, 4, 122, 16), 118, 0)
                .keep("recipes", new DesktopWindowBounds(11, 20, 232, 116), 0, 16);
        // The AE2 provider contributes two pattern slots after the inventory.
        if (view.slots().size() == 43)
            layout.exterior("modes", new DesktopWindowBounds(-28, 4, 28, 56), -28, DesktopInsets.SALT.top());
        return layout.build();
    }
}
