package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.LidBlockEntity;

/** Twilight's first two cells are input and result, 2..10 are ghosts and 11..19 are physical. */
public final class UncraftingFixture {
    public static final String GRANT = "recipe give @a minecraft:crafting_table";
    public static final String QUERY = "crafting table";

    private UncraftingFixture() {}

    public static boolean storage(String label) {
        return label.equals("tf-skull") || label.equals("tf-casket");
    }

    public static void stock(Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof Container chest) || chest.getContainerSize() != 45 || !chest.isEmpty())
            throw new IllegalStateException("Expected an empty five-row Twilight Forest chest");
        chest.setItem(44, new ItemStack(Items.DIAMOND, 5));
    }

    public static boolean lid(Level level, BlockPos pos, boolean open) {
        return level.getBlockEntity(pos) instanceof LidBlockEntity lid && lid.getOpenNess(1) == (open ? 1 : 0);
    }

    public static boolean stored(Level level, BlockPos pos, ServerPlayer player, boolean open, String minecraft) {
        if (!(level.getBlockEntity(pos) instanceof Container chest) || chest.getContainerSize() != 45) return false;
        try {
            int count;
            if (minecraft.equals("1.20.1")) {
                var field = chest.getClass().getDeclaredField("numPlayersUsing");
                field.setAccessible(true);
                count = field.getInt(chest);
            } else {
                var counter = (ContainerOpenersCounter) chest.getClass().getMethod("getOpenersCounter").invoke(chest);
                count = counter.getOpenerCount();
            }
            return count == (open ? 1 : 0) && chest.getItem(44).isEmpty() && chest.countItem(Items.DIAMOND) == 5
                    && chest.getItem(0).is(Items.DIAMOND) && chest.getItem(0).getCount() == 5
                    && player.containerMenu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Twilight Forest chest opener count", error);
        }
    }

    public static void seed(ServerPlayer player) {
        player.giveExperienceLevels(-player.experienceLevel);
        player.getInventory().setItem(9, new ItemStack(Items.IRON_PICKAXE));
        player.getInventory().setItem(10, new ItemStack(Items.OAK_PLANKS, 4));
        player.inventoryMenu.broadcastFullState();
    }

    public static int cost(AbstractContainerMenu menu) {
        try {
            return (int) menu.getClass().getMethod("getUncraftingCost").invoke(menu);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Uncrafting cost unavailable", failure);
        }
    }

    public static boolean refused(Player player, AbstractContainerMenu menu) {
        return cost(menu) > 0 && player.experienceLevel == 0
                && menu.getSlot(0).getItem().is(Items.IRON_PICKAXE) && menu.getCarried().isEmpty();
    }

    public static boolean paid(Player player, AbstractContainerMenu menu, int cost) {
        int ingots = player.getInventory().countItem(Items.IRON_INGOT);
        for (int index = 11; index < 20; index++) {
            var stack = menu.getSlot(index).getItem();
            if (stack.is(Items.IRON_INGOT)) ingots += stack.getCount();
        }
        return player.experienceLevel == 30 - cost && ingots == 3
                && menu.getSlot(0).getItem().isEmpty() && menu.getCarried().isEmpty();
    }

    public static boolean assembled(AbstractContainerMenu menu, Item result) {
        if (!menu.getSlot(1).getItem().is(result) || menu.getSlot(0).hasItem()) return false;
        int ingredients = 0;
        for (int slot = 11; slot < 20; slot++) {
            var stack = menu.getSlot(slot).getItem();
            if (stack.isEmpty()) continue;
            var item = result == Items.CRAFTING_TABLE ? Items.OAK_PLANKS : slot < 14 ? Items.IRON_INGOT : Items.STICK;
            if (!stack.is(item) || stack.getCount() != 1) return false;
            ingredients++;
        }
        return ingredients == (result == Items.CRAFTING_TABLE ? 4 : 5);
    }

    public static boolean conserved(Player player, AbstractContainerMenu menu, int cost, boolean table) {
        for (int index = 0; index < 20; index++) if (menu.getSlot(index).hasItem()) return false;
        var inventory = player.getInventory();
        return player.experienceLevel == 30 - cost && menu.getCarried().isEmpty()
                && inventory.countItem(Items.IRON_PICKAXE) == 1 && inventory.countItem(Items.IRON_INGOT) == 0
                && inventory.countItem(Items.STICK) == 0 && inventory.countItem(Items.OAK_PLANKS) == (table ? 0 : 4)
                && inventory.countItem(Items.CRAFTING_TABLE) == (table ? 1 : 0);
    }
}
