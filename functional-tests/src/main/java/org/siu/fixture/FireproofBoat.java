package org.siu.fixture;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;

/** The legacy mod adds types to ChestBoat. Modern releases register a dedicated entity. */
public final class FireproofBoat {
    private FireproofBoat() {}

    public static int spawn(ServerPlayer player, ServerLevel level, BlockPos origin, String version) {
        player.getInventory().clearContent();
        player.getInventory().setItem(9, new ItemStack(Items.EMERALD, 7));
        player.inventoryMenu.broadcastFullState();
        level.setBlock(origin, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(origin.below(), Blocks.STONE.defaultBlockState(), 3);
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
            boat.setPos(origin.getX() + 0.5, origin.getY(), origin.getZ() + 0.5);
            ((Container) boat).setItem(0, new ItemStack(Items.DIAMOND, 11));
            if (!level.addFreshEntity(boat)) throw new IllegalStateException("Could not spawn the chest boat");
            return boat.getId();
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Unable to initialize the crimson chest boat", failure);
        }
    }

    public static void interact(Minecraft mc, int id, String version) {
        var boat = mc.level.getEntity(id);
        var mode = mc.gameMode;
        try {
            if (version.startsWith("26.")) mode.getClass()
                .getMethod("interact", Player.class, Entity.class, EntityHitResult.class, InteractionHand.class)
                .invoke(mode, mc.player, boat, new EntityHitResult(boat), InteractionHand.MAIN_HAND);
            else mode.getClass().getMethod("interact", Player.class, Entity.class, InteractionHand.class)
                .invoke(mode, mc.player, boat, InteractionHand.MAIN_HAND);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot interact with the chest boat", failure);
        }
    }

    public static boolean contents(AbstractContainerMenu menu, int diamonds, int emeralds) {
        if (menu.slots.size() != 63 || !menu.getCarried().isEmpty()) return false;
        for (int i = 0; i < 27; ++i) {
            var stack = menu.getSlot(i).getItem();
            int count = i == 0 ? diamonds : i == 26 ? emeralds : 0;
            if (stack.getCount() != count || count > 0 && !stack.is(i == 0 ? Items.DIAMOND : Items.EMERALD)) return false;
        }
        return true;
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
