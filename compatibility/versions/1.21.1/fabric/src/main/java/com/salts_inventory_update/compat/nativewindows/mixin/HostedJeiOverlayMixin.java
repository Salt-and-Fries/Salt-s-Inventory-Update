package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep JEI's screen layout and both overlay passes out of nested container renders. */
@Pseudo
@Mixin(targets = "mezz.jei.gui.events.GuiEventHandler", remap = false)
public abstract class HostedJeiOverlayMixin {
    // JEI 19 changed its render callbacks twice within the 1.21.1 release line.
    @Inject(method = {"updateForScreenRender", "drawForScreenBackground", "drawForScreenForeground",
            "drawForContainerScreen", "drawForScreen", "onDrawForeground", "onDrawScreenPost"},
            at = @At("HEAD"), cancellable = true, require = 2)
    private void salts$skipHostedOverlay(CallbackInfo ci) {
        if (DesktopClientApi.isRenderingHostedScreen()) ci.cancel();
    }
}
