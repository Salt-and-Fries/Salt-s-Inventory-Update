package com.salts_inventory_update.compat.mekanism.mixin;


import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.common.network.to_server.PacketRobit", remap = false)
public interface RobitAccess {
    @Accessor("entityId") int siu$entity();
}
