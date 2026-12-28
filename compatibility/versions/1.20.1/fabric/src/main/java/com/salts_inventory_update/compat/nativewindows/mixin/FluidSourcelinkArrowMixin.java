package com.salts_inventory_update.compat.nativewindows.mixin;

import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.helpers.IGuiHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** StarbuncleMania 1.2.3.0 reads a retired JEI sheet. Keep the publisher's own cache and animation period. */
@Pseudo
@Mixin(targets = "alexthw.starbunclemania.jei.FluidLinkRecipeCategory$1", remap = false)
abstract class FluidSourcelinkArrowMixin {
    @Shadow @Final private IGuiHelper val$helper;

    @Inject(method = "load(Ljava/lang/Integer;)Lmezz/jei/api/gui/drawable/IDrawableAnimated;",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$recipeArrow(Integer ticks, CallbackInfoReturnable<IDrawableAnimated> result) {
        result.setReturnValue(val$helper.createAnimatedRecipeArrow(ticks));
    }
}
