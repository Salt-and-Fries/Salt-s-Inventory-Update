package com.salts_inventory_update.compat;

import java.lang.reflect.Constructor;
import net.minecraft.network.Connection;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

/** Forge 1.20.1's package-private context for an already authenticated play message.
 * Cache the constructor only. The current connection and direction belong to one delivery.
 */
public final class LegacyContexts {
    private static final Constructor<NetworkEvent.Context> CONSTRUCTOR = lookup();

    private LegacyContexts() {}

    private static Constructor<NetworkEvent.Context> lookup() {
        try {
            var ctor = NetworkEvent.Context.class.getDeclaredConstructor(Connection.class, NetworkDirection.class, int.class);
            ctor.setAccessible(true);
            return ctor;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Forge message context is unavailable", error);
        }
    }

    public static NetworkEvent.Context play(Connection connection, NetworkDirection direction) {
        if (direction != NetworkDirection.PLAY_TO_CLIENT && direction != NetworkDirection.PLAY_TO_SERVER)
            throw new IllegalArgumentException("Expected a Forge play message");
        try {
            return CONSTRUCTOR.newInstance(connection, direction, 0);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot construct Forge message context", error);
        }
    }
}
