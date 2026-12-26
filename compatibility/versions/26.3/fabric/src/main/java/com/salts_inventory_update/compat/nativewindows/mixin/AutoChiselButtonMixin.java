package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.nativewindows.ReviewedNativeWindows;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "io.github.chiselteam.chisel.client.gui.AutoChiselScreen", remap = false)
abstract class AutoChiselButtonMixin {
    @ModifyExpressionValue(method = "mouseClicked", require = 1, allow = 1, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/input/MouseButtonEvent;button()I", remap = false))
    private int siu$templateButton(int button) {
        return ReviewedNativeWindows.chiselButton(((AbstractContainerScreen<?>) (Object) this).getMenu(), button);
    }
}
