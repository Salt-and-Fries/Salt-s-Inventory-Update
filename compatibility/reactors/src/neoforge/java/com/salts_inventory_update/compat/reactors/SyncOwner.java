package com.salts_inventory_update.compat.reactors;

import it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler;
import it.zerono.mods.zerocore.lib.item.inventory.container.ModTileContainer;
import java.lang.reflect.Field;
import java.util.concurrent.ConcurrentHashMap;

/** Publish only fully constructed decode schemas. No desktop or world access on the network thread. */
public final class SyncOwner {
    private static final ConcurrentHashMap<Integer, ContainerDataHandler> SCHEMAS = new ConcurrentHashMap<>();
    private static final Field SET;

    static {
        try {
            var type = Class.forName("it.zerono.mods.zerocore.lib.item.inventory.container.data.sync.ContainerDataHandler$ContainerSyncPacket");
            SET = type.getDeclaredField("_syncSet");
            SET.setAccessible(true);
        } catch (ReflectiveOperationException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }

    private SyncOwner() {}

    public interface Schema {
        int siu$containerId();
        void siu$publish();
    }

    /** Implemented by the publisher's private SyncSet. Keep the decoder identity with this update. */
    public interface Decoded {
        int containerId();
        void siu$decodedBy(ContainerDataHandler owner);
        ContainerDataHandler siu$decoder();
    }

    static Runnable publish(ModTileContainer<?> menu) {
        var id = menu.containerId;
        var handler = menu.getContainerDataHandler();
        ((Schema) handler).siu$publish();
        SCHEMAS.put(id, handler);
        return () -> SCHEMAS.remove(id, handler);
    }

    public static ContainerDataHandler schema(int id) {
        return SCHEMAS.get(id);
    }

    /** Prefer an exact vanilla owner. A different open vanilla menu has an unrelated data layout. */
    public static ContainerDataHandler select(int id, ContainerDataHandler vanilla, int vanillaId) {
        if (vanilla != null && id == vanillaId) return vanilla;
        return SCHEMAS.getOrDefault(id, vanilla);
    }

    /** Called by ZeroCore's main-thread handler after the network thread decoded this packet. */
    public static ContainerDataHandler recipient(Object packet, ContainerDataHandler original) {
        try {
            var data = (Decoded) SET.get(packet);
            var decoder = data.siu$decoder();
            return decoder == null ? original : current(data.containerId(), decoder);
        } catch (IllegalAccessException failure) {
            throw new IllegalStateException("Cannot read ZeroCore recipient", failure);
        }
    }

    private static ContainerDataHandler current(int id, ContainerDataHandler decoder) {
        if (schema(id) != decoder) return null;
        var menu = ExtremeWindows.find(id);
        return menu != null && menu.getContainerDataHandler() == decoder ? decoder : null;
    }
}
