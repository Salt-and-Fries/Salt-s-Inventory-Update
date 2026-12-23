package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.KitchenReplies;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Balm can be installed on its own. Do not resolve Cooking classes for other mods. */
@Pseudo
@Mixin(targets = {
        "net.blay09.mods.balm.neoforge.network.NeoForgeBalmNetworking",
        "net.blay09.mods.balm.fabric.network.FabricBalmNetworking",
        "net.blay09.mods.balm.neoforge.network.internal.NeoForgeBalmNetworking",
        "net.blay09.mods.balm.fabric.network.internal.FabricBalmNetworking"
}, remap = false)
abstract class KitchenNetworkMixin {
    @Inject(method = "sendTo", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$kitchen(Player recipient, CustomPacketPayload packet, CallbackInfo ci) {
        if (recipient instanceof ServerPlayer server && packet.getClass().getName()
                .startsWith("net.blay09.mods.cookingforblockheads.network.message.")
                && KitchenReplies.route(server, packet)) ci.cancel();
    }
}
