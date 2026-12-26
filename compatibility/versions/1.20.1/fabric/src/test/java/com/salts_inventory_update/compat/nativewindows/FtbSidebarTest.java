package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FtbSidebarTest {
    @Test void inputMustStillLandOnThePaintedIcon() {
        assertTrue(FtbSidebar.insideIcon(35, 18, 35, 18));
        assertTrue(FtbSidebar.insideIcon(35, 18, 50.99, 33.99));
        assertFalse(FtbSidebar.insideIcon(35, 18, 51, 26));
        assertFalse(FtbSidebar.insideIcon(35, 18, 44, 34));
        assertFalse(FtbSidebar.insideIcon(35, 18, 34.99, 26));
        assertFalse(FtbSidebar.insideIcon(35, 18, 26, 26));
    }

    @Test void theNativeGridStaysInItsCornerWhileInventoryMoves() {
        for (int ownerX : new int[]{0, 120, 320}) for (int ownerY : new int[]{0, 45, 170}) {
            for (int x : new int[]{0, 502}) for (int y : new int[]{0, 334}) {
                var area = FtbSidebar.bounds(x, y, 136, 68, ownerX, ownerY);
                assertTrue(area.contains(ownerX, ownerY, x, y));
                assertTrue(area.contains(ownerX, ownerY, x + 135.9, y + 67.9));
                assertFalse(area.contains(ownerX, ownerY, x + 136, y));
                assertFalse(area.contains(ownerX, ownerY, x, y + 68));
                assertFalse(area.contains(ownerX, ownerY, x - 0.1, y));
                assertFalse(area.constrainsWindow());
                assertEquals(DesktopHitRole.CONTROL, area.role());
                assertTrue(area.visual() && area.interactive());
            }
        }
    }
}
