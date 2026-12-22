package org.siu.reference.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.siu.fixture.RelicsFixture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Held Left Shift on the isolated hosted client. Relics still polls its actual configured key. */
@Mixin(value = InputConstants.class, remap = false)
public abstract class ResearchKey {
    @Inject(method = "isKeyDown(JI)Z", at = @At("HEAD"), cancellable = true)
    private static void held(long window, int key, CallbackInfoReturnable<Boolean> result) {
        if (RelicsFixture.researchHeld && key == InputConstants.KEY_LSHIFT) result.setReturnValue(true);
    }
}
