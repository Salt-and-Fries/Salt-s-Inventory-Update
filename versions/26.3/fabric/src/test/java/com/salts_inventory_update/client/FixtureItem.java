package com.salts_inventory_update.client;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

// Headless tests have no world-loaded components. Keep fixture components off the global registry.
final class FixtureItem extends Holder.Reference<Item> {
    FixtureItem(Item item, int capacity) {
        super(Type.STAND_ALONE, BuiltInRegistries.ITEM, BuiltInRegistries.ITEM.getResourceKey(item).orElseThrow(), item);
        bindComponents(DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, capacity).build());
    }
}
