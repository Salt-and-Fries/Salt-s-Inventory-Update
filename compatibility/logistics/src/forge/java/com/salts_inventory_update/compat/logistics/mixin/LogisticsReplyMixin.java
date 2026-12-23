package com.salts_inventory_update.compat.logistics.mixin;

import com.salts_inventory_update.compat.logistics.LogisticsUpdates;
import me.almana.logisticsnetworks.network.payload.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.almana.logisticsnetworks.network.NetworkHandler", remap = false)
abstract class LogisticsReplyMixin {
    @Inject(method = "sendToPlayer", at = @At("HEAD"), cancellable = true)
    private static void siu$reply(ServerPlayer player, CustomPacketPayload packet, CallbackInfo ci) {
        if (LogisticsUpdates.capture(player, packet)) ci.cancel();
    }
}
