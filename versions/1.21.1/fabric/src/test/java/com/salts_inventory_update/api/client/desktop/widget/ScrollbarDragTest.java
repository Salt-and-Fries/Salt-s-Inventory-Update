package com.salts_inventory_update.api.client.desktop.widget;

import com.salts_inventory_update.api.client.desktop.widget.DesktopWidgets.ScrollbarDrag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScrollbarDragTest {
    @Test void gripDoesNotJumpAtEitherEndOfTheThumbOrAfterReversing() {
        for (double press : new double[] { 51, 51.5, 65.99 }) {
            var drag = ScrollbarDrag.begin(press, 51, 37, 15, 0, 3);
            assertEquals(0, drag.rowAt(press));
            assertEquals(1, drag.rowAt(press + 12));
            assertEquals(3, drag.rowAt(press + 37));
            assertEquals(0, drag.rowAt(press));
        }
    }

    @Test void grabbingTheRoundedThumbPreservesRowsFinerThanOnePixel() {
        // Row 1 and row 0 both paint at y=10.
        var drag = ScrollbarDrag.begin(23.75, 10, 20, 15, 1, 2000);
        assertEquals(1, drag.rowAt(23.75));
        assertEquals(101, drag.rowAt(24.75));
        assertEquals(0, drag.rowAt(-Double.MAX_VALUE));
        assertEquals(2000, drag.rowAt(Double.MAX_VALUE));
        assertEquals(1, drag.rowAt(23.75));
    }

    @Test void trackClickCentersAndRangeChangesInvalidateCapture() {
        var drag = ScrollbarDrag.begin(25, 10, 30, 15, 0, 8);
        assertEquals(2, drag.rowAt(25));
        assertTrue(drag.matches(10, 30, 8));
        assertFalse(drag.matches(11, 30, 8));
        assertFalse(drag.matches(10, 31, 8));
        assertFalse(drag.matches(10, 30, 0));
    }

    @Test void immovableThumbKeepsItsClampedRow() {
        assertEquals(6, ScrollbarDrag.begin(26, 20, 0, 15, 6, 15).rowAt(100));
        assertEquals(0, ScrollbarDrag.begin(26, 20, 35, 15, 6, 0).rowAt(100));
    }
}
