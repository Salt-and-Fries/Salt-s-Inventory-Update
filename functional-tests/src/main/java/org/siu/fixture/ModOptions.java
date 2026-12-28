package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

/** Resolve the actual Mods list entries and keep the search field's input in its owning screen. */
public final class ModOptions {
    private static final String CREATURES = "variantsandventures";
    private static final String DROPS = "getittogetherdrops";
    private final String version;
    private final boolean fabric;
    private final Supplier<?> current;
    private final Consumer<Screen> show;
    private Screen parent;
    private Screen editor;

    public ModOptions(String version, boolean fabric, Supplier<?> current, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.current = current;
        this.show = show;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture, Consumer<String> world) {
        steps.add("options-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, this::atParent, () -> {}, 6);
        steps.add("options-mobs", () -> open(CREATURES), this::inEditor, () -> {
            if (!search().getValue().isEmpty()) throw new IllegalStateException("Unexpected initial search");
            capture.accept("options-mobs");
        }, 10);
        steps.add("options-search", () -> {
            CreativeInput.clickSearch(editor, version, search(), false);
            boolean classic = CreativeInput.classic(version);
            CreativeInput.type(editor, "g", classic);
            CreativeInput.tap(editor, InputConstants.KEY_E, classic);
            CreativeInput.type(editor, "elid", classic);
        }, () -> inEditor() && search().isFocused() && search().getValue().equals("gelid"),
                () -> capture.accept("options-search"), 10);
        steps.add("options-clear", () -> {
            for (int i = 0; i < 5; i++) key(InputConstants.KEY_BACKSPACE);
        }, () -> inEditor() && search().getValue().isEmpty(), () -> {}, 6);
        steps.add("options-mobs-return", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 6);
        if (!fabric && version.equals("1.20.1")) {
            // This Forge release registers a server config without a config screen.
            steps.add("options-drops-absent", () -> {
                if (BuildingSettings.lookup(version, false, DROPS, parent).isPresent())
                    throw new IllegalStateException("Unexpected Forge drop settings factory");
            }, this::atParent, () -> {}, 4);
        } else {
            // NeoForge and Config API Port auto-open the sole editable section during init.
            // The factory's parent screen is no longer the active editor by the time it renders.
            boolean cloth = fabric && version.startsWith("1.");
            steps.add("options-drops", () -> open(DROPS), () -> current.get() instanceof Screen view
                    && view.getClass().getName().equals(cloth ? BuildingSettings.CLOTH : BuildingSettings.SECTION)
                    && (!cloth || view == editor) && !view.children().isEmpty(), () -> capture.accept("options-drops"), 10);
            steps.add("options-drops-return", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 6);
        }
        if (version.equals("1.20.1") || (fabric && version.equals("1.21.11"))) {
            steps.add("options-tiny-absent", () -> {
                if (BuildingSettings.lookup(version, fabric, "tinymultiblocklib", parent).isPresent())
                    throw new IllegalStateException("Unexpected preview options factory");
            }, this::atParent, () -> {}, 4);
        } else {
            steps.add("options-tiny", () -> open("tinymultiblocklib"), () -> current.get() instanceof Screen view
                    && view.getClass().getName().equals(BuildingSettings.SECTION) && !view.children().isEmpty(),
                    () -> capture.accept("options-tiny"), 10);
            steps.add("options-tiny-return", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 6);
        }
        steps.add("options-reopen", () -> open(CREATURES), () -> inEditor() && search().getValue().isEmpty(),
                () -> capture.accept("options-reopen"), 8);
        steps.add("options-close", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 5);
        steps.add("options-world", () -> key(InputConstants.KEY_ESCAPE), () -> {
            var player = Minecraft.getInstance().player;
            return current.get() == null && player.containerMenu == player.inventoryMenu
                    && player.inventoryMenu.getCarried().isEmpty();
        }, () -> {}, 5);
        new TinyPreview().schedule(steps, world);
    }

    public void moonlight(HostedSteps steps, Consumer<String> capture) {
        steps.add("moon-parent", () -> show.accept(parent = new PauseScreen(true)), this::atParent,
                () -> capture.accept("moon-parent"), 8);
        if (fabric && version.startsWith("1.")) {
            for (String name : java.util.List.of("moon-echo", "moon-echo-reopen")) {
                steps.add(name, () -> open("deeperdarker"), this::inEditor, () -> capture.accept(name), 14);
                steps.add(name.endsWith("reopen") ? "moon-echo-close" : "moon-echo-return",
                        () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 8);
            }
        }
        moonFiles(steps, capture, "moonlight", "moon");
        moonFiles(steps, capture, "dummmmmmy", "moon-dummy");
        steps.add("moon-world", () -> parent.onClose(), () -> current.get() == null, () -> {}, 5);
    }

    private void moonFiles(HostedSteps steps, Consumer<String> capture, String mod, String label) {
        boolean files = !fabric || !version.equals("1.20.1") || mod.equals("dummmmmmy");
        if (files) steps.add(label + "-files", () -> open(mod), this::inEditor,
                () -> capture.accept(label + "-files"), 14);
        if (mod.equals("dummmmmmy") && !version.equals("1.20.1")) {
            steps.add(label + "-swing", () -> {
                var dummy = editor.children().stream().filter(widget -> widget.getClass().getSimpleName().equals("DummyShowcaseWidget"))
                        .map(AbstractWidget.class::cast).findFirst().orElseThrow();
                float before = (float) ConfiguredMenu.field(dummy, "swing");
                click(dummy);
                if ((float) ConfiguredMenu.field(dummy, "swing") <= before)
                    throw new IllegalStateException("Click did not reach the dummy preview");
            }, this::inEditor, () -> capture.accept(label + "-swing"), 2);
        }
        for (String name : java.util.List.of(label + "-settings", label + "-reopen")) {
            steps.add(name, () -> {
                if (files) click(moonFile(mod));
                else open(mod);
            }, () -> files ? current.get() instanceof Screen view && view != editor && view != parent
                    && !view.children().isEmpty() : inEditor(), () -> capture.accept(name), 12);
            steps.add(label + (name.endsWith("reopen") ? "-close" : "-return"),
                    () -> moonBack(CommonComponents.GUI_CANCEL), () -> files ? inEditor() : atParent(), () -> {}, 7);
        }
        if (files) steps.add(label + "-files-return", () -> moonBack(CommonComponents.GUI_BACK), this::atParent, () -> {}, 8);
    }

    private void moonBack(net.minecraft.network.chat.Component label) {
        // Configured 2.2.3 closes to the world on Escape. Its footer navigates back one page.
        if (!fabric && version.equals("1.20.1")) {
            click(((Screen) current.get()).children().stream().filter(Button.class::isInstance).map(Button.class::cast)
                    .filter(button -> button.active && button.visible
                            && button.getMessage().getString().equals(label.getString())).findFirst().orElseThrow());
        } else key(InputConstants.KEY_ESCAPE);
    }

    private Button moonFile(String mod) {
        for (var child : editor.children()) {
            if (!(child instanceof net.minecraft.client.gui.components.AbstractSelectionList<?> list)) continue;
            for (Object row : list.children()) {
                if (row.getClass().getSimpleName().equals("ConfigButton")
                        && row instanceof net.minecraft.client.gui.components.events.ContainerEventHandler entry) {
                    for (var widget : entry.children()) {
                        if (widget instanceof Button button && button.active && button.visible
                                && button.getMessage().getString().equals(mod + "-client.json")) return button;
                    }
                }
                if (row.getClass().getSimpleName().equals("ConfigHolderRow")) {
                    var button = (Button) ConfiguredMenu.field(row, "button");
                    // The development runtime also registers a Test file before Common and Client.
                    var file = (net.minecraft.network.chat.Component) ConfiguredMenu.field(row, "subtitle");
                    if (button.active && button.visible && file.getString().startsWith(mod + "-client."))
                        return button;
                }
                if (row.getClass().getSimpleName().equals("FileItem")) {
                    var config = ConfiguredMenu.field(row, "config");
                    if (((Enum<?>) WorkshopFixture.read(config, "getType")).name().equals("CLIENT"))
                        return (Button) ConfiguredMenu.field(row, "modifyButton");
                }
            }
        }
        throw new IllegalStateException("No editable Moonlight file in " + editor);
    }

    public void visual(HostedSteps steps, Consumer<String> capture) {
        steps.add("visual-parent", () -> show.accept(parent = new PauseScreen(true)), this::atParent,
                () -> capture.accept("visual-parent"), 10);
        if (!version.equals("1.21.11")) {
            steps.add("visual-modern", () -> open("modernfix"), this::inEditor,
                    () -> capture.accept("visual-modern"), 12);
            steps.add("visual-help", () -> click(help()), () -> viewing("org.embeddedt.modernfix.screen.ModernFixOptionInfoScreen"),
                    () -> capture.accept("visual-help"), 10);
            steps.add("visual-back", () -> key(InputConstants.KEY_ESCAPE), this::inEditor, () -> {
                if ((boolean) WorkshopFixture.member(editor, "madeChanges"))
                    throw new IllegalStateException("Help changed a ModernFix setting");
            }, 9);
            steps.add("visual-done", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 9);
        }
        if (!fabric && !version.equals("1.20.1")) {
            boolean files = !version.equals("1.21.1");
            if (files) {
                steps.add("visual-files", () -> open("simple_weather"), this::inEditor,
                        () -> capture.accept("visual-files"), 10);
            }
            steps.add("visual-weather", () -> {
                if (files) click(controlFor("client"));
                else open("simple_weather");
            }, this::weatherPage, () -> capture.accept("visual-weather"), 12);
            for (var section : java.util.List.of("rain", "snow")) {
                steps.add("visual-" + section, () -> click(controlFor(section)),
                        () -> viewing(BuildingSettings.SECTION) && !weatherPage(),
                        () -> capture.accept("visual-" + section), 10);
                steps.add("visual-" + section + "-back", () -> key(InputConstants.KEY_ESCAPE),
                        this::weatherPage, () -> {}, 9);
            }
            steps.add("visual-return", () -> key(InputConstants.KEY_ESCAPE),
                    () -> files ? inEditor() : atParent(), () -> {}, 8);
            if (files) steps.add("visual-files-return", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 9);
        }
        steps.add("visual-world", () -> parent.onClose(), () -> current.get() == null, () -> {}, 5);
    }

    private boolean viewing(String type) {
        return current.get() instanceof Screen view && view.getClass().getName().equals(type) && !view.children().isEmpty();
    }

    private boolean weatherPage() {
        return viewing(BuildingSettings.SECTION) && controlFor("rain") != null && controlFor("snow") != null;
    }

    private AbstractWidget controlFor(String token) {
        var widgets = BuildingSettings.widgets((Screen) current.get());
        for (var label : widgets) {
            if (!label.visible || label.getY() <= 0
                    || !label.getMessage().getString().toLowerCase(java.util.Locale.ROOT).contains(token)) continue;
            if (label instanceof Button && label.active) return label;
            int center = label.getY() + label.getHeight() / 2;
            for (var widget : widgets) {
                if (widget instanceof Button && widget.active && widget.visible && widget.getX() > label.getX()
                        && center >= widget.getY() && center < widget.getY() + widget.getHeight()) return widget;
            }
        }
        return null;
    }

    private AbstractWidget help() {
        var rows = (net.minecraft.client.gui.components.AbstractSelectionList<?>) WorkshopFixture.member(editor, "optionList");
        for (Object entry : rows.children()) {
            if (entry.getClass().getSimpleName().equals("OptionEntry")
                    && WorkshopFixture.member(entry, "helpButton") instanceof AbstractWidget button
                    && button.visible && button.active && button.getY() > 20 && button.getY() + button.getHeight() < editor.height - 30)
                return button;
        }
        throw new IllegalStateException("No visible ModernFix help button");
    }

    private String enabledLabel;

    public void display(HostedSteps steps, Consumer<String> capture, boolean desktop) {
        steps.add("display-parent", () -> show.accept(parent = new PauseScreen(true)), this::atParent,
                () -> capture.accept("display-parent"), 10);
        if (fabric && desktop) {
            steps.add("display-model", () -> open("modelfix"), this::inEditor, () -> {
                if (!search().getValue().isEmpty()) throw new IllegalStateException("Previous model search leaked");
                if (version.equals("1.20.1")) checkModelFields();
                capture.accept("display-model");
            }, 12);
            steps.add("display-model-search", () -> {
                CreativeInput.clickSearch(editor, version, search(), false);
                CreativeInput.type(editor, "indent", CreativeInput.classic(version));
            }, () -> inEditor() && search().isFocused() && search().getValue().equals("indent"),
                    () -> capture.accept("display-model-search"), 10);
            steps.add("display-model-return", () -> editor.onClose(), this::atParent, () -> {}, 8);
        } else if (!version.equals("1.21.11")) {
            steps.add("display-model-registration", () -> {
                if (BuildingSettings.lookup(version, fabric, "modelfix", parent).isPresent())
                    throw new IllegalStateException("Model Fix already supplies an editor");
            }, this::atParent, () -> {}, 5);
        }
        if (!fabric) {
            steps.add("display-border", () -> open("borderlesswindow"), this::inEditor, () -> {
                enabledLabel = toggle().getMessage().getString();
                capture.accept("display-border");
            }, 12);
            steps.add("display-changed", () -> click(toggle()),
                    () -> inEditor() && !enabledLabel.equals(toggle().getMessage().getString()),
                    () -> capture.accept("display-changed"), 10);
            steps.add("display-cancel", this::cancel, this::atParent, () -> {}, 8);
            steps.add("display-reopen", () -> open("borderlesswindow"),
                    () -> inEditor() && enabledLabel.equals(toggle().getMessage().getString()),
                    () -> capture.accept("display-reopen"), 10);
            if (desktop) {
                steps.add("display-resize", this::toggleAndResize, this::changed, () -> {}, 10);
                steps.add("display-cancel-resized", this::cancel, this::atParent, () -> {}, 8);
                steps.add("display-original", () -> open("borderlesswindow"), this::unchanged, () -> {}, 10);
                steps.add("display-edit", () -> click(toggle()), this::changed, () -> {}, 8);
                steps.add("display-escape", () -> key(InputConstants.KEY_ESCAPE), this::atParent, () -> {}, 8);
                steps.add("display-recover", () -> open("borderlesswindow"), this::unchanged, () -> {}, 10);
                steps.add("display-apply", this::applyChange, this::atParent, () -> {}, 8);
                steps.add("display-persist", () -> open("borderlesswindow"), this::changed, () -> {}, 10);
                // The applied value is now the baseline. A constant reset to
                // the launch default would pass only the first resize case.
                steps.add("display-resize-inverse", this::toggleAndResize, this::unchanged, () -> {}, 10);
                steps.add("display-cancel-inverse", this::cancel, this::atParent, () -> {}, 8);
                steps.add("display-reopen-inverse", () -> open("borderlesswindow"), this::changed, () -> {}, 10);
                steps.add("display-restore", this::applyChange, this::atParent, () -> {}, 8);
                steps.add("display-restored", () -> open("borderlesswindow"), this::unchanged, () -> {}, 10);
            }
            steps.add("display-reset", this::cancel, this::atParent, () -> {}, 8);
        }
        steps.add("display-world", () -> parent.onClose(), () -> current.get() == null, () -> {}, 6);
    }

    private void checkModelFields() {
        try {
            String api = "dev.isxander.yacl3.api.";
            var config = WorkshopFixture.member(editor, "config");
            var tabs = (java.util.List<?>) Class.forName(api + "YetAnotherConfigLib").getMethod("categories").invoke(config);
            int checked = 0;
            var number = java.text.NumberFormat.getNumberInstance();
            for (var tab : tabs) {
                var groups = (java.util.List<?>) Class.forName(api + "ConfigCategory").getMethod("groups").invoke(tab);
                for (var group : groups) {
                    var fields = (java.util.List<?>) Class.forName(api + "OptionGroup").getMethod("options").invoke(group);
                    for (var field : fields) {
                        var option = Class.forName(api + "Option");
                        var controller = option.getMethod("controller").invoke(field);
                        double expected = (double) option.getMethod("pendingValue").invoke(field);
                        var display = (net.minecraft.network.chat.Component)
                                Class.forName(api + "Controller").getMethod("formatValue").invoke(controller);
                        var input = (String) Class.forName("dev.isxander.yacl3.gui.controllers.string.IStringController")
                                .getMethod("getString").invoke(controller);
                        if (number.parse(display.getString()).doubleValue() != expected || !input.equals(display.getString()))
                            throw new IllegalStateException("Rounded Model Fix field " + display.getString() + " / " + input);
                        checked++;
                    }
                }
            }
            if (checked != 5 || tabs.size() != 2) throw new IllegalStateException("Incomplete Model Fix options");
        } catch (ReflectiveOperationException | java.text.ParseException failure) {
            throw new IllegalStateException("Cannot check the Model Fix values", failure);
        }
    }

    private boolean changed() { return inEditor() && !enabledLabel.equals(toggle().getMessage().getString()); }
    private boolean unchanged() { return inEditor() && enabledLabel.equals(toggle().getMessage().getString()); }

    private void toggleAndResize() {
        click(toggle());
        int width = editor.width;
        resize(width - 8);
        resize(width);
    }

    private void resize(int width) {
        try {
            if (version.equals("1.21.11")) {
                Screen.class.getMethod("resize", int.class, int.class).invoke(editor, width, editor.height);
            } else {
                Screen.class.getMethod("resize", Minecraft.class, int.class, int.class)
                        .invoke(editor, Minecraft.getInstance(), width, editor.height);
            }
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot resize the display editor", error);
        }
    }

    private void applyChange() {
        click(toggle());
        var text = net.minecraft.network.chat.Component.translatable("borderless.config.apply").getString();
        click(BuildingSettings.widgets(editor).stream().filter(w -> w.getMessage().getString().equals(text))
                .findFirst().orElseThrow());
    }

    private AbstractWidget toggle() {
        return (AbstractWidget) WorkshopFixture.member(editor, "enabledButton");
    }

    private void cancel() {
        click(BuildingSettings.widgets(editor).stream()
                .filter(w -> w.getMessage().getString().equals(CommonComponents.GUI_CANCEL.getString()))
                .findFirst().orElseThrow());
    }

    private void click(AbstractWidget button) {
        HostedInput.click((Screen) current.get(), version, button.getX() + button.getWidth() / 2., button.getY() + button.getHeight() / 2.);
    }

    private boolean atParent() { return current.get() == parent; }

    private void open(String id) {
        editor = BuildingSettings.factory(version, fabric, id, parent);
        show.accept(editor);
    }

    private boolean inEditor() {
        return current.get() == editor && editor != parent && !editor.children().isEmpty();
    }

    private EditBox search() {
        return BuildingSettings.widgets(editor).stream()
                .filter(w -> w.getClass().getName().equals("dev.isxander.yacl3.gui.SearchFieldWidget") && w.visible)
                .map(EditBox.class::cast).findFirst().orElseThrow(() -> new IllegalStateException(
                        "No active search in " + editor.getClass().getName()));
    }

    private void key(int code) {
        CreativeInput.tap((Screen) current.get(), code, CreativeInput.classic(version));
    }
}
