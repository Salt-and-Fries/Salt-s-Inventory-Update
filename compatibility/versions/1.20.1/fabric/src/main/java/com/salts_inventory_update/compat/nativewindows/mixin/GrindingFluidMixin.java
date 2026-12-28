package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** This Forge release draws the XP quad inline, outside the GUI pose. */
@Pseudo
@Mixin(targets = "mob_grinding_utils.inventory.client.GuiXPSolidifier", remap = false)
abstract class GrindingFluidMixin {
    // The old renderer uploads a cutout onto the opaque scale in one batch.
    @WrapOperation(method = {"renderBg", "m_7286_"}, require = 1, allow = 1, at = {
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/Tesselator;end()V"),
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/Tesselator;m_85914_()V")
    })
    private void siu$xpOverGauge(Tesselator batch, Operation<Void> upload) {
        LegacyFluidLayer.cutout(upload, batch);
    }

    @WrapOperation(method = {"renderBg", "m_7286_"}, require = 4, allow = 4, at = {
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;vertex(DDD)Lcom/mojang/blaze3d/vertex/VertexConsumer;"),
            @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;m_5483_(DDD)Lcom/mojang/blaze3d/vertex/VertexConsumer;")
    })
    private VertexConsumer siu$xpVertex(BufferBuilder buffer, double x, double y, double z, Operation<VertexConsumer> draw) {
        return draw.call(buffer, x + DesktopNativeRenderTarget.scissorOffset(true),
                y + DesktopNativeRenderTarget.scissorOffset(false), z);
    }
}
