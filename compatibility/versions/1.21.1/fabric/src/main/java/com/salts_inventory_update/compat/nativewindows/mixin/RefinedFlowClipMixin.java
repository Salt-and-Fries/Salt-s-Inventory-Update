package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.compat.nativewindows.NativeScissor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Flow 1.21.1 clips its resource rows against the full game window, even in an offscreen panel. */
@Pseudo
@Mixin(targets = "com.ultramega.refinedflowanalytics.screen.FlowGridScreen", remap = false)
abstract class RefinedFlowClipMixin {
    @Inject(method = "enableScissorFromGui(IIII)V", at = @At("HEAD"), cancellable = true)
    private void siu$clipRows(int x, int y, int width, int height, CallbackInfo ci) {
        var target = DesktopNativeRenderTarget.current().orElse(null);
        if (target == null) return;
        var rect = NativeScissor.pixels(target, x, y, width, height);
        RenderSystem.enableScissor(rect.getX(), rect.getY(), rect.getWidth(), rect.getHeight());
        ci.cancel();
    }
}
