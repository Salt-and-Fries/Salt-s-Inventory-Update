package com.salts_inventory_update.compat.dimstorage.mixin;

import com.salts_inventory_update.compat.nativewindows.DimPermissions;
import edivad.dimstorage.network.packet.UpdateDimBase;
import edivad.dimstorage.network.packet.UpdateDimChest;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {
        "edivad.dimstorage.network.packet.UpdateDimChest",
        "edivad.dimstorage.network.packet.UpdateDimTank"
}, remap = false)
abstract class DimSettingsMixin extends UpdateDimBase {
    private DimSettingsMixin(FriendlyByteBuf buffer) { super(buffer); }

    @Inject(method = "customHandle", at = @At("HEAD"), cancellable = true, require = 1)
    private void siu$checkFrequency(Level level, ServerPlayer player, CallbackInfo callback) {
        if (level != player.level() || !DimPermissions.mayEdit(player, (Object) this instanceof UpdateDimChest, pos, freq))
            callback.cancel();
    }
}
