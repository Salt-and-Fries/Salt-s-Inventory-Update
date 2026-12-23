package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

final class PneumaticLayout {
    private PneumaticLayout() {}

    static DesktopNativeLayout compose(String machine, DesktopNativeView view) {
        var image = view.imageBounds();
        var layout = DesktopNativeLayout.builder();
        int width;
        if (machine.equals("smart_chest")) {
            // The upgrades and magnet range button live beside the inventory.
            // Bring them up the right edge of the storage grid as one panel.
            layout.keep("storage", new DesktopWindowBounds(5, 15, 220, 112), 0, 0);
            layout.keep("upgrades", new DesktopWindowBounds(181, 129, 47, 76), 222, 18);
            width = 269;
        } else if (machine.startsWith("creative_")) {
            width = 204;
            layout.keep("adjuster", new DesktopWindowBounds((image.width() - width) / 2,
                    image.height() / 2 - 8, width, 41), 0, 0);
        } else {
            int top = switch (machine) {
                case "pressure_chamber_valve", "security_station_hacking" -> 4; // dynamic status captions
                case "charging_armor", "charging_drone", "charging_jackhammer",
                     "charging_minigun", "charging_amadron" -> 15;
                case "reinforced_chest", "tag_workbench", "security_station_main",
                     "thermopneumatic_processing_plant" -> 15;
                default -> 9;
            };
            // Charging slots include equipped armor and the offhand before the grid.
            int bottom = machine.equals("charging_station") ? 100
                    : view.slots().stream().filter(DesktopNativeView.Slot::player)
                    .mapToInt(s -> s.bounds().y()).min().orElse(image.height() - 4);
            width = image.width() - 8;
            layout.keep("machine", new DesktopWindowBounds(4, top, width, bottom - top), 0, 0);
            // Upgrade panels center the same device name already on the title bar.
            // Recover the back button separately, above the enlarged device preview.
            if (machine.startsWith("charging_") && !machine.equals("charging_station"))
                layout.move("return", new DesktopWindowBounds(8, 5, 16, 16), 4, 0);
        }
        for (var widget : view.widgets()) {
            if (!widget.type().equals("pnc-tab") || !widget.visible()) continue;
            var tab = widget.bounds();
            int edge = tab.x() < 0 ? -tab.width() : width + DesktopInsets.SALT.horizontal();
            layout.exterior(widget.id(), tab, edge, tab.y());
        }
        return layout.build();
    }
}
