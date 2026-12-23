package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Attach BBL endpoints to the west face of a barrel, keeping that face visible to the player. */
public final class FieldNetworkFixture {
    private FieldNetworkFixture() {}

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String label, Block block) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.removeBlock(pos, false);
        level.removeBlock(pos.east(), false);
        var state = block.defaultBlockState();
        if (label.startsWith("bbl-") && !label.equals("bbl-router_manager")) {
            level.setBlockAndUpdate(pos.east(), Blocks.BARREL.defaultBlockState());
            if (state.hasProperty(BlockStateProperties.FACING)) {
                state = state.setValue(BlockStateProperties.FACING, Direction.EAST);
            }
        }
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block.asItem()));
        player.inventoryMenu.broadcastFullState();
    }
}
