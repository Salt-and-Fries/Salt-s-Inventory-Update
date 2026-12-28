package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Arrays;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** The base mod owns the ability binding and config. Its addon replaces these goggles with a relic. */
public final class ArtifactGear {
    private KeyMapping toggle;
    private InputConstants.Key previous;
    private Screen parent;

    public static List<CatalogProbe> items() {
        return List.of(new CatalogProbe("artifacts", "artifacts", null, "artifacts:night_vision_goggles",
                "night vision goggles", false));
    }

    public void schedule(String version, boolean fabric, boolean desktop, HostedSteps steps, Supplier<?> current, Consumer<Screen> show,
                         Runnable inventory, BooleanSupplier ready, Runnable hover, Runnable close,
                         Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done, Consumer<String> capture) {
        var mc = Minecraft.getInstance();
        steps.add("artifact-open", () -> {
            toggle = Arrays.stream(mc.options.keyMappings)
                    .filter(key -> key.getName().equals("artifacts.key.night_vision_goggles.toggle"))
                    .findFirst().orElseThrow();
            try {
                previous = HostedInput.key(toggle);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot read goggles binding", failure);
            }
            toggle.setKey(InputConstants.getKey("key.keyboard.f8"));
            KeyMapping.resetMapping();
            inventory.run();
        }, ready, () -> {}, 8);
        steps.add("artifact-toggle", hover, ready, () -> {
            var stack = mc.player.inventoryMenu.getSlot(36).getItem();
            var lines = Screen.getTooltipFromItem(mc, stack);
            String hint = Component.translatable("artifacts.tooltip.toggle_keymapping",
                    toggle.getTranslatedKeyMessage()).getString();
            // Both pinned 1.21.1 originals test the logical side backwards.
            int count = version.equals("1.21.1") && !desktop ? 0 : 1;
            if (stack.isEmpty() || lines.stream().filter(c -> c.getString().contains(hint)).count() != count)
                throw new IllegalStateException("Expected " + count + " copies of " + hint + " in " + lines);
            capture.accept("artifact-toggle");
        }, 12);
        steps.add("artifact-stow", () -> {
            close.run();
            toggle.setKey(previous);
            KeyMapping.resetMapping();
        }, () -> current.get() == null, () -> {}, 6);
        steps.add("artifact-parent", () -> show.accept(parent = new PauseScreen(true)),
                () -> current.get() == parent, () -> {}, 5);
        steps.add("artifact-config", () -> show.accept(BuildingSettings.factory(version, fabric, "artifacts", parent)),
                () -> DiscoveryTabs.settingsOpen(current.get(), true), () -> capture.accept("artifact-config"), 10);
        steps.add("artifact-return", () -> DiscoveryTabs.dismissSettings(current.get(), true, version),
                () -> current.get() == parent, () -> {}, 5);
        steps.add("artifact-resume", () -> parent.onClose(), () -> current.get() == null, () -> {}, 6);
        steps.add("artifact-server", () -> {
            var stack = mc.player.inventoryMenu.getSlot(36).getItem().copy();
            server.accept(p -> {
                if (stack.isEmpty() || !ItemStack.matches(stack, p.inventoryMenu.getSlot(36).getItem())
                        || p.containerMenu != p.inventoryMenu || !p.inventoryMenu.getCarried().isEmpty())
                    throw new IllegalStateException("Lost goggles while browsing");
            });
        }, done, () -> {}, 4);
    }
}
