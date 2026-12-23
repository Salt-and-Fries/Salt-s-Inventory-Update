package com.salts_inventory_update.compat.refined.mixin;

import com.salts_inventory_update.compat.refined.ClassicWindows;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.network.NetworkHandler", remap = false)
abstract class ClassicNetworkMixin {
    @Inject(method = "sendTo", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$observe(ServerPlayer player, Object message, CallbackInfo ci) {
        if (ClassicWindows.send(player, message)) ci.cancel();
    }
}
