package com.salts_inventory_update.compat.drawers.mixin;

import com.buuz135.functionalstorage.client.gui.ArmoryCabinetScreen;
import com.salts_inventory_update.compat.drawers.ArmoryClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Preserve native filtering and hit testing. Replace only the outbound button
 * sequence (clear + one append per character + scroll) on a hosted cabinet. */
@Pseudo
@Mixin(targets = "com.buuz135.functionalstorage.client.gui.ArmoryCabinetScreen", remap = false)
abstract class ArmoryScreenMixin {
    @Inject(method = "syncQuery", at = @At("HEAD"), cancellable = true)
    private void siu$filter(String query, CallbackInfo ci) {
        if (ArmoryClient.query((ArmoryCabinetScreen) (Object) this, query)) ci.cancel();
    }

    @Inject(method = "syncScroll", at = @At("HEAD"), cancellable = true)
    private void siu$scroll(CallbackInfo ci) {
        if (ArmoryClient.scroll((ArmoryCabinetScreen) (Object) this)) ci.cancel();
    }
}
