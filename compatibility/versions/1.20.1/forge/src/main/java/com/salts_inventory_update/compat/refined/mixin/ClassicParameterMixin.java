package com.salts_inventory_update.compat.refined.mixin;

import com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationClientListener;
import com.salts_inventory_update.compat.refined.ClassicClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The publisher uses singleton parameters. Keep its listeners but isolate the values. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.blockentity.data.BlockEntitySynchronizationParameter", remap = false)
abstract class ClassicParameterMixin {
    @Shadow(remap = false) @Final private BlockEntitySynchronizationClientListener<Object> listener;

    @Inject(method = "setValue", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$set(boolean initial, Object value, CallbackInfo ci) {
        var owner = ClassicClient.receiving();
        if (owner == null) return;
        owner.siu$classicParameter(this, value);
        if (listener != null) listener.onChanged(initial, value);
        ci.cancel();
    }

    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$get(CallbackInfoReturnable<Object> ci) {
        var owner = ClassicClient.current();
        if (owner == null) return;
        var value = owner.siu$classicParameter(this);
        if (value != null) ci.setReturnValue(value);
    }
}
