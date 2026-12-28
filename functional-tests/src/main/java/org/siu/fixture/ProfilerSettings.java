package org.siu.fixture;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Use the bound profiler action, but never start recording, upload or follow an external link. */
public final class ProfilerSettings {
    private final String version;
    private final Supplier<?> current;
    private final boolean desktop;

    public ProfilerSettings(String version, Supplier<?> current, boolean desktop) {
        this.version = version;
        this.current = current;
        this.desktop = desktop;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture) {
        steps.add("profiler-home", this::open, this::home, () -> capture.accept("profiler-home"), 10);
        steps.add("profiler-sampler", this::toggleSample, this::sample,
                () -> capture.accept("profiler-sampler"), 6);
        steps.add("profiler-sampler-back", this::toggleSample, () -> !sample(), () -> {}, 4);
        steps.add("profiler-settings", this::settings, this::editor, () -> {
            if (!normal() || !checkbox().selected()) throw new IllegalStateException("Unexpected fresh profile");
            capture.accept("profiler-settings");
        }, 8);
        steps.add("profiler-off", () -> click(checkbox()), () -> !normal() && !checkbox().selected(),
                () -> capture.accept("profiler-off"), 5);
        steps.add("profiler-off-close", () -> screen().onClose(), () -> current.get() == null, () -> {}, 6);
        steps.add("profiler-reopen", this::open, this::home, () -> capture.accept("profiler-reopen"), 8);
        steps.add("profiler-retained", this::settings, this::editor, () -> {
            // The two published versions always initialize this checkbox with true.
            if (normal() || checkbox().selected() == desktop)
                throw new IllegalStateException("Unexpected reopen state on " + version);
            capture.accept("profiler-retained");
        }, 9);
        if (!desktop) steps.add("profiler-resync", () -> click(checkbox()),
                () -> !normal() && !checkbox().selected(), () -> {}, 4);
        steps.add("profiler-restore", () -> click(checkbox()), () -> normal() && checkbox().selected(), () -> {}, 6);
        steps.add("profiler-exit", () -> screen().onClose(), () -> current.get() == null, () -> {}, 6);
    }

    private Screen screen() { return (Screen) current.get(); }

    private void open() {
        try {
            var type = Class.forName("observable.Observable");
            KeyMapping key = (KeyMapping) type.getMethod("getPROFILE_KEYBIND").invoke(type.getField("INSTANCE").get(null));
            HostedInput.click(key, () -> {});
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot invoke profiler binding", failure);
        }
    }

    private boolean home() {
        return current.get() != null && current.get().getClass().getName().equals("observable.client.ProfileScreen");
    }

    private boolean editor() {
        return current.get() != null && current.get().getClass().getName().equals("observable.client.ClientSettingsGui")
                && screen().children().stream().filter(EditBox.class::isInstance).count() == 3;
    }

    private Checkbox checkbox() {
        return screen().children().stream().filter(Checkbox.class::isInstance).map(Checkbox.class::cast)
                .findFirst().orElseThrow();
    }

    private AbstractWidget control(String key) {
        String title = Component.translatable(key).getString();
        return screen().children().stream().filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                .filter(w -> w.visible && w.active && w.getMessage().getString().equals(title))
                .findFirst().orElseThrow(() -> new IllegalStateException("No " + title + " control"));
    }

    private void settings() { click(control("screen.observable.client_settings")); }
    private void toggleSample() { click(control("text.observable.sampler")); }

    private void click(AbstractWidget widget) {
        HostedInput.click(screen(), version, widget.getX() + 7, widget.getY() + widget.getHeight() / 2);
    }

    private boolean sample() {
        try {
            return (boolean) screen().getClass().getMethod("getSample").invoke(screen());
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read sampler", error);
        }
    }

    private boolean normal() {
        try {
            var type = Class.forName("observable.client.ClientSettings");
            return (boolean) type.getMethod("getNormalized").invoke(type.getField("INSTANCE").get(null));
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read normalization", error);
        }
    }
}
