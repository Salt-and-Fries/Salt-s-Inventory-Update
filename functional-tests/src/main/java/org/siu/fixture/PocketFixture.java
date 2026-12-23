package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared held-item sequence for the real screen and the hosted one.
 * Index 11 is the last visible cell after a one-row scroll, not a physical Slot. */
public final class PocketFixture {
    private PocketFixture() {}

    public static void seed(Player player) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 12));
    }

    public record Action(String name, int x, int y, int button, int carried, int index, int stored, boolean capture) {
        public boolean inventory() { return x == 0; }

        public boolean matches(AbstractContainerMenu menu, ItemStack cursor) {
            return iron(cursor, carried) && iron(stack(menu, index), stored);
        }
    }

    public static List<Action> actions(String label) {
        boolean scroll = label.equals("pocket-4");
        if (!scroll && !label.equals("pocket-1")) return List.of();
        int index = scroll ? 11 : 0;
        int x = scroll ? 133 : 25, y = scroll ? 75 : 37;
        var result = new ArrayList<Action>();
        if (scroll) result.add(new Action(label + "-down", 160, 74, 0, 0, index, 0, true));
        result.add(new Action(label + "-take", 0, 0, 0, 12, index, 0, false));
        result.add(new Action(label + "-load", x, y, 0, 0, index, 12, true));
        result.add(new Action(label + "-split", x, y, 1, 6, index, 6, false));
        result.add(new Action(label + "-one", x, y, 1, 5, index, 7, false));
        result.add(new Action(label + "-return", 0, 0, 0, 0, index, 7, true));
        if (scroll) result.add(new Action(label + "-up", 160, 36, 0, 0, index, 7, true));
        return result;
    }

    public static boolean delivered(Player player, AbstractContainerMenu menu, String label) {
        return iron(player.getInventory().getItem(9), 5) && menu.getCarried().isEmpty()
                && iron(stack(menu, label.equals("pocket-4") ? 11 : 0), 7);
    }

    public static boolean iron(ItemStack stack, int count) {
        return count == 0 ? stack.isEmpty() : stack.getItem() == Items.IRON_INGOT && stack.getCount() == count;
    }

    public static ItemStack stack(AbstractContainerMenu menu, int index) {
        try {
            Object handler = menu.getClass().getField("handler").get(menu);
            return (ItemStack) handler.getClass().getMethod("getStackInSlot", int.class).invoke(handler, index);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to read Pocket Storage cell " + index, failure);
        }
    }
}
