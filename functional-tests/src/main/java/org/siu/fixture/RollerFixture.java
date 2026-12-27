package org.siu.fixture;

import static org.siu.fixture.TitaniumAction.fluid;
import static org.siu.fixture.TitaniumAction.inventory;
import static org.siu.fixture.TitaniumAction.is;
import static org.siu.fixture.TitaniumAction.provider;
import static org.siu.fixture.TitaniumAction.take;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import org.siu.fixture.TitaniumAction.Target;

/** Shared Sushi Go Crafting stock, gestures and original machine state checks. */
public final class RollerFixture {
    private RollerFixture() {}

    private static final String BASE = "sushigocrafting:";
    private static final String BEAN = BASE + "soy_bean";
    private static final String CHARCOAL = "minecraft:charcoal";
    private static final String RICE = BASE + "cooked_rice";
    private static final String SALMON = BASE + "salmon_fillet";
    private static final String NORI = BASE + "nori_sheets";
    private static final String SOY = BASE + "soy_sauce";

    public static void seed(String label, ServerPlayer player, Function<String, Item> item, String version) {
        int pair = version.equals("26.1.2") ? 2 : 1;
        var inventory = player.getInventory();
        switch (label) {
            case "sushi-cooler_box" -> {
                inventory.setItem(9, portion(item.apply(RICE), 20));
                inventory.setItem(10, portion(item.apply(RICE), 30));
                inventory.setItem(11, new ItemStack(item.apply("minecraft:stone")));
            }
            case "sushi-rice_cooker" -> {
                inventory.setItem(9, new ItemStack(item.apply("minecraft:water_bucket")));
                inventory.setItem(10, new ItemStack(item.apply(BASE + "rice")));
                inventory.setItem(11, new ItemStack(item.apply(BASE + "rice")));
                inventory.setItem(12, new ItemStack(item.apply(CHARCOAL), pair));
            }
            case "sushi-fermentation_barrel" -> {
                inventory.setItem(9, new ItemStack(item.apply("minecraft:water_bucket")));
                inventory.setItem(10, new ItemStack(item.apply(BEAN), pair));
                inventory.setItem(11, new ItemStack(item.apply("minecraft:water_bucket")));
                inventory.setItem(12, new ItemStack(item.apply("minecraft:water_bucket")));
            }
            case "sushi-roller" -> {
                inventory.setItem(9, portion(item.apply(SALMON), 500));
                inventory.setItem(10, new ItemStack(item.apply(NORI), 3));
                inventory.setItem(11, portion(item.apply(RICE), 50));
                inventory.setItem(12, portion(item.apply(SOY), 20));
            }
            default -> throw new IllegalArgumentException(label);
        }
        player.inventoryMenu.broadcastFullState();
    }

    private static TitaniumAction put(String name, int slot, String item, int count) {
        return new TitaniumAction(name, Target.SLOT, slot, 0, false, false,
                (m,p,c) -> c.isEmpty() && is(m.getSlot(slot).getItem(), item, count));
    }

    private static TitaniumAction retrieve(String name, int slot, String item) {
        return new TitaniumAction(name, Target.SLOT, slot, 0, false, false,
                (m,p,c) -> !m.getSlot(slot).hasItem() && is(c, item, 1));
    }

    private static TitaniumAction store(String name, int playerSlot, String item, int amount) {
        return new TitaniumAction(name, Target.PLAYER, playerSlot, 0, false, true,
                (m,p,c) -> c.isEmpty() && portion(p.getInventory().getItem(playerSlot), item, amount)
                        && empty(m, m.slots.size() - 36) && inventory(p, item) == 1);
    }

    private static TitaniumAction fill(String name, boolean rice) {
        return new TitaniumAction(name, Target.BUTTON, rice ? 77 : 68, rice ? 36 : 55, false, true,
                new TitaniumAction.Fill(rice ? "water" : "fluid", "minecraft:water_bucket", 9, 1000));
    }

    private static TitaniumAction stowBucket(String name) {
        return new TitaniumAction(name, Target.PLAYER, 9, 0, false, false,
                (m,p,c) -> c.isEmpty() && is(p.getInventory().getItem(9), "minecraft:bucket", 1));
    }

    private static TitaniumAction weight(String name, boolean right, int expected) {
        return new TitaniumAction(name, Target.BUTTON, 112, 57, right, true, (m,p,c) ->
                c.isEmpty() && loaded(m, expected));
    }

    private static boolean loaded(AbstractContainerMenu m, int expected) throws ReflectiveOperationException {
        Object tile = provider(m);
        Object tracker = tile.getClass().getMethod("getWeightTracker").invoke(tile);
        var values = (List<?>) tracker.getClass().getMethod("getWeights").invoke(tracker);
        return selected(m, 4) && values.get(0).equals(expected) && values.get(1).equals(0)
                && is(m.getSlot(0).getItem(), NORI, 3) && portion(m.getSlot(1).getItem(), RICE, 50)
                && portion(m.getSlot(6).getItem(), SOY, 20);
    }

    private static List<TitaniumAction> ferment(boolean pair, boolean unpaid) {
        int beans = pair ? 2 : 1;
        int topped = pair ? 1500 : 1750;
        var actions = new ArrayList<>(List.of(
                take("water", 9, "minecraft:water_bucket", 1), fill("filled", false),
                new TitaniumAction("drain-denied", Target.BUTTON, 68, 55, true, true,
                        (m,p,c) -> is(c, "minecraft:bucket", 1) && fluid(m, "fluid") == 1000),
                stowBucket("bucket"),
                take("beans", 10, BEAN, beans),
                new TitaniumAction("brewing", Target.SLOT, 0, 0, false, true, (m,p,c) -> c.isEmpty()
                        && is(m.getSlot(0).getItem(), BEAN, beans) && running(m)),
                new TitaniumAction(observed("fermented", unpaid), Target.WAIT, 0, 0, false, true, (m,p,c) ->
                        c.isEmpty() && (pair ? is(m.getSlot(0).getItem(), BEAN, unpaid ? 2 : 1) : !m.getSlot(0).hasItem())
                                && portion(m.getSlot(1).getItem(), SOY, -1) && fluid(m, "fluid") == 750)));
        if (pair) {
            // The publisher rolls 10..49 fresh units per bean, with a capacity of 100.
            var first = new java.util.concurrent.atomic.AtomicInteger();
            var second = new java.util.concurrent.atomic.AtomicInteger();
            actions.add(TitaniumAction.server("first-yield", (p,m) -> first.set(soy(m))));
            TitaniumAction.Check combined = (m,p,c) -> {
                int increment = soy(m) - first.get();
                return c.isEmpty() && first.get() >= 10 && first.get() < 50
                        && (unpaid ? increment == 0 : increment >= 10 && increment < 50)
                        && (unpaid ? is(m.getSlot(0).getItem(), BEAN, 2) : !m.getSlot(0).hasItem())
                        && inventory(p, BEAN) == 0 && fluid(m, "fluid") == 500;
            };
            actions.add(new TitaniumAction(observed("combined", unpaid), Target.WAIT, 0, 0, false, true, combined));
            actions.add(TitaniumAction.server("second-yield", (p,m) -> second.set(soy(m))));
            actions.add(new TitaniumAction(observed("reloaded", unpaid), Target.REOPEN, 0, 0, false, true,
                    (m,p,c) -> combined.matches(m,p,c) && soy(m) == second.get()));
            if (unpaid) {
                actions.add(new TitaniumAction("remove-unspent", Target.SLOT, 0, 0, false, false,
                        (m,p,c) -> !m.getSlot(0).hasItem() && is(c, BEAN, 2)));
                actions.add(new TitaniumAction("return-unspent", Target.PLAYER, 13, 0, false, false,
                        (m,p,c) -> c.isEmpty() && inventory(p, BEAN) == 2 && fluid(m, "fluid") == 500));
            }
        }
        actions.addAll(List.of(
                retrieve("collect", 1, SOY), store("stored", 10, SOY, -1),
                take("second", 11, "minecraft:water_bucket", 1),
                new TitaniumAction("topped", Target.BUTTON, 68, 55, false, true,
                        new TitaniumAction.Fill("fluid", "minecraft:water_bucket", 11, topped)),
                new TitaniumAction("empty", Target.PLAYER, 11, 0, false, false,
                        (m,p,c) -> c.isEmpty() && inventory(p, "minecraft:bucket") == 2),
                take("third", 12, "minecraft:water_bucket", 1),
                new TitaniumAction("overflow-denied", Target.BUTTON, 68, 55, false, true, (m,p,c) ->
                        is(c, "minecraft:water_bucket", 1) && fluid(m, "fluid") == topped && inventory(p, "minecraft:bucket") == 2),
                new TitaniumAction("unchanged", Target.PLAYER, 12, 0, false, true, (m,p,c) -> c.isEmpty()
                        && is(p.getInventory().getItem(12), "minecraft:water_bucket", 1)
                        && inventory(p, "minecraft:bucket") == 2 && fluid(m, "fluid") == topped)));
        return actions;
    }

    private static int soy(AbstractContainerMenu menu) {
        var stack = menu.getSlot(1).getItem();
        if (!is(stack, SOY, 1)) return 0;
        try {
            return portionSize(stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read fermented portion", e);
        }
    }

    private static List<TitaniumAction> cook(boolean pair, boolean unpaid) {
        int fuel = pair ? 2 : 1;
        int remaining = unpaid ? 2 : fuel - 1;
        TitaniumAction.Check cooked = (m,p,c) -> c.isEmpty() && empty(m, 4) && portion(m.getSlot(4).getItem(), RICE, 100)
                && (remaining == 0 ? !m.getSlot(5).hasItem() : is(m.getSlot(5).getItem(), CHARCOAL, remaining))
                && inventory(p, CHARCOAL) == 0 && fluid(m, "water") == 0;
        var actions = new ArrayList<>(List.of(
                take("water", 9, "minecraft:water_bucket", 1), fill("filled", true), stowBucket("bucket"),
                take("rice", 10, BASE + "rice", 1), put("first", 0, BASE + "rice", 1),
                take("more", 11, BASE + "rice", 1), put("last", 3, BASE + "rice", 1),
                take("fuel", 12, CHARCOAL, fuel),
                new TitaniumAction("cooking", Target.SLOT, 5, 0, false, true,
                        (m,p,c) -> c.isEmpty() && m.getSlot(0).hasItem() && m.getSlot(3).hasItem() && running(m)),
                new TitaniumAction(observed("cooked", unpaid), Target.WAIT, 0, 0, false, true, cooked)));
        if (pair) {
            actions.add(new TitaniumAction(observed("reloaded", unpaid), Target.REOPEN, 0, 0, false, true, cooked));
            actions.add(new TitaniumAction("take-fuel", Target.SLOT, 5, 0, false, false,
                    (m,p,c) -> is(c, CHARCOAL, remaining) && !m.getSlot(5).hasItem()));
            actions.add(new TitaniumAction("return-fuel", Target.PLAYER, 12, 0, false, false,
                    (m,p,c) -> c.isEmpty() && inventory(p, CHARCOAL) == remaining));
        }
        actions.add(retrieve("collect", 4, RICE));
        actions.add(store("stored", 10, RICE, 100));
        return actions;
    }

    private static String observed(String name, boolean unpaid) {
        return unpaid ? name + "-unpaid" : name;
    }

    public static List<TitaniumAction> actions(String label, String version, boolean originalAccounting) {
        boolean pair = version.equals("26.1.2");
        boolean unpaid = originalAccounting && pair;
        return switch (label) {
            case "sushi-cooler_box" -> List.of(
                    take("stone", 11, "minecraft:stone", 1),
                    new TitaniumAction("reject", Target.SLOT, 19, 0, false, true,
                            (m,p,c) -> is(c, "minecraft:stone", 1) && empty(m, 20) && inventory(p, "minecraft:stone") == 0),
                    new TitaniumAction("return", Target.PLAYER, 11, 0, false, false,
                            (m,p,c) -> c.isEmpty() && inventory(p, "minecraft:stone") == 1),
                    take("first", 9, RICE, 1), put("start", 0, RICE, 1), take("second", 10, RICE, 1),
                    new TitaniumAction("combined", Target.SLOT, 19, 0, false, true,
                            (m,p,c) -> c.isEmpty() && portion(m.getSlot(0).getItem(), RICE, 50)
                                    && !m.getSlot(19).hasItem() && inventory(p, RICE) == 0),
                    retrieve("collect", 0, RICE), store("stored", 9, RICE, 50));
            case "sushi-fermentation_barrel" -> ferment(pair, unpaid);
            case "sushi-rice_cooker" -> cook(pair, unpaid);
            case "sushi-roller" -> {
                TitaniumAction.Check result = (m,p,c) -> c.isEmpty()
                        && is(m.getSlot(0).getItem(), NORI, unpaid ? 3 : 1)
                        && portion(m.getSlot(1).getItem(), RICE, unpaid ? 50 : 44)
                        && portion(m.getSlot(6).getItem(), SOY, unpaid ? 20 : 19)
                        && inventory(p, SALMON) == 1 && (!(p instanceof ServerPlayer server) || products(server) == 1);
                var actions = new ArrayList<>(List.of(
                    take("fish", 9, SALMON, 1), put("maki", 2, SALMON, 1),
                    new TitaniumAction("onigiri", Target.BUTTON, -11, 99, false, true, (m,p,c) -> c.isEmpty()
                            && selected(m, 4) && !m.getSlot(2).hasItem() && inventory(p, SALMON) == 1),
                    take("seaweed", 10, NORI, 3), put("nori", 0, NORI, 3),
                    take("rice", 11, RICE, 1), put("grain", 1, RICE, 1),
                    take("spice", 12, SOY, 1), put("soy", 6, SOY, 1),
                    weight("increase", false, 1), weight("decrease", true, 0), weight("weighted", false, 1),
                    new TitaniumAction("reopened", Target.REOPEN, 0, 0, false, true, (m,p,c) -> c.isEmpty()
                            && loaded(m, 1) && !m.getSlot(2).hasItem() && inventory(p, SALMON) == 1),
                    new TitaniumAction(observed("crafted", unpaid), Target.BUTTON, 157, 29, false, true, result)));
                if (pair) actions.add(new TitaniumAction(observed("reloaded", unpaid), Target.REOPEN, 0, 0, false, true, result));
                yield actions;
            }
            default -> throw new IllegalArgumentException(label);
        };
    }

    private static boolean running(AbstractContainerMenu menu) throws ReflectiveOperationException {
        var tile = provider(menu);
        var bar = tile.getClass().getMethod("getBar").invoke(tile);
        return (int) bar.getClass().getMethod("getProgress").invoke(bar) >= 10;
    }

    private static ItemStack portion(Item item, int amount) {
        try {
            return (ItemStack) item.getClass().getMethod("withAmount", int.class).invoke(item, amount);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot prepare Sushi Go Crafting portion for " + item, e);
        }
    }

    private static boolean portion(ItemStack stack, String item, int expected) throws ReflectiveOperationException {
        if (!is(stack, item, 1)) return false;
        int amount = portionSize(stack);
        // Fermentation rolls the amount in the publisher's configured range.
        return expected < 0 ? amount > 0 : expected == amount;
    }

    private static int portionSize(ItemStack stack) throws ReflectiveOperationException {
        return (int) stack.getItem().getClass().getMethod("getCurrentAmount", ItemStack.class).invoke(stack.getItem(), stack);
    }

    private static boolean empty(AbstractContainerMenu menu, int slots) {
        for (int i = 0; i < slots; i++) if (menu.getSlot(i).hasItem()) return false;
        return true;
    }

    private static int products(ServerPlayer player) throws ReflectiveOperationException {
        int found = 0;
        for (int i = 0; i < 36; i++) found += onigiri(player.getInventory().getItem(i));
        // RollerTile drops the finished food at the block. It may already have been picked up.
        for (ItemEntity entity : player.level().getEntitiesOfClass(ItemEntity.class, new AABB(player.blockPosition()).inflate(8)))
            found += onigiri(entity.getItem());
        return found;
    }

    private static int onigiri(ItemStack stack) throws ReflectiveOperationException {
        if (stack.isEmpty() || !stack.getItem().getClass().getSimpleName().equals("FoodItem")) return 0;
        Object food = stack.getItem().getClass().getMethod("getType").invoke(stack.getItem());
        return "onigiri".equals(food.getClass().getMethod("getName").invoke(food)) ? stack.getCount() : 0;
    }

    public static boolean selected(AbstractContainerMenu menu, int index) {
        try {
            var machine = provider(menu);
            var selected = machine.getClass().getDeclaredField("selected");
            selected.setAccessible(true);
            var api = Class.forName("com.buuz135.sushigocrafting.api.impl.FoodAPI");
            var instance = api.getMethod("get").invoke(null);
            var foods = (List<?>) api.getMethod("getFoodTypes").invoke(instance);
            var type = Class.forName("com.buuz135.sushigocrafting.api.IFoodType");
            return type.getMethod("getName").invoke(foods.get(index)).equals(selected.get(machine));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the Sushi Go Crafting roller", e);
        }
    }
}
