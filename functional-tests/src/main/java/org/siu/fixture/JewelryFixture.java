package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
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
    public static final String AMULET = "rhinestone_amulet";
    public static final String LAST = "bane_ring";
    private static final String ROOT = "io.redspace.ironsjewelry.";
    private static final Set<String> LEARNED = Set.of(AMULET, "superior_gemset_ring", "haggler_ring", "barbed_band", LAST);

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
                if (matches(patterns.get(i), id)) return 23 + 18 * (i - first);
            }
            throw new IllegalStateException("Missing selectable pattern " + id + " among " + patterns);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    /** The four defaults and five learned entries fill the entire rail and one more row. */
    @SuppressWarnings("unchecked")
    public static void learn(ServerPlayer player) {
        try {
            var type = Class.forName(ROOT + "core.data.PlayerData");
            var data = type.getMethod("get", Player.class).invoke(null, player);
            var learn = type.getMethod("learn", Holder.class);
            var registry = (Registry<Object>) Class.forName(ROOT + "registry.IronsJewelryRegistries")
                    .getMethod("patternRegistry", RegistryAccess.class).invoke(null, player.level().registryAccess());
            int added = 0;
            for (var pattern : registry) {
                var key = registry.getKey(pattern);
                if (key.getNamespace().equals("irons_jewelry") && LEARNED.contains(key.getPath())
                        && (boolean) learn.invoke(data, registry.wrapAsHolder(pattern))) added++;
            }
            if (added != LEARNED.size()) throw new IllegalStateException("Learned " + added + " jewelry patterns");
            type.getMethod("sync", ServerPlayer.class).invoke(data, player);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static boolean scrolled(Object screen, int offset) {
        try {
            var patterns = (List<?>) screen.getClass().getField("availablePatterns").get(screen);
            return patterns.size() == 9 && screen.getClass().getField("scrollOff").getInt(screen) == offset
                    && (offset == 0 ? patternY(screen, "simple_band") == 23 : patternY(screen, LAST) == 149);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static void drag(Screen target, String version, int left, int top, boolean down) {
        HostedInput.drag(target, version, left + 27, top + (down ? 27 : 144), left + 27, top + (down ? 144 : 27));
    }

    private static String description(Object holder) throws ReflectiveOperationException {
        if (!(holder instanceof Holder<?> entry)) return "";
        var value = entry.value();
        return (String) value.getClass().getMethod("descriptionId").invoke(value);
    }

    private static boolean matches(Object holder, String id) throws ReflectiveOperationException {
        return description(holder).equals("pattern.irons_jewelry." + id);
    }

    public static boolean active(AbstractContainerMenu menu, String id, int count) {
        try {
            var current = menu.getClass().getDeclaredField("currentPattern");
            current.setAccessible(true);
            return matches(current.get(menu), id) && layout(menu, count);
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static void seed(ServerPlayer player, AbstractContainerMenu menu) {
        if (!active(menu, LAST, 2) || !ring(player.getInventory().getItem(9)))
            throw new IllegalStateException("Lost first ring or wrong pattern at the bottom of the rail");
        // Switching patterns should return the five deposited ingots to the existing one.
        player.getInventory().setItem(10, new ItemStack(Items.GOLD_INGOT));
        for (int i = 11; i <= 13; i++) player.getInventory().setItem(i, new ItemStack(Items.DIAMOND));
        player.getInventory().setItem(14, new ItemStack(Items.GOLD_INGOT, 5));
        player.inventoryMenu.broadcastFullState();
        menu.broadcastChanges();
    }

    public static boolean returned(Player player, AbstractContainerMenu menu) {
        for (int i = 0; i <= 10; i++) if (menu.getSlot(i).hasItem()) return false;
        var inventory = player.getInventory();
        return layout(menu, 4) && inventory.countItem(Items.GOLD_INGOT) == 6
                && inventory.getItem(10).is(Items.GOLD_INGOT) && inventory.getItem(10).getCount() == 6
                && inventory.countItem(Items.DIAMOND) == 3 && ring(inventory.getItem(9))
                && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean necklace(ItemStack stack) {
        if (stack.getCount() != 1 || !BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals("irons_jewelry:necklace"))
            return false;
        try {
            var type = Class.forName(ROOT + "core.data.JewelryData");
            var data = type.getMethod("get", ItemStack.class).invoke(null, stack);
            if (!(boolean) type.getMethod("isValid").invoke(data)
                    || !matches(type.getMethod("pattern").invoke(data), AMULET)) return false;
            var parts = (Map<?, ?>) type.getMethod("parts").invoke(data);
            if (parts.size() != 4) return false;
            for (var part : parts.entrySet()) {
                String id = description(part.getKey());
                var expected = id.equals("part.irons_jewelry.chain_rhinestone") ? "gold" : "diamond";
                if (!description(part.getValue()).equals("material.irons_jewelry." + expected)) return false;
            }
            return true;
        } catch (ReflectiveOperationException error) { throw new IllegalStateException(error); }
    }

    public static boolean finished(Player player, AbstractContainerMenu menu) {
        for (int i = 0; i <= 10; i++) if (menu.getSlot(i).hasItem()) return false;
        for (int i = 0; i < 36; i++) {
            var stack = player.getInventory().getItem(i);
            if (i == 9 ? !ring(stack) : i == 10 ? !necklace(stack) : !stack.isEmpty()) return false;
        }
        return layout(menu, 4) && menu.getCarried().isEmpty() && player.inventoryMenu.getCarried().isEmpty();
    }

    public static boolean layout(AbstractContainerMenu menu, int count) {
        if (menu.slots.size() != 47 || menu.getSlot(10).x != 173 || menu.getSlot(10).y != 33) return false;
        for (int i = 0; i < 10; i++) {
            var slot = menu.getSlot(i);
            if (slot.isActive() != (i < count)) return false;
            int row = i / 3, columns = Math.min(3, count - 3 * row);
            if (i < count && (slot.x != 100 + 15 * (2 * (i % 3) + 1 - columns)
                    || slot.y != 35 + 24 * row - 12 * ((count - 1) / 3))) return false;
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
