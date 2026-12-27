package com.salts_inventory_update.api.server.desktop;

import net.minecraft.world.level.block.entity.EnderChestBlockEntity;

/**
 * Physical lid ownership for a menu opened through a vanilla Ender Chest.
 * Compare the exact captured block entity by identity until the menu closes,
 * even while hidden. The server separately checks visibility for viewer
 * recounts and validates the source before resuming a hidden menu. Item,
 * remote and closed menus must return false. This query grants no access.
 */
@FunctionalInterface
public interface DesktopEnderChestMenu {
    boolean ownsEnderChest(EnderChestBlockEntity chest);
}
