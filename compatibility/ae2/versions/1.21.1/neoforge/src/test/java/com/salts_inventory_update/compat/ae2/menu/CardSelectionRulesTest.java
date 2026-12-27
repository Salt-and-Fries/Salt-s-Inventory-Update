package com.salts_inventory_update.compat.ae2.menu;

import static com.salts_inventory_update.compat.ae2.menu.CardSelectionRules.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class CardSelectionRulesTest {
    @Test
    void malformedEventsDoNotTouchSlotState() {
        var values = new int[36];
        Arrays.fill(values, 1);
        var original = values.clone();
        for (int position : new int[] {-1, 36, 37, 38, 39, 42, 127})
            assertFalse(apply(values, position, 1, false, 18));
        for (int capacity : new int[] {0, 9, 28, 54})
            assertFalse(apply(values, INVENTORY, 1, false, capacity));
        assertFalse(apply(values, HOTBAR, 2, true, 18));
        assertFalse(apply(new int[37], 0, 0, false, 18));
        assertArrayEquals(original, values);
    }

    @Test
    void importTogglesEachBitAndNeverIncludesArmorInGroupActions() {
        var values = new int[40];
        assertTrue(apply(values, 39, 0, false, 18));
        assertTrue(apply(values, 10, 0, false, 18));
        assertTrue(apply(values, INVENTORY, 0, false, 18));
        for (int id = 0; id < values.length; id++) {
            boolean selected = id == 39 || id >= 9 && id < 36 && id != 10;
            assertEquals(selected ? 1 : 0, values[id]);
        }
        assertTrue(apply(values, INVENTORY, 1, false, 18));
        assertEquals(1, values[39]);
        assertEquals(1, Arrays.stream(values).sum());
    }

    @Test
    void removingCapacityPreservesValidHotbarInventoryAndArmorFilters() {
        for (int active : new int[]{18, 27, 36}) {
            var values = new int[40];
            values[1] = active;
            values[10] = active + 1;
            values[38] = 45;
            values[39] = 1;
            discardRemovedFilters(values, active);
            assertEquals(active, values[1]);
            assertEquals(0, values[10]);
            assertEquals(0, values[38]);
            assertEquals(1, values[39]);
        }
    }

    @Test
    void exportWrapsAtInstalledCapacityAndHandlesRemoval() {
        for (int capacity : new int[] {18, 27, 36, 45}) {
            var values = new int[40];
            for (int count = 1; count <= capacity; count++) {
                assertTrue(apply(values, HOTBAR, 0, true, capacity));
                assertEquals(9 * count, Arrays.stream(values).sum());
            }
            assertTrue(apply(values, 3, 0, true, capacity));
            assertEquals(0, values[3]);
            assertTrue(apply(values, 2, 0, true, 18));
            assertEquals(0, values[2]);
            assertTrue(apply(values, HOTBAR, 1, true, capacity));
            assertArrayEquals(new int[40], values);
        }
    }
}
