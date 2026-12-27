package org.siu.fixture;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;

/** Compare the packed FancyMenu layout before either client joins a world. */
public final class FrontMenu {
    private final String version;
    private final Supplier<Object> active;
    private final BooleanSupplier overlay;
    private final BiConsumer<String, Screen> capture;
    private CompletableFuture<Void> reload;

    public FrontMenu(String version, Supplier<Object> active, BooleanSupplier overlay,
                     BiConsumer<String, Screen> capture) {
        this.version = version;
        this.active = active;
        this.overlay = overlay;
        this.capture = capture;
    }

    public void schedule(KeyBindings.Steps steps, Runnable resize, BiConsumer<Integer, Integer> pointer) {
        steps.add("front-scale", () -> {
            var mc = Minecraft.getInstance();
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1280, 900);
            mc.options.guiScale().set(2);
            resize.run();
            if (active.get() instanceof Screen current && current.getClass().getSimpleName().equals("AccessibilityOnboardingScreen"))
                current.onClose();
        }, () -> title() && Minecraft.getInstance().getWindow().getGuiScale() == 2, () -> {}, 45);
        steps.add("front-title", () -> pointer.accept(10, 10), this::title, () -> {
            if (options().isHovered()) throw new IllegalStateException("Options is already hovered");
            capture.accept("front-title", screen());
        }, 8);
        steps.add("front-hover", () -> {
            var button = options();
            pointer.accept(button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }, () -> title() && options().isHovered(), () -> capture.accept("front-hover", screen()), 8);
        steps.add("front-options", () -> {
            var button = options();
            HostedInput.click(screen(), version, button.getX() + button.getWidth() / 2., button.getY() + button.getHeight() / 2.);
        }, () -> active.get() instanceof Screen current && current.getClass().getSimpleName().equals("OptionsScreen"),
                () -> capture.accept("front-options", screen()), 12);
        steps.add("front-return", () -> screen().onClose(), this::title, () -> {
            options();
            capture.accept("front-return", screen());
        }, 10);
        steps.add("front-loading", () -> reload = Minecraft.getInstance().reloadResourcePacks(),
                this::drippyVisible, () -> capture.accept("front-loading", drippy()), 0);
        steps.add("front-reloaded", () -> {}, () -> reload.isDone() && title(), () -> {
            reload.join();
            options();
            capture.accept("front-reloaded", screen());
        }, 12);
    }

    private Screen screen() { return (Screen) active.get(); }
    private boolean title() { return active.get() instanceof TitleScreen && !overlay.getAsBoolean(); }

    private AbstractWidget options() {
        // Only the vanilla Options button occupies this exact anchor in both exports.
        // Never fall back to clicking the nearby external links or multiplayer controls.
        var title = screen();
        for (var child : title.children()) {
            if (child instanceof AbstractWidget button && button.active && button.visible
                    && button.getX() == title.width / 2 - 124 && button.getY() == title.height / 2 + 73
                    && button.getWidth() == 120 && button.getHeight() == 29) return button;
        }
        throw new IllegalStateException("Missing pack Options control in " + title.width + " x " + title.height
                + " title " + title.children().stream().filter(AbstractWidget.class::isInstance)
                        .map(AbstractWidget.class::cast).map(w -> w.getMessage().getString() + "@" + w.getX()
                                + "," + w.getY() + " " + w.getWidth() + "x" + w.getHeight()).toList());
    }

    private static Screen drippy() {
        try {
            var loading = Class.forName("net.minecraft.client.gui.screens.LoadingOverlay");
            var field = loading.getDeclaredField("drippyOverlayScreen");
            field.setAccessible(true);
            return (Screen) field.get(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Drippy loading overlay", failure);
        }
    }

    private boolean drippyVisible() {
        if (reload.isCompletedExceptionally()) reload.join();
        if (!overlay.getAsBoolean()) {
            if (reload.isDone()) throw new IllegalStateException("No active Drippy progress rendering during reload");
            return false;
        }
        var screen = drippy();
        if (screen == null || !screen.getClass().getSimpleName().equals("DrippyOverlayScreen")
                || screen.children().stream().filter(w -> w.getClass().getSimpleName().equals("RendererWidget")).count() < 2)
            return false;
        try {
            // Drippy updates this only after resolving FancyMenu's customization layer.
            var cache = Class.forName("de.keksuccino.drippyloadingscreen.mixin.MixinCache");
            float progress = cache.getField("cachedCurrentLoadingScreenProgress").getFloat(null);
            return progress > 0 && progress < 1;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Drippy progress", failure);
        }
    }
}
