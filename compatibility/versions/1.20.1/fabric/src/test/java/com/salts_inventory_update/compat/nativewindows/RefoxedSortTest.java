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

    @Test void storageCommandsRequireTheCurrentSlotCountAndKnownDirections() {
        assertTrue(RefoxedStorage.valid(new byte[]{0, 0, 1, -1, -1}, false, 2));
        assertFalse(RefoxedStorage.valid(new byte[]{0, 0, 2, -1, -1}, false, 2));
        assertFalse(RefoxedStorage.valid(new byte[]{0, -1, -2, 0, 0}, false, 2));
        assertFalse(RefoxedStorage.valid(new byte[]{0, 0, 0, 0}, false, 2));
        assertFalse(RefoxedStorage.valid(new byte[]{0}, false, 2));
        assertTrue(RefoxedStorage.valid(new byte[]{0}, true, 2));
        for (byte direction = 1; direction <= 4; direction++) {
            assertTrue(RefoxedStorage.valid(new byte[]{direction}, false, 63));
            assertFalse(RefoxedStorage.valid(new byte[]{direction}, true, 63));
            assertFalse(RefoxedStorage.valid(new byte[]{direction, 0}, false, 63));
        }
        assertFalse(RefoxedStorage.valid(new byte[]{5}, false, 63));
        assertFalse(RefoxedStorage.valid(new byte[]{1}, false, 0));
    }

    @Test void bulkDropRequiresOneBoundedSlotIdAndAModernRelease() {
        assertTrue(RefoxedStorage.valid(new byte[]{5, 0, 62}, false, 63));
        assertTrue(RefoxedStorage.valid(new byte[]{5, 1, 0}, false, 257));
        assertFalse(RefoxedStorage.valid(new byte[]{5, 1, 0}, false, 256));
        assertFalse(RefoxedStorage.valid(new byte[]{5, -1, -1}, false, 63));
        assertFalse(RefoxedStorage.valid(new byte[]{5, 0, 1}, true, 63));
        assertFalse(RefoxedStorage.valid(new byte[]{5, 0, 1, 1}, false, 63));
        assertFalse(RefoxedStorage.valid(new byte[]{5, 0}, false, 63));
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
