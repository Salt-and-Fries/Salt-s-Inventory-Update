package com.salts_inventory_update.internal.desktop;

import net.minecraft.world.inventory.AbstractContainerMenu;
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
}
