package com.salts_inventory_update.compat.railcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Railcraft 1.4.15 asks for texture coordinates on a plain tinted fill.
 * Use the vanilla color-only overload for just that invalid call. */
@Pseudo
@Mixin(targets = "mods.railcraft.client.gui.screen.inventory.detector.ItemDetectorScreen", remap = false)
abstract class DetectorFillMixin {
    @WrapOperation(method = "extractLabels", require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fill(Lcom/mojang/blaze3d/pipeline/RenderPipeline;IIIII)V"))
    private void siu$detectorShade(GuiGraphicsExtractor graphics, RenderPipeline pipeline, int left, int top,
            int right, int bottom, int tint, Operation<Void> original) {
        if (pipeline == RenderPipelines.GUI_TEXTURED) graphics.fill(left, top, right, bottom, tint);
        else original.call(graphics, pipeline, left, top, right, bottom, tint);
    }
}
