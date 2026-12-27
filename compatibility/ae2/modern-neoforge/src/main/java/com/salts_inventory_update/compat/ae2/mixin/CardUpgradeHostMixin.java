package com.salts_inventory_update.compat.ae2.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** The host keeps one card for the upgrade sockets and Curios, but edits
 * inventory positions and filter contents on detached component copies.
 * A later socket change writes the host card back over those edits. */
@Pseudo
@Mixin(targets = "com.ultramega.ae2importexportcard.item.UpgradeHost", remap = false)
abstract class CardUpgradeHostMixin {
    @Shadow private ItemStack upgradeStack;

    // Use the host's card for all writes. The publisher still validates
    // the type, rebuilds the terminal contents and clamps invalid filters.
    @ModifyExpressionValue(method = {"setSelectedInventorySlots", "updateFilter"}, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/ItemContainerContents;getStackInSlot(I)Lnet/minecraft/world/item/ItemStack;"),
            require = 2)
    private ItemStack siu$editInstalledCard(ItemStack copy) {
        return upgradeStack != null && copy.getItem() == upgradeStack.getItem() ? upgradeStack : copy;
    }
}
