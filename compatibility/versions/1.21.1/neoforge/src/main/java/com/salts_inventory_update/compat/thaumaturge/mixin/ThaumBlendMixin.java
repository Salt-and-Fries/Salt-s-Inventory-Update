package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The original alpha write replaces the panel's opacity with the last glass or ink layer. */
@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.render.GuiBlend", remap = false)
abstract class ThaumBlendMixin {
    @WrapOperation(method = "withAlphaBlend", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;defaultBlendFunc()V"), require = 1)
    private static void siu$composite(Operation<Void> defaults) {
        if (DesktopNativeRenderTarget.current().isEmpty()) {
            defaults.call();
            return;
        }
        // This scope paints both the panel and its overlays. Accumulate alpha even
        // at the transparent outer edges. GuiBlend restores vanilla defaults in finally.
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }
}
