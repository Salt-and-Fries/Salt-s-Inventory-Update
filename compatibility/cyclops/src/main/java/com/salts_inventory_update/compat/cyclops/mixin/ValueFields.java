package com.salts_inventory_update.compat.cyclops.mixin;

import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "org.cyclops.cyclopscore.network.packet.ValueNotifyPacket", remap = false)
public interface ValueFields {
    @Accessor("valueId") int siu$valueId();
    @Accessor("value") CompoundTag siu$value();
}
