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
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.AbstractContainerMenu;

@Pseudo
@Mixin(targets = "org.cyclops.integratedterminals.core.terminalstorage.TerminalStorageTabIngredientComponentItemStackCraftingCommon", remap = false)
abstract class TerminalRecipeMixin {
    @WrapOperation(method = {"updateCraftingResult"}, at = {
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/PacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V"),
            @At(value = "INVOKE", target = "Lorg/cyclops/cyclopscore/network/IPacketHandler;sendToPlayer(Lorg/cyclops/cyclopscore/network/PacketBase;Lnet/minecraft/server/level/ServerPlayer;)V")
    }, require = 1, allow = 1)
    private void siu$gridResult(@Coerce Object handler, PacketBase<?> packet, ServerPlayer player, Operation<Void> send,
                                @Local(argsOnly = true) AbstractContainerMenu menu) {
        if (menu instanceof CyclopsUpdates.Listener listener && listener.siu$viewer() != null)
            listener.siu$viewer().send(player, packet);
        else send.call(handler, packet, player);
    }
}
