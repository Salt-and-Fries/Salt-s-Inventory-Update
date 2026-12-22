package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class AetherIIGuidebookTest {
    @Test void nativeLauncherMovesWithInventoryAndLeavesOuterCornersAvailable() {
        var tab = AetherIIGuidebook.bounds(178, 86, 100, 22);
        assertEquals(39, tab.x());
        assertEquals(88, tab.y());
        assertTrue(tab.visual() && tab.interactive() && tab.constrainsWindow());
        assertEquals(DesktopHitRole.CONTROL, tab.role());
        for (int origin : new int[]{0, 173, 250}) {
            assertTrue(tab.contains(origin, 72, origin + 39, 160));
            assertTrue(tab.contains(origin, 72, origin + 138, 181));
            assertFalse(tab.contains(origin, 72, origin + 139, 181));
            assertFalse(tab.contains(origin, 72, origin + 138, 182));
        }
    }

    @Test void onlyTheBookNeedsItsNativeTabLifecycle() {
        assertTrue(NativeOnlyMenus.IDS.contains("aether_ii:guidebook"));
        assertFalse(NativeOnlyMenus.IDS.contains("aether_ii:altar"));
        assertFalse(NativeOnlyMenus.IDS.contains("aether_ii:artisans_bench"));
    }
}
