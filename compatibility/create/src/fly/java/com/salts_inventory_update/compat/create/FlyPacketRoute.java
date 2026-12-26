package com.salts_inventory_update.compat.create;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.Identifier;

/** The send hook must also load on clients without Create Fly. */
public record FlyPacketRoute<P extends Packet<?>>(Class<P> type, Identifier id,
        StreamCodec<? super RegistryFriendlyByteBuf, P> codec, Predicate<P> applies) {
    private static final Map<Class<?>, FlyPacketRoute<?>> ROUTES = new IdentityHashMap<>();

    static <P extends Packet<?>> void register(Class<P> type, Identifier id,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec, Predicate<P> applies) {
        ROUTES.put(type, new FlyPacketRoute<>(type, id, codec, applies));
    }

    public static FlyPacketRoute<?> lookup(Packet<?> packet) { return ROUTES.get(packet.getClass()); }
}
