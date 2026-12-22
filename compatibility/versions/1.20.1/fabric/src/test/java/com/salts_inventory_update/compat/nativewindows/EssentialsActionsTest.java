package com.salts_inventory_update.compat.nativewindows;

import static com.salts_inventory_update.compat.nativewindows.EssentialsActions.*;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class EssentialsActionsTest {
    @Test void internalAndStorageMovesCannotBeReplayedAgainstTheOtherDestination() {
        for (byte operation : new byte[]{SINGLE, TYPE, EACH, ALL}) {
            for (byte route : new byte[]{DEPOSIT, WITHDRAW, HOTBAR, INTERNAL}) {
                byte[] request = {operation, route, 0, 9};
                assertEquals(route == INTERNAL, valid(request, 46, true));
                assertEquals(route != INTERNAL, valid(request, 63, false));
                assertFalse(valid(new byte[]{operation, route, 0}, 63, false));
                assertFalse(valid(new byte[]{operation, route, 0, 9, 1}, 63, false));
            }
        }
    }

    @Test void outsideDropsAndArmorSetsRequireTheirOwnRouteAndExplicitAnchor() {
        assertTrue(valid(new byte[]{OUTSIDE, INTERNAL}, 46, true));
        assertTrue(valid(new byte[]{OUTSIDE, WITHDRAW}, 63, false));
        assertFalse(valid(new byte[]{OUTSIDE, INTERNAL}, 63, false));
        assertFalse(valid(new byte[]{OUTSIDE, WITHDRAW}, 46, true));
        assertFalse(valid(new byte[]{OUTSIDE, WITHDRAW, 9}, 63, false));
        assertFalse(valid(new byte[]{OUTSIDE}, 63, false));
        for (byte op : new byte[]{EACH, ALL}) {
            for (int slot = -128; slot <= 127; slot++)
                assertEquals(slot >= 5 && slot <= 44, armorRequest(new byte[]{op, (byte) slot}));
            assertFalse(armorRequest(new byte[]{op, 5, 0}));
            assertFalse(armorRequest(new byte[]{op}));
        }
        assertFalse(armorRequest(new byte[]{SINGLE, 9}));
        assertFalse(armorRequest(new byte[]{OUTSIDE, 9}));
    }

    @Test void actionsHaveFixedShapesAndNeverAcceptItemContents() {
        for (byte op : new byte[]{RESTOCK, REFILL, DUMP}) {
            assertTrue(valid(new byte[]{op}, 63, false));
            assertFalse(valid(new byte[]{op}, 46, true));
            assertFalse(valid(new byte[]{op, 0}, 63, false));
        }
        assertTrue(valid(new byte[]{CONSOLIDATE}, 46, true));
        assertTrue(valid(new byte[]{SORT, 0, 1, -1, -1}, 2, false));
        assertFalse(valid(new byte[]{SORT, 0, 1, -1, -1}, 3, false));
        assertFalse(valid(new byte[]{SORT, 0, 2, -1, -1}, 2, false));
        assertFalse(valid(new byte[]{SINGLE, 0, 0, 9}, 63, false));
        assertFalse(valid(new byte[]{DROP}, 63, false));
        assertFalse(valid(new byte[]{DRAG}, 63, false));
        assertFalse(valid(new byte[0], 63, false));
    }
}
