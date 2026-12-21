package com.salts_inventory_update.compat.client;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MenuUpdatesTest {
    private final Object player = new Object();
    private final List<String> seen = new ArrayList<>();
    private final MenuUpdates<String, String> updates = new MenuUpdates<>(MenuUpdates.Mode.ORDERED,
        (screen, update) -> seen.add(screen + "/" + update));

    @Test void respawnBeforeAnotherTickCannotReuseAQueuedCallbackOrAnOpenScreen() {
        var replacement = new Object();
        assertFalse(updates.receive(player, 2, "old packet", 1));
        updates.open(player, 1, "old screen", 2);
        assertFalse(updates.receive(replacement, 1, "new packet", 3));
        updates.open(replacement, 2, "second", 4);
        updates.open(replacement, 1, "first", 5);
        assertEquals(List.of("first/new packet"), seen);
    }

    @Test void disconnectDiscardsAllPendingPacketsAndReceivers() {
        updates.receive(player, 1, "old packet", 1);
        updates.open(player, 2, "old screen", 1);
        updates.tick(null, 2);
        updates.open(player, 1, "reopened", 3);
        assertFalse(updates.receive(player, 2, "new", 4));
        assertTrue(seen.isEmpty());
    }

    @Test void oldCloseAndRepeatedLayoutDoNotBreakTheReplacementScreen() {
        updates.receive(player, 1, "early", 1);
        updates.open(player, 1, "old", 2);
        updates.open(player, 1, "old", 2);
        updates.open(player, 1, "new", 3);
        updates.close(1, "old"::equals);
        assertTrue(updates.receive(player, 1, "late", 4));
        updates.close(1, "new"::equals);
        assertFalse(updates.receive(player, 1, "after close", 5));
        assertEquals(List.of("old/early", "new/late"), seen);
    }

    @Test void updatesAtTheMenuLimitPreserveEveryExistingQueueInWireOrder() {
        for (int id = 0; id < 16; id++) updates.receive(player, id, "first", 0);
        updates.receive(player, 15, "second", 1);
        updates.open(player, 0, "eldest", 2);
        updates.open(player, 15, "last", 2);
        assertEquals(List.of("eldest/first", "last/first", "last/second"), seen);
    }

    @Test void addingANewMenuEvictsOnlyTheOldestAndThePerMenuLimitIsIndependent() {
        for (int id = 0; id <= 16; id++) updates.receive(player, id, "first", 0);
        for (int i = 1; i <= 128; i++) updates.receive(player, 16, Integer.toString(i), i);
        updates.open(player, 0, "evicted", 130);
        updates.open(player, 1, "oldest", 130);
        updates.open(player, 16, "newest", 130);
        assertEquals(129, seen.size());
        assertEquals("oldest/first", seen.get(0));
        assertEquals("newest/127", seen.get(128));
    }

    @Test void pendingPacketsExpireIndividuallyAtTheFiveSecondBoundary() {
        updates.receive(player, 1, "expired", 0);
        updates.receive(player, 1, "recent", 2);
        updates.receive(player, 2, "expired", 1);
        updates.tick(player, 5_000_000_000L);
        updates.open(player, 1, "first", 5_000_000_001L);
        updates.open(player, 2, "second", 5_000_000_001L);
        assertEquals(List.of("first/recent"), seen);
    }

    @Test void completeEnchantmentSnapshotsReplaceEarlierSnapshots() {
        var snapshots = new MenuUpdates<String, String>(MenuUpdates.Mode.LATEST,
            (menu, snapshot) -> seen.add(snapshot));
        snapshots.receive(player, 9, "first", 0);
        snapshots.receive(player, 9, "latest", 1);
        snapshots.open(player, 9, "flower", 2);
        assertTrue(snapshots.receive(player, 9, "live", 3));
        assertEquals(List.of("latest", "live"), seen);
    }

    @Test void synchronousCloseDuringDeliveryStopsTheUndeliveredTail() {
        var menu = new MenuUpdates<String, Runnable>(MenuUpdates.Mode.ORDERED, (screen, callback) -> callback.run());
        menu.receive(player, 1, () -> menu.close(1, "screen"::equals), 0);
        menu.receive(player, 1, () -> fail("the first update closed this menu"), 1);
        menu.open(player, 1, "screen", 2);
        assertFalse(menu.receive(player, 1, () -> fail("closed receiver"), 3));
    }
}
