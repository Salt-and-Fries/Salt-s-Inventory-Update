package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

/** ShapeRenderer draws the scanner model through the pose but computes its GL
 * scissor against the physical game window. Forge caches those pixels until
 * renderShape. NeoForge applies them immediately in setupScissor. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.shapes.ShapeRenderer", remap = false)
abstract class McJtyShapeMixin {
    @Group(name = "siuShapeClip", min = 1, max = 1)
    @ModifyArgs(method = "renderShape", require = 0, at = @At(value = "INVOKE", target =
            "Lcom/mojang/blaze3d/systems/RenderSystem;enableScissor(IIII)V"))
    private void salts_inventory_compat$cached(Args pixels) {
        salts_inventory_compat$clip(pixels);
    }

    @Group(name = "siuShapeClip", min = 1, max = 1)
    @ModifyArgs(method = "setupScissor", require = 0, at = @At(value = "INVOKE", target =
            "Lcom/mojang/blaze3d/systems/RenderSystem;enableScissor(IIII)V"))
    private static void salts_inventory_compat$immediate(Args pixels) {
        salts_inventory_compat$clip(pixels);
    }

    @Unique
    private static void salts_inventory_compat$clip(Args pixels) {
        var capture = DesktopNativeRenderTarget.current().orElse(null);
        if (capture == null) return;
        var window = Minecraft.getInstance().getWindow();
        // Reverse the publisher's integer division before applying the
        // desktop translation and the off-screen buffer's own pixel scale.
        double xUnit = (double) window.getGuiScaledWidth() / window.getScreenWidth();
        double yUnit = (double) window.getGuiScaledHeight() / window.getScreenHeight();
        int left = (int) Math.round((int) pixels.get(0) * xUnit) + DesktopNativeRenderTarget.scissorOffset(true);
        int bottom = (int) Math.round((window.getScreenHeight() - (int) pixels.get(1)) * yUnit)
                + DesktopNativeRenderTarget.scissorOffset(false);
        double scale = capture.guiScale();
        pixels.setAll((int) Math.round(left * scale), capture.pixelHeight() - (int) Math.round(bottom * scale),
                (int) Math.round(Math.round((int) pixels.get(2) * xUnit) * scale),
                (int) Math.round(Math.round((int) pixels.get(3) * yUnit) * scale));
    }
}
