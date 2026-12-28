package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Exercise the publisher's configuration, preview state and modal export cancellation. */
public final class SkyEditor {
    private static final String CLIENT = "fr.tathan.sky_aesthetics.client.";
    private final String version;
    private final boolean fabric, reference;
    private final Supplier<Object> current;
    private final Consumer<Screen> open;
    private Screen parent, editor;
    private Object config;

    public SkyEditor(String version, boolean fabric, boolean reference, Supplier<Object> current, Consumer<Screen> open) {
        this.version = version;
        this.fabric = fabric;
        this.reference = reference;
        this.current = current;
        this.open = open;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture, Consumer<String> world, Runnable inventory) {
        steps.add("sky-ready", () -> {
            Minecraft.getInstance().player.setXRot(-42);
            try {
                config = Class.forName("fr.tathan.SkyAesthetics").getField("CONFIG").get(null);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read sky configuration", e);
            }
        }, () -> current.get() == null && config != null, () -> {}, 10);
        steps.add("sky-world", () -> {}, () -> current.get() == null, () -> world.accept("sky-world"), 10);
        if (!version.equals("1.21.1")) {
            steps.add("sky-pause", () -> open.accept(parent = new PauseScreen(true)),
                    () -> current.get() == parent, () -> {}, 6);
            steps.add("sky-config", () -> open.accept(settings()),
                    () -> is("ConfigScreen") && WorkshopFixture.member(screen(), "configInstance") == config,
                    () -> {
                        capture.accept("sky-config");
                        if (version.equals("1.21.11")) {
                            String weather = Component.translatable("config.sky_aesthetics.disableCustomWeather").getString();
                            String skies = Component.translatable("config.sky_aesthetics.disableCustomSkies").getString();
                            if (!skies.equals("Disable Custom Skies")
                                    || !weather.equals(reference ? skies : "Disable Custom Weather"))
                                throw new IllegalStateException("Unexpected sky/weather labels " + skies + " / " + weather);
                        }
                    }, 12);
            steps.add("sky-parent", this::escape, () -> current.get() == parent, () -> {}, 6);
            steps.add("sky-back", this::escape, () -> current.get() == null, () -> {}, 6);
        }
        if (version.startsWith("26.")) {
            steps.add("sky-editor", this::press, () -> is("SkyEditorScreen"), () -> {
                editor = screen();
                if (preview()) throw new IllegalStateException("Unexpected preview on entry");
                capture.accept("sky-editor");
            }, 12);
            steps.add("sky-preview", () -> click("preview"), () -> current.get() == editor && preview(),
                    () -> capture.accept("sky-preview"), 12);
            steps.add("sky-peek", () -> click("peek"), () -> current.get() == null && preview(),
                    () -> world.accept("sky-peek"), 12);
            steps.add("sky-unpeek", this::press, () -> current.get() == editor && preview(),
                    () -> capture.accept("sky-unpeek"), 12);
            steps.add("sky-stop", () -> click("preview_stop"), () -> current.get() == editor && !preview(),
                    () -> capture.accept("sky-stop"), 10);
            steps.add("sky-export", () -> click("export"), () -> is("ExportScreen"),
                    () -> capture.accept("sky-export"), 12);
            steps.add("sky-cancel", this::escape, () -> current.get() == editor,
                    () -> capture.accept("sky-cancel"), 10);
            steps.add("sky-exit", this::escape, () -> current.get() == null && !preview(), () -> {}, 8);
        }
        inventory.run();
        steps.add("sky-resume", () -> {}, () -> current.get() == null && (editor == null || !preview()),
                () -> world.accept("sky-resume"), 8);
    }

    private Screen settings() {
        if (reference && fabric && version.equals("1.21.11")) {
            // ExoConfig 0.3.0 discards the registration. Assert the upstream gap before
            // capturing its own settings layout as a visual reference.
            if (BuildingSettings.lookup(version, true, "sky_aesthetics", parent).isPresent())
                throw new IllegalStateException("Sky Aesthetics now supplies a Mod Menu entry");
            try {
                return (Screen) Class.forName("fr.tathan.exoconfig.client.screen.ConfigScreen")
                        .getConstructor(Screen.class, Object.class).newInstance(parent, config);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot open the native Sky Aesthetics reference", failure);
            }
        }
        return BuildingSettings.factory(version, fabric, "sky_aesthetics", parent);
    }

    private boolean is(String simple) {
        return current.get() instanceof Screen screen && screen.getClass().getSimpleName().equals(simple);
    }

    private Screen screen() {
        return (Screen) current.get();
    }

    private void escape() {
        CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private void press() {
        try {
            var type = Class.forName(CLIENT + "screens.editor.SkyEditorEntry");
            var mapping = (KeyMapping) type.getField("OPEN_EDITOR").get(null);
            // In 26.2 both Friends and the editor default to O. Exercise the
            // publisher binding with a free key, then restore the user's mapping.
            var original = HostedInput.key(mapping);
            boolean conflict = version.equals("26.2") && original.equals(InputConstants.getKey("key.keyboard.o"));
            try {
                if (conflict) {
                    mapping.setKey(InputConstants.getKey("key.keyboard.k"));
                    KeyMapping.resetMapping();
                }
                HostedInput.press(mapping);
            } finally {
                if (conflict) {
                    mapping.setKey(original);
                    KeyMapping.resetMapping();
                }
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot use the editor binding", e);
        }
    }

    private boolean preview() {
        try {
            return Class.forName(CLIENT + "data.SkiesRegistry").getMethod("getPreviewSky").invoke(null) != null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot read the preview sky", e);
        }
    }

    private void click(String action) {
        String label = Component.translatable("sky_aesthetics.editor.action." + action).getString();
        var widget = BuildingSettings.widgets(screen()).stream()
                .filter(w -> w.visible && w.active && w.getMessage().getString().equals(label))
                .findFirst().orElseThrow(() -> new IllegalStateException("Missing editor control " + label));
        HostedInput.click(screen(), version, widget.getX() + widget.getWidth() / 2., widget.getY() + widget.getHeight() / 2.);
    }
}
