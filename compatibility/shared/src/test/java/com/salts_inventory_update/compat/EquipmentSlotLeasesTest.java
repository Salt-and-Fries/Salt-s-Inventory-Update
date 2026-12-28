package com.salts_inventory_update.compat;

import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EquipmentSlotLeasesTest {
    @BeforeAll
    static void bootstrapVanilla() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test void closingAnOldSessionTwiceDoesNotUnlockItsReplacement() {
        var leases = new EquipmentSlotLeases<Integer>();
        var inventory = new SimpleContainer(1);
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
        var first = new SimpleContainer(1);
        var second = new SimpleContainer(1);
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
