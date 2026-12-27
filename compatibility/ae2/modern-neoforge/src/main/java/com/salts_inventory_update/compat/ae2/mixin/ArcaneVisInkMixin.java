package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.style.PaletteColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Both Arcane Terminals paint half-scale Vis values on AE2's light title strip. */
@Pseudo
@Mixin(targets = "com.traverse.appliedthaumaturge.client.ArcaneTermScreen", remap = false)
abstract class ArcaneVisInkMixin {
    @ModifyArg(method = "updateBeforeRender", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/chat/MutableComponent;withColor(I)Lnet/minecraft/network/chat/MutableComponent;"),
            index = 0, require = 2)
    private int siu$visInk(int color) {
        var screen = (AEBaseScreen<?>)(Object)this;
        if (!screen.isDesktopHosted()) return color;
        var style = screen.getStyle();
        if ((style.getColor(PaletteColor.DEFAULT_TEXT_COLOR).toARGB() & 0xffffff) != 0x413f54
                || (style.getColor(PaletteColor.MUTED_TEXT_COLOR).toARGB() & 0xffffff) != 0x878fa5
                || (style.getColor(PaletteColor.ERROR).toARGB() & 0xffffff) != 0xce2401) return color;
        return switch (color) {
            case 0xc0ffff -> 0x144956; // price
            case 0x6e6eee -> 0x293687; // available
            case 0xee6e6e -> 0x8e1b27; // insufficient
            default -> color;
        };
    }
}
