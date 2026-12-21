package com.salts_inventory_update.controlify.qa.mixin;

import com.salts_inventory_update.controlify.NativeCursorWarpGuard;
import com.salts_inventory_update.controlify.qa.QaFeatureParity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = NativeCursorWarpGuard.class, remap = false)
public abstract class QaKeyboardWarpProbeMixin {
    @Inject(method = "nativeWarp", at = @At("RETURN"), remap = false)
    private static void saltsQA$afterWarp(long window, double x, double y, Runnable warp, CallbackInfo callback) {
        QaFeatureParity.afterKeyboardWarp(window, x, y);
    }
}
