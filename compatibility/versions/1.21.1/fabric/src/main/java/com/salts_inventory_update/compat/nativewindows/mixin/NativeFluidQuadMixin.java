package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.MeshData;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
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
    // The tank is already opaque. Keep its coverage while blending the sprite,
    // or the desktop will blend the water with the world a second time.
    @WrapOperation(method = "drawQuad(FFFFFFFF)V", require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(Lcom/mojang/blaze3d/vertex/MeshData;)V"))
    private void siu$fluidOverTank(MeshData mesh, Operation<Void> upload) {
        LegacyFluidLayer.blended(true, upload, mesh);
    }

    @ModifyVariable(method = "drawQuad(FFFFFFFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 1)
    private float siu$fluidLeft(float x) {
        return x + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyVariable(method = "drawQuad(FFFFFFFF)V", at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 1)
    private float siu$fluidTop(float y) {
        return y + DesktopNativeRenderTarget.scissorOffset(false);
    }
}
