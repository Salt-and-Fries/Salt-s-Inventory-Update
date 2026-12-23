package com.salts_inventory_update.compat.mekanism.mixin;

import mekanism.common.lib.frequency.FrequencyType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The publisher's decoded frequency record is package-private. */
@Pseudo
@Mixin(targets = "mekanism.common.network.to_server.frequency.TypedIdentity", remap = false)
public interface FrequencyIdentityAccess {
    @Accessor("type") FrequencyType<?> siu$frequencyType();
}
