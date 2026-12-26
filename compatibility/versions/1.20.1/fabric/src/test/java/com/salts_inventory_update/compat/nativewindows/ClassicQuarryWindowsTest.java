package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ClassicQuarryWindowsTest {
    private static void retain(String name, int x, int y, int width, int height) {
        var layout = ClassicQuarryWindows.layout(name, true, 2);
        var placements = layout.placements(new DesktopWindowBounds(x, y, width, height));
        assertEquals(1, placements.size(), name);
        var placement = placements.get(0);
        for (int dx : new int[]{0, width - 1}) for (int dy : new int[]{0, height - 1})
            assertEquals(new DesktopNativeLayout.Point(placement.regionId(), x + dx, y + dy),
                    layout.sourceAt(placement.bounds().x() + dx, placement.bounds().y() + dy).orElseThrow(), name);
    }

    @Test void retainEveryPhysicalWellAndAction() {
        retain("placer_plus", 61, 16, 54, 54);
        retain("placer_plus", 116, 6, 44, 9);
        retain("remote_placer", 25, 16, 54, 54);
        retain("remote_placer", 97, 21, 72, 45);
        retain("remote_placer", 100, 72, 65, 9);
        retain("adv_quarry", 7, 15, 162, 90);
        retain("flex_marker", 8, 71, 201, 14);
        retain("marker16", 38, 15, 140, 53);
        retain("y_setter", 68, 15, 40, 53);
        retain("quarry", 8, 20, 80, 10);
        retain("mover", 7, 39, 162, 18);
        retain("mover", 28, 20, 120, 60);
        retain("book_mover", 12, 34, 122, 18);
        retain("book_mover", 111, 30, 26, 26);
        retain("solid_fuel_quarry", 43, 26, 18, 18);
        retain("quarry_module", 43, 26, 90, 18);
        retain("workbench", 7, 17, 162, 108);
        retain("workbench", 80, 128, 85, 9);
        retain("adv_pump", 8, 22, 160, 20);
        retain("creative_generator", 8, 40, 130, 18);
        retain("mini_quarry", 43, 26, 90, 18);
        retain("mini_quarry", 70, 50, 60, 20);
        retain("filler", 92, 7, 76, 40);
        retain("filler", 7, 71, 162, 54);
    }

    @Test void fabricFlexibleMarkerKeepsFullLowerButtonsAndDistanceOnly() {
        var layout = ClassicQuarryWindows.layout("flex_marker", false, 0);
        assertEquals(1, layout.placements(new DesktopWindowBounds(84, 106, 48, 20)).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(96, 128, 24, 8)).size());
        assertTrue(layout.placements(new DesktopWindowBounds(8, 126, 52, 9)).isEmpty());
        assertTrue(layout.placements(new DesktopWindowBounds(29, 138, 162, 18)).isEmpty());
        assertEquals(new DesktopNativeLayout.Point("machine", 114, 125), layout.sourceAt(107, 119).orElseThrow());
    }

    @Test void noDuplicateLegendOrPlayerWells() {
        for (String name : ClassicQuarryMenus.NAMES)
            assertTrue(ClassicQuarryWindows.layout(name, true, 2)
                    .placements(new DesktopWindowBounds(8, 6, 10, 8)).isEmpty(), name);
        assertTrue(ClassicQuarryWindows.layout("remote_placer", true, 0)
                .placements(new DesktopWindowBounds(8, 72, 52, 9)).isEmpty());
        assertTrue(ClassicQuarryWindows.layout("adv_quarry", false, 0)
                .placements(new DesktopWindowBounds(8, 72, 52, 9)).isEmpty());
        assertEquals(56, ClassicQuarryWindows.layout("adv_quarry", false, 0).height());
        for (int rows : new int[]{2, 4, 6}) {
            var layout = ClassicQuarryWindows.layout("filter_module", true, rows);
            assertEquals(18 * rows, layout.height());
            assertEquals(1, layout.placements(new DesktopWindowBounds(151, 17 + 18 * (rows - 1), 18, 18)).size());
        }
    }
}
