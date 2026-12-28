package com.salts_inventory_update.compat.kubejs.mixin;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.MutableDataComponentHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * In KubeJS 8.0.9 both ItemStackKJS and NeoForge's extended holder supply
 * the holder-returning kjs$self default. The JVM cannot choose one when
 * ChestMenuData.button names an icon. Resolve just that descriptor on the
 * concrete stack, preserving the publisher's covariant ItemStack method.
 */
@Mixin(ItemStack.class)
public abstract class KubeStackMixin {
    @Unique
    public MutableDataComponentHolder kjs$self() {
        return (MutableDataComponentHolder) (Object) this;
    }
}
