package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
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

    public static int output(String name) {
        return name.equals("farm-shipping_bin") ? 6 : 1;
    }

    public static Entity carrier(Level level, BlockPos bin, String type) {
        var area = new net.minecraft.world.phys.AABB(bin).inflate(5, 32, 5);
        return level.getEntities((Entity) null, area,
                entity -> entity.getClass().getSimpleName().equals(type)).stream().findFirst().orElse(null);
    }

    public static boolean finished(AbstractContainerMenu menu, String name) {
        var input = menu.getSlot(0).getItem();
        var result = menu.getSlot(output(name)).getItem();
        // The stock bin exchanges 32 wheat (4 points each) for one emerald.
        // A natural catch is random, but each catch wears the unenchanted rod.
        return name.equals("farm-shipping_bin")
                ? input.isEmpty() && result.is(Items.EMERALD) && result.getCount() == 1
                : input.is(Items.FISHING_ROD) && input.getDamageValue() > 0 && !result.isEmpty();
    }

    public static boolean collected(Player player, AbstractContainerMenu menu, String name, ItemStack result) {
        if (!menu.getCarried().isEmpty() || menu.getSlot(output(name)).hasItem() || result.isEmpty()) return false;
        var inventory = player.getInventory();
        if (inventory.countItem(result.getItem()) != result.getCount()) return false;
        for (int i = 0; i < inventory.getContainerSize(); i++)
            if (ItemStack.matches(result, inventory.getItem(i))) return true;
        return false;
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String label) {
        player.getInventory().clearContent();
        placeBlock(level, pos, player, block);
        if (label.equals("farm-fishing_barrel")) {
            var facing = level.getBlockState(pos).getValue(BlockStateProperties.HORIZONTAL_FACING);
            level.setBlock(pos.relative(facing).below(), Blocks.WATER.defaultBlockState(), 3);
        }
        player.getInventory().setItem(9, switch (label) {
            case "farm-market" -> new ItemStack(Items.EMERALD, 12);
            case "farm-fishing_barrel" -> new ItemStack(Items.FISHING_ROD);
            case "farm-shipping_bin" -> new ItemStack(Items.WHEAT, 32);
            default -> throw new IllegalArgumentException(label);
        });
        player.inventoryMenu.broadcastFullState();
    }

    public static void placeBlock(Level level, BlockPos pos, ServerPlayer player, Block block) {
        level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        var state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF))
            state = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        level.setBlock(pos, state, 3);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block));
    }

    public static boolean reserved(Player player, AbstractContainerMenu first, AbstractContainerMenu second) {
        return selected(first) && first.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty()
                && (second == null || (first != second && selected(second) && second.getCarried().isEmpty()))
                && player.getInventory().countItem(Items.EMERALD) == (second == null ? 11 : 10)
                && player.getInventory().countItem(Items.WHEAT_SEEDS) == 0;
    }
}
