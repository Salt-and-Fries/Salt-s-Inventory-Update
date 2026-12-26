package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Keep the publisher's working area and slot textures inside one SIU frame. */
final class WorkstationWindows {
    private WorkstationWindows() {}

    static void install() {
        // The bubble sprite reaches y=14, two pixels above the top row of wells.
        NativeWindowPolish.install("auroral", "auroral:cold_brewing_stand", view -> wells(view, 162, 2));
        NativeWindowPolish.install("undergarden", "undergarden:infuser", view -> DesktopNativeLayout.builder()
                .keep("machine", new DesktopWindowBounds(5, 16, 166, 57), 0, 0).build());
        NativeWindowPolish.install("trainingdummy", "trainingdummy:dummy", WorkstationWindows::dummy);
        // 13.x uses one ID for both pot types and draws a recipe icon left of the inputs.
        NativeWindowPolish.install("botanypots", "botanypots:pot_menu", WorkstationWindows::classicPot);
        cells("botanypots", "basic_pot_menu", "hopper_pot_menu");
        cells("herbsandharvest", "cheese_shelf_menu", "jar_menu", "spice_jar_menu");
        cells("morered", "filter", "multifilter", "loader", "stonemill");
    }

    private static DesktopNativeLayout classicPot(DesktopNativeView view) {
        boolean hopper = view.slots().stream().anyMatch(slot -> !slot.player() && slot.menuSlotId() == 2);
        // Keep the left control and center the basic pot's seed and soil column.
        var region = hopper ? new DesktopWindowBounds(13, 16, 138, 54)
                            : new DesktopWindowBounds(25, 21, 126, 44);
        return DesktopNativeLayout.builder().keep("machine", region, 0, 0).build();
    }

    private static DesktopNativeLayout dummy(DesktopNativeView view) {
        var gear = view.slotBounds(0, 1, 2, 3, 4, 5).orElseThrow();
        var accessories = DesktopNativeView.union(view.slots().stream()
                .filter(s -> !s.player() && s.menuSlotId() >= 6).map(DesktopNativeView.Slot::bounds).toList());
        // The publisher adds two arrows and a page number above the eight-column
        // grid for >40 accessories. Keep the entire row even on a short last page.
        boolean paged = view.widgets().stream().anyMatch(w -> w.visible() && w.bounds().y() == 10);
        int top = paged ? 10 : 21;
        int height = accessories.map(a -> a.y() + a.height() - top).orElse(0);
        var controls = new DesktopWindowBounds(8, 142, 164, 56);
        int right = gear.width() + 8;
        int total = Math.max(gear.height(), height + 6 + controls.height());
        int y = (total - controls.height() - height - (height > 0 ? 6 : 0)) / 2;
        var layout = DesktopNativeLayout.builder()
                .keep("gear", gear, 0, (total - gear.height()) / 2);
        if (height > 0) {
            layout.keep("accessories", new DesktopWindowBounds(33, top, 145, height), right + 10, y);
            y += height + 6;
        }
        return layout.keep("controls", controls, right, y).build();
    }

    private static void cells(String mod, String... menus) {
        for (var menu : menus) NativeWindowPolish.install(mod, mod + ":" + menu, view -> wells(view, 126, 0));
    }

    private static DesktopNativeLayout wells(DesktopNativeView view, int minimumWidth, int extraTop) {
        // Include the cheese wheels between the wells and the tool/soil guide
        // artwork. Reserve header room for window controls on narrow jars.
        var source = DesktopNativeView.union(view.slots().stream()
                .filter(slot -> !slot.player() && slot.active()).map(DesktopNativeView.Slot::bounds).toList());
        if (source.isEmpty()) return NativeWindowPolish.machine(view);
        var slots = source.get();
        var area = extraTop == 0 ? slots : new DesktopWindowBounds(slots.x(), slots.y() - extraTop,
                slots.width(), slots.height() + extraTop);
        int width = Math.max(minimumWidth, area.width());
        return DesktopNativeLayout.builder().canvas(width, area.height())
                .keep("machine", area, (width - area.width()) / 2, 0).build();
    }
}
