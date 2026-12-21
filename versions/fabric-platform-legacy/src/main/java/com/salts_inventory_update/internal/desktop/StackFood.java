package com.salts_inventory_update.internal.desktop;

import net.minecraft.world.item.ItemStack;

final class StackFood {
    private StackFood() { }

    static int nutrition(ItemStack stack) {
        var food = stack.getItem().getFoodProperties();
        return food == null ? 0 : food.getNutrition();
    }
}
