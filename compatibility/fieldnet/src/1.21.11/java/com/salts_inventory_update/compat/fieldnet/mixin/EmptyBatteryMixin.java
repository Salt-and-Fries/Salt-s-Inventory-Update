package com.salts_inventory_update.compat.fieldnet.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Backport the MFFS 5.8.39 guard to 5.7.1. A powered deriver can have an
 * empty battery socket. NeoForge ItemAccess.forStack requires an item. */
@Pseudo
@Mixin(targets = "dev.su5ed.mffs.blockentity.ElectricTileEntity", remap = false)
abstract class EmptyBatteryMixin {
    @Inject(method = {"chargeItemFromSelf", "dischargeItemIntoSelf"}, at = @At("HEAD"), cancellable = true)
    private void siu$emptySocket(ItemStack stack, CallbackInfo ci) {
        if (stack.isEmpty()) ci.cancel();
    }
}
