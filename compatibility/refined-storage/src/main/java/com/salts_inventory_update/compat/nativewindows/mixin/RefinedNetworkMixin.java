package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.refined.RefinedUpdates;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"com.refinedmods.refinedstorage.neoforge.PlatformImpl", "com.refinedmods.refinedstorage.fabric.PlatformImpl"}, remap = false)
abstract class RefinedNetworkMixin {
    @Inject(method = "sendPacketToClient", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$refinedUpdate(ServerPlayer player, CustomPacketPayload packet, CallbackInfo ci) {
        if (RefinedUpdates.send(player, packet)) ci.cancel();
    }
}
