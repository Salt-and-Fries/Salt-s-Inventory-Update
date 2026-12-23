package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

final class UncraftingWindow {
    private UncraftingWindow() {}

    static void install() {
        NativeWindowPolish.install(UncraftingControls.MOD, UncraftingControls.MENU, view ->
                DesktopNativeLayout.builder()
                        // Retain the raised recipe book beside the desktop caption.
                        // The publisher renders ghost parts over the assembly grid.
                        .keep("assembly", new DesktopWindowBounds(7, 16, 135, 54), 0, 9)
                        .keep("output", new DesktopWindowBounds(142, 7, 27, 63), 135, 0)
                        .build());
    }
}
