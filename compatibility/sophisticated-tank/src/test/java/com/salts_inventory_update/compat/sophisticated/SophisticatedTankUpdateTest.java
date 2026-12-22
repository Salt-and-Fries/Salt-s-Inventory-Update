package com.salts_inventory_update.compat.sophisticated;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SophisticatedTankUpdateTest {
    public record Payload(int containerId, int amount, int capacity) { }

    @Test void externalChangesFillAndDrainStayWithTheirContainer() {
        assertEquals(new TankUpdate(19, 1_000, 8_000), TankUpdate.decode(TankUpdate.encode(new Payload(19, 1_000, 8_000))));
        assertEquals(new TankUpdate(23, 0, 64_000), TankUpdate.decode(TankUpdate.encode(new Payload(23, 0, 64_000))));
        assertEquals(new TankUpdate(19, 0, 8_000), TankUpdate.decode(TankUpdate.encode(new Payload(19, 0, 8_000))));
    }

    @Test void noPartialUpdatesOrTrailingFieldsAreAccepted() {
        for (int length : new int[]{0, 4, 8, 11, 13, 16}) {
            assertThrows(IllegalArgumentException.class, () -> TankUpdate.decode(new byte[length]));
        }
    }
}
