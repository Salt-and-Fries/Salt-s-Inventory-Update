package com.salts_inventory_update.compat.nativewindows;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrashSlotPanelTest {
    @Test void keepsSnappedEdgesAndOffsetsDetachedFromWindowMotion() {
        assertEquals(-26, TrashSlotPanel.project(-26, 30, 166, 86));
        assertEquals(0, TrashSlotPanel.project(0, 30, 166, 86));
        assertEquals(56, TrashSlotPanel.project(136, 30, 166, 86));
        assertEquals(84, TrashSlotPanel.project(164, 30, 166, 86));
        assertEquals(148, TrashSlotPanel.project(146, 30, 176, 178));
    }

    @Test void dragTravelsContinuouslyAcrossTheInventoryHeight() {
        for (int extent : new int[]{18, 24, 30}) {
            int last = -1;
            for (int top = 0; top <= 166 - extent; top++) {
                int projected = TrashSlotPanel.project(top, extent, 166, 86);
                assertTrue(projected == last || projected == last + 1);
                int reverse = TrashSlotPanel.project(projected, extent, 86, 166);
                assertEquals(projected, TrashSlotPanel.project(reverse, extent, 166, 86));
                last = projected;
            }
            assertEquals(86 - extent, last);
        }
    }
}
