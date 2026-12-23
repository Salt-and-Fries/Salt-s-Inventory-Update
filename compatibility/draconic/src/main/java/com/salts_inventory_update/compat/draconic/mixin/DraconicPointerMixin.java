package com.salts_inventory_update.compat.draconic.mixin;

import com.salts_inventory_update.compat.draconic.DraconicWindow;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** CodeChickenLib normally recomputes pointer positions from the OS even
 * when render() and mouseClicked() were given translated coordinates. */
@Pseudo
@Mixin(targets = "codechicken.lib.gui.modular.ModularGui", remap = false)
abstract class DraconicPointerMixin {
    @Shadow public abstract Screen getScreen();

    @Inject(method = "computeMouseX", at = @At("HEAD"), cancellable = true)
    private void siu$mouseX(CallbackInfoReturnable<Double> callback) {
        if (getScreen() instanceof DraconicWindow<?> owner) callback.setReturnValue(owner.pointerX());
    }

    @Inject(method = "computeMouseY", at = @At("HEAD"), cancellable = true)
    private void siu$mouseY(CallbackInfoReturnable<Double> callback) {
        if (getScreen() instanceof DraconicWindow<?> owner) callback.setReturnValue(owner.pointerY());
    }
}
