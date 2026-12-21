package com.salts_inventory_update.internal.desktop;

import net.minecraft.world.item.ItemStack;

final class StackFood {
    private StackFood() { }

    static int nutrition(ItemStack stack) {
        // Forge lets food depend on stack data. Sorting has no consuming entity.
        var food = stack.getFoodProperties(null);
        return food == null ? 0 : food.getNutrition();
    }
}
