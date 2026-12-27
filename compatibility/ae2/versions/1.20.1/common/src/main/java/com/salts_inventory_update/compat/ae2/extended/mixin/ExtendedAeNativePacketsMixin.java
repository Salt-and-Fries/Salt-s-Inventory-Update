package com.salts_inventory_update.compat.ae2.extended.mixin;

import appeng.core.sync.BasePacket;
import com.salts_inventory_update.compat.ae2.nativeview.NativeMenuPacketScope;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
// AE2 15 uses a concrete NetworkHandler on Forge and an interface on Fabric.
@Mixin(targets = "appeng.core.sync.network.ClientNetworkHandler", remap = false)
public abstract class ExtendedAeNativePacketsMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void siu$native(BasePacket packet, CallbackInfo ci) {
        if (NativeMenuPacketScope.routeDirect(packet)) ci.cancel();
    }
}
