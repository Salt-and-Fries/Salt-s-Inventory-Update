package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WaystoneButtonTest {
    @Test void nativeDefaultsAndCustomOffsetsFollowThePlayerPreview() {
        var normal = new DesktopWindowBounds(58, 60, 16, 16);
        assertEquals(normal, WaystoneButton.placement(58, 60, false, false));
        assertEquals(normal, WaystoneButton.placement(88, 33, true, false));
        var moved = new DesktopWindowBounds(49, 45, 16, 16);
        assertEquals(moved, WaystoneButton.placement(49, 45, false, false));
        assertEquals(moved, WaystoneButton.placement(79, 18, true, false));
        var aether = new DesktopWindowBounds(40, 60, 16, 16);
        assertEquals(aether, WaystoneButton.placement(58, 60, false, true));
        assertEquals(aether, WaystoneButton.placement(88, 33, true, true));
    }

    @Test void unsafeOffsetsCannotCoverArmorOrOtherLaunchers() {
        int[] values = {Integer.MIN_VALUE, -1, 0, 26, 38, 39, 58, 60, 88, 100, Integer.MAX_VALUE};
        for (int x : values) for (int y : values) {
            for (boolean creative : new boolean[]{false, true}) for (boolean aether : new boolean[]{false, true}) {
                var b = WaystoneButton.placement(x, y, creative, aether);
                int left = b.x() + (aether ? 18 : 0);
                assertTrue(left >= 26 && left + b.width() <= 75);
                assertTrue(b.y() >= 20 && b.y() + b.height() <= 78);
                assertTrue(left >= 39 || b.y() + b.height() <= 68);
            }
        }
    }

    @Test void editorsAndEveryDestinationSelectionStayNativeWithoutExcludingPhysicalSlots() {
        var viewers = Set.of("waystone", "waystone_settings", "admin_selection", "inventory_selection",
            "waystone_selection", "sharestone_selection", "warp_scroll_selection", "portal_scroll_selection",
            "warp_stone_selection", "portstone_selection");
        for (String path : viewers) assertTrue(NativeOnlyMenus.IDS.contains("waystones:" + path), path);
        assertFalse(NativeOnlyMenus.IDS.contains("waystones:warp_plate"));
        assertFalse(NativeOnlyMenus.IDS.contains("waystones:waystone_modifiers"));
    }
}
