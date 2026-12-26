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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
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

    // The stand reserves every horizontal face for swapping gear.
    public static BlockHitResult stand(Minecraft client, BlockPos upper) {
        var bounds = client.level.getBlockState(upper).getShape(client.level, upper).bounds();
        var top = new Vec3(upper.getX() + 0.5, upper.getY() + bounds.maxY, upper.getZ() + 0.5);
        return new BlockHitResult(top, Direction.UP, upper, false);
    }

    public enum Editor {
        BOOK("big_book", "BigBookScreen", false),
        REDSTONE("redstone_book", "RedstoneBookScreen", false),
        PAGE("typewriter_page", "TypewriterPageScreen", false),
        CLIPBOARD("clipboard", "ClipboardScreen", false),
        CATALOG("stockroom_catalog", "StockroomCatalogScreen", false),
        SIGN("oak_fancy_sign", "FancySignScreen", true),
        CLOCK("oak_fancy_clock", "ClockScreen", true),
        TYPEWRITER("typewriter", "TypewriterScreen", true);

        public final String id;
        public final String label;
        public final String screen;
        private final boolean block;

        Editor(String path, String screen, boolean block) {
            this.id = "bibliocraft:" + path;
            this.label = "bc-" + path;
            this.screen = screen;
            this.block = block;
        }

        public void prepare(ServerPlayer player, ServerLevel level, BlockPos pos, Item item) {
            player.getInventory().clearContent();
            if (block) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(pos, Block.byItem(item).defaultBlockState());
                if (this == TYPEWRITER) player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.PAPER));
            } else player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
            player.inventoryMenu.broadcastFullState();
        }

        public boolean ready(Minecraft client, BlockPos pos, Item item) {
            if (!block) return client.player.getMainHandItem().is(item);
            return client.level.getBlockState(pos).is(Block.byItem(item)) && client.level.getBlockEntity(pos) != null
                    && (this == TYPEWRITER ? client.player.getMainHandItem().is(Items.PAPER)
                                           : client.player.getMainHandItem().isEmpty());
        }

        public boolean useBlock(Minecraft client, BlockPos pos) {
            var state = client.level.getBlockState(pos);
            var side = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(side.getStepX() * 0.25, 0, side.getStepZ() * 0.25), side, pos, false);
            return client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit).consumesAction();
        }

        public void use(Minecraft client, BlockPos pos) {
            if (block) useBlock(client, pos);
            else client.gameMode.useItem(client.player, InteractionHand.MAIN_HAND);
        }

        public boolean shown(Object view, String version) {
            String root = version.equals("1.21.1") ? "com.github.minecraftschurlimods" : "at.minecraftschurli.mods";
            return view != null && view.getClass().getName().equals(root + ".bibliocraft.client.screen." + screen);
        }
    }

    public static String sample(String block) {
        return switch (block) {
            case "bibliocraft:oak_bookcase", "bibliocraft:undergarden_grongle_bookcase" -> "minecraft:book";
            case "bibliocraft:oak_shelf" -> "minecraft:diamond";
            case "bibliocraft:oak_tool_rack", "bibliocraft:regions_unexplored_baobab_tool_rack",
                    "bibliocraft:biomesoplenty_fir_tool_rack" -> "minecraft:iron_pickaxe";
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
        // A face click swaps shelf items and sneaking bypasses the menu.
        // Turn the shelf so the northward fixture click hits the frame.
        if (id.endsWith("_shelf") || id.endsWith("_tool_rack"))
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.EAST);
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF))
            state = state.setValue(BlockStateProperties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER);
        if (id.equals(LABEL)) level.setBlockAndUpdate(pos.relative(
                state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite()), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(pos, state);
        block.setPlacedBy(level, pos, state, player, new ItemStack(block.asItem()));
    }
}
