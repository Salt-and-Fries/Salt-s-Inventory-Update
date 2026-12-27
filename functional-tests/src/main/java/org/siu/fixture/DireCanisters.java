package org.siu.fixture;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Check the held stack and the stack actually drawn by the portable screen independently. */
public enum DireCanisters {
    FUEL("fuel", "getFuelLevel", 1600),
    POTION("potion", "getPotionAmount", 250);

    private final String kind;
    private final String getter;
    private final int amount;

    DireCanisters(String kind, String getter, int amount) {
        this.kind = kind;
        this.getter = getter;
        this.amount = amount;
    }

    public static DireCanisters forItem(String id) {
        return switch (id) {
            case DireFixture.MOD + "fuel_canister" -> FUEL;
            case DireFixture.MOD + "potion_canister" -> POTION;
            default -> null;
        };
    }

    public String frame() {
        return "dire-" + kind + "-filled";
    }

    private static Item item(String path) {
        var items = BuiltInRegistries.ITEM;
        return items.stream().filter(i -> ("minecraft:" + path).equals(items.getKey(i).toString())).findFirst().orElseThrow();
    }

    public static void seed(Player player, String id) {
        var type = forItem(id);
        if (type == null) return;
        try {
            var stack = type == FUEL ? new ItemStack(item("coal")) :
                    (ItemStack) Class.forName("net.minecraft.world.item.alchemy.PotionContents")
                            .getMethod("createItemStack", Item.class, net.minecraft.core.Holder.class).invoke(null,
                                    item("potion"), Class.forName("net.minecraft.world.item.alchemy.Potions")
                                            .getField("SWIFTNESS").get(null));
            player.getInventory().setItem(10, stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot prepare a swiftness potion", e);
        }
    }

    private int amount(ItemStack stack) {
        if (stack.getCount() != 1 || this != forItem(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())) return -1;
        try {
            return (int) stack.getItem().getClass().getMethod(getter, ItemStack.class).invoke(null, stack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(getter, e);
        }
    }

    public String state(Player player, AbstractContainerMenu menu) {
        return kind + " expected " + amount + " held " + amount(player.getMainHandItem())
                + " input " + menu.getSlot(0).getItem() + " inventory " + player.getInventory().getItem(10)
                + " carried " + menu.getCarried();
    }

    public int displayed(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField(kind + "Canister");
            field.setAccessible(true);
            return amount((ItemStack) field.get(screen));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read " + kind + " gauge", e);
        }
    }

    public boolean display(Object screen) {
        return displayed(screen) == amount;
    }

    public boolean charged(Player player, AbstractContainerMenu menu, boolean collected) {
        var slot = menu.getSlot(0).getItem();
        var inventory = player.getInventory().getItem(10);
        return amount(player.getMainHandItem()) == amount
                && (this == FUEL || collected ? slot.isEmpty() : bottle(slot))
                && (this == POTION && collected ? bottle(inventory) : inventory.isEmpty());
    }

    private static boolean bottle(ItemStack stack) {
        return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("minecraft:glass_bottle");
    }
}
