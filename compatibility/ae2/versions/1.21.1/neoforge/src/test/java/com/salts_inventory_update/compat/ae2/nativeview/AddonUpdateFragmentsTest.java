package com.salts_inventory_update.compat.ae2.nativeview;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;

class AddonUpdateFragmentsTest {
    @Test
    void interleavedWindowsCannotAssembleEachOthersSnapshots() {
        var payload = new byte[61_201];
        new Random(17).nextBytes(payload);
        var parts = new ArrayList<byte[]>();
        AddonUpdateFragments.send(payload, parts::add);
        assertEquals(3, parts.size());
        assertTrue(parts.stream().allMatch(part -> part.length <= 32_768));
        var first = new Object();
        var second = new Object();
        var completed = new ArrayList<byte[]>();
        AddonUpdateFragments.receive(first, parts.get(2), completed::add);
        AddonUpdateFragments.receive(first, parts.get(0), completed::add);
        AddonUpdateFragments.receive(second, parts.get(1), completed::add);
        assertTrue(completed.isEmpty());
        AddonUpdateFragments.receive(first, parts.get(1), completed::add);
        assertEquals(1, completed.size());
        assertArrayEquals(payload, completed.get(0));
        AddonUpdateFragments.receive(second, parts.get(0), completed::add);
        AddonUpdateFragments.receive(second, parts.get(2), completed::add);
        assertEquals(2, completed.size());
        assertArrayEquals(payload, completed.get(1));
    }

    @Test
    void rejectsOversizeTruncatedAndDuplicateMessages() {
        var parts = new ArrayList<byte[]>();
        assertThrows(IllegalArgumentException.class, () -> AddonUpdateFragments.send(new byte[0], parts::add));
        assertThrows(IllegalArgumentException.class, () ->
                AddonUpdateFragments.send(new byte[AddonUpdateFragments.MAX_BYTES + 1], parts::add));
        assertTrue(parts.isEmpty());
        AddonUpdateFragments.send(new byte[30_001], parts::add);
        var screen = new Object();
        var first = parts.get(0);
        AddonUpdateFragments.receive(screen, first, data -> fail());
        assertThrows(IllegalArgumentException.class, () -> AddonUpdateFragments.receive(screen, first, data -> fail()));
        var truncated = Arrays.copyOf(parts.get(1), parts.get(1).length - 1);
        assertThrows(IllegalArgumentException.class, () -> AddonUpdateFragments.receive(screen, truncated, data -> fail()));
    }
}
