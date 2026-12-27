package org.siu.fixture;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** Both menu paths should reach the same boat-owned box, with one viewer at most. */
public final class FishingBoat {
    private static final String TYPE = "com.wdiscute.starcatcher.blocks.tacklebox.boat.TackleBoxBoatEntity";
    public static final String ROD = "starcatcher:starcatcher_rod";

    private FishingBoat() {}

    public static int spawn(ServerPlayer player, ServerLevel level, BlockPos origin, String version, Item rod) {
        level.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(origin.below(), Blocks.STONE.defaultBlockState());
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(rod));
        player.inventoryMenu.broadcastFullState();
        try {
            var type = Class.forName(TYPE);
            double x = origin.getX() + 0.5, y = origin.getY(), z = origin.getZ() + 0.5;
            Entity boat;
            if (version.startsWith("26.")) {
                var wood = Class.forName(TYPE + "$Type");
                boat = (Entity) type.getConstructor(Level.class, double.class, double.class, double.class, wood)
                        .newInstance(level, x, y, z, wood.getField("OAK").get(null));
            } else {
                boat = (Entity) type.getConstructor(Level.class, double.class, double.class, double.class)
                        .newInstance(level, x, y, z);
            }
            if (!level.addFreshEntity(boat)) throw new IllegalStateException("Could not spawn tackle box boat");
            return boat.getId();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot create Starcatcher boat", failure);
        }
    }

    @SuppressWarnings("unchecked")
    public static boolean viewers(Level level, int id, int expected) {
        Entity boat = level.getEntity(id);
        if (boat == null || !TYPE.equals(boat.getClass().getName())) return false;
        try {
            var key = (EntityDataAccessor<Integer>) boat.getClass().getField("OPEN_COUNTER").get(null);
            return boat.getEntityData().get(key) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read Starcatcher boat viewer count", failure);
        }
    }

    public static boolean contents(AbstractContainerMenu menu, Item rod, boolean loaded) {
        if (menu.slots.size() != 55 || !menu.getCarried().isEmpty()) return false;
        var stack = menu.getSlot(0).getItem();
        return loaded ? stack.is(rod) && stack.getCount() == 1 : stack.isEmpty();
    }

    public static boolean conserved(ServerPlayer player, ServerLevel level, int id,
                                    AbstractContainerMenu menu, Item rod, boolean loaded) {
        if (!viewers(level, id, 1) || !contents(menu, rod, loaded)) return false;
        Entity boat = level.getEntity(id);
        try {
            var container = (Container) boat.getClass().getMethod("getTackleBoxContainer").invoke(boat);
            return menu.getSlot(0).container == container && container.countItem(rod) == (loaded ? 1 : 0)
                    && player.getInventory().countItem(rod) == (loaded ? 0 : 1)
                    && player.inventoryMenu.getCarried().isEmpty();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Starcatcher boat inventory", failure);
        }
    }
}
