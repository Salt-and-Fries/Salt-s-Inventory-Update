package com.salts_inventory_update.compat.sophisticated;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SophisticatedBackpackSlotsTest {
    @Test void keyboardTargetAndLockedItemRoundTripThroughTheNativeHandler() {
        for (int slot = 0; slot < 36; slot++) {
            assertEquals("main", BackpackInventorySlots.handler(slot));
            assertEquals(slot, BackpackInventorySlots.physical("main", slot));
        }
        assertEquals("armor", BackpackInventorySlots.handler(38));
        assertEquals(38, BackpackInventorySlots.physical("armor", 0));
        assertEquals("offhand", BackpackInventorySlots.handler(40));
        assertEquals(40, BackpackInventorySlots.physical("offhand", 0));
    }

    @Test void hoveredFabricChestSlotAndWornItemResolveTheSameLock() {
        assertEquals(38, BackpackInventorySlots.physical("armor", 2));
        assertEquals(38, BackpackInventorySlots.physical("armor", 0));
        assertEquals(2, BackpackInventorySlots.physical("main", 2));
        for (int slot : new int[] {-1, 1, 3, 4, 38}) assertEquals(-1, BackpackInventorySlots.physical("armor", slot));
    }

    @Test void otherEquipmentExpansionAndNonVanillaHandlersCannotAliasAVanillaItem() {
        for (int slot : new int[] {-1, 36, 37, 39, 41, 82}) assertNull(BackpackInventorySlots.handler(slot));
        for (int slot : new int[] {-1, 36, 38, 40, 41}) assertEquals(-1, BackpackInventorySlots.physical("main", slot));
        assertEquals(-1, BackpackInventorySlots.physical("offhand", 1));
        assertEquals(-1, BackpackInventorySlots.physical("curios", 0));
        assertEquals(-1, BackpackInventorySlots.physical("trinkets", 0));
    }
}
