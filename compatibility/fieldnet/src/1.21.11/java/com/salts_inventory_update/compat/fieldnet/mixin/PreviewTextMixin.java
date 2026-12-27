package com.salts_inventory_update.compat.fieldnet.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Routers 1.3.0 passes two RGB validation colours to the ARGB editor. */
@Pseudo
@Mixin(targets = "com.benbenlaw.routers.screen.ConfigScreen", remap = false)
abstract class PreviewTextMixin {
    @ModifyArg(method = "onSearchChanged", index = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/EditBox;setTextColor(I)V"))
    private int siu$previewInk(int color) {
        return color == 0x00ff00 || color == 0xff5555 ? color | 0xff000000 : color;
    }
}
