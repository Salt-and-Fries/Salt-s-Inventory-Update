package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** REI's Architectury container callbacks invoke both passes of the screen overlay. */
@Pseudo
@Mixin(targets = "me.shedaniel.rei.impl.client.gui.ScreenOverlayImpl", remap = false)
public abstract class HostedReiOverlayMixin {
    // render is Renderable.render (method_25394 in Fabric intermediary mappings).
    @Inject(method = {"render", "method_25394", "lateRender"},
            at = @At("HEAD"), cancellable = true, require = 2)
    private void salts$skipHostedOverlay(CallbackInfo ci) {
        if (DesktopClientApi.isRenderingHostedScreen()) ci.cancel();
    }
}
