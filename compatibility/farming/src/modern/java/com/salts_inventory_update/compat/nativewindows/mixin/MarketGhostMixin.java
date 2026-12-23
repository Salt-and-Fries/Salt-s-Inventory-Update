package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.MarketSessions;
import net.blay09.mods.farmingforblockheads.network.MarketPlaceRecipeMessage;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.blay09.mods.farmingforblockheads.network.MarketPlaceRecipeMessage", remap = false)
abstract class MarketGhostMixin {
    @Inject(method = "handle", cancellable = true, require = 1,
            at = @At(value = "NEW", remap = true, target = "net/minecraft/network/protocol/game/ClientboundPlaceGhostRecipePacket"))
    private static void siu$missingPayment(ServerPlayer player, MarketPlaceRecipeMessage message, CallbackInfo ci) {
        if (MarketSessions.ghost(player, message)) ci.cancel();
    }
}
