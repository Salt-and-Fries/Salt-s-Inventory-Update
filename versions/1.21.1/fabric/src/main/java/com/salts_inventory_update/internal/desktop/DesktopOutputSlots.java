package com.salts_inventory_update.internal.desktop;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;

/** Output slots can publish the next result synchronously from onTake. */
public final class DesktopOutputSlots {
    private DesktopOutputSlots() {}

    public static boolean recipeResult(AbstractContainerMenu menu, Slot slot) {
        return slot instanceof ResultSlot || slot.container instanceof ResultContainer
            || menu instanceof RecipeBookMenu<?, ?> recipes && recipes.getResultSlotIndex() == slot.index;
    }

    public static boolean takeOnly(Slot slot) {
        var stack = slot.getItem();
        return !stack.isEmpty() && !slot.mayPlace(stack);
    }

    /** A matching preview is not stock. Collecting it can consume ingredients via onTake. */
    public static boolean consumesRecipe(AbstractContainerMenu menu, Slot slot) {
        return !(menu instanceof AbstractFurnaceMenu) && recipeResult(menu, slot);
    }
}
