package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Keep the publisher's working area and slot textures inside one SIU frame. */
final class WorkstationWindows {
    private WorkstationWindows() {}

    static void install() {
        NativeWindowPolish.install("auroral", "auroral:cold_brewing_stand", WorkstationWindows::brewing);
        cells("botanypots", "basic_pot_menu", "hopper_pot_menu");
        cells("herbsandharvest", "cheese_shelf_menu", "jar_menu", "spice_jar_menu");
        cells("morered", "filter", "multifilter", "loader", "stonemill");
    }

    private static void cells(String mod, String... menus) {
        for (var menu : menus) NativeWindowPolish.install(mod, mod + ":" + menu, WorkstationWindows::wells);
    }

    private static DesktopNativeLayout wells(DesktopNativeView view) {
        // Include the cheese wheels between the wells and the tool/soil guide
        // artwork. Reserve header room for window controls on narrow jars.
        var source = DesktopNativeView.union(view.slots().stream()
                .filter(slot -> !slot.player() && slot.active()).map(DesktopNativeView.Slot::bounds).toList());
        if (source.isEmpty()) return NativeWindowPolish.machine(view);
        var area = source.get();
        int width = Math.max(126, area.width());
        return DesktopNativeLayout.builder().canvas(width, area.height())
                .keep("machine", area, (width - area.width()) / 2, 0).build();
    }

    private static DesktopNativeLayout brewing(DesktopNativeView view) {
        // Fuel, tubing and progress sprites extend beyond the input wells.
        if (view.imageBounds().width() != 176) return NativeWindowPolish.machine(view);
        return DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(7, 16, 162, 58), 0, 0).build();
    }
}
