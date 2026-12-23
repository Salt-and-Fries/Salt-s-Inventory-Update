package com.salts_inventory_update.mixin.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Loader panels bypass GuiGraphics for their clip and scrollbar vertices. A
 * desktop capture uses a smaller framebuffer and a translated native origin. */
@Pseudo
@Mixin(targets = "net.neoforged.neoforge.client.gui.widget.ScrollPanel", remap = false)
abstract class AutomaticScrollPanelMixin {
    @Shadow @Final protected int left;
    @Shadow @Final protected int top;
    @Shadow @Final protected int width;
    @Shadow @Final protected int height;

    @Redirect(method = "render", require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;enableScissor(IIII)V"))
    private void salts_inventory_update$panelClip(int x, int y, int w, int h,
            GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (AutomaticNativeScope.capturingFrame()) {
            graphics.enableScissor(left, top, left + width, top + height);
        } else {
            RenderSystem.enableScissor(x, y, w, h);
        }
    }

    @Redirect(method = "render", require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableScissor()V"))
    private void salts_inventory_update$restoreClip(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (AutomaticNativeScope.capturingFrame()) graphics.disableScissor();
        else RenderSystem.disableScissor();
    }

    // The desktop composites this framebuffer again. Preserve destination alpha
    // where the panel's translucent background covers an opaque native plate.
    @Redirect(method = "drawBackground", require = 1, at = @At(value = "INVOKE", target =
            "Lnet/minecraft/client/gui/screens/Screen;renderMenuBackgroundTexture(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/ResourceLocation;IIFFII)V"))
    private void salts_inventory_update$panelBackground(GuiGraphics graphics, ResourceLocation texture,
            int left, int top, float u, float v, int width, int height) {
        boolean capture = AutomaticNativeScope.capturingFrame();
        if (capture) RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        try {
            Screen.renderMenuBackgroundTexture(graphics, texture, left, top, u, v, width, height);
        } finally {
            if (capture) RenderSystem.defaultBlendFunc();
        }
    }

    @ModifyArg(method = "render", index = 0, require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;addVertex(FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private float salts_inventory_update$barX(float x) {
        return x + AutomaticNativeScope.captureOffset(true);
    }

    @ModifyArg(method = "render", index = 1, require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;addVertex(FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private float salts_inventory_update$barY(float y) {
        return y + AutomaticNativeScope.captureOffset(false);
    }
}
