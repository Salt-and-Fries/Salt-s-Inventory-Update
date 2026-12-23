package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.compat.mekanism.MachinePayloads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mekanism.common.network.BasePacketHandler", remap = false)
abstract class MachineClientMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true)
    private void siu$control(Object message, CallbackInfo callback) {
        if (MachinePayloads.send(message)) callback.cancel();
    }
}
