package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** EMI calls these from both container mixins and loader render events. */
@Pseudo
@Mixin(targets = "dev.emi.emi.screen.EmiScreenManager", remap = false)
public abstract class HostedEmiOverlayMixin {
    @Inject(method = {"drawBackground", "render", "drawForeground"},
            at = @At("HEAD"), cancellable = true, require = 3)
    private static void salts$skipHostedOverlay(CallbackInfo ci) {
        if (DesktopClientApi.isRenderingHostedScreen()) ci.cancel();
    }
}
