package com.salts_inventory_update.compat.enviro.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Reuse the publisher's position, reach and owning menu checks. */
@Pseudo
@Mixin(targets = "com.valoryk.vlib.core.obj.tileentity.base.network.BaseTilePacket", remap = false)
public interface TilePacketAccess {
    @Invoker("getOpenTile") BlockEntity siu$openTile(ServerPlayer player);
    @Accessor("sender") void siu$sender(ServerPlayer player);
}
