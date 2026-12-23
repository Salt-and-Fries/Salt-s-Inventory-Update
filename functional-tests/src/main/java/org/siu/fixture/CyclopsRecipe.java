package org.siu.fixture;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A single oak log travels from player slot 9 through two different Cyclops grids. */
public enum CyclopsRecipe {
    CRAFTER("evil"), TERMINAL("idnet");

    public final String prefix;

    CyclopsRecipe(String prefix) { this.prefix = prefix; }

    public Slot input(AbstractContainerMenu menu) {
        return this == CRAFTER ? menu.getSlot(0) : DynamicsFixture.craftingCell(menu, 1);
    }

    public Slot output(AbstractContainerMenu menu) {
        return this == CRAFTER ? menu.getSlot(9) : DynamicsFixture.craftingCell(menu, 0);
    }

    public static boolean planks(ItemStack stack) {
        return stack.is(Items.OAK_PLANKS) && stack.getCount() == 4;
    }
}
