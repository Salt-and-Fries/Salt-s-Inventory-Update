package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Exercise actual pipe placement and provider discovery in the two observers. */
public final class ClassicPipeFixture {
    public static final List<String> PATHS = List.of("diamond", "diamond_fluid", "advanced_copper",
            "advanced_copper_fluid", "routing", "provider", "stocking", "matching", "storage", "recipe", "request");
    public static final String REQUEST = "classic-request";

    private ClassicPipeFixture() {}

    public static String menu(String path) {
        return "classicpipes:" + path + (path.equals("request") ? "" : "_pipe");
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String id, Function<String, Block> block) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(pos.east(), Blocks.AIR.defaultBlockState(), 3);
        if (id.equals("classicpipes:request_pipe")) {
            level.setBlock(pos.east(2), Blocks.BARREL.defaultBlockState(), 3);
            ((Container) level.getBlockEntity(pos.east(2))).setItem(0, new ItemStack(Items.IRON_INGOT, 24));
            attach(player, level, pos.east(2), block.apply("classicpipes:provider_pipe"));
            attach(player, level, pos.east(), block.apply(id));
        } else {
            var pipe = block.apply(id);
            level.setBlock(pos, pipe.defaultBlockState(), 3);
            pipe.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(pipe.asItem()));
        }
    }

    private static void attach(ServerPlayer player, ServerLevel level, BlockPos anchor, Block pipe) {
        var hit = new BlockHitResult(Vec3.atCenterOf(anchor), Direction.WEST, anchor, false);
        var click = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
        var state = pipe.getStateForPlacement(new BlockPlaceContext(click));
        if (state == null) throw new IllegalStateException("Cannot attach " + pipe);
        level.setBlock(anchor.west(), state, 3);
        pipe.setPlacedBy(level, anchor.west(), state, player, new ItemStack(pipe.asItem()));
    }

    public static boolean listed(AbstractContainerMenu menu, int count) {
        try {
            var slots = (List<?>) menu.getClass().getField("displaySlots").get(menu);
            var first = ((Slot) slots.get(0)).getItem();
            return slots.size() == 72 && first.is(Items.IRON_INGOT) && first.getCount() == count;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect request network", failure);
        }
    }
}
