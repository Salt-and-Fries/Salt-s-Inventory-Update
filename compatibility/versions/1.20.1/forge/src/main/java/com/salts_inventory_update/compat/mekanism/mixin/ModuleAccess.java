package com.salts_inventory_update.compat.mekanism.mixin;


import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.common.network.to_server.PacketUpdateModuleSettings", remap = false)
public interface ModuleAccess {
    @Accessor("slotId") int siu$slot();
}
