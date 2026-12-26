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

    public static boolean seeded(AbstractContainerMenu menu, Player player) {
        if (player.getInventory().countItem(Items.BRICK) != 0 || !menu.getCarried().isEmpty()) return false;
        for (int i = 1; i <= 9; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i <= 2 ? !stack.is(Items.BRICK) || stack.getCount() != (i == 1 ? 7 : 3) : !stack.isEmpty()) return false;
        }
        return true;
    }

    public static boolean spread(AbstractContainerMenu menu, Player player) {
        for (int i = 1; i <= 9; i++) {
            var stack = menu.getSlot(i).getItem();
            if (!stack.is(Items.BRICK) || stack.getCount() != (i == 1 ? 2 : 1)) return false;
        }
        return player.getInventory().countItem(Items.BRICK) == 0 && menu.getCarried().isEmpty();
    }

    public static boolean logs(AbstractContainerMenu menu, Player player, int grid) {
        int count = 0;
        for (int i = 1; i <= 9; i++) {
            var stack = menu.getSlot(i).getItem();
            if (stack.isEmpty()) continue;
            if (!stack.is(Items.OAK_LOG) || count != 0) return false;
            count = stack.getCount();
        }
        return count == grid && player.getInventory().countItem(Items.OAK_LOG) == 6 - grid
                && (grid == 0 ? !menu.getSlot(0).hasItem() : menu.getSlot(0).getItem().is(Items.OAK_PLANKS))
                && menu.getCarried().isEmpty();
    }

    // Change only the in-memory settings in the disposable hosted client.
    public static void configure(String mode, boolean hideBook, boolean craftStack) {
        try {
            var config = Class.forName("net.blay09.mods.craftingtweaks.config.CraftingTweaksConfig")
                    .getMethod("getActive").invoke(null);
            var client = config.getClass().getField("client").get(config);
            var type = client.getClass();
            var setting = type.getField("mode");
            setting.set(client, setting.getType().getField(mode).get(null));
            type.getField("hideVanillaCraftingGuide").setBoolean(client, hideBook);
            type.getField("rightClickCraftsStack").setBoolean(client, craftStack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot set Crafting Tweaks client preferences", failure);
        }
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
