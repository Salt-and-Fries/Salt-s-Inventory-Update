package org.siu.fixture;

import java.io.IOException;
import java.nio.file.Files;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Exercise real worldgen configuration factories and the two Tectonic preset return paths. */
public final class TerrainSettings {
    private static final String LEGACY = "dev.worldgen.tectonic.client.gui.ConfigScreen";
    private static final String APOLLIB = "dev.worldgen.apollib.client.gui.ApollibConfigScreen";
    private static final String PRESETS = "dev.worldgen.tectonic.client.gui.PresetSelectorScreen";
    private static final String CONFIG = "net.neoforged.neoforge.client.gui.ConfigurationScreen";
    private static final String SECTION = CONFIG + "$ConfigurationSectionScreen";
    private static final String CLOTH = "me.shedaniel.clothconfig2.gui.ClothConfigScreen";
    private final String version;
    private final boolean fabric;
    private final Supplier<?> active;
    private final Consumer<Screen> show;
    private Screen parent;
    private String saved;

    public TerrainSettings(String version, boolean fabric, Supplier<?> active, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.active = active;
        this.show = show;
    }

    public void schedule(HostedSteps steps, Consumer<String> capture) {
        boolean legacy = version.equals("1.20.1") || version.equals("1.21.11");
        boolean early = version.equals("1.20.1") || version.equals("1.21.1");
        steps.add("terrain-parent", () -> {
            parent = new PauseScreen(true);
            saved = config();
            show.accept(parent);
        }, this::atParent, () -> {}, 5);
        steps.add("terrain-tectonic", () -> open("tectonic"), () -> is(legacy ? LEGACY : APOLLIB)
                && button("config.tectonic.view_presets") != null, () -> capture.accept("terrain-tectonic"), 9);
        steps.add("terrain-presets", () -> click("config.tectonic.view_presets"),
                () -> is(PRESETS) && button("gui.cancel") != null, () -> {
                    if (screen().children().stream().noneMatch(child -> child instanceof AbstractSelectionList<?> list
                            && list.children().size() >= 2))
                        throw new IllegalStateException("Tectonic did not populate its preset list");
                    capture.accept("terrain-presets");
                }, 8);
        // Older releases rebuild the editor. Apollib cancels to the caller of the editor.
        steps.add("terrain-preset-cancel", () -> click("gui.cancel"), () -> legacy ? is(LEGACY) : atParent(),
                this::unchanged, 8);
        if (!legacy)
            steps.add("terrain-reopen", () -> open("tectonic"), () -> is(APOLLIB), () -> {}, 6);
        steps.add("terrain-tectonic-close", this::escape, this::atParent, this::unchanged, 6);
        settings(steps, capture, "terrain-terralith", "terralith",
                version.equals("1.20.1") ? null : "net.stardustlabs.terralith.gui.TerralithConfigScreen");
        settings(steps, capture, "terrain-underground", "underground_villages",
                fabric && version.startsWith("1.") ? CLOTH : early ? null : SECTION);
        if (fabric ? version.equals("26.1.2") || version.equals("26.3") : !version.equals("26.2"))
            settings(steps, capture, "terrain-underwater", "underwater_village", early || fabric ? null : CONFIG);
        if (version.equals("1.21.1") || version.equals("26.1.2")) regions(steps, capture);
        steps.add("terrain-return", this::escape, () -> active.get() == null
                && Minecraft.getInstance().player.inventoryMenu.getCarried().isEmpty(), this::unchanged, 6);
    }

    private void regions(HostedSteps steps, Consumer<String> capture) {
        String type = "net.regions_unexplored.client.gui.RUConfigScreen";
        steps.add("terrain-regions", () -> open("regions_unexplored"),
                () -> is(type) && regionsScroll() == 0 && button("gui.done") != null,
                () -> capture.accept("terrain-regions"), 12);
        steps.add("terrain-regions-scroll", () -> HostedInput.scroll(screen(), version, screen().width / 2.,
                        screen().height / 2., -8),
                () -> is(type) && regionsScroll() > 0 && button("gui.done") != null,
                () -> capture.accept("terrain-regions-scroll"), 10);
        steps.add("terrain-regions-close", this::escape, this::atParent, this::unchanged, 7);
        steps.add("terrain-regions-reopen", () -> open("regions_unexplored"),
                () -> is(type) && regionsScroll() == 0 && button("gui.done") != null,
                () -> capture.accept("terrain-regions-reopen"), 10);
        steps.add("terrain-regions-reopen-close", () -> click("gui.done"), this::atParent, this::unchanged, 9);
    }

    private double regionsScroll() {
        Object list = WorkshopFixture.member(screen(), "list");
        return (double) WorkshopFixture.read(list, version.equals("1.21.1") ? "getScrollAmount" : "scrollAmount");
    }

    private void settings(HostedSteps steps, Consumer<String> capture, String label, String id, String type) {
        if (type == null) {
            steps.add(label + "-absent", () -> {
                if (BuildingSettings.lookup(version, fabric, id, parent).isPresent())
                    throw new IllegalStateException("Unexpected configuration factory for " + id);
            }, this::atParent, () -> {}, 4);
            return;
        }
        steps.add(label, () -> open(id), () -> is(type), () -> capture.accept(label), 10);
        // Terralith 2.6.4 and 2.6.5 explicitly close their caller on Escape.
        if (id.equals("terralith") && (version.equals("26.2") || version.equals("26.3"))) {
            steps.add(label + "-close", this::escape, () -> active.get() == null, () -> {}, 6);
            steps.add(label + "-resume", () -> show.accept(parent), this::atParent, () -> {}, 5);
        } else {
            steps.add(label + "-close", this::escape, this::atParent, () -> {}, 6);
        }
    }

    private boolean atParent() { return active.get() == parent; }
    private Screen screen() { return (Screen) active.get(); }
    private void open(String id) { show.accept(BuildingSettings.factory(version, fabric, id, parent)); }
    private boolean is(String name) {
        return active.get() instanceof Screen view && view.getClass().getName().equals(name) && !view.children().isEmpty();
    }

    private Button button(String key) {
        String name = Component.translatable(key).getString();
        var view = screen();
        for (var widget : BuildingSettings.widgets(view))
            if (widget instanceof Button button && button.active && button.visible && button.getY() > 0
                    && button.getY() + button.getHeight() <= view.height && button.getX() >= 0
                    && button.getX() + button.getWidth() <= view.width && button.getMessage().getString().equals(name))
                return button;
        return null;
    }

    private void click(String key) {
        var button = button(key);
        if (button == null) throw new IllegalStateException("Missing control " + key);
        HostedInput.click(screen(), version, button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
    }

    private void escape() {
        CreativeInput.tap(screen(), com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE, CreativeInput.classic(version));
    }

    private static String config() {
        var file = Minecraft.getInstance().gameDirectory.toPath().resolve("config/tectonic.json");
        try { return Files.readString(file); }
        catch (IOException e) { throw new IllegalStateException("Cannot read " + file, e); }
    }

    private void unchanged() {
        if (!saved.equals(config())) throw new IllegalStateException("Cancel changed Tectonic settings");
    }
}
