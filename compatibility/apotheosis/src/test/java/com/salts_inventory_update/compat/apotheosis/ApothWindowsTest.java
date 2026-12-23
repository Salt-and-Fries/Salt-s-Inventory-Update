package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class ApothWindowsTest {
    private static void roundTrip(DesktopNativeLayout layout, int x, int y, int width, int height) {
        var source = new DesktopWindowBounds(x, y, width, height);
        var placements = layout.placements(source);
        assertEquals(1, placements.size(), source.toString());
        var placement = placements.get(0);
        assertTrue(placement.interactive());
        for (int dx : new int[]{0, width - 1}) for (int dy : new int[]{0, height - 1}) {
            int px = placement.bounds().x() + dx, py = placement.bounds().y() + dy;
            var hit = (placement.exterior() ? layout.exteriorSourceAt(px, py) : layout.sourceAt(px, py)).orElseThrow();
            assertEquals((double) x + dx, hit.x());
            assertEquals((double) y + dy, hit.y());
        }
    }

    @Test void engravedWorkspacesKeepTheirNativeFrameButExcludeThePlayerPanel() {
        for (var route : ApothMenus.values()) if (route.bodyHeight != 0) {
            var layout = ApothWindows.layout(route, 190, false);
            roundTrip(layout, 0, 0, 176, route.bodyHeight);
            assertEquals(route.bodyHeight, layout.height());
            assertTrue(layout.placements(new DesktopWindowBounds(7, route.bodyHeight + 4, 162, 76)).isEmpty());
        }
    }

    @Test void caseRetainsSearchPurityWellsAndSixExternalUpgradeCells() {
        var layout = ApothWindows.layout(ApothMenus.GEM_CASE, 96, false);
        roundTrip(layout, 16, 16, 110, 11);
        roundTrip(layout, 20, 90, 108, 18);
        for (int y = 36; y < 90; y += 18)
            for (int x = -46; x < -10; x += 18) roundTrip(layout, x, y, 18, 18);
        assertTrue(layout.exteriorSourceAt(-66, 60).isEmpty());
        assertTrue(layout.exteriorSourceAt(-1, 135).isEmpty());
    }

    @Test void onlyTheFiveNativeUpgradeButtonsAndTheirShiftFormsAreLegal() {
        for (int shift : new int[]{0, 4096}) {
            assertFalse(ApothMenus.validUpgrade(shift));
            for (int ordinal = 1; ordinal <= 5; ordinal++) assertTrue(ApothMenus.validUpgrade(ordinal | shift));
            for (int other : new int[]{6, 4095, 8193, Integer.MIN_VALUE, -1})
                assertFalse(ApothMenus.validUpgrade(other | shift));
        }
    }

    @Test void enchantingKeepsOffersAndRavenDragAreaWithoutADeadTab() {
        for (var route : new ApothMenus[]{ApothMenus.ENCHANTING, ApothMenus.RAVEN}) {
            var layout = ApothWindows.layout(route, 72, true);
            roundTrip(layout, 60, 14, 108, 57);
            roundTrip(layout, 7, 74, 163, 28);
            roundTrip(layout, 145, -15, 27, 15);
            var empty = ApothWindows.layout(route, 72, false);
            assertTrue(empty.exteriorSourceAt(150, -8).isEmpty());
        }
    }

    @Test void onlyForgeSevenIncludesBundledEnchantingAndVillageMenus() {
        var routes = ApothMenus.routes(ApothMenus.APOTH);
        assertEquals(ApothNetwork.CLASSIC, routes.contains(ApothMenus.FLETCHING));
        assertEquals(ApothNetwork.CLASSIC, routes.contains(ApothMenus.LIBRARY));
        assertEquals(!ApothNetwork.CLASSIC, routes.contains(ApothMenus.GEM_CASE));
        var fletching = ApothWindows.layout(ApothMenus.FLETCHING, 150, false);
        roundTrip(fletching, 6, 23, 39, 40);
        roundTrip(fletching, 119, 30, 26, 26);
    }
}
