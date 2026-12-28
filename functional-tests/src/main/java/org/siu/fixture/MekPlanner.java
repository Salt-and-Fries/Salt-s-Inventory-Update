package org.siu.fixture;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;

/** The calculator consumes mouse flags from the loader during its next recipe draw. */
final class MekPlanner {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final Supplier<Object> layout;
    private final Supplier<Screen> screen;
    private Screen parent;
    private int width;
    private float rotation;
    private int layers;

    MekPlanner(String version, Supplier<Object> layout, Supplier<Screen> screen) {
        this.version = version;
        this.layout = layout;
        this.screen = screen;
    }

    void schedule(HostedSteps steps, Consumer<String> capture) {
        steps.add("plan-results", () -> {
            parent = screen.get();
            width = width();
            if (!widget("costsList").visible || widget("resultsList").visible)
                throw new IllegalStateException("Unexpected initial multiblock tab");
            click(widget("resultsButton"));
        }, () -> !widget("costsList").visible && widget("resultsList").visible, () -> capture.accept("plan-results"), 8);
        steps.add("plan-costs", () -> click(widget("costsButton")),
                () -> widget("costsList").visible && !widget("resultsList").visible, () -> {}, 5);
        steps.add("plan-wide", () -> adjust("getPlusButton"), () -> width() == width + 1,
                () -> capture.accept("plan-wide"), 8);
        steps.add("plan-preview", () -> click(widget("previewButton")),
                () -> screen.get() != null && screen.get().getClass().getName().equals(
                        "giselle.jei_mekanism_multiblocks.client.gui.PreviewScreen"),
                () -> capture.accept("plan-preview"), 10);
        steps.add("plan-block", () -> {
            var preview = screen.get();
            HostedInput.moveWindow(mc, version, preview.width / 2., preview.height / 2.);
        }, () -> WorkshopFixture.member(screen.get(), "hit") instanceof net.minecraft.world.phys.BlockHitResult hit
                && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK, () -> capture.accept("plan-block"), 8);
        steps.add("plan-rotate", () -> {
            var preview = screen.get();
            rotation = rotation();
            int x = preview.width / 2, y = preview.height / 2;
            HostedInput.drag(preview, version, x, y, x + 41, y - 15);
        }, () -> rotation() != rotation, () -> capture.accept("plan-rotate"), 7);
        steps.add("plan-layer", () -> {
            layers = layers();
            var slider = (AbstractWidget) WorkshopFixture.member(screen.get(), "renderHeightSilder");
            var minus = (AbstractWidget) WorkshopFixture.read(slider, "getMinusButton");
            HostedInput.clickWindow(mc, version, slider.getX() + minus.getX() + minus.getWidth() / 2.,
                    slider.getY() + minus.getY() + minus.getHeight() / 2.);
        }, () -> layers() == layers - 1, () -> capture.accept("plan-layer"), 8);
        steps.add("plan-reset", () -> {
            var button = (AbstractWidget) WorkshopFixture.member(screen.get(), "resetButton");
            HostedInput.clickWindow(mc, version, button.getX() + button.getWidth() / 2.,
                    button.getY() + button.getHeight() / 2.);
        }, this::reset, () -> capture.accept("plan-reset"), 8);
        steps.add("plan-home", () -> HostedInput.moveWindow(mc, version, 5, 5),
                this::reset, () -> capture.accept("plan-home"), 8);
        steps.add("plan-return", () -> screen.get().onClose(),
                () -> screen.get() == parent && width() == width + 1 && widget("costsList").visible, () -> {}, 8);
        steps.add("plan-restored", () -> adjust("getMinusButton"), () -> width() == width,
                () -> capture.accept("plan-restored"), 8);
    }

    private int width() {
        return (int) WorkshopFixture.read(WorkshopFixture.read(layout.get(), "getRecipe"), "getDimensionWidth");
    }

    private int layers() {
        return (int) WorkshopFixture.read(WorkshopFixture.member(screen.get(), "level"), "getRenderHeight");
    }

    private boolean reset() { return rotation() == rotation && layers() == layers; }

    private float rotation() { return (float) WorkshopFixture.member(screen.get(), "rotationY"); }

    private AbstractWidget widget(String name) {
        var recipe = WorkshopFixture.read(layout.get(), "getRecipe");
        try {
            var base = Class.forName("giselle.jei_mekanism_multiblocks.client.jei.MultiblockWidget");
            var field = base.getDeclaredField(name);
            field.setAccessible(true);
            return (AbstractWidget) field.get(recipe);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect calculator control " + name, error);
        }
    }

    private void adjust(String action) {
        var configs = widget("configsList");
        var items = (AbstractWidget) WorkshopFixture.read(configs, "getItems");
        var slider = widget("widthWidget");
        click((AbstractWidget) WorkshopFixture.read(slider, action), configs, items, slider);
    }

    private void click(AbstractWidget target, AbstractWidget... parents) {
        var area = WorkshopFixture.read(layout.get(), "getRect");
        int x = (int) WorkshopFixture.read(area, "getX");
        int y = (int) WorkshopFixture.read(area, "getY");
        for (var ancestor : parents) {
            x += ancestor.getX();
            y += ancestor.getY();
        }
        if (!target.visible || !target.active) throw new IllegalStateException("Unavailable " + target.getMessage());
        HostedInput.clickWindow(mc, version, x + target.getX() + target.getWidth() / 2.,
                y + target.getY() + target.getHeight() / 2.);
    }
}
