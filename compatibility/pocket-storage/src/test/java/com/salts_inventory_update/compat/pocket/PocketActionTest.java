package com.salts_inventory_update.compat.pocket;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class PocketActionTest {
    @Test void nativeHitAreasExcludeBothGuttersAndTheScrollRail() {
        for (int i = 0; i < 8; i++) {
            int x = 8 + (i % 4) * 36, y = 19 + (i / 4) * 38;
            assertEquals(i, PocketAction.cell(x, y));
            assertEquals(i, PocketAction.cell(x + 33.99, y + 35.99));
            assertEquals(-1, PocketAction.cell(x + 34, y));
            assertEquals(-1, PocketAction.cell(x, y + 36));
        }
        assertEquals(-1, PocketAction.cell(152, 18));
        assertEquals(-1, PocketAction.cell(168, 56));
        assertEquals(-1, PocketAction.cell(7.99, 19));
        assertEquals(-1, PocketAction.cell(8, 18.99));
        assertEquals(-1, PocketAction.cell(8, 95));
    }

    @Test void actionsRequireAnExistingServerSlotAndSupportedGesture() {
        for (int slots : new int[] {8, 16, 32, 64}) {
            var last = new PocketAction(slots - 1, true, true, true, false);
            assertEquals(last, PocketAction.decode(last.encode(), slots, false));
            assertNull(PocketAction.decode(new byte[]{(byte) slots, 0}, slots, true));
        }
        var drop = new PocketAction(7, false, true, false, true);
        assertEquals(drop, PocketAction.decode(drop.encode(), 8, true));
        assertNull(PocketAction.decode(drop.encode(), 8, false));
        for (byte[] invalid : new byte[][] {{}, {1}, {1, 0, 1}, {-1, 0}, {0, 16}, {0, 9}, {0, 12}})
            assertNull(PocketAction.decode(invalid, 8, true));
    }
}
