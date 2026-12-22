package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class ToolBeltWindowsTest {
    @Test void twoToNineUpgradedSlotsRetainArtworkAndDirectHits() {
        for (int size = 2; size <= 9; size++) {
            int x = 7 + (9 - size) * 9;
            var slots = new ArrayList<DesktopNativeView.Slot>();
            for (int i = 0; i < size; i++) slots.add(new DesktopNativeView.Slot(i,
                new DesktopWindowBounds(x + i * 18, 19, 18, 18), false, true));
            slots.add(new DesktopNativeView.Slot(size, new DesktopWindowBounds(7, 50, 18, 18), true, true));
            var view = new DesktopNativeView("BeltScreen", new DesktopWindowBounds(0, 0, 176, 133),
                new DesktopWindowBounds(7, 19, 162, 18), slots, List.of());
            var layout = ToolBeltWindows.layout(view, false);
            assertEquals(size * 18, layout.width());
            assertEquals(18, layout.height());
            for (int i = 0; i < size; i++) {
                var hit = layout.sourceAt(i * 18 + 9, 9).orElseThrow();
                assertEquals(x + i * 18 + 9, hit.x());
                assertEquals(28, hit.y());
            }
            assertTrue(layout.placements(slots.get(size).bounds()).isEmpty());
        }
    }

    @Test void equipmentRouteExposesOnlyTheExtraSlot() {
        var cells = List.of(
            new DesktopNativeView.Slot(0, new DesktopWindowBounds(153, 27, 18, 18), false, true),
            new DesktopNativeView.Slot(1, new DesktopWindowBounds(97, 17, 18, 18), false, true),
            new DesktopNativeView.Slot(9, new DesktopWindowBounds(7, 83, 18, 18), true, true),
            new DesktopNativeView.Slot(45, new DesktopWindowBounds(76, 61, 18, 18), true, true),
            new DesktopNativeView.Slot(46, new DesktopWindowBounds(76, 43, 18, 18), false, true));
        var view = new DesktopNativeView("BeltSlotScreen", new DesktopWindowBounds(0, 0, 176, 166),
            new DesktopWindowBounds(7, 7, 164, 72), cells, List.of());
        var layout = ToolBeltWindows.layout(view, true);
        assertEquals(18, layout.width());
        assertEquals(18, layout.height());
        for (var cell : cells) assertEquals(cell.menuSlotId() == 46 ? 1 : 0, layout.placements(cell.bounds()).size());
    }
}
