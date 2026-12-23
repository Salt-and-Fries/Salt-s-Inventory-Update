package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class GadgetWindowsTest {
    private static void retain(DesktopNativeLayout layout, boolean exterior, int x, int y, int width, int height) {
        var mappings = layout.placements(new DesktopWindowBounds(x, y, width, height));
        assertEquals(1, mappings.size());
        var mapping = mappings.get(0);
        assertEquals(exterior, mapping.exterior());
        for (int dx : new int[]{0, width - 1}) for (int dy : new int[]{0, height - 1}) {
            var point = mapping.bounds();
            var hit = exterior ? layout.exteriorSourceAt(point.x() + dx, point.y() + dy)
                    : layout.sourceAt(point.x() + dx, point.y() + dy);
            assertEquals(new DesktopNativeLayout.Point(mapping.regionId(), x + dx, y + dy), hit.orElseThrow());
        }
    }

    @Test void editorRetainsNamePreviewBothWellsAndFiveActionsWithoutPlayerRow() {
        var layout = GadgetWindows.manager();
        retain(layout, false, -12, -5, 160, 12);
        retain(layout, false, -12, 12, 136, 80);
        retain(layout, false, 131, 17, 18, 18);
        retain(layout, false, 131, 62, 18, 18);
        for (int y : new int[]{15, 32, 50, 67, 85}) retain(layout, true, 160, y, 60, 15);
        assertTrue(layout.placements(new DesktopWindowBounds(-13, 97, 162, 18)).isEmpty());
    }

    @Test void upgradesRemainScrollableAndGadgetWellIsIndependentOfInventory() {
        var layout = GadgetWindows.table();
        retain(layout, false, 7, 7, 162, 72);
        retain(layout, true, -17, 83, 18, 18);
        assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 162, 18)).isEmpty());
    }
}
