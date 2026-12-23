package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.cyclops.CyclopsUpdates;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** The earlier editor only sends changed and removed files. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.inventory.container.ContainerTerminalScripting", remap = false)
abstract class ScriptSyncMixin {
    // The same callback is $0 in 26.2, $1 in 1.21.11 and $2 in Forge 1.20.1.
    @WrapOperation(method = {"lambda$broadcastChanges$0", "lambda$broadcastChanges$1", "lambda$broadcastChanges$2"}, at = {
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/PacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V"),
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/IPacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V")
    }, require = 2, allow = 2)
    private void siu$scriptUpdate(@Coerce Object handler, @Coerce Object packet, ServerPlayer player, Operation<Void> send) {
        var owner = ((CyclopsUpdates.Listener) this).siu$viewer();
        if (owner == null) send.call(handler, packet, player);
        else owner.send(player, packet);
    }
}
