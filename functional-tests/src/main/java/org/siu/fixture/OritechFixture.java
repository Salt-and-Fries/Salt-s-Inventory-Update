package org.siu.fixture;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Construct the publisher's machine around an accessible controller. Main
 * hand use opens the actual block, including on machines requiring cores. */
public final class OritechFixture {
    private static final Map<BlockPos, BlockState> CORES = new LinkedHashMap<>();

    private OritechFixture() {}

    public static boolean tank(AbstractContainerMenu menu, ItemStack cursor, boolean filled) {
        if (cursor.getCount() != 1 || !cursor.is(filled ? Items.BUCKET : Items.WATER_BUCKET)) return false;
        try {
            var owner = menu.getClass().getField("blockEntity").get(menu);
            var storage = owner.getClass().getField("fluidStorage").get(owner);
            long amount = ((Number) storage.getClass().getMethod("getAmount").invoke(storage)).longValue();
            // Architectury reports platform units on 1.21.1. The 2.x
            // NeoForge transfer API uses millibuckets.
            long bucket = storage.getClass().getPackageName().endsWith(".containers")
                    ? (long) Class.forName("dev.architectury.hooks.fluid.FluidStackHooks")
                            .getMethod("bucketAmount").invoke(null) : 1000L;
            return amount == (filled ? bucket : 0L);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Oritech portable tank", error);
        }
    }

    public static boolean addons(Object screen) {
        try {
            return screen.getClass().getField("addonOverlay").get(screen) != null;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect Oritech addon view", error);
        }
    }

    public static void place(ServerPlayer player, Level level, BlockPos pos, String id, Function<String, Block> blocks) {
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        if (id.equals("oritech:portable_tank") || id.equals("oritech:small_tank_block"))
            player.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
        player.inventoryMenu.broadcastFullState();
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        CORES.forEach(level::setBlockAndUpdate);
        CORES.clear();
        level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
        var state = blocks.apply(id).defaultBlockState();
        level.setBlockAndUpdate(pos, state);
        try {
            var controller = Class.forName("rearth.oritech.util.MultiblockMachineController");
            var owner = level.getBlockEntity(pos);
            var rotation = Class.forName("rearth.oritech.util.Geometry")
                    .getMethod("rotatePosition", Vec3i.class, Direction.class);
            var gantry = Class.forName("rearth.oritech.block.base.entity.FrameInteractionBlockEntity");
            if (gantry.isInstance(owner)) {
                var frame = blocks.apply(id.endsWith("_block") ? "oritech:machine_frame_block"
                        : "oritech:machine_frame").defaultBlockState();
                int start = (int) gantry.getMethod("getFrameOffset").invoke(owner);
                var direction = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                for (int row = 0; row < 5; row++) for (int col = -2; col <= 2; col++) {
                    if (row != 0 && row != 4 && Math.abs(col) != 2) continue;
                    var local = new Vec3i(start + row, 0, col);
                    var target = pos.offset((Vec3i) rotation.invoke(null, local, direction));
                    CORES.put(target, level.getBlockState(target));
                    level.setBlockAndUpdate(target, frame);
                }
            }
            if (!controller.isInstance(owner)) return;
            var core = blocks.apply("oritech:machine_core_3").defaultBlockState();
            // getNextMissingCore only returns replaceable cells. The safe
            // extends two blocks underground into the fixture's stone floor.
            var facing = controller.getMethod("getFacingForMultiblock").invoke(owner);
            var offsets = (List<?>) controller.getMethod("getCorePositions").invoke(owner);
            for (var offset : offsets) {
                var target = pos.offset((Vec3i) rotation.invoke(null, offset, facing));
                CORES.put(target, level.getBlockState(target));
                if (!level.setBlockAndUpdate(target, core))
                    throw new IllegalStateException("Cannot place machine core at " + target);
            }
            if (!(boolean) controller.getMethod("initMultiblock", BlockState.class).invoke(owner, state))
                throw new IllegalStateException("Incomplete machine " + id + " with " + CORES.size() + "/" + offsets.size() + " cores");
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot assemble " + id, error);
        }
    }
}
