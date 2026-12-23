package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.integration.DesktopEnvironment;

final class ColonyWindows {
    private ColonyWindows() {}

    static void install(ColonyLessons.Decoder reader) {
        if (!DesktopEnvironment.isModLoaded(ColonyMenus.COLONY)
                && !DesktopEnvironment.isModLoaded(ColonyMenus.DOMUM)) return;
        DesktopClientApi.onClientStarted(client -> ColonyMenus.install(reader));
        NativeWindowPolish.install(ColonyMenus.COLONY, ColonyMenus.RACK, NativeWindowPolish::slots);
        NativeWindowPolish.install(ColonyMenus.COLONY, ColonyMenus.GRAVE, NativeWindowPolish::slots);
        NativeWindowPolish.install(ColonyMenus.COLONY, ColonyMenus.BUILDING, NativeWindowPolish::slots);
        NativeWindowPolish.installTemplate(ColonyMenus.COLONY, ColonyMenus.CITIZEN, CitizenWindow::new);
        for (String menu : java.util.List.of(ColonyMenus.CRAFT, ColonyMenus.FURNACE, ColonyMenus.BREW))
            NativeWindowPolish.installTemplate(ColonyMenus.COLONY, menu,
                    () -> new ColonyLessonWindow(menu.equals(ColonyMenus.BREW)));

        // Preserve both scroll strips and the lower input labels even before a
        // variant is selected. The second component well ends at y=103.
        var cutter = DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(6, 15, 228, 89), 0, 0).build();
        NativeWindowPolish.installTemplate(ColonyMenus.DOMUM, ColonyMenus.CUTTER,
                () -> new CompactNativeTemplate<Void>(view -> cutter));
    }
}
