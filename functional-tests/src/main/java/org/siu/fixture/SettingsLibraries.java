package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;

/** Exercise settings with the real screens, registry entries, and chat feedback in the running client. */
public final class SettingsLibraries {
    private static final String RESOURCEFUL = "com.teamresourceful.resourcefulconfig.";
    private static final String EXO = "fr.tathan.exoconfig.";
    private final String version;
    private final boolean fabric;
    private final boolean desktop;
    private final Supplier<?> active;
    private final Consumer<Screen> show;
    private Screen parent, picker;
    private Object hud, previous;
    private String filename;

    public SettingsLibraries(String version, boolean fabric, boolean desktop, Supplier<?> active, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.desktop = desktop;
        this.active = active;
        this.show = show;
    }

    public void schedule(KeyBindings.Steps steps, Consumer<String> capture) {
        boolean legacy = version.equals("1.20.1");
        boolean dataOnly = fabric && version.equals("1.21.1");
        steps.add("settings-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, () -> active.get() == parent, () -> {}, 5);
        // These pinned originals return before the first registration. Assert the failed
        // state on that client only. The desktop must have both the action and chat feedback.
        boolean upstreamBlocked = !desktop && (legacy || fabric && version.startsWith("26."));
        boolean expected = !dataOnly && !upstreamBlocked;
        steps.add("settings-cupboard", () -> reloadCupboard(expected), () -> active.get() == parent
                && expected == HudEvidence.received(hud, previous, text -> text.getString().contains(filename)),
                () -> System.out.println("Cupboard file action and reload feedback=" + expected
                        + ", data-only=" + dataOnly + ", original guard blocked=" + upstreamBlocked), 5);
        steps.add("settings-resourceful", () -> show.accept(resourceful(legacy)),
                () -> is(RESOURCEFUL + "client." + (legacy ? "ConfigScreen" : "ConfigsScreen"))
                        && !screen().children().isEmpty(), () -> capture.accept("settings-resourceful"), 9);
        steps.add("settings-resourceful-return", this::escape, () -> active.get() == parent, () -> {}, 6);
        if (dataOnly) {
            steps.add("settings-exo-data", () -> {
                if (exoData() == null || BuildingSettings.lookup(version, true, "exoconfig", parent).isPresent())
                    throw new IllegalStateException("Expected ExoConfig data without a Mod Menu entry");
            }, () -> active.get() == parent, () -> {}, 3);
        } else if (!legacy) {
            if (version.startsWith("26.")) {
                steps.add("settings-picker", () -> {
                    picker = BuildingSettings.factory(version, fabric, "exoconfig", parent);
                    show.accept(picker);
                }, () -> is(EXO + "client.screen.MultiplesConfigScreen") && exoButton() != null,
                        () -> capture.accept("settings-picker"), 9);
            }
            steps.add("settings-exo", () -> {
                if (picker == null) show.accept(BuildingSettings.factory(version, fabric, "exoconfig", parent));
                else {
                    var button = exoButton();
                    HostedInput.click(picker, version, button.getX() + button.getWidth() / 2, button.getY() + 8);
                }
            }, () -> is(EXO + "client.screen.ConfigScreen") && field(screen(), "configInstance") == exoData()
                    && !screen().children().isEmpty(), () -> capture.accept("settings-exo"), 10);
            steps.add("settings-exo-return", this::escape, () -> active.get() == (picker == null ? parent : picker),
                    () -> {}, 6);
        }
        steps.add("settings-exit", this::escape, () -> active.get() == null, () -> {}, 6);
        if (!version.equals("1.21.11")) new AdvancementLinks(version, active).schedule(steps, capture);
    }

    private void reloadCupboard(boolean expected) {
        try {
            var config = Class.forName("com.cupboard.Cupboard").getField("config").get(null);
            var type = config.getClass();
            var path = (Path) field(config, "configPath");
            filename = path.getFileName().toString();
            if (!Files.isRegularFile(path) || !filename.contains("cupboard")
                    || type.getMethod("getCommonConfig").invoke(config) == null)
                throw new IllegalStateException("Missing active Cupboard file " + filename);
            // Never run an external editor. On Fabric the OS launch occurs on showing the dummy
            // screen. On the other loaders the factory itself launches it, so never invoke it.
            var ready = type.getDeclaredField("initializedALl");
            ready.setAccessible(true);
            if (ready.getBoolean(null) != expected)
                throw new IllegalStateException("Unexpected Cupboard initialization state " + ready.getBoolean(null));
            if (fabric) {
                var entry = BuildingSettings.lookup(version, true, "cupboard", parent);
                if (entry.isPresent() != expected
                        || expected && (!entry.get().getClass().getName().equals("com.cupboard.compat.DummyConfigScreen")
                        || field(entry.get(), "config") != config))
                    throw new IllegalStateException("Unexpected Cupboard entry " + entry);
            } else if (BuildingSettings.registration(version, "cupboard").isPresent() != expected) {
                throw new IllegalStateException("Expected Cupboard file action=" + expected);
            }
            hud = HudEvidence.hud(Minecraft.getInstance(), version);
            previous = HudEvidence.latest(hud);
            type.getMethod("load").invoke(config);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot reload Cupboard", error);
        }
    }

    private Screen resourceful(boolean legacy) {
        try {
            var state = Class.forName("com.teamresourceful.resourcefullib.client.screens.state.ScreenStateManager");
            var key = Class.forName("net.minecraft.resources."
                    + (CreativeInput.classic(version) ? "ResourceLocation" : "Identifier"));
            var id = legacy ? key.getConstructor(String.class, String.class).newInstance("resourcefulconfig", "configs")
                    : key.getMethod("fromNamespaceAndPath", String.class, String.class)
                            .invoke(null, "resourcefulconfig", "configs");
            // Exercise Resourceful Lib's first-open path with no retained state or mock screen.
            Supplier<Screen> factory = () -> legacy ? tempadConfig()
                    : BuildingSettings.factory(version, fabric, "resourcefulconfig", parent);
            return (Screen) state.getMethod("getScreen", key, Supplier.class).invoke(null, id, factory);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot open Resourceful Config", error);
        }
    }

    private Screen tempadConfig() {
        try {
            var registry = Class.forName("me.codexadrian.tempad.common.Tempad").getField("CONFIGURATOR").get(null);
            var client = Class.forName("me.codexadrian.tempad.client.config.TempadClientConfig");
            var config = registry.getClass().getMethod("getConfig", Class.class).invoke(registry, client);
            var type = Class.forName(RESOURCEFUL + "client.ConfigScreen");
            var data = Class.forName(RESOURCEFUL + "common.config.ResourcefulConfig");
            return (Screen) type.getConstructor(Screen.class, type, data).newInstance(parent, null, config);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot open the TemPad client settings", error);
        }
    }

    private Object exoData() {
        try {
            return Class.forName(EXO + "ExoConfig").getField("EXO_CONFIG").get(null);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing ExoConfig settings", error);
        }
    }

    private AbstractWidget exoButton() {
        return BuildingSettings.widgets(picker).stream()
                .filter(w -> w.active && w.visible && w.getY() > 0 && w.getClass().getSimpleName().equals("ConfigButton")
                        && field(w, "configInstance") == exoData()).findFirst().orElse(null);
    }

    private static Object field(Object owner, String name) {
        try {
            var field = owner.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(owner);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect " + name + " in " + owner.getClass(), error);
        }
    }

    private boolean is(String type) { return active.get() != null && active.get().getClass().getName().equals(type); }
    private Screen screen() { return (Screen) active.get(); }
    private void escape() { CreativeInput.tap(screen(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version)); }
}
