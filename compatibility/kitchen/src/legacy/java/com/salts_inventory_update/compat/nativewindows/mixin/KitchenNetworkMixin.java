package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.KitchenSessions;
import com.salts_inventory_update.compat.nativewindows.MarketSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"net.blay09.mods.balm.forge.network.ForgeBalmNetworking",
        "net.blay09.mods.balm.fabric.network.FabricBalmNetworking"}, remap = false)
abstract class KitchenNetworkMixin {
    @Inject(method = "sendTo", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$kitchen(Player recipient, Object packet, CallbackInfo ci) {
        if (recipient instanceof ServerPlayer server && packet.getClass().getName()
                .startsWith("net.blay09.mods.cookingforblockheads.network.message.")
                && KitchenSessions.route(server, packet)) ci.cancel();
        if (recipient instanceof ServerPlayer server && packet.getClass().getName()
                .equals("net.blay09.mods.farmingforblockheads.network.MarketListMessage")
                && MarketSessions.route(server, packet)) ci.cancel();
    }
}
