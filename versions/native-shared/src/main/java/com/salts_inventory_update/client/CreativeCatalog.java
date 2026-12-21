package com.salts_inventory_update.client;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;

import net.minecraft.world.item.ItemStack;

/** Copy only the stacks leaving the native catalog. No tab or search results survive a refresh. */
final class CreativeCatalog {
    private CreativeCatalog() {}

    static ItemStack copyAt(Collection<ItemStack> items, int index) {
        return at(items, index).next().copy();
    }

    static ItemStack[] copyViewport(Collection<ItemStack> items, int first, int capacity) {
        ItemStack[] visible = new ItemStack[Math.min(capacity, items.size() - first)];
        Iterator<ItemStack> cursor = at(items, first);
        for (int i = 0; i < visible.length; i++) visible[i] = cursor.next().copy();
        return visible;
    }

    // Native category tabs can use ordered sets. Walk to the first visible entry once.
    private static Iterator<ItemStack> at(Collection<ItemStack> items, int first) {
        if (items instanceof List<ItemStack> list) return list.listIterator(first);
        Iterator<ItemStack> cursor = items.iterator();
        for (int i = 0; i < first; i++) cursor.next();
        return cursor;
    }
}
