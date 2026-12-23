package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import java.nio.ByteBuffer;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/** One ordered channel per viewer. A new frame must start at the next byte.
 * Decode only after every fragment of the publisher's packet has arrived. */
public final class OrderedFrames {
    public static final int LIMIT = 64 * 1024 * 1024;
    static final int PART = DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES - 2 * Integer.BYTES;
    private ByteBuffer pending;

    public static void send(ByteBuffer packet, Predicate<byte[]> deliver) {
        int length = packet.remaining();
        if (length <= 0 || length > LIMIT) throw new IllegalArgumentException("Invalid snapshot length");
        for (int offset = 0; offset < length; offset += PART) {
            int count = Math.min(PART, length - offset);
            var message = ByteBuffer.allocate(2 * Integer.BYTES + count);
            message.putInt(length).putInt(offset).put(packet.slice(packet.position() + offset, count));
            if (!deliver.test(message.array())) return;
        }
    }

    public @Nullable ByteBuffer accept(byte[] data) {
        var part = ByteBuffer.wrap(data);
        if (part.remaining() < 2 * Integer.BYTES) throw malformed();
        int length = part.getInt();
        int offset = part.getInt();
        if (length <= 0 || length > LIMIT || pending != null && pending.capacity() != length
                || offset != (pending == null ? 0 : pending.position())
                || part.remaining() != Math.min(PART, length - offset)) throw malformed();
        if (length <= PART) return part.slice();
        if (pending == null) pending = ByteBuffer.allocate(length);
        pending.put(part);
        if (pending.hasRemaining()) return null;
        var complete = pending.flip();
        pending = null;
        return complete;
    }

    private IllegalArgumentException malformed() {
        pending = null;
        return new IllegalArgumentException("Invalid snapshot fragment");
    }
}
