package com.salts_inventory_update.compat;

import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.world.Container;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EquipmentSlotLeasesTest {
    // The guard keys by inventory identity. No item registry or Minecraft bootstrap is needed.
    private static Container owner() {
        return (Container) Proxy.newProxyInstance(Container.class.getClassLoader(), new Class<?>[]{Container.class},
                (self, method, args) -> switch (method.getName()) {
                    case "hashCode" -> System.identityHashCode(self);
                    case "equals" -> self == args[0];
                    default -> throw new AssertionError(method);
                });
    }

    @Test void closingAnOldSessionTwiceDoesNotUnlockItsReplacement() {
        var leases = new EquipmentSlotLeases<Integer>();
        var inventory = owner();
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
        var first = owner();
        var second = owner();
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
