package com.salts_inventory_update.server;

import com.salts_inventory_update.api.server.desktop.DesktopEnderChestMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import org.jspecify.annotations.Nullable;

/** Additional checks for an existing hidden menu, after validating the player and physical source. */
final class RetainedBlockMenus {
    private RetainedBlockMenus() {}

    static @Nullable AbstractContainerMenu resume(ServerLevel level, BlockPos pos, AbstractContainerMenu menu) {
        return resume(level, pos, menu, true);
    }

    static @Nullable AbstractContainerMenu resume(ServerLevel level, BlockPos pos, AbstractContainerMenu menu,
                                                   boolean requireOtherProvider) {
        // Ender Chests create the provider during use. Only the original live
        // menu can identify its exact physical chest without a reusable provider.
        var tile = level.getBlockEntity(pos);
        if (tile instanceof LidBlockEntity chest && menu instanceof DesktopEnderChestMenu bound
                && bound.ownsEnderChest(chest)) {
            var above = pos.above();
            return level.getBlockState(above).isRedstoneConductor(level, above) ? null : menu;
        }
        if (tile instanceof EnderChestBlockEntity) return null;
        return !requireOtherProvider || level.getBlockState(pos).getMenuProvider(level, pos) != null ? menu : null;
    }
}
