package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;

final class DankLayout {
    private DankLayout() {}

    static DesktopNativeLayout bag(int rows, DesktopNativeView view, int screenWidth) {
        int height = 18 * rows;
        int width = view.screenType().endsWith(".CDankStorageScreen") ? 68 : 84;
        // The ID, editor and Save button share the inventory label's row.
        // Retain those controls as a single strip without the label or player slots.
        var plan = DesktopNativeLayout.builder()
                .keep("toolbar", new DesktopWindowBounds(169 - width, 4, width, 12), (162 - width) / 2, 0)
                .keep("bag", new DesktopWindowBounds(7, 17, 162, height), 0, 14)
                .keep("frequency", new DesktopWindowBounds(59, 17 + height, 110, 14), 26, 14 + height);
        // The wrench reveals two left-hand buttons. A closed drawer must not
        // reserve input or cover a neighbouring window.
        boolean drawer = false;
        for (var widget : view.widgets()) {
            var bounds = widget.bounds();
            if (widget.visible() && bounds.x() < 0 && bounds.width() == 90) {
                if (!drawer) {
                    // The native tray is always 166 high and vertically centered,
                    // independent of tier. Keep its unobstructed side and backing
                    // below both buttons, capped with the actual bag's frame.
                    int side = (screenWidth - 147) / 2 - 111 - (screenWidth - view.imageBounds().width()) / 2;
                    plan.region(backing("cap", 0, 0, 4, 19))
                            .region(backing("tray", side, 70, 38, 23))
                            .region(backing("base", 0, view.imageBounds().height() - 4, 4, 61));
                    drawer = true;
                }
                plan.exterior("sort-" + bounds.y(), bounds, -95, bounds.y());
            }
        }
        return plan.build();
    }

    private static DesktopNativeRegion backing(String name, int sourceX, int sourceY, int height, int y) {
        return new DesktopNativeRegion(name, new DesktopWindowBounds(sourceX, sourceY, 100, height),
                -100, y, false, List.of(), true);
    }
}
