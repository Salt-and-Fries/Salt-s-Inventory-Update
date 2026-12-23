package com.salts_inventory_update.compat.draconic.mixin;

import com.brandon3055.draconicevolution.inventory.DraconiumChestMenu;
import com.salts_inventory_update.compat.draconic.DraconicMachines;
import com.salts_inventory_update.compat.draconic.DraconiumChest;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Prevent CCL from consuming the recipe when only part of the output fits. */
@Pseudo
@Mixin(targets = "codechicken.lib.inventory.container.modular.ModularGuiContainerMenu", remap = false)
abstract class DraconicResultMixin {
    @Inject(method = {"quickMoveStack", "m_7648_"}, at = @At("HEAD"), cancellable = true)
    private void siu$completeOutput(Player player, int slot, CallbackInfoReturnable<ItemStack> callback) {
        if ((Object) this instanceof DraconiumChestMenu menu && slot >= 0 && slot < menu.slots.size()
                && menu.getSlot(slot) == menu.craftResultSlot
                && menu.player == player && DraconicMachines.viewing(player, menu.tile)
                && !DraconiumChest.canMoveResult(menu)) callback.setReturnValue(ItemStack.EMPTY);
    }
}
