package com.salts_inventory_update.api.desktop;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Optional source for hosted menus that store a slot reference instead of the item itself.
 * Return the live backing stack from the owner's inventory, or {@link ItemStack#EMPTY}
 * to keep normal inference. Only an exact physical stack can own an inventory slot.
 * Core checks its identity and holds the slot lock for the session's lifetime. */
@FunctionalInterface
public interface DesktopNativeItemSource {
    ItemStack desktopSourceItem(ServerPlayer owner);
}
