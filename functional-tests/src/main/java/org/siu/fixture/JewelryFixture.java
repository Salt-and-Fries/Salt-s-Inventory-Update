package org.siu.fixture;

import java.util.List;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Identify patterns from the pack's synchronized registry, never by localized display order. */
public final class JewelryFixture {
    public static final String GUIDE = "irons_jewelry:jewelcrafting_guide";
    public static final String BOOK_SCREEN = "io.redspace.ironsjewelry.item.book.GuideBookScreen";
    public static final String BLOCK = "irons_jewelry:jewelcrafting_station";
    public static final String MENU = BLOCK + "_menu";

    private JewelryFixture() {}

    public static void guide(ServerPlayer player, Item book) {
        player.getInventory().clearContent();
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(book));
        player.inventoryMenu.broadcastFullState();
    }

    public static int page(Object screen) {
        try {
            var field = screen.getClass().getDeclaredField("bookState");
            field.setAccessible(true);
            var state = field.get(screen);
            return (int) state.getClass().getMethod("getGlobalPageNumber").invoke(state);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static void turn(Screen screen, int delta) {
        try {
            screen.getClass().getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                .invoke(screen, 320d, 225d, 0d, (double) delta);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static int patternY(Object screen, String id) {
        try {
            var patterns = (List<?>) screen.getClass().getField("availablePatterns").get(screen);
            int first = screen.getClass().getField("scrollOff").getInt(screen);
            for (int i = first; i < Math.min(first + 8, patterns.size()); ++i) {
                var pattern = ((Holder<?>) patterns.get(i)).value();
                if (("pattern.irons_jewelry." + id).equals(pattern.getClass().getMethod("descriptionId").invoke(pattern)))
                    return 23 + 18 * (i - first);
            }
            throw new IllegalStateException("Missing selectable pattern " + id + " among " + patterns);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static boolean layout(AbstractContainerMenu menu, int count) {
        if (menu.slots.size() != 47 || menu.getSlot(10).x != 173 || menu.getSlot(10).y != 33) return false;
        for (int i = 0; i < 10; i++) {
            var slot = menu.getSlot(i);
            if (slot.isActive() != (i < count)) return false;
            if (i < count && (slot.x != 100 + 15 * (2 * i + 1 - count) || slot.y != 35)) return false;
        }
        return true;
    }

    public static boolean ring(ItemStack stack) {
        return stack.getCount() == 1 && BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("irons_jewelry:ring");
    }

    public static boolean preview(AbstractContainerMenu menu) {
        var gold = menu.getSlot(0).getItem();
        return layout(menu, 1) && gold.is(Items.GOLD_INGOT) && gold.getCount() == 4 && ring(menu.getSlot(10).getItem());
    }

    public static boolean complete(Player player, AbstractContainerMenu menu) {
        for (int i = 0; i <= 10; i++) if (menu.getSlot(i).hasItem()) return false;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (i == 9 ? !ring(stack) : !stack.isEmpty()) return false;
        }
        return layout(menu, 1) && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }
}
