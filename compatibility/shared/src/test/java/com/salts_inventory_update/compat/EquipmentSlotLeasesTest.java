package com.salts_inventory_update.compat;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EquipmentSlotLeasesTest {
    // Only the owner identity matters. A dynamic proxy initializes ItemStack on Java 17,
    // whereas a real SimpleContainer requires an active loader on newer NeoForge.
    private static final class Owner implements Container {
        @Override public int getContainerSize() { throw new AssertionError(); }
        @Override public boolean isEmpty() { throw new AssertionError(); }
        @Override public ItemStack getItem(int slot) { throw new AssertionError(); }
        @Override public ItemStack removeItem(int slot, int count) { throw new AssertionError(); }
        @Override public ItemStack removeItemNoUpdate(int slot) { throw new AssertionError(); }
        @Override public void setItem(int slot, ItemStack stack) { throw new AssertionError(); }
        @Override public void setChanged() { throw new AssertionError(); }
        @Override public boolean stillValid(Player player) { throw new AssertionError(); }
        @Override public void clearContent() { throw new AssertionError(); }
    }

    @Test void closingAnOldSessionTwiceDoesNotUnlockItsReplacement() {
        var leases = new EquipmentSlotLeases<Integer>();
        var inventory = new Owner();
        var valid = new AtomicBoolean(true);
        var original = leases.acquire(inventory, 0, valid::get);
        assertTrue(original.isValid());
        valid.set(false);
        assertFalse(original.isValid());
        try (var replacement = leases.acquire(inventory, 0, () -> true)) {
            original.close();
            original.close();
            assertTrue(leases.locked(inventory, 0));
            assertTrue(replacement.isValid());
        }
        assertFalse(leases.locked(inventory, 0));
    }

    @Test void otherSlotsAndPlayersHaveIndependentLifetimes() {
        var leases = new EquipmentSlotLeases<String>();
        var first = new Owner();
        var second = new Owner();
        try (var belt = leases.acquire(first, "belt", () -> true)) {
            assertFalse(leases.locked(second, "belt"));
            assertFalse(leases.locked(first, "hands"));
            try (var hands = leases.acquire(first, "hands", () -> true);
                 var otherBelt = leases.acquire(second, "belt", () -> true)) {
                assertTrue(leases.locked(first, "hands"));
                assertTrue(leases.locked(second, "belt"));
            }
            assertTrue(leases.locked(first, "belt"));
            assertFalse(leases.locked(first, "hands"));
            assertFalse(leases.locked(second, "belt"));
        }
        assertFalse(leases.locked(first, "belt"));
    }
}
