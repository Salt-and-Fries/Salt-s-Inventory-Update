package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.CraftingMenu;

/** Crafting Tweaks 18.x implements refill as a sequence of client-side clicks. */
public interface LegacyCraftingRefill {
    boolean siu$refill(ServerPlayer player, CraftingMenu table, boolean stack);
}
