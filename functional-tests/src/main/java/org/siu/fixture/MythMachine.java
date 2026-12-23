package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Legal materials for every Ice and Fire CE station. Never start the
 * dragon forge with arbitrary fuel or put a generic block on the podium. */
public final class MythMachine {
    private MythMachine() {}

    public static void supply(String machine, Container storage, Function<String, Item> lookup) {
        if (machine.equals("iceandfire:lectern")) {
            storage.setItem(0, new ItemStack(lookup.apply("iceandfire:bestiary")));
            storage.setItem(1, new ItemStack(lookup.apply("iceandfire:manuscript"), 6));
        } else if (machine.equals("iceandfire:podium_oak")) {
            storage.setItem(0, new ItemStack(lookup.apply("iceandfire:dragonegg_red")));
        } else {
            storage.setItem(0, new ItemStack(Items.IRON_INGOT, 3));
        }
        storage.setChanged();
    }
}
