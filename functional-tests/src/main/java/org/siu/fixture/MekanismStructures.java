package org.siu.fixture;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Small, empty structures assembled from real blocks in the isolated flat world. */
public final class MekanismStructures {
    private final Map<BlockPos, BlockState> previous = new LinkedHashMap<>();

    // The 10.4 cooling switch occupies x=16..26 before the label.
    public static int coolingX(String version) { return version.equals("1.20.1") ? 21 : 31; }

    public static boolean logicSelected(Level level, BlockPos pos, boolean fusion) {
        var adapter = level.getBlockEntity(pos);
        if (adapter == null) return false;
        try {
            return ((Enum<?>) adapter.getClass().getMethod("getMode").invoke(adapter)).ordinal() == 1
                    && (!fusion || (boolean) adapter.getClass().getMethod("isActiveCooled").invoke(adapter));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("No reactor logic adapter at " + pos, failure);
        }
    }

    public static boolean matches(String name) {
        return name.startsWith("mek-formed-");
    }

    // Forge's bounding blocks break their base during removal. Finish the old
    // footprint before installing a new machine into that same position.
    public static void clear(Level level, BlockPos pos) {
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        if (!level.isEmptyBlock(pos) || level.getBlockEntity(pos) != null)
            throw new IllegalStateException("Stale Mekanism block at " + pos);
    }

    public void build(Level level, BlockPos origin, String name, Function<String, Block> block) {
        if (name.endsWith("turbine") || name.endsWith("fusion") || name.endsWith("fission")) {
            buildGenerator(level, origin, name, block);
            return;
        }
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

    private void buildGenerator(Level level, BlockPos origin, String name, Function<String, Block> block) {
        boolean fusion = name.endsWith("fusion");
        boolean turbine = name.endsWith("turbine");
        int width = fusion || turbine ? 5 : 3;
        int height = fusion || turbine ? 5 : 4;
        boolean logic = name.startsWith("mek-formed-logic-");
        // Logic adapters must be on a face. Keep the interaction block at the
        // test origin while retaining the mandatory fusion controller on top.
        BlockPos base = logic ? origin.offset(fusion ? -2 : -1, fusion ? -2 : -1, 0)
                : fusion ? origin.offset(-2, -4, -2) : origin;
        var shell = block.apply("mekanismgenerators:" + (fusion ? "fusion_reactor_frame" :
                turbine ? "turbine_casing" : "fission_reactor_casing")).defaultBlockState();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                for (int z = 0; z < width; z++) {
                    var pos = base.offset(x, y, z);
                    boolean wall = x == 0 || x == width - 1 || z == 0 || z == width - 1;
                    boolean center = x == 2 && z == 2;
                    boolean interior = !wall && y > 0 && y < height - 1;
                    var state = interior ? Blocks.AIR.defaultBlockState() : shell;
                    if (fusion) {
                        // A partial 5x5x5 frame with a controller in the middle of the roof.
                        if (Math.abs(x - 2) + Math.abs(y - 2) + Math.abs(z - 2) > 4) continue;
                        if (center && y == 4) state = block.apply("mekanismgenerators:fusion_reactor_controller").defaultBlockState();
                    } else if (turbine) {
                        if (y == 2 && !wall && !center) state = block.apply("mekanism:pressure_disperser").defaultBlockState();
                        if (center && y > 0) {
                            String piece = switch (y) {
                                case 1 -> "turbine_rotor";
                                case 2 -> "rotational_complex";
                                case 3 -> "electromagnetic_coil";
                                default -> "turbine_vent";
                            };
                            state = block.apply("mekanismgenerators:" + piece).defaultBlockState();
                        }
                    } else if (interior) {
                        state = block.apply("mekanismgenerators:" + (y == 1 ? "fission_fuel_assembly" :
                                "control_rod_assembly")).defaultBlockState();
                    }
                    previous.put(pos, level.getBlockState(pos));
                    if (logic && pos.equals(origin)) state = block.apply("mekanismgenerators:" +
                            (fusion ? "fusion" : "fission") + "_reactor_logic_adapter").defaultBlockState();
                    level.setBlock(pos, state, 3);
                    if (turbine && center && y == 1) {
                        var rotor = level.getBlockEntity(pos);
                        try {
                            if (rotor == null || !(boolean) rotor.getClass().getMethod("addBlade", boolean.class).invoke(rotor, true))
                                throw new IllegalStateException("Unable to fit turbine blade");
                        } catch (ReflectiveOperationException failure) {
                            throw new IllegalStateException("Turbine rotor at " + pos, failure);
                        }
                    }
                }
            }
        }
    }

    public record Page(String label, int x, int y, String menu) {
        static Page tab(String label, int y, String path) {
            return new Page("mek-" + label, -13, y + 13, "mekanismgenerators:" + path);
        }
    }

    public static List<Page> pages(String name) {
        return switch (name) {
            case "mek-robit" -> List.of(
                    new Page("mek-robit-crafting", 188, 39, "mekanism:crafting_robit"),
                    new Page("mek-robit-inventory", 188, 59, "mekanism:inventory_robit"),
                    new Page("mek-robit-smelting", 188, 79, "mekanism:smelting_robit"),
                    new Page("mek-robit-repair", 188, 99, "mekanism:repair_robit"),
                    new Page("mek-robit-main", 188, 19, "mekanism:main_robit"));
            case "mek-formed-matrix" -> List.of(new Page("mek-matrix-stats", -13, 19, "mekanism:matrix_stats"),
                    new Page("mek-matrix-main", -13, 19, "mekanism:induction_matrix"));
            case "mek-formed-boiler" -> List.of(new Page("mek-boiler-stats", -13, 19, "mekanism:boiler_stats"),
                    new Page("mek-boiler-main", -13, 19, "mekanism:thermoelectric_boiler"));
            case "mek-formed-turbine" -> List.of(Page.tab("turbine-stats", 6, "turbine_stats"),
                    Page.tab("turbine-main", 6, "industrial_turbine"));
            case "mek-formed-fission" -> List.of(Page.tab("fission-stats", 6, "fission_reactor_stats"),
                    Page.tab("fission-main", 6, "fission_reactor"));
            case "mek-formed-fusion" -> List.of(Page.tab("fusion-heat", 6, "fusion_reactor_heat"),
                    Page.tab("fusion-fuel", 34, "fusion_reactor_fuel"), Page.tab("fusion-stats", 62, "fusion_reactor_stats"),
                    new Page("mek-fusion-main", 13, 13, "mekanismgenerators:fusion_reactor_controller"));
            case "mek-digital_miner" -> List.of(new Page("mek-miner-settings", 117, 61, "mekanism:digital_miner_config"),
                    new Page("mek-miner-return", 10, 11, "mekanism:digital_miner"));
            case "mek-qio_drive_array" -> List.of(new Page("mek-drive-frequency", -13, 19, "mekanism:qio_frequency_select_tile"),
                    new Page("mek-drive-return", 13, 13, "mekanism:qio_drive_array"));
            default -> List.of();
        };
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
