package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** The large tank turns blending off between its opaque well and graduated
 * glass. Keep that state and protect only the immediate fluid tile writes. */
@Pseudo
@Mixin(targets = {
        "aztech.modern_industrialization.machines.guicomponents.LargeTankFluidDisplayClient$1",
        "aztech.modern_industrialization.client.machines.guicomponents.LargeTankFluidDisplayClient$1"
}, remap = false)
abstract class ModernTankFluidMixin {
    @WrapOperation(method = "renderBackground", require = 1, allow = 1, at = {
            @At(value = "INVOKE", target = "Laztech/modern_industrialization/util/RenderHelper;drawFluidInGui"),
            @At(value = "INVOKE", target = "Laztech/modern_industrialization/client/util/RenderHelper;drawFluidInGui")
    })
    private void siu$fluidTile(@Coerce Object graphics, @Coerce Object fluid, float x, float y, int size,
                               float fraction, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, fluid, x, y, size, fraction);
    }
}
