package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class CosmeticArmorTest {
    @Test void packPositionsAndCreativeConversion() {
        assertEquals(new CosmeticArmorButton.Layout(65, 68, 60, 72),
            CosmeticArmorButton.placement(65, 68, 60, 72, false, false, true, true, null));
        assertEquals(new CosmeticArmorButton.Layout(65, 68, 60, 72),
            CosmeticArmorButton.placement(96, 40, 60, 72, true, false, true, false, null));
    }

    @Test void coexistenceWithCustomWarpButtonAndEquipment() {
        for (boolean aether : new boolean[]{false, true}) for (int warpX = 26; warpX <= 59; warpX++) {
            var warp = WaystoneButton.placement(warpX, 61, false, aether);
            int shift = aether ? 18 : 0;
            for (int x : new int[]{Integer.MIN_VALUE, 39, 50, 56, 65, Integer.MAX_VALUE}) {
                var layout = CosmeticArmorButton.placement(x, 68, x, 72, false, aether, true, true, warp);
                var button = new DesktopWindowBounds(layout.x(), layout.y(), 10, 10);
                var toggle = new DesktopWindowBounds(layout.toggleX(), layout.toggleY(), 5, 5);
                assertFalse(DesktopNativeRegion.intersects(button, toggle));
                for (var b : List.of(button, toggle)) {
                    assertTrue(b.x() + shift >= 39 && b.x() + shift + b.width() <= 75);
                    assertFalse(DesktopNativeRegion.intersects(warp, b));
                }
            }
        }
    }

    @Test void nativeSkinControlsMapOntoOnlyTheFourCosmeticSlots() {
        var slots = new ArrayList<DesktopNativeView.Slot>();
        slots.add(new DesktopNativeView.Slot(5, new DesktopWindowBounds(7, 7, 18, 18), true, true));
        slots.add(new DesktopNativeView.Slot(9, new DesktopWindowBounds(7, 83, 18, 18), true, true));
        for (int i = 0; i < 4; i++) slots.add(new DesktopNativeView.Slot(46 + i,
            new DesktopWindowBounds(97 + i * 18, 61, 18, 18), false, true));
        var view = new DesktopNativeView("GuiCosArmorInventory", new DesktopWindowBounds(0, 0, 176, 166),
            new DesktopWindowBounds(7, 7, 162, 72), slots, List.of());
        var row = CosmeticArmorPanel.layout(view);
        assertEquals(72, row.width());
        assertEquals(18, row.height());
        for (var slot : slots) {
            assertEquals(slot.player() ? 0 : 1, row.placements(slot.bounds()).size());
            if (!slot.player()) {
                int center = (slot.menuSlotId() - 46) * 18 + 2;
                var toggle = row.sourceAt(center, 2).orElseThrow();
                assertEquals(slot.bounds().x() + 2, toggle.x());
                assertEquals(63, toggle.y());
            }
        }
    }
}
