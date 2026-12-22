package com.salts_inventory_update.compat.ae2.nativeview;

import io.netty.buffer.Unpooled;
import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;

/** Bounded reassembly of large addon snapshots within the desktop's 32 KiB session messages.
 * The caller validates the menu and channel before handing us any fragment. */
final class AddonUpdateFragments {
    static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int CHUNK = 30_000;
    private static final int MAX_PENDING = 8;
    private static final long MAX_AGE_NANOS = 10_000_000_000L;
    private record Pending(byte[] data, BitSet received, long started) {}
    // Only touched by the client thread. A closed screen must never be kept alive.
    private static final Map<Object, Map<UUID, Pending>> PARTS = new WeakHashMap<>();

    private AddonUpdateFragments() {}

    static void send(byte[] data, Consumer<byte[]> send) {
        if (data.length == 0 || data.length > MAX_BYTES) throw new IllegalArgumentException("Invalid AE update size");
        UUID message = UUID.randomUUID();
        int count = (data.length + CHUNK - 1) / CHUNK;
        for (int index = 0; index < count; index++) {
            int offset = index * CHUNK;
            int length = Math.min(CHUNK, data.length - offset);
            var buffer = new FriendlyByteBuf(Unpooled.buffer(length + 32));
            try {
                buffer.writeUUID(message);
                buffer.writeVarInt(index);
                buffer.writeVarInt(count);
                buffer.writeVarInt(data.length);
                buffer.writeBytes(data, offset, length);
                byte[] part = new byte[buffer.readableBytes()];
                buffer.readBytes(part);
                send.accept(part);
            } finally {
                buffer.release();
            }
        }
    }

    static void receive(Object screen, byte[] data, Consumer<byte[]> complete) {
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(data));
        try {
            UUID message = buffer.readUUID();
            int index = buffer.readVarInt(), count = buffer.readVarInt(), size = buffer.readVarInt();
            if (size <= 0 || size > MAX_BYTES || count != (size + CHUNK - 1) / CHUNK || index < 0 || index >= count
                    || buffer.readableBytes() != Math.min(CHUNK, size - index * CHUNK)) {
                throw new IllegalArgumentException("Invalid AE update fragment");
            }
            long now = System.nanoTime();
            var queue = PARTS.computeIfAbsent(screen, ignored -> new HashMap<>());
            queue.values().removeIf(p -> now - p.started() > MAX_AGE_NANOS);
            if (queue.size() >= MAX_PENDING && !queue.containsKey(message)) {
                throw new IllegalArgumentException("Too many pending AE updates");
            }
            var pending = queue.computeIfAbsent(message, ignored -> new Pending(new byte[size], new BitSet(count), now));
            if (pending.data().length != size || pending.received().get(index)) {
                throw new IllegalArgumentException("Mismatched or duplicate AE update fragment");
            }
            buffer.readBytes(pending.data(), index * CHUNK, buffer.readableBytes());
            pending.received().set(index);
            if (pending.received().cardinality() == count) {
                queue.remove(message);
                if (queue.isEmpty()) PARTS.remove(screen);
                complete.accept(pending.data());
            }
        } finally {
            buffer.release();
        }
    }
}
