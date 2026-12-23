package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;

final class DankLayout {
    private DankLayout() {}

    static DesktopNativeLayout bag(int rows, DesktopNativeView view) {
        int height = 18 * rows;
        int width = view.screenType().endsWith(".CDankStorageScreen") ? 68 : 84;
        int gap = 31 + height + 54;
        // The ID, editor and Save button share the inventory label's row.
        // Retain those controls as a single strip without the label or player slots.
        var plan = DesktopNativeLayout.builder()
                .keep("toolbar", new DesktopWindowBounds(169 - width, 4, width, 12), (162 - width) / 2, 0)
                .keep("bag", new DesktopWindowBounds(7, 17, 162, height), 0, 14)
                // The borderless editor ends one pixel inside the first player
                // row. Keep its entire hit target so it retains keyboard focus.
                .keep("frequency", new DesktopWindowBounds(59, 17 + height, 110, 15), 26, 14 + height)
                .region(new DesktopNativeRegion("editor-base", new DesktopWindowBounds(59, gap, 110, 1),
                        26, 28 + height, false, List.of()));
        // The wrench reveals two left-hand buttons. A closed drawer must not
        // reserve input or cover a neighbouring window.
        boolean drawer = false;
        for (var widget : view.widgets()) {
            var bounds = widget.bounds();
            if (widget.visible() && bounds.x() < 0 && bounds.width() == 90) {
                if (!drawer) {
                    // The original 26.1.2 controls float on transparent pixels.
                    // Frame them with the bag's own bevel and the empty strip
                    // between the player rows and hotbar. Never sample a slot.
                    plan.region(backing("cap", 0, 0, 100, 4, -100, 19))
                            .region(backing("rim", 0, gap, 100, 1, -100, 23))
                            .region(backing("left", 0, 5, 6, 36, -100, 24))
                            .region(backing("right", 3, 5, 4, 36, -4, 24))
                            .region(backing("divider", 6, gap, 90, 4, -94, 40))
                            .region(backing("base", 0, view.imageBounds().height() - 5, 100, 5, -100, 60));
                    drawer = true;
                }
                plan.exterior("sort-" + bounds.y(), bounds, -94, bounds.y());
            }
        }
        return plan.build();
    }

    private static DesktopNativeRegion backing(String name, int sourceX, int sourceY, int width, int height, int x, int y) {
        return new DesktopNativeRegion(name, new DesktopWindowBounds(sourceX, sourceY, width, height),
                x, y, false, List.of(), true);
    }
}
