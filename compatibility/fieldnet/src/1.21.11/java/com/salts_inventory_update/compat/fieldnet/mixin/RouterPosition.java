package com.salts_inventory_update.compat.fieldnet.mixin;

import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** This release has no public getBlockPos on the endpoint or filter menus. */
@Pseudo
@Mixin(targets = "com.benbenlaw.core.screen.SimpleAbstractContainerMenu", remap = false)
public interface RouterPosition {
    @Accessor("pos") BlockPos siu$pos();
}
