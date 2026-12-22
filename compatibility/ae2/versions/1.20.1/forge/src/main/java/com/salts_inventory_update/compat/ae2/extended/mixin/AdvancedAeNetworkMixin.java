package com.salts_inventory_update.compat.ae2.extended.mixin;

import com.salts_inventory_update.compat.ae2.nativeview.AdvancedAePackets;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.pedroksl.ae2addonlib.network.NetworkHandler", remap = false)
public abstract class AdvancedAeNetworkMixin {
    @Inject(method = "sendToServer", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$action(@Coerce Object packet, CallbackInfo ci) {
        if (AdvancedAePackets.clientSend(packet)) ci.cancel();
    }

    @Inject(method = "sendTo", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$update(@Coerce Object packet, ServerPlayer player, CallbackInfo ci) {
        if (AdvancedAePackets.serverSend(packet, player)) ci.cancel();
    }
}
