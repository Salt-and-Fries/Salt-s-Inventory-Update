package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

/** Make the clicking player the owner via each block's normal placement path. */
public final class OwnedDeviceFixture {
    private OwnedDeviceFixture() {}

    public static void place(ServerPlayer player, Level level, BlockPos pos, String id, Block block) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        BlockState state = block.defaultBlockState();
        if (id.equals("securitycraft:security_camera")) {
            level.setBlock(pos.north(), Blocks.STONE.defaultBlockState(), 3);
            state = camera(state);
        } else if (id.equals("securitycraft:inventory_scanner")) {
            BlockPos peer = pos.east(2);
            install(player, level, peer, state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST));
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        }
        install(player, level, pos, state);
        player.inventoryMenu.broadcastFullState();
    }

    @SuppressWarnings("unchecked")
    private static BlockState camera(BlockState state) {
        // The publisher supplies its own direction property excluding "up".
        Property<Direction> facing = (Property<Direction>) state.getBlock().getStateDefinition().getProperty("facing");
        return state.setValue(facing, Direction.SOUTH);
    }

    private static void install(ServerPlayer player, Level level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state, 3);
        Block block = state.getBlock();
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
    }
}
