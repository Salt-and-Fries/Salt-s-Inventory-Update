package com.salts_inventory_update.compat.enderio.mixin;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

@Pseudo
@Mixin(targets = {"com.enderio.base.common.menu.ItemFilterMenu", "com.enderio.base.common.menu.FluidFilterMenu",
        "com.enderio.base.common.menu.EntityFilterMenu"}, remap = false)
public interface FilterSourceAccess {
    @Accessor("stack") ItemStack siu$filterSource();
}
