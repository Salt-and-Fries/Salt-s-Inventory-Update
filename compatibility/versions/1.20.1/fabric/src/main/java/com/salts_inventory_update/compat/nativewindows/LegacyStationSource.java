package com.salts_inventory_update.compat.nativewindows;

import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;

/** Forge's Curios shortcut calls the equipped stack's use method but reports MAIN_HAND. */
public final class LegacyStationSource {
    private static final ThreadLocal<ItemStack> EQUIPPED = new ThreadLocal<>();

    private LegacyStationSource() {}

    public static <T> T use(ItemStack equipped, Supplier<T> use) {
        var previous = EQUIPPED.get();
        EQUIPPED.set(equipped);
        try {
            return use.get();
        } finally {
            if (previous == null) EQUIPPED.remove();
            else EQUIPPED.set(previous);
        }
    }

    public static ItemStack original(ItemStack held) {
        var equipped = EQUIPPED.get();
        return equipped == null ? held : equipped;
    }
}
