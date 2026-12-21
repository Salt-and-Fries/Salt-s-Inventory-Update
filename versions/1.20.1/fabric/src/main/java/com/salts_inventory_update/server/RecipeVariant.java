package com.salts_inventory_update.server;

import java.util.Comparator;

import com.salts_inventory_update.internal.GameRegistries;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Native item identity and slot write semantics for recipe placement. */
final class RecipeVariant {
    static final Comparator<RecipeVariant> COMPARATOR = Comparator
        .comparingInt((RecipeVariant key) -> GameRegistries.ITEM.getId(key.stack.getItem()))
        .thenComparing(key -> key.stack.hasTag() ? key.stack.getTag().toString() : "");

    private final ItemStack stack;

    RecipeVariant(ItemStack stack) {
        this.stack = stack.copyWithCount(1);
    }

    ItemStack withCount(int count) {
        return stack.copyWithCount(count);
    }

    boolean matches(ItemStack other) {
        return same(stack, other);
    }

    static boolean same(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameTags(first, second);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RecipeVariant variant && matches(variant.stack);
    }

    @Override
    public int hashCode() {
        return 31 * stack.getItem().hashCode() + java.util.Objects.hashCode(stack.getTag());
    }

    static void write(Slot slot, ItemStack stack) {
        ItemStack current = slot.getItem();
        if (ItemStack.matches(current, stack)) return;
        slot.setByPlayer(stack.copy());
        slot.setChanged();
    }
}
