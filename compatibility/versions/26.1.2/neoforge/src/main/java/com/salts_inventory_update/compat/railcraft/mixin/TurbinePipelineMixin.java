package com.salts_inventory_update.compat.railcraft.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The turbine meter submits four POSITION_COLOR_LIGHTMAP vertices and
 * binds only Sampler2. Railcraft 1.4.15's OUTLINE_CULL requires a color
 * texture at Sampler0. Use the vanilla lightmapped, textureless quad pipeline. */
@Pseudo
@Mixin(targets = "mods.railcraft.client.renderer.RailcraftRenderTypes", remap = false)
abstract class TurbinePipelineMixin {
    @ModifyExpressionValue(method = "<clinit>", require = 0, at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/RenderPipelines;OUTLINE_CULL:Lcom/mojang/blaze3d/pipeline/RenderPipeline;"))
    private static RenderPipeline siu$turbineMeter(RenderPipeline original) {
        return RenderPipelines.TEXT_BACKGROUND;
    }
}
