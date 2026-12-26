package com.salts_inventory_update.compat.ae2.server;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import java.lang.ref.WeakReference;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Protect the physical slot hosting an AE2 menu, including during energy updates. */
final class PortableItemSource {
    private static final Map<ItemStack, String> SERVER_IDS = new WeakHashMap<>();

    private PortableItemSource() {}

    static DesktopItemSources.Source resolve(Player player, Integer slot, ItemStack source) {
        var inventory = player.getInventory();
        if (slot == null || slot < 0 || slot >= inventory.getContainerSize() || source.isEmpty()) return null;
        var stack = inventory.getItem(slot);
        if (player instanceof ServerPlayer) {
            // The authoritative object may change charge or contents in place.
            // A replacement, even an identical second terminal, ends this lock.
            if (stack != source) return null;
            String identity;
            synchronized (SERVER_IDS) {
                identity = SERVER_IDS.computeIfAbsent(stack, ignored -> UUID.randomUUID().toString());
            }
            return new DesktopItemSources.Source(slot, identity, stack, current -> current == stack);
        }

        // Inventory sync replaces the client stack. Match only the item currently
        // at the host's address. The lock registry weakly owns each inventory.
        var item = source.getItem();
        if (!stack.is(item)) return null;
        var owner = new WeakReference<>(inventory);
        return new DesktopItemSources.Source(slot, "ae2:" + item, stack, current -> {
            var live = owner.get();
            return live != null && current == live.getItem(slot) && current.is(item);
        });
    }
}
