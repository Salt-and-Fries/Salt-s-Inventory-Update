package com.salts_inventory_update.compat.ae2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.ae2.nativeview.ArmorPalette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep an exact hex or equipment color until the player changes a slider.
 * Recomputing the RGB channels from rounded HSV truncates some by one. */
@Pseudo
@Mixin(targets = "net.pedroksl.ae2addonlib.client.widgets.ColorPicker", remap = false)
abstract class ArmorColorPickerMixin implements ArmorPalette {
    @Shadow private int color;
    @Unique private boolean salts$armor;
    @Unique private int salts$rgb;
    @Unique private Object salts$exact;

    @Override public void salts$preserveRgb() {
        salts$armor = true;
    }

    @Coerce
    @ModifyExpressionValue(method = "setColor", at = @At(value = "INVOKE",
            target = "Lnet/pedroksl/ae2addonlib/util/Colors;ofRgb(I)Lnet/pedroksl/ae2addonlib/util/Colors;"))
    private Object salts$rememberRgb(@Coerce Object exact) {
        if (salts$armor) salts$exact = exact;
        return exact;
    }

    @Inject(method = "setColor", at = @At("RETURN"))
    private void salts$exactSwatch(int rgb, CallbackInfo callback) {
        if (salts$armor) color = salts$rgb = rgb | 0xff000000;
    }

    @Inject(method = "color", at = @At("HEAD"), cancellable = true)
    private void salts$exactChoice(CallbackInfoReturnable<Object> callback) {
        if (salts$exact != null && color == salts$rgb) callback.setReturnValue(salts$exact);
    }
}
