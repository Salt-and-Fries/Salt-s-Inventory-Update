package org.siu.fixture;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Read the publisher's persisted value after the original or desktop editor has closed. */
public final class LaserFixture {
    public static final String FILTER = "laser-filter_basic";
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

    public static void seed(Player player, net.minecraft.world.item.Item card) {
        player.getInventory().setItem(9, new ItemStack(card));
        player.inventoryMenu.broadcastFullState();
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
}
