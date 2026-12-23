package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridBlockEntity;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** RS normally evaluates isActive only on the client, where getProperty casts to
 * ClientProperty. SIU also asks on the server for slot validation. Use the very
 * same block getter backing RS's ServerProperty there, including after a mode switch. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridContainerMenu", remap = false)
abstract class RefinedPatternGridMixin {
    @Shadow private PatternGridBlockEntity patternGrid;

    @Inject(method = "getPatternType", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$serverPattern(CallbackInfoReturnable<PatternType> ci) {
        if (patternGrid != null) ci.setReturnValue(((RefinedPatternSource) (Object) patternGrid).siu$patternType());
    }
}
