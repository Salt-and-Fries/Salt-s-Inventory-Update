package com.salts_inventory_update.server;

import com.salts_inventory_update.api.server.desktop.DesktopEnderChestMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import org.jspecify.annotations.Nullable;

/** Additional checks for an existing hidden menu, after validating the player and physical source. */
final class RetainedBlockMenus {
    private RetainedBlockMenus() {}

    static @Nullable AbstractContainerMenu resume(ServerLevel level, BlockPos pos, AbstractContainerMenu menu) {
        // Vanilla creates an Ender Chest provider during use. Its block state has no
        // reusable provider. Only the original, still-live menu can resume here.
        if (level.getBlockEntity(pos) instanceof EnderChestBlockEntity chest) {
            var above = pos.above();
            return menu instanceof DesktopEnderChestMenu bound && bound.ownsEnderChest(chest)
                    && !level.getBlockState(above).isRedstoneConductor(level, above) ? menu : null;
        }
        return level.getBlockState(pos).getMenuProvider(level, pos) != null ? menu : null;
    }
}
