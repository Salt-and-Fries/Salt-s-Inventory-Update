package org.siu.fixture;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntFunction;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Check real catalog entries and transfer one exact variant to a free hotbar slot. */
public final class CatalogItems {
    private CatalogItems() {}

    public static void reveal(CatalogProbe sample, IntFunction<ItemStack> cell, Runnable scroll) {
        // Building Blocks and Redstone have many vanilla rows before these items.
        // Show as many variants as fit while retaining the publisher's first entry.
        var entries = sample.category().getDisplayItems();
        int index = 0;
        for (var item : entries) {
            if (sample.belongs(item)) break;
            index++;
        }
        int firstRow = Math.min(index / 9, Math.max(0, (entries.size() + 8) / 9 - 5));
        for (int row = 0; row < firstRow; row++) scroll.run();
        for (int i = 0; i < 45; i++) if (sample.belongs(cell.apply(i))) return;
        throw new IllegalStateException("No " + sample.mod + " visible in " + sample.id());
    }

    public static void transfer(CatalogProbe sample, int slot, KeyBindings.Steps steps,
                                Supplier<ItemStack> first, Runnable take, Runnable place, Supplier<ItemStack> cursor,
                                Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done, Consumer<String> capture) {
        String mod = sample.mod;
        var selected = new ItemStack[1];
        var mc = Minecraft.getInstance();
        steps.add(mod + "-pickup", () -> {
            var stack = first.get();
            if (!sample.found(stack) || !cursor.get().isEmpty() || !mc.player.getInventory().getItem(slot).isEmpty())
                throw new IllegalStateException("Invalid Creative source or occupied destination for " + mod);
            if (BuiltInRegistries.MENU.keySet().stream().anyMatch(id -> id.getNamespace().equals(mod)))
                throw new IllegalStateException("Review newly registered menu for " + mod);
            if (mod.equals("factory_blocks")) {
                var id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                String key = "item.factory_blocks." + id + ".tooltip";
                String variant = Component.translatable(key).getString();
                if (variant.equals(key) || Screen.getTooltipFromItem(mc, stack).stream()
                        .noneMatch(line -> variant.equals(line.getString())))
                    throw new IllegalStateException("Missing Factory Block variant " + id + " / " + variant);
            }
            selected[0] = stack.copy();
            selected[0].setCount(1);
            take.run();
        }, () -> ItemStack.matches(selected[0], cursor.get()), () -> {}, 5);
        steps.add(mod + "-placed", place, () -> cursor.get().isEmpty()
                && ItemStack.matches(selected[0], mc.player.getInventory().getItem(slot)),
                () -> capture.accept(mod + "-placed"), 8);
        steps.add(mod + "-authority", () -> server.accept(player -> {
            if (player.containerMenu != player.inventoryMenu || !player.inventoryMenu.getCarried().isEmpty()
                    || !ItemStack.matches(selected[0], player.getInventory().getItem(slot)))
                throw new IllegalStateException("Server did not receive " + selected[0] + " in hotbar slot " + slot);
        }), done, () -> {}, 5);
    }
}
