package com.salts_inventory_update.compat.nativewindows;

import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

/** Client-thread scope for Enchdesc's slot-only 1.21.11 implementation. */
public final class EnchantmentHover {
    private static ItemStack current = ItemStack.EMPTY;

    private EnchantmentHover() {}

    public static <T> T with(ItemStack stack, Supplier<T> lines) {
        var previous = current;
        current = stack;
        try {
            return lines.get();
        } finally {
            current = previous;
        }
    }

    public static ItemStack fallback(ItemStack original) {
        return original.isEmpty() ? current : original;
    }
}
