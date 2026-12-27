package com.salts_inventory_update.api.server.desktop;

import net.minecraft.world.level.block.entity.EnderChestBlockEntity;

/**
 * Physical lid ownership for a menu opened through a vanilla Ender Chest.
 * The server asks visible sessions during vanilla's viewer recount. Compare
 * the exact captured block entity by identity. Item, remote and closed
 * menus must return false. This query grants no access to the inventory.
 */
@FunctionalInterface
public interface DesktopEnderChestMenu {
    boolean ownsEnderChest(EnderChestBlockEntity chest);
}
