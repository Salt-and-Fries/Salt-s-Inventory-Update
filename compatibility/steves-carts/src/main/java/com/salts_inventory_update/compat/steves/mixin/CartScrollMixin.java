package com.salts_inventory_update.compat.steves.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vswe.stevescarts.entities.EntityMinecartModular;

@Pseudo
@Mixin(targets = "vswe.stevescarts.client.guis.GuiMinecart", remap = false)
abstract class CartScrollMixin {
    @Shadow private EntityMinecartModular cart;

    @Shadow private boolean isScrolling;
    @Shadow protected abstract void scrollToMouse(double y);

    // Vanilla consumes container drags before the publisher can update its scrollbar.
    // Only take a gesture the native track already claimed on mouseDown.
    @Inject(method = {"mouseDragged", "m_7979_"}, at = @At("HEAD"), cancellable = true)
    private void siu$dragThumb(double x, double y, int button, double dx, double dy,
                               CallbackInfoReturnable<Boolean> result) {
        if (isScrolling) {
            scrollToMouse(y);
            result.setReturnValue(true);
        }
    }

    // The publisher divides by (content height - viewport height) even for an exact fit.
    @Inject(method = {"mouseScrolled", "m_6050_"}, at = @At("HEAD"), cancellable = true)
    private void siu$fixedViewport(CallbackInfoReturnable<Boolean> result) {
        if (!cart.canScrollModules) result.setReturnValue(false);
    }
}
