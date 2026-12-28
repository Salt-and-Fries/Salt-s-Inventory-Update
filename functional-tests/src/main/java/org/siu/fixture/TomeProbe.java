package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

/** Bind the actual Ars guide in the player's grid, then round-trip the selected book through both native screens. */
public final class TomeProbe {
    private static final String TOME = "akashictome:tome";
    private static final String BOOK = ArsFixture.Page.GUIDE.item();
    private final Minecraft mc = Minecraft.getInstance();
    private ItemStack bound, selected, restored;

    public void schedule(String version, HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Runnable open, BooleanSupplier ready, IntConsumer hover, IntConsumer click, Runnable close,
                         Supplier<Screen> current, Consumer<String> capture) {
        steps.add("tome-seed", () -> server.accept(player -> {
            if (!clean(player) || !player.getMainHandItem().isEmpty())
                throw new IllegalStateException("Tome fixture needs empty hands and crafting grid");
            player.setItemInHand(InteractionHand.MAIN_HAND, stack(TOME));
            player.inventoryMenu.getSlot(37).set(stack(BOOK));
            player.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && is(slot(36), TOME) && is(slot(37), BOOK), () -> {}, 8);
        steps.add("tome-open", open, ready, () -> {}, 8);
        move(steps, "tome", click, 36, 1, TOME);
        move(steps, "guide", click, 37, 2, BOOK);
        steps.add("tome-preview", () -> hover.accept(0), () -> is(slot(0), TOME),
                () -> capture.accept("tome-preview"), 10);
        steps.add("tome-take", () -> click.accept(0), () -> is(mc.player.inventoryMenu.getCarried(), TOME)
                && slot(0).isEmpty() && slot(1).isEmpty() && slot(2).isEmpty(), () -> {}, 6);
        steps.add("tome-store", () -> click.accept(36), () -> clean(mc.player) && is(slot(36), TOME),
                () -> bound = slot(36).copy(), 8);
        steps.add("tome-bound", () -> hover.accept(36), ready, () -> capture.accept("tome-bound"), 9);
        steps.add("tome-close", close, () -> current.get() == null, () -> {}, 8);
        steps.add("tome-bound-server", () -> server.accept(player -> {
            if (!clean(player) || !ItemStack.matches(player.getMainHandItem(), bound))
                throw new IllegalStateException("Server disagrees on the crafted Tome");
        }), done, () -> {}, 5);
        selector(steps, version, current, capture, "tome-hover");
        steps.add("tome-selected", () -> HostedInput.clickWindow(mc, version, bookX(), bookY()),
                () -> current.get() == null && is(slot(36), BOOK), () -> selected = slot(36).copy(), 10);
        steps.add("tome-morphed-server", () -> server.accept(player -> {
            if (!clean(player) || !ItemStack.matches(player.getMainHandItem(), selected))
                throw new IllegalStateException("Tome selection was not applied by the server");
        }), done, () -> {}, 6);
        steps.add("tome-morphed", () -> {}, () -> is(slot(36), BOOK), () -> capture.accept("tome-morphed"), 6);
        steps.add("tome-reading", this::use,
                () -> OccultGuide.displayed(mc, current.get(), ArsFixture.Page.GUIDE.type(version)),
                () -> capture.accept("tome-reading"), 14);
        steps.add("tome-return", () -> current.get().onClose(), () -> current.get() == null, () -> {}, 6);
        // The publisher writes morph flags and display names on first use. Compare complete stacks
        // at the same stage in two consecutive cycles, including the stored guide and its metadata.
        revert(steps, "tome-revert", () -> restored = slot(36).copy());
        selector(steps, version, current, capture, "tome-reopened");
        steps.add("tome-reselected", () -> HostedInput.clickWindow(mc, version, bookX(), bookY()),
                () -> current.get() == null && ItemStack.matches(slot(36), selected), () -> {}, 10);
        revert(steps, "tome-restored", () -> {
            if (!ItemStack.matches(slot(36), restored))
                throw new IllegalStateException("Tome contents changed on the second cycle");
        });
        steps.add("tome-reopen-cancel", this::use,
                () -> OccultGuide.displayed(mc, current.get(), "vazkii.akashictome.client.TomeScreen"), () -> {}, 9);
        steps.add("tome-cancel", () -> current.get().onClose(),
                () -> current.get() == null && ItemStack.matches(slot(36), restored), () -> {}, 7);
        steps.add("tome-server", () -> server.accept(player -> {
            if (!clean(player) || !ItemStack.matches(player.getMainHandItem(), restored))
                throw new IllegalStateException("Akashic Tome contents changed");
        }), done, () -> {}, 5);
    }

    private void revert(HostedSteps steps, String label, Runnable verify) {
        steps.add(label + "-aim", () -> mc.player.setXRot(-75),
                () -> mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.MISS, () -> {}, 7);
        steps.add(label, () -> KeyMapping.click(mc.options.keyAttack.getDefaultKey()),
                () -> clean(mc.player) && is(slot(36), TOME), verify, 10);
    }

    private void selector(HostedSteps steps, String version, Supplier<Screen> current,
                          Consumer<String> capture, String label) {
        steps.add(label + "-open", this::use,
                () -> OccultGuide.displayed(mc, current.get(), "vazkii.akashictome.client.TomeScreen"),
                () -> {}, 9);
        // One entry, at the start of the original six-column grid below the animated book.
        steps.add(label, () -> HostedInput.moveWindow(mc, version, bookX(), bookY()),
                () -> current.get() != null, () -> capture.accept(label), 12);
    }

    private void move(HostedSteps steps, String label, IntConsumer click, int from, int to, String id) {
        steps.add("tome-pick-" + label, () -> click.accept(from),
                () -> is(mc.player.inventoryMenu.getCarried(), id) && slot(from).isEmpty(), () -> {}, 5);
        steps.add("tome-put-" + label, () -> click.accept(to),
                () -> is(slot(to), id) && mc.player.inventoryMenu.getCarried().isEmpty(), () -> {}, 6);
    }

    private static boolean clean(Player player) {
        var menu = player.inventoryMenu;
        if (player.containerMenu != menu || !menu.getCarried().isEmpty() || menu.getSlot(37).hasItem()) return false;
        for (int i = 0; i <= 4; i++) if (menu.getSlot(i).hasItem()) return false;
        return true;
    }

    private static ItemStack stack(String id) {
        var items = BuiltInRegistries.ITEM;
        return new ItemStack(items.stream().filter(item -> id.equals(items.getKey(item).toString())).findFirst().orElseThrow());
    }

    private static boolean is(ItemStack stack, String id) {
        return stack.getCount() == 1 && id.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
    }

    private ItemStack slot(int slot) { return mc.player.inventoryMenu.getSlot(slot).getItem(); }
    private void use() { mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); }
    private int bookX() { return mc.getWindow().getGuiScaledWidth() / 2 - 50; }
    private int bookY() { return mc.getWindow().getGuiScaledHeight() / 2 + 35; }
}
