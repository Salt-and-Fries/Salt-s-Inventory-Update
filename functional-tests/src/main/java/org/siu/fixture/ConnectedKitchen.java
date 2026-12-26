package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** A cooking table with a stocked counter to its west and an idle, fueled oven to its east. */
public final class ConnectedKitchen {
    private ConnectedKitchen() {}

    public static boolean applies(String label, String version) {
        return label.equals("cookbook-table") && (version.equals("1.21.1") || version.equals("26.1.2"));
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Function<String, Block> blocks) {
        place(level, pos.west(), player, blocks.apply(KitchenFixture.COUNTER.block));
        place(level, pos.east(), player, blocks.apply(KitchenFixture.OVEN.block));
        contents(level, pos.west(), "getContainer").setItem(0, new ItemStack(Items.POTATO));
        contents(level, pos.east(), "getInternalContainer").setItem(3, new ItemStack(Items.COAL, 3));
    }

    private static void place(Level level, BlockPos pos, ServerPlayer player, Block block) {
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
    }

    private static Container contents(Level level, BlockPos pos, String getter) {
        var entity = level.getBlockEntity(pos);
        try {
            return (Container) entity.getClass().getMethod(getter).invoke(entity);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect " + level.getBlockState(pos), failure);
        }
    }

    public static int recipe(AbstractContainerMenu menu) {
        for (int i = 0; i < 12; i++) if (menu.getSlot(i).getItem().is(Items.BAKED_POTATO)) return i;
        return -1;
    }

    public static boolean selected(AbstractContainerMenu menu) {
        for (int i = 12; i < 21; i++) if (menu.getSlot(i).getItem().is(Items.POTATO)) return true;
        return false;
    }

    public static boolean feedback(Object message) {
        return message instanceof Component text && text.getString().equals(
                Component.translatable("gui.cookingforblockheads.moved_to_oven").getString());
    }

    public static boolean nativeFeedback(Object screen) {
        try {
            var hint = (java.util.Optional<?>) screen.getClass().getMethod("getKitchenFeedback").invoke(screen);
            return hint.isPresent() && feedback(hint.get());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read the kitchen's oven feedback", failure);
        }
    }

    public static boolean queued(ServerPlayer player, Level level, BlockPos pos) {
        var oven = contents(level, pos.east(), "getInternalContainer");
        return contents(level, pos.west(), "getContainer").isEmpty() && oven.countItem(Items.POTATO) == 1
                && oven.countItem(Items.BAKED_POTATO) == 0 && player.getInventory().countItem(Items.POTATO) == 0
                && player.getInventory().countItem(Items.BAKED_POTATO) == 0 && KitchenFixture.crafted(player)
                && player.inventoryMenu.getCarried().isEmpty() && player.containerMenu.getCarried().isEmpty();
    }

    public static boolean delivered(ServerPlayer player, Level level, BlockPos pos) {
        var oven = contents(level, pos.east(), "getInternalContainer");
        return contents(level, pos.west(), "getContainer").isEmpty() && oven.countItem(Items.POTATO) == 0
                && oven.countItem(Items.BAKED_POTATO) == 0 && oven.countItem(Items.COAL) == 2
                && KitchenFixture.crafted(player) && player.getInventory().countItem(Items.POTATO) == 0
                && player.getInventory().countItem(Items.BAKED_POTATO) == 1 && player.getInventory().countItem(Items.COAL) == 0
                && player.inventoryMenu.getCarried().isEmpty() && player.containerMenu.getCarried().isEmpty();
    }
}
