package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

/** The library exports constructors for consumers. Its own Mod Menu entry has no screen factory. */
final class ShatterSettings {
    private static final String ROOT = "it.hurts.shatterbyte.shatterlib.";
    private final String version;
    private final Supplier<Screen> active;
    private final Consumer<Screen> show;
    private Screen parent, editor;

    ShatterSettings(String version, Supplier<Screen> active, Consumer<Screen> show) {
        this.version = version;
        this.active = active;
        this.show = show;
    }

    void schedule(HostedSteps steps, Consumer<String> capture) {
        steps.add("shatter-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, () -> active.get() == parent, () -> {}, 5);
        steps.add("shatter-settings", () -> open(false), this::loaded, () -> capture.accept("shatter-settings"), 10);
        steps.add("shatter-search", () -> {
            AbstractWidget field = (AbstractWidget) WorkshopFixture.member(editor, "searchWidget");
            HostedInput.click(editor, version, field.getX() + 6, field.getY() + field.getHeight() / 2);
            CreativeInput.type(editor, "it", false);
            CreativeInput.tap(editor, InputConstants.KEY_E, false);
            CreativeInput.type(editor, "em", false);
        }, () -> active.get() == editor && query().equals("item") && matches().size() >= 2 && index() == 0,
                () -> capture.accept("shatter-search"), 10);
        steps.add("shatter-next", () -> CreativeInput.tap(editor, InputConstants.KEY_RETURN, false),
                () -> active.get() == editor && index() == 1, () -> {}, 5);
        steps.add("shatter-clear", this::escape, () -> active.get() == editor && query().isEmpty() && matches().isEmpty() && searchFocused(),
                () -> {}, 5);
        steps.add("shatter-blur", this::escape, () -> active.get() == editor && !searchFocused(), () -> {}, 5);
        steps.add("shatter-back", this::escape, () -> active.get() == parent, () -> {}, 5);
        steps.add("shatter-sidebar", () -> open(true), this::loaded, () -> capture.accept("shatter-sidebar"), 10);
        steps.add("shatter-return", this::escape, () -> active.get() == parent, () -> {}, 5);
        steps.add("shatter-world", this::escape, () -> active.get() == null, () -> {}, 5);
    }

    private boolean loaded() {
        return editor == active.get() && !editor.children().isEmpty()
                && editor.children().stream().anyMatch(w -> w.getClass().getSimpleName().equals("TextAreaWidget"));
    }

    private void escape() { CreativeInput.tap(active.get(), InputConstants.KEY_ESCAPE, false); }
    private boolean searchFocused() {
        return ((AbstractWidget) WorkshopFixture.member(editor, "searchWidget")).isFocused();
    }
    private String query() { return (String) WorkshopFixture.member(editor, "searchQuery"); }
    private int index() { return (int) WorkshopFixture.member(editor, "currentSearchMatchIndex"); }
    private List<?> matches() { return (List<?>) WorkshopFixture.member(editor, "searchMatches"); }

    private void open(boolean sidebar) {
        try {
            var config = Class.forName(ROOT + "module.config.ShatterConfig");
            var manager = Class.forName(ROOT + "module.config.ConfigManager");
            var sample = Class.forName(ROOT + "ShatterLibClient").getField("CONFIG").get(null);
            // A development client registers the sample on startup. A production client needs a consumer.
            var configs = (List<?>) manager.getMethod("getConfigsForMod", String.class).invoke(null, "shatterlib");
            if (!configs.contains(sample))
                manager.getMethod("register", String.class, config).invoke(null, "shatterlib", sample);
            var type = Class.forName(ROOT + "client.config." + (sidebar ? "MultipleConfigScreen" : "ConfigScreen"));
            editor = (Screen) type.getConstructor(sidebar ? String.class : config, Screen.class)
                    .newInstance(sidebar ? "shatterlib" : sample, parent);
            show.accept(editor);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot open ShatterLib's sample config", error);
        }
    }
}
