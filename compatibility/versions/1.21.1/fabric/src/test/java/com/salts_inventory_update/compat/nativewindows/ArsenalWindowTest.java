package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArsenalWindowTest {
    @Test void playerDrawerIsExcludedButBothWingsRemainInteractive() {
        var layout = ArsenalWindows.classic();
        assertEquals(192, layout.width());
        assertEquals(123, layout.height());
        assertTrue(layout.placements(new DesktopWindowBounds(100, 149, 18, 18)).isEmpty());
        for (int x : new int[]{132, 192, 250}) {
            var tab = layout.placements(new DesktopWindowBounds(x, 33, 1, 1)).getFirst();
            assertTrue(tab.interactive());
            assertFalse(tab.exterior());
            assertEquals(x - 96, tab.bounds().x());
        }
        assertEquals(-96, layout.placements(new DesktopWindowBounds(0, 42, 96, 106)).getFirst().bounds().x());
        for (int x : new int[]{0, 8, 56, 315}) {
            var control = layout.placements(new DesktopWindowBounds(x, 60, 1, 1)).getFirst();
            assertTrue(control.exterior());
            var mapped = layout.exteriorSourceAt(control.bounds().x(), control.bounds().y()).orElseThrow();
            assertEquals(x, mapped.x());
            assertEquals(60, mapped.y());
        }
    }

    @Test void storageOnlyExpandsForAnActivePartsCell() {
        var image = new DesktopWindowBounds(0, 0, 182, 230);
        var rect = new DesktopWindowBounds(10, 43, 18, 18);
        var inactive = new DesktopNativeView.Slot(52, rect, false, false);
        var player = new DesktopNativeView.Slot(36, rect, true, true);
        for (int last : new int[]{0, 8, 9, 17, 18, 53}) {
            var active = new DesktopNativeView.Slot(last,
                    new DesktopWindowBounds(10 + (last % 9) * 18, 25 + (last / 9) * 18, 18, 18), false, true);
            var view = new DesktopNativeView("parts", image, image, List.of(active, inactive, player), List.of());
            var layout = ArsenalWindows.storage(view);
            assertEquals(162, layout.width());
            assertEquals(18 * (last / 9 + 1), layout.height());
            assertEquals(last < 9, layout.placements(rect).isEmpty());
        }
    }
}
