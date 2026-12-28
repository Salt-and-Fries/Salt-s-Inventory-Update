package com.salts_inventory_update.compat.particles.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Pseudo
@Mixin(targets = "com.klikli_dev.magicparticleslib.registry.RenderTypeRegistry", remap = false)
abstract class EssentiaDepthMixin {
    // 26.3 reverses depth. The publisher updated the other pipelines but left
    // this one testing against the far side of the depth buffer. Earlier builds
    // have no stream and corrected builds need no intervention.
    @ModifyExpressionValue(method = "<clinit>", require = 0,
            slice = @Slice(from = @At(value = "CONSTANT", args = "stringValue=pipeline/essentia_stream")),
            at = @At(value = "FIELD", target = "Lcom/mojang/renderpearl/api/pipeline/CompareOp;LESS_THAN_OR_EQUAL:Lcom/mojang/renderpearl/api/pipeline/CompareOp;"))
    private static CompareOp siu$streamDepth(CompareOp original) {
        var library = ModList.get().getModContainerById("magicparticleslib");
        if (library.isPresent() && library.get().getModInfo().getVersion().toString().equals("1.11.0"))
            return CompareOp.GREATER_THAN_OR_EQUAL;
        return original;
    }
}
