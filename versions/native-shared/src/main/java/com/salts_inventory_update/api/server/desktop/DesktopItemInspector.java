package com.salts_inventory_update.api.server.desktop;

import com.salts_inventory_update.internal.desktop.ItemInspections;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Read-only interaction from an item on the desktop cursor. Core resolves both stacks on the
 * server, after authenticating the menu session. The inspector owns any tool-specific access
 * checks, research progress and cooldown. It must not mutate inventory or cursor contents.
 */
@FunctionalInterface
public interface DesktopItemInspector {
    /** Both stacks are snapshots. An empty target denotes the player's own model. */
    void inspect(ServerPlayer player, ItemStack carried, ItemStack target);

    /** One inspector per carried item. Register on both logical server distributions. */
    static void register(Item item, DesktopItemInspector inspector) {
        ItemInspections.register(item, inspector);
    }
}
