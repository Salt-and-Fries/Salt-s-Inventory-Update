package org.siu.fixture;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Read the publisher's persisted value after the original or desktop editor has closed. */
public final class LaserFixture {
    public static final String FILTER = "laser-filter_basic";
    public static final String COUNT = "laser-filter_count";
    public static final String HOLDER_ID = "laserio:card_holder";
    public static final String EXTRA_ID = "laserio:card_redstone";
    public static final String CARD = "laser-card_item";

    private LaserFixture() {}

    public static boolean edited(String name) { return FILTER.equals(name) || CARD.equals(name); }

    private static boolean expected(String name, Object value) {
        return CARD.equals(name) ? ((Number) value).intValue() == 1 : Boolean.FALSE.equals(value);
    }

    public static boolean changed(String name, Object screen) {
        try {
            var field = screen.getClass().getDeclaredField(CARD.equals(name) ? "currentMode" : "isAllowList");
            field.setAccessible(true);
            return expected(name, field.get(screen));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing LaserIO control " + name, failure);
        }
    }

    public static final String NODE = "laser-node";
    public static final String SETTINGS = "LaserNodeSettingsScreen";
    public static final String CARD_ID = "laserio:card_item";

    public static final String CLONER_ID = "laserio:card_cloner";

    public static void seed(Player player, Item card, Item cloner) {
        player.getInventory().setItem(9, new ItemStack(card));
        player.getInventory().setItem(10, new ItemStack(card));
        player.getInventory().setItem(11, new ItemStack(cloner));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean copied(AbstractContainerMenu menu, ItemStack cloner, boolean pasted) {
        var source = menu.getSlot(0).getItem();
        var target = menu.getSlot(1).getItem();
        if (!side(menu, 2) || !saved(CARD, source) || !target.is(source.getItem()) || target.getCount() != 1
                || saved(CARD, target) != pasted || cloner.getCount() != 1) return false;
        try {
            var type = Class.forName("com.direwolf20.laserio.common.items.CardCloner");
            return type.isInstance(cloner.getItem()) && source.getItem().toString().equals(
                    type.getMethod("getItemType", ItemStack.class).invoke(null, cloner.copy()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing LaserIO cloner settings", failure);
        }
    }

    public static boolean conserved(Player player, AbstractContainerMenu menu) {
        var inventory = player.getInventory();
        var returned = inventory.getItem(11);
        return copied(menu, returned, true) && inventory.countItem(returned.getItem()) == 1
                && inventory.countItem(menu.getSlot(0).getItem().getItem()) == 0
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    public static boolean side(AbstractContainerMenu menu, int side) {
        if (menu == null || !menu.getClass().getSimpleName().equals("LaserNodeContainer")) return false;
        try {
            return menu.getClass().getField("side").getByte(menu) == side;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing node face", failure);
        }
    }

    public static boolean color(AbstractContainerMenu menu) {
        try {
            var tile = menu.getClass().getField("tile").get(menu);
            var color = (java.awt.Color) tile.getClass().getMethod("getColor").invoke(tile);
            return color.getRed() > 0 && color.getRed() < 200 && color.getGreen() == 0 && color.getBlue() == 0;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing node color", failure);
        }
    }

    public static boolean saved(String name, Player player) {
        return saved(name, player.getMainHandItem());
    }

    public static boolean saved(String name, ItemStack held) {
        if (held.isEmpty() || held.getCount() != 1) return false;
        try {
            String type = CARD.equals(name) ? "cards.BaseCard" : "filters.BaseFilter";
            var owner = Class.forName("com.direwolf20.laserio.common.items." + type);
            var getter = owner.getMethod(CARD.equals(name) ? "getTransferMode" : "getAllowList", ItemStack.class);
            return expected(name, getter.invoke(null, held));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing LaserIO item settings " + name, failure);
        }
    }

    public static boolean sample(AbstractContainerMenu menu, boolean set) {
        var stack = menu.getSlot(0).getItem();
        return set ? stack.is(Items.COAL) && stack.getCount() == 1 : stack.isEmpty();
    }

    public static boolean counted(AbstractContainerMenu menu, Player player, int count) {
        return counted(menu, player, 0, count);
    }

    public static boolean counted(AbstractContainerMenu menu, Player player, int slot, int count) {
        var sample = menu.getSlot(slot).getItem();
        var returned = player.getInventory().getItem(9);
        return sample.is(Items.COAL) && sample.getCount() == count && returned.is(Items.COAL)
                && returned.getCount() == 3 && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static void supplyHolder(Player player, Item holder, Item card) {
        var stack = new ItemStack(holder);
        try {
            holder.getClass().getMethod("getUUID", ItemStack.class).invoke(null, stack);
            var deposit = holder.getClass().getMethod("addCardToInventory", ItemStack.class, ItemStack.class);
            for (int i = 0; i < 2; i++)
                if (!((ItemStack) deposit.invoke(null, stack, new ItemStack(card))).isEmpty())
                    throw new IllegalStateException("LaserIO rejected a spare card");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot fill the LaserIO card holder", failure);
        }
        player.getInventory().setItem(12, stack);
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean holder(AbstractContainerMenu menu, ItemStack cursor, Item card, int left) {
        var slot = menu.getSlot(10).getItem();
        if (!side(menu, 5) || !slot.is(card) || slot.getCount() != left) return false;
        for (int i = 0; i < 25; i++)
            if (i != 10 && menu.getSlot(i).hasItem()) return false;
        return left == 2 ? cursor.isEmpty() : cursor.is(card) && cursor.getCount() == 1;
    }
}
