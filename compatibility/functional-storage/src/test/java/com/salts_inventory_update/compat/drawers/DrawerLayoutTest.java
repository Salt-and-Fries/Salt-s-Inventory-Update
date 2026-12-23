package com.salts_inventory_update.compat.drawers;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DrawerLayoutTest {
    private static void hit(DesktopNativeLayout layout, int x, int y, int w, int h) {
        var places = layout.placements(new DesktopWindowBounds(x, y, w, h));
        assertEquals(1, places.size());
        var point = places.get(0).bounds();
        for (double dx : new double[]{0, w - 0.5}) for (double dy : new double[]{0, h - 0.5}) {
            var source = layout.sourceAt(point.x() + dx, point.y() + dy).orElseThrow();
            assertEquals(x + dx, source.x());
            assertEquals(y + dy, source.y());
        }
    }

    @Test void priorityAndUpgradesRemainInteractiveWithoutPlayerSlots() {
        var drawer = DrawerLayout.drawer();
        hit(drawer, 64, 16, 48, 48);
        hit(drawer, 115, 30, 50, 16);
        for (int i = 0; i < 4; i++) hit(drawer, 9 + 18 * i, 69, 18, 18);
        for (int i = 0; i < 3; i++) hit(drawer, 113 + 18 * i, 69, 18, 18);
        assertTrue(drawer.placements(new DesktopWindowBounds(8, 91, 46, 9)).isEmpty());
        assertTrue(drawer.placements(new DesktopWindowBounds(7, 101, 18, 18)).isEmpty());
        for (boolean priority : new boolean[]{false, true}) {
            var controller = DrawerLayout.controller(priority, 95);
            hit(controller, 9, 69, 72, 18);
            assertEquals(priority, !controller.placements(new DesktopWindowBounds(115, 30, 50, 16)).isEmpty());
            if (priority) hit(controller, 115, 30, 50, 16);
            for (boolean preview : new boolean[]{false, true}) {
                var ender = DrawerLayout.ender(preview, priority);
                if (preview) hit(ender, 64, 16, 48, 48);
                if (priority) hit(ender, 115, 30, 50, 16);
                hit(ender, 113, 69, 54, 18);
                assertTrue(ender.placements(new DesktopWindowBounds(9, 69, 18, 18)).isEmpty());
            }
        }
    }

    @Test void translatedControllerNamesCanUseTheTitleBarWithoutExpandingPastNineColumns() {
        for (boolean priority : new boolean[]{false, true}) {
            int bank = priority ? 134 : 72;
            for (int title : new int[]{31, 95, 135, 251}) {
                var controller = DrawerLayout.controller(priority, title);
                int width = controller.width();
                assertEquals(Math.max(bank, Math.min(162, title + 26)), width);
                assertEquals((width - bank) / 2,
                        controller.placements(new DesktopWindowBounds(9, 69, 72, 18)).get(0).bounds().x());
                hit(controller, 9, 69, 72, 18);
                if (priority) hit(controller, 115, 30, 50, 16);
            }
        }
    }

    @Test void armoryKeepsTheFilterAllThirtyTwoCellsAndTheWholeScrollbar() {
        var layout = DrawerLayout.armory();
        hit(layout, 96, 4, 72, 12);
        hit(layout, 158, 18, 12, 72);
        for (int slot = 0; slot < 32; slot++) hit(layout, 7 + slot % 8 * 18, 18 + slot / 8 * 18, 18, 18);
        assertTrue(layout.placements(new DesktopWindowBounds(8, 6, 68, 9)).isEmpty());
        assertTrue(layout.placements(new DesktopWindowBounds(7, 101, 18, 18)).isEmpty());
    }
}
