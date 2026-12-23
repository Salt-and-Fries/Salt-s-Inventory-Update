package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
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

    public static int seeds(AbstractContainerMenu menu) {
        for (int i = 2; i < 14; i++)
            if (menu.getSlot(i).getItem().is(Items.WHEAT_SEEDS)) return i;
        return -1;
    }

    public static boolean filtered(AbstractContainerMenu menu) {
        return menu.getSlot(2).hasItem() && !menu.getSlot(13).hasItem();
    }

    public static boolean selected(AbstractContainerMenu menu) {
        return menu.getSlot(0).getItem().is(Items.EMERALD) && menu.getSlot(0).getItem().getCount() == 1
                && purchase(menu.getSlot(1).getItem());
    }

    public static boolean purchase(ItemStack stack) {
        return stack.is(Items.WHEAT_SEEDS) && stack.getCount() == 1;
    }

    public static boolean delivered(Player player, AbstractContainerMenu menu) {
        return menu.getCarried().isEmpty() && !menu.getSlot(0).hasItem()
                && player.getInventory().countItem(Items.EMERALD) == 11
                && player.getInventory().countItem(Items.WHEAT_SEEDS) == 1;
    }

    public static int storageSlots(String name) {
        return name.equals("farm-shipping_bin") ? 12 : 9;
    }

    public static boolean loaded(AbstractContainerMenu menu, String name) {
        var stack = menu.getSlot(0).getItem();
        return !menu.getSlot(storageSlots(name)).hasItem() && (name.equals("farm-shipping_bin")
                ? stack.is(Items.WHEAT) && stack.getCount() == 32 : stack.is(Items.FISHING_ROD));
    }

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
