package org.siu.reference.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import org.siu.fixture.FlyPonder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Supply a physical held key only while the native Fly fixture is hovering an addon item. */
@Mixin(value = InputConstants.class, remap = false)
public abstract class PonderKey {
    @Inject(method = "isKeyDown(Lcom/mojang/blaze3d/platform/Window;I)Z", at = @At("HEAD"), cancellable = true)
    private static void held(Window window, int key, CallbackInfoReturnable<Boolean> result) {
        if (key >= 0 && key == FlyPonder.referenceHeldKey) result.setReturnValue(true);
    }
}
