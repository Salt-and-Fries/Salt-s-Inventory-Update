package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public final class PneumaticFixture {
    private PneumaticFixture() {}

    public static final String STATION = "pnc-charging_station";
    public static final String CHEST = "pnc-reinforced_chest";

    public static void loadChest(net.minecraft.world.inventory.AbstractContainerMenu menu) {
        menu.getSlot(0).set(new ItemStack(net.minecraft.world.item.Items.APPLE));
        menu.broadcastChanges();
    }

    public static boolean loadedChest(net.minecraft.world.inventory.AbstractContainerMenu menu) {
        return menu.getSlot(0).getItem().is(net.minecraft.world.item.Items.APPLE);
    }

    public static boolean configured(Object menu, String minecraft, int redstone) {
        try {
            var field = minecraft.equals("1.20.1") ? "te" : "blockEntity";
            var station = menu.getClass().getField(field).get(menu);
            return station.getClass().getField("upgradeOnly").getBoolean(station)
                    && Integer.valueOf(redstone).equals(station.getClass().getMethod("getRedstoneMode").invoke(station));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Charging Station", failure);
        }
    }

    public static boolean expanded(Object screen) {
        try {
            var stats = (java.util.List<?>) screen.getClass().getMethod("getStatWidgets").invoke(screen);
            for (var stat : stats) {
                var type = stat.getClass();
                if ((boolean) type.getMethod("isLeftSided").invoke(stat)
                        && (boolean) type.getMethod("isStatOpen").invoke(stat)
                        && (boolean) type.getMethod("isDoneExpanding").invoke(stat)) return true;
            }
            return false;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect animated tabs", failure);
        }
    }

    public static void place(ServerPlayer player, ServerLevel level, BlockPos pos, String path,
                             Function<String, Block> block) {
        player.getInventory().clearContent();
        player.inventoryMenu.broadcastFullState();
        if (path.equals("pneumaticcraft:spawner_extractor"))
            level.setBlock(pos.below(), block.apply("pneumaticcraft:empty_spawner").defaultBlockState(), 3);
        if (path.equals("pneumaticcraft:pressure_chamber_valve")) {
            // Assemble a hollow 3×3×3 chamber with the last component facing the player.
            var wall = block.apply("pneumaticcraft:pressure_chamber_wall").defaultBlockState();
            for (int x = 0; x < 3; x++) for (int y = -1; y <= 1; y++) for (int z = -1; z <= 1; z++) {
                var cell = pos.offset(x, y, z);
                if (!cell.equals(pos))
                    level.setBlock(cell, cell.equals(pos.east()) ? Blocks.AIR.defaultBlockState() : wall, 3);
            }
        }
        var machine = block.apply(path);
        var state = machine.defaultBlockState();
        if (path.equals("pneumaticcraft:pressure_chamber_valve"))
            state = state.setValue(BlockStateProperties.FACING, Direction.WEST);
        level.setBlock(pos, state, 3);
        machine.setPlacedBy(level, pos, level.getBlockState(pos), player, new ItemStack(machine.asItem()));
    }
}
