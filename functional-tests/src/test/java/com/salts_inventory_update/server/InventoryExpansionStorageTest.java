package com.salts_inventory_update.server;

import com.salts_inventory_update.functionaltest.HeadlessFixtures;
import com.salts_inventory_update.functionaltest.HeadlessItemDefaults;
import com.salts_inventory_update.inventory.InventoryExpansion;
import com.salts_inventory_update.inventory.InventoryExpansionAccess;
import com.salts_inventory_update.inventory.PlayerExtraInventory;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InventoryExpansionStorageTest {
    private PlayerExtraInventory extra;

    @BeforeAll static void bootstrap() throws Exception {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        HeadlessItemDefaults.bindStackCapacity();
    }

    @BeforeEach void setup() throws Exception {
        extra = new PlayerExtraInventory(HeadlessFixtures.playerWithInventory());
        extra.resize(2);
    }

    @Test void clampedStorageSizeIsTheOnlySlotCount() {
        InventoryExpansionAccess access = () -> extra;
        access.salts_inventory_update$setExtraSlotCount(Integer.MAX_VALUE);
        assertEquals(InventoryExpansion.HARD_MAX_EXTRA_SLOTS, access.salts_inventory_update$getExtraSlotCount());
        extra.resize(3);
        assertEquals(3, access.salts_inventory_update$getExtraSlotCount());
        access.salts_inventory_update$setExtraSlotCount(-1);
        assertEquals(0, extra.getContainerSize());
    }

    @Test void mergePrecedesEmptySlotsAndOverflowsAreRetained() {
        extra.setItem(1, new ItemStack(Items.DIRT, 60));
        var first = new ItemStack(Items.DIRT, 8);
        assertTrue(extra.insert(first));
        assertTrue(first.isEmpty());
        assertEquals(4, extra.getItem(0).getCount());
        assertEquals(64, extra.getItem(1).getCount());
        var second = new ItemStack(Items.DIRT, 62);
        assertTrue(extra.insert(second));
        assertEquals(2, second.getCount());
        assertFalse(extra.insert(second));
        assertEquals(2, second.getCount());
    }

    @Test void copyingSnapshotAndClearingPreserveSizeAndDoNotShareMutableStacks() throws Exception {
        var input = new ItemStack(Items.DIRT, 17);
        extra.loadSnapshot(List.of(input));
        input.shrink(2);
        extra.snapshot().get(0).shrink(4);
        var next = new PlayerExtraInventory(HeadlessFixtures.playerWithInventory());
        next.resize(2);
        next.copyFrom(extra, true);
        assertEquals(17, next.getItem(0).getCount());
        next.removeItem(0, 5);
        assertEquals(17, extra.getItem(0).getCount());
        assertEquals(12, next.getItem(0).getCount());
        next.copyFrom(extra, false);
        assertEquals(2, next.getContainerSize());
        assertTrue(next.isEmpty());
        assertTrue(extra.getItem(1).isEmpty());
    }

    @Test void countingAndPartialRemovalRespectTheRequestedLimit() {
        extra.setItem(0, new ItemStack(Items.DIRT, 5));
        extra.setItem(1, new ItemStack(Items.DIRT, 11));
        assertEquals(16, extra.clearOrCountMatchingItems(stack -> true, 0, true));
        assertEquals(7, extra.clearOrCountMatchingItems(stack -> true, 7, false));
        assertEquals(9, extra.getItem(1).getCount());
        assertEquals(9, extra.clearOrCountMatchingItems(stack -> true, -1, false));
        assertTrue(extra.isEmpty());
    }
}
