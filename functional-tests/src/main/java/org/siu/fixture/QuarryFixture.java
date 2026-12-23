package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public final class QuarryFixture {
    private QuarryFixture() {}

    public static final String SETTER = "quarryplus:y_setter";
    public static final List<String> ROUTES = List.of("mover", "placer_plus", "remote_placer", "solid_fuel_quarry",
            "quarry_module", "adv_pump", "adv_quarry", "chunk_marker", "flexible_marker", "debug_storage", "y_setter");

    public static String block(String name) {
        return "quarryplus:" + switch (name) {
            case "quarry_module", "y_setter" -> "quarry";
            default -> name;
        };
    }

    public static void place(Level level, BlockPos pos, ServerPlayer player, Block block, String name, Item setter) {
        player.getInventory().clearContent();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, block.defaultBlockState(), 3);
        block.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(block));
        if (name.equals("quarry-y_setter")) player.getInventory().setItem(0, new ItemStack(setter));
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.getInventory().setItem(10, new ItemStack(Items.STONE, 4));
        player.inventoryMenu.broadcastFullState();
    }
}
