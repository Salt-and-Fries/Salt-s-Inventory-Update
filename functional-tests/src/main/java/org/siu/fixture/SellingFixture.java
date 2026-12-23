package org.siu.fixture;

import net.minecraft.world.inventory.AbstractContainerMenu;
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
}
