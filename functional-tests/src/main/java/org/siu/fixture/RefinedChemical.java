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
    private static final String API = "com.refinedmods.refinedstorage.api.";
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

    private static Object storage(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
        var block = level.getBlockEntity(pos);
        var network = block.getClass().getMethod("getNetworkForItem").invoke(block);
        return Class.forName(API + "network.Network").getMethod("getComponent", Class.class)
                .invoke(network, Class.forName(API + "network.storage.StorageNetworkComponent"));
    }

    private static boolean stored(Object storage, Object key) throws ReflectiveOperationException {
        return (long) Class.forName(API + "storage.root.RootStorage").getMethod("get",
                Class.forName(API + "resource.ResourceKey")).invoke(storage, key) == STORED;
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
            var storage = storage(level, pos);
            var action = Class.forName(API + "core.Action");
            var actor = Class.forName(API + "storage.Actor");
            var key = key(sample);
            long inserted = (long) Class.forName(API + "storage.InsertableStorage").getMethod("insert",
                    Class.forName(API + "resource.ResourceKey"), long.class, action, actor)
                    .invoke(storage, key, STORED, action.getField("EXECUTE").get(null), actor.getField("EMPTY").get(null));
            return inserted == STORED && stored(storage, key);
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
        try {
            var type = menu.getClass();
            return (long) type.getMethod("getStored").invoke(menu) == STORED
                    && (boolean) type.getMethod("hasCapacity").invoke(menu) == (capacity > 0)
                    && (capacity == 0 || (long) type.getMethod("getCapacity").invoke(menu) == capacity)
                    && menu.slots.size() == 45;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing chemical storage gauge", failure);
        }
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
                    && stored(storage(level, pos), key);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot check the chemical network and tank", failure);
        }
    }
}
