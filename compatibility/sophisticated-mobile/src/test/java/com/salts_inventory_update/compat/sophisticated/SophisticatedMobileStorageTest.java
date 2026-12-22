package com.salts_inventory_update.compat.sophisticated;

import java.nio.ByteBuffer;
import java.util.HashSet;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SophisticatedMobileStorageTest {
    @Test void inventoriesAndTheirSettingsUseSeparateNativeFactories() {
        var menus = new HashSet<String>();
        var screens = new HashSet<String>();
        var ids = new HashSet<String>();
        for (var route : MobileStorageRoute.ALL) {
            assertTrue(menus.add(route.menuClass()));
            assertTrue(screens.add(route.screenClass()));
            assertTrue(ids.add(route.menuId()));
            assertEquals(route.settings(), route.menuId().endsWith("_settings"));
            assertEquals(route.limited(), route.menuId().contains("limited_barrel"));
            assertTrue(route.openAction(true).endsWith("InventoryMessage"));
            assertTrue(route.openAction(false).endsWith("InventoryPayload"));
        }
        assertEquals(8, ids.size());
        assertTrue(ids.contains("sophisticatedstorageinmotion:moving_storage_settings"));
        assertTrue(ids.contains("sophisticatedstoragecreateintegration:mounted_limited_barrel"));
        assertFalse(MobileStorageRoute.isReturnAction("sophisticatedstorageinmotion:open_storage_inventory"));
    }

    @Test void riddenStorageUsesCoresEntityIdentityForInventoryToggling() {
        UUID donkey = new UUID(1, 2);
        byte[] opened = ByteBuffer.allocate(4).putInt(91).array();
        String expected = "entity:minecraft:overworld:" + donkey;
        assertEquals(expected, MobileStorageRoute.key("minecraft:overworld", donkey, 91, false, false, opened));
        assertEquals(expected, MobileStorageRoute.key("minecraft:overworld", donkey, 91, false, true, opened));
        assertNotEquals(expected, MobileStorageRoute.key("minecraft:the_nether", donkey, 91, false, true, opened));
    }

    @Test void linkedDataAndRuntimeIdsNeverChangeTheIdentityOfAMountedBlock() {
        UUID entity = new UUID(42, 16);
        byte[] opened = ByteBuffer.allocate(13).putInt(91).putLong(42).put((byte) 0).array();
        byte[] reopened = ByteBuffer.allocate(17).putInt(53).putLong(42).put((byte) 1).putInt(603).array();
        String key = MobileStorageRoute.key("minecraft:overworld", entity, 91, true, false, opened);
        assertEquals(key, MobileStorageRoute.key("minecraft:overworld", entity, 53, true, false, reopened));
        assertNotEquals(key, MobileStorageRoute.key("minecraft:overworld", entity, 91, true, true, opened));
        assertNotEquals(key, MobileStorageRoute.key("minecraft:overworld", entity, 91, false, false, opened));
        assertThrows(IllegalArgumentException.class, () -> MobileStorageRoute.key("minecraft:overworld", entity, 53, false, false, opened));
        assertThrows(IllegalArgumentException.class, () -> MobileStorageRoute.key("minecraft:overworld", entity, 91, true, false, new byte[9]));
    }

    @Test void onlyTheMatchingVehicleAtOpenOwnsTheDismountLifetime() {
        UUID donkey = new UUID(1, 2);
        String key = "entity:minecraft:overworld:" + donkey;
        for (var route : MobileStorageRoute.ALL) {
            assertEquals(route.mounted() ? null : donkey, MobileStorageRoute.riddenSource(route.menuClass(), key, donkey));
            assertNull(MobileStorageRoute.riddenSource(route.menuClass(), key, null));
            assertNull(MobileStorageRoute.riddenSource(route.menuClass(), key, new UUID(1, 3)));
            assertNull(MobileStorageRoute.riddenSource(route.menuClass(), "block:" + donkey, donkey));
        }
        assertEquals(donkey, MobileStorageRoute.riddenSource(
                "net.p3pp3rf1y.sophisticatedstorageinmotion.common.gui.MovingTankEntityContainerMenu", key, donkey));
    }
}
