package com.salts_inventory_update.compat.crashutilities.mixin;

import java.util.Optional;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** 10.0.1 without Curios. Keep the original live-player check and the single server save. */
@Pseudo
@Mixin(targets = "com.darkere.crashutils.Screens.PlayerInvContainer", remap = false)
abstract class OfflineInventoryMixin {
    // The publisher put the entire offline save behind this optional lookup's guard.
    // Enter that branch in removed only. The mod's actual Curios flag stays false.
    @Redirect(method = "removed", at = @At(value = "FIELD",
            target = "Lcom/darkere/crashutils/CrashUtils;curiosLoaded:Z"), require = 1, allow = 1)
    private boolean siu$allowOfflineSave() { return true; }

    // The following instruction discards this Optional. No capability is needed to save inventory.
    @Redirect(method = "removed", at = @At(value = "INVOKE",
            target = "Ltop/theillusivec4/curios/api/CuriosApi;getCuriosInventory(Lnet/minecraft/world/entity/LivingEntity;)Ljava/util/Optional;"),
            require = 1, allow = 1)
    private Optional<?> siu$withoutCurios(LivingEntity subject) { return Optional.empty(); }
}
