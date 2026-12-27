package org.siu.fixture;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/** The legacy mod adds types to ChestBoat. Modern releases register a dedicated entity. */
public final class FireproofBoat {
    private FireproofBoat() {}

    public static int spawn(ServerPlayer player, ServerLevel level, BlockPos origin, String version) {
        return spawn(player, level, origin, crimson(level, version));
    }

    private static Entity crimson(ServerLevel level, String version) {
        try {
            var mod = Class.forName("cy.jdkdigital.fireproofboats.FireproofBoats");
            var item = (Supplier<?>) mod.getField("CRIMSON_CHEST_BOAT").get(null);
            Entity boat;
            if (version.startsWith("26.")) {
                var type = (Supplier<?>) mod.getField("CRIMSON_CHEST_BOAT_ENTITY").get(null);
                boat = (Entity) Class.forName("cy.jdkdigital.fireproofboats.entity.FireproofChestBoat")
                    .getConstructor(EntityType.class, Level.class, Supplier.class).newInstance(type.get(), level, item);
                if (boat.getType() != type.get()) throw new IllegalStateException("Wrong fireproof boat type");
            } else {
                var type = Class.forName("net.minecraft.world.entity.vehicle.ChestBoat");
                var crimson = mod.getField("CRIMSON_TYPE").get(null);
                boat = (Entity) type.getConstructor(Level.class, double.class, double.class, double.class)
                    .newInstance(level, 0.0, 0.0, 0.0);
                type.getMethod("setVariant", crimson.getClass()).invoke(boat, crimson);
                if (type.getMethod("getDropItem").invoke(boat) != item.get())
                    throw new IllegalStateException("Wrong fireproof boat variant");
            }
            return boat;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to initialize the crimson chest boat", failure);
        }
    }

    static int spawn(ServerPlayer player, ServerLevel level, BlockPos origin, Entity boat) {
        load(player, boat);
        return place(level, origin, boat);
    }

    static void load(ServerPlayer player, Entity boat) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 7));
        player.inventoryMenu.broadcastFullState();
        ((Container) boat).setItem(0, new ItemStack(Items.DIAMOND, 11));
    }

    public static int second(ServerLevel level, BlockPos origin, String version) {
        var boat = crimson(level, version);
        ((Container) boat).setItem(0, new ItemStack(Items.DIAMOND, 3));
        return place(level, origin.south(2), boat);
    }

    private static int place(ServerLevel level, BlockPos origin, Entity boat) {
        position(level, origin, boat);
        if (!level.addFreshEntity(boat)) throw new IllegalStateException("Could not spawn the chest boat");
        return boat.getId();
    }

    private static void position(ServerLevel level, BlockPos origin, Entity boat) {
        level.setBlock(origin, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.below(), Blocks.STONE.defaultBlockState(), 3);
        boat.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
    }

    public static void move(ServerLevel level, BlockPos origin, int id, boolean away) {
        position(level, origin.south(away ? 12 : 2), level.getEntity(id));
    }

    public static boolean near(Level level, BlockPos origin, int id, boolean away) {
        var boat = level.getEntity(id);
        var target = origin.south(away ? 12 : 2);
        return boat != null && boat.distanceToSqr(target.getX() + 0.5, target.getY(), target.getZ() + 0.5) < 0.25;
    }

    /** A second crimson boat has the same title and menu type as the one still in reach. */
    public static boolean paired(Player player, ServerLevel level, int firstId, int secondId, AbstractContainerMenu menu) {
        var first = (Container) level.getEntity(firstId);
        var second = level.getEntity(secondId);
        if (first == null || second == null || first == second || !first.stillValid(player)
                || menu.getSlot(0).container != second || !menu.stillValid(player) || !contents(menu, 3, 0)
                || !player.inventoryMenu.getCarried().isEmpty() || count(player, Items.DIAMOND) != 0
                || count(player, Items.EMERALD) != 0) return false;
        for (int i = 0; i < 27; ++i)
            if (!expected(first.getItem(i), i, 11, 7)) return false;
        return true;
    }

    public static boolean contents(AbstractContainerMenu menu, int diamonds, int emeralds) {
        if (menu.slots.size() != 63 || !menu.getCarried().isEmpty()) return false;
        for (int i = 0; i < 27; ++i)
            if (!expected(menu.getSlot(i).getItem(), i, diamonds, emeralds)) return false;
        return true;
    }

    private static boolean expected(ItemStack stack, int index, int diamonds, int emeralds) {
        int count = index == 0 ? diamonds : index == 26 ? emeralds : 0;
        return stack.getCount() == count && (count == 0 || stack.is(index == 0 ? Items.DIAMOND : Items.EMERALD));
    }

    private static int count(Player player, Item item) {
        int total = 0;
        for (int index = 0; index < 36; ++index) {
            var stack = player.getInventory().getItem(index);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    public static boolean conserved(Player player, AbstractContainerMenu menu, Entity boat, boolean transferred) {
        return menu.getSlot(0).container == boat && player.inventoryMenu.getCarried().isEmpty()
            && contents(menu, transferred ? 0 : 11, 7) && count(player, Items.EMERALD) == 0
            && count(player, Items.DIAMOND) == (transferred ? 11 : 0);
    }
}
