package org.siu.fixture;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Starcatcher's data packs value two pearls at one emerald on all five releases. */
public final class SellingFixture {
    public static final String PEARL = "starcatcher:pearl";

    private SellingFixture() {}

    private static Object value(AbstractContainerMenu menu, String name) {
        try {
            Object bin = menu.getClass().getField("be").get(menu);
            return bin.getClass().getField(name).get(bin);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing selling bin property " + name, error);
        }
    }

    public static boolean sound(AbstractContainerMenu menu) {
        return (boolean) value(menu, "sound");
    }

    public static boolean halfPaid(AbstractContainerMenu menu) {
        return menu.getSlot(0).getItem().getCount() == 1 && !menu.getSlot(1).hasItem()
                && (int) value(menu, "storedValue") == 50;
    }

    public static boolean sold(AbstractContainerMenu menu) {
        var payout = menu.getSlot(1).getItem();
        return !menu.getSlot(0).hasItem() && payout.is(Items.EMERALD) && payout.getCount() == 1
                && (int) value(menu, "storedValue") == 0;
    }

    public static void restock(Player player, Item pearl) {
        if (!player.getInventory().getItem(9).isEmpty()) throw new IllegalStateException("Original pearls left over");
        player.getInventory().setItem(9, new ItemStack(pearl, 16));
    }

    private static boolean currency(AbstractContainerMenu menu, Item expected) {
        Object selected = value(menu, "currencySelected");
        try {
            return expected == null ? (boolean) selected.getClass().getMethod("isNone").invoke(selected)
                    : selected.getClass().getMethod("item").invoke(selected) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read selling bin currency", failure);
        }
    }

    public static boolean emerald(AbstractContainerMenu menu) {
        return currency(menu, Items.EMERALD) && sold(menu);
    }

    public static boolean credit(AbstractContainerMenu menu, boolean automatic) {
        return currency(menu, Items.EMERALD_BLOCK) && (boolean) value(menu, "instaSell") == automatic
                && !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem() && (int) value(menu, "storedValue") == 100;
    }

    public static boolean blockPaid(AbstractContainerMenu menu, boolean automatic, boolean defaultCurrency) {
        var stack = menu.getSlot(1).getItem();
        return currency(menu, defaultCurrency ? null : Items.EMERALD_BLOCK)
                && (boolean) value(menu, "instaSell") == automatic && !menu.getSlot(0).hasItem()
                && stack.is(Items.EMERALD_BLOCK) && stack.getCount() == 1 && (int) value(menu, "storedValue") == 0;
    }

    public static boolean collected(Player player, AbstractContainerMenu menu, Item pearl) {
        var inventory = player.getInventory();
        return inventory.countItem(pearl) == 0 && inventory.countItem(Items.EMERALD) == 0
                && inventory.countItem(Items.EMERALD_BLOCK) == 1 && menu.getCarried().isEmpty()
                && !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()
                && (int) value(menu, "storedValue") == 0 && !(boolean) value(menu, "instaSell") && currency(menu, null);
    }
}
