package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridBlockEntity", remap = false)
public interface RefinedPatternSource {
    @Invoker("getPatternType") PatternType siu$patternType();
}
