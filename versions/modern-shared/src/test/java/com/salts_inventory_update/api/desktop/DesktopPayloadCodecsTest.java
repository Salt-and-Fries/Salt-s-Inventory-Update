package com.salts_inventory_update.api.desktop;

import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class DesktopPayloadCodecsTest {
    private RegistryFriendlyByteBuf used;
    private final StreamCodec<RegistryFriendlyByteBuf, Integer> codec = StreamCodec.of((buf, value) -> {
        used = buf;
        if (value < 0) throw new IllegalArgumentException("negative");
        buf.writeVarInt(value);
    }, buf -> {
        used = buf;
        return buf.readVarInt();
    });

    @Test
    void successfulRoundTripReleasesBothBuffers() {
        byte[] bytes = DesktopPayloadCodecs.encode(RegistryAccess.EMPTY, codec, 300);
        assertEquals(0, used.refCnt());
        assertArrayEquals(new byte[]{(byte) 0xac, 2}, bytes);
        assertEquals(300, DesktopPayloadCodecs.decode(RegistryAccess.EMPTY, codec, bytes));
        assertEquals(0, used.refCnt());
    }

    @Test
    void malformedMessagesAndThrowingEncoderReleaseBuffers() {
        assertThrows(IllegalArgumentException.class, () -> DesktopPayloadCodecs.encode(RegistryAccess.EMPTY, codec, -1));
        assertEquals(0, used.refCnt());
        assertThrows(IndexOutOfBoundsException.class, () ->
            DesktopPayloadCodecs.decode(RegistryAccess.EMPTY, codec, new byte[]{(byte) 0x80}));
        assertEquals(0, used.refCnt());
        assertThrows(IllegalArgumentException.class, () ->
            DesktopPayloadCodecs.decode(RegistryAccess.EMPTY, codec, new byte[]{1, 2}));
        assertEquals(0, used.refCnt());
    }

    @Test
    void packetLimitAppliesBeforeDecodingAndDuringEncoding() {
        int limit = DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES;
        StreamCodec<RegistryFriendlyByteBuf, Integer> bytes = StreamCodec.of((buf, size) -> {
            used = buf;
            buf.writeZero(size);
        }, buf -> {
            int size = buf.readableBytes();
            buf.skipBytes(size);
            return size;
        });
        byte[] exact = DesktopPayloadCodecs.encode(RegistryAccess.EMPTY, bytes, limit);
        assertEquals(limit, DesktopPayloadCodecs.decode(RegistryAccess.EMPTY, bytes, exact));
        assertThrows(IllegalArgumentException.class, () ->
            DesktopPayloadCodecs.decode(RegistryAccess.EMPTY, bytes, new byte[limit + 1]));
        assertThrows(IndexOutOfBoundsException.class, () ->
            DesktopPayloadCodecs.encode(RegistryAccess.EMPTY, bytes, limit + 1));
        assertEquals(0, used.refCnt());
    }

    @Test
    void wrappingDoesNotRetainOrCopy() {
        var bytes = Unpooled.buffer();
        var buf = DesktopPayloadCodecs.wrap(bytes, RegistryAccess.EMPTY);
        try {
            assertSame(RegistryAccess.EMPTY, buf.registryAccess());
            assertEquals(1, bytes.refCnt());
            buf.writeByte(42);
            assertEquals(42, bytes.readByte());
        } finally {
            buf.release();
        }
        assertEquals(0, bytes.refCnt());
    }
}
