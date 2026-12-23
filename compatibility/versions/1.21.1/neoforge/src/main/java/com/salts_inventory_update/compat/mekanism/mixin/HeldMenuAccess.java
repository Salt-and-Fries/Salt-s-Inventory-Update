package com.salts_inventory_update.compat.mekanism.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Mekanism normally checks only the held item type. A detached window must own the same instance. */
@Pseudo
@Mixin(targets = "mekanism.common.inventory.container.item.MekanismItemContainer", remap = false)
public interface HeldMenuAccess {
    @Accessor("hand") InteractionHand siu$hand();
    @Accessor("stack") ItemStack siu$item();
}
