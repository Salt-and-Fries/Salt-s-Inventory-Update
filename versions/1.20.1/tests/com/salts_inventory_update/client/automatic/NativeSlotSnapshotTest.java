package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativeSlotSnapshotTest {
    @BeforeAll static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    private static DesktopNativeView.Slot capture(int x, int y) {
        return NativeSlotSnapshot.capture(7, new Slot(new SimpleContainer(1), 0, x, y), true, null, null);
    }

    @Test void parkedSlotsPreserveIdentityWithoutAnInteractiveCell() {
        for (int coord : new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE - 16}) {
            for (var slot : new DesktopNativeView.Slot[]{capture(coord, 9), capture(9, coord), capture(coord, coord)}) {
                assertEquals(7, slot.menuSlotId());
                assertTrue(slot.player());
                assertFalse(slot.active());
            }
        }
    }

    @Test void templateFallbackSkipsParkedAndPlayerCellsBeforeFirstSnapshot() {
        var inventory = new SimpleContainer(1);
        var machine = new SimpleContainer(3);
        var parked = new Slot(machine, 0, Integer.MIN_VALUE, Integer.MIN_VALUE);
        var player = new Slot(inventory, 0, 25, 81);
        var side = new Slot(machine, 1, -30, 16);
        var normal = new Slot(machine, 2, 15, 8);
        assertNull(NativeSlotSnapshot.fallback(java.util.List.of(parked, player), inventory));
        assertEquals(new DesktopWindowBounds(-31, 7, 63, 26),
                NativeSlotSnapshot.fallback(java.util.List.of(parked, player, side, normal), inventory));
        var far = new Slot(machine, 2, Integer.MAX_VALUE - 17, 16);
        assertNull(NativeSlotSnapshot.fallback(java.util.List.of(side, far), inventory));
    }

    @Test void realCellsIncludeSideRailsAndBothRepresentableEndpoints() {
        for (int coord : new int[]{Integer.MIN_VALUE + 1, -30, 0, 42, Integer.MAX_VALUE - 17}) {
            var slot = capture(coord, coord);
            assertTrue(slot.active());
            assertEquals(new DesktopWindowBounds(coord - 1, coord - 1, 18, 18), slot.bounds());
        }
    }
}
