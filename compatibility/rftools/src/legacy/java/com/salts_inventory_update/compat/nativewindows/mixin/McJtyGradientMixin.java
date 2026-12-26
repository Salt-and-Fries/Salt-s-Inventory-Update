package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** These helpers emit raw vertices. The GuiGraphics overload already applies the pose.
 * Forge passes the builder explicitly, NeoForge creates it inside draw/fillRect. */
@Pseudo
@Mixin(targets = "mcjty.lib.client.RenderHelper", remap = false)
abstract class McJtyGradientMixin {
    // Counts use an independent pose, including when McJty scales long numbers.
    // Keep the decoration coordinates intact. The raw durability and cooldown
    // rectangles below already receive their own translation.
    @ModifyExpressionValue(method = "renderGuiItemDecorations", at = @At(value = "NEW",
            target = "com/mojang/blaze3d/vertex/PoseStack"), require = 1, remap = false)
    private static PoseStack salts_inventory_compat$countPose(PoseStack pose) {
        if (DesktopNativeRenderTarget.current().isPresent()) {
            pose.translate(DesktopNativeRenderTarget.scissorOffset(true),
                    DesktopNativeRenderTarget.scissorOffset(false), 0);
        }
        return pose;
    }

    // McJtyLib blends the RGB tint over the controls but replaces their
    // alpha with the tint's opacity. Preserve destination coverage in the
    // offscreen target so compositing XNet's selected column does not add
    // the desktop background a second time over the channel number.
    @ModifyArg(method = {"drawVerticalGradientRect(IIIIII)V", "drawHorizontalGradientRect(IIIIII)V"},
            at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;blendFuncSeparate(IIII)V"),
            index = 3, require = 2)
    private static int salts_inventory_compat$gradientAlpha(int factor) {
        return DesktopNativeRenderTarget.current().isPresent() ? GL11.GL_ONE_MINUS_SRC_ALPHA : factor;
    }

    @ModifyVariable(method = {"drawVerticalGradientRect(IIIIII)V", "drawHorizontalGradientRect(IIIIII)V",
            "fillRect(IIIIIIII)V", "draw(IIIIIIII)V",
            "fillRect(Lcom/mojang/blaze3d/vertex/BufferBuilder;IIIIIIII)V",
            "draw(Lcom/mojang/blaze3d/vertex/BufferBuilder;IIIIIIII)V"},
            at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 4)
    private static int salts_inventory_compat$left(int value) {
        return DesktopNativeRenderTarget.current().isEmpty() ? value : value + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyVariable(method = {"drawVerticalGradientRect(IIIIII)V", "drawHorizontalGradientRect(IIIIII)V",
            "fillRect(IIIIIIII)V", "draw(IIIIIIII)V",
            "fillRect(Lcom/mojang/blaze3d/vertex/BufferBuilder;IIIIIIII)V",
            "draw(Lcom/mojang/blaze3d/vertex/BufferBuilder;IIIIIIII)V"},
            at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 4)
    private static int salts_inventory_compat$top(int value) {
        return DesktopNativeRenderTarget.current().isEmpty() ? value : value + DesktopNativeRenderTarget.scissorOffset(false);
    }

    @ModifyVariable(method = {"drawVerticalGradientRect(IIIIII)V", "drawHorizontalGradientRect(IIIIII)V"},
            at = @At("HEAD"), argsOnly = true, ordinal = 2, require = 2)
    private static int salts_inventory_compat$right(int value) {
        return DesktopNativeRenderTarget.current().isEmpty() ? value : value + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyVariable(method = {"drawVerticalGradientRect(IIIIII)V", "drawHorizontalGradientRect(IIIIII)V"},
            at = @At("HEAD"), argsOnly = true, ordinal = 3, require = 2)
    private static int salts_inventory_compat$bottom(int value) {
        return DesktopNativeRenderTarget.current().isEmpty() ? value : value + DesktopNativeRenderTarget.scissorOffset(false);
    }
}
