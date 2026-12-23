package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** In Selling Bin 2.0 on 26.x the backing store retains a third card cell
 * but the menu puts the first player slot at that index. */
@Pseudo
@Mixin(targets = "com.wdiscute.sellingbin.bin.SellingBinMenu", remap = false)
public abstract class SellingBinTransferMixin {
    @Unique
    private boolean salts$noCardSlot() {
        return ((AbstractContainerMenu) (Object) this).getSlot(2).container instanceof Inventory;
    }

    // Both the source test and the start of the return range use this size.
    @ModifyExpressionValue(method = "quickMoveStack", remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/Container;getContainerSize()I"))
    private int salts$visibleCells(int size) {
        return size == 3 && salts$noCardSlot() ? 2 : size;
    }

    // An unsellable item must not be moved into the first player cell by
    // the publisher's fallback attempt to insert a currency card.
    @WrapOperation(method = "quickMoveStack", remap = false, at = @At(value = "INVOKE",
            target = "Lcom/wdiscute/sellingbin/bin/SellingBinMenu;moveItemStackTo(Lnet/minecraft/world/item/ItemStack;IIZ)Z"))
    private boolean salts$cardTarget(@org.spongepowered.asm.mixin.injection.Coerce AbstractContainerMenu menu,
                                      ItemStack stack, int from, int to, boolean reverse, Operation<Boolean> move) {
        if (from == 2 && to == 3 && salts$noCardSlot()) return false;
        return move.call(menu, stack, from, to, reverse);
    }
}
