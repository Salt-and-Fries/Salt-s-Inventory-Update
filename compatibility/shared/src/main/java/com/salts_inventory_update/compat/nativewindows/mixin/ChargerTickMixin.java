package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** EP pauses distribution while editing the charger's battery inventory.
 * A desktop session is not installed as player.containerMenu between clicks. */
@Pseudo
@Mixin(targets = "me.jddev0.ep.item.InventoryChargerItem", remap = false)
abstract class ChargerTickMixin {
    @Inject(method = "distributeEnergy", at = @At("HEAD"), cancellable = true)
    private void salts$pauseDistribution(CallbackInfo ci, @Local(argsOnly = true) Inventory inventory) {
        if (DesktopSessions.hasOpenSessionMatching(inventory.player,
                menu -> menu.getClass().getName().equals("me.jddev0.ep.screen.InventoryChargerMenu"))) ci.cancel();
    }
}
