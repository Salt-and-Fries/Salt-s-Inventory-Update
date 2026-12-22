package com.salts_inventory_update.compat.sophisticated;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class SophisticatedBackpackSnapshotTest {
    @Test void addedAndRemovedTanksBothRebuildFromThePhysicalSocket() {
        // 21 storage and 36 player slots, then one upgrade and four tank panel slots.
        assertEquals(58, SophisticatedSnapshot.seedSize(57, 1, 58, 62));
        // Removing the tank restores the six storage slots before the old panel disappears.
        assertEquals(64, SophisticatedSnapshot.seedSize(63, 1, 68, 64));
    }

    @Test void sameLayoutOrIncompleteSocketDataCannotTriggerASeed() {
        assertEquals(0, SophisticatedSnapshot.seedSize(57, 1, 62, 62));
        assertEquals(0, SophisticatedSnapshot.seedSize(63, 1, 68, 63));
        assertEquals(0, SophisticatedSnapshot.seedSize(63, 0, 63, 64));
    }
}
