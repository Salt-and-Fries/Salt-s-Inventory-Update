package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

/** Attach a real stock link and packager behind the open keeper after its empty capture. */
public final class CreateLogistics {
    private CreateLogistics() {}

    public static BlockPos machine(BlockPos burner) { return burner.north(2); }

    public static Container source(ServerLevel level, BlockPos burner) {
        return (Container) level.getBlockEntity(machine(burner).north());
    }

    public static void attach(ServerLevel level, BlockPos burner, ServerPlayer player, Function<String, Block> lookup) {
        BlockPos machine = machine(burner);
        level.setBlockAndUpdate(machine.north(), Blocks.CHEST.defaultBlockState());
        Container chest = source(level, burner);
        chest.setItem(0, new ItemStack(Items.DIAMOND, 16));
        chest.setItem(1, new ItemStack(Items.IRON_INGOT, 8));
        chest.setChanged();
        Block packager = lookup.apply("create:packager");
        level.setBlockAndUpdate(machine, property(packager.defaultBlockState(), "facing", "south"));
        Block link = lookup.apply("create:stock_link");
        var state = property(property(link.defaultBlockState(), "face", "floor"), "facing", "south");
        level.setBlockAndUpdate(machine.above(), state);
        // Set the same tuning as the ticker before the link's first initialization tick.
        try {
            var board = level.getBlockEntity(burner.east());
            var station = level.getBlockEntity(machine.above());
            var source = board.getClass().getField("behaviour").get(board);
            var target = station.getClass().getField("behaviour").get(station);
            var frequency = source.getClass().getField("freqId");
            frequency.set(target, frequency.get(source));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot connect Create stock link", failure);
        }
        link.setPlacedBy(level, machine.above(), state, player, new ItemStack(link.asItem()));
    }

    private static BlockState property(BlockState state, String key, String value) {
        return set(state, state.getBlock().getStateDefinition().getProperty(key), value);
    }

    private static <T extends Comparable<T>> BlockState set(BlockState state, Property<T> key, String value) {
        return state.setValue(key, key.getValue(value).orElseThrow());
    }
}

