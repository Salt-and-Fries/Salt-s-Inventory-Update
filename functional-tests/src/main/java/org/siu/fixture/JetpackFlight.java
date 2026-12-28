package org.siu.fixture;

import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Drive the real equipment slot, key mappings and publisher packets in survival. */
public record JetpackFlight(boolean fabric, HostedSteps steps, Runnable armor, BooleanSupplier opened,
                            IntConsumer click, IntSupplier cursor, Runnable close, BooleanSupplier closed,
                            Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                            Consumer<String> inventory, Consumer<String> world) {
    private static final int CHEST = 6, HOTBAR = 36;

    private static String id(boolean fabric) {
        return fabric ? "iron-jetpacks:creative_jetpack" : "ironjetpacks:jetpack";
    }

    public static List<CatalogProbe> items(boolean fabric) {
        return List.of(new CatalogProbe("jet", fabric ? "iron-jetpacks" : "ironjetpacks",
                null, id(fabric), "creative jetpack", false));
    }

    public void schedule() {
        var mc = Minecraft.getInstance();
        steps.add("jet-open", armor, opened, () -> {}, 6);
        move("jet-equipped", HOTBAR, CHEST);
        steps.add("jet-idle", close, () -> closed.getAsBoolean() && state(mc.player, false, false),
                () -> world.accept("jet-idle"), 28);
        toggle("jet-engine", "engine", true, false);
        toggle("jet-hover", "hover", true, true);
        verify("jet-server", true);
        steps.add("jet-settings", armor, () -> opened.getAsBoolean() && state(mc.player, true, true),
                () -> inventory.accept("jet-settings"), 12);
        steps.add("jet-back", close, closed, () -> {}, 6);
        toggle("jet-stop", "hover", true, false);
        steps.add("jet-power-off", () -> tap("engine"), () -> state(mc.player, false, false), () -> {}, 10);
        verify("jet-restored", false);
        steps.add("jet-unequip", armor, opened, () -> {}, 6);
        move("jet-returned", CHEST, HOTBAR);
        steps.add("jet-clear", close, closed, () -> world.accept("jet-clear"), 28);
        steps.add("jet-clean", () -> server.accept(p -> {
            if (!moved(p, CHEST, HOTBAR) || !p.inventoryMenu.getCarried().isEmpty() || p.containerMenu != p.inventoryMenu)
                throw new IllegalStateException("Jetpack was not returned to the hotbar");
        }), done, () -> {}, 6);
    }

    private void move(String name, int from, int to) {
        steps.add(name + "-pick", () -> click.accept(from), () -> cursor.getAsInt() == 1, () -> {}, 6);
        steps.add(name, () -> click.accept(to),
                () -> cursor.getAsInt() == 0 && moved(Minecraft.getInstance().player, from, to),
                () -> inventory.accept(name), 9);
    }

    private boolean moved(Player player, int from, int to) {
        return player.inventoryMenu.getSlot(from).getItem().isEmpty()
                && pack(player.inventoryMenu.getSlot(to).getItem());
    }

    private boolean pack(ItemStack stack) {
        return stack.getCount() == 1 && id(fabric).equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
                && stack.getHoverName().getString().contains("Creative Jetpack");
    }

    private void toggle(String name, String binding, boolean engine, boolean hover) {
        steps.add(name, () -> tap(binding), () -> state(Minecraft.getInstance().player, engine, hover),
                () -> world.accept(name), 14);
    }

    private void tap(String binding) {
        String name = (fabric ? "key.iron-jetpacks." : "keybind.ironjetpacks.") + binding;
        KeyBindings.press(Arrays.stream(Minecraft.getInstance().options.keyMappings)
                .filter(key -> key.getName().equals(name)).findFirst().orElseThrow());
    }

    private void verify(String name, boolean enabled) {
        steps.add(name, () -> server.accept(p -> {
            if (!state(p, enabled, enabled) || p.containerMenu != p.inventoryMenu)
                throw new IllegalStateException("Server jetpack state mismatch");
        }), done, () -> {}, 6);
    }

    private boolean state(Player player, boolean engine, boolean hover) {
        var stack = player.inventoryMenu.getSlot(CHEST).getItem();
        if (!pack(stack)) return false;
        try {
            var owner = fabric ? stack.getItem() : null;
            var type = fabric ? owner.getClass() : Class.forName("com.blakebr0.ironjetpacks.util.JetpackUtils");
            return (boolean) type.getMethod("isEngineOn", ItemStack.class).invoke(owner, stack) == engine
                    && (boolean) type.getMethod("isHovering", ItemStack.class).invoke(owner, stack) == hover;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read jetpack settings", failure);
        }
    }
}
