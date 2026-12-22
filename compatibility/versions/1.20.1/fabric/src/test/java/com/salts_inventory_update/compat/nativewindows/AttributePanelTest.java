package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AttributePanelTest {
    @Test void nativeAndEquipmentAnchors() {
        assertEquals(new DesktopWindowBounds(63, 10, 10, 10), AttributePanel.placement(63, 10, false, false, null, null));
        assertEquals(new DesktopWindowBounds(52, 10, 10, 10), AttributePanel.placement(63, 10, false, true, null, null));
        assertEquals(new DesktopWindowBounds(34, 10, 10, 10), AttributePanel.placement(63, 10, true, true, null, null));
        assertEquals(new DesktopWindowBounds(42, 31, 10, 10), AttributePanel.placement(42, 31, false, true, null, null));
    }

    @Test void movingShortcutsAndExtremeSettingsLeaveOneReachableLocation() {
        int[] offsets = {Integer.MIN_VALUE, 7, 10, 19, 20, 26, 40, 52, 63, 65, Integer.MAX_VALUE};
        for (boolean aether : new boolean[]{false, true}) {
            for (int x : offsets) for (int y : offsets) {
                var warp = WaystoneButton.placement(x, y, false, aether);
                var sound = MufflerButton.placement(x, y, false, aether, warp);
                var button = AttributePanel.placement(x, y, aether, true, sound, warp);
                int left = button.x() + (aether ? 18 : 0);
                assertTrue(left >= 26 && left <= 65 && button.y() >= 7 && button.y() <= 50);
                assertTrue(button.y() >= 20 || left >= 38 && left <= 52);
                disjoint(button, sound);
                disjoint(button, warp);
            }
        }
    }

    private static void disjoint(DesktopWindowBounds a, DesktopWindowBounds b) {
        assertTrue(a.x() + a.width() <= b.x() || a.x() >= b.x() + b.width()
            || a.y() + a.height() <= b.y() || a.y() >= b.y() + b.height());
    }
}
