package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Redirect;

/** ShapeRenderer draws the scanner model through the pose but computes its GL
 * scissor against the physical game window. Forge caches those pixels until
 * renderShape. NeoForge applies them immediately in setupScissor. */
@Pseudo
@Mixin(targets = "mcjty.rftoolsbuilder.shapes.ShapeRenderer", remap = false)
abstract class McJtyShapeMixin {
    @Group(name = "siuShapeClip", min = 1, max = 1)
    @Redirect(method = "renderShape", require = 0, at = @At(value = "INVOKE", target =
            "Lcom/mojang/blaze3d/systems/RenderSystem;enableScissor(IIII)V"))
    private void salts_inventory_compat$cached(int x, int y, int width, int height) {
        salts_inventory_compat$clip(x, y, width, height);
    }

    @Group(name = "siuShapeClip", min = 1, max = 1)
    @Redirect(method = "setupScissor", require = 0, at = @At(value = "INVOKE", target =
            "Lcom/mojang/blaze3d/systems/RenderSystem;enableScissor(IIII)V"))
    private static void salts_inventory_compat$immediate(int x, int y, int width, int height) {
        salts_inventory_compat$clip(x, y, width, height);
    }

    @Unique
    private static void salts_inventory_compat$clip(int x, int y, int width, int height) {
        var capture = DesktopNativeRenderTarget.current().orElse(null);
        if (capture == null) {
            RenderSystem.enableScissor(x, y, width, height);
            return;
        }
        var window = Minecraft.getInstance().getWindow();
        // Reverse the publisher's integer division before applying the
        // desktop translation and the off-screen buffer's own pixel scale.
        double xUnit = (double) window.getGuiScaledWidth() / window.getScreenWidth();
        double yUnit = (double) window.getGuiScaledHeight() / window.getScreenHeight();
        int left = (int) Math.round(x * xUnit) + DesktopNativeRenderTarget.scissorOffset(true);
        int bottom = (int) Math.round((window.getScreenHeight() - y) * yUnit)
                + DesktopNativeRenderTarget.scissorOffset(false);
        double scale = capture.guiScale();
        int guiWidth = (int) Math.round(width * xUnit);
        int guiHeight = (int) Math.round(height * yUnit);
        RenderSystem.enableScissor((int) Math.round(left * scale),
                capture.pixelHeight() - (int) Math.round(bottom * scale),
                (int) Math.round(guiWidth * scale), (int) Math.round(guiHeight * scale));
    }
}
