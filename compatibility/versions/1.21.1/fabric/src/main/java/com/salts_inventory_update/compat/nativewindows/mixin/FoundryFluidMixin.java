package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** ProductiveLib draws directly into the two opaque wells on the 1.21.1 controller. */
@Pseudo
@Mixin(targets = "cy.jdkdigital.productivemetalworks.client.screen.FoundryControllerScreen", remap = false)
abstract class FoundryFluidMixin {
    @WrapOperation(method = "renderBg", require = 2, allow = 2, at = {
            @At(value = "INVOKE", target = "Lcy/jdkdigital/productivelib/util/FluidContainerUtil;renderFluidTank"),
            @At(value = "INVOKE", target = "Lcy/jdkdigital/productivelib/util/FluidContainerUtil;renderTiledFluid")
    })
    private void siu$fluid(@Coerce Object graphics, @Coerce Object screen, @Coerce Object fluid,
                           int a, int b, int c, int d, int e, Operation<Void> draw) {
        LegacyFluidLayer.cutout(draw, graphics, screen, fluid, a, b, c, d, e);
    }
}
