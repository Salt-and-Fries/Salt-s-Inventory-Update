package org.siu.fixture;

import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Identical inputs and expected results for original and desktop Shift-clicks. */
public record FuelTransfer(String name, Item source, Item previous, int initial, int toFuel) {
    public static final int SLOT = 9;
    private static final int COUNT = 3;

    public static List<FuelTransfer> cases(String label) {
        // Vanilla directed transfers without Fuel Goes Here or its test tag.
        if (label.equals("shift-furnace")) return List.of(
                new FuelTransfer(label + "-logs", Items.BIRCH_LOG, Items.BIRCH_LOG, 4, 0),
                new FuelTransfer(label + "-coal", Items.COAL, Items.AIR, 0, COUNT));
        if (label.equals("fuel-smoker") || label.equals("fuel-blast_furnace"))
            return List.of(new FuelTransfer(label + "-coal", Items.COAL, Items.AIR, 0, COUNT));
        // Both logs smelt into charcoal. The shared fixture adds only oak to forced_fuels.
        String prefix = label.equals("fuel-furnace") ? "fuel" : label;
        return List.of(
                new FuelTransfer(prefix + "-forced", Items.OAK_LOG, Items.AIR, 0, COUNT),
                new FuelTransfer(prefix + "-normal", Items.BIRCH_LOG, Items.AIR, 0, 0),
                new FuelTransfer(prefix + "-full", Items.OAK_LOG, Items.OAK_LOG, 64, 0),
                new FuelTransfer(prefix + "-other", Items.OAK_LOG, Items.CHARCOAL, 5, 0),
                new FuelTransfer(prefix + "-merge", Items.OAK_LOG, Items.OAK_LOG, 4, COUNT),
                new FuelTransfer(prefix + "-partial", Items.OAK_LOG, Items.OAK_LOG, 62, 2));
    }

    public void seed(Player player, AbstractContainerMenu menu) {
        menu.getSlot(0).set(ItemStack.EMPTY);
        menu.getSlot(1).set(initial == 0 ? ItemStack.EMPTY : new ItemStack(previous, initial));
        // Block smelting to keep the fuel count stable while observing the transfer.
        menu.getSlot(2).set(new ItemStack(Items.DIRT));
        player.getInventory().setItem(SLOT, new ItemStack(source, COUNT));
        menu.broadcastChanges();
        player.inventoryMenu.broadcastChanges();
    }

    public boolean ready(Player player, AbstractContainerMenu menu) {
        return matches(player.getInventory().getItem(SLOT), source, COUNT)
                && menu.getSlot(0).getItem().isEmpty() && matches(menu.getSlot(1).getItem(), previous, initial)
                && matches(menu.getSlot(2).getItem(), Items.DIRT, 1);
    }

    public boolean applied(Player player, AbstractContainerMenu menu) {
        return player.getInventory().getItem(SLOT).isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && menu.getCarried().isEmpty() && matches(menu.getSlot(0).getItem(), source, COUNT - toFuel)
                && matches(menu.getSlot(1).getItem(), toFuel > 0 ? source : previous, initial + toFuel)
                && matches(menu.getSlot(2).getItem(), Items.DIRT, 1);
    }

    private static boolean matches(ItemStack stack, Item item, int count) {
        return count == 0 ? stack.isEmpty() : stack.is(item) && stack.getCount() == count;
    }
}
