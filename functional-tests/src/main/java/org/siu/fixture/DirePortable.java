package org.siu.fixture;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Check the held stack and the stack actually drawn by the portable screen independently. */
public enum DirePortable {
    FUEL("fuel", "fuelCanister", "getFuelLevel", 1600),
    POTION("potion", "potionCanister", "getPotionAmount", 250),
    GENERATOR("generator", "pocketGenerator", "FORGE_ENERGY", 1600);

    private final String kind;
    private final String screenField;
    private final String getter;
    private final int amount;

    DirePortable(String kind, String screenField, String getter, int amount) {
        this.kind = kind;
        this.screenField = screenField;
        this.getter = getter;
        this.amount = amount;
    }

    public static DirePortable forItem(String id) {
        return switch (id) {
            case DireFixture.MOD + "fuel_canister" -> FUEL;
            case DireFixture.MOD + "potion_canister" -> POTION;
            case DireFixture.MOD + "pocket_generator" -> GENERATOR;
            default -> null;
        };
    }

    public String frame() {
        return "dire-" + kind + (this == GENERATOR ? "-burning" : "-filled");
    }

    private static Item item(String path) {
        var items = BuiltInRegistries.ITEM;
        return items.stream().filter(i -> ("minecraft:" + path).equals(items.getKey(i).toString())).findFirst().orElseThrow();
    }

    public static void seed(Player player, String id) {
        var type = forItem(id);
        if (type == null) return;
        try {
            var stack = type != POTION ? new ItemStack(item("coal")) :
                    (ItemStack) Class.forName("net.minecraft.world.item.alchemy.PotionContents")
                            .getMethod("createItemStack", Item.class, net.minecraft.core.Holder.class).invoke(null,
                                    item("potion"), Class.forName("net.minecraft.world.item.alchemy.Potions")
                                            .getField("SWIFTNESS").get(null));
            player.getInventory().setItem(10, stack);
            if (type == FUEL) {
                player.getInventory().setItem(11, stack.copy());
                player.getInventory().setItem(12, new ItemStack(item("dirt")));
                player.getInventory().setItem(13, new ItemStack(item("coal"), 2));
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot prepare a swiftness potion", e);
        }
    }

    private int amount(ItemStack stack) {
        if (stack.getCount() != 1 || this != forItem(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())) return -1;
        try {
            if (this == GENERATOR) return component(stack, getter);
            return (int) stack.getItem().getClass().getMethod(getter, ItemStack.class).invoke(null, stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(getter, e);
        }
    }

    private static int component(ItemStack stack, String name) throws ReflectiveOperationException {
        var data = Class.forName("com.direwolf20.justdirethings.common.items.datacomponents.JustDireDataComponents");
        var type = ((java.util.function.Supplier<?>) data.getField(name).get(null)).get();
        var value = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                .invoke(stack, type);
        return value == null ? 0 : ((Number) value).intValue();
    }

    // The generator consumes one piece of coal at the configured burn speed. The otherwise
    // empty player inventory has no FE sink, so every elapsed fuel tick must be accounted for.
    private boolean charged(ItemStack stack) {
        int actual = amount(stack);
        if (this != GENERATOR) return actual == amount;
        if (actual <= 0) return false;
        try {
            var item = stack.getItem();
            int speed = (int) item.getClass().getMethod("getBurnSpeedMultiplier", ItemStack.class).invoke(item, stack);
            int rate = (int) item.getClass().getMethod("getFePerFuelTick").invoke(item);
            int max = component(stack, "POCKETGEN_MAXBURN");
            int left = component(stack, "POCKETGEN_COUNTER");
            return speed > 0 && max == amount / speed && left > 0 && left < max && actual == (max - left) * speed * rate;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read generator burn rate", failure);
        }
    }

    public String state(Player player, AbstractContainerMenu menu) {
        return kind + (this == GENERATOR ? " fuel ticks " : " expected per item ") + amount + " held " + amount(player.getMainHandItem())
                + " input " + menu.getSlot(0).getItem() + " inventory " + player.getInventory().getItem(10)
                + " carried " + menu.getCarried();
    }

    private ItemStack displayedStack(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField(screenField);
            field.setAccessible(true);
            return (ItemStack) field.get(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read " + kind + " gauge", e);
        }
    }

    public int displayed(Object screen) {
        if (this != GENERATOR) return amount(displayedStack(screen));
        try {
            var field = screen.getClass().getDeclaredField("energyStorage");
            field.setAccessible(true);
            var storage = field.get(screen);
            var read = field.getType().getSimpleName().equals("IEnergyStorage") ? "getEnergyStored" : "getAmountAsInt";
            return (int) field.getType().getMethod(read).invoke(storage);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect pocket generator energy", failure);
        }
    }

    public boolean display(Object screen) {
        var stack = displayedStack(screen);
        return charged(stack) && amount(stack) == displayed(screen);
    }

    public boolean charged(Player player, AbstractContainerMenu menu, boolean collected) {
        var slot = menu.getSlot(0).getItem();
        var inventory = player.getInventory().getItem(10);
        return charged(player.getMainHandItem())
                && (this != POTION || collected ? slot.isEmpty() : bottle(slot))
                && (this == POTION && collected ? bottle(inventory) : inventory.isEmpty());
    }

    public boolean fuelCount(Player player, AbstractContainerMenu menu, boolean quickMoved) {
        var inventory = player.getInventory();
        return this == FUEL && amount(player.getMainHandItem()) == (quickMoved ? 4 : 2) * amount
                && !menu.getSlot(0).hasItem() && inventory.countItem(item("coal")) == (quickMoved ? 0 : 2)
                && (quickMoved ? inventory.getItem(13).isEmpty() : inventory.getItem(13).getCount() == 2)
                && inventory.getItem(10).isEmpty() && inventory.getItem(11).isEmpty()
                && inventory.getItem(12).is(item("dirt")) && inventory.getItem(12).getCount() == 1;
    }

    public static void repeatFuel(HostedSteps steps, java.util.function.IntSupplier carried,
                                  java.util.function.IntConsumer pick, Runnable input) {
        steps.add("dire-dirt-pick", () -> pick.accept(12), () -> carried.getAsInt() == 1, () -> {}, 5);
        steps.add("dire-dirt-reject", input, () -> carried.getAsInt() == 1, () -> {}, 5);
        steps.add("dire-dirt-return", () -> pick.accept(12), () -> carried.getAsInt() == 0, () -> {}, 5);
        steps.add("dire-coal-pick", () -> pick.accept(11), () -> carried.getAsInt() == 1, () -> {}, 5);
        steps.add("dire-coal-again", input, () -> carried.getAsInt() == 0, () -> {}, 9);
    }

    private static boolean bottle(ItemStack stack) {
        return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("minecraft:glass_bottle");
    }
}
