package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ModularBeeWindow;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.glodblock.github.modularbees.client.gui.MBBaseGui", remap = false)
abstract class ModularBeeActionMixin {
    @Inject(method = "sendAction", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$filter(String action, Object[] args, CallbackInfo ci) {
        if (ModularBeeWindow.send((AbstractContainerScreen<?>) (Object) this, action, args)) ci.cancel();
    }
}
