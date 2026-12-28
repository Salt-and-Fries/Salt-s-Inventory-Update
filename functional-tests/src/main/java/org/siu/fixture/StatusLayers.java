package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Web overlay above the world, colored health and absorption, then the character window. */
public final class StatusLayers {
    private final String version;
    private final boolean fabric;
    private final String spider;
    private final boolean hearts;
    private Screen parent;
    private Screen config;
    private Screen picker;

    public StatusLayers(String version, boolean fabric) {
        this.version = version;
        this.fabric = fabric;
        spider = version.equals("1.21.11") ? null : fabric ? "spider-overhaul" : "spider_overhaul";
        hearts = !version.equals("26.3");
    }

    public void settings(HostedSteps steps, Supplier<Screen> current, Consumer<Screen> show, Consumer<String> capture) {
        steps.add("effects-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, () -> current.get() == parent, () -> {}, 6);
        if (spider != null) {
            page(steps, spider, "effects-spiders", current, show, capture);
            steps.add("effects-spider-close", () -> CreativeInput.tap(config, InputConstants.KEY_ESCAPE,
                    CreativeInput.classic(version)), () -> current.get() == parent, () -> {}, 6);
        }
        if (hearts) {
            page(steps, "colorfulhearts", "effects-colors", current, show, capture);
            for (String kind : List.of("health", "absorption")) {
                String label = "effects-" + kind;
                steps.add(label, () -> {
                    String text = Component.translatable("colorfulhearts.options.button." + kind + "_colors").getString();
                    var button = BuildingSettings.widgets(config).stream()
                            .filter(w -> w.visible && w.active && w.getMessage().getString().equals(text))
                            .findFirst().orElseThrow();
                    HostedInput.click(config, version, button.getX() + 5, button.getY() + 5);
                }, () -> current.get() != null && current.get().getClass().getSimpleName().equals("ColorSelectionScreen"),
                        () -> {
                            picker = current.get();
                            if (!color().getValue().matches("#[0-9a-fA-F]{6}"))
                                throw new IllegalStateException("Invalid publisher color " + color().getValue());
                            capture.accept(label);
                        }, 10);
                String[] original = new String[1];
                steps.add(label + "-focus", () -> {
                    original[0] = color().getValue();
                    CreativeInput.clickSearch(picker, version, color(), false);
                }, () -> color().isFocused(), () -> {}, 4);
                steps.add(label + "-invalid", () -> {
                    CreativeInput.tap(picker, InputConstants.KEY_END, CreativeInput.classic(version));
                    CreativeInput.tap(picker, InputConstants.KEY_BACKSPACE, CreativeInput.classic(version));
                }, () -> color().getValue().length() == 6
                        && !((AbstractWidget) WorkshopFixture.member(picker, "saveButton")).active, () -> {}, 5);
                steps.add(label + "-restore", () -> CreativeInput.type(picker, original[0].substring(6), CreativeInput.classic(version)),
                        () -> color().getValue().equalsIgnoreCase(original[0]), () -> {}, 4);
                steps.add(label + "-close", () -> picker.onClose(), () -> current.get() == config, () -> {}, 6);
            }
            steps.add("effects-color-close", () -> config.onClose(), () -> current.get() == parent, () -> {}, 6);
        }
        steps.add("effects-return", () -> parent.onClose(), () -> current.get() == null, () -> {}, 6);
    }

    private EditBox color() {
        return (EditBox) ((List<?>) WorkshopFixture.member(picker, "editBoxes")).get(0);
    }

    private void page(HostedSteps steps, String id, String label, Supplier<Screen> current, Consumer<Screen> show,
                      Consumer<String> capture) {
        steps.add(label, () -> {
            config = BuildingSettings.factory(version, fabric, id, parent);
            show.accept(config);
        }, () -> current.get() == config && config != parent && !config.children().isEmpty(),
                () -> capture.accept(label), 10);
    }

    public void apply(ServerPlayer player, Consumer<String> command, boolean active) {
        if (spider != null) effect(command, spider + ":webbed", 0, active);
        if (hearts) {
            effect(command, "minecraft:health_boost", 5, active);
            effect(command, "minecraft:absorption", 2, active);
            player.setHealth(player.getMaxHealth());
        }
    }

    private static void effect(Consumer<String> command, String id, int level, boolean active) {
        command.accept(active ? "effect give @a " + id + " 60 " + level + " true" : "effect clear @a " + id);
    }

    public boolean matches(Player player, boolean active) {
        if (spider != null && active != player.getActiveEffects().stream().anyMatch(
                effect -> effect.getDescriptionId().equals("effect." + spider + ".webbed"))) return false;
        if (hearts && (player.getMaxHealth() != (active ? 44 : 20)
                || player.getHealth() != player.getMaxHealth() || player.getAbsorptionAmount() != (active ? 12 : 0)))
            return false;
        return !player.isCreative() && player.inventoryMenu.getCarried().isEmpty()
                && player.containerMenu == player.inventoryMenu;
    }
}
