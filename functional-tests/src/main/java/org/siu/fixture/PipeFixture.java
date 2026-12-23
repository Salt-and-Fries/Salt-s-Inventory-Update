package org.siu.fixture;

import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** A connected, upgraded extractor. The opening click targets the arm, not the junction. */
public final class PipeFixture {
    private static final Direction SIDE = Direction.SOUTH;

    private PipeFixture() {}

    public static void place(Level level, BlockPos pos, Block pipe, Item upgrade) {
        try {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(pos.south(), Blocks.BARREL.defaultBlockState(), 3);
            var connected = (BooleanProperty) pipe.getClass().getMethod("getProperty", Direction.class).invoke(pipe, SIDE);
            level.setBlock(pos, pipe.defaultBlockState().setValue(connected, true), 3);
            pipe.getClass().getMethod("setExtracting", Level.class, BlockPos.class, Direction.class, boolean.class)
                    .invoke(pipe, level, pos, SIDE, true);
            var tile = level.getBlockEntity(pos);
            tile.getClass().getMethod("setUpgradeItem", Direction.class, ItemStack.class)
                    .invoke(tile, SIDE, new ItemStack(upgrade));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot prepare the extracting arm", e);
        }
    }

    public static BlockHitResult hit(BlockPos pos) {
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0, 0.40), Direction.UP, pos, false);
    }

    public static Button button(Object screen, String name) {
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            var button = (Button) field.get(screen);
            if (button == null || !button.active || !button.visible) throw new IllegalStateException("Unavailable " + name);
            return button;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing " + name, e);
        }
    }
}
