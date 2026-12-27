package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.leclowndu93150.thaumaturge.network.ServerboundGolemPressPayload;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.thaumaturge.PressStock;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.golem.GolemBuilderScreen", remap = false)
abstract class ThaumGolemQueryMixin {
    @WrapOperation(method = {"gatherInfo", "rebuildSelection"}, at = {
            @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/network/PacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V"),
            @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/network/ClientPacketDistributor;sendToServer(Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;[Lnet/minecraft/network/protocol/common/custom/CustomPacketPayload;)V")
    }, require = 1)
    private void siu$stock(CustomPacketPayload first, CustomPacketPayload[] extra, Operation<Void> send) {
        if (first instanceof ServerboundGolemPressPayload query && extra.length == 0
                && PressStock.defer(((AbstractContainerScreen<?>)(Object)this).getMenu(), query)) return;
        send.call(first, extra);
    }
}
