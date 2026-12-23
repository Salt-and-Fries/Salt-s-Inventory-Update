package com.salts_inventory_update.compat.oritech.mixin;

import com.salts_inventory_update.compat.oritech.OritechMenus;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import rearth.oritech.block.entity.pipes.ItemFilterBlockEntity;

@Pseudo
@Mixin(targets = "rearth.oritech.client.ui.ItemFilterScreenHandler", remap = false)
abstract class ItemFilterSourceMixin implements OritechMenus.FilterSource {
    @Shadow @Final protected ItemFilterBlockEntity blockEntity;
    @Override public ItemFilterBlockEntity siuOritechFilter() { return blockEntity; }
}
