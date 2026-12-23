package com.salts_inventory_update.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import net.minecraft.client.gui.GuiGraphics;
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
@Mixin(targets = "net.minecraftforge.client.gui.widget.ScrollPanel", remap = false)
abstract class AutomaticScrollPanelMixin {
    @Shadow @Final protected int left;
    @Shadow @Final protected int top;
    @Shadow @Final protected int width;
    @Shadow @Final protected int height;

    @Redirect(method = {"render", "m_88315_"}, require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;enableScissor(IIII)V"))
    private void salts_inventory_update$panelClip(int x, int y, int w, int h,
            GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (AutomaticNativeScope.capturingFrame()) {
            graphics.enableScissor(left, top, left + width, top + height);
        } else {
            RenderSystem.enableScissor(x, y, w, h);
        }
    }

    @Redirect(method = {"render", "m_88315_"}, require = 1, at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableScissor()V"))
    private void salts_inventory_update$restoreClip(GuiGraphics graphics, int mouseX, int mouseY, float tick) {
        if (AutomaticNativeScope.capturingFrame()) graphics.disableScissor();
        else RenderSystem.disableScissor();
    }

    @ModifyArg(method = {"render", "m_88315_"}, index = 0, require = 1, at = @At(value = "INVOKE", remap = true,
            target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;vertex(DDD)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private double salts_inventory_update$barX(double x) {
        return x + AutomaticNativeScope.captureOffset(true);
    }

    @ModifyArg(method = {"render", "m_88315_"}, index = 1, require = 1, at = @At(value = "INVOKE", remap = true,
            target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;vertex(DDD)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
    private double salts_inventory_update$barY(double y) {
        return y + AutomaticNativeScope.captureOffset(false);
    }
}
