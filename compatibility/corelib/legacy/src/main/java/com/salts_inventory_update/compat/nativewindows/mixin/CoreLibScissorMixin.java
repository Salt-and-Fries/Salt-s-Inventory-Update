package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.platform.Window;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The pose already includes the native capture translation. Core Lib converts
 * the resulting top-left coordinates to GL scissors using the display height. */
@Pseudo
@Mixin(targets = "com.supermartijn642.core.gui.ScreenUtils", remap = false)
public abstract class CoreLibScissorMixin {
    @Redirect(method = "withScissor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;getHeight()I", remap = true))
    private static int siu$coreHeight(Window window) {
        return DesktopNativeRenderTarget.current().map(DesktopNativeRenderTarget::pixelHeight).orElseGet(window::getHeight);
    }

    @Redirect(method = "withScissor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/Window;getGuiScale()D", remap = true))
    private static double siu$coreScale(Window window) {
        return DesktopNativeRenderTarget.current().map(DesktopNativeRenderTarget::guiScale).orElseGet(window::getGuiScale);
    }
}
