package com.salts_inventory_update.compat.pneumatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class PneumaticWindowsTest {
    private static DesktopNativeView view(int width, int height, int firstPlayerY, DesktopNativeView.Widget... tabs) {
        var image = new DesktopWindowBounds(0, 0, width, height);
        var cell = new DesktopWindowBounds(7, firstPlayerY - 1, 18, 18);
        return new DesktopNativeView("PNC", image, image,
                List.of(new DesktopNativeView.Slot(10, cell, true, true)), List.of(tabs));
    }

    private static void retained(DesktopNativeLayout layout, DesktopWindowBounds nativeBounds) {
        var placements = layout.placements(nativeBounds);
        assertEquals(1, placements.size());
        var cell = placements.get(0).bounds();
        var point = layout.sourceAt(cell.x(), cell.y()).orElseThrow();
        assertEquals(nativeBounds.x(), point.x());
        assertEquals(nativeBounds.y(), point.y());
    }

    @Test void machineControlsBelowTheInventoryCaptionRemainInteractive() {
        var layout = PneumaticLayout.compose("vacuum_trap", view(176, 166, 84));
        retained(layout, new DesktopWindowBounds(98, 14, 17, 65));
        retained(layout, new DesktopWindowBounds(152, 66, 14, 14));
        retained(layout, new DesktopWindowBounds(7, 28, 36, 36));
        assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 18, 18)).isEmpty());
        var station = PneumaticLayout.compose("charging_station", view(176, 182, 25));
        retained(station, new DesktopWindowBounds(7, 24, 18, 72));
        retained(station, new DesktopWindowBounds(27, 78, 18, 18));
        retained(station, new DesktopWindowBounds(129, 80, 14, 14));
        assertTrue(station.placements(new DesktopWindowBounds(7, 100, 18, 18)).isEmpty());
    }

    @Test void plantDropsTheCustomTitleButRetainsBothTanksAndTheDumpButton() {
        var layout = PneumaticLayout.compose("thermopneumatic_processing_plant", view(176, 212, 130));
        assertTrue(layout.placements(new DesktopWindowBounds(8, 5, 160, 9)).isEmpty());
        retained(layout, new DesktopWindowBounds(37, 18, 18, 18));
        retained(layout, new DesktopWindowBounds(13, 19, 16, 64));
        retained(layout, new DesktopWindowBounds(14, 86, 14, 14));
        retained(layout, new DesktopWindowBounds(97, 105, 72, 18));
    }

    @Test void storageGridAndMagnetControlsUseSeparateFragments() {
        var chest = PneumaticLayout.compose("smart_chest", view(234, 216, 130));
        retained(chest, new DesktopWindowBounds(7, 17, 216, 108));
        retained(chest, new DesktopWindowBounds(186, 147, 36, 36));
        retained(chest, new DesktopWindowBounds(196, 189, 12, 12));
        assertTrue(chest.placements(new DesktopWindowBounds(7, 129, 162, 76)).isEmpty());
    }

    @Test void upgradeManagersKeepTheirReturnButtonAndAllNineSlots() {
        for (String device : List.of("armor", "drone", "minigun", "jackhammer", "amadron")) {
            var layout = PneumaticLayout.compose("charging_" + device, view(176, 182, 100));
            assertTrue(layout.placements(new DesktopWindowBounds(26, 5, 124, 9)).isEmpty());
            retained(layout, new DesktopWindowBounds(8, 5, 16, 16));
            retained(layout, new DesktopWindowBounds(6, 44, 32, 32));
            retained(layout, new DesktopWindowBounds(43, 33, 54, 54));
            assertTrue(layout.placements(new DesktopWindowBounds(7, 99, 162, 76)).isEmpty());
        }
    }

    @Test void framePickersKeepSeparateRowsAboveThePlayerGrid() {
        for (String type : List.of("provider", "storage", "requester")) {
            var layout = PneumaticLayout.compose("logistics_frame_" + type, view(176, 216, 134));
            retained(layout, new DesktopWindowBounds(7, 28, 162, 54));
            retained(layout, new DesktopWindowBounds(7, 100, 162, 18));
            retained(layout, new DesktopWindowBounds(5, 88, 12, 12));
            assertTrue(layout.placements(new DesktopWindowBounds(7, 133, 162, 76)).isEmpty());
        }
    }

    @Test void everyOriginalMenuHasOneRoute() {
        var routes = new java.util.HashSet<>(PneumaticMachines.TYPES);
        assertEquals(51, routes.size());
        for (String nativeMenu : PneumaticMachines.NATIVE)
            assertTrue(routes.add(nativeMenu), nativeMenu);
        assertEquals(58, routes.size());
    }

    @Test void puzzleKeepsAllRowsAndControlsWithoutAnInventory() {
        var image = new DesktopWindowBounds(0, 0, 176, 238);
        var view = new DesktopNativeView("puzzle", image, image, List.of(), List.of());
        var layout = PneumaticLayout.compose("security_station_hacking", view);
        for (int row = 0; row < 7; row++) for (int col = 0; col < 5; col++)
            retained(layout, new DesktopWindowBounds(7 + col * 31, 21 + row * 31, 18, 18));
        retained(layout, new DesktopWindowBounds(8, 7, 160, 9));
        retained(layout, new DesktopWindowBounds(152, 95, 18, 18));
        retained(layout, new DesktopWindowBounds(152, 143, 18, 18));
    }

    @Test void frameEditsCannotCrossBetweenHeldOrPlacedTargets() {
        assertTrue(PneumaticMachines.frameTarget(true, 0, -1));
        assertTrue(PneumaticMachines.frameTarget(false, 7, 7));
        assertFalse(PneumaticMachines.frameTarget(true, 7, 7));
        assertFalse(PneumaticMachines.frameTarget(false, 7, -1));
        assertFalse(PneumaticMachines.frameTarget(false, 7, 8));
        assertFalse(PneumaticMachines.frameTarget(false, -1, -1));
    }

    @Test void movingTabsKeepTheSameHitTargetsOnBothSides() {
        for (int width : new int[] {18, 52, 132}) {
            var left = new DesktopWindowBounds(-width, 5, width, 38);
            var right = new DesktopWindowBounds(177, 46, 18, 18);
            var layout = PneumaticLayout.compose("air_compressor", view(176, 166, 84,
                    new DesktopNativeView.Widget("left", "pnc-tab", null, left, true, true),
                    new DesktopNativeView.Widget("right", "pnc-tab", null, right, true, true)));
            assertEquals(168, layout.width());
            assertEquals(new DesktopNativeLayout.Point("left", -width, 5),
                    layout.exteriorSourceAt(-width, 5).orElseThrow());
            assertEquals(new DesktopNativeLayout.Point("right", 194, 63),
                    layout.exteriorSourceAt(201, 63).orElseThrow());
            assertTrue(layout.exteriorSourceAt(184, 45).isEmpty());
            assertTrue(layout.exteriorSourceAt(0, 5).isEmpty());
        }
    }
}
