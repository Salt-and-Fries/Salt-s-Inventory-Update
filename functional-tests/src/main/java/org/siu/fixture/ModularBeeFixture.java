package org.siu.fixture;

import java.util.Collection;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Build the real controller shells and leave formation to the publisher's use handler. */
public final class ModularBeeFixture {
    private ModularBeeFixture() {}

    public static void structure(ServerLevel level, BlockPos origin, String block, Function<String, Block> lookup) {
        if (!block.equals("modularbees:modular_beehive_core") && !block.equals("modularbees:modular_centrifuge_core")) return;
        var part = lookup.apply(block.replace("_core", "_part"));
        var state = level.getBlockState(origin);
        try {
            state.getBlock().getClass().getMethod("setFacing", BlockState.class, Direction.class,
                    net.minecraft.world.level.Level.class, BlockPos.class)
                    .invoke(state.getBlock(), state, Direction.WEST, level, origin);
            var core = level.getBlockEntity(origin);
            var cells = (Collection<?>) core.getClass().getMethod("getPoses").invoke(core);
            if (cells.isEmpty()) throw new IllegalStateException("No Modular Bees engine positions");
            for (Object cell : cells) {
                var pos = (BlockPos) cell;
                if (!origin.equals(pos)) level.setBlockAndUpdate(pos, part.defaultBlockState());
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot assemble " + block, failure);
        }
    }
}
