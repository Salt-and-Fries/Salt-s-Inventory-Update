package com.salts_inventory_update.compat.sophisticated;

import java.nio.ByteBuffer;

/** The native payload targets player.containerMenu. Carry its fields on the owning SIU session instead. */
public record TankUpdate(int containerId, int amount, int capacity) {
    public static final String CHANNEL = "sophisticatedstorage:tank_menu_update";
    private static final int LENGTH = 3 * Integer.BYTES;

    public static byte[] encode(Object payload) {
        try {
            var type = payload.getClass();
            return ByteBuffer.allocate(LENGTH)
                .putInt((Integer) type.getMethod("containerId").invoke(payload))
                .putInt((Integer) type.getMethod("amount").invoke(payload))
                .putInt((Integer) type.getMethod("capacity").invoke(payload)).array();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot route Sophisticated Storage tank update", e);
        }
    }

    static TankUpdate decode(byte[] bytes) {
        if (bytes.length != LENGTH) throw new IllegalArgumentException("Invalid tank update size");
        var data = ByteBuffer.wrap(bytes);
        return new TankUpdate(data.getInt(), data.getInt(), data.getInt());
    }
}
