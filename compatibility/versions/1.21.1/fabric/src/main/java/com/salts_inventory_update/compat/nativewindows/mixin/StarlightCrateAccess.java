package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = "cn.leolezury.eternalstarlight.common.block.entity.CrateBlockEntity", remap = false)
public interface StarlightCrateAccess {
    @Accessor(value = "openersCounter", remap = false)
    ContainerOpenersCounter salts$crateCounter();
}
