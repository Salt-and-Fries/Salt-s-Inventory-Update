package com.salts_inventory_update.compat.logistics.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.logistics.LogisticsUpdates;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = {"me.almana.logisticsnetworks.network.ServerPayloadHandler",
        "me.almana.logisticsnetworks.menu.NodeMenu"}, remap = false)
abstract class LogisticsReplyMixin {
    @WrapOperation(method = {"sendAvailableNetworkListToClient", "sendNetworkLabels",
            "lambda$handleRequestChannelList$56", "lambda$handleRequestChannelList$0",
            "lambda$handleScanAttachedStorage$43", "lambda$handleScanAttachedStorage$0",
            "lambda$handleRequestStorageUpgradeCatalog$0"},
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"), remap = false)
    private static void siu$reply(ServerPlayer player, CustomPacketPayload packet, CustomPacketPayload[] extra,
                                  Operation<Void> original) {
        if (extra.length != 0 || !LogisticsUpdates.capture(player, packet)) original.call(player, packet, extra);
    }
}
