package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Cucumber 8 draws ghost items on the global model-view stack without the
 *  translated GUI pose. The host offset is zero outside panel capture. */
@Pseudo
@Mixin(targets = "com.blakebr0.cucumber.client.render.GhostItemRenderer", remap = false)
abstract class CucumberGhostItemMixin {
    @ModifyVariable(method = "renderItemIntoGui", at = @At("HEAD"), argsOnly = true, index = 1, require = 1)
    private static int siu$panelX(int x) {
        return x + DesktopNativeRenderTarget.scissorOffset(true);
    }

    @ModifyVariable(method = "renderItemIntoGui", at = @At("HEAD"), argsOnly = true, index = 2, require = 1)
    private static int siu$panelY(int y) {
        return y + DesktopNativeRenderTarget.scissorOffset(false);
    }
}
