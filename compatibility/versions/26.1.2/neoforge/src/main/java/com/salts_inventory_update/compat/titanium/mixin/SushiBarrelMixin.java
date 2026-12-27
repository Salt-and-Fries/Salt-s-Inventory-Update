package com.salts_inventory_update.compat.titanium.mixin;

import com.hrznstudio.titanium.component.inventory.InventoryComponent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Titanium 4.0.19 supplies copies. Persist both the consumed bean and the combined sauce. */
@Pseudo
@Mixin(targets = "com.buuz135.sushigocrafting.tile.machinery.FermentationBarrelTile", remap = false)
abstract class SushiBarrelMixin {
    @Shadow(remap = false) @Final private InventoryComponent<?> input;
    @Shadow(remap = false) @Final private InventoryComponent<?> output;

    @WrapOperation(method = "lambda$onFinish$1", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void siu$consume(ItemStack stack, int count, Operation<Void> shrink) {
        shrink.call(stack, count);
        if (((BlockEntity) (Object) this).getLevel() instanceof ServerLevel) input.setStackInSlot(0, stack);
    }

    @WrapOperation(method = "lambda$onFinish$1", at = @At(value = "INVOKE",
            target = "Lcom/buuz135/sushigocrafting/item/AmountItem;combineStacks(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack siu$combine(ItemStack previous, ItemStack added, Operation<ItemStack> combine) {
        ItemStack result = combine.call(previous, added);
        if (result != null && ((BlockEntity) (Object) this).getLevel() instanceof ServerLevel)
            output.setStackInSlot(0, result);
        return result;
    }
}

