package org.siu.fixture;

import static org.siu.fixture.KeyBindings.hold;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;

/** Physical keyboard gestures, with a disposable hotbar file in the hosted world. */
public record CreativeHotbar(Supplier<Object> active, Consumer<Consumer<ServerPlayer>> server,
                             BooleanSupplier done, Consumer<String> capture, KeyBindings.Steps steps) {
    public void run(KeyMapping character, BooleanSupplier visible, Runnable close) {
        var mc = Minecraft.getInstance();
        var before = new ItemStack[2];
        steps.add("bind-creative", () -> server.accept(p -> {
            before[0] = p.getInventory().getItem(0).copy();
            before[1] = p.getInventory().getItem(1).copy();
            p.setGameMode(GameType.CREATIVE);
            p.getInventory().setItem(0, new ItemStack(Items.EMERALD, 4));
            p.getInventory().setItem(1, ItemStack.EMPTY);
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.isCreative() && restored(mc.player), () -> {
            if (!mc.getHotbarManager().get(0).isEmpty())
                throw new IllegalStateException("Expected an unused first saved hotbar");
        }, 7);
        chord("bind-store", mc.options.keySaveHotbarActivator);
        steps.add("bind-replace", () -> server.accept(p -> {
            p.getInventory().setItem(0, new ItemStack(Items.STICK));
            p.getInventory().setItem(1, new ItemStack(Items.DIAMOND, 2));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && mc.player.getInventory().getItem(0).is(Items.STICK)
                && mc.player.getInventory().getItem(1).is(Items.DIAMOND), () -> {}, 6);
        chord("bind-load", mc.options.keyLoadHotbarActivator);
        steps.add("bind-hotbar-authority", () -> server.accept(p -> {
            if (!restored(p) || !p.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("The server did not restore the saved creative hotbar");
        }), done, () -> {}, 5);
        if (character != null) {
            steps.add("bind-character", () -> press(character), visible, () -> capture.accept("bind-character"), 7);
            steps.add("bind-character-close", close, () -> active.get() == null, () -> {}, 6);
        }
        steps.add("bind-survival", () -> server.accept(p -> {
            p.getInventory().setItem(0, before[0]);
            p.getInventory().setItem(1, before[1]);
            p.setGameMode(GameType.SURVIVAL);
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && !mc.player.isCreative() && active.get() == null, () -> {}, 7);
    }

    private void chord(String label, KeyMapping modifier) {
        var mc = Minecraft.getInstance();
        steps.add(label + "-hold", () -> hold(modifier, true), () -> true, () -> {
            if (active.get() != null) {
                hold(modifier, false);
                throw new IllegalStateException(label + " opened " + active.get() + " before the number key");
            }
        }, 4);
        steps.add(label + "-digit", () -> press(mc.options.keyHotbarSlots[0]), () -> true,
                () -> hold(modifier, false), 5);
        steps.add(label, () -> {}, () -> active.get() == null && !mc.getHotbarManager().get(0).isEmpty()
                && restored(mc.player), () -> capture.accept(label), 7);
    }

    private static boolean restored(Player player) {
        var stack = player.getInventory().getItem(0);
        return stack.is(Items.EMERALD) && stack.getCount() == 4 && player.getInventory().getItem(1).isEmpty();
    }

    private static void press(KeyMapping key) {
        try { HostedInput.press(key); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot tap " + key.getName(), e); }
    }

}
