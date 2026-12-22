package com.salts_inventory_update.compat.nativewindows;

import static org.junit.jupiter.api.Assertions.*;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

class EnderStationLayoutTest {
    private static DesktopNativeView.Slot slot(int id, int x, int y) {
        return new DesktopNativeView.Slot(id, new DesktopWindowBounds(x, y, 18, 18), true, true);
    }

    private static DesktopNativeView machine(DesktopNativeView.Slot... slots) {
        var frame = new DesktopWindowBounds(0, 0, 198, 166);
        return new DesktopNativeView("Station", frame, frame, List.of(slots), List.of());
    }

    @Test void chargerRetainsArmorAndOffhandWithoutUsingTheHelmetAsTheFirstInventoryRow() {
        var view = machine(slot(3, 28, 83), slot(39, 5, 11), slot(42, 5, 65), slot(43, 5, 83));
        var layout = EnderStationLayout.build(view, false, i -> i >= 39, null);
        assertTrue(layout.placements(view.slots().get(0).bounds()).isEmpty());
        assertTrue(layout.sourceAt(5, 2).isEmpty(), "the second top bevel must be absent");
        assertTrue(layout.sourceAt(26, 2).isPresent(), "keep the station beside the bevel");
        for (var equipment : view.slots().subList(1, 4)) {
            var targets = layout.placements(equipment.bounds());
            assertEquals(1, targets.size());
            var cell = targets.get(0).bounds();
            var hit = layout.sourceAt(cell.x() + 9, cell.y() + 9).orElseThrow();
            assertEquals(equipment.bounds().x() + 9, hit.x());
            assertEquals(equipment.bounds().y() + 9, hit.y());
        }
    }

    @Test void ioReplacesParkedForgeInventoryAndRetainsTheOriginalPointerCoordinates() {
        var scene = new DesktopWindowBounds(5, 81, 166, 80);
        var layout = EnderStationLayout.build(machine(slot(0, 7, -917)), false, i -> false, scene);
        var hit = layout.sourceAt(84, layout.height() - 1).orElseThrow();
        assertEquals("io", hit.regionId());
        assertEquals(160, hit.y());
        assertTrue(layout.sourceAt(84, layout.height()).isEmpty());
    }

    @Test void conduitTabsKeepOriginalActionsWhenWrappedAroundTheShorterBody() {
        var layout = EnderStationLayout.conduit(9);
        assertEquals(198, layout.width());
        assertEquals(108, layout.height());
        assertTrue(layout.sourceAt(19, 109).isEmpty());
        for (int i = 0; i < 9; i++) {
            var hit = layout.exteriorSourceAt(219 + 24 * (i / 4), 32 + 24 * (i % 4)).orElseThrow();
            assertEquals("conduit-tab-" + i, hit.regionId());
            assertEquals(215, hit.x());
            assertEquals(16 + 24 * i, hit.y());
        }
        assertTrue(layout.exteriorSourceAt(267, 56).isEmpty());
    }

    @Test void filtersPreserveEveryRowAndPlaceBackClearOfTheOptions() {
        for (int rows : new int[] {1, 2, 4}) {
            int height = rows * 18;
            var last = new DesktopNativeView.Slot(9 * rows - 1,
                    new DesktopWindowBounds(157, 26 + height - 18, 18, 18), false, true);
            var layout = EnderStationLayout.filter(machine(last, slot(9 * rows, 13, 44 + height)));
            assertEquals(1, layout.placements(last.bounds()).size());
            var back = layout.sourceAt(8, height + 10).orElseThrow();
            assertEquals(11, back.x());
            assertEquals(11, back.y());
            var toggle = layout.sourceAt(153, height + 10).orElseThrow();
            assertEquals(166, toggle.x());
            assertEquals(height + 35, toggle.y());
            assertTrue(layout.sourceAt(1, height + 20).isEmpty());
        }
    }

    @Test void redstoneControlsAreFullyClickableAndNeverReachTheInventory() {
        var counter = EnderStationLayout.redstone("redstone_count_filter");
        assertEquals(20, counter.sourceAt(73, 0).orElseThrow().y());
        assertEquals(60, counter.sourceAt(132, 40).orElseThrow().y());
        assertEquals(15, counter.sourceAt(28, 10).orElseThrow().x());
        var channels = EnderStationLayout.redstone("redstone_and_filter");
        assertEquals(75, channels.sourceAt(103, 0).orElseThrow().x());
        assertEquals(16, channels.height());
        assertTrue(EnderStationLayout.redstone("redstone_timer_filter").sourceAt(28, 10).isEmpty());
    }

    @Test void obeliskSceneReplacesTheBodyInPlace() {
        var scene = new DesktopWindowBounds(7, 7, 136, 102);
        var layout = EnderStationLayout.build(machine(), false, i -> false, scene);
        assertEquals(1, layout.regions().size());
        assertEquals(1, layout.placements(scene).size());
    }
}
