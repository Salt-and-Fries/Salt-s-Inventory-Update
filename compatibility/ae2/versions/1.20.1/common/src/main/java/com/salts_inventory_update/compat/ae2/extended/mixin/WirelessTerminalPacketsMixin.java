package com.salts_inventory_update.compat.ae2.extended.mixin;

import com.salts_inventory_update.compat.ae2.nativeview.AEWindow;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "de.mari_023.ae2wtlib.networking.ClientNetworkManager", remap = false)
public abstract class WirelessTerminalPacketsMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private static void salts$chooseTerminal(@Coerce Object packet, CallbackInfo ci) {
        if (AEWindow.routeTerminalChoice(packet)) ci.cancel();
    }
}
