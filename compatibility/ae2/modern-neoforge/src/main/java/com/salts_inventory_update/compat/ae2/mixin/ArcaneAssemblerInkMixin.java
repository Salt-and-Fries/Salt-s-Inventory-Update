package com.salts_inventory_update.compat.ae2.mixin;

import appeng.client.gui.AEBaseScreen;
import com.salts_inventory_update.compat.ae2.nativeview.ArcaneVisPalette;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The assembler has one balance label. Terminals also have a price. */
@Pseudo
@Mixin(targets = "com.traverse.appliedthaumaturge.client.ArcaneAssemblerScreen", remap = false)
abstract class ArcaneAssemblerInkMixin {
    @ModifyArg(method = "updateBeforeRender", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/network/chat/MutableComponent;withColor(I)Lnet/minecraft/network/chat/MutableComponent;"),
            index = 0, require = 1)
    private int siu$visInk(int color) {
        return ArcaneVisPalette.ink((AEBaseScreen<?>) (Object) this, color);
    }
}
