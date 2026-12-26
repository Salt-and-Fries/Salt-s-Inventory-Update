package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.level.block.entity.BlockEntity;

/** Only the table provider binds its own menu. Books and other activators do not. */
public interface KitchenTableSource {
    void siu$bindTable(BlockEntity table);
}
