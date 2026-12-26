package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** No menu constructors. Place a real block, including the armor stand's
 * upper half, and leave the printing table and crafter grids editable. */
public final class BiblioFixture {
    public static final String LABEL = "bibliocraft:oak_label";
    public static final String BOOK = "bibliocraft:slotted_book";

    private BiblioFixture() {}

    // A click on the shelf face swaps items in the world, even for
    // two empty stacks in 1.6.x. Sneak to open its full inventory.
    public static boolean crouch(String id) {
        return id.equals(LABEL) || id.equals("bibliocraft:oak_potion_shelf") || id.equals("bibliocraft:oak_tool_rack")
                || id.equals("bibliocraft:oak_shelf");
    }

    // The stand reserves every horizontal face for swapping gear.
    public static BlockHitResult stand(Minecraft client, BlockPos upper) {
        var bounds = client.level.getBlockState(upper).getShape(client.level, upper).bounds();
        var top = new Vec3(upper.getX() + 0.5, upper.getY() + bounds.maxY, upper.getZ() + 0.5);
        return new BlockHitResult(top, Direction.UP, upper, false);
    }

    public static String sample(String block) {
        return switch (block) {
            case "bibliocraft:oak_bookcase" -> "minecraft:book";
            case "bibliocraft:oak_shelf" -> "minecraft:diamond";
            case "bibliocraft:oak_tool_rack" -> "minecraft:iron_pickaxe";
            case "bibliocraft:oak_potion_shelf" -> "minecraft:potion";
            case "bibliocraft:cookie_jar" -> "minecraft:cookie";
            case "bibliocraft:disc_rack" -> "minecraft:music_disc_13";
            case "bibliocraft:oak_fancy_armor_stand" -> "minecraft:iron_helmet";
            case LABEL -> "minecraft:apple";
            default -> null;
        };
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String id, Block block,
                             Function<String, Item> items) {
        if (level.getBlockEntity(pos) instanceof Container previous) previous.clearContent();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos.above(), Blocks.AIR.defaultBlockState());
        player.getInventory().clearContent();
        String sample = sample(id);
        if (sample != null) player.getInventory().setItem(9, new ItemStack(items.apply(sample)));
        player.inventoryMenu.broadcastFullState();
        var state = block.defaultBlockState();
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF))
            state = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        if (id.equals(LABEL)) level.setBlockAndUpdate(pos.relative(
                state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite()), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block.asItem()));
    }
}
