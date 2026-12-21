package com.salts_inventory_update.api.desktop;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import com.salts_inventory_update.platform.NativeBuffers;

/** Registry-aware codecs for single, detached desktop messages. */
public final class DesktopPayloadCodecs {
    private DesktopPayloadCodecs() { }

    /**
     * Wraps an existing buffer with the loader's detached data format. No copy or retain is made.
     * The caller owns the shared reference and releases it exactly once.
     */
    public static RegistryFriendlyByteBuf wrap(ByteBuf bytes, RegistryAccess registries) {
        return NativeBuffers.wrap(bytes, registries);
    }

    public static <P> byte[] encode(RegistryAccess registryAccess, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, P payload) {
        RegistryFriendlyByteBuf buf = wrap(Unpooled.buffer(256, DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES), registryAccess);
        try {
            codec.encode(buf, payload);
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return data;
        } finally {
            buf.release();
        }
    }

    /** The codec must consume the entire message and return a value independent of its temporary buffer. */
    public static <P> P decode(RegistryAccess registryAccess, StreamCodec<? super RegistryFriendlyByteBuf, P> codec, byte[] data) {
        if (data.length > DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES) {
            throw new IllegalArgumentException("Desktop payload exceeds the custom message limit");
        }
        RegistryFriendlyByteBuf buf = wrap(Unpooled.wrappedBuffer(data), registryAccess);
        try {
            P result = codec.decode(buf);
            if (buf.isReadable()) throw new IllegalArgumentException("Trailing desktop payload bytes");
            return result;
        } finally {
            buf.release();
        }
    }
}
