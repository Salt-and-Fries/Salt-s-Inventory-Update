package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AbstractFurnaceMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Output slots can publish the next result synchronously from onTake. */
public final class DesktopOutputSlots {
    private DesktopOutputSlots() {}

    /** Only a menu opting in to oversized stacks may exceed the item's ordinary limit. */
    public static int slotCapacity(AbstractContainerMenu menu, Slot slot, ItemStack stack) {
        int allowed = DesktopMenuBindings.quickCraftMaxStackSize(menu, slot, stack);
        return Math.max(0, Math.min(allowed, slot.getMaxStackSize(stack)));
    }

    /** Controller preview and server extraction must agree about which destinations can hold the batch. */
    public static boolean fits(Player player, AbstractContainerMenu menu, ItemStack output,
                               List<Slot> targets, Predicate<Slot> active) {
        long capacity = 0;
        for (Slot slot : targets) {
            if (!active.test(slot) || slot.isFake() || DesktopMenuBindings.isVirtualSlot(menu, slot)
                || DesktopItemSourceLocks.isSlotLocked(player, slot) || !slot.mayPlace(output)) continue;
            ItemStack present = slot.getItem();
            if (!present.isEmpty() && !ItemStack.isSameItemSameComponents(present, output)) continue;
            capacity += Math.max(0, slotCapacity(menu, slot, output) - present.getCount());
            if (capacity >= output.getCount()) return true;
        }
        return false;
    }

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
