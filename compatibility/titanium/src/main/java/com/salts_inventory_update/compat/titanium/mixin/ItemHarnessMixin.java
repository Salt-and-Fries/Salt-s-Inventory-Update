package com.salts_inventory_update.compat.titanium.mixin;

import com.salts_inventory_update.compat.titanium.TitaniumWindows;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

@Pseudo
@Mixin(targets = "com.hrznstudio.titanium.itemstack.ItemStackHarness", remap = false)
abstract class ItemHarnessMixin implements TitaniumWindows.Harness {
    @Shadow @Final private ItemStack itemStack;

    @Override public ItemStack siu$stack() { return itemStack; }
}
