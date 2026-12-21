package com.salts_inventory_update.compat.toms_storage;

import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.function.BiConsumer;

/** Single-pass prefix encoder for the terminal's truncated flag, VarInt count and complete entries. */
final class TerminalPacket {
    private TerminalPacket() {}

    /** Takes ownership of the provided empty buffer, including on codec failure. */
    static <T, B extends ByteBuf> byte[] encode(B buffer, List<T> entries, int maxCount,
            int maxBytes, BiConsumer<B, T> writeEntry) {
        try {
            if (maxCount < 0 || maxCount >= 16384 || maxBytes < 2) {
                throw new IllegalArgumentException("Unsupported terminal snapshot limits");
            }
            int count = 0;
            int length = 0;
            int limit = Math.min(entries.size(), maxCount);
            while (count < limit) {
                writeEntry.accept(buffer, entries.get(count));
                int header = count + 1 < 128 ? 2 : 3;
                if (buffer.writerIndex() > maxBytes - header) break;
                length = buffer.writerIndex();
                count++;
            }
            int header = count < 128 ? 2 : 3;
            byte[] packet = new byte[header + length];
            packet[0] = (byte) (count < entries.size() ? 1 : 0);
            packet[1] = (byte) (count < 128 ? count : (count & 127) | 128);
            if (header == 3) packet[2] = (byte) (count >>> 7);
            buffer.getBytes(0, packet, header, length);
            return packet;
        } finally {
            buffer.release();
        }
    }
}
