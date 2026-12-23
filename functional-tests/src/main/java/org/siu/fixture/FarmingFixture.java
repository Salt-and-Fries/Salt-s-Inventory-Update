package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Place the actual merchant and two-block stall, preserving the server-generated catalog. */
public final class FarmingFixture {
    private FarmingFixture() {}

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String label) {
        player.getInventory().clearContent();
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        var state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF))
            state = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block));
        player.getInventory().setItem(9, switch (label) {
            case "farm-market" -> new ItemStack(Items.EMERALD, 12);
            case "farm-fishing_barrel" -> new ItemStack(Items.FISHING_ROD);
            case "farm-shipping_bin" -> new ItemStack(Items.WHEAT, 32);
            default -> throw new IllegalArgumentException(label);
        });
        player.inventoryMenu.broadcastFullState();
    }
}
