package com.salts_inventory_update.platform;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;

public final class NativeBuffers {
    private NativeBuffers() { }

    public static RegistryFriendlyByteBuf wrap(ByteBuf bytes, RegistryAccess registries) {
        return new RegistryFriendlyByteBuf(bytes, registries);
    }
}
