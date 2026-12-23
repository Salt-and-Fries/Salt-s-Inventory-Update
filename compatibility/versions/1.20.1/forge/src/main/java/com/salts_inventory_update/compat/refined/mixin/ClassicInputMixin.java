package com.salts_inventory_update.compat.refined.mixin;

import com.salts_inventory_update.compat.refined.ClassicClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.network.NetworkHandler",
        "com.ultramega.cabletiers.network.NetworkHandler",
        "com.ultramega.universalgrid.registry.ModNetworkHandler",
        "com.ultramega.rsinsertexportupgrade.network.NetworkHandler"}, remap = false)
abstract class ClassicInputMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$input(Object message, CallbackInfo ci) {
        if (ClassicClient.send(message)) ci.cancel();
    }
}
