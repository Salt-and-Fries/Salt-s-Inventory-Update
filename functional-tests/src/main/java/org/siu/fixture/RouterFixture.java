package org.siu.fixture;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared physical inputs for the stock and hosted Modular Routers probes. */
public final class RouterFixture {
    public static final String ROUTER = "modularrouters:modular_router";
    public static final String PULLER = "modularrouters:puller_module_1";
    public static final String MOD_FILTER = "modularrouters:mod_filter";
    public static final String BASIC = "modularrouters:module_basic";
    public static final int MODULE = 37;

    private RouterFixture() {}

    /** Keep the observer independent of the optional addon.
     * Read the actual data components to distinguish edits from transient button animation. */
    public record Chemical(String step, int x, int y, String holder, String defaults, String property) {
        public static Chemical forItem(String id) {
            return switch (id) {
                case "mekanisticrouters:chemical_module_mk1" -> new Chemical("mr-direction", 156, 52,
                        "CHEMICAL_SETTINGS", "ChemicalSettings", "direction");
                case "mekanisticrouters:chemical_refill_module" -> new Chemical("mr-section", 177, 40,
                        "REFILL_SETTINGS", "ChemicalRefillModule$RefillSettings", "section");
                default -> null;
            };
        }

        public String read(ItemStack stack) {
            String pkg = "com.matyrobbrt.mekanisticrouters.";
            try {
                var entry = Class.forName(pkg + "MekRouters").getField(holder).get(null);
                var type = ((java.util.function.Supplier<?>) entry).get();
                var value = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                        .invoke(stack, type);
                if (value == null) value = Class.forName(pkg + "item." + defaults).getField("DEFAULT").get(null);
                return ((Enum<?>) value.getClass().getMethod(property).invoke(value)).name();
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read " + holder + " from the module", failure);
            }
        }
    }

    public static void prepare(ServerPlayer owner, Item module, Item filter) {
        owner.getInventory().clearContent();
        owner.getInventory().setItem(9, new ItemStack(module));
        owner.getInventory().setItem(10, new ItemStack(filter));
        owner.inventoryMenu.broadcastFullState();
    }

    public static boolean installed(AbstractContainerMenu menu, Item item) {
        return menu.slots.size() > MODULE && menu.getSlot(MODULE).getItem().is(item);
    }

    public static boolean nested(AbstractContainerMenu menu, Item filter) {
        var ghost = menu.getSlot(0).getItem();
        return ghost.is(filter) && ghost.getCount() == 1;
    }

    public static boolean eco(AbstractContainerMenu menu) {
        try {
            var router = menu.getClass().getMethod("getRouter").invoke(menu);
            return (boolean) router.getClass().getMethod("getEcoMode").invoke(router);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active router", failure);
        }
    }

    public static boolean speed(ItemStack stack, float expected) {
        try {
            var data = Class.forName("me.desht.modularrouters.core.ModDataComponents");
            var type = ((java.util.function.Supplier<?>) data.getField("FLINGER_SETTINGS").get(null)).get();
            var settings = ItemStack.class.getMethod("get", Class.forName("net.minecraft.core.component.DataComponentType"))
                    .invoke(stack, type);
            return settings != null && ((Float) settings.getClass().getMethod("speed").invoke(settings)) == expected;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Flinger settings", failure);
        }
    }

    public static boolean copied(AbstractContainerMenu menu, ItemStack carried) {
        var filter = menu.getSlot(0).getItem();
        return filter.is(Items.DIAMOND) && filter.getCount() == 1
                && carried.is(Items.DIAMOND) && carried.getCount() == 5;
    }

    public static boolean saved(ItemStack stack, boolean added) {
        try {
            return expected(added).equals(stack.getItem().getClass().getMethod("getModList", ItemStack.class)
                    .invoke(null, stack));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the held Mod Filter", failure);
        }
    }

    public static boolean displayed(Object screen, boolean added) {
        try {
            var mods = screen.getClass().getDeclaredField("mods");
            mods.setAccessible(true);
            return expected(added).equals(mods.get(screen));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the active Mod Filter list", failure);
        }
    }

    /** The long, six-line filter description crosses the right edge in the staged 640-wide viewport. */
    public static void verifyHelp(java.awt.image.BufferedImage image, double scale, int edge, int y) {
        int text = 0, background = 0;
        for (int row = y; row < y + 42; row++) {
            for (int x = edge + 4; x < edge + 42; x++) {
                int pixel = image.getRGB((int) (x * scale), (int) (row * scale));
                int red = (pixel >> 16) & 255, green = (pixel >> 8) & 255, blue = pixel & 255;
                if (red >= 195 && green >= 195 && blue >= 195) text++;
                if (red < 100 && green < 100 && blue < 100) background++;
            }
        }
        if (text < 8 || background < 250)
            throw new IllegalStateException("Module help clipped beyond the window: " + text + " text, " + background + " background");
    }

    public static boolean help(Object screen) {
        try {
            Object help = screen.getClass().getMethod("getMouseOverHelp").invoke(screen);
            var active = help.getClass().getDeclaredField("active");
            active.setAccessible(true);
            return active.getBoolean(help);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect module help", failure);
        }
    }

    private static java.util.List<String> expected(boolean added) {
        return added ? java.util.List.of("minecraft") : java.util.List.of();
    }
}
