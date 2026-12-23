package org.siu.fixture;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Small, empty structures assembled from real blocks in the isolated flat world. */
public final class MekanismStructures {
    private final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();

    public static boolean matches(String name) {
        return name.startsWith("mek-formed-");
    }

    public void build(Level level, BlockPos origin, String name, Function<String, Block> block) {
        boolean evaporation = name.endsWith("evaporation");
        boolean sps = name.endsWith("sps");
        boolean matrix = name.endsWith("matrix");
        boolean boiler = name.endsWith("boiler");
        int width = sps ? 7 : evaporation ? 4 : 3;
        int height = sps ? 7 : boiler ? 6 : evaporation || matrix ? 4 : 3;
        BlockPos base = sps ? origin.north(2) : evaporation ? origin.north().below() : origin;
        String casing = sps ? "sps_casing" : evaporation ? "thermal_evaporation_block" : matrix ? "induction_casing"
                : boiler ? "boiler_casing" : "dynamic_tank";
        var shell = block.apply("mekanism:" + casing).defaultBlockState();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < width; z++) {
                    var pos = base.offset(x, y, z);
                    boolean edge = x == 0 || x == width - 1 || z == 0 || z == width - 1;
                    var state = edge || y == 0 || (!evaporation && y == height - 1) ? shell : Blocks.AIR.defaultBlockState();
                    if (sps && Math.abs(x - 3) + Math.abs(y - 3) + Math.abs(z - 3) > 7) continue;
                    if (evaporation && pos.equals(origin)) {
                        state = block.apply("mekanism:thermal_evaporation_controller").defaultBlockState();
                    } else if (matrix && !edge && (y == 1 || y == 2)) {
                        state = block.apply("mekanism:basic_induction_" + (y == 1 ? "cell" : "provider")).defaultBlockState();
                    } else if (boiler && !edge && (y == 1 || y == 3)) {
                        state = block.apply("mekanism:" + (y == 1 ? "superheating_element" : "pressure_disperser")).defaultBlockState();
                    }
                    previous.put(pos, level.getBlockState(pos));
                    level.setBlock(pos, state, 3);
                }
            }
        }
    }

    public static boolean formed(Level level, BlockPos origin) {
        var tile = level.getBlockEntity(origin);
        if (tile == null) return false;
        try {
            var structure = tile.getClass().getMethod("getMultiblock").invoke(tile);
            return (boolean) structure.getClass().getMethod("isFormed").invoke(structure);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Mekanism structure at " + origin + " on " + tile.getClass(), failure);
        }
    }

    public void restore(Level level) {
        previous.forEach((pos, state) -> level.setBlock(pos, state, 3));
        previous.clear();
    }
}
