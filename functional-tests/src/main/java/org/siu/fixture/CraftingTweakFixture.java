package org.siu.fixture;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;

/** Use a pair of unequal stacks so a no-op, a wrong grid and an accidental duplicate all fail. */
public enum CraftingTweakFixture {
    BALANCE(1), ROTATE(0), CLEAR(2);

    public final String label;
    public final int row;
    CraftingTweakFixture(int row) {
        this.label = "table-" + name().toLowerCase(java.util.Locale.ROOT);
        this.row = row;
    }

    public static void seed(AbstractContainerMenu menu) {
        menu.getSlot(1).set(new ItemStack(Items.BRICK, 7));
        menu.getSlot(2).set(new ItemStack(Items.BRICK, 3));
        menu.broadcastFullState();
    }

    public boolean matches(AbstractContainerMenu menu, Player player) {
        int playerBricks = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(Items.BRICK)) playerBricks += stack.getCount();
        }
        if (playerBricks != (this == CLEAR ? 10 : 0)) return false;
        for (int i = 1; i <= 9; i++) {
            var stack = menu.getSlot(i).getItem();
            boolean filled = switch (this) {
                case BALANCE -> i == 1 || i == 2;
                case ROTATE -> i == 2 || i == 3;
                case CLEAR -> false;
            };
            if (filled ? !stack.is(Items.BRICK) || stack.getCount() != 5 : !stack.isEmpty()) return false;
        }
        return menu.getCarried().isEmpty();
    }
}
