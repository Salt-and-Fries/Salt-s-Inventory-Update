package com.salts_inventory_update.compat.nativewindows;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReliquaryBeltLayoutTest {
    @Test void crowdedCellsLeaveEachOtherAndTheFreeSocketReachable() {
        for (int slot = 0; slot < 64; slot++) {
            int x = ReliquaryBeltLayout.x(slot);
            int y = ReliquaryBeltLayout.y(slot);
            assertTrue(Math.abs(y) <= 44);
            assertTrue(Math.max(Math.abs(x), Math.abs(y)) >= 32, "covers belt icon at " + slot);
            assertTrue(Math.max(Math.abs(x), Math.abs(y - 44)) >= 18, "covers free socket at " + slot);
            for (int other = 0; other < slot; other++) {
                int dx = Math.abs(x - ReliquaryBeltLayout.x(other));
                int dy = Math.abs(y - ReliquaryBeltLayout.y(other));
                assertTrue(Math.max(dx, dy) >= 18, "overlap at " + slot + " and " + other);
            }
        }
    }
}
