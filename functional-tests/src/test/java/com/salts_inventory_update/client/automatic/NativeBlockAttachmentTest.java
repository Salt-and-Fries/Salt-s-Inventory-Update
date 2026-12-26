package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import com.salts_inventory_update.api.client.desktop.DesktopWindowState;
import com.salts_inventory_update.api.client.desktop.DesktopWindowSurface;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeBlockAttachmentTest {
    private static final DesktopWindowBounds SOURCE = new DesktopWindowBounds(8, -20, 84, 18);
    private static final DesktopNativeLayout LAYOUT = DesktopNativeLayout.builder()
            .exterior("notice", SOURCE, 8, -20).build();
    private static final DesktopWindowSurface SURFACE = DesktopWindowSurface.SALT.withRegions(
            List.of(DesktopWindowRegion.visualAndInteractive(8, -20, 84, 18)));

    private static DesktopWindowState window(int x, int y, boolean visible) {
        return new DesktopWindowState(new UUID(0, 1), true, x, y, 100, 60, false, false, false, false, visible);
    }

    private static boolean exposed(DesktopNativeLayout layout, DesktopWindowState window, DesktopWindowSurface surface) {
        return NativeBlockAttachment.exposed(layout, "notice", window, surface, 320, 180);
    }

    @Test void touchingTheEdgeIsAllowedButOneMissingPixelIsNot() {
        assertTrue(exposed(LAYOUT, window(-8, 20, true), SURFACE));
        assertTrue(exposed(LAYOUT, window(228, 100, true), SURFACE));
        assertFalse(exposed(LAYOUT, window(-9, 20, true), SURFACE));
        assertFalse(exposed(LAYOUT, window(10, 19, true), SURFACE));
        assertFalse(exposed(LAYOUT, window(229, 100, true), SURFACE));
        var below = LAYOUT.toBuilder().moveRegion("notice", 8, 62).build();
        var lowerSurface = DesktopWindowSurface.SALT.withRegions(List.of(DesktopWindowRegion.visual(8, 62, 84, 18)));
        assertTrue(exposed(below, window(10, 100, true), lowerSurface));
        assertFalse(exposed(below, window(10, 101, true), lowerSurface));
        assertFalse(exposed(LAYOUT, window(10, 180, true), SURFACE));
    }

    @Test void requiresTheCommittedUncutExteriorOfAVisibleOwner() {
        var owner = window(50, 30, true);
        assertFalse(exposed(LAYOUT, window(50, 30, false), SURFACE));
        assertFalse(exposed(LAYOUT, owner, DesktopWindowSurface.SALT));
        assertFalse(exposed(LAYOUT.toBuilder().hide(new DesktopWindowBounds(8, -20, 1, 1)).build(), owner, SURFACE));
        assertFalse(NativeBlockAttachment.exposed(LAYOUT, "other", owner, SURFACE, 320, 180));
        var overlap = LAYOUT.toBuilder().moveRegion("notice", 8, -17).build();
        var surface = DesktopWindowSurface.SALT.withRegions(List.of(DesktopWindowRegion.visual(8, -17, 84, 18)));
        assertFalse(exposed(overlap, owner, surface));
    }

    @Test void adjacentControlsAreFineButOverlappingOnesNeedTheHudHint() {
        var owner = window(50, 30, true);
        assertTrue(exposed(LAYOUT, owner, SURFACE.withRegions(List.of(DesktopWindowRegion.visual(92, -20, 10, 10)))));
        assertFalse(exposed(LAYOUT, owner, SURFACE.withRegions(List.of(DesktopWindowRegion.visual(91, -20, 10, 10)))));
    }
}
