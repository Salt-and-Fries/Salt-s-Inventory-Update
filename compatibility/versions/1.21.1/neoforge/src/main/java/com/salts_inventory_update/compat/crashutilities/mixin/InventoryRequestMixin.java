package com.salts_inventory_update.compat.crashutilities.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import top.theillusivec4.curios.api.CuriosApi;

/** A Curios installation with no registered slots has no inventory for this subject. */
@Pseudo
@Mixin(targets = "com.darkere.crashutils.Network.PlayerInventoryRequestMessage", remap = false)
abstract class InventoryRequestMixin {
    @ModifyExpressionValue(method = "handle", at = @At(value = "FIELD",
            target = "Lcom/darkere/crashutils/CrashUtils;curiosLoaded:Z"), require = 1, allow = 1)
    private static boolean siu$hasInventory(boolean loaded, @Local(index = 4) Player subject) {
        return loaded && subject != null && CuriosApi.getCuriosInventory(subject).isPresent();
    }
}
