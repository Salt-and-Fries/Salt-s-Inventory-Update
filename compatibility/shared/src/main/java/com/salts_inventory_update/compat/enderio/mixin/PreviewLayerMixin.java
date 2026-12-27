package com.salts_inventory_update.compat.enderio.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** The IO editor draws translucent neighbors on an opaque black panel, then
 * the solid machine. Keep the first pass from erasing the panel alpha. */
@Pseudo
@Mixin(targets = {
        "com.enderio.machines.client.gui.widget.ioconfig.IOConfigWidget",
        "com.enderio.enderio.client.foundation.widgets.ioconfig.IOConfigOverlay"
}, remap = false)
abstract class PreviewLayerMixin {
    @WrapOperation(method = "renderWorld", at = {
            @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V"),
            @At(value = "INVOKE", ordinal = 0, target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;m_109911_()V")
    }, require = 1, allow = 1)
    private void siu$ghostBackdrop(@Coerce Object buffers, Operation<Void> flush) {
        LegacyFluidLayer.blended(true, flush, buffers);
    }
}
