package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** Shared prerequisites for the original and desktop hand-use paths. */
public final class MekanismDevices {
    private MekanismDevices() {}

    public static final String READER = "mekanism:seismic_reader";
    public static final String DASHBOARD = "mekanism:portable_qio_dashboard";
    public static final String DICTIONARY = "mekanism:dictionary";

    public static String menu(String item) {
        return item.startsWith("mekanism:personal_") ? "mekanism:personal_storage_item" : item;
    }

    public static boolean claim(String item) {
        return item.startsWith("mekanism:") && !DICTIONARY.equals(item) && !READER.equals(item);
    }

    public static void powerReader(Level level, ServerPlayer player, ItemStack stack, Block vibrator) {
        BlockPos pos = player.blockPosition().below(2);
        level.setBlock(pos, vibrator.defaultBlockState(), 3);
        var machine = level.getBlockEntity(pos);
        if (machine == null) throw new IllegalStateException("No seismic vibrator in player chunk");
        try {
            Object storage = machine.getClass().getMethod("getEnergyContainer").invoke(machine);
            Object capacity = storage.getClass().getMethod("getMaxEnergy").invoke(storage);
            storage.getClass().getMethod("setEnergy", long.class).invoke(storage, capacity);
            Class.forName("mekanism.common.util.StorageUtils").getMethod("getFilledEnergyVariant", ItemStack.class)
                    .invoke(null, stack);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to energize seismic reader and vibrator", failure);
        }
    }
}
