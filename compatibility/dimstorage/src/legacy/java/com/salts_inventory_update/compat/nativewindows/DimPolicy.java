package com.salts_inventory_update.compat.nativewindows;

import edivad.dimstorage.api.Frequency;
import edivad.dimstorage.setup.Config;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;

final class DimPolicy {
    private DimPolicy() {}

    static boolean live(ServerPlayer player, BlockEntity block) {
        return block != null && !block.isRemoved() && block.getLevel() == player.level()
                && player.level().isLoaded(block.getBlockPos()) && Container.stillValidBlockEntity(block, player);
    }

    // These releases send a complete frequency, including its owner. Check
    // both the current connection and the requested destination on the server.
    static boolean allowed(ServerPlayer player, Frequency current, int channel, Frequency next, int requested) {
        return !player.isSpectator() && player.containerMenu.stillValid(player)
                && current.canAccess(player) && next.canAccess(player)
                && requested >= 0 && (channel == requested || Config.DimBlock.ALLOW_CONFIG.get())
                && (current.hasOwner() == next.hasOwner() || Config.DimBlock.ALLOW_PRIVATE_NETWORK.get());
    }
}
