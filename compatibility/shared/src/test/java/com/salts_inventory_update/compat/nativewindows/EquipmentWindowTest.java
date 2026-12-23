package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

final class EquipmentWindowTest {
    @Test void tackleAndRodStayAlignedIncludingTheLastTwoSockets() {
        var layout = new EquipmentWindow(EquipmentMenus.TACKLE).layout();
        for (int y = 7; y < 79; y += 18)
            for (int x = 7; x < 79; x += 18)
                assertEquals(1, layout.placements(new DesktopWindowBounds(x, y, 18, 18)).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(116, 20, 18, 18)).size());
        for (int y : new int[]{43, 66})
            for (int x : new int[]{105, 128})
                assertEquals(1, layout.placements(new DesktopWindowBounds(x, y, 18, 18)).size());
        assertTrue(layout.placements(new DesktopWindowBounds(8, 80, 70, 9)).isEmpty());
        assertTrue(layout.placements(new DesktopWindowBounds(7, 89, 162, 76)).isEmpty());
    }

    @Test void fuelAnimationAndPowerMeterExtendOutsideTheSlotBounds() {
        var layout = new EquipmentWindow(EquipmentMenus.CHARGER).layout();
        for (var part : new DesktopWindowBounds[]{new DesktopWindowBounds(7, 7, 18, 72),
                new DesktopWindowBounds(64, 25, 18, 35), new DesktopWindowBounds(118, 42, 18, 18)})
            assertEquals(part.height(), layout.placements(part).get(0).bounds().height());
        assertTrue(layout.placements(new DesktopWindowBounds(55, 8, 85, 9)).isEmpty());
        assertTrue(layout.placements(new DesktopWindowBounds(7, 82, 162, 76)).isEmpty());
    }
}
