package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;

/** Keep each piece of artwork intact up to the seam with the player inventory. */
final class MagicaWindows {
    private MagicaWindows() {}

    static void install(boolean legacy) {
        if (!DesktopEnvironment.isModLoaded(MagicaMenus.MOD)) return;
        DesktopClientApi.onClientStarted(client -> MagicaMenus.register(legacy));
        NativeWindowPolish.install(MagicaMenus.MOD, MagicaMenus.RIFT.id, NativeWindowPolish::slots);
        panel(MagicaMenus.RUNES, 0, 0, 176, 50);
        panel(MagicaMenus.BOOK, 0, 0, 256, 160);
        panel(MagicaMenus.TABLE, 0, 0, 220, 165);
        if (legacy) panel(MagicaMenus.OBELISK, 78, 30, 18, 34);
    }

    private static void panel(MagicaMenus owner, int x, int y, int width, int height) {
        NativeWindowPolish.install(MagicaMenus.MOD, owner.id, view -> DesktopNativeLayout.builder()
            .keep("panel", new DesktopWindowBounds(x, y, width, height), 0, 0).build());
    }
}
