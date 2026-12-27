package com.salts_inventory_update.compat.nativewindows.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Select only the item overload. The other overloads reference optional Mekanism classes. */
@Pseudo
@Mixin(targets = "de.maxhenkel.pipez.gui.FilterScreen", remap = false)
public interface PipeFilterInput {
    @Invoker("onInsertStack")
    void siu$insertSample(ItemStack stack);
}
