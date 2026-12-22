package com.salts_inventory_update.client;

import static org.junit.jupiter.api.Assertions.*;
import com.salts_inventory_update.api.client.desktop.DesktopSlotHit;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import org.junit.jupiter.api.Test;

final class SlotGridLayoutTest {
    @Test void builtInBoundsFollowVisibleSlotIdsAcrossScrollingAndDetachedHotbar() {
        var grid = SlotGridLayout.fit(60, 36, 8, 6);
        var bounds = SlotGridLayout.itemBounds(List.of(
                new DesktopSlotHit(12, 32 + grid.x(3), 25 + grid.y(3, 1)),
                new DesktopSlotHit(16, 32 + grid.x(7), 25 + grid.y(7, 1)),
                new DesktopSlotHit(40, 94, 77)));
        assertEquals(new DesktopWindowBounds(32, 25, 16, 16), bounds.get(12));
        assertEquals(new DesktopWindowBounds(50, 43, 16, 16), bounds.get(16));
        assertEquals(new DesktopWindowBounds(94, 77, 16, 16), bounds.get(40));
        assertFalse(bounds.containsKey(9), "The first row has scrolled out of view");
        assertFalse(bounds.containsKey(13), "Hidden or inactive cells have no target");
    }

    @Test void resizingReservesTheScrollbarOnlyWhenTheOriginalGridOverflows() {
        var exact = SlotGridLayout.fit(90, 36, 10, 6);
        assertEquals(5, exact.columns());
        assertFalse(exact.scrollable());
        var overflow = SlotGridLayout.fit(90, 36, 11, 6);
        assertEquals(4, overflow.columns());
        assertEquals(1, overflow.maxScrollRow());
        assertEquals(4, overflow.first(1));
        assertEquals(10, overflow.end(1, 10));
        assertEquals(9, overflow.indexAt(18, 18, 1, 10));
        assertEquals(-1, overflow.indexAt(36, 18, 1, 10), "Expansion control has no backing slot");
        assertEquals(-1, overflow.indexAt(54, 18, 1, 11), "Last row is partial");
    }

    @Test void hitAreaIncludesLeadingBorderAndExcludesScrollbarAndGaps() {
        var grid = SlotGridLayout.fit(60, 36, 8, 6);
        assertEquals(0, grid.indexAt(-1, -1, 0, 8));
        assertEquals(0, grid.indexAt(16.99, 16.99, 0, 8));
        assertEquals(4, grid.indexAt(17, 17, 0, 8));
        assertEquals(-1, grid.indexAt(-1.01, 0, 0, 8));
        assertEquals(-1, grid.indexAt(53, 0, 0, 8));
        assertEquals(-1, grid.indexAt(0, 35, 0, 8));
        assertEquals(-1, grid.indexAt(Double.NaN, 0, 0, 8));
        assertEquals(-1, grid.indexAt(0, Double.POSITIVE_INFINITY, 0, 8));
    }

    @Test void drawnSlotCentersRoundTripAtEveryScrollPosition() {
        for (int count : new int[]{0, 1, 9, 27, 28, 55, 90}) {
            for (int width : new int[]{16, 35, 100, 162, 180}) {
                var grid = SlotGridLayout.fit(width, 54, count, 8);
                for (int row = 0; row <= grid.maxScrollRow(); row++) {
                    for (int i = grid.first(row); i < grid.end(row, count); i++) {
                        assertEquals(i, grid.indexAt(grid.x(i) + 8, grid.y(i, row) + 8, row, count));
                    }
                }
            }
        }
    }
}
