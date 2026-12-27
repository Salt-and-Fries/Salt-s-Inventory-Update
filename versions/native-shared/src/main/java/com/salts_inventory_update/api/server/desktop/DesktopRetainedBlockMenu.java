package com.salts_inventory_update.api.server.desktop;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Opt-in for a live menu opened directly by a block entity whose block state
 * exposes no reusable menu provider. This never creates or reopens a menu.
 * Core verifies the session, stillValid, reach, interaction permissions and
 * exact original block entity before asking the existing server menu.
 */
@FunctionalInterface
public interface DesktopRetainedBlockMenu {
    /** Confirm this menu's source and current publisher permissions without side effects. */
    boolean canResumeDesktopMenu(ServerPlayer player, BlockEntity source);
}
