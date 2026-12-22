package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DarkModeButtonTest {
    @Test void usesAtmOffsetsAndKeepsButtonInsideInventoryWidth() {
        assertEquals(50, DarkModeButton.placement(50, 111, 176, null));
        assertEquals(0, DarkModeButton.placement(Integer.MIN_VALUE, 111, 176, null));
        assertEquals(116, DarkModeButton.placement(Integer.MAX_VALUE, 111, 176, null));
        assertEquals(50, DarkModeButton.placement(50, 111, 176,
            DesktopWindowRegion.visualAndInteractive(60, 81, 30, 30)));
    }

    @Test void movedTrashTabAlwaysLeavesAnAccessibleButton() {
        for (int desired : new int[]{0, 4, 50, 76, 116, Integer.MAX_VALUE}) {
            for (int tabX = -30; tabX <= 176; tabX++) {
                var tab = DesktopWindowRegion.visualAndInteractive(tabX, 104, 30, 26);
                int x = DarkModeButton.placement(desired, 111, 176, tab);
                assertTrue(x >= 0 && x + 60 <= 176);
                assertTrue(x + 60 <= tabX || x >= tabX + 30);
            }
        }
    }
}
