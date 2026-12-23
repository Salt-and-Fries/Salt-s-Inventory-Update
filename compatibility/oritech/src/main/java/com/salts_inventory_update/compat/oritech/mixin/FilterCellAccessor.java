package com.salts_inventory_update.compat.oritech.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Distinguish a live sample from the decorative well beneath it. */
@Pseudo
@Mixin(targets = "rearth.oritech.client.ui.ItemFilterScreen$FilterSlotWidget", remap = false)
public interface FilterCellAccessor {
    @Accessor("index") int siuOritechFilterIndex();
}
