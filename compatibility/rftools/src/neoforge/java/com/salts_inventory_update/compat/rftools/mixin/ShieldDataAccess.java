package com.salts_inventory_update.compat.rftools.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The publisher owns the attachment type and its default value. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.modules.shield.blocks.ShieldProjectorTileEntity", remap = false)
public interface ShieldDataAccess {
    @Invoker("getShieldColor") int siu$shieldColor();
}
