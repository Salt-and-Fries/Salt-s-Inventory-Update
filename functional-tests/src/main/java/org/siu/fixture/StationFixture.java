package org.siu.fixture;

import java.util.EnumMap;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** No simulated menu state. The station discovers and operates real neighboring barrels. */
public final class StationFixture {
    public static final String ID = "justenoughcraftingtables:crafting_station";
    private static final String ROOT = "com.breakinblocks.justenoughcraftingtables.";
    private StationFixture() {}

    public static void place(ServerLevel level, BlockPos pos, Block block, boolean slab) {
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        for (var side : new Direction[]{Direction.WEST, Direction.EAST}) {
            var neighbor = pos.relative(side);
            // Replacing a seeded barrel drops its contents. Clear only the fixture-owned
            // barrel before swapping to the unconnected slab so those items cannot be picked up.
            if (level.getBlockState(neighbor).is(Blocks.BARREL)
                    && level.getBlockEntity(neighbor) instanceof Container previous) previous.clearContent();
            level.setBlock(neighbor, Blocks.AIR.defaultBlockState(), 3);
            if (slab) continue;
            level.setBlock(neighbor, Blocks.BARREL.defaultBlockState(), 3);
            var storage = (Container) level.getBlockEntity(neighbor);
            storage.setItem(0, side == Direction.WEST ? new ItemStack(Items.COBBLESTONE, 7) : new ItemStack(Items.IRON_INGOT, 5));
        }
        level.setBlock(pos, block.defaultBlockState(), 3);
        var station = level.getBlockEntity(pos);
        if (station == null || !station.getClass().getName().equals(ROOT + "common.blockentity.StationBlockEntity"))
            throw new IllegalStateException("Missing crafting station block entity");
        try {
            station.getClass().getMethod("setGridItem", int.class, ItemStack.class)
                .invoke(station, 0, new ItemStack(slab ? Items.BIRCH_LOG : Items.OAK_LOG));
            if (!slab) station.getClass().getMethod("setSelectedSide", Direction.class).invoke(station, Direction.WEST);
            station.setChanged();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean menu(AbstractContainerMenu menu, boolean slab) {
        return menu.getClass().getName().equals(ROOT + "menu.StationMenu") && menu.slots.size() == 100
            && menu.getSlot(1).getItem().is(slab ? Items.BIRCH_LOG : Items.OAK_LOG)
            && menu.getSlot(0).getItem().is(slab ? Items.BIRCH_PLANKS : Items.OAK_PLANKS)
            && menu.getSlot(0).getItem().getCount() == 4;
    }

    public static boolean side(AbstractContainerMenu menu, Direction side) {
        try {
            if (menu.getClass().getMethod("selectedSide").invoke(menu) != side) return false;
            var stack = menu.getSlot(10).getItem();
            return switch (side) {
                case WEST -> stack.is(Items.COBBLESTONE) && stack.getCount() == 7;
                case EAST -> stack.is(Items.IRON_INGOT) && stack.getCount() == 5;
                default -> stack.is(Items.BRICK) && stack.getCount() == side.ordinal() + 1;
            };
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean reopened(AbstractContainerMenu menu) {
        return menu(menu, false) && side(menu, Direction.EAST) && menu.getCarried().isEmpty();
    }

    /** Add the four remaining neighbors only after the player has reopened the unobstructed station. */
    public static final class Neighbors {
        private final EnumMap<Direction, BlockState> previous = new EnumMap<>(Direction.class);

        public void add(ServerLevel level, BlockPos pos) {
            for (var side : Direction.values()) {
                if (side == Direction.WEST || side == Direction.EAST) continue;
                var target = pos.relative(side);
                if (level.getBlockEntity(target) != null) throw new IllegalStateException("Occupied " + side);
                previous.put(side, level.getBlockState(target));
                level.setBlock(target, Blocks.BARREL.defaultBlockState(), 3);
                ((Container) level.getBlockEntity(target)).setItem(0, new ItemStack(Items.BRICK, side.ordinal() + 1));
            }
        }

        public void remove(ServerLevel level, BlockPos pos) {
            previous.forEach((side, state) -> {
                var target = pos.relative(side);
                var barrel = (Container) level.getBlockEntity(target);
                var stack = barrel.getItem(0);
                if (!stack.is(Items.BRICK) || stack.getCount() != side.ordinal() + 1)
                    throw new IllegalStateException("Barrel contents changed at " + side);
                barrel.clearContent();
                level.setBlock(target, state, 3);
            });
            previous.clear();
        }

        public static boolean discovered(AbstractContainerMenu menu, boolean all) {
            try {
                var entry = menu.getClass().getMethod("sideEntry", Direction.class);
                for (var side : Direction.values()) {
                    boolean expected = all || side == Direction.WEST || side == Direction.EAST;
                    if ((entry.invoke(menu, side) != null) != expected) return false;
                }
                return reopened(menu);
            } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
        }
    }

    public static void northBarrel(ServerLevel level, BlockPos pos, boolean add) {
        var target = pos.north();
        if (add ? !level.getBlockState(target).isAir()
                : !level.getBlockState(target).is(Blocks.BARREL)
                    || !(level.getBlockEntity(target) instanceof Container storage) || !storage.isEmpty())
            throw new IllegalStateException("Expected " + (add ? "air" : "empty barrel") + " at " + target);
        level.setBlock(target, (add ? Blocks.BARREL : Blocks.AIR).defaultBlockState(), 3);
    }

    public static boolean northVisible(AbstractContainerMenu menu) {
        try {
            return menu.getClass().getMethod("sideEntry", Direction.class).invoke(menu, Direction.NORTH) != null;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean northSelected(AbstractContainerMenu menu) {
        try {
            return menu.getClass().getMethod("selectedSide").invoke(menu) == Direction.NORTH
                && menu.getSlot(10).isActive() && !menu.getSlot(10).hasItem();
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean rediscovered(AbstractContainerMenu menu) {
        return !northVisible(menu) && (side(menu, Direction.WEST) || side(menu, Direction.EAST));
    }

    public static AbstractWidget button(AbstractContainerScreen<?> screen, Direction side) {
        try {
            var field = screen.getClass().getDeclaredField(side != null ? "tabs" : "clearButton");
            field.setAccessible(true);
            Object value = field.get(screen);
            var button = side != null ? ((AbstractWidget[]) value)[side.ordinal()] : (AbstractWidget) value;
            if (!button.visible || !button.active) throw new IllegalStateException("Expected available " + field.getName());
            return button;
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    public static boolean cleared(AbstractContainerMenu menu) {
        return !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem();
    }

    public static boolean balanced(Player player, AbstractContainerMenu menu, ItemStack carried, boolean slab) {
        if (!cleared(menu) || !carried.isEmpty()) return false;
        if (!slab && !side(menu, Direction.EAST)) return false;
        int count = 0;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (stack.is(slab ? Items.BIRCH_PLANKS : Items.OAK_LOG)) count += stack.getCount();
            if (stack.is(Items.IRON_INGOT) || stack.is(Items.COBBLESTONE)) return false;
        }
        return count == (slab ? 4 : 1);
    }
}
