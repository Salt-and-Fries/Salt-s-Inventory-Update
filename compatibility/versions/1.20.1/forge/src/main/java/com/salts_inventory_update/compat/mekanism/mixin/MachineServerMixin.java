package com.salts_inventory_update.compat.mekanism.mixin;

import com.salts_inventory_update.compat.mekanism.MachinePackets;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "mekanism.common.network.BasePacketHandler", remap = false)
abstract class MachineServerMixin {
    @Inject(method = "sendTo", at = @At("HEAD"), cancellable = true)
    private void siu$field(Object message, ServerPlayer player, CallbackInfo callback) {
        if (MachinePackets.forward(player, message)) callback.cancel();
    }
}
