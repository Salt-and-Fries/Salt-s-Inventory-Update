package com.salts_inventory_update.compat.dimstorage.mixin;

import com.salts_inventory_update.compat.nativewindows.DimPermissions;
import edivad.dimstorage.network.to_server.UpdateDimChest;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "edivad.dimstorage.network.to_server.UpdateDimChest", remap = false)
abstract class ChestSettingsMixin {
    @Inject(method = "handle", at = @At("HEAD"), cancellable = true, require = 1)
    private static void siu$checkFrequency(UpdateDimChest packet, IPayloadContext context, CallbackInfo callback) {
        if (!(context.player() instanceof ServerPlayer player)
                || !DimPermissions.mayEdit(player, true, packet.pos(), packet.freq())) callback.cancel();
    }
}
