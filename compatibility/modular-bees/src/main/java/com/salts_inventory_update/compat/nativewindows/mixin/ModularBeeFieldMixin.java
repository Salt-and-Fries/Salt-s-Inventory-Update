package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.ModularBeeWindow;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.glodblock.github.modularbees.network.SMBFieldAutoUpdate", remap = false)
abstract class ModularBeeFieldMixin {
    @Shadow int id;
    @Shadow byte[] raw;

    @Inject(method = "onMessage", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$update(Player player, CallbackInfo ci) {
        if (ModularBeeWindow.update(player, id, raw)) ci.cancel();
    }
}
