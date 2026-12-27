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

/** Write back the consumed fuel snapshot. The publisher already handles container remainders. */
@Pseudo
@Mixin(targets = "com.buuz135.sushigocrafting.tile.machinery.RiceCookerTile", remap = false)
abstract class SushiCookerMixin {
    @Shadow(remap = false) @Final private InventoryComponent<?> fuel;

    @WrapOperation(method = "canStart", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void siu$consume(ItemStack stack, int count, Operation<Void> shrink) {
        shrink.call(stack, count);
        if (((BlockEntity) (Object) this).getLevel() instanceof ServerLevel) fuel.setStackInSlot(0, stack);
    }
}

