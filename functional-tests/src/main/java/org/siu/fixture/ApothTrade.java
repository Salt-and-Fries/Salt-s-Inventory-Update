package org.siu.fixture;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.EnchantmentMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Drive the same book exchange and paid offer from both the publisher and the desktop UI. */
public record ApothTrade(String label, String version, EnchantedItems.Steps steps,
                         Consumer<BiConsumer<ServerPlayer, AbstractContainerMenu>> server, BooleanSupplier done,
                         Supplier<AbstractContainerMenu> menu, Supplier<Screen> input, Supplier<Screen> view,
                         BiConsumer<Integer, Integer> click, IntConsumer inventory, Consumer<String> capture) {
    public void schedule() {
        if (label.endsWith("library")) library();
        else if (ApothFixture.table(label)) enchant();
    }

    private void cell(int id) {
        var slot = menu.get().getSlot(id);
        click.accept(slot.x + 8, slot.y + 8);
    }

    private static void expect(boolean valid, String detail) {
        if (!valid) throw new IllegalStateException(detail);
    }

    private Object field(String name) {
        try {
            var screen = view.get();
            var f = screen.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing library " + name, e);
        }
    }

    private void search(String query) {
        try {
            var filter = (EditBox) field("filter");
            expect(filter.isFocused(), "Library filter lost focus");
            CreativeInput.replace(input.get(), filter, query, CreativeInput.classic(version));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot type library filter", e);
        }
    }

    private static int points(AbstractContainerMenu menu) {
        try {
            var entries = (List<?>) menu.getClass().getMethod("getPointsForDisplay").invoke(menu);
            if (entries.isEmpty()) return 0;
            expect(entries.size() == 1, "Unexpected extra library entries " + entries);
            return (int) ((Map.Entry<?, ?>) entries.get(0)).getValue();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read library balance", e);
        }
    }

    private static boolean balance(AbstractContainerMenu menu, int remaining, boolean output) {
        var book = menu.getSlot(1).getItem();
        return menu.getCarried().isEmpty() && !menu.getSlot(0).hasItem() && points(menu) == remaining
            && (output ? book.is(Items.ENCHANTED_BOOK) && book.getCount() == 1 : book.isEmpty())
            && menu.getSlot(2).getItem().is(Items.DIAMOND_SWORD);
    }

    private void library() {
        var mc = Minecraft.getInstance();
        int slot = label.equals("apoth-library") ? 26 : 25;
        ItemStack[] book = new ItemStack[1];
        int[] previous = new int[1];
        steps.add(label + "-book", () -> server.accept((p, m) -> {
            var inv = p.getInventory();
            expect(inv.getItem(slot).isEmpty() && balance(m, 0, false), "Expected an unused library and player cell");
            previous[0] = inv.countItem(Items.ENCHANTED_BOOK);
            EnchantedItems.sharpness(p, slot - 9, "enchanted_book", null, version);
            book[0] = inv.getItem(slot).copy();
            expect(book[0].is(Items.ENCHANTED_BOOK), "Missing Sharpness II book");
            p.inventoryMenu.broadcastChanges();
            m.broadcastChanges();
        }), () -> done.getAsBoolean() && ItemStack.matches(mc.player.getInventory().getItem(slot), book[0]), () -> {}, 7);
        steps.add(label + "-grab", () -> inventory.accept(slot),
            () -> ItemStack.matches(menu.get().getCarried(), book[0]), () -> {}, 7);
        steps.add(label + "-deposit", () -> cell(0), () -> balance(menu.get(), 2, false)
            && ((List<?>) field("data")).size() == 1, () -> capture.accept(label + "-deposit"), 9);
        steps.add(label + "-filter", () -> click.accept(27, 20), () -> ((EditBox) field("filter")).isFocused(), () -> {}, 4);
        steps.add(label + "-empty", () -> search("zzz"), () -> ((List<?>) field("data")).isEmpty()
            && balance(menu.get(), 2, false), () -> capture.accept(label + "-empty"), 6);
        steps.add(label + "-match", () -> search("sharp"), () -> ((List<?>) field("data")).size() == 1,
            () -> capture.accept(label + "-match"), 6);
        for (int level : new int[]{1, 2}) {
            String name = label + "-level-" + level;
            steps.add(name, () -> click.accept(40, 38), () -> balance(menu.get(), 2 - level, true),
                () -> capture.accept(name), 8);
            steps.add(name + "-server", () -> server.accept((p, m) -> expect(balance(m, 2 - level, true)
                    && ItemStack.matches(m.getSlot(1).getItem(), book[0]) == (level == 2)
                    && p.getInventory().countItem(Items.ENCHANTED_BOOK) == previous[0]
                    && p.inventoryMenu.getCarried().isEmpty(), "Incorrect library payment at level " + level)),
                done, () -> {}, 5);
        }
        steps.add(label + "-take", () -> cell(1), () -> ItemStack.matches(menu.get().getCarried(), book[0]), () -> {}, 7);
        steps.add(label + "-keep", () -> inventory.accept(slot), () -> balance(menu.get(), 0, false)
            && ItemStack.matches(mc.player.getInventory().getItem(slot), book[0]), () -> {}, 7);
        steps.add(label + "-book-server", () -> server.accept((p, m) -> expect(balance(m, 0, false)
            && ItemStack.matches(p.getInventory().getItem(slot), book[0])
            && p.getInventory().countItem(Items.ENCHANTED_BOOK) == previous[0] + 1 && p.inventoryMenu.getCarried().isEmpty(),
            "Library exchange lost or duplicated a book")), done, () -> {}, 5);
    }

    private static boolean paid(AbstractContainerMenu m, int choice) {
        var fuel = m.getSlot(1).getItem();
        var sword = m.getSlot(0).getItem();
        return sword.is(Items.DIAMOND_SWORD) && sword.getCount() == 1 && sword.isEnchanted() && m.getCarried().isEmpty()
            && fuel.getCount() == 2 - choice && (fuel.isEmpty() || fuel.is(Items.LAPIS_LAZULI));
    }

    private void enchant() {
        int[] choice = {-1}, swords = new int[1];
        double[] levels = new double[1];
        var mc = Minecraft.getInstance();
        steps.add(label + "-unpaid", () -> {
            var m = (EnchantmentMenu) menu.get();
            for (int i = 0; i < 3; i++) if (m.costs[i] > 0 && m.enchantClue[i] >= 0) {
                choice[0] = i;
                break;
            }
            expect(choice[0] >= 0 && !m.getSlot(1).hasItem(), "Expected an offer and no lapis");
            levels[0] = mc.player.experienceLevel + (double) mc.player.experienceProgress;
            click.accept(90, 22 + choice[0] * 19);
        }, () -> !menu.get().getSlot(0).getItem().isEnchanted(), () -> {}, 6);
        steps.add(label + "-fuel", () -> server.accept((p, m) -> {
            expect(!p.isCreative() && p.experienceLevel + (double) p.experienceProgress == levels[0] && !m.getSlot(1).hasItem()
                && !m.getSlot(0).getItem().isEnchanted(), "Unpaid enchant changed player or item");
            swords[0] = p.getInventory().countItem(Items.DIAMOND_SWORD);
            m.getSlot(1).set(new ItemStack(Items.LAPIS_LAZULI, 3));
            m.broadcastChanges();
        }), () -> done.getAsBoolean() && menu.get().getSlot(1).getItem().getCount() == 3,
            () -> capture.accept(label + "-fuel"), 8);
        steps.add(label + "-paid", () -> click.accept(90, 22 + choice[0] * 19),
            () -> paid(menu.get(), choice[0]), () -> capture.accept(label + "-paid"), 9);
        steps.add(label + "-paid-server", () -> server.accept((p, m) -> expect(paid(m, choice[0])
            && p.experienceLevel + (double) p.experienceProgress < levels[0]
            && p.getInventory().countItem(Items.DIAMOND_SWORD) == swords[0]
            && p.inventoryMenu.getCarried().isEmpty(), "Enchantment cost or sword mismatch")), done, () -> {}, 5);
    }
}
