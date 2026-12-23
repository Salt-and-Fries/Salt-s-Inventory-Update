package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ArtificeSource;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "io.redspace.irons_artifice.menu.GunModifierMenu", remap = false)
abstract class ArtificeSourceMixin implements ArtificeSource {
    @Shadow(remap = false) @Final public ItemStack gunstack;

    @Override public ItemStack siu$modifierSource() { return gunstack; }
}
