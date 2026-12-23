package org.siu.fixture;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Small working structures built with the registered blocks. Let ZeroCore
 * assemble them and open the real west face or top through ordinary use. */
public final class ReactorFixture {
    private final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();
    private final String machine;
    private final String part;

    /** The top waste injector has six layers underneath it. The superflat
     * spawn is only four blocks above the bottom build limit. */
    public static void elevate(ServerPlayer player, ServerLevel level) {
        var stand = player.blockPosition().above(5);
        level.setBlockAndUpdate(stand.below(), Blocks.STONE.defaultBlockState());
        player.teleportTo(stand.getX() + .5, stand.getY(), stand.getZ() + .5);
    }

    public ReactorFixture(String label) {
        var keys = label.split("-");
        this.machine = keys[1];
        this.part = keys[2];
    }

    private boolean top() { return part.equals("controlrod") || part.equals("wasteinjector"); }

    public BlockHitResult hit(BlockPos origin) {
        var face = top() ? Direction.UP : Direction.WEST;
        var point = Vec3.atCenterOf(origin).add(top() ? 0 : -.5, top() ? .5 : 0, 0);
        return new BlockHitResult(point, face, origin, false);
    }

    public void build(ServerPlayer player, ServerLevel level, BlockPos origin, String id, Function<String, Block> blocks) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        int radius = machine.equals("turbine") ? 2 : 1;
        int halfHeight = machine.equals("reprocessor") ? 3 : radius;
        var center = top() ? origin.below(halfHeight) : origin.east(radius);
        boolean reinforced = machine.equals("reactor") || machine.equals("turbine");
        String prefix = "bigreactors:" + (reinforced ? "reinforced_" : "") + machine;
        var casing = blocks.apply(prefix + "casing");
        Map<BlockPos, Block> plan = new LinkedHashMap<>();
        for (int y = -halfHeight; y <= halfHeight; y++) {
            for (int x = -radius; x <= radius; x++) for (int z = -radius; z <= radius; z++) {
                var pos = center.offset(x, y, z);
                boolean shell = Math.abs(y) == halfHeight || Math.abs(x) == radius || Math.abs(z) == radius;
                plan.put(pos, shell ? casing : Blocks.AIR);
                previous.put(pos, level.getBlockState(pos));
            }
        }
        if (!part.equals("controller")) plan.put(center.east(radius), blocks.apply(prefix + "controller"));
        switch (machine) {
            case "reactor" -> {
                plan.put(center, blocks.apply(prefix + "fuelrod"));
                plan.put(center.above(), blocks.apply(prefix + "controlrod"));
            }
            case "turbine" -> {
                plan.put(center.above(2), blocks.apply(prefix + "rotorbearing"));
                for (int y = -1; y <= 1; y++) plan.put(center.above(y), blocks.apply(prefix + "rotorshaft"));
                for (var face : java.util.List.of(Direction.EAST, Direction.WEST, Direction.NORTH, Direction.SOUTH))
                    plan.put(center.above().relative(face), blocks.apply(prefix + "rotorblade"));
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
                    if (x != 0 || z != 0) plan.put(center.offset(x, -1, z), Blocks.IRON_BLOCK);
            }
            case "fluidizer" -> {
                plan.put(center.south(), blocks.apply(prefix + "solidinjector"));
                if (part.equals("controller")) plan.put(center.north(), blocks.apply(prefix + "solidinjector"));
                plan.put(center.above(), blocks.apply(prefix + "outputport"));
                plan.put(center.below(), blocks.apply(prefix + "powerport"));
            }
            case "reprocessor" -> {
                plan.put(center.below(3), blocks.apply(prefix + "collector"));
                plan.put(center.above(3), blocks.apply(prefix + "wasteinjector"));
                plan.put(center.north(), blocks.apply(prefix + "fluidinjector"));
                plan.put(center.south(), blocks.apply(prefix + "powerport"));
                if (!part.equals("outputport")) plan.put(center.west().above(), blocks.apply(prefix + "outputport"));
            }
            case "energizer" -> plan.put(center, blocks.apply(prefix + "cell"));
            default -> throw new IllegalStateException(machine);
        }
        plan.put(origin, blocks.apply(id));
        plan.forEach((pos, block) -> level.setBlockAndUpdate(pos, block.defaultBlockState()));
    }

    public static boolean formed(Level level, BlockPos pos) {
        var tile = level.getBlockEntity(pos);
        if (tile == null) return false;
        try {
            var controller = (Optional<?>) tile.getClass().getMethod("getMultiblockController").invoke(tile);
            if (controller.isEmpty()) return false;
            var value = controller.get();
            return (boolean) value.getClass().getMethod("isAssembled").invoke(value);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read ZeroCore controller at " + pos, failure);
        }
    }

    public void restore(ServerLevel level) {
        previous.forEach(level::setBlockAndUpdate);
        previous.clear();
    }
}
