package com.salts_inventory_update.compat.nativewindows.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** OptionScreen reserves 16 pixels at either end when wrapping but starts each line
 * on the left border. Leave adjusted origins, the background and the buttons alone. */
@Pseudo
@Mixin(targets = "dan200.computercraft.client.gui.OptionScreen", remap = false)
abstract class ComputerOptionInsetMixin {
    @Shadow private int x;

    @Group(name = "siuOptionText", min = 1, max = 1)
    @ModifyArg(method = "render", index = 2, require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V"))
    private int siu$optionText(int left) {
        return siu$inset(left);
    }

    @Group(name = "siuOptionText", min = 1, max = 1)
    @ModifyArg(method = "method_25394", index = 2, require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/class_332;method_51430(Lnet/minecraft/class_327;Lnet/minecraft/class_5481;IIIZ)V"))
    private int siu$intermediaryOptionText(int left) {
        return siu$inset(left);
    }

    @Group(name = "siuOptionText", min = 1, max = 1)
    @ModifyArg(method = "extractRenderState", index = 2, require = 0, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)V"))
    private int siu$extractedOptionText(int left) {
        return siu$inset(left);
    }

    private int siu$inset(int left) {
        return left == x ? left + 16 : left;
    }
}
