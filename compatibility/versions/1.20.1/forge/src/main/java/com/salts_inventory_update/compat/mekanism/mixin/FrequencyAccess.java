package com.salts_inventory_update.compat.mekanism.mixin;

import mekanism.common.lib.frequency.FrequencyType;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "mekanism.common.network.to_server.PacketGuiSetFrequency", remap = false)
public interface FrequencyAccess {
    @Accessor("type") FrequencyType<?> siu$type();
    @Accessor("currentHand") InteractionHand siu$hand();
}
