package com.salts_inventory_update.compat.ae2.nativeview;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NativePayloadQueueTest {
    @Test void aBusyMenuCannotLoseTheTailOfAnEncodingRequest() {
        var queue = new NativePayloadQueue<String>(16);
        byte[] data = {0};
        for (int i = 0; i < 13; i++) {
            data[0] = (byte) i;
            assertTrue(queue.add(i == 0 ? "mode" : "slot", data, null));
        }

        var accepted = new ArrayList<Integer>();
        while (!queue.isEmpty()) {
            int size = queue.size();
            assertFalse(queue.drain((channel, payload) -> {
                payload[0] = -1;
                return false;
            }));
            assertEquals(size, queue.size());
            assertTrue(queue.drain((channel, payload) -> {
                assertEquals(accepted.isEmpty() ? "mode" : "slot", channel);
                accepted.add((int) payload[0]);
                return true;
            }));
            assertEquals(size - 1, queue.size());
        }
        assertEquals(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12), accepted);
    }

    @Test void synchronousReplacementKeepsOnlyTheNewMenusRequest() {
        var queue = new NativePayloadQueue<String>(2);
        queue.add("old", new byte[]{1}, null);
        queue.add("old", new byte[]{2}, null);
        assertTrue(queue.drain((channel, payload) -> {
            queue.clear();
            queue.add("new", new byte[]{3}, null);
            return true;
        }));
        assertEquals(1, queue.size());
        assertTrue(queue.drain((channel, payload) -> channel.equals("new") && payload[0] == 3));
        assertTrue(queue.isEmpty());
    }
}
