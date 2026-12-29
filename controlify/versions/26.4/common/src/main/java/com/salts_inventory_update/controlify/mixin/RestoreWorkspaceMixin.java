package com.salts_inventory_update.controlify.mixin;

import com.salts_inventory_update.controlify.input.ControlifyInputBridge;
import dev.isxander.controlify.impl.ingame.InGameInputHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = InGameInputHandler.class, remap = false)
public abstract class RestoreWorkspaceMixin {
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void saltsControlify$restore(CallbackInfo callback) {
        ControlifyInputBridge.restoreBeforeGameplayInput();
    }
}
