package com.salts_inventory_update.compat.titanium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The generator's 60% tint is drawn on an opaque plate. Multiplying source
 * alpha by itself lowers coverage to 76%, leaking the desktop through the
 * captured image. Keep the authored RGB factors and accumulate coverage. */
@Pseudo
@Mixin(targets = "com.buuz135.industrial.gui.component.GeneratorBackgroundScreenAddon", remap = false)
abstract class GeneratorBlendMixin {
    @WrapOperation(method = "drawBackgroundLayer", at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;blendFunc(Lcom/mojang/blaze3d/platform/GlStateManager$SourceFactor;Lcom/mojang/blaze3d/platform/GlStateManager$DestFactor;)V"))
    private void siu$generatorTint(GlStateManager.SourceFactor color, GlStateManager.DestFactor background,
                                   Operation<Void> original) {
        if (DesktopNativeRenderTarget.current().isEmpty()) original.call(color, background);
        else RenderSystem.blendFuncSeparate(color, background,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }
}
