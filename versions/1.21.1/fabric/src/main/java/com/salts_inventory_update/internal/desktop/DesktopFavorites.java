package com.salts_inventory_update.internal.desktop;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** The marker travels with the real stack across slots, saves, and container owners.
 * Vanilla component equality also prevents merging protected and ordinary stock. */
public final class DesktopFavorites {
    private static final String KEY = "salts_inventory_update:favorite";

    private DesktopFavorites() {}

    public static boolean isFavorite(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        return !stack.isEmpty() && data != null && data.contains(KEY);
    }

    /** Book placement first clears the entire grid, including unused cells around a small recipe. */
    public static boolean hasProtectedInput(RecipeBookMenu<?, ?> menu) {
        for (int i = 0; i < menu.getSize(); i++) {
            if (menu.shouldMoveToInventory(i) && isFavorite(menu.getSlot(i).getItem())) return true;
        }
        return false;
    }

    public static ItemStack toggled(ItemStack source) {
        if (source.isEmpty()) return ItemStack.EMPTY;
        var result = source.copy();
        var tag = result.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains(KEY)) tag.remove(KEY);
        else tag.putBoolean(KEY, true);
        if (tag.isEmpty()) result.remove(DataComponents.CUSTOM_DATA);
        else result.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return result;
    }
}
