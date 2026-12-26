package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;

/** Complete a real rocket recipe and drain one fuel bucket through the publisher's menus. */
public enum AstraMachine {
    NASA("ada-nasa_workbench", "ada-preview", 13),
    FUEL("gis-fuel_loader", "gis-supplied", 0);

    public final String owner, state;
    public final int input;

    AstraMachine(String owner, String state, int input) {
        this.owner = owner;
        this.state = state;
        this.input = input;
    }

    public static void supply(String block, Container container, ServerPlayer player, Function<String, Item> items) {
        if (block.equals("ad_astra:nasa_workbench")) {
            var recipe = List.of("rocket_nose_cone", "steel_block", "steel_block", "steel_block", "steel_block",
                    "steel_block", "steel_block", "rocket_fin", "steel_tank", "steel_tank", "rocket_fin",
                    "rocket_fin", "steel_engine");
            for (int i = 0; i < recipe.size(); i++)
                container.setItem(i, new ItemStack(items.apply("ad_astra:" + recipe.get(i))));
            player.getInventory().setItem(9, new ItemStack(items.apply("ad_astra:rocket_fin")));
        } else if (block.equals("ad_astra_giselle_addon:fuel_loader")) {
            player.getInventory().setItem(9, new ItemStack(items.apply("ad_astra:fuel_bucket")));
        } else return;
        player.inventoryMenu.broadcastFullState();
    }

    private static boolean rocket(ItemStack stack) {
        return "ad_astra:tier_1_rocket".equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    public boolean ready(AbstractContainerMenu menu) {
        if (!menu.getCarried().isEmpty()) return false;
        if (this == NASA) {
            var result = menu.getSlot(14).getItem();
            for (int i = 0; i < 14; i++) if (menu.getSlot(i).getItem().getCount() != 1) return false;
            return result.getCount() == 1 && rocket(result);
        }
        var bucket = menu.getSlot(0).getItem();
        return bucket.is(Items.BUCKET) && bucket.getCount() == 1 && !menu.getSlot(1).hasItem();
    }

    public boolean supplied(AbstractContainerMenu menu, ServerPlayer player, String version) {
        if (!ready(menu) || !player.getInventory().getItem(9).isEmpty() || !player.inventoryMenu.getCarried().isEmpty())
            return false;
        if (this == NASA) return true;
        var loader = menu.getSlot(0).container;
        try {
            Object fluid;
            long amount;
            if (version.equals("1.20.1")) {
                var tank = loader.getClass().getMethod("getFluidContainer").invoke(loader);
                var stack = ((List<?>) tank.getClass().getMethod("getFluids").invoke(tank)).get(0);
                amount = (long) stack.getClass().getMethod("getFluidAmount").invoke(stack);
                fluid = stack.getClass().getMethod("getFluid").invoke(stack);
            } else {
                var tank = loader.getClass().getMethod("getFluids", Direction.class).invoke(loader, (Object) null);
                amount = (long) tank.getClass().getMethod("getAmount", int.class).invoke(tank, 0);
                var stack = tank.getClass().getMethod("getResource", int.class).invoke(tank, 0);
                fluid = stack.getClass().getMethod("getType").invoke(stack);
            }
            // Forge and NeoForge report millibuckets, Fabric reports droplets.
            return (amount == 1000 || amount == 81000)
                    && "ad_astra:fuel".equals(String.valueOf(BuiltInRegistries.FLUID.getKey((Fluid) fluid)));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Giselle tank state", failure);
        }
    }

    public static boolean consumed(AbstractContainerMenu menu) {
        for (int i = 0; i < 15; i++) if (menu.getSlot(i).hasItem()) return false;
        return menu.getCarried().isEmpty();
    }

    public static boolean crafted(AbstractContainerMenu menu, ServerPlayer player) {
        if (!consumed(menu) || !player.inventoryMenu.getCarried().isEmpty()) return false;
        // The workbench drops the result above the block. It never attaches it to the cursor.
        var pos = ((BlockEntity) menu.getSlot(0).container).getBlockPos();
        int total = 0;
        for (var entity : player.level().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3)))
            if (rocket(entity.getItem())) total += entity.getItem().getCount();
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (rocket(stack)) total += stack.getCount();
        }
        return total == 1;
    }
}
