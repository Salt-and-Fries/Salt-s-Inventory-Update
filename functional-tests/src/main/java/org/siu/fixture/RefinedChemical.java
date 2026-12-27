package org.siu.fixture;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Real RS2 network storage and Mekanism's item capability in the ATM10 profiles. */
public final class RefinedChemical {
    public static final String TANK = "mekanism:basic_chemical_tank";
    private static final String INTEGRATION = "com.refinedmods.refinedstorage.mekanism.";
    private static final long STORED = 32_000L;
    private static final long SAMPLE = 1_000L;

    private RefinedChemical() {}

    private static Object hydrogen() throws ReflectiveOperationException {
        var provider = Class.forName("mekanism.common.registries.MekanismChemicals").getField("HYDROGEN").get(null);
        return provider.getClass().getMethod("asStack", long.class).invoke(provider, SAMPLE);
    }

    private static Object key(Object sample) throws ReflectiveOperationException {
        return Class.forName(INTEGRATION + "ChemicalResource").getMethod("ofChemicalStack",
                Class.forName("mekanism.api.chemical.ChemicalStack")).invoke(null, sample);
    }

    /** The publisher sends the gauge as opening data. Populate after network discovery and before block use. */
    public static boolean seed(ServerPlayer player, ServerLevel level, BlockPos pos, Item tank) {
        try {
            var sample = hydrogen();
            var stack = new ItemStack(tank);
            var capability = Class.forName(INTEGRATION + "ChemicalUtil").getField("ITEM_CAPABILITY").get(null);
            var handler = ItemStack.class.getMethod("getCapability",
                    Class.forName("net.neoforged.neoforge.capabilities.ItemCapability")).invoke(stack, capability);
            Class.forName("mekanism.api.chemical.IChemicalHandler").getMethod("setChemicalInTank", int.class,
                    Class.forName("mekanism.api.chemical.ChemicalStack")).invoke(handler, 0, sample);
            player.getInventory().setItem(9, stack);
            player.inventoryMenu.broadcastChanges();
            return RefinedStorageGauge.insert(level, pos, key(sample), STORED);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot prepare the chemical network and tank", failure);
        }
    }

    public static boolean gauge(AbstractContainerMenu menu, String label) {
        long capacity = switch (label) {
            case "rs-chemical-64b" -> 64_000L;
            case "rs-chemical-65536b" -> 65_536_000L;
            case "rs-chemical-creative", "rs-chemical-infinite" -> 0L;
            default -> throw new IllegalArgumentException(label);
        };
        return new RefinedStorageGauge(STORED, capacity).matches(menu);
    }

    public static boolean filter(AbstractContainerMenu menu, boolean set) {
        try {
            var first = menu.getSlot(0);
            var resource = first.getClass().getMethod("getResource").invoke(first);
            return set ? key(hydrogen()).equals(resource) : resource == null;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing chemical storage filter", failure);
        }
    }

    public static boolean valid(ServerPlayer player, ServerLevel level, BlockPos pos, AbstractContainerMenu menu,
                                ItemStack cursor, boolean set) {
        var source = player.getInventory().getItem(9);
        var tank = set ? cursor : source;
        if (!filter(menu, set) || tank.getCount() != 1 || !(set ? source : cursor).isEmpty()) return false;
        try {
            var factory = Class.forName(INTEGRATION + "ChemicalResourceFactory");
            var contents = ((Optional<?>) factory.getMethod("create", ItemStack.class)
                    .invoke(factory.getField("INSTANCE").get(null), tank)).orElseThrow();
            var key = key(hydrogen());
            return key.equals(contents.getClass().getMethod("resource").invoke(contents))
                    && (long) contents.getClass().getMethod("amount").invoke(contents) == SAMPLE
                    && RefinedStorageGauge.stored(level, pos, key, STORED);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot check the chemical network and tank", failure);
        }
    }
}
