package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ArsLectern;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.hollingsworth.arsnouveau.common.network.Networking", remap = false)
abstract class ArsLecternReplyMixin {
    @Inject(method = "sendToPlayerClient", at = @At("HEAD"), cancellable = true, require = 1)
    private static void siu$terminal(@Coerce Object packet, ServerPlayer player, CallbackInfo callback) {
        if (ArsLectern.reply(player, packet)) callback.cancel();
    }
}
