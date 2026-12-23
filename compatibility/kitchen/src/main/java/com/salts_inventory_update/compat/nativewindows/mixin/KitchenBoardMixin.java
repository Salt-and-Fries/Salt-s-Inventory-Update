package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.blay09.mods.cookingforblockheads.menu.CuttingBoardMenu", remap = false)
abstract class KitchenBoardMixin {
    // The recipe has already populated the result container. For a detached board
    // let its session synchronizer observe that change instead of marking the
    // result as delivered via a vanilla packet for a different container.
    @Inject(method = "slotChangedCraftingGrid", cancellable = true, require = 1,
            at = @At(value = "INVOKE", remap = true, target =
                    "Lnet/minecraft/world/inventory/AbstractContainerMenu;setRemoteSlot(ILnet/minecraft/world/item/ItemStack;)V"))
    private static void siu$sessionResult(CallbackInfo ci, @Local(argsOnly = true) AbstractContainerMenu menu,
                                          @Local(argsOnly = true) Player player) {
        if (DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) ci.cancel();
    }
}
