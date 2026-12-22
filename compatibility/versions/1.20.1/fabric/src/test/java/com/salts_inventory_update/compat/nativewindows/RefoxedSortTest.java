package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RefoxedSortTest {
    @Test void acceptsOnlyOneRankPerPlayerSlotAndNoItemData() {
        byte[] ranks = new byte[36];
        Arrays.fill(ranks, (byte) -1);
        ranks[35] = 35;
        assertTrue(RefoxedSort.valid(ranks, false));
        ranks[3] = 36;
        assertFalse(RefoxedSort.valid(ranks, false));
        ranks[3] = -2;
        assertFalse(RefoxedSort.valid(ranks, false));
        assertFalse(RefoxedSort.valid(new byte[37], false));
        assertFalse(RefoxedSort.valid(new byte[35], false));
        assertTrue(RefoxedSort.valid(new byte[]{0}, true));
        assertFalse(RefoxedSort.valid(new byte[]{1}, true));
        assertFalse(RefoxedSort.valid(new byte[36], true));
    }

    @Test void sortTabUsesFirstRowAndClearsMovedTrashSlot() {
        assertEquals(24, RefoxedButton.top(176, null));
        for (int y = -16; y <= 86; y++) {
            var trash = DesktopWindowRegion.visualAndInteractive(174, y, 30, 26);
            int top = RefoxedButton.top(176, trash);
            assertTrue(top >= 24 && (top + 16 <= y || top >= y + 26));
        }
    }
}
