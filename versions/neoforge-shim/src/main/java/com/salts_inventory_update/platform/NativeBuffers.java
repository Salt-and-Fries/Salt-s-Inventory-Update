package com.salts_inventory_update.platform;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.connection.ConnectionType;

public final class NativeBuffers {
    private NativeBuffers() { }

    public static RegistryFriendlyByteBuf wrap(ByteBuf bytes, RegistryAccess registries) {
        // Detached SIU data has no negotiated network connection. Preserve the vanilla wire format.
        return new RegistryFriendlyByteBuf(bytes, registries, ConnectionType.OTHER);
    }
}
