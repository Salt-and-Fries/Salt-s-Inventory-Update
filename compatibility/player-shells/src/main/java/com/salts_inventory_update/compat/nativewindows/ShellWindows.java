package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

public final class ShellWindows {
    private ShellWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> ShellMachines.install());
        // Keep the full width. The naming state replaces the shell slot with
        // a text field and a save button flush with the right edge.
        NativeWindowPolish.install(ShellMachines.MOD, ShellMachines.FORGE, view ->
                DesktopNativeLayout.automatic(new DesktopWindowBounds(7, 16, 162, 55)));
        NativeWindowPolish.install(ShellMachines.MOD, ShellMachines.CENTRIFUGE, view ->
                DesktopNativeLayout.automatic(new DesktopWindowBounds(7, 17, 130, 54)));
    }
}
