package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** These helpers emit raw vertices. The GuiGraphics overload already applies the pose.
 * Forge passes the builder explicitly, NeoForge creates it inside draw/fillRect. */
@Pseudo
@Mixin(targets = "mcjty.lib.client.RenderHelper", remap = false)
abstract class McJtyGradientMixin {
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
