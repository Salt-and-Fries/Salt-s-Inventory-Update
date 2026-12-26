package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class DimWindowTest {
    @Test void drawerHitTargetsTrackTheOriginalAnimation() {
        var chest = new DimWindow(false);
        var disabled = chest.layout(162, -1, 0, 0, 440, 320);
        assertTrue(disabled.exteriorSourceAt(180, 10).isEmpty());
        assertEquals(1, disabled.placements(new DesktopWindowBounds(7, 17, 162, 108)).size());
        assertTrue(disabled.placements(new DesktopWindowBounds(7, 139, 162, 76)).isEmpty());
        for (int width = 0; width <= 80; width += 10) {
            var view = chest.layout(162, width, 0, 0, 440, 320);
            assertEquals(162, view.width());
            assertEquals(108, view.height());
            assertEquals("toggle", view.exteriorSourceAt(180, 10).orElseThrow().regionId());
            assertTrue(view.exteriorSourceAt(178 + width, 50).isEmpty());
            if (width > 0) assertEquals("settings", view.exteriorSourceAt(177 + width, 50).orElseThrow().regionId());
            assertTrue(view.exteriorSourceAt(177, 200).isEmpty());
            assertEquals(width > 0 ? 2 : 0, view.regions().stream().filter(r -> !r.interactive() && r.exterior()).count());
        }
    }

    @Test void tankKeepsFluidAndControlsOnScreenAtBottomRight() {
        var layout = new DimWindow(true).layout(172, 80, 250, 215, 440, 320);
        assertEquals(1, layout.placements(new DesktopWindowBounds(10, 20, 18, 62)).size());
        var tab = layout.placements(new DesktopWindowBounds(176, 16, 20, 20)).get(0);
        assertEquals(-20, tab.bounds().x());
        var controls = layout.placements(new DesktopWindowBounds(176, 36, 80, 180)).get(0);
        assertTrue(controls.exterior());
        assertEquals(-80, controls.bounds().x());
        assertEquals(320, 215 + controls.bounds().y() + controls.bounds().height());
        var corner = layout.placements(new DesktopWindowBounds(0, 219, 3, 3)).get(0);
        assertEquals(new DesktopWindowBounds(-83, 102, 3, 3), corner.bounds());
        assertTrue(layout.exteriorSourceAt(-81, 104).isEmpty());
    }

    @Test void chestCanFoldItsOpenDrawerWithoutMovingOverTheInventory() {
        var chest = new DimWindow(false);
        var drawer = new DesktopWindowBounds(176, 36, 80, 180);
        for (int width : new int[]{640, 427, 640}) {
            var layout = chest.layout(186, 80, 208, 25, width, 300);
            var attachment = layout.placements(drawer).get(0).bounds();
            int x = 208 + attachment.x();
            assertTrue(x >= 0 && x + attachment.width() <= width);
            assertTrue(x >= 231 + 178 || x + attachment.width() <= 231);
            assertEquals(width == 427, attachment.x() < 0);
            assertEquals("settings", layout.exteriorSourceAt(attachment.x() + 40, 80).orElseThrow().regionId());
        }
    }
}
