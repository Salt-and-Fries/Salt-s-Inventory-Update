package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Stock both clients from the same real inventory. The native block owns placement of the second half. */
public final class Workbenches {
    private Workbenches() {}

    public static final String MASON = "bench-mason_table";
    public static final String SAW = "host-sawmill";
    public static final int SOURCE = 12;
    public static final int OTHER = 13;
    private static final int LOGS = 32;

    public static void place(ServerPlayer player, Level level, BlockPos origin, Block block, String id) {
        level.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
        if (level.getBlockState(origin.east()).getBlock().getClass().getName().startsWith("earth.terrarium.chipped."))
            level.setBlockAndUpdate(origin.east(), Blocks.AIR.defaultBlockState());
        player.getInventory().clearContent();
        if (id.equals("chipped:mason_table")) {
            player.getInventory().setItem(SOURCE, new ItemStack(Items.STONE, 8));
            player.getInventory().setItem(OTHER, new ItemStack(Items.STONE, 3));
        } else if (id.equals("sawmill:sawmill")) {
            player.getInventory().setItem(SOURCE, new ItemStack(Items.OAK_LOG, LOGS));
        }
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(origin, block.defaultBlockState());
        block.setPlacedBy(level, origin, level.getBlockState(origin), player, new ItemStack(block.asItem()));
    }

    public static List<?> variants(AbstractContainerMenu menu) {
        try {
            return (List<?>) menu.getClass().getMethod("results").invoke(menu);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Chipped variants", error);
        }
    }

    public static boolean converted(Player player, ItemStack expected) {
        var inventory = player.getInventory();
        var stack = inventory.getItem(SOURCE);
        var other = inventory.getItem(OTHER);
        return !expected.isEmpty() && !expected.is(Items.STONE)
                && stack.is(expected.getItem()) && stack.getCount() == 8
                && other.is(Items.STONE) && other.getCount() == 3
                && inventory.countItem(expected.getItem()) == 8 && inventory.countItem(Items.STONE) == 3
                && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean convertedAll(Player player, ItemStack expected) {
        var inv = player.getInventory();
        return !expected.isEmpty() && !expected.is(Items.STONE)
                && inv.getItem(SOURCE).is(expected.getItem()) && inv.getItem(SOURCE).getCount() == 8
                && inv.getItem(OTHER).is(expected.getItem()) && inv.getItem(OTHER).getCount() == 3
                && inv.countItem(Items.STONE) == 0 && inv.countItem(expected.getItem()) == 11
                && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean loaded(AbstractContainerMenu menu) {
        var input = menu.getSlot(0).getItem();
        return input.is(Items.OAK_LOG) && input.getCount() == LOGS;
    }

    private static Object screenField(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Sawmill " + name, error);
        }
    }

    public static int firstVisible(Object screen) {
        return (int) screenField(screen, "startIndex");
    }

    public static EditBox search(Object screen) {
        return (EditBox) screenField(screen, "searchBox");
    }

    public static boolean narrowed(Object screen) {
        return search(screen).getValue().equals("fence")
                && ((List<?>) screenField(screen, "filteredRecipes")).size() == 2;
    }

    /** The first native button moves down when the search field appears. */
    public static int[] firstTile(AbstractContainerMenu menu, Object screen) {
        try {
            boolean wide = menu.getClass().getField("isWide").getBoolean(menu);
            return new int[]{wide ? 48 : 60, search(screen).visible ? 35 : 21};
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot find Sawmill recipe tile", error);
        }
    }

    public record Cut(ItemStack output, int cost) {
        public boolean paid(Player player, AbstractContainerMenu menu) {
            var left = menu.getSlot(0).getItem();
            return cost > 0 && cost <= LOGS && left.getCount() == LOGS - cost
                    && (left.isEmpty() || left.is(Items.OAK_LOG))
                    && ItemStack.matches(output, player.getInventory().getItem(OTHER))
                    && player.getInventory().getItem(SOURCE).isEmpty()
                    && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
        }
    }

    public static Cut selected(AbstractContainerMenu menu, String version) {
        try {
            int index = (int) menu.getClass().getMethod("getSelectedRecipeIndex").invoke(menu);
            var recipes = (List<?>) menu.getClass().getMethod("getRecipes").invoke(menu);
            var entry = recipes.get(index);
            ItemStack result;
            int cost;
            if (version.startsWith("26.")) {
                var type = Class.forName("net.mehvahdjukaar.sawmill.WoodcuttingEntry");
                result = (ItemStack) type.getMethod("result").invoke(entry);
                cost = (int) type.getMethod("inputCount").invoke(entry);
            } else {
                result = (ItemStack) entry.getClass().getMethod("output").invoke(entry);
                var recipe = entry.getClass().getMethod("recipe").invoke(entry);
                if (!version.equals("1.20.1")) recipe = recipe.getClass().getMethod("value").invoke(recipe);
                cost = (int) recipe.getClass().getMethod("getInputCount").invoke(recipe);
            }
            if (result.isEmpty() || !ItemStack.matches(result, menu.getSlot(1).getItem()))
                throw new IllegalStateException("Sawmill result differs from the selected recipe");
            return new Cut(result.copy(), cost);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Sawmill recipe", error);
        }
    }
}
