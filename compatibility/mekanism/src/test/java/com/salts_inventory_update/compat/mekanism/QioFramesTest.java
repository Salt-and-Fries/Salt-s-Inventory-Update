package com.salts_inventory_update.compat.mekanism;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QioFramesTest {
    @Test void messagesAtEveryBoundaryRoundTripWithoutConsumingInput() {
        var stream = new QioFrames();
        for (int length : new int[] {1, QioFrames.PART, QioFrames.PART + 1, QioFrames.PART * 2 + 5}) {
            var packet = ByteBuffer.allocate(7 + length);
            packet.position(7);
            for (int i = 0; i < length; i++) packet.put((byte) (i * 31));
            packet.flip().position(7);
            var frames = new ArrayList<byte[]>();
            QioFrames.send(packet, frames::add);
            assertEquals(7, packet.position());
            assertEquals(1 + (length - 1) / QioFrames.PART, frames.size());
            for (int i = 0; i < frames.size() - 1; i++) assertNull(stream.accept(frames.get(i)));
            assertEquals(packet, stream.accept(frames.get(frames.size() - 1)));
        }
    }

    @Test void interruptionStopsSendingAndDoesNotCorruptAnotherWindow() {
        var frames = new ArrayList<byte[]>();
        QioFrames.send(ByteBuffer.allocate(QioFrames.PART + 1), frames::add);
        var first = new QioFrames();
        var second = new QioFrames();
        assertNull(first.accept(frames.get(0)));
        assertThrows(IllegalArgumentException.class, () -> second.accept(frames.get(1)));
        assertNotNull(first.accept(frames.get(1)));
        var sent = new ArrayList<byte[]>();
        QioFrames.send(ByteBuffer.allocate(QioFrames.PART + 1), bytes -> { sent.add(bytes); return false; });
        assertEquals(1, sent.size());
    }

    @Test void rejectsDuplicateTruncatedAndOversizedFragmentsBeforeDecoding() {
        var frames = new ArrayList<byte[]>();
        QioFrames.send(ByteBuffer.allocate(QioFrames.PART + 11), frames::add);
        var stream = new QioFrames();
        assertNull(stream.accept(frames.get(0)));
        assertThrows(IllegalArgumentException.class, () -> stream.accept(frames.get(0)));
        assertThrows(IllegalArgumentException.class, () -> stream.accept(Arrays.copyOf(frames.get(0), 7)));
        assertThrows(IllegalArgumentException.class, () -> stream.accept(ByteBuffer.allocate(8).putInt(QioFrames.LIMIT + 1).array()));
        assertNull(stream.accept(frames.get(0)));
        assertThrows(IllegalArgumentException.class, () -> stream.accept(Arrays.copyOf(frames.get(1), 10)));
        assertNull(stream.accept(frames.get(0)));
        assertNotNull(stream.accept(frames.get(1)));
    }
}
