package com.salts_inventory_update.compat.toms_storage;

import io.netty.buffer.Unpooled;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TerminalPacketTest {
    @Test void packsLargestCompletePrefixAndReleasesTheBuffer() {
        var buffer = Unpooled.buffer();
        byte[] result = TerminalPacket.encode(buffer, List.of(1, 2, 3, 4), 100, 8,
            (out, value) -> out.writeShort(value));
        assertArrayEquals(new byte[]{1, 3, 0, 1, 0, 2, 0, 3}, result);
        assertEquals(0, buffer.refCnt());
        assertArrayEquals(new byte[]{1, 0}, TerminalPacket.encode(Unpooled.buffer(),
            List.of(8), 1, 3, (out, value) -> out.writeLong(value)));
    }

    @Test void allowsForVarIntWidthWhenCountingTheLastItem() {
        var entries = Collections.nCopies(128, 1);
        byte[] limited = TerminalPacket.encode(Unpooled.buffer(), entries, 128, 130, (out, n) -> out.writeByte(n));
        assertEquals(129, limited.length);
        assertEquals(1, limited[0]);
        assertEquals(127, limited[1]);
        byte[] exact = TerminalPacket.encode(Unpooled.buffer(), entries, 128, 131, (out, n) -> out.writeByte(n));
        assertEquals(131, exact.length);
        assertEquals(0, exact[0]);
        assertEquals(128, exact[1] & 255);
        assertEquals(1, exact[2]);
    }

    @Test void reportsCodecFailureAndReleasesTheBuffer() {
        var buffer = Unpooled.buffer();
        var error = new IllegalStateException("codec failed");
        assertSame(error, assertThrows(IllegalStateException.class, () ->
            TerminalPacket.encode(buffer, List.of(1), 1, 8, (out, value) -> { throw error; })));
        assertEquals(0, buffer.refCnt());
    }
}
