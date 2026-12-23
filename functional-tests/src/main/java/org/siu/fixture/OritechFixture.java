package org.siu.fixture;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Construct the publisher's machine around an accessible controller. Main
 * hand use opens the actual block, including on machines requiring cores. */
public final class OritechFixture {
    private static final List<BlockPos> CORES = new ArrayList<>();

    private OritechFixture() {}

    public static void place(ServerPlayer player, Level level, BlockPos pos, String id, Function<String, Block> blocks) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        for (var core : CORES) level.setBlockAndUpdate(core, Blocks.AIR.defaultBlockState());
        CORES.clear();
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        var state = blocks.apply(id).defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        try {
            var controller = Class.forName("rearth.oritech.util.MultiblockMachineController");
            var owner = level.getBlockEntity(pos);
            if (!controller.isInstance(owner)) return;
            var core = blocks.apply("oritech:machine_core_3").defaultBlockState();
            var next = controller.getMethod("getNextMissingCore");
            int count = ((List<?>) controller.getMethod("getCorePositions").invoke(owner)).size();
            for (int i = 0; i < count; i++) {
                var target = (BlockPos) next.invoke(owner);
                if (target == null) break;
                if (!level.setBlockAndUpdate(target, core))
                    throw new IllegalStateException("Cannot place machine core at " + target);
                CORES.add(target);
            }
            if (!(boolean) controller.getMethod("initMultiblock", BlockState.class).invoke(owner, state))
                throw new IllegalStateException("Incomplete machine " + id + " with " + CORES.size() + "/" + count + " cores");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot assemble " + id, error);
        }
    }
}
