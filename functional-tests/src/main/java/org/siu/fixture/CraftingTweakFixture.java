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
        seed(menu, 1);
    }

    public static void seed(AbstractContainerMenu menu, int first) {
        menu.getSlot(first).set(new ItemStack(Items.BRICK, 7));
        menu.getSlot(first + 1).set(new ItemStack(Items.BRICK, 3));
        menu.broadcastFullState();
    }

    public static boolean seeded(AbstractContainerMenu menu, Player player) {
        return seeded(menu, player, 1);
    }

    public static boolean seeded(AbstractContainerMenu menu, Player player, int first) {
        if (player.getInventory().countItem(Items.BRICK) != 0 || !menu.getCarried().isEmpty()) return false;
        for (int i = 1; i <= 9; i++) {
            var stack = menu.getSlot(first + i - 1).getItem();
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

    /** The player's second row is slots 3 and 4. A 3x3 rotation puts
     * the second stack into slot 3, a 2x2 rotation into slot 4. */
    public static boolean character(Player player, int first, int second) {
        var menu = player.inventoryMenu;
        for (int i = 1; i <= 4; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i == first || i == second) {
                if (!stack.is(Items.BRICK) || stack.getCount() != 5) return false;
            } else if (!stack.isEmpty()) return false;
        }
        return menu.getCarried().isEmpty() && player.getInventory().countItem(Items.BRICK) == (first == 0 ? 10 : 0);
    }

    public static void seedExtended(AbstractContainerMenu menu, Player player, int size) {
        var bag = player.getInventory();
        for (int i = 0; i < 36; i++) if (bag.getItem(i).is(Items.BRICK)) bag.setItem(i, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        menu.getSlot(1).set(new ItemStack(Items.BRICK, 7));
        menu.getSlot(size).set(new ItemStack(Items.BRICK, 3));
        menu.broadcastFullState();
    }

    public static boolean extended(AbstractContainerMenu menu, Player player, int size, int first, int last, int turn) {
        for (int i = 1; i <= size; i++) {
            var stack = menu.getSlot(i).getItem();
            int count = i == 1 + turn ? first : i == size - turn ? last : 0;
            if (count == 0 ? !stack.isEmpty() : !stack.is(Items.BRICK) || stack.getCount() != count) return false;
        }
        return menu.getCarried().isEmpty() && player.getInventory().countItem(Items.BRICK) == 10 - first - last;
    }

    public static void seedTargets(Player player) {
        var bag = player.getInventory();
        bag.clearContent();
        bag.setItem(9, new ItemStack(Items.BRICK, 3));
        bag.setItem(10, new ItemStack(Items.BRICK, 5));
        bag.setItem(11, new ItemStack(Items.BRICK, 2));
        bag.setItem(12, new ItemStack(Items.IRON_INGOT, 18));
        bag.setItem(13, new ItemStack(Items.IRON_BLOCK, 2));
        bag.setItem(14, new ItemStack(Items.BRICK, 4));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean inventory(Player player, int bricks, int iron, int blocks) {
        var bag = player.getInventory();
        if (bag.countItem(Items.BRICK) != bricks || bag.countItem(Items.IRON_INGOT) != iron
                || bag.countItem(Items.IRON_BLOCK) != blocks || !player.inventoryMenu.getCarried().isEmpty()
                || !bag.getItem(14).is(Items.BRICK) || bag.getItem(14).getCount() != 4) return false;
        for (int i = 1; i <= 4; i++) if (player.inventoryMenu.getSlot(i).hasItem()) return false;
        return true;
    }

    public static boolean targets(AbstractContainerMenu first, AbstractContainerMenu second, Player player,
                                  int left, int right, int iron, int blocks) {
        return inventory(player, 14 - left - right, iron, blocks) && grid(first, left) && grid(second, right);
    }

    private static boolean grid(AbstractContainerMenu menu, int expected) {
        for (int i = 2; i <= 9; i++) if (menu.getSlot(i).hasItem()) return false;
        var first = menu.getSlot(1).getItem();
        return menu.getCarried().isEmpty() && (expected == 0 ? first.isEmpty()
                : first.is(Items.BRICK) && first.getCount() == expected);
    }

    // Change only the in-memory settings in the disposable hosted client.
    private static Object clientSettings() throws ReflectiveOperationException {
        var config = Class.forName("net.blay09.mods.craftingtweaks.config.CraftingTweaksConfig")
                .getMethod("getActive").invoke(null);
        return config.getClass().getField("client").get(config);
    }

    public static void withoutAddon(String addon, Runnable action) {
        try {
            var client = clientSettings();
            var field = client.getClass().getField("disabledAddons");
            var previous = field.get(client);
            field.set(client, java.util.List.of(addon));
            try { action.run(); }
            finally { field.set(client, previous); }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot change Crafting Tweaks add-on preferences", failure);
        }
    }

    public static void configure(String mode, boolean hideBook, boolean craftStack) {
        try {
            var client = clientSettings();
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
        return matches(menu, player, 1);
    }

    public boolean matches(AbstractContainerMenu menu, Player player, int first) {
        int playerBricks = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(Items.BRICK)) playerBricks += stack.getCount();
        }
        if (playerBricks != (this == CLEAR ? 10 : 0)) return false;
        for (int i = 1; i <= 9; i++) {
            var stack = menu.getSlot(first + i - 1).getItem();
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
