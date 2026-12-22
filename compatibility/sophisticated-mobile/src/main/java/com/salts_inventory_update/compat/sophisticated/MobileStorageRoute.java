package com.salts_inventory_update.compat.sophisticated;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

/** Inventory and settings menus share a source, even when their linked contents change. */
public record MobileStorageRoute(boolean mounted, boolean limited, boolean settings) {
    static final List<MobileStorageRoute> ALL = List.of(
        new MobileStorageRoute(false, false, false), new MobileStorageRoute(false, false, true),
        new MobileStorageRoute(false, true, false), new MobileStorageRoute(false, true, true),
        new MobileStorageRoute(true, false, false), new MobileStorageRoute(true, false, true),
        new MobileStorageRoute(true, true, false), new MobileStorageRoute(true, true, true));

    private static String mod(boolean mounted) {
        return mounted ? "sophisticatedstoragecreateintegration" : "sophisticatedstorageinmotion";
    }

    private String root() { return "net.p3pp3rf1y." + mod(mounted); }

    private String stem() {
        return (mounted ? "Mounted" : "Moving") + (limited ? "LimitedBarrel" : "Storage") + (settings ? "Settings" : "");
    }

    String menuId() {
        return mod(mounted) + ":" + (mounted ? "mounted_" : "moving_")
            + (limited ? "limited_barrel" : "storage") + (settings ? "_settings" : "");
    }

    String menuClass() { return root() + (mounted ? ".common." : ".common.gui.") + stem() + "ContainerMenu"; }

    public String screenClass() { return root() + (mounted ? ".client." : ".client.gui.") + stem() + "Screen"; }

    String openAction(boolean legacy) {
        return root() + (mounted ? ".storage.OpenMountedStorageInventory" : ".network.OpenMovingStorageInventory")
            + (legacy ? "Message" : "Payload");
    }

    public static boolean isReturnAction(Object packet) {
        String name = packet.getClass().getName();
        return name.equals("net.p3pp3rf1y.sophisticatedstoragecreateintegration.storage.OpenMountedStorageInventoryPayload")
            || name.equals("net.p3pp3rf1y.sophisticatedstorageinmotion.network.OpenMovingStorageInventoryPayload")
            || name.equals("net.p3pp3rf1y.sophisticatedstoragecreateintegration.storage.OpenMountedStorageInventoryMessage")
            || name.equals("net.p3pp3rf1y.sophisticatedstorageinmotion.network.OpenMovingStorageInventoryMessage");
    }

    /** Sample once when opening. Getting on a mount later must not claim an on-foot window. */
    public static UUID riddenSource(String menuClass, String sourceKey, UUID riding) {
        return riding != null && menuClass.startsWith("net.p3pp3rf1y.sophisticatedstorageinmotion.common.gui.Moving")
            && sourceKey.startsWith("entity:") && sourceKey.endsWith(":" + riding) ? riding : null;
    }

    /** Read only the native prefix. The full opening bytes go to the publisher's factory. */
    static String key(String dimension, UUID entity, int runtimeId, boolean mounted, boolean tank, byte[] openingData) {
        var data = ByteBuffer.wrap(openingData);
        if (data.remaining() < Integer.BYTES + (mounted ? Long.BYTES : 0) || data.getInt() != runtimeId) {
            throw new IllegalArgumentException("Invalid mobile storage source");
        }
        // One In Motion inventory per entity. Core uses this identity for the mounted inventory
        // key and its attached player window. A Create contraption can carry many distinct blocks.
        if (!mounted) return "entity:" + dimension + ":" + entity;
        return mod(true) + (tank ? ":tank:" : ":storage:") + dimension + ":" + entity + ":" + data.getLong();
    }
}
