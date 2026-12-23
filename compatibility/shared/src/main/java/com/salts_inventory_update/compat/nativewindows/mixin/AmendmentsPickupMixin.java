package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A leased container's menu owns its contents. Let Amendments try the other hand or vanilla pickup. */
@Pseudo
@Mixin(targets = "net.mehvahdjukaar.amendments.common.HeldContainerPickup", remap = false)
abstract class AmendmentsPickupMixin {
    @Inject(method = "insertIntoHandItem", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private static void siu$skipLeasedHand(Player player, InteractionHand hand, ItemStack pickup,
                                           CallbackInfo callback) {
        if (player instanceof ServerPlayer && DesktopItemSources.isHandLocked(player, hand)) callback.cancel();
    }
}
