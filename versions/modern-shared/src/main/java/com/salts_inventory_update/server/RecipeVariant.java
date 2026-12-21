package com.salts_inventory_update.server;

import java.util.Comparator;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Native item identity and slot write semantics for recipe placement. */
final class RecipeVariant {
    static final Comparator<RecipeVariant> COMPARATOR = Comparator
        .comparing((RecipeVariant key) -> BuiltInRegistries.ITEM.getKey(key.stack.getItem()).toString())
        .thenComparingInt(RecipeVariant::hashCode)
        .thenComparing(key -> key.stack.toString());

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
        return ItemStack.isSameItemSameComponents(first, second);
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof RecipeVariant variant && matches(variant.stack);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(stack);
    }

    static void write(Slot slot, ItemStack stack) {
        ItemStack current = slot.getItem();
        if (ItemStack.matches(current, stack)) return;
        slot.setByPlayer(stack.copy(), current.copy());
        slot.setChanged();
    }
}
