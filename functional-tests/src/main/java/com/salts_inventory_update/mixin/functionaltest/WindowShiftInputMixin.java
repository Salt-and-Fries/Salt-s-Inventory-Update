package com.salts_inventory_update.mixin.functionaltest;

import com.salts_inventory_update.functionaltest.InWorldGameplayHarness;

import com.mojang.blaze3d.platform.InputConstants;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** QA-only held keys for games polling hardware after a key event. */
@Mixin(value=InputConstants.class,remap=false)
public abstract class WindowShiftInputMixin {
    @Inject(method="isKeyDown(Lcom/mojang/blaze3d/platform/Window;I)Z",at=@At("HEAD"),cancellable=true)
    private static void shift(com.mojang.blaze3d.platform.Window window,int key,CallbackInfoReturnable<Boolean> ci){
        if (InWorldGameplayHarness.syntheticKeyHeld(key) || InWorldGameplayHarness.syntheticShiftHeld()
                && (key == InputConstants.KEY_LSHIFT || key == InputConstants.KEY_RSHIFT)) ci.setReturnValue(true);
    }
}
