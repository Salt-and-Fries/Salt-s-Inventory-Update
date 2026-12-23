package com.salts_inventory_update.compat.cyclops.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.cyclops.CyclopsUpdates;
import net.minecraft.server.level.ServerPlayer;
import org.cyclops.cyclopscore.network.PacketBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** File broadcasts, two rename updates and syntax feedback. */
@Pseudo
@Mixin(targets = "org.cyclops.integratedscripting.inventory.container.ContainerTerminalScripting", remap = false)
abstract class ScriptSyncMixin {
    @WrapOperation(method = {"checkActiveScriptSyntax", "renameServerScript",
            "lambda$broadcastChanges$0", "lambda$broadcastChanges$1"}, at = {
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/PacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V"),
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/IPacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V")
    }, require = 5, allow = 5)
    private void siu$scriptUpdate(@Coerce Object handler, PacketBase<?> packet, ServerPlayer player, Operation<Void> send) {
        var owner = ((CyclopsUpdates.Listener) this).siu$viewer();
        if (owner == null) send.call(handler, packet, player);
        else owner.send(player, packet);
    }
}
