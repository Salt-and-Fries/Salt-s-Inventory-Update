package com.salts_inventory_update.compat.sophisticated;

import java.nio.ByteBuffer;
import java.util.UUID;

/** The two native entity menus write a fixed entity ID, then Create writes a local BlockPos.
 * Linked-storage snapshots follow this prefix and can change without changing the source. */
final class TankSource {
    private TankSource() { }

    static String key(UUID entity, int runtimeId, boolean mounted, byte[] openingData) {
        var data = ByteBuffer.wrap(openingData);
        if (data.remaining() < Integer.BYTES + (mounted ? Long.BYTES : 0) || data.getInt() != runtimeId) {
            throw new IllegalArgumentException("Invalid mobile tank source");
        }
        return mounted ? "sophisticatedstoragecreateintegration:mounted_tank:" + entity + ":" + data.getLong()
            : "sophisticatedstorageinmotion:moving_tank:" + entity;
    }
}
