package com.salts_inventory_update.compat.refined;

import java.nio.ByteBuffer;
import java.util.function.Predicate;

/** One ordered, bounded stream per hosted screen. Pairs with the original
 * packet before RS's own splitter, which has no desktop session identifier. */
final class ClassicChunks {
    private static final int CHUNK = 24 * 1024;
    private static final int MAX = 16 * 1024 * 1024;
    private byte[] pending;
    private int received;

    static void send(byte[] message, Predicate<byte[]> output) {
        if (message.length < 1 || message.length > MAX) throw new IllegalArgumentException("Invalid RS snapshot size");
        for (int offset = 0; offset < message.length; offset += CHUNK) {
            int count = Math.min(CHUNK, message.length - offset);
            var fragment = ByteBuffer.allocate(8 + count).putInt(message.length).putInt(offset)
                    .put(message, offset, count);
            if (!output.test(fragment.array())) return;
        }
    }

    byte[] receive(byte[] fragment) {
        var data = ByteBuffer.wrap(fragment);
        int size = data.getInt();
        int offset = data.getInt();
        if (size < 1 || size > MAX || offset < 0 || offset >= size
                || data.remaining() != Math.min(CHUNK, size - offset))
            throw new IllegalArgumentException("Invalid RS snapshot fragment");
        if (offset == 0) {
            pending = new byte[size];
            received = 0;
        }
        if (pending == null || pending.length != size || offset != received)
            throw new IllegalArgumentException("Out-of-order RS snapshot fragment");
        received += data.remaining();
        data.get(pending, offset, data.remaining());
        if (received < size) return null;
        var result = pending;
        pending = null;
        return result;
    }
}
