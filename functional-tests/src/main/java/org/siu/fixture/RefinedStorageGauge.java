package org.siu.fixture;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** RS sends the amount on opening, so populate the network after discovery and before block use. */
public record RefinedStorageGauge(long stored, long capacity) {
    private static final String API = "com.refinedmods.refinedstorage.api.";

    public static RefinedStorageGauge forType(String label) {
        return switch (label) {
            case "rs-type-energy", "rs-type-source", "rs-type-essentia" -> new RefinedStorageGauge(32_000, 64_000);
            case "rs-type-soul" -> new RefinedStorageGauge(512, 1_024);
            default -> throw new IllegalArgumentException(label);
        };
    }

    private static Object key(String label) throws ReflectiveOperationException {
        String name = label.substring("rs-type-".length());
        String type = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        var resource = Class.forName("com.ultramega.refinedtypes.type." + name + "." + type + "Resource");
        if (name.equals("essentia")) return ((List<?>) resource.getMethod("allRegistered").invoke(null)).get(0);
        return resource.getField(name.toUpperCase(java.util.Locale.ROOT) + "_RESOURCE").get(null);
    }

    public static boolean seed(ServerLevel level, BlockPos pos, String label) {
        try {
            var gauge = forType(label);
            return insert(level, pos, key(label), gauge.stored);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot supply " + label, failure);
        }
    }

    private static Object storage(ServerLevel level, BlockPos pos) throws ReflectiveOperationException {
        var block = level.getBlockEntity(pos);
        var network = block.getClass().getMethod("getNetworkForItem").invoke(block);
        return Class.forName(API + "network.Network").getMethod("getComponent", Class.class)
                .invoke(network, Class.forName(API + "network.storage.StorageNetworkComponent"));
    }

    static boolean stored(ServerLevel level, BlockPos pos, Object key, long amount) throws ReflectiveOperationException {
        return (long) Class.forName(API + "storage.root.RootStorage").getMethod("get",
                Class.forName(API + "resource.ResourceKey")).invoke(storage(level, pos), key) == amount;
    }

    static boolean insert(ServerLevel level, BlockPos pos, Object key, long amount) throws ReflectiveOperationException {
        var action = Class.forName(API + "core.Action");
        var actor = Class.forName(API + "storage.Actor");
        long inserted = (long) Class.forName(API + "storage.InsertableStorage").getMethod("insert",
                Class.forName(API + "resource.ResourceKey"), long.class, action, actor)
                .invoke(storage(level, pos), key, amount, action.getField("EXECUTE").get(null), actor.getField("EMPTY").get(null));
        return inserted == amount && stored(level, pos, key, amount);
    }

    public boolean matches(AbstractContainerMenu menu) {
        try {
            var type = menu.getClass();
            return (long) type.getMethod("getStored").invoke(menu) == stored
                    && (boolean) type.getMethod("hasCapacity").invoke(menu) == (capacity > 0)
                    && (capacity == 0 || (long) type.getMethod("getCapacity").invoke(menu) == capacity)
                    && menu.slots.size() == 45;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Refined Storage gauge", failure);
        }
    }
}
