package org.siu.fixture;

import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/** Use the stack taken from Creative. Both generations publish a world picker, only 0.2 has a slot gesture. */
public final class BlockVariants {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final boolean legacy;
    private final Supplier<Object> active;
    private final String prefix;
    private int x;
    private int y;

    public BlockVariants(String version, Supplier<Object> active) {
        this.version = version;
        legacy = CreativeInput.classic(version);
        this.active = active;
        prefix = legacy ? "betterblockz:agon_blockz_" : "betterblockz:amber_core_blockz_";
    }

    public void schedule(KeyBindings.Steps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<String> capture, Consumer<String> world) {
        steps.add("variant-ready", () -> KeyBindings.press(mc.options.keyHotbarSlots[0]),
                () -> active.get() == null && held(mc.player, 0), () -> {}, 5);
        steps.add("variant-open", this::open, this::picker, () -> capture.accept("variant-open"), 10);
        steps.add("variant-cancel", () -> CreativeInput.tap((Screen) active.get(), 256, legacy),
                () -> active.get() == null && held(mc.player, 0), () -> {}, 6);
        // The publisher's world handlers poll KeyMapping, unlike the physical
        // key check in older inventory screens. Give the key its own input tick.
        modifier("variant-wheel", steps);
        changed("variant-wheel", 1, () -> modified(false), steps, server, done, world);
        modifier("variant-reset", steps);
        changed("variant-reset", 0, () -> modified(true), steps, server, done, world);
        steps.add("variant-reopen", this::open, this::picker, () -> {}, 8);
        steps.add("variant-hover", this::hover, () -> picker() && (int) read("selectedIndex") == 1,
                () -> capture.accept("variant-hover"), 10);
        changed("variant-chosen", 1, () -> HostedInput.clickWindow(mc, version, x, y), steps, server, done, world);
    }

    private void modifier(String label, KeyBindings.Steps steps) {
        steps.add(label + "-modifier", () -> KeyBindings.hold(key("scroll_modifier"), true),
                () -> key("scroll_modifier").isDown(), () -> {}, 3);
    }

    private void changed(String label, int index, Runnable action, KeyBindings.Steps steps,
                         Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done, Consumer<String> world) {
        steps.add(label, action, () -> active.get() == null && held(mc.player, index),
                () -> world.accept(label), 8);
        authority(label, index, steps, server, done);
    }

    /** Run after the caller has hovered hotbar zero in the player inventory. */
    public void slot(KeyBindings.Steps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                     Consumer<String> capture) {
        steps.add("variant-slot", this::inventoryWheel, () -> active.get() != null && held(mc.player, 2),
                () -> capture.accept("variant-slot"), 9);
        authority("variant-slot", 2, steps, server, done);
    }

    public void inventoryWheel() {
        KeyBindings.hold(key("scroll_modifier"), true);
        modified(false);
    }

    public void selectSecondSlot() { KeyBindings.press(mc.options.keyHotbarSlots[1]); }

    /** Neither the opposite Alt nor the modifier on an unrelated held item belongs to the variant gesture. */
    public void hotbar(KeyBindings.Steps steps, BooleanSupplier standalone) {
        steps.add("variant-right-alt", () -> rightAlt(true), standalone, () -> {}, 6);
        steps.add("variant-right-release", () -> rightAlt(false),
                () -> active.get() == null && held(mc.player, 1), () -> {}, 5);
        steps.add("variant-empty", () -> KeyBindings.press(mc.options.keyHotbarSlots[8]),
                () -> mc.player.getMainHandItem().isEmpty(), () -> {}, 6);
        steps.add("variant-free-alt", () -> KeyBindings.hold(key("scroll_modifier"), true), standalone, () -> {}, 6);
        steps.add("variant-free-release", () -> KeyBindings.hold(key("scroll_modifier"), false),
                () -> active.get() == null && mc.player.getMainHandItem().isEmpty(), () -> {}, 5);
        steps.add("variant-restore", () -> KeyBindings.press(mc.options.keyHotbarSlots[0]),
                () -> held(mc.player, 1), () -> {}, 5);
    }

    private static void rightAlt(boolean down) {
        try { HostedInput.hold(com.mojang.blaze3d.platform.InputConstants.KEY_RALT, down); }
        catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot hold right Alt", failure); }
    }

    private void authority(String label, int index, KeyBindings.Steps steps,
                           Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done) {
        steps.add(label + "-server", () -> server.accept(player -> {
            if (player.containerMenu != player.inventoryMenu || !held(player, index))
                throw new IllegalStateException("Expected " + prefix + index + " in server hotbar, got " + player.getMainHandItem());
        }), done, () -> {}, 5);
    }

    private boolean held(Player player, int index) {
        var stack = player.getMainHandItem();
        return stack == player.getInventory().getItem(0) && stack.getCount() == 1
                && (prefix + index).equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
                && player.inventoryMenu.getCarried().isEmpty();
    }

    private KeyMapping key(String name) {
        String id = (legacy ? "key.betterblockz." : "key.z_core.") + name;
        return Arrays.stream(mc.options.keyMappings).filter(k -> id.equals(k.getName())).findFirst().orElseThrow();
    }

    private void modified(boolean reset) {
        var modifier = key("scroll_modifier");
        try {
            if (reset) HostedInput.middleClick(mc, version);
            else HostedInput.wheel(mc, version);
        } finally {
            KeyBindings.hold(modifier, false);
        }
    }

    private void open() {
        if (legacy) KeyBindings.press(key("switch"));
        else sharedShortcut();
    }

    public void equipment(KeyBindings.Steps steps, BooleanSupplier opened, Runnable capture, Runnable close) {
        steps.add("variant-no-block", () -> KeyBindings.press(mc.options.keyHotbarSlots[8]),
                () -> mc.player.getMainHandItem().isEmpty(), () -> {}, 5);
        steps.add("variant-curios", this::sharedShortcut, opened, capture, 9);
        steps.add("variant-curios-close", close, () -> active.get() == null, () -> {}, 7);
    }

    private void sharedShortcut() {
        var selector = key("selection_screen");
        if (!"key.keyboard.g".equals(selector.saveString()) || !selector.saveString().equals(equipmentKey().saveString()))
            throw new IllegalStateException("Expected the ATM11 G conflict");
        queuedPress(selector);
    }

    public void independentBindings(KeyBindings.Steps steps, BooleanSupplier equipped, Runnable close) {
        steps.add("variant-controls", () -> KeyBindings.press(mc.options.keyHotbarSlots[0]),
                () -> held(mc.player, 1), () -> {}, 6);
        steps.add("variant-rebound-equipment", () -> {
            bind(equipmentKey(), "y");
            queuedPress(equipmentKey());
        }, equipped, () -> {}, 8);
        steps.add("variant-controls-close", close, () -> active.get() == null, () -> bind(equipmentKey(), "g"), 6);
        steps.add("variant-rebound-separate", () -> {
            bind(key("selection_screen"), "y");
            queuedPress(equipmentKey());
        }, equipped, () -> {}, 8);
        steps.add("variant-separate-close", close, () -> active.get() == null, () -> {}, 6);
        steps.add("variant-rebound-picker", () -> queuedPress(key("selection_screen")),
                () -> selectorScreen() && (int) read("currentIndex") == 1, () -> {}, 8);
        steps.add("variant-defaults", () -> CreativeInput.tap((Screen) active.get(), 256, false),
                () -> active.get() == null && held(mc.player, 1), () -> {
                    bind(key("selection_screen"), "g");
                    if (!equipmentKey().isDefault() || !key("selection_screen").isDefault())
                        throw new IllegalStateException("Bindings not restored");
                }, 6);
    }

    private static void bind(KeyMapping mapping, String code) {
        mapping.setKey(InputConstants.getKey("key.keyboard." + code));
        KeyMapping.resetMapping();
    }

    private KeyMapping equipmentKey() {
        return Arrays.stream(mc.options.keyMappings)
                .filter(k -> "key.curios.open.desc".equals(k.getName())).findFirst().orElseThrow();
    }

    private void queuedPress(KeyMapping mapping) {
        // Both handlers run at the end of the tick with different priority.
        // Queue the physical press between ticks so neither handler misses it.
        try {
            Minecraft.class.getMethod("schedule", Runnable.class).invoke(mc, (Runnable) () -> KeyBindings.press(mapping));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot enqueue 26.1.2 shortcut", failure);
        }
    }

    private boolean picker() {
        return selectorScreen() && (int) read("currentIndex") == 0;
    }

    private boolean selectorScreen() {
        String owner = legacy ? "betterblockz" : "z_core";
        return active.get() instanceof Screen screen && screen.getClass().getName().equals(
                "net.ricmc." + owner + ".client.screen.BlockZVariantSelectorScreen");
    }

    private void hover() {
        var screen = (Screen) active.get();
        var entries = (List<?>) read("variants");
        if (entries.size() < 3 || !(prefix + 1).equals(BuiltInRegistries.ITEM.getKey((Item) entries.get(1)).toString()))
            throw new IllegalStateException("Wrong picker family " + entries);
        // Both have five columns. Original BetterBlockZ reserves a 48px model preview plus a heading.
        int height = ((entries.size() + 4) / 5) * 20;
        x = screen.width / 2 - (legacy ? 50 : 48) + 20 + 8;
        y = (legacy ? (screen.height - 67 - height) / 2 + 67 : screen.height / 2 - (height - 4) / 2) + 8;
        HostedInput.moveWindow(mc, version, x, y);
    }

    private Object read(String name) {
        var screen = active.get();
        try {
            var field = screen.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing selector " + name, failure);
        }
    }
}
