package com.salts_inventory_update.compat.reactors;

import java.lang.reflect.Field;

/** ZeroCore 2.4 keeps the sync set type private, so a typed accessor cannot
 * name it. Resolve the two fields once, without copying or decoding entries. */
public final class SyncOwner {
    private static final Field SET;
    private static final Field ID;

    static {
        try {
            var type = Class.forName("it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler$ContainerSyncPacket");
            SET = type.getDeclaredField("_syncSet");
            SET.setAccessible(true);
            ID = SET.getType().getDeclaredField("containerId");
            ID.setAccessible(true);
        } catch (ReflectiveOperationException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }

    private SyncOwner() {}

    public static int id(Object packet) {
        try {
            return ID.getInt(SET.get(packet));
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read ZeroCore recipient", failure);
        }
    }
}
