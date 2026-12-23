package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

final class DankLayout {
    private DankLayout() {}

    static DesktopNativeLayout bag(int rows, DesktopNativeView view) {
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
        for (var widget : view.widgets()) {
            var bounds = widget.bounds();
            if (widget.visible() && bounds.x() < 0 && bounds.width() == 90) {
                plan.exterior("sort-" + bounds.y(), bounds, -bounds.width(), bounds.y());
            }
        }
        return plan.build();
    }
}
