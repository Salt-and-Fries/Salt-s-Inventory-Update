package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import com.salts_inventory_update.compat.ae2.nativeview.ArcaneVisPalette;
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
        return ArcaneVisPalette.ink((AEBaseScreen<?>) (Object) this, color);
    }
}
