package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.grid.AbstractCraftingGridContainerMenu;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** RS tries network storage before this fallback. Its direct inventory removal
 * skips menu slot checks, so a recipe could otherwise take its own grid.
 * For a protected ingredient use only a free copy, in RS's original order. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.RecipeMatrixContainer", remap = false)
abstract class RefinedRecipeSourceMixin {
    @Inject(method = "extractSingleItemFromPlayerInventory", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$protectRecipeSource(Player player, ItemResource ingredient, CallbackInfoReturnable<Boolean> result) {
        if (!(player instanceof ServerPlayer server)
                || !(player.containerMenu instanceof AbstractCraftingGridContainerMenu grid)
                || DesktopSessions.activeNetworkMenu(server).orElse(null) != grid
                || grid.getCraftingMatrixSlots().isEmpty()
                || grid.getCraftingMatrixSlots().get(0).container != (Object) this) return;
        var inventory = player.getInventory();
        if (!DesktopItemSources.hasLockedSourceInRange(player, 0, inventory.getContainerSize())) return;
        var requested = ingredient.toItemStack();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (!ItemStack.isSameItemSameComponents(inventory.getItem(slot), requested)
                    || DesktopItemSources.isInventorySlotLocked(player, slot)) continue;
            result.setReturnValue(!inventory.removeItem(slot, 1).isEmpty());
            return;
        }
        result.setReturnValue(false);
    }
}
