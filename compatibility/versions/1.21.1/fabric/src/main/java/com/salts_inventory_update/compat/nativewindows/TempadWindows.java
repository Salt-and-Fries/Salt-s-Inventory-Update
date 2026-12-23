package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;

final class TempadWindows {
    private TempadWindows() {}

    static void install() {
        if (!DesktopEnvironment.isModLoaded(TempadMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> TempadMenus.bind());
        // Join the orange rims to the two card rows. The native close icon and
        // both captions belong to the discarded title and player strips.
        NativeWindowPolish.install(TempadMenus.MOD, TempadMenus.WALLET, view -> DesktopNativeLayout.builder()
                .keep("rim", new DesktopWindowBounds(0, 0, 176, 4), 0, 0)
                .keep("editor", new DesktopWindowBounds(0, 15, 176, 42), 0, 4)
                .keep("base", new DesktopWindowBounds(0, 146, 176, 8), 0, 46).build());
        // Retain all 54 pixels of the meter between the opposing arrows.
        NativeWindowPolish.install(TempadMenus.MOD, TempadMenus.METRONOME, view -> DesktopNativeLayout.builder()
                .keep("meter", new DesktopWindowBounds(0, 0, 211, 80), 0, 0)
                .keep("base", new DesktopWindowBounds(0, 161, 211, 17), 0, 80).build());
    }
}
