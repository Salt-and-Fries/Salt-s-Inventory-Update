package org.siu.fixture;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Use the two extremes of the five positional hotbar tiers. */
public final class VestFixture {
    public static final String LARGE = "utilityvest:netherite_utility_vest";
    public static final String SMALL = "utilityvest:leather_utility_vest";
    public static final String BANKS = "utilityvest:inventory_menu_five";
    public static final String FILTER = "utilityvest:filter_menu_one";
    public static final CurioGear BODY = new CurioGear("body", 0);
    private static final String CLIENT = "dev.satherov.utilityvest.client.";

    private VestFixture() {}

    public static void seed(ServerPlayer player, Item item) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        player.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
        player.inventoryMenu.broadcastFullState();
    }

    public static boolean three(ItemStack stack) {
        return stack.is(Items.DIAMOND) && stack.getCount() == 3;
    }

    public static boolean contents(AbstractContainerMenu menu, boolean filter, boolean filled) {
        var slot = menu.getSlot(0).getItem();
        return menu.slots.size() == (filter ? 45 : 81)
                && (filled ? three(slot) : slot.isEmpty());
    }

    public static boolean stored(ServerPlayer player, AbstractContainerMenu menu, boolean filter, boolean filled) {
        ItemStack source = player.getInventory().getItem(9);
        return contents(menu, filter, filled) && (filter ? three(source) : source.isEmpty())
                && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
    }

    private static KeyMapping key(String field) throws ReflectiveOperationException {
        return (KeyMapping) Class.forName(CLIENT + "input.UVKeybindManager").getField(field).get(null);
    }

    public static void worn() {
        try {
            HostedInput.press(key("GUI_KEY"));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot activate the equipped vest", error);
        }
    }

    public static void wheel(boolean down) {
        try {
            HostedInput.hold(key("RADIAL_KEY"), down);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot operate the vest wheel", error);
        }
    }

    public static boolean row(Screen screen, boolean initial) {
        if (screen == null || !screen.getClass().getName().equals(CLIENT + "screen.RadialMenuScreen")) return false;
        try {
            var row = screen.getClass().getDeclaredField("row");
            row.setAccessible(true);
            int value = row.getInt(screen);
            return initial ? value == 0 : value == 1 || value == 4;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect the active vest bank", error);
        }
    }

    public static void scroll(Screen screen) {
        try {
            Screen.class.getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                    .invoke(screen, 0.0, 0.0, 0.0, -1.0);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot scroll the vest wheel", error);
        }
    }
}
