package org.siu.fixture;

import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Actually Additions 1.3.26. Run the same work cycles through each client's own slot and pointer routing. */
public abstract class ActuallyMachines {
    public static final String SOLIDIFIER = "aa-xp_solidifier";
    public static final String COFFEE = "aa-coffee_machine";
    public static final String RELAY = "aa-laser_relay_item_advanced";

    private final HostedSteps steps;
    private final Minecraft client = Minecraft.getInstance();
    private final Function<String, Item> item;

    protected ActuallyMachines(HostedSteps steps, Function<String, Item> item) {
        this.steps = steps;
        this.item = item;
    }

    protected abstract void server(String key, BiConsumer<ServerPlayer, AbstractContainerMenu> check);
    protected abstract AbstractContainerMenu menu();
    protected abstract int carried();
    protected abstract void inventory(int index);
    protected abstract void slot(int index);
    protected abstract void point(int x, int y, boolean hover);
    protected abstract void capture(String label);

    public void run(String label) {
        switch (label) {
            case SOLIDIFIER -> solidify();
            case COFFEE -> brew();
            case RELAY -> relay();
        }
    }

    private void click(String key, int x, int y, BooleanSupplier ready) {
        steps.add(key, () -> point(x, y, false), ready, () -> {}, 7);
    }

    private static void require(boolean passed, String problem) {
        if (!passed) throw new IllegalStateException(problem);
    }

    private static Object field(Object owner, String name) {
        try {
            return owner.getClass().getField(name).get(owner);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read Actually Additions field " + name, e);
        }
    }

    private static boolean count(ItemStack stack, Item item, int amount) {
        return stack.is(item) && stack.getCount() == amount;
    }

    private void take(String name, int output, Item product, int amount) {
        steps.add(name + "-pick", () -> slot(output), () -> carried() == amount && !menu().getSlot(output).hasItem(),
                () -> {}, 5);
        steps.add(name + "-collect", () -> inventory(9), () -> carried() == 0
                && count(client.player.getInventory().getItem(9), product, amount), () -> {}, 6);
    }

    private static boolean clean(ServerPlayer player, AbstractContainerMenu menu, int cells) {
        if (!menu.getCarried().isEmpty() || !player.inventoryMenu.getCarried().isEmpty()) return false;
        for (int i = 0; i < cells; i++) if (menu.getSlot(i).hasItem()) return false;
        return true;
    }

    private void solidify() {
        var solid = item.apply("actuallyadditions:solidified_experience");
        server("aa-xp-stock", (player, menu) -> {
            player.getInventory().setItem(9, new ItemStack(Items.DIRT));
            player.giveExperiencePoints(59 - player.totalExperience);
            player.inventoryMenu.broadcastFullState();
            menu.broadcastFullState();
        });
        steps.add("aa-xp-ready", () -> {}, () -> client.player.totalExperience == 59
                && client.player.getInventory().getItem(9).is(Items.DIRT), () -> {}, 5);
        steps.add("aa-xp-dirt", () -> inventory(9), () -> carried() == 1, () -> {}, 5);
        steps.add("aa-xp-reject", () -> slot(0), () -> carried() == 1 && !menu().getSlot(0).hasItem(), () -> {}, 5);
        steps.add("aa-xp-return", () -> inventory(9), () -> carried() == 0, () -> {}, 5);
        click("aa-xp-five", 88, 52, () -> client.player.totalExperience == 19 && count(menu().getSlot(0).getItem(), solid, 5));
        click("aa-xp-insufficient", 107, 52, () -> client.player.totalExperience == 19 && count(menu().getSlot(0).getItem(), solid, 5));
        server("aa-xp-retained", (player, menu) -> require(player.totalExperience == 19
                && count(menu.getSlot(0).getItem(), solid, 5), "Unfunded request changed XP or output"));
        click("aa-xp-all", 107, 86, () -> client.player.totalExperience == 3 && count(menu().getSlot(0).getItem(), solid, 7));
        steps.add("aa-xp-result", () -> {}, () -> true, () -> capture("aa-xp-result"), 5);
        steps.add("aa-xp-pick", () -> slot(0), () -> carried() == 7 && !menu().getSlot(0).hasItem(), () -> {}, 5);
        steps.add("aa-xp-store", () -> inventory(10), () -> carried() == 0
                && count(client.player.getInventory().getItem(10), solid, 7), () -> {}, 5);
        server("aa-xp-balance", (player, menu) -> require(player.totalExperience == 3
                && (int) field(field(menu, "solidifier"), "amount") == 0 && clean(player, menu, 2)
                && count(player.getInventory().getItem(10), solid, 7) && count(player.getInventory().getItem(9), Items.DIRT, 1),
                "Expected seven XP items, three spare XP and one rejected dirt"));
    }

    private static void power(Object tile, int energy) {
        try {
            Object storage = field(tile, "storage");
            while (energy > 0) {
                int sent = EnergyInput.insert(storage, "1.21.1", Math.min(250, energy), false);
                require(sent > 0 && sent <= energy, "Coffee Machine rejected its FE supply");
                energy -= sent;
            }
        } catch (Exception e) {
            throw new IllegalStateException("Cannot charge the Coffee Machine", e);
        }
    }

    private static void water(Object tile) {
        try {
            var stack = Class.forName("net.neoforged.neoforge.fluids.FluidStack");
            var api = Class.forName("net.neoforged.neoforge.fluids.capability.IFluidHandler");
            var mode = Class.forName(api.getName() + "$FluidAction");
            var liquid = stack.getConstructor(Fluid.class, int.class).newInstance(Fluids.WATER, 1000);
            int accepted = (int) api.getMethod("fill", stack, mode).invoke(field(tile, "tank"), liquid,
                    mode.getField("EXECUTE").get(null));
            require(accepted == 1000, "Expected a bucket of water, got " + accepted);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot fill the Coffee Machine", e);
        }
    }

    private static boolean coffeeState(AbstractContainerMenu menu, int beans, int water, int ticks) {
        Object tile = field(menu, "machine");
        try {
            var tank = tile.getClass().getField("tank");
            var power = tile.getClass().getField("storage");
            return (int) field(tile, "coffeeCacheAmount") == beans && (int) field(tile, "brewTime") == ticks
                    && (int) tank.getType().getMethod("getFluidAmount").invoke(tank.get(tile)) == water
                    && (int) power.getType().getMethod("getEnergyStored").invoke(power.get(tile)) == 0;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the Coffee Machine", e);
        }
    }

    private void brew() {
        var beans = item.apply("actuallyadditions:coffee_beans");
        var cup = item.apply("actuallyadditions:empty_cup");
        var coffee = item.apply("actuallyadditions:coffee_cup");
        server("aa-coffee-stock", (player, menu) -> {
            player.getInventory().setItem(9, new ItemStack(beans, 18));
            player.getInventory().setItem(10, new ItemStack(cup));
            player.inventoryMenu.broadcastFullState();
            menu.broadcastFullState();
            water(field(menu, "machine"));
            power(field(menu, "machine"), 150);
        });
        steps.add("aa-coffee-ready", () -> {}, () -> count(client.player.getInventory().getItem(9), beans, 18)
                && count(client.player.getInventory().getItem(10), cup, 1), () -> {}, 5);
        steps.add("aa-coffee-beans", () -> inventory(9), () -> carried() == 18, () -> {}, 5);
        steps.add("aa-coffee-store", () -> slot(0), () -> carried() == 0 && !menu().getSlot(0).hasItem()
                && (int) field(field(menu(), "machine"), "coffeeCacheAmount") == 36, () -> {}, 7);
        steps.add("aa-coffee-cup", () -> inventory(10), () -> carried() == 1, () -> {}, 5);
        steps.add("aa-coffee-input", () -> slot(1), () -> carried() == 0 && count(menu().getSlot(1).getItem(), cup, 1),
                () -> {}, 5);
        click("aa-coffee-ok", 89, 21, () -> coffeeState(menu(), 36, 1000, 1));
        steps.add("aa-coffee-stalled", () -> point(-17, 60, true), () -> coffeeState(menu(), 36, 1000, 1),
                () -> capture("aa-coffee-stalled"), 8);
        server("aa-coffee-resupply", (player, menu) -> {
            require(coffeeState(menu, 36, 1000, 1) && !menu.getSlot(2).hasItem(), "Brew failed to pause at one tick");
            power(field(menu, "machine"), 499 * 150);
        });
        steps.add("aa-coffee-brewing", () -> point(89, 21, true),
                () -> (int) field(field(menu(), "machine"), "brewTime") >= 200,
                () -> capture("aa-coffee-brewing"), 5);
        steps.add("aa-coffee-done", () -> {}, () -> count(menu().getSlot(2).getItem(), coffee, 1)
                && coffeeState(menu(), 1, 500, 0), () -> capture("aa-coffee-done"), 5);
        take("aa-coffee", 2, coffee, 1);
        server("aa-coffee-balance", (player, menu) -> require(clean(player, menu, 11)
                && coffeeState(menu, 1, 500, 0) && count(player.getInventory().getItem(9), coffee, 1)
                && player.getInventory().getItem(10).isEmpty(), "Unexpected bean, water, power, cup or coffee balance"));
    }

    private BlockState previous;
    private static boolean flags(AbstractContainerMenu menu, boolean left, boolean mod) {
        Object tile = field(menu, "tile");
        Object inbound = field(tile, "leftFilter");
        Object outbound = field(tile, "rightFilter");
        return (boolean) field(inbound, "isWhitelist") == left && !(boolean) field(inbound, "respectMod")
                && (boolean) field(outbound, "isWhitelist") && (boolean) field(outbound, "respectMod") == mod;
    }

    private static boolean samples(AbstractContainerMenu menu, boolean right) {
        for (int i = 0; i < 24; i++) {
            var stack = menu.getSlot(i).getItem();
            if (i == 0 || i == 12 && right) {
                if (!count(stack, Items.EMERALD, 1)) return false;
            } else if (!stack.isEmpty()) return false;
        }
        return true;
    }

    private void relay() {
        server("aa-relay-source", (player, menu) -> {
            var tile = (BlockEntity) field(menu, "tile");
            var level = tile.getLevel();
            var pos = tile.getBlockPos().east();
            require(level.getBlockEntity(pos) == null, "Occupied relay neighbor");
            previous = level.getBlockState(pos);
            level.setBlockAndUpdate(pos, Blocks.BARREL.defaultBlockState());
            ((Container) level.getBlockEntity(pos)).setItem(0, new ItemStack(Items.EMERALD));
        });
        click("aa-relay-in", 11, 87, () -> samples(menu(), false));
        click("aa-relay-out", 165, 87, () -> samples(menu(), true));
        click("aa-relay-duplicate", 165, 87, () -> samples(menu(), true));
        click("aa-relay-whitelist", 11, 12, () -> flags(menu(), false, false));
        click("aa-relay-mod", 165, 26, () -> flags(menu(), false, true));
        steps.add("aa-relay-filtered", () -> {}, () -> samples(menu(), true), () -> capture("aa-relay-filtered"), 5);
        server("aa-relay-balance", (player, menu) -> {
            var tile = (BlockEntity) field(menu, "tile");
            var level = tile.getLevel();
            var pos = tile.getBlockPos().east();
            var barrel = (Container) level.getBlockEntity(pos);
            require(samples(menu, true) && flags(menu, false, true) && barrel.countItem(Items.EMERALD) == 1
                    && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty(),
                    "The paired smart filters must sample their source independently");
            barrel.clearContent();
            level.setBlockAndUpdate(pos, previous);
        });
    }
}
