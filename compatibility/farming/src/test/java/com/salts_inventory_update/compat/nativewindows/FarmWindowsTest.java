package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class FarmWindowsTest {
    private static void cell(DesktopNativeLayout layout, int x, int y) {
        var well = new DesktopWindowBounds(x - 1, y - 1, 18, 18);
        var placements = layout.placements(well);
        assertEquals(1, placements.size());
        var placed = placements.get(0);
        assertFalse(placed.exterior());
        for (int d : new int[]{0, 8, 17})
            assertEquals(new DesktopNativeLayout.Point(placed.regionId(), x - 1 + d, y - 1 + d),
                    layout.sourceAt(placed.bounds().x() + d, placed.bounds().y() + d).orElseThrow());
    }

    @Test void marketKeepsSearchFilterColumnsAndOnlyVirtualizesTheTwelveListings() {
        var image = new DesktopWindowBounds(0, 0, 176, 174);
        var filters = new ArrayList<DesktopNativeView.Widget>();
        for (int i = 0; i < 10; i++) filters.add(new DesktopNativeView.Widget("filter" + i, "MarketFilterButton",
                null, new DesktopWindowBounds(175 + i / 8 * 20, 7 + i % 8 * 20, 20, 20), true, true));
        var layout = FarmWindows.market(new DesktopNativeView("MarketScreen", image, image, List.of(), filters));
        assertTrue(layout.placements(new DesktopWindowBounds(10, 10, 70, 10)).isEmpty());
        assertTrue(layout.sourceAt(15, 19).isEmpty());
        assertEquals(1, layout.placements(new DesktopWindowBounds(12, 63, 76, 13)).size());
        for (int i = -1; i <= 50; i++) assertEquals(i >= 2 && i <= 13, FarmMenus.listing(i));
        cell(layout, 23, 39);
        cell(layout, 61, 39);
        for (int i = 0; i < 12; i++) cell(layout, 102 + i % 3 * 18, 11 + i / 3 * 18);
        assertEquals(1, layout.placements(new DesktopWindowBounds(98, -5, 70, 10)).size());
        assertEquals(1, layout.placements(new DesktopWindowBounds(160, 8, 7, 77)).size());
        assertTrue(layout.placements(new DesktopWindowBounds(7, 91, 18, 18)).isEmpty());
        for (var filter : filters) assertTrue(layout.placements(filter.bounds()).get(0).exterior());
    }

    @Test void shippingBinIncludesBothMetersAndFishingBarrelRetainsRodAndEveryOutput() {
        var bin = FarmWindows.bin();
        for (int x : new int[]{20, 112})
            for (int i = 0; i < 6; i++) cell(bin, x + i % 3 * 18, 20 + i / 3 * 18);
        assertEquals(1, bin.placements(new DesktopWindowBounds(20, 59, 52, 7)).size());
        assertEquals(1, bin.placements(new DesktopWindowBounds(80, 28, 24, 16)).size());
        var barrel = FarmWindows.barrel();
        cell(barrel, 37, 35);
        for (int i = 0; i < 8; i++) cell(barrel, 62 + i % 4 * 18, 26 + i / 4 * 18);
        for (var layout : List.of(bin, barrel))
            assertTrue(layout.placements(new DesktopWindowBounds(7, 83, 162, 72)).isEmpty());
    }
}
