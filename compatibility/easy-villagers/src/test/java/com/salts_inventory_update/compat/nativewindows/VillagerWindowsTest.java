package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class VillagerWindowsTest {
    private static void well(DesktopNativeLayout layout, int x, int y) {
        var bounds = new DesktopWindowBounds(x - 1, y - 1, 18, 18);
        var placements = layout.placements(bounds);
        assertEquals(1, placements.size());
        var cell = placements.get(0);
        for (int d : new int[]{0, 8, 17}) {
            assertEquals(new DesktopNativeLayout.Point(cell.regionId(), x - 1 + d, y - 1 + d),
                    layout.sourceAt(cell.bounds().x() + d, cell.bounds().y() + d).orElseThrow());
        }
    }

    @Test void keepsLabelsAndAllMachineWellsWithoutPlayerInventory() {
        var processor = PiglinBarterer.inputOutput();
        var viewer = VillagerWindows.viewer();
        var output = VillagerWindows.output();
        for (int x = 52; x < 124; x += 18) {
            well(output, x, 20);
            well(processor, x, 20);
            well(processor, x, 51);
            for (int y : new int[]{20, 38, 69}) well(viewer, x, y);
        }
        for (var layout : List.of(processor, viewer, output))
            assertEquals(1, layout.placements(new DesktopWindowBounds(8, 9, 160, 9)).size());
        assertTrue(processor.placements(new DesktopWindowBounds(7, 71, 162, 72)).isEmpty());
        assertTrue(viewer.placements(new DesktopWindowBounds(7, 89, 162, 72)).isEmpty());
        assertTrue(output.placements(new DesktopWindowBounds(7, 40, 162, 72)).isEmpty());
    }

    @Test void lockedPreviewAndBothTradeDirectionsHaveTheirNativeHitAreas() {
        var trader = VillagerWindows.trader();
        well(trader, 36, 21);
        well(trader, 62, 21);
        well(trader, 120, 22);
        for (int x = 53; x < 125; x += 18) {
            well(trader, x, 57);
            well(trader, x, 88);
        }
        assertEquals(1, trader.placements(new DesktopWindowBounds(83, 19, 28, 21)).size());
        assertTrue(trader.placements(new DesktopWindowBounds(7, 109, 162, 72)).isEmpty());
        for (int side = 0; side < 2; side++) {
            int x = side == 0 ? 8 : 152;
            var button = trader.placements(new DesktopWindowBounds(x, 19, 16, 20)).get(0).bounds();
            var edge = trader.sourceAt(button.x() + 15, button.y() + 19).orElseThrow();
            assertEquals(side, VillagerWindows.direction(edge.x(), edge.y()));
            assertEquals(side, VillagerWindows.direction(x, 19));
            assertEquals(-1, VillagerWindows.direction(x - 1, 19));
            assertEquals(-1, VillagerWindows.direction(x + 16, 19));
            assertEquals(-1, VillagerWindows.direction(x, 39));
        }
    }

    @Test void tradeCycleButtonStaysBetweenTitleAndDetailsOnBothSides() {
        for (boolean right : new boolean[]{false, true}) {
            var area = VillagerCycle.location(254, right);
            assertTrue(area.interactive() && area.visual());
            assertTrue(area.x() >= 6 + 98 && area.x() + area.width() <= 254 - 6);
            assertTrue(area.y() >= 16 && area.y() + area.height() <= 16 + 16);
        }
    }
}
