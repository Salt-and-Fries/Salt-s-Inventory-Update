package com.salts_inventory_update.compat.apotheosis.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.apotheosis.ApothUpdates;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The publisher renumbered its private lambda methods between releases.
 * Match the exact send instruction in these menu classes instead. */
@Pseudo
@Mixin(targets = {
    "dev.shadowsoffire.apothic_enchanting.table.ApothEnchantmentMenu",
    "dev.shadowsoffire.apothic_enchanting.table.RavenEnchantmentMenu",
    "dev.shadowsoffire.apotheosis.affix.augmenting.AugmentingMenu"
}, remap = false)
public abstract class ApothRepliesMixin {
    @WrapOperation(method = {"lambda$gatherStats$2", "lambda$gatherStats$0", "lambda$slotsChanged$1", "lambda$slotsChanged$0", "clickMenuButton"},
        at = @At(value = "INVOKE", target =
        "Lnet/neoforged/neoforge/network/PacketDistributor;sendToPlayer(Lnet/minecraft/server/level/ServerPlayer;"
        + "Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;"
        + "[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"), remap = false)
    private void siu$deliver(ServerPlayer player, CustomPacketPayload packet,
            CustomPacketPayload[] extra, Operation<Void> original) {
        if (extra.length > 0 || !ApothUpdates.capture((AbstractContainerMenu) (Object) this, player, packet))
            original.call(player, packet, extra);
    }
}
