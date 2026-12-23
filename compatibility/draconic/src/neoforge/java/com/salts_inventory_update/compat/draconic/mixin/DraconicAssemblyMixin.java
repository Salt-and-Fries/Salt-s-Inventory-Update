package com.salts_inventory_update.compat.draconic.mixin;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** The builder can outlive the initiating menu. Recheck the actual stack when
 * DE removes each block, allowing equal but unlocked inventory stacks. */
@Pseudo
@Mixin(targets = "com.brandon3055.draconicevolution.lib.MultiBlockBuilder", remap = false)
abstract class DraconicAssemblyMixin {
    @Shadow(remap = false) @Final private Player player;

    @Redirect(method = "extractPart", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/items/IItemHandler;extractItem(IIZ)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack siu$availablePart(IItemHandler inventory, int slot, int count, boolean simulate) {
        var source = inventory.getStackInSlot(slot);
        var cells = player.getInventory();
        for (int i = 0; i < cells.getContainerSize(); i++) {
            if (source == cells.getItem(i) && DesktopItemSources.isInventorySlotLocked(player, i)) return ItemStack.EMPTY;
        }
        return inventory.extractItem(slot, count, simulate);
    }
}
