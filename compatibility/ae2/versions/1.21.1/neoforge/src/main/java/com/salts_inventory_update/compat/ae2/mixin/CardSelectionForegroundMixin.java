package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** On 1.21.1 the old selector is painted from drawFG even when its slots are hidden.
 * The desktop overlay owns the replacement position map and the same native Curios panel. */
@Pseudo
@Mixin(targets = "com.ultramega.ae2importexportcard.screen.UpgradeScreen", remap = false)
public abstract class CardSelectionForegroundMixin {
    @Inject(method = "drawFG", at = @At("HEAD"), cancellable = true)
    private void salts$desktopSelection(CallbackInfo callback) {
        if (((AEBaseScreen<?>) (Object) this).isDesktopHosted()) callback.cancel();
    }
}
