package org.siu.fixture;

import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Run one real Data Center cycle with the orange wool queue selected through the editor. */
public enum NeuralCenter {
    UNPOWERED, RUNNING, COMPLETE;

    // Half the publisher's eight-million FE capacity gives a visible fill on the real gauge.
    private static final int POWER = 4_000_000;
    // Both pack releases use a 64 FE/t sheep, 1.5x Data Center multiplier and 300 processing ticks.
    private static final int COST = 96;
    private static final int DURATION = 300;

    public String label(String name) {
        return name + "-" + name().toLowerCase(java.util.Locale.ROOT);
    }

    public void prepare(AbstractContainerMenu menu, Function<String, Item> item, String version) {
        if (this == COMPLETE) return;
        try {
            var tile = (BlockEntity) menu.getClass().getMethod("getTile").invoke(menu);
            if (this == UNPOWERED) {
                if (!NeuralFixture.Action.REPEAT.accepted(NeuralFixture.CENTER, menu))
                    throw new IllegalStateException("Data Center lost the queue on editor close");
                buildShell(tile);
                var matrix = new ItemStack(item.apply("hostilenetworks:prediction_matrix"));
                var input = menu.getSlot(25);
                if (input.hasItem() || !input.mayPlace(matrix)) throw new IllegalStateException("Invalid prediction input");
                input.set(matrix);
                menu.broadcastChanges();
            } else {
                UNPOWERED.verify(menu, item);
                charge(tile.getClass().getMethod("getEnergy").invoke(tile), version);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot access Data Center", failure);
        }
    }

    private static void buildShell(BlockEntity tile) throws ReflectiveOperationException {
        var level = tile.getLevel();
        var controller = tile.getBlockPos();
        // Newer releases group dyed blocks by colour instead of declaring individual constants.
        var glass = BuiltInRegistries.BLOCK.stream().filter(block ->
                "minecraft:black_stained_glass".equals(BuiltInRegistries.BLOCK.getKey(block).toString()))
                .findFirst().orElseThrow();
        level.setBlock(controller, tile.getBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST), 3);
        if (level.getBlockEntity(controller) != tile) throw new IllegalStateException("Controller was replaced");
        for (int x = 0; x <= 6; x++) {
            for (int y = -1; y <= 5; y++) {
                for (int z = -3; z <= 3; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    boolean wall = x == 0 || x == 6 || Math.abs(z) == 3 || y == 5;
                    Block block = y == -1 ? Blocks.OBSIDIAN : wall ? glass : Blocks.AIR;
                    level.setBlock(controller.offset(x, y, z), block.defaultBlockState(), 3);
                }
            }
        }
        var layout = (java.util.Optional<?>) Class.forName("dev.shadowsoffire.hostilenetworks.multiblock.DataCenterShell")
                .getMethod("findFor", BlockPos.class, BlockState.class, Level.class)
                .invoke(null, controller, tile.getBlockState(), level);
        if (layout.isEmpty()) throw new IllegalStateException("Hostile Networks rejected the supplied Data Center shell");
    }

    private static void charge(Object storage, String version) {
        try {
            int received;
            if (version.equals("1.21.1")) {
                received = (int) Class.forName("net.neoforged.neoforge.energy.IEnergyStorage")
                        .getMethod("receiveEnergy", int.class, boolean.class).invoke(storage, POWER, false);
            } else {
                String api = "net.neoforged.neoforge.transfer.";
                var transaction = Class.forName(api + "transaction.Transaction");
                try (var tx = (AutoCloseable) transaction.getMethod("openRoot").invoke(null)) {
                    received = (int) Class.forName(api + "energy.EnergyHandler")
                            .getMethod("insert", int.class, Class.forName(api + "transaction.TransactionContext"))
                            .invoke(storage, POWER, tx);
                    transaction.getMethod("commit").invoke(tx);
                }
            }
            if (received != POWER) throw new IllegalStateException("Data Center accepted " + received + " FE");
        } catch (Exception failure) {
            throw new IllegalStateException("Cannot charge Data Center", failure);
        }
    }

    public boolean observed(AbstractContainerMenu menu, Function<String, Item> item) {
        try {
            var type = menu.getClass();
            if (!(boolean) type.getMethod("isShellValid").invoke(menu)) return false;
            int remaining = (int) type.getMethod("getRuntime", int.class).invoke(menu, 0);
            int energy = (int) type.getMethod("getEnergyStored").invoke(menu);
            String failure = ((Enum<?>) type.getMethod("getFailState", int.class).invoke(menu, 0)).name();
            var matrix = menu.getSlot(25).getItem();
            if (this == UNPOWERED) {
                if (energy != 0 || remaining != 0 || !failure.equals("ENERGY") || matrix.getCount() != 1
                        || !matrix.is(item.apply("hostilenetworks:prediction_matrix"))) return false;
            } else {
                if (!matrix.isEmpty() || energy != POWER - COST * (DURATION - remaining)) return false;
                if (this == RUNNING && (remaining < 100 || remaining > 240 || !failure.equals("NONE"))) return false;
                if (this == COMPLETE && (remaining != 0 || !failure.equals("INPUT"))) return false;
            }
            int wool = 0, predictions = 0;
            for (int i = 26; i < 45; i++) {
                var stack = menu.getSlot(i).getItem();
                if (stack.isEmpty()) continue;
                if (i < 29 || this != COMPLETE) return false;
                if (stack.is(item.apply("minecraft:orange_wool"))) wool += stack.getCount();
                else if (stack.is(item.apply("hostilenetworks:overworld_prediction"))) predictions += stack.getCount();
                else return false;
            }
            return this != COMPLETE || (wool == 32 && predictions == 1);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Data Center processing state", failure);
        }
    }

    public void verify(AbstractContainerMenu menu, Function<String, Item> item) {
        if (!observed(menu, item) || !NeuralFixture.Action.REPEAT.accepted(NeuralFixture.CENTER, menu))
            throw new IllegalStateException("Server disagreed with Data Center " + this);
        try {
            var selection = menu.getClass().getMethod("getSelection", int.class).invoke(menu, 0);
            int cursor = (int) selection.getClass().getMethod("cursor").invoke(selection);
            if (cursor != (this == COMPLETE ? 1 : 0)) throw new IllegalStateException("Wrong queue cursor " + cursor);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Data Center queue cursor", failure);
        }
    }
}
