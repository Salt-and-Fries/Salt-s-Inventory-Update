package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;

final class ColonyWindows {
    private ColonyWindows() {}

    static void install() {
        if (!DesktopEnvironment.isModLoaded(ColonyMenus.COLONY)
                && !DesktopEnvironment.isModLoaded(ColonyMenus.DOMUM)) return;
        DesktopClientApi.onClientStarted(client -> ColonyMenus.install());
        NativeWindowPolish.install(ColonyMenus.COLONY, ColonyMenus.RACK, NativeWindowPolish::slots);
        NativeWindowPolish.install(ColonyMenus.COLONY, ColonyMenus.GRAVE, NativeWindowPolish::slots);
        NativeWindowPolish.install(ColonyMenus.COLONY, ColonyMenus.BUILDING, NativeWindowPolish::slots);
        NativeWindowPolish.installTemplate(ColonyMenus.COLONY, ColonyMenus.CITIZEN, CitizenWindow::new);
        // The original Done button sits below the hotbar. Seat it under the
        // work area while preserving room for the optional switch and request controls.
        var lesson = DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(4, 15, 168, 58), 0, 0)
                .keep("done", new DesktopWindowBounds(1, 170, 150, 20), 9, 62).build();
        for (String menu : java.util.List.of(ColonyMenus.CRAFT, ColonyMenus.FURNACE, ColonyMenus.BREW))
            NativeWindowPolish.installTemplate(ColonyMenus.COLONY, menu,
                    () -> new CompactNativeTemplate<Void>(view -> lesson));

        // Preserve both scroll strips and the lower input labels even before a
        // variant is selected. The second component well ends at y=103.
        var cutter = DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(6, 15, 228, 89), 0, 0).build();
        NativeWindowPolish.installTemplate(ColonyMenus.DOMUM, ColonyMenus.CUTTER,
                () -> new CompactNativeTemplate<Void>(view -> cutter));
    }
}
