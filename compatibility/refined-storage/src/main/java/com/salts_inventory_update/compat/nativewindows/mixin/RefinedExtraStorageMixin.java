package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.refined.RefinedUpdates;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** These two publisher messages bypass RS Platform and call NeoForge directly. */
@Pseudo
@Mixin(targets = "edivad.extrastorage.autocrafting.advancedautocrafter.AdvancedAutocrafterContainerMenu", remap = false)
abstract class RefinedExtraStorageMixin {
    @WrapOperation(method = {"broadcastChanges", "detectNameChange"}, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V",
            remap = false))
    private void siu$update(ServerPlayer player, CustomPacketPayload packet, CustomPacketPayload[] rest,
                            Operation<Void> original) {
        if (rest.length != 0 || !RefinedUpdates.send(player, packet)) original.call(player, packet, rest);
    }
}
