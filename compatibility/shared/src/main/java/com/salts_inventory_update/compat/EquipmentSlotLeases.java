package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import net.minecraft.world.Container;

/** Slot guards outlive individual menu slots and overlap during a desktop session replacement. */
public final class EquipmentSlotLeases<K> {
    // Inventory identity separates the integrated server, client and respawned player.
    private final Map<Container, Map<K, Integer>> active = new WeakHashMap<>();

    public synchronized boolean locked(Container owner, K key) {
        var slots = active.get(owner);
        return slots != null && slots.containsKey(key);
    }

    public synchronized DesktopExternalItemSources.Lease acquire(Container owner, K key, BooleanSupplier valid) {
        var slots = active.computeIfAbsent(owner, ignored -> new HashMap<>());
        slots.merge(key, 1, Integer::sum);
        return new DesktopExternalItemSources.Lease() {
            private boolean closed;
            @Override public boolean isValid() { return valid.getAsBoolean(); }
            @Override public void close() {
                synchronized (EquipmentSlotLeases.this) {
                    if (closed) return;
                    closed = true;
                    slots.computeIfPresent(key, (ignored, count) -> count == 1 ? null : count - 1);
                    if (slots.isEmpty()) active.remove(owner);
                }
            }
        };
    }
}
