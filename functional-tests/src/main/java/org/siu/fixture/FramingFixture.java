package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;

/** Keep both halves unpowered and unblocked. Opening still goes through block interaction. */
public final class FramingFixture {
    private FramingFixture() {}

    public static void doubleChest(Level level, BlockPos pos, Block chest) {
        var north = chest.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH);
        level.setBlock(pos, north.setValue(BlockStateProperties.CHEST_TYPE, ChestType.LEFT), 2);
        level.setBlock(pos.east(), north.setValue(BlockStateProperties.CHEST_TYPE, ChestType.RIGHT), 3);
    }
}
