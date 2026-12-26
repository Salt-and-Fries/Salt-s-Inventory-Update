package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Security Craft's paired devices and six-property editor on the two pack versions. */
public final class SecurityVisit {
    public static final String SAMPLE = "minecraft:brown_mushroom_block";

    public static boolean applies(String version) {
        return version.equals("1.21.1") || version.equals("26.1.2");
    }

    private static Object selector(Object screen) throws ReflectiveOperationException {
        var field = screen.getClass().getDeclaredField("stateSelector");
        field.setAccessible(true);
        return field.get(screen);
    }

    public static boolean page(Object screen, int page) {
        try {
            var selector = selector(screen);
            var type = selector.getClass();
            var current = type.getDeclaredField("page");
            var total = type.getDeclaredField("amountOfPages");
            current.setAccessible(true);
            total.setAccessible(true);
            return current.getInt(selector) == page && total.getInt(selector) == 2;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read disguise property pages", failure);
        }
    }

    public static boolean edited(Object screen) {
        try {
            var selector = selector(screen);
            return edited((BlockState) selector.getClass().getMethod("getState").invoke(selector));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the selected disguise", failure);
        }
    }

    private static boolean edited(BlockState state) {
        // The six faces of the mushroom block are ordered alphabetically. Only west is on page two.
        return state == Blocks.BROWN_MUSHROOM_BLOCK.defaultBlockState().setValue(BlockStateProperties.WEST, false);
    }

    public static boolean restored(AbstractContainerMenu menu, Player player) {
        try {
            var sample = menu.getSlot(0).getItem();
            return sample.is(Blocks.BROWN_MUSHROOM_BLOCK.asItem()) && sample.getCount() == 1
                    && menu.getCarried().isEmpty() && player.getInventory().getItem(10).isEmpty()
                    && player.getInventory().countItem(Items.OAK_STAIRS) == 1
                    && edited((BlockState) menu.getClass().getMethod("getSavedState").invoke(menu));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect saved disguise", failure);
        }
    }

    private Vec3 start;

    public void enter(ServerPlayer player, BlockPos pos) {
        var level = player.level();
        var field = pos.east();
        if (!level.getBlockState(field).getBlock().getClass().getSimpleName().equals("InventoryScannerFieldBlock")
                || player.getInventory().countItem(Items.DIAMOND) != 3 || player.getInventory().countItem(Items.GOLD_INGOT) != 2)
            throw new IllegalStateException("Expected a paired scanner, three diamonds and two legal ingots");
        try {
            for (var end : new BlockPos[]{pos, pos.east(2)}) {
                var scanner = level.getBlockEntity(end);
                scanner.getClass().getMethod("setIgnoresOwner", boolean.class).invoke(scanner, false);
                scanner.getClass().getMethod("setSolidifyField", boolean.class).invoke(scanner, false);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot configure scanner field", failure);
        }
        start = player.position();
        // Let real entityInside ticks do the confiscation. No inventory changes here.
        level.setBlock(field.below(), Blocks.STONE.defaultBlockState(), 3);
        player.teleportTo(field.getX() + 0.5, field.getY(), field.getZ() + 0.5);
    }

    public static boolean scanned(Player player) {
        return player.getInventory().countItem(Items.DIAMOND) == 0 && player.getInventory().countItem(Items.GOLD_INGOT) == 2;
    }

    public void leave(ServerPlayer player) {
        if (!scanned(player)) throw new IllegalStateException("Scanner removed the wrong items");
        player.teleportTo(start.x(), start.y(), start.z());
    }

    public static boolean confiscated(AbstractContainerMenu menu, Player player) {
        if (!scanned(player) || menu.slots.size() != 74 || !menu.getCarried().isEmpty()) return false;
        var filter = menu.getSlot(0).getItem();
        if (!filter.is(Items.DIAMOND) || filter.getCount() != 1) return false;
        int count = 0;
        for (int i = 10; i <= 36; i++) {
            ItemStack item = menu.getSlot(i).getItem();
            if (!item.isEmpty() && !item.is(Items.DIAMOND)) return false;
            count += item.getCount();
        }
        return count == 3;
    }
}
