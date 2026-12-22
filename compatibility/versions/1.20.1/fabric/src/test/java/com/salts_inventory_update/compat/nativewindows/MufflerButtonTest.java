package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MufflerButtonTest {
    @Test void defaultsAndRightDraggedPositions() {
        assertEquals(new DesktopWindowBounds(75, 7, 11, 11), MufflerButton.placement(75, 7, false, false, null));
        assertEquals(new DesktopWindowBounds(38, 7, 11, 11), MufflerButton.placement(2, 2, true, false, null));
        assertEquals(new DesktopWindowBounds(82, 38, 11, 11), MufflerButton.placement(82, 38, false, false, null));
        assertEquals(new DesktopWindowBounds(80, 34, 11, 11), MufflerButton.placement(44, 29, true, false, null));
    }

    @Test void configuredButtonsCannotBlockEquipmentOrWaystones() {
        int[] values = {Integer.MIN_VALUE, 0, 2, 7, 12, 19, 20, 26, 37, 38, 50, 55, 60, 64, 75, 84, Integer.MAX_VALUE};
        for (boolean creative : new boolean[]{false, true}) for (boolean aether : new boolean[]{false, true}) {
            var warp = WaystoneButton.placement(40, 25, creative, aether);
            for (int x : values) for (int y : values) {
                var b = MufflerButton.placement(x, y, creative, aether, warp);
                int left = b.x() + (aether ? 18 : 0);
                assertTrue(left >= 26 && left <= (aether ? 64 : 84));
                assertTrue(b.y() >= 7 && b.y() + b.height() <= 60);
                assertTrue(b.y() >= 20 || left >= 75 || left >= 38 && left + b.width() <= 63);
                assertTrue(b.x() >= warp.x() + warp.width() || b.x() + b.width() <= warp.x()
                    || b.y() >= warp.y() + warp.height() || b.y() + b.height() <= warp.y());
            }
        }
    }
}
