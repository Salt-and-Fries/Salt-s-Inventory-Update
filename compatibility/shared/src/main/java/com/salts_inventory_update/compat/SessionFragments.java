package com.salts_inventory_update.compat;

import java.nio.ByteBuffer;
import java.util.function.Predicate;

/** One bounded, ordered snapshot stream per desktop session. Use a fresh
 * instance for each window lifetime and never share it across owners. */
public final class SessionFragments {
    private static final int CHUNK = 24 * 1024;
    private static final int MAX = 16 * 1024 * 1024;
    private byte[] pending;
    private int received;

    public static void send(byte[] message, Predicate<byte[]> output) {
        if (message.length < 1 || message.length > MAX) throw new IllegalArgumentException("Invalid snapshot size");
        for (int offset = 0; offset < message.length; offset += CHUNK) {
            int count = Math.min(CHUNK, message.length - offset);
            var fragment = ByteBuffer.allocate(8 + count).putInt(message.length).putInt(offset)
                    .put(message, offset, count);
            if (!output.test(fragment.array())) return;
        }
    }

    /** A new start supersedes an incomplete snapshot. A premature continuation
     * cannot advance the stream. Malformed framing discards the partial buffer. */
    public byte[] receive(byte[] fragment) {
        if (fragment.length <= 8 || fragment.length > CHUNK + 8) throw invalid();
        var data = ByteBuffer.wrap(fragment);
        int size = data.getInt();
        int offset = data.getInt();
        if (size < 1 || size > MAX || offset < 0 || offset >= size
                || data.remaining() != Math.min(CHUNK, size - offset))
            throw invalid();
        if (offset == 0) {
            pending = new byte[size];
            received = 0;
        }
        if (pending == null || pending.length != size || offset != received)
            throw new IllegalArgumentException("Out-of-order snapshot fragment");
        received += data.remaining();
        data.get(pending, offset, data.remaining());
        if (received < size) return null;
        var result = pending;
        clear();
        return result;
    }

    public void clear() {
        pending = null;
        received = 0;
    }

    private IllegalArgumentException invalid() {
        clear();
        return new IllegalArgumentException("Invalid snapshot fragment");
    }
}
