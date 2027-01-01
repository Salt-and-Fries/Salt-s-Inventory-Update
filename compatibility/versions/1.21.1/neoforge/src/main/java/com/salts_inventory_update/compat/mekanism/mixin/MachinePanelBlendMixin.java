package com.salts_inventory_update.compat.mekanism.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Keep the native inactive-window tint without replacing the captured panel's opacity with 30%. */
@Pseudo
@Mixin(targets = "mekanism.client.gui.element.window.GuiWindow", remap = false)
abstract class MachinePanelBlendMixin {
    @WrapOperation(method = "renderBlur", at = @At(value = "INVOKE",
            target = "Lmekanism/client/gui/GuiUtils;renderBackgroundTexture(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIIIIIII)V"))
    private void siu$tintPanel(GuiGraphics graphics, ResourceLocation texture, int borderX, int borderY,
                               int x, int y, int width, int height, int texWidth, int texHeight, Operation<Void> draw) {
        boolean captured = DesktopNativeRenderTarget.current().isPresent();
        if (captured) RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        try {
            draw.call(graphics, texture, borderX, borderY, x, y, width, height, texWidth, texHeight);
        } finally {
            // GuiWindow selects the vanilla factors immediately before drawing its blur.
            if (captured) RenderSystem.defaultBlendFunc();
        }
    }
}
