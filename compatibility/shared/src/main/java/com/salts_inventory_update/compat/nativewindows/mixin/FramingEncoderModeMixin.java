package com.salts_inventory_update.compat.nativewindows.mixin;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A hosted screen can attach after the initial slot sync, or reattach on resize.
 * Publish the current value to the new controls without toggling the server mode. */
@Pseudo
@Mixin(targets = {"xfacthd.framedblocks.common.menu.FramingSawWithEncoderMenu",
        "io.github.xfacthd.framedblocks.common.menu.FramingSawWithEncoderMenu"}, remap = false)
abstract class FramingEncoderModeMixin {
    @Shadow(remap = false) public abstract boolean isInEncoderMode();

    @Inject(method = "setEncoderModeListener", at = @At("RETURN"), require = 1, remap = false)
    private void siu$initializeEncoder(BooleanConsumer listener, CallbackInfo callback) {
        if (listener != null) listener.accept(isInEncoderMode());
    }
}
