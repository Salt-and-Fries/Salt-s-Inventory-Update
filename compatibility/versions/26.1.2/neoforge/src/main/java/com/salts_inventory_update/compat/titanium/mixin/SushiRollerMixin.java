package com.salts_inventory_update.compat.titanium.mixin;

import com.hrznstudio.titanium.component.inventory.InventoryComponent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Each consumer mutates a snapshot. Save it to the same recipe or spice index after the call. */
@Pseudo
@Mixin(targets = "com.buuz135.sushigocrafting.tile.machinery.RollerTile", remap = false)
abstract class SushiRollerMixin {
    @Shadow(remap = false) @Final private InventoryComponent<?> slots;
    @Shadow(remap = false) @Final private InventoryComponent<?> spices;

    @WrapOperation(method = "lambda$onClick$0", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lcom/buuz135/sushigocrafting/api/IIngredientConsumer;consume(Lcom/buuz135/sushigocrafting/api/IFoodIngredient;Lnet/minecraft/world/item/ItemStack;I)V"))
    private void siu$slots(@Coerce Object consumer, @Coerce Object ingredient, ItemStack stack, int weight,
                            Operation<Void> consume, @Local(index = 10) int slot) {
        consume.call(consumer, ingredient, stack, weight);
        if (((BlockEntity) (Object) this).getLevel() instanceof ServerLevel) slots.setStackInSlot(slot, stack);
    }

    @WrapOperation(method = "lambda$onClick$0", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lcom/buuz135/sushigocrafting/api/IIngredientConsumer;consume(Lcom/buuz135/sushigocrafting/api/IFoodIngredient;Lnet/minecraft/world/item/ItemStack;I)V"))
    private void siu$spices(@Coerce Object consumer, @Coerce Object ingredient, ItemStack stack, int weight,
                            Operation<Void> consume, @Local(index = 11) int slot) {
        consume.call(consumer, ingredient, stack, weight);
        if (((BlockEntity) (Object) this).getLevel() instanceof ServerLevel) spices.setStackInSlot(slot, stack);
    }
}

