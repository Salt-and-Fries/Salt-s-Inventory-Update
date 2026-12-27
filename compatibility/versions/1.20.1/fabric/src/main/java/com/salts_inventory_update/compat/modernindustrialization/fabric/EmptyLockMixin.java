package com.salts_inventory_update.compat.modernindustrialization.fabric;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationPackets;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "aztech.modern_industrialization.machines.components.CrafterComponent", remap = false)
abstract class EmptyLockMixin {
    /** The input comparison constructs an ItemStack before testing the lock.
     * Use an empty sample for an unlocked cell and leave the actual lock untouched. */
    @ModifyExpressionValue(method = "lockRecipe", at = @At(value = "INVOKE", ordinal = 0,
            target = "Laztech/modern_industrialization/inventory/ConfigurableItemStack;getLockedInstance()Ljava/lang/Object;"),
            require = 1, allow = 1)
    private Object siu$emptySample(Object item) {
        return item == null && ModernIndustrializationPackets.inDesktopAction() ? Items.AIR : item;
    }
}
