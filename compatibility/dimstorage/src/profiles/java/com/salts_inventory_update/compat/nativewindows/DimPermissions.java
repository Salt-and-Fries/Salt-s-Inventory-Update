package com.salts_inventory_update.compat.nativewindows;

import edivad.dimstorage.api.Frequency;
import edivad.dimstorage.menu.DimChestMenu;
import edivad.dimstorage.menu.DimTankMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class DimPermissions {
    private DimPermissions() {}

    public static boolean attached(ServerPlayer player, AbstractContainerMenu menu) {
        if (menu instanceof DimChestMenu chest)
            return DimPolicy.live(player, chest.owner) && chest.owner.canAccess(player);
        if (menu instanceof DimTankMenu tank)
            return DimPolicy.live(player, tank.owner) && tank.owner.canAccess(player);
        return true;
    }

    public static boolean mayEdit(ServerPlayer player, boolean chest, BlockPos pos, Frequency next) {
        var menu = player.containerMenu;
        var block = chest && menu instanceof DimChestMenu c ? c.owner
                : !chest && menu instanceof DimTankMenu t ? t.owner : null;
        if (block == null || !block.getBlockPos().equals(pos) || next == null) return false;
        var current = block.getFrequency();
        return DimPolicy.allowed(player, current, current.channel(), next, next.channel());
    }
}
