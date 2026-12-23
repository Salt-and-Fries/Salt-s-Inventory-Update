package com.salts_inventory_update.compat.enviro;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.compat.nativewindows.NativeWindowPolish;

/** Preserve the list, progress gauges and per-slot config artwork as one
 * native surface. Move only the publisher's 12 px tabs to the window edge. */
public final class EnviroWindows {
    private EnviroWindows() {}

    public static void initializeClient() {
        DesktopClientApi.onClientStarted(client -> EnviroMenus.register());
        install(EnviroMenus.CORE, EnviroMenus.ASSEMBLER, 105);
        install(EnviroMenus.CORE, EnviroMenus.GRINDER, 85);
        install(EnviroMenus.CORE, EnviroMenus.PROGRAMMER, 85);
        install(EnviroMenus.TECH, EnviroMenus.MINER, 73);
    }

    private static void install(String mod, String menu, int bottom) {
        NativeWindowPolish.install(mod, menu, view -> {
            var body = new DesktopWindowBounds(4, 15, view.imageBounds().width() - 8, bottom - 15);
            var layout = DesktopNativeLayout.builder().keep("machine", body, 0, 0)
                    .exterior("settings", new DesktopWindowBounds(-12, 4, 12, 12), -12, 17);
            if (menu.equals(EnviroMenus.MINER))
                layout.exterior("drops", new DesktopWindowBounds(-12, 18, 12, 12), -12, 31);
            return layout.build();
        });
    }
}
