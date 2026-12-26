package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.compat.nativewindows.CraftingGridActions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Leave the publisher's matrix untouched outside a hosted AE2 crafting command. */
@Pseudo
@Mixin(targets = "net.blay09.mods.craftingtweaks.api.CraftingGrid", remap = false)
interface CraftingTweaksMatrixMixin {
    @Inject(method = "getCraftingMatrix", at = @At("HEAD"), cancellable = true, require = 1, remap = false)
    private void siu$terminal(Player player, AbstractContainerMenu menu, CallbackInfoReturnable<Container> result) {
        if (!(player instanceof ServerPlayer)) return;
        var inventory = CraftingGridActions.activeMatrix(menu);
        if (inventory != null) result.setReturnValue(inventory);
    }
}
