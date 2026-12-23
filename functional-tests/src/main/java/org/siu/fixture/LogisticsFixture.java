package org.siu.fixture;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** A normal right-click opens either workbench according to the wrench's stored mode. */
public final class LogisticsFixture {
    public static final String PREFIX = "logisticsnetworks:";
    public static final List<String> HELD = List.of("small_filter", "medium_filter", "big_filter",
            "mod_filter", "name_filter", "pattern_setter", "recipe_card", "clipboard", "mass_placement");

    private LogisticsFixture() {}

    public static String menu(String name) {
        return PREFIX + (name.endsWith("_filter") ? "filter" : name) + "_menu";
    }

    public static String item(String name) {
        return PREFIX + (name.equals("clipboard") || name.equals("mass_placement") ? "wrench" : name);
    }

    public static final String FILTER = "ln-medium_filter";
    public static final String RECIPE = "ln-recipe_card";
    public static final String CLIPBOARD = "ln-clipboard";

    public static boolean edits(String name) {
        return FILTER.equals(name) || RECIPE.equals(name) || CLIPBOARD.equals(name);
    }

    public static void seed(ServerPlayer player, String name, ItemStack stack) {
        if (edits(name)) player.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
        configure(name, stack);
    }

    private static Object read(Object owner, String getter) {
        try {
            return owner.getClass().getMethod(getter).invoke(owner);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Logistics Networks " + getter, failure);
        }
    }

    public static boolean toggled(AbstractContainerMenu menu, String name) {
        if (name.equals(FILTER)) return Boolean.TRUE.equals(read(menu, "isBlacklistMode"));
        if (name.equals(CLIPBOARD)) return Boolean.FALSE.equals(read(read(menu, "getClipboard"), "isRenderVisible"));
        return Boolean.TRUE.equals(read(read(menu, "data"), "blocking"));
    }

    public static boolean channel(AbstractContainerMenu menu) {
        return Integer.valueOf(1).equals(read(menu, "getSelectedChannel"));
    }

    public static boolean sample(AbstractContainerMenu menu, String name) {
        if (name.equals(FILTER)) return menu.getSlot(0).getItem().is(Items.COAL);
        var items = (List<?>) read(read(menu, "data"), "ingredients");
        if (items.size() != 1 || !Integer.valueOf(3).equals(read(items.get(0), "count"))) return false;
        Object item = ((java.util.Optional<?>) read(items.get(0), "item")).orElse(null);
        return item == Items.COAL || item != null && read(item, "toStack") instanceof ItemStack stack && stack.is(Items.COAL);
    }

    public static boolean saved(ServerPlayer player, AbstractContainerMenu menu, String name) {
        var original = player.getInventory().getItem(9);
        if (!toggled(menu, name) || !original.is(Items.COAL) || original.getCount() != 3 || !menu.getCarried().isEmpty())
            return false;
        if (name.equals(CLIPBOARD)) return channel(menu);
        if (!sample(menu, name)) return false;
        if (name.equals(FILTER)) return true;
        var data = read(menu, "data");
        try {
            return data.equals(data.getClass().getMethod("of", ItemStack.class).invoke(null, player.getMainHandItem()));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read back recipe card data", failure);
        }
    }

    public static void configure(String label, ItemStack tool) {
        if (!label.equals("ln-clipboard") && !label.equals("ln-mass_placement")) return;
        try {
            var wrench = tool.getItem().getClass();
            var mode = Class.forName(wrench.getName() + "$Mode");
            var choice = mode.getField(label.equals("ln-clipboard") ? "COPY_PASTE" : "MASS_PLACEMENT").get(null);
            wrench.getMethod("setMode", ItemStack.class, mode).invoke(null, tool, choice);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot configure the Logistics Networks wrench", failure);
        }
    }
}
