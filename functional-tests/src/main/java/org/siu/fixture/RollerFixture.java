package org.siu.fixture;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Shared Sushi Go Crafting stock, gestures and original machine state checks. */
public final class RollerFixture {
    private RollerFixture() {}

    private static final String BASE = "sushigocrafting:";
    private static final String RICE = BASE + "cooked_rice";
    private static final String SALMON = BASE + "salmon_fillet";
    private static final String NORI = BASE + "nori_sheets";
    private static final String SOY = BASE + "soy_sauce";

    public static void seed(String label, ServerPlayer player, Function<String, Item> item) {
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
                inventory.setItem(12, new ItemStack(item.apply("minecraft:charcoal")));
            }
            case "sushi-fermentation_barrel" -> {
                inventory.setItem(9, new ItemStack(item.apply("minecraft:water_bucket")));
                inventory.setItem(10, new ItemStack(item.apply(BASE + "soy_bean")));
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

    public enum Target { PLAYER, SLOT, BUTTON, WAIT, REOPEN }
    @FunctionalInterface
    public interface Check {
        boolean matches(AbstractContainerMenu menu, Player player, ItemStack cursor) throws ReflectiveOperationException;
    }

    /** The two clients deliver the same gesture in their own coordinate systems. */
    public record Action(String name, Target target, int x, int y, boolean right, boolean capture, Check check) {
        public boolean matches(AbstractContainerMenu menu, Player player, ItemStack cursor) {
            try {
                return check.matches(menu, player, cursor);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read Sushi Go Crafting at " + name, e);
            }
        }
    }

    private static Action take(String name, int playerSlot, String item, int count) {
        return new Action(name, Target.PLAYER, playerSlot, 0, false, false,
                (m,p,c) -> p.getInventory().getItem(playerSlot).isEmpty() && is(c, item, count));
    }

    private static Action put(String name, int slot, String item, int count) {
        return new Action(name, Target.SLOT, slot, 0, false, false,
                (m,p,c) -> c.isEmpty() && is(m.getSlot(slot).getItem(), item, count));
    }

    private static Action retrieve(String name, int slot, String item) {
        return new Action(name, Target.SLOT, slot, 0, false, false,
                (m,p,c) -> !m.getSlot(slot).hasItem() && is(c, item, 1));
    }

    private static Action store(String name, int playerSlot, String item, int amount) {
        return new Action(name, Target.PLAYER, playerSlot, 0, false, true,
                (m,p,c) -> c.isEmpty() && portion(p.getInventory().getItem(playerSlot), item, amount)
                        && empty(m, m.slots.size() - 36) && inventory(p, item) == 1);
    }

    private static Action fill(String name, boolean rice) {
        return new Action(name, Target.BUTTON, rice ? 77 : 68, rice ? 36 : 55, false, true,
                (m,p,c) -> is(c, "minecraft:bucket", 1) && p.getInventory().getItem(9).isEmpty()
                        && water(m, rice) == 1000);
    }

    private static Action stowBucket(String name) {
        return new Action(name, Target.PLAYER, 9, 0, false, false,
                (m,p,c) -> c.isEmpty() && is(p.getInventory().getItem(9), "minecraft:bucket", 1));
    }

    private static Action weight(String name, boolean right, int expected) {
        return new Action(name, Target.BUTTON, 112, 57, right, true, (m,p,c) ->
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

    public static List<Action> actions(String label) {
        return switch (label) {
            case "sushi-cooler_box" -> List.of(
                    take("stone", 11, "minecraft:stone", 1),
                    new Action("reject", Target.SLOT, 19, 0, false, true,
                            (m,p,c) -> is(c, "minecraft:stone", 1) && empty(m, 20) && inventory(p, "minecraft:stone") == 0),
                    new Action("return", Target.PLAYER, 11, 0, false, false,
                            (m,p,c) -> c.isEmpty() && inventory(p, "minecraft:stone") == 1),
                    take("first", 9, RICE, 1), put("start", 0, RICE, 1), take("second", 10, RICE, 1),
                    new Action("combined", Target.SLOT, 19, 0, false, true,
                            (m,p,c) -> c.isEmpty() && portion(m.getSlot(0).getItem(), RICE, 50)
                                    && !m.getSlot(19).hasItem() && inventory(p, RICE) == 0),
                    retrieve("collect", 0, RICE), store("stored", 9, RICE, 50));
            case "sushi-fermentation_barrel" -> List.of(
                    take("water", 9, "minecraft:water_bucket", 1), fill("filled", false), stowBucket("bucket"),
                    take("beans", 10, BASE + "soy_bean", 1),
                    new Action("brewing", Target.SLOT, 0, 0, false, true, (m,p,c) -> c.isEmpty()
                            && is(m.getSlot(0).getItem(), BASE + "soy_bean", 1) && running(m)),
                    new Action("fermented", Target.WAIT, 0, 0, false, true,
                            (m,p,c) -> c.isEmpty() && !m.getSlot(0).hasItem() && portion(m.getSlot(1).getItem(), SOY, -1)
                                    && water(m, false) == 750),
                    retrieve("collect", 1, SOY), store("stored", 10, SOY, -1));
            case "sushi-rice_cooker" -> List.of(
                    take("water", 9, "minecraft:water_bucket", 1), fill("filled", true), stowBucket("bucket"),
                    take("rice", 10, BASE + "rice", 1), put("first", 0, BASE + "rice", 1),
                    take("more", 11, BASE + "rice", 1), put("last", 3, BASE + "rice", 1),
                    take("fuel", 12, "minecraft:charcoal", 1),
                    new Action("cooking", Target.SLOT, 5, 0, false, true,
                            (m,p,c) -> c.isEmpty() && m.getSlot(0).hasItem() && m.getSlot(3).hasItem() && running(m)),
                    new Action("cooked", Target.WAIT, 0, 0, false, true,
                            (m,p,c) -> c.isEmpty() && empty(m, 4) && portion(m.getSlot(4).getItem(), RICE, 100)
                                    && !m.getSlot(5).hasItem() && water(m, true) == 0),
                    retrieve("collect", 4, RICE), store("stored", 10, RICE, 100));
            case "sushi-roller" -> List.of(
                    take("fish", 9, SALMON, 1), put("maki", 2, SALMON, 1),
                    new Action("onigiri", Target.BUTTON, -11, 99, false, true, (m,p,c) -> c.isEmpty()
                            && selected(m, 4) && !m.getSlot(2).hasItem() && inventory(p, SALMON) == 1),
                    take("seaweed", 10, NORI, 3), put("nori", 0, NORI, 3),
                    take("rice", 11, RICE, 1), put("grain", 1, RICE, 1),
                    take("spice", 12, SOY, 1), put("soy", 6, SOY, 1),
                    weight("increase", false, 1), weight("decrease", true, 0), weight("weighted", false, 1),
                    new Action("reopened", Target.REOPEN, 0, 0, false, true, (m,p,c) -> c.isEmpty()
                            && loaded(m, 1) && !m.getSlot(2).hasItem() && inventory(p, SALMON) == 1),
                    new Action("crafted", Target.BUTTON, 157, 29, false, true, (m,p,c) -> c.isEmpty()
                            && is(m.getSlot(0).getItem(), NORI, 1) && portion(m.getSlot(1).getItem(), RICE, 44)
                            && portion(m.getSlot(6).getItem(), SOY, 19) && inventory(p, SALMON) == 1
                            && (!(p instanceof ServerPlayer server) || products(server) == 1)));
            default -> throw new IllegalArgumentException(label);
        };
    }

    private static Object provider(AbstractContainerMenu menu) throws ReflectiveOperationException {
        return menu.getClass().getMethod("getProvider").invoke(menu);
    }

    private static int water(AbstractContainerMenu menu, boolean rice) throws ReflectiveOperationException {
        var tile = provider(menu);
        var field = tile.getClass().getDeclaredField(rice ? "water" : "fluid");
        field.setAccessible(true);
        var tank = field.get(tile);
        return (int) tank.getClass().getMethod("getFluidAmount").invoke(tank);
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
        int amount = (int) stack.getItem().getClass().getMethod("getCurrentAmount", ItemStack.class).invoke(stack.getItem(), stack);
        // Fermentation rolls the amount in the publisher's configured range.
        return expected < 0 ? amount > 0 : expected == amount;
    }

    private static boolean empty(AbstractContainerMenu menu, int slots) {
        for (int i = 0; i < slots; i++) if (menu.getSlot(i).hasItem()) return false;
        return true;
    }

    private static boolean is(ItemStack stack, String id, int count) {
        return stack.getCount() == count && id.equals(String.valueOf(BuiltInRegistries.ITEM.getKey(stack.getItem())));
    }

    private static int inventory(Player player, String id) {
        int result = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (!stack.isEmpty() && is(stack, id, stack.getCount())) result += stack.getCount();
        }
        return result;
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
