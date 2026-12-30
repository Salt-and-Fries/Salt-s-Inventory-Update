package com.salts_inventory_update.api.server.desktop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Opt-in for storage blocks whose ordinary empty-hand use opens their native menu.
 * Core first checks the same physical backing, permission, reach and line of sight.
 * Only implement this on blocks where repeating empty-hand use is safe.
 */
public interface DesktopLinkedStorage {
    /** Check publisher restrictions such as a packed block or obstructed lid. */
    boolean desktopAccessible(net.minecraft.server.level.ServerPlayer player, BlockPos pos);

    /** Return the other half of a paired chest, or the supplied position for a single block. */
    BlockPos desktopPartner(BlockState state, BlockPos pos);

    /** Is this item the publisher's in-place upgrade from the previous block to this one? */
    boolean desktopUpgradeFrom(BlockState previous, Item item);
}
