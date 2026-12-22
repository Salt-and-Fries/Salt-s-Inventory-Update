package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.compat.mekanism.MekanismMachines;
import mekanism.common.network.to_client.container.PacketUpdateContainer;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets = "mekanism.common.inventory.container.MekanismContainer", remap = false)
abstract class MachineMenuMixin {
    // Mekanism bypasses the vanilla synchronizer for both snapshots and deltas.
    @Redirect(method = {"broadcastChanges", "sendInitialDataToRemote"}, require = 2, at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"))
    private void siu$sync(ServerPlayer player, CustomPacketPayload first, CustomPacketPayload... additional) {
        if (first instanceof PacketUpdateContainer fields
                && MekanismMachines.forward(player, (AbstractContainerMenu) (Object) this, fields)) {
            for (var payload : additional) PacketDistributor.sendToPlayer(player, payload);
        } else PacketDistributor.sendToPlayer(player, first, additional);
    }
}
