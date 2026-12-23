package com.salts_inventory_update.compat.nativewindows.mixin;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** These legacy overlays tint a dark plate. Replacing its alpha with the
 * overlay's lets the light SIU surround bleed through the finished panel. */
@Pseudo
@Mixin(targets = {
        "tv.soaryn.xycraft.core.ui.widget.WindowWidget",
        "tv.soaryn.xycraft.core.ui.widget.ButtonWidget",
        "tv.soaryn.xycraft.core.ui.widget.ImageWidget",
        "tv.soaryn.xycraft.core.ui.NineSlicedResource"
}, remap = false)
abstract class XyLayerBlend {
    @Inject(method = "render", at = @At("HEAD"))
    private void siu$preserveCoverage(CallbackInfo ci) {
        if (DesktopNativeRenderTarget.current().isEmpty()) return;
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }
}
