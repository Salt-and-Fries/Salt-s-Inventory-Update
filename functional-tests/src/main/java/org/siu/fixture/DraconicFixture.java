package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Draconic block placement for both original and SIU launches. */
public final class DraconicFixture {
    public static final String SCREEN = "codechicken.lib.gui.modular.ModularGuiContainer";
    private static final String STABILIZER = "draconicevolution:reactor_stabilizer";

    private DraconicFixture() {}

    public static void place(ServerPlayer player, ServerLevel level, BlockPos origin, String id,
                             Function<String, Block> registry) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        player.inventoryMenu.broadcastFullState();
        var block = registry.apply(id);
        if (block == null || block == Blocks.AIR) throw new IllegalArgumentException("Unknown block " + id);
        if (!STABILIZER.equals(id)) {
            var state = block.defaultBlockState();
            level.setBlock(origin, state, 3);
            block.setPlacedBy(level, origin, state, player, new ItemStack(block.asItem()));
            return;
        }

        // Build four facing stabilizers. The player's click on the north
        // stabilizer must still discover, validate and bind the reactor.
        var center = origin.south(4);
        level.setBlock(center, registry.apply("draconicevolution:reactor_core").defaultBlockState(), 3);
        for (var side : Direction.Plane.HORIZONTAL) {
            var pos = center.relative(side, 4);
            level.setBlock(pos, block.defaultBlockState(), 3);
            var tile = level.getBlockEntity(pos);
            try {
                var facing = tile.getClass().getField("facing").get(tile);
                facing.getClass().getMethod("set", Enum.class).invoke(facing, side.getOpposite());
                tile.setChanged();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot orient stabilizer at " + pos, failure);
            }
        }
    }
}
