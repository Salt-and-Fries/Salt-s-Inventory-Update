package com.salts_inventory_update.compat.curios;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

/** Protects a real Curios equipment slot while a detached menu uses its item. */
public final class CurioItemSources {
    private record Key(String group, int index) {}

    // Inventory identity separates integrated server and client, including respawns.
    private static final Map<Inventory, Map<Key, Integer>> ACTIVE = new WeakHashMap<>();

    private CurioItemSources() {}

    public static synchronized boolean locked(Player player, String group, int index) {
        var slots = ACTIVE.get(player.getInventory());
        return slots != null && slots.containsKey(new Key(group, index));
    }

    public static synchronized DesktopExternalItemSources.Lease acquire(
            Player player, String group, int index, BooleanSupplier valid) {
        Inventory owner = player.getInventory();
        Key key = new Key(group, index);
        var slots = ACTIVE.computeIfAbsent(owner, ignored -> new HashMap<>());
        slots.merge(key, 1, Integer::sum);
        return new DesktopExternalItemSources.Lease() {
            @Override public boolean isValid() { return valid.getAsBoolean(); }
            @Override public void close() {
                synchronized (CurioItemSources.class) {
                    slots.computeIfPresent(key, (ignored, count) -> count == 1 ? null : count - 1);
                    if (slots.isEmpty()) ACTIVE.remove(owner);
                }
            }
        };
    }
}
