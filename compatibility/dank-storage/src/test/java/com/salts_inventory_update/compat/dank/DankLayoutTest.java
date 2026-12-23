package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class DankLayoutTest {
    private static DesktopNativeLayout layout(int rows, boolean classic, boolean open) {
        var image = new DesktopWindowBounds(0, 0, 176, 114 + 18 * rows);
        var widgets = classic ? List.<DesktopNativeView.Widget>of() :
                List.of(new DesktopNativeView.Widget("sort", "button", null,
                                new DesktopWindowBounds(-89, 24, 90, 16), open, true),
                        new DesktopNativeView.Widget("auto", "button", null,
                                new DesktopWindowBounds(-89, 44, 90, 16), open, true));
        var view = new DesktopNativeView("tfar.dankstorage.client.screens."
                + (classic ? "CDankStorageScreen" : "DankScreen"), image, image, List.of(), widgets);
        return DankLayout.bag(rows, view);
    }

    private static void roundTrip(DesktopNativeLayout layout, DesktopWindowBounds button) {
        var placements = layout.placements(button);
        assertEquals(1, placements.size());
        var projected = placements.get(0);
        assertTrue(projected.interactive());
        double x = projected.bounds().x() + button.width() - 0.5;
        double y = projected.bounds().y() + button.height() - 0.5;
        var pointer = (projected.exterior() ? layout.exteriorSourceAt(x, y) : layout.sourceAt(x, y)).orElseThrow();
        assertEquals(button.x() + button.width() - 0.5, pointer.x());
        assertEquals(button.y() + button.height() - 0.5, pointer.y());
    }

    @Test void keepsEveryTierAndFrequencyControlsButNoPlayerInventoryOrHiddenBag() {
        for (int rows : List.of(1, 2, 3, 4, 5, 6, 9)) for (boolean classic : List.of(true, false)) {
            var layout = layout(rows, classic, false);
            assertEquals(162, layout.width());
            assertEquals(29 + rows * 18, layout.height());
            for (int slot = 0; slot < rows * 9; slot++)
                roundTrip(layout, new DesktopWindowBounds(7 + slot % 9 * 18, 17 + slot / 9 * 18, 18, 18));
            roundTrip(layout, new DesktopWindowBounds(classic ? 101 : 85, 4, 12, 12));
            roundTrip(layout, new DesktopWindowBounds(classic ? 143 : 127, 4, 26, 12));
            roundTrip(layout, new DesktopWindowBounds(155, 18 + 18 * rows, 12, 12));
            roundTrip(layout, new DesktopWindowBounds(92, 20 + 18 * rows, 56, 12));
            roundTrip(layout, new DesktopWindowBounds(88, 20 + 18 * rows, 68, 12));
            var seam = layout.regions().stream().filter(r -> r.id().equals("editor-base")).findFirst().orElseThrow();
            assertFalse(seam.interactive());
            assertEquals(28 + 18 * rows, seam.y());
            assertEquals(new DesktopWindowBounds(59, 85 + 18 * rows, 110, 1), seam.source());
            assertTrue(layout.placements(new DesktopWindowBounds(-100, -100, 18, 18)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(7, 31 + rows * 18, 18, 18)).isEmpty());
            assertTrue(layout.placements(new DesktopWindowBounds(7, 20 + rows * 18, 51, 9)).isEmpty());
            assertTrue(layout.exteriorSourceAt(-48, 32).isEmpty());
        }
    }

    @Test void framesBothVisibleSettingsWithoutDependingOnScreenWidthOrMovingTheBag() {
        for (int rows : List.of(1, 2, 3, 4, 5, 6, 9)) {
            var closed = layout(rows, false, false);
            var open = layout(rows, false, true);
            assertEquals(closed.width(), open.width());
            assertEquals(closed.height(), open.height());
            roundTrip(open, new DesktopWindowBounds(157, 4, 12, 12));
            for (int y : List.of(24, 44)) {
                var button = new DesktopWindowBounds(-89, y, 90, 16);
                roundTrip(open, button);
                assertTrue(closed.placements(button).isEmpty());
            }
            assertTrue(open.exteriorSourceAt(-48, 42).isEmpty());
            assertTrue(open.exteriorSourceAt(-99, 32).isEmpty());
            assertTrue(open.exteriorSourceAt(-1, 32).isEmpty());
            int area = open.regions().stream().filter(region -> region.exterior())
                    .mapToInt(region -> region.source().width() * region.source().height()).sum();
            assertEquals(100 * 46, area);
            for (var region : open.regions()) if (region.exterior() && !region.interactive())
                assertTrue(region.source().x() >= 0, "No transparent pixels outside the native bag");
        }
    }
}
