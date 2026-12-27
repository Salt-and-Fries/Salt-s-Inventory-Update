package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

/** Edit the trophy placed from Creative, then compare the preview and authoritative block. */
public final class TrophyEditor {
    private static final String SCREEN = "cy.jdkdigital.trophymanager.client.gui.TrophyScreen";
    private final String version;
    private final boolean legacy;
    private final boolean reset;
    private final Supplier<Object> active;
    private final CatalogItems.Placement trophy = new CatalogItems.Placement("trophy", "trophymanager:trophy");
    private final Minecraft mc = Minecraft.getInstance();
    private Settings original;
    private Settings saved;
    private Settings after;
    private Settings remote;

    private record Settings(float scale, double offset, float x, float y, float z) {}

    public TrophyEditor(String version, Supplier<Object> active) {
        this.version = version;
        legacy = version.equals("1.20.1");
        reset = version.equals("26.1.2");
        this.active = active;
    }

    public void schedule(KeyBindings.Steps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Consumer<String> capture, Consumer<String> world, boolean requireRollback) {
        trophy.place(steps, () -> active.get() == null);
        steps.add("trophy-open", trophy::use, this::shown, () -> {
            original = read(mc.level);
            capture.accept("trophy-open");
        }, 10);
        steps.add("trophy-edit", () -> {
            change("+");
            if (!legacy) rotate(0.75);
            saved = read(mc.level);
        }, () -> saved.scale() > original.scale() && saved.offset() > original.offset()
                && (legacy || saved.x() != original.x() && saved.y() != original.y() && saved.z() != original.z()),
                () -> capture.accept("trophy-edit"), 8);
        steps.add("trophy-apply", this::apply, () -> active.get() == null, () -> world.accept("trophy-apply"), 12);
        steps.add("trophy-server", () -> server.accept(player -> requireSaved(player, saved)), done, () -> {}, 6);
        steps.add("trophy-reopen", trophy::use, () -> shown() && read(mc.level).equals(saved),
                () -> capture.accept("trophy-reopen"), 8);
        if (reset) {
            steps.add("trophy-reset", () -> button("gui.trophy.reset"), () -> shown() && read(mc.level).equals(original),
                    () -> capture.accept("trophy-reset"), 7);
            steps.add("trophy-close", this::apply, () -> active.get() == null, () -> {}, 7);
        } else {
            steps.add("trophy-preview", () -> {
                change("-");
                if (!legacy) rotate(0.25);
            }, () -> read(mc.level).scale() < saved.scale() && read(mc.level).offset() < saved.offset()
                            && (legacy || read(mc.level).x() != saved.x() && read(mc.level).y() != saved.y()
                                    && read(mc.level).z() != saved.z()),
                    () -> capture.accept("trophy-preview"), 7);
            steps.add("trophy-cancel", () -> button("gui.cancel"), () -> active.get() == null,
                    () -> world.accept("trophy-cancel"), 8);
        }
        steps.add("trophy-authority", () -> server.accept(player -> requireSaved(player, reset ? original : saved)),
                done, () -> {}, 5);
        steps.add("trophy-check", trophy::use, this::shown, () -> {
            after = read(mc.level);
            System.out.println("SIU_TROPHY_FINAL prior=" + original + " saved=" + saved + " reopened=" + after);
            capture.accept("trophy-check");
        }, 9);
        steps.add("trophy-finish", () -> {
            if (reset) apply();
            else button("gui.cancel");
        }, () -> active.get() == null, () -> {
            if (reset && !original.equals(after) || !reset && requireRollback && !saved.equals(after))
                throw new IllegalStateException("Preview survived dismissal, reopened " + after);
        }, 8);
        if (reset) return;
        steps.add("trophy-reedit", trophy::use, this::shown, () -> change("+"), 7);
        steps.add("trophy-refresh", () -> server.accept(player -> {
            // A second edit arrives from the authoritative world during a local preview.
            Level level = player.level();
            var entity = level.getBlockEntity(trophy.pos);
            try {
                entity.getClass().getField("scale").setFloat(entity, 0.4f);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot update trophy on server", failure);
            }
            entity.setChanged();
            remote = read(level);
            var state = level.getBlockState(trophy.pos);
            level.sendBlockUpdated(trophy.pos, state, state, 3);
        }), () -> done.getAsBoolean() && shown() && read(mc.level).equals(remote),
                () -> capture.accept("trophy-refresh"), 8);
        steps.add("trophy-interrupt", () -> {
            change("+");
            if (read(mc.level).equals(remote)) throw new IllegalStateException("Expected a fresh trophy preview");
            CreativeInput.tap((Screen) active.get(), 256, true);
        }, () -> active.get() == null, () -> {
            if (requireRollback && !read(mc.level).equals(remote))
                throw new IllegalStateException("Closing trophy replaced a newer server update");
        }, 8);
        steps.add("trophy-remote", () -> server.accept(player -> requireSaved(player, remote)), done, () -> {}, 5);
    }

    private void rotate(double fraction) {
        var sliders = controls(null).stream().filter(w -> w.getClass().getName().endsWith("$RotationSlider")).toList();
        if (sliders.size() != 3) throw new IllegalStateException("Expected three rotation sliders");
        for (var slider : sliders) HostedInput.click((Screen) active.get(), version,
                slider.getX() + slider.getWidth() * fraction, slider.getY() + slider.getHeight() / 2.);
    }

    private void requireSaved(ServerPlayer player, Settings expected) {
        var actual = read(player.level());
        if (player.containerMenu != player.inventoryMenu || !expected.equals(actual))
            throw new IllegalStateException("Server trophy " + actual + ", expected " + expected);
    }

    private Settings read(Level level) {
        var entity = level.getBlockEntity(trophy.pos);
        if (entity == null) throw new IllegalStateException("Missing trophy");
        try {
            var type = entity.getClass();
            return new Settings(type.getField("scale").getFloat(entity), type.getField("offsetY").getDouble(entity),
                    type.getField("rotX").getFloat(entity), legacy ? 0 : type.getField("rotY").getFloat(entity),
                    legacy ? 0 : type.getField("rotZ").getFloat(entity));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot read trophy transform", failure);
        }
    }

    private boolean shown() {
        return active.get() != null && active.get().getClass().getName().equals(SCREEN);
    }

    private List<AbstractWidget> controls(String text) {
        return ((Screen) active.get()).children().stream().filter(AbstractWidget.class::isInstance)
                .map(AbstractWidget.class::cast).filter(button -> button.active && button.visible
                        && (text == null || button.getMessage().getString().equals(text))).toList();
    }

    private void change(String symbol) {
        var pair = controls(symbol);
        if (pair.size() != 2) throw new IllegalStateException("Expected scale and offset controls " + symbol);
        for (var button : pair) click(button);
    }

    private void apply() { button(legacy ? "gui.ok" : "gui.apply"); }

    private void button(String key) {
        var buttons = controls(Component.translatable(key).getString());
        if (buttons.size() != 1) throw new IllegalStateException("Expected trophy control " + key);
        click(buttons.get(0));
    }

    private void click(AbstractWidget widget) {
        HostedInput.click((Screen) active.get(), version, widget.getX() + widget.getWidth() / 2.,
                widget.getY() + widget.getHeight() / 2.);
    }
}
