package com.salts_inventory_update.compat.oritech;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class OritechLayoutTest {
    private static DesktopNativeLayout layout(int height, int titleWidth) {
        var image = new DesktopWindowBounds(0, 0, 176, height);
        var widgets = List.of(
                new DesktopNativeView.Widget("left", "oritech:panel", null,
                        new DesktopWindowBounds(-26, -6, 30, 106), true, true),
                new DesktopNativeView.Widget("right", "oritech:panel", null,
                        new DesktopWindowBounds(166, 8, 85, 113), true, true),
                new DesktopNativeView.Widget("ori-help", "oritech:help", null,
                        new DesktopWindowBounds(-11, height - 15, 18, 18), true, true));
        return OritechLayout.machine(new DesktopNativeView("machine", image, image, List.of(), widgets), titleWidth, "charger");
    }

    @Test void slotsAndOutputSliderStopAtTheTrayBoundaryOnBothHeights() {
        for (int height : List.of(166, 186)) {
            var layout = layout(height, 80);
            assertEquals(1, layout.placements(new DesktopWindowBounds(143, height - 102, 18, 18)).size());
            assertEquals(1, layout.placements(new DesktopWindowBounds(35, height - 92, 134, 8)).size());
            for (int x = 7; x < 160; x += 18)
                assertTrue(layout.placements(new DesktopWindowBounds(x, height - 83, 18, 18)).isEmpty());
        }
    }

    @Test void bothTraysAndHelpRemainInteractiveWhenTheTitleWidens() {
        var layout = layout(166, 205);
        assertEquals(277, layout.width());
        for (int row = 0; row < 5; row++) {
            var cell = new DesktopWindowBounds(-21, row * 19 - 1, 18, 18);
            var placement = layout.placements(cell);
            assertEquals(1, placement.size());
            assertTrue(placement.get(0).exterior());
            var hit = layout.exteriorSourceAt(-12, placement.get(0).bounds().y() + 9).orElseThrow();
            assertEquals("left", hit.regionId());
            assertEquals(cell.y() + 9, hit.y());
        }
        var addon = layout.exteriorSourceAt(layout.width() + 22, 93).orElseThrow();
        assertEquals("right", addon.regionId());
        assertEquals(186, addon.x());
        assertTrue(layout.exteriorSourceAt(layout.width() + 11, 103).isEmpty());
        assertEquals(176, layout.exteriorSourceAt(layout.width() + 12, 103).orElseThrow().x());
        assertEquals("help", layout.exteriorSourceAt(-5, 9).orElseThrow().regionId());
        assertTrue(layout.exteriorSourceAt(0, 9).isEmpty());
    }

    @Test void addonPreviewOwnsTheCanvasAndKeepsItsDismissalStrip() {
        var image = new DesktopWindowBounds(0, 0, 176, 166);
        var popup = new DesktopWindowBounds(-15, -52, 206, 264);
        var widgets = List.of(new DesktopNativeView.Widget("ori-overlay", "oritech:overlay", null, popup, true, true));
        var plan = OritechLayout.machine(new DesktopNativeView("machine", image, image, List.of(), widgets), 70, "pulverizer");
        assertEquals(1, plan.regions().size());
        assertEquals("overlay", plan.sourceAt(3, 3).orElseThrow().regionId());
        assertEquals(-12, plan.sourceAt(3, 3).orElseThrow().x());
        assertTrue(plan.sourceAt(205, 263).isPresent());
        assertTrue(plan.sourceAt(206, 263).isEmpty());
    }

    @Test void filterRetainsEverySampleAndTheLastLetterOfComponents() {
        var image = new DesktopWindowBounds(0, 0, 176, 166);
        var view = new DesktopNativeView("filter", image, image, List.of(), List.of());
        var plan = OritechLayout.machine(view, 40, "item_filter");
        for (int i = 0; i < 12; i++)
            assertEquals(1, plan.placements(new DesktopWindowBounds(5 + i % 4 * 20, 18 + i / 4 * 20, 18, 18)).size());
        assertTrue(plan.regions().get(0).contains(173, 65));
        assertFalse(plan.regions().get(0).contains(8, 83));
    }

    @Test void reactorPortRetainsOneWholeCenteredWell() {
        var image = new DesktopWindowBounds(0, 0, 176, 166);
        var cell = new DesktopWindowBounds(79, 34, 18, 18);
        var slots = List.of(new DesktopNativeView.Slot(0, cell, false, true),
                new DesktopNativeView.Slot(1, new DesktopWindowBounds(7, 83, 18, 18), true, true));
        var plan = OritechLayout.machine(new DesktopNativeView("port", image, image, slots, List.of()), 149, "fuel_port");
        assertEquals(18, plan.height());
        assertEquals(cell, plan.regions().get(0).source());
        assertEquals((plan.width() - 18) / 2, plan.placements(cell).get(0).bounds().x());
    }
}
