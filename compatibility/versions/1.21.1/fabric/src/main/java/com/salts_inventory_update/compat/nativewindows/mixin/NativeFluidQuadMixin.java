package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** The tank and its scale use GuiGraphics. Only the raw fluid vertices
 * bypass its translated pose. The offset is zero outside desktop capture. */
@Pseudo
@Mixin(targets = {"de.ellpeck.actuallyadditions.mod.inventory.gui.FluidDisplay",
        "mob_grinding_utils.inventory.client.TankGauge"}, remap = false)
abstract class NativeFluidQuadMixin {
    @ModifyVariable(method = "drawQuad(FFFFFFFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1)
    private float siu$fluidLeft(float x) {
        return x + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyVariable(method = "drawQuad(FFFFFFFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 1)
    private float siu$fluidTop(float y) {
        return y + DesktopNativeRenderTarget.scissorOffset(false);
    }
}
