package com.salts_inventory_update.compat.sophisticated;

import java.nio.ByteBuffer;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SophisticatedTankSourceTest {
    private static final UUID ENTITY = new UUID(1, 2);

    @Test void movingTankFollowsTheEntityEvenWhenTheRuntimeIdOrLinkedSnapshotChanges() {
        byte[] first = ByteBuffer.allocate(5).putInt(41).put((byte) 0).array();
        byte[] linked = ByteBuffer.allocate(10).putInt(59).put((byte) 1).putInt(42).array();
        assertEquals(MobileStorageRoute.key(ENTITY, 41, false, true, first), MobileStorageRoute.key(ENTITY, 59, false, true, linked));
        assertNotEquals(MobileStorageRoute.key(ENTITY, 41, false, true, first), MobileStorageRoute.key(new UUID(1, 3), 41, false, true, first));
    }

    @Test void mountedTanksOnTheSameContraptionUseDistinctLocalPositions() {
        byte[] first = ByteBuffer.allocate(13).putInt(41).putLong(-18).put((byte) 0).array();
        byte[] second = ByteBuffer.allocate(13).putInt(41).putLong(18).put((byte) 0).array();
        byte[] linked = ByteBuffer.allocate(17).putInt(41).putLong(-18).put((byte) 1).putInt(42).array();
        assertNotEquals(MobileStorageRoute.key(ENTITY, 41, true, true, first), MobileStorageRoute.key(ENTITY, 41, true, true, second));
        assertEquals(MobileStorageRoute.key(ENTITY, 41, true, true, first), MobileStorageRoute.key(ENTITY, 41, true, true, linked));
        assertThrows(IllegalArgumentException.class, () -> MobileStorageRoute.key(ENTITY, 42, true, true, first));
        assertThrows(IllegalArgumentException.class, () -> MobileStorageRoute.key(ENTITY, 41, true, true, new byte[11]));
    }
}
