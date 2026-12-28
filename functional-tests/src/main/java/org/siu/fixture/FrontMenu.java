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
    // Stable identifiers shared by both exported layouts.
    private static final String LANGUAGE = "ae9a08b4-a547-4b6b-b656-6477f2fe907e-1756766160263";
    private static final String PROGRESS = "45d1fd1c-7a8b-4df9-872f-6152c40228d9-1756867858982";
    private static final String LAYERS = "de.keksuccino.fancymenu.customization.layer.ScreenCustomizationLayerHandler";
    private final String version;
    private final Supplier<Object> active;
    private final BooleanSupplier overlay;
    private final BiConsumer<String, Screen> capture;
    private CompletableFuture<Void> reload;
    private boolean sampledProgress;
    private long fadeEnd;

    private static boolean titleOnly(String scenario, String version) {
        // Cupboard on Forge 1.20.1 initializes its client config only on ScreenEvent.Opening for TitleScreen.
        return scenario.equals("settinglibs") && version.equals("1.20.1");
    }

    public static boolean enabled(String scenario, String version) {
        if (scenario.equals("aether") || scenario.equals("aetherii") || titleOnly(scenario, version)) return true;
        if (!scenario.equals("bindings")) return scenario.equals("frontmenu") || scenario.equals("lobby") || scenario.equals("accounts") || scenario.equals("accountpack") || scenario.equals("memoryprompt") || scenario.equals("shaderoptions");
        // Class.getResource searches just the calling module on NeoForge.
        // Resolve across modules without initializing the renderer during bootstrap.
        try {
            Class.forName(LAYERS, false, FrontMenu.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException absent) {
            return false;
        }
    }

    public FrontMenu(String version, Supplier<Object> active, BooleanSupplier overlay,
                     BiConsumer<String, Screen> capture) {
        this.version = version;
        this.active = active;
        this.overlay = overlay;
        this.capture = capture;
    }

    /** Reach the first real title via the normal loader and accessibility screens. */
    private void launchToTitle(HostedSteps steps, Runnable resize, boolean warning) {
        steps.add("front-launcher", () -> {
            var mc = Minecraft.getInstance();
            mc.options.pauseOnLostFocus = false;
            mc.getWindow().setWindowed(1280, 900);
            mc.options.guiScale().set(2);
            resize.run();
        }, () -> !overlay.getAsBoolean() && active.get() instanceof Screen, this::continueWarnings, 5);
        if (warning) {
            steps.add("memory-warning", () -> {}, () -> !overlay.getAsBoolean() && memoryWarning(), () -> {
                var message = (net.minecraft.network.chat.Component) WorkshopFixture.member(screen(), "message");
                if (!message.getString().contains("1024"))
                    throw new IllegalStateException("Unexpected memory limit " + message.getString());
                for (String id : new String[]{"button.stopremind", "button.howto"})
                    memoryButton(net.minecraft.network.chat.Component.translatable(id));
                capture.accept("memory-warning", screen());
            }, 15);
            steps.add("memory-proceed", () -> {
                var button = memoryButton(net.minecraft.network.chat.CommonComponents.GUI_PROCEED);
                HostedInput.click(screen(), version, button.getX() + button.getWidth() / 2., button.getY() + button.getHeight() / 2.);
            }, () -> active.get() instanceof Screen && !memoryWarning() && !overlay.getAsBoolean(),
                    this::continueWarnings, 10);
        }
        steps.add("front-scale", () -> {
            if (active.get() instanceof Screen current && current.getClass().getSimpleName().equals("AccessibilityOnboardingScreen")) {
                System.out.println("Completing first-run accessibility onboarding before the title screen");
                current.onClose();
            }
        }, () -> title() && Minecraft.getInstance().getWindow().getGuiScale() == 2, () -> {}, 45);
    }

    public void schedule(String scenario, HostedSteps steps, Runnable resize, boolean fabric,
                         java.util.function.Consumer<Screen> open, BiConsumer<Integer, Integer> pointer) {
        launchToTitle(steps, resize, scenario.equals("memoryprompt"));
        if (scenario.equals("memoryprompt")) {
            steps.add("memory-title", () -> {}, this::title, () -> capture.accept("memory-title", screen()), 12);
            return;
        }
        if (scenario.equals("shaderoptions")) {
            new VideoControls(version, this::screen).settings(steps, open, name -> capture.accept(name, screen()));
            return;
        }
        if (scenario.equals("aether") || scenario.equals("aetherii")) {
            new AetherLibraries(steps, name -> capture.accept(name, screen())).menus(version, this::screen, this::title);
            return;
        }
        if (titleOnly(scenario, version)) return;
        if (scenario.equals("lobby") || scenario.equals("accounts") || scenario.equals("accountpack")) {
            new ServerLobby(version, fabric, !scenario.equals("lobby"), active, capture).schedule(steps, open, pointer);
            return;
        }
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
        steps.add("front-language-hover", () -> {
            var target = language();
            pointer.accept(target.x(), target.y());
        }, this::title, () -> capture.accept("front-language-hover", screen()), 9);
        steps.add("front-language", () -> {
            var target = language();
            HostedInput.click(screen(), version, target.x(), target.y());
        }, () -> active.get() instanceof Screen current && current.getClass().getSimpleName().equals("LanguageSelectScreen"),
                () -> capture.accept("front-language", screen()), 12);
        steps.add("front-language-return", () -> screen().onClose(), this::title, () -> {
            options();
            pointer.accept(10, 10);
        }, 8);
        steps.add("front-loading", () -> {
            reload = Minecraft.getInstance().reloadResourcePacks();
            // Drippy constructs a screen at opacity 1 before its first real fade frame.
            fadeEnd = System.nanoTime() + 500_000_000L;
        },
                this::drippyVisible, () -> capture.accept("front-loading", drippy()), 0);
        steps.add("front-reloaded", () -> {}, () -> reload.isDone() && title(), () -> {
            reload.join();
            options();
            capture.accept("front-reloaded", screen());
        }, 12);
    }

    private Screen screen() { return (Screen) active.get(); }
    private boolean title() { return active.get() instanceof TitleScreen && !overlay.getAsBoolean(); }

    private boolean memoryWarning() {
        return active.get() instanceof Screen current && current.getClass().getName().equals("com.memorysettings.MemoryErrorScreen");
    }

    private AbstractWidget memoryButton(net.minecraft.network.chat.Component label) {
        return screen().children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(button -> button.visible && button.active && button.getMessage().getString().equals(label.getString()))
                .findFirst().orElseThrow(() -> new IllegalStateException("No active memory control " + label));
    }

    private void continueWarnings() {
        var current = screen();
        var type = current.getClass();
        if (!type.getName().equals("net.neoforged.neoforge.client.gui.LoadingErrorScreen")) return;
        try {
            // NeoForge 26.2 reports publishers' deprecated logoFile metadata here.
            // Never press the crash-report button that occupies the same position on errors.
            var errors = type.getDeclaredField("modLoadErrors");
            var warnings = type.getDeclaredField("modLoadWarnings");
            errors.setAccessible(true);
            warnings.setAccessible(true);
            var failures = (java.util.List<?>) errors.get(current);
            var notices = (java.util.List<?>) warnings.get(current);
            if (!failures.isEmpty() || notices.isEmpty())
                throw new IllegalStateException("NeoForge did not finish loading: " + failures);
            System.out.println("SIU_PACK_LAUNCHER_WARNING_COUNT " + notices.size());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot verify NeoForge warning screen", failure);
        }
        var proceed = net.minecraft.network.chat.Component.translatable("fml.button.continue.launch").getString();
        for (var child : current.children()) {
            if (child instanceof AbstractWidget button && button.active && button.visible
                    && button.getMessage().getString().equals(proceed)) {
                HostedInput.click(current, version, button.getX() + button.getWidth() / 2.,
                        button.getY() + button.getHeight() / 2.);
                return;
            }
        }
        throw new IllegalStateException("Missing NeoForge Proceed to main menu button");
    }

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

    private record Target(int x, int y) {}

    private static Object element(Screen screen, String id) throws ReflectiveOperationException {
        var layers = Class.forName(LAYERS);
        var layer = layers.getMethod("getLayerOfScreen", Screen.class).invoke(null, screen);
        return layer == null ? null : layer.getClass().getMethod("getElementByInstanceIdentifier", String.class)
                .invoke(layer, id);
    }

    private Target language() {
        var title = screen();
        try {
            var button = element(title, LANGUAGE);
            if (button == null) throw new IllegalStateException("Missing packed language element");
            var type = button.getClass();
            int x = (int) type.getMethod("getAbsoluteX").invoke(button);
            int y = (int) type.getMethod("getAbsoluteY").invoke(button);
            int width = (int) type.getMethod("getAbsoluteWidth").invoke(button);
            int height = (int) type.getMethod("getAbsoluteHeight").invoke(button);
            if (x != title.width / 2 - 124 || y != title.height / 2 + 42 || width != 120 || height != 28
                    || !(boolean) type.getMethod("containsMousePosition", double.class, double.class).invoke(button, x + 60., y + 14.))
                throw new IllegalStateException("Unexpected language target " + x + "," + y + " " + width + "x" + height);
            return new Target(x + 60, y + 14);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate the packed language button", failure);
        }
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
            sampledProgress |= progress > 0 && progress < 1;
            // The first progress update can precede the 500 ms fade-in. Capture the
            // actual custom progress element once the publisher has drawn its layer.
            var bar = element(screen, PROGRESS);
            return sampledProgress && System.nanoTime() >= fadeEnd && bar != null
                    && screen.getClass().getField("backgroundOpacity").getFloat(screen) >= 0.8F
                    && bar.getClass().getField("opacity").getFloat(bar) >= 0.8F;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Drippy progress", failure);
        }
    }
}
