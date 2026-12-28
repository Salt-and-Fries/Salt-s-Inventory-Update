package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Controlling replaces the keybinding screen. Drive its actual buttons, edit box and list rows. */
public record KeyBindings(String version, Supplier<Object> active, Consumer<Screen> show,
                          Consumer<String> capture, HostedSteps steps) {
    public void schedule(Map<String, ?> mods, KeyMapping movement, Supplier<Screen> settings,
                         Supplier<Object> shortcut) {
        var options = Minecraft.getInstance().options;
        var jump = options.keyJump;
        boolean desktop = movement != null;
        steps.add("bind-default", () -> show.accept(controls(options)), this::inControls, () -> {
            if (!configured(jump)) throw new IllegalStateException("Jump " + jump.saveString()
                    + ", configured default " + jump.getDefaultKey());
            if ((find(screen(), "Window Movement: Hold") != null) != desktop)
                throw new IllegalStateException("Unexpected movement selector");
            capture.accept("bind-controls");
        }, 8);
        if (desktop) {
            frame("bind-toggle", () -> click(button("Window Movement: Hold")),
                    () -> inControls() && find(screen(), "Window Movement: Toggle") != null);
            steps.add("bind-hold", () -> click(button("Window Movement: Toggle")),
                    () -> inControls() && find(screen(), "Window Movement: Hold") != null, () -> {}, 4);
        }
        frame("bind-list", () -> click(button(Component.translatable("controls.keybinds").getString())),
                () -> inKeys() && entry(jump) != null && entry(options.keyInventory) != null
                        && (!desktop || entry(movement) != null));
        if (mods.containsKey("keybindspurger")) {
            frame("bind-purge", () -> click(categoryButton(jump, "purgeButton")),
                    () -> inKeys() && jump.isUnbound() && options.keyUp.isUnbound() && options.keyInventory.isDefault());
            frame("bind-restore", () -> click(categoryButton(jump, "resetButton")),
                    () -> inKeys() && configured(jump) && options.keyUp.isDefault() && options.keyInventory.isDefault());
        }
        frame("bind-search", () -> search("jump"), () -> filtered(jump) && entry(options.keyUp) == null);
        steps.add("bind-change", () -> rebind(jump, InputConstants.KEY_W),
                () -> inKeys() && !jump.isDefault() && jump.saveString().equals(options.keyUp.saveString()),
                () -> {}, 5);
        steps.add("bind-all", () -> search(""), () -> inKeys() && entry(options.keyUp) != null, () -> {}, 4);
        frame("bind-conflicts", () -> click(button(Component.translatable("options.showConflicts").getString())),
                () -> inKeys() && entry(jump) != null && entry(options.keyUp) != null && entry(options.keyInventory) == null);
        steps.add("bind-refilter", () -> {
            click(button(Component.translatable("options.showAll").getString()));
            search("jump");
        }, () -> filtered(jump), () -> {}, 5);
        steps.add("bind-clear", () -> rebind(jump, InputConstants.KEY_ESCAPE),
                () -> inKeys() && jump.isUnbound(), () -> {}, 5);
        frame("bind-unbound", () -> click(button(Component.translatable("options.showNone").getString())),
                () -> filtered(jump) && jump.isUnbound());
        steps.add("bind-show-all", () -> click(button(Component.translatable("options.showAll").getString())),
                () -> filtered(jump), () -> {}, 4);
        frame("bind-reset", () -> click(rowButton(jump, "getBtnResetKeyBinding")),
                () -> filtered(jump) && configured(jump));
        if (mods.containsKey("mcjtylib")) {
            var manual = java.util.Arrays.stream(options.keyMappings)
                    .filter(key -> key.getName().equals("key.openManual")).findFirst().orElseThrow();
            frame("bind-manual", () -> search("open manual"), () -> filtered(manual) && manual.isDefault());
            frame("bind-manual-changed", () -> rebind(manual, InputConstants.KEY_K),
                    () -> filtered(manual) && manual.saveString().equals("key.keyboard.k") && !manual.isDefault());
            frame("bind-manual-reset", () -> click(rowButton(manual, "getBtnResetKeyBinding")),
                    () -> filtered(manual) && manual.isDefault() && options.keyInventory.isDefault());
        }
        if (mods.containsKey("rebind_narrator")) narrator(options, desktop);
        frame("bind-return", this::done, this::inControls);
        if (mods.containsKey("rebind_narrator")) {
            steps.add("bind-narrator-restore", () -> {}, this::inControls, () -> savedNarrator("b"), 4);
        }
        steps.add("bind-close", this::done, () -> active.get() == null && configured(jump), () -> {}, 5);

        if (desktop) {
            steps.add("bind-config", () -> show.accept(settings.get()), this::inConfig, () -> {}, 5);
            steps.add("bind-config-open", () -> click((AbstractWidget) shortcut.get()), this::inKeys, () -> {}, 5);
            frame("bind-shortcut", () -> search("movement control"),
                    () -> filtered(movement) && entry(jump) == null && movement.isDefault());
            steps.add("bind-config-return", this::done, this::inConfig, () -> {}, 4);
            steps.add("bind-config-close", () -> screen().onClose(), () -> active.get() == null, () -> {}, 5);
        }
    }

    private void narrator(Options options, boolean desktop) {
        var mapping = java.util.Arrays.stream(options.keyMappings)
                .filter(key -> key.getName().equals("options.narrator")).findFirst().orElseThrow();
        frame("bind-narrator", () -> search("narrator"), () -> filtered(mapping) && mapping.isDefault()
                && narratorPredicate(InputConstants.KEY_B, InputConstants.KEY_K));
        frame("bind-narrator-changed", () -> rebind(mapping, InputConstants.KEY_K), () -> filtered(mapping)
                && !mapping.isDefault() && narratorPredicate(InputConstants.KEY_K, InputConstants.KEY_B));
        steps.add("bind-narrator-save", this::done, this::inControls, () -> {
            savedNarrator("k");
            if ((find(screen(), "Window Movement: Hold") != null) != desktop)
                throw new IllegalStateException("Wrong controls after saving Narrator");
        }, 6);
        steps.add("bind-narrator-keys", () -> click(button(Component.translatable("controls.keybinds").getString())),
                this::inKeys, () -> {}, 6);
        steps.add("bind-narrator-filter", () -> search("narrator"), () -> filtered(mapping)
                && narratorPredicate(InputConstants.KEY_K, InputConstants.KEY_B), () -> {}, 6);
        frame("bind-narrator-reset", () -> click(rowButton(mapping, "getBtnResetKeyBinding")),
                () -> filtered(mapping) && mapping.isDefault()
                        && narratorPredicate(InputConstants.KEY_B, InputConstants.KEY_K));
    }

    // Observe the same predicate used by the mod's KeyboardHandler mixin, including
    // the real Ctrl modifier. This does not require a text-to-speech device.
    private static boolean narratorPredicate(int current, int prior) {
        String pkg = "agency.highlysuspect.rebindnarrator.craftless.";
        try {
            Object predicate = Class.forName(pkg + "RebindNarratorBase").getMethod("getImpl").invoke(null);
            var type = Class.forName(pkg + "NarratorKeyPredicate");
            var matches = type.getMethod("isCorrectKey", int.class);
            if (!(boolean) matches.invoke(predicate, current) || (boolean) matches.invoke(predicate, prior)) return false;
            if (current != InputConstants.KEY_B) return true;
            var pressed = type.getMethod("correctModifiersPressed");
            if ((boolean) pressed.invoke(predicate)) return false;
            try {
                HostedInput.hold(InputConstants.KEY_LCONTROL, true);
                return (boolean) pressed.invoke(predicate);
            } finally {
                HostedInput.hold(InputConstants.KEY_LCONTROL, false);
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect the publisher's Narrator binding", failure);
        }
    }

    private static void savedNarrator(String key) {
        var options = Minecraft.getInstance().gameDirectory.toPath().resolve("options.txt");
        try {
            String saved = Files.readAllLines(options).stream().filter(s -> s.startsWith("key_options.narrator:"))
                    .findFirst().orElseThrow(() -> new IllegalStateException("Narrator missing from options.txt"));
            if (!saved.split(":")[1].equals("key.keyboard." + key))
                throw new IllegalStateException("Unexpected saved Narrator binding " + saved);
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read saved Narrator key", failure);
        }
    }

    private static boolean configured(KeyMapping mapping) {
        return mapping.isDefault() && mapping.getDefaultKey().getValue() == InputConstants.KEY_J;
    }

    public void bundle(BiConsumer<Integer, Integer> pointer) {
        var options = Minecraft.getInstance().options;
        openBundleList("bind-bundle", options);
        steps.add("bind-assign", () -> rebind(bundleKey(), InputConstants.KEY_K),
                () -> inKeys() && bundleKey().saveString().equals("key.keyboard.k"), () -> {}, 6);
        steps.add("bind-bundle-done", this::done, this::inControls, () -> {}, 4);
        steps.add("bind-bundle-resume", this::done, () -> active.get() == null, () -> {}, 5);
        radial("bind-radial", "jump", "sprint");
        openBundleList("bind-edit-list", options);
        frame("bind-editor", () -> {
            var listeners = (List<?>) read(entry(bundleKey()), "getAdditionalListeners");
            if (listeners.size() != 1) throw new IllegalStateException("Missing bundle edit action");
            click((AbstractWidget) listeners.get(0));
        }, () -> named("KeyBundleModificationScreen"));
        frame("bind-reordered", () -> {
            // The publisher reads Minecraft's pointer for its radial hit test.
            int x = screen().width / 2, y = screen().height / 2 - 48;
            pointer.accept(x, y);
            HostedInput.click(screen(), version, x, y, InputConstants.MOUSE_BUTTON_RIGHT);
        }, () -> named("KeyBundleModificationScreen") && order(bundleModel(), "sprint", "jump"));
        steps.add("bind-save", () -> CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version)),
                () -> active.get() == null, KeyBindings::savedOrder, 5);
        radial("bind-radial-restored", "sprint", "jump");
    }

    private void openBundleList(String label, Options options) {
        steps.add(label + "-controls", () -> show.accept(controls(options)), this::inControls, () -> {}, 5);
        steps.add(label + "-keys", () -> click(button(Component.translatable("controls.keybinds").getString())),
                this::inKeys, () -> {}, 5);
        steps.add(label, () -> search("bundle"), () -> inKeys() && entry(bundleKey()) != null,
                () -> { if (label.equals("bind-bundle")) capture.accept(label); }, 7);
    }

    private void radial(String label, String first, String second) {
        frame(label, () -> hold(bundleKey(), true), () -> active.get() == null
                && read(overlay(), "getDisplayedMapping") == bundleKey() && order(overlay(), first, second));
        steps.add(label + "-release", () -> hold(bundleKey(), false),
                () -> active.get() == null && read(overlay(), "getDisplayedMapping") == null && !bundleKey().isDown(),
                () -> {}, 5);
    }

    public void camera(KeyMapping movement, Runnable open, BooleanSupplier visible, Runnable close) {
        var mouse = Minecraft.getInstance().mouseHandler;
        steps.add("bind-camera-open", open, () -> visible.getAsBoolean() && !mouse.isMouseGrabbed(), () -> {}, 6);
        frame("bind-camera", () -> hold(movement, true), () -> visible.getAsBoolean() && mouse.isMouseGrabbed()
                && read(overlay(), "getDisplayedMapping") == null);
        steps.add("bind-camera-release", () -> hold(movement, false),
                () -> visible.getAsBoolean() && !mouse.isMouseGrabbed(), () -> {}, 5);
        steps.add("bind-camera-close", close, () -> active.get() == null, () -> {}, 5);
    }

    public void modifiedBundle(BooleanSupplier standaloneAlt) {
        // With no bookmark even unmodified K opens the radial. Set a real default first.
        var mc = Minecraft.getInstance();
        var sprint = mc.options.keySprint;
        steps.add("bind-bookmark-open", () -> hold(bundleKey(), true), () -> active.get() == null
                && read(overlay(), "getDisplayedMapping") == bundleKey(), () -> {}, 5);
        frame("bind-bookmark", () -> HostedInput.rightClickHud(mc, version,
                mc.getWindow().getGuiScaledWidth() / 2., mc.getWindow().getGuiScaledHeight() / 2. - 48),
                () -> read(overlay(), "getDisplayedMapping") == bundleKey()
                        && (int) read(bundleModel(), "getBookmark") == 0 && order(bundleModel(), "sprint", "jump"));
        steps.add("bind-bookmark-close", () -> hold(bundleKey(), false), () -> active.get() == null
                && read(overlay(), "getDisplayedMapping") == null && !sprint.isDown(), () -> {}, 6);
        steps.add("bind-bookmark-sprint", () -> hold(bundleKey(), true), () -> active.get() == null
                && read(overlay(), "getDisplayedMapping") == null && sprint.isDown(), () -> {}, 5);
        steps.add("bind-bookmark-release", () -> hold(bundleKey(), false),
                () -> !bundleKey().isDown() && !sprint.isDown(), () -> {}, 5);
        steps.add("bind-alt", () -> alt(true), standaloneAlt, () -> {
            if (read(overlay(), "getDisplayedMapping") != null) throw new IllegalStateException("Alt alone opened a radial");
        }, 5);
        steps.add("bind-alt-radial", () -> hold(bundleKey(), true), () -> true, () -> {
            if (active.get() != null || sprint.isDown() || read(overlay(), "getDisplayedMapping") != bundleKey()
                    || !order(overlay(), "sprint", "jump")) {
                releaseChord();
                throw new IllegalStateException("Alt + K did not open the bundle in " + active.get());
            }
            capture.accept("bind-alt-radial");
        }, 6);
        steps.add("bind-alt-release", KeyBindings::releaseChord, () -> active.get() == null
                && read(overlay(), "getDisplayedMapping") == null && !bundleKey().isDown(), () -> {}, 6);
    }

    private static void releaseChord() {
        try { hold(bundleKey(), false); }
        finally { alt(false); }
    }

    private static void alt(boolean down) {
        try { HostedInput.hold(InputConstants.KEY_LALT, down); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot hold Alt", e); }
    }

    public static void press(KeyMapping key) {
        try { HostedInput.press(key); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot tap " + key.getName(), e); }
    }

    static void hold(KeyMapping key, boolean down) {
        try { HostedInput.hold(key, down); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot hold " + key.getName(), e); }
    }

    private static boolean order(Object source, String first, String second) {
        var entries = (List<?>) read(source, "getEntries");
        return entries.size() == 2 && read(entries.get(0), "key").equals("key." + first)
                && read(entries.get(1), "key").equals("key." + second);
    }

    private static KeyMapping bundleKey() {
        try {
            var type = Class.forName("com.matyrobbrt.keybindbundles.KeyBindBundleManager");
            var keys = (List<?>) type.getMethod("getKeys").invoke(null);
            if (keys.size() != 1) throw new IllegalStateException("Expected one bundle " + keys);
            return (KeyMapping) keys.get(0);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing bundle keys", e); }
    }

    private static Object bundleModel() {
        var key = bundleKey();
        try { return key.getClass().getField("bind").get(key); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing Motion bundle", e); }
    }

    private static Object overlay() {
        try {
            var type = Class.forName("com.matyrobbrt.keybindbundles.render.KeybindSelectionOverlay");
            return type.getField("INSTANCE").get(null);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Missing bundle overlay", e); }
    }

    private static void savedOrder() {
        var file = Minecraft.getInstance().gameDirectory.toPath().resolve("keybind_bundles.json");
        try {
            var bundles = com.google.gson.JsonParser.parseString(Files.readString(file)).getAsJsonArray();
            var entry = bundles.get(0).getAsJsonObject();
            var keys = entry.getAsJsonArray("entries");
            if (bundles.size() != 1 || !entry.get("name").getAsString().equals("Motion") || keys.size() != 2
                    || !keys.get(0).getAsJsonObject().get("key").getAsString().equals("key.sprint")
                    || !keys.get(1).getAsJsonObject().get("key").getAsString().equals("key.jump"))
                throw new IllegalStateException("Motion bundle order lost " + bundles);
        } catch (IOException e) { throw new IllegalStateException("Cannot read " + file, e); }
    }

    private void rebind(KeyMapping mapping, int key) {
        click(rowButton(mapping, "getBtnChangeKeyBinding"));
        CreativeInput.tap(screen(), key, CreativeInput.classic(version));
    }

    private Screen controls(Options options) {
        var pkg = version.equals("1.20.1") ? "controls" : "options.controls";
        try {
            return (Screen) Class.forName("net.minecraft.client.gui.screens." + pkg + ".ControlsScreen")
                    .getConstructor(Screen.class, Options.class).newInstance(null, options);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot open Controls", e); }
    }

    Screen screen() { return (Screen) active.get(); }
    private boolean inKeys() { return named("NewKeyBindsScreen"); }
    private boolean inControls() { return named("ControlsScreen"); }
    private boolean inConfig() { return named("SaltsInventoryConfigScreen"); }
    private boolean named(String type) {
        var current = screen();
        return current != null && current.getClass().getSimpleName().equals(type);
    }

    void frame(String label, Runnable start, BooleanSupplier ready) {
        steps.add(label, start, ready, () -> capture.accept(label), 7);
    }

    private boolean filtered(KeyMapping mapping) {
        return inKeys() && entry(mapping) != null && entry(Minecraft.getInstance().options.keyInventory) == null;
    }

    private void search(String query) {
        var search = screen().children().stream().filter(EditBox.class::isInstance)
                .map(EditBox.class::cast).filter(w -> w.getClass().getSimpleName().equals("AutoCompletingEditBox"))
                .findFirst().orElseThrow();
        CreativeInput.clickSearch(screen(), version, search, false);
        try { CreativeInput.replace(screen(), search, query, CreativeInput.classic(version)); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot search bindings", e); }
    }

    private void done() { click(button(CommonComponents.GUI_DONE.getString())); }

    void click(AbstractWidget button) {
        if (!button.visible || !button.active) throw new IllegalStateException("Disabled " + button.getMessage());
        HostedInput.click(screen(), version, button.getX() + button.getWidth() / 2., button.getY() + button.getHeight() / 2.);
    }

    AbstractWidget button(String caption) {
        var button = find(screen(), caption);
        if (button == null) throw new IllegalStateException("Missing button " + caption);
        return button;
    }

    private static AbstractWidget find(GuiEventListener element, String caption) {
        if (element instanceof AbstractWidget w && w.visible && w.getMessage().getString().equals(caption)) return w;
        if (element instanceof ContainerEventHandler container) {
            for (var child : container.children()) {
                var match = find(child, caption);
                if (match != null) return match;
            }
        }
        return null;
    }

    private List<?> entries() {
        return screen().children().stream().filter(w -> w.getClass().getSimpleName().equals("NewKeyBindsList"))
                .map(w -> ((AbstractSelectionList<?>) w).children()).findFirst().orElseThrow();
    }

    private Object entry(KeyMapping mapping) {
        for (var row : entries()) {
            if (row.getClass().getSimpleName().equals("KeyEntry") && read(row, "getKey") == mapping) return row;
        }
        return null;
    }

    private AbstractWidget rowButton(KeyMapping mapping, String name) {
        return (AbstractWidget) read(entry(mapping), name);
    }

    private static Object read(Object owner, String name) {
        try {
            var method = owner.getClass().getMethod(name);
            method.setAccessible(true);
            return method.invoke(owner);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot read " + name, e); }
    }

    private AbstractWidget categoryButton(KeyMapping mapping, String name) {
        Object category = null;
        var selected = entry(mapping);
        for (var row : entries()) {
            if (row.getClass().getSimpleName().equals("CategoryEntry")) category = row;
            if (row == selected && category != null) {
                try {
                    // Both 26.1.2 distributions prefix the fields they add to Controlling.
                    var field = category.getClass().getDeclaredField(
                            version.equals("26.1.2") ? "keybindsPurger$" + name : name);
                    field.setAccessible(true);
                    return (AbstractWidget) field.get(category);
                } catch (ReflectiveOperationException e) { throw new IllegalStateException("Cannot access " + name, e); }
            }
        }
        throw new IllegalStateException("Missing movement category");
    }
}
