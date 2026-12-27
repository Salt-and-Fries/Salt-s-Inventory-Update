package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Pseudo
@Mixin(targets = "tv.soaryn.xycraft.core.ui.widget.TankWidget", remap = false)
abstract class XyTankFluid {
    @WrapOperation(method = "render", require = 1, allow = 1, at = @At(value = "INVOKE",
            target = "Ltv/soaryn/xycraft/core/ui/TiledIcon;render"))
    private void siu$fluid(@Coerce Object pose, float x, float y, float z, float width, float height,
                           @Coerce Object sprite, @Coerce Object tile, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, pose, x, y, z, width, height, sprite, tile);
    }
}
