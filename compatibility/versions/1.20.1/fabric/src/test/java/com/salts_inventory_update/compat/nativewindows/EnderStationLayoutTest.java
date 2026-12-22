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

    @Test void obeliskSceneReplacesTheBodyInPlace() {
        var scene = new DesktopWindowBounds(7, 7, 136, 102);
        var layout = EnderStationLayout.build(machine(), false, i -> false, scene);
        assertEquals(1, layout.regions().size());
        assertEquals(1, layout.placements(scene).size());
    }
}
