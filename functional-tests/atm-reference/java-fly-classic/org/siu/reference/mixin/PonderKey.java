package org.siu.reference.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.siu.fixture.FlyPonder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Native Ponder reads the physical key even while inventory owns focus. */
@Mixin(value = InputConstants.class, remap = false)
public abstract class PonderKey {
    @Inject(method = "isKeyDown(JI)Z", at = @At("HEAD"), cancellable = true)
    private static void held(long window, int key, CallbackInfoReturnable<Boolean> result) {
        if (key >= 0 && key == FlyPonder.referenceHeldKey) result.setReturnValue(true);
    }
}
