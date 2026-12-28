package com.salts_inventory_update.compat.nativewindows.fabric;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class MemorySettingsReloadMixin {
    // 6.0 on Fabric 1.20.1 repeats its launch check on every font reload.
    // Keep the startup choice and the active world screen, including a carried stack.
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void siu$keepWorldScreenDuringFontReload(Screen next, CallbackInfo callback) {
        Minecraft client = (Minecraft) (Object) this;
        if (next != null && client.level != null && client.getOverlay() instanceof LoadingOverlay
                && next.getClass().getName().equals("com.memorysettings.MemoryErrorScreen")) {
            callback.cancel();
        }
    }
}
