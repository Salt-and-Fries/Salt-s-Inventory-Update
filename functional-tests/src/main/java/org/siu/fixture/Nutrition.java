package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Drive survival consumption and the publisher's history book on original and desktop clients. */
public record Nutrition(String version, Supplier<Object> active, Consumer<Consumer<ServerPlayer>> server,
                        BooleanSupplier done, Consumer<String> capture, Path output, Steps steps) {
    public interface Steps {
        void add(String label, Runnable start, BooleanSupplier ready, Runnable verify, int ticks);
    }

    public void schedule(boolean history, boolean armor, Runnable open, BooleanSupplier inventory,
                         Runnable hover, Runnable close, BiConsumer<Integer, Integer> point, Runnable creative) {
        var mc = Minecraft.getInstance();
        frame("food-idle", () -> server.accept(p -> {
            // Peaceful heals hunger every ten ticks. Keep the same hunger throughout each comparison.
            p.level().getServer().setDifficulty(Difficulty.EASY, true);
            p.getFoodData().setFoodLevel(10);
            p.getFoodData().setSaturation(0);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.getInventory().setItem(9, new ItemStack(Items.BAKED_POTATO));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && state(mc.player, history, false) && mc.player.getMainHandItem().isEmpty());
        if (armor) frame("food-armor", () -> server.accept(p -> p.getAttribute(Attributes.ARMOR).setBaseValue(26)),
                () -> done.getAsBoolean() && mc.player.getArmorValue() == 26);
        frame("food-preview", () -> server.accept(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BAKED_POTATO));
            p.inventoryMenu.broadcastChanges();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(Items.BAKED_POTATO));
        inventory("food-before", history, false, open, inventory, hover, close);
        steps.add("food-consume", () -> {
            mc.options.keyUse.setDown(true);
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        }, () -> mc.player.isUsingItem(), () -> {}, 2);
        frame("food-eaten", () -> {}, () -> {
            if (mc.player.isUsingItem()) return false;
            mc.options.keyUse.setDown(false);
            return mc.player.getMainHandItem().isEmpty() && state(mc.player, history, true);
        });
        steps.add("food-authority", () -> server.accept(p -> {
            if (!state(p, history, true) || !p.getMainHandItem().isEmpty() || !p.inventoryMenu.getCarried().isEmpty()
                    || armor && p.getArmorValue() != 26)
                throw new IllegalStateException("Server food, inventory, history or armor mismatch");
        }), done, () -> {}, 5);
        inventory("food-after", history, true, open, inventory, hover, close);
        if (history) book(mc, point);
        frame("food-restored", () -> server.accept(p -> {
            p.level().getServer().setDifficulty(Difficulty.PEACEFUL, true);
            if (armor) p.getAttribute(Attributes.ARMOR).setBaseValue(0);
            p.getFoodData().setFoodLevel(20);
            p.getFoodData().setSaturation(5);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && active.get() == null && mc.player.getMainHandItem().isEmpty()
                && mc.player.getArmorValue() == 0 && mc.player.getFoodData().getFoodLevel() == 20);
        if (creative != null) creative.run();
        steps.add("food-overlays", () -> {}, () -> true, () -> {
            verifyHud(armor);
            verifyTooltip("before", history, false);
            verifyTooltip("after", history, true);
            if (creative != null) verifyTooltip("creative", history, true);
        }, 6);
    }

    private BufferedImage read(String name) {
        var file = output.resolve("screenshots/food-" + name + ".png");
        try { return javax.imageio.ImageIO.read(file.toFile()); }
        catch (IOException e) { throw new IllegalStateException("Missing " + file, e); }
    }

    // At scale two the three new saturation outlines have 108 gold pixels.
    // Use the solid post-meal HUD here. The held-item preview pulses down to zero opacity.
    private void verifyHud(boolean armor) {
        var idle = read("idle");
        var eaten = read("eaten");
        int empty = ink(idle, 660, 812, 824, 844, 0xc2a100);
        int food = ink(eaten, 660, 812, 824, 844, 0xc2a100);
        if (empty != 0 || food != 108) throw new IllegalStateException("Saturation pixels " + empty + "/" + food);
        if (armor) {
            int before = ink(idle, 456, 793, 624, 821, 0xb83e00);
            int extra = ink(read("armor"), 456, 793, 624, 821, 0xb83e00);
            int after = ink(read("restored"), 456, 793, 624, 821, 0xb83e00);
            if (before != 0 || extra != 336 || after != 0)
                throw new IllegalStateException("Excess armor pixels " + before + "/" + extra + "/" + after);
        }
    }

    private void verifyTooltip(String name, boolean history, boolean eaten) {
        var image = read(name);
        // Three smaller saturation icons in the hovered tooltip. A missing or repeated
        // component must fail even when the vanilla item name and history text survive.
        int saturation = ink(image, 485, 318, 927, 575, 0xc2a100);
        if (saturation != 72) throw new IllegalStateException(name + " tooltip saturation pixels " + saturation);
        if (!history) return;
        int old = ink(image, 485, 318, 927, 575, 0x00a8a8, 0x00aaaa);
        int fresh = ink(image, 485, 318, 927, 575, 0x00a800, 0x00aa00);
        if (eaten ? old != 0 || fresh != 1380 : old != 1528 || fresh != 0)
            throw new IllegalStateException(name + " food history pixels " + old + "/" + fresh);
    }

    private static int ink(BufferedImage image, int left, int top, int right, int bottom, int... colors) {
        int count = 0;
        for (int y = top; y < bottom; y++) for (int x = left; x < right; x++) {
            int rgb = image.getRGB(x, y) & 0xffffff;
            for (int color : colors) if (color == rgb) count++;
        }
        return count;
    }

    private void inventory(String name, boolean history, boolean eaten, Runnable open,
                           BooleanSupplier ready, Runnable hover, Runnable close) {
        steps.add(name + "-open", open, ready, () -> {}, 7);
        steps.add(name, () -> {
            hover.run();
            HostedInput.shift(true);
        }, ready, () -> {
            try {
                var mc = Minecraft.getInstance();
                if (!state(mc.player, history, eaten)) throw new IllegalStateException(name + " changed while browsing");
                if (history) {
                    var expected = Component.translatable("tooltip.solcarrot.hearty." + (eaten ? "eaten" : "not_eaten")).getString();
                    var lines = Screen.getTooltipFromItem(mc, mc.player.getInventory().getItem(9));
                    if (lines.stream().filter(line -> line.getString().contains(expected)).count() != 1)
                        throw new IllegalStateException(name + " missing or duplicate food history " + lines);
                }
                capture.accept(name);
            } finally {
                HostedInput.shift(false);
            }
        }, 10);
        steps.add(name + "-close", close, () -> active.get() == null, () -> {}, 6);
    }

    private static boolean state(Player p, boolean history, boolean eaten) {
        var data = p.getFoodData();
        var sample = p.getInventory().getItem(9);
        if (!sample.is(Items.BAKED_POTATO) || sample.getCount() != 1 || data.getFoodLevel() != (eaten ? 15 : 10)
                || Math.abs(data.getSaturationLevel() - (eaten ? 6f : 0f)) > 0.01f) return false;
        if (!history) return true;
        try {
            var type = Class.forName("com.cazsius.solcarrot.tracking.FoodList");
            var list = type.getMethod("get", Player.class).invoke(null, p);
            return eaten == (boolean) type.getMethod("hasEaten", net.minecraft.world.item.Item.class).invoke(list, sample.getItem());
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read food history", e); }
    }

    private void book(Minecraft mc, BiConsumer<Integer, Integer> point) {
        var registry = BuiltInRegistries.ITEM;
        var book = registry.stream().filter(i -> registry.getKey(i).toString().equals("solcarrot:food_book"))
                .findFirst().orElseThrow();
        steps.add("food-equip-book", () -> server.accept(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(book));
            p.inventoryMenu.broadcastChanges();
        }), () -> done.getAsBoolean() && mc.player.getMainHandItem().is(book), () -> {}, 6);
        frame("food-book", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> active.get() instanceof Screen s && s.getClass().getSimpleName().equals("FoodBookScreen") && page() == 0);
        frame("food-settings", () -> turn("nextPageButton"), () -> page() == 1);
        frame("food-tasted", () -> turn("nextPageButton"), () -> page() == 2);
        frame("food-tasted-hover", () -> {
            var item = tastedItem();
            point.accept((int) item.getCenterX(), (int) item.getCenterY());
        }, () -> page() == 2);
        steps.add("food-settings-back", () -> turn("prevPageButton"), () -> page() == 1, () -> {}, 5);
        frame("food-back", () -> turn("prevPageButton"), () -> page() == 0);
        steps.add("food-close-book", () -> CreativeInput.tap((Screen) active.get(), InputConstants.KEY_ESCAPE,
                CreativeInput.classic(version)), () -> active.get() == null && mc.player.getMainHandItem().is(book)
                && state(mc.player, true, true), () -> {}, 6);
    }

    private Rectangle tastedItem() {
        var screen = active.get();
        try {
            var pages = screen.getClass().getDeclaredField("pages");
            pages.setAccessible(true);
            var current = ((List<?>) pages.get(screen)).get(page());
            var element = Class.forName("com.cazsius.solcarrot.client.gui.elements.UIElement");
            var children = element.getDeclaredField("children");
            children.setAccessible(true);
            var items = ((List<?>) children.get(current)).stream()
                    .filter(c -> c.getClass().getSimpleName().equals("UIItemStack")).toList();
            if (items.size() != 1) throw new IllegalStateException("Expected one tasted item, saw " + items.size());
            var icon = items.get(0);
            var stack = (ItemStack) icon.getClass().getField("itemStack").get(icon);
            if (!stack.is(Items.BAKED_POTATO)) throw new IllegalStateException("Wrong tasted item " + stack);
            return (Rectangle) element.getField("frame").get(icon);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read the tasted food icon", e); }
    }

    private int page() {
        var screen = active.get();
        try { return (int) screen.getClass().getMethod("getCurrentPageNumber").invoke(screen); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read food book page", e); }
    }

    private void turn(String name) {
        var screen = (Screen) active.get();
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            var button = (Button) field.get(screen);
            if (!button.active || !button.visible) throw new IllegalStateException("Inactive " + name);
            HostedInput.click(screen, version, button.getX() + 4, button.getY() + 4);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot turn food book", e); }
    }

    private void frame(String name, Runnable action, BooleanSupplier ready) {
        steps.add(name, action, ready, () -> capture.accept(name), 10);
    }
}
