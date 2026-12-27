package org.siu.fixture;

import static org.siu.fixture.KeyBindings.hold;
import static org.siu.fixture.KeyBindings.press;

import com.mojang.blaze3d.platform.InputConstants;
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
    /** Core-only probes. The publisher comparison client doesn't have these controls. */
    public interface Desktop {
        boolean creativeWindow();
        void lockFirst();
        boolean warningVisible();
        void unlock();
        void enable(boolean enabled);
        boolean available(boolean enabled);
    }

    public void run(KeyMapping character, BooleanSupplier visible, Runnable close) {
        run(character, visible, close, null);
    }

    public void run(KeyMapping character, BooleanSupplier visible, Runnable close, Desktop desktop) {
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
        replace("bind-replace");
        chord("bind-load", mc.options.keyLoadHotbarActivator);
        steps.add("bind-hotbar-authority", () -> server.accept(p -> {
            if (!restored(p) || !p.inventoryMenu.getCarried().isEmpty())
                throw new IllegalStateException("The server did not restore the saved creative hotbar");
        }), done, () -> {}, 5);
        if (character != null) {
            steps.add("bind-character", () -> press(character), visible, () -> capture.accept("bind-character"), 7);
            steps.add("bind-character-close", close, () -> active.get() == null, () -> {}, 6);
        }
        if (desktop != null) desktopChords(character, visible, close, desktop);
        steps.add("bind-survival", () -> server.accept(p -> {
            p.getInventory().setItem(0, before[0]);
            p.getInventory().setItem(1, before[1]);
            p.setGameMode(GameType.SURVIVAL);
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && !mc.player.isCreative() && active.get() == null, () -> {}, 7);
        if (desktop != null) {
            steps.add("bind-survival-press", () -> holdCharacter(character, desktop), visible, () -> hold(character, false), 4);
            steps.add("bind-survival-return", close, () -> active.get() == null, () -> {}, 5);
        }
    }

    private void chord(String label, KeyMapping modifier) {
        chord(label, modifier, 0, () -> active.get() == null,
                () -> !Minecraft.getInstance().getHotbarManager().get(0).isEmpty() && restored(Minecraft.getInstance().player));
    }

    private void chord(String label, KeyMapping modifier, int preset, BooleanSupplier context, BooleanSupplier result) {
        var mc = Minecraft.getInstance();
        steps.add(label + "-hold", () -> hold(modifier, true), () -> true, () -> {
            if (!context.getAsBoolean()) {
                var state = modifier.saveString() + " down=" + modifier.isDown() + " creative=" + mc.player.isCreative()
                        + " focused=" + mc.isWindowActive();
                hold(modifier, false);
                throw new IllegalStateException(label + " opened " + active.get() + " before the number key, " + state);
            }
        }, 4);
        steps.add(label + "-digit", () -> press(mc.options.keyHotbarSlots[preset]), () -> true,
                () -> hold(modifier, false), 5);
        steps.add(label, () -> {}, () -> context.getAsBoolean() && result.getAsBoolean(), () -> capture.accept(label), 7);
    }

    private void desktopChords(KeyMapping character, BooleanSupplier visible, Runnable close, Desktop desktop) {
        var mc = Minecraft.getInstance();
        var options = mc.options;
        BooleanSupplier world = () -> active.get() == null;
        BooleanSupplier catalog = () -> desktop.creativeWindow() && !visible.getAsBoolean();
        // Selecting 2 before pressing the modifier must not save to preset 2.
        steps.add("bind-select-first", () -> press(options.keyHotbarSlots[1]), world, () -> {}, 4);
        steps.add("bind-tap-after-select", () -> press(character), () -> visible.getAsBoolean()
                && mc.getHotbarManager().get(1).isEmpty(), close, 5);
        steps.add("bind-cancel-hold", () -> hold(character, true), world, () -> {}, 4);
        steps.add("bind-cancel-open", () -> press(options.keyInventory), catalog, () -> hold(character, false), 5);
        steps.add("bind-cancel-release", () -> {}, catalog, () -> {}, 5);
        chord("bind-desktop-store", options.keySaveHotbarActivator, 1, catalog,
                () -> !mc.getHotbarManager().get(1).isEmpty());
        replace("bind-desktop-replace");
        steps.add("bind-lock", desktop::lockFirst, catalog, () -> {}, 3);
        chord("bind-lock-store", options.keySaveHotbarActivator, 2, catalog, () -> desktop.warningVisible()
                && mc.getHotbarManager().get(2).isEmpty() && replaced(mc.player));
        steps.add("bind-lock-hide", close, world, () -> {}, 5);
        chord("bind-lock-load", options.keyLoadHotbarActivator, 1, world,
                () -> desktop.warningVisible() && replaced(mc.player));
        steps.add("bind-lock-authority", () -> server.accept(p -> {
            if (!replaced(p)) throw new IllegalStateException("Locked preset partially applied");
        }), done, desktop::unlock, 6);
        steps.add("bind-catalog-open", () -> press(options.keyInventory), catalog, () -> {}, 7);
        chord("bind-desktop-load", options.keyLoadHotbarActivator, 1, catalog, () -> restored(mc.player));
        steps.add("bind-desktop-authority", () -> server.accept(p -> {
            if (!restored(p)) throw new IllegalStateException("Unlocked preset did not reach the server");
        }), done, close, 5);
        steps.add("bind-disable", () -> desktop.enable(false), () -> world.getAsBoolean() && desktop.available(false), () -> {}, 4);
        chord("bind-disabled-store", options.keySaveHotbarActivator, 2, world,
                () -> !mc.getHotbarManager().get(2).isEmpty());
        // The client advertises the mode on one tick and observes the negotiated state on a later tick.
        steps.add("bind-disabled-release", () -> desktop.enable(true), () -> world.getAsBoolean() && desktop.available(true), () -> {}, 5);
        steps.add("bind-character-rebound", () -> {
            character.setKey(InputConstants.getKey("key.keyboard.v"));
            KeyMapping.resetMapping();
            holdCharacter(character, desktop);
        }, visible, () -> {
            hold(character, false);
            character.setKey(character.getDefaultKey());
            KeyMapping.resetMapping();
            close.run();
        }, 5);
    }

    private void holdCharacter(KeyMapping character, Desktop desktop) {
        var mc = Minecraft.getInstance();
        System.out.println("SIU_CHARACTER_HOLD key=" + character.saveString() + " creative=" + mc.player.isCreative()
                + " active=" + mc.isWindowActive() + " desktop=" + desktop.available(true) + " screen=" + active.get());
        hold(character, true);
    }

    private void replace(String label) {
        steps.add(label, () -> server.accept(p -> {
            p.getInventory().setItem(0, new ItemStack(Items.STICK));
            p.getInventory().setItem(1, new ItemStack(Items.DIAMOND, 2));
            p.inventoryMenu.broadcastFullState();
        }), () -> done.getAsBoolean() && replaced(Minecraft.getInstance().player), () -> {}, 6);
    }

    private static boolean replaced(Player player) {
        var slot = player.getInventory().getItem(1);
        return player.getInventory().getItem(0).is(Items.STICK) && slot.is(Items.DIAMOND) && slot.getCount() == 2;
    }

    private static boolean restored(Player player) {
        var stack = player.getInventory().getItem(0);
        return stack.is(Items.EMERALD) && stack.getCount() == 4 && player.getInventory().getItem(1).isEmpty();
    }

}
