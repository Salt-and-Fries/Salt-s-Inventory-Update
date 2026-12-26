package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.ReviewedNativeWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Two drag starts, one shared release. Leave vanilla widget dispatch untouched. */
@Pseudo
@Mixin(targets = "io.github.chiselteam.chisel.client.gui.ChiselScreen", remap = false)
abstract class ChiselDragButtonMixin {
    @ModifyExpressionValue(method = {"mouseClicked", "mouseReleased"}, require = 3, allow = 3, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/input/MouseButtonEvent;button()I", remap = false))
    private int siu$dragButton(int button) {
        return ReviewedNativeWindows.chiselButton(((AbstractContainerScreen<?>) (Object) this).getMenu(), button);
    }
}
