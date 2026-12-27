package org.siu.fixture;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The first bank can be assigned to the hotbar. Templates are ghost copies. */
public final class VestFixture {
    public static final Route BANKS = new Route(5, false);
    public static final Route FILTER = new Route(1, true);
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

    public record Route(int rows, boolean filter) {
        private static final String[] MATERIALS = {"leather", "iron", "gold", "diamond", "netherite"};
        private static final String[] COUNTS = {"one", "two", "three", "four", "five"};

        public String item() { return "utilityvest:" + MATERIALS[rows - 1] + "_utility_vest"; }
        public String menu() { return "utilityvest:" + (filter ? "filter" : "inventory") + "_menu_" + COUNTS[rows - 1]; }
        public String label() {
            String name = filter ? "vest-filter" : "vest-banks";
            return firstCell() ? name : name + "-" + rows;
        }
        private boolean firstCell() { return equals(BANKS) || equals(FILTER); }
        public String loaded() { return firstCell() ? (filter ? "vest-template" : "vest-stored") : label() + "-stored"; }
        public int target() { return firstCell() ? 0 : rows * 9 - 1; }

        public boolean contents(AbstractContainerMenu menu, boolean filled) {
            if (menu.slots.size() != rows * 9 + 36) return false;
            for (int i = 0; i < rows * 9; i++) {
                var stack = menu.getSlot(i).getItem();
                if (filled && i == target() ? !three(stack) : !stack.isEmpty()) return false;
            }
            return true;
        }

        public boolean stored(ServerPlayer player, AbstractContainerMenu menu, boolean filled) {
            var inventory = player.getInventory();
            return contents(menu, filled) && (filter ? three(inventory.getItem(9)) : inventory.getItem(9).isEmpty())
                    && inventory.countItem(Items.DIAMOND) == (filter ? 3 : 0)
                    && player.inventoryMenu.getCarried().isEmpty() && menu.getCarried().isEmpty();
        }
    }

    public static void otherRoutes(java.util.function.Consumer<Route> visit) {
        for (int i = 1; i <= 5; i++) {
            if (i != BANKS.rows) visit.accept(new Route(i, false));
            if (i != FILTER.rows) visit.accept(new Route(i, true));
        }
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
