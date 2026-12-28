package org.siu.fixture;

import static org.siu.fixture.ConfiguredMenu.field;
import static org.siu.fixture.WorkshopFixture.read;

import com.mojang.blaze3d.platform.InputConstants;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.packs.PackSelectionScreen;
import net.minecraft.client.gui.screens.packs.TransferableSelectionList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;

/** Open library editors through their real loader factories and inspect the live settings. */
public final class LibraryEditors {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final boolean fabric;
    private final Supplier<?> active;
    private final Consumer<Screen> show;
    private Screen parent, list;
    private Object settings, option;
    private boolean original;
    private List<String> selected;
    private String townsEnabled, townsRarity;

    public LibraryEditors(String version, boolean fabric, Supplier<?> active, Consumer<Screen> show) {
        this.version = version;
        this.fabric = fabric;
        this.active = active;
        this.show = show;
    }

    /** Require magenta flight particles away from the origin. Their precise positions vary by frame. */
    public static boolean streamVisible(java.nio.file.Path path) {
        try {
            var frame = javax.imageio.ImageIO.read(path.toFile());
            int width = frame.getWidth(), height = frame.getHeight();
            int first = width, last = -1, count = 0;
            for (int y = height / 8; y < height / 2; y++) {
                for (int x = width / 10; x < width * 9 / 10; x++) {
                    int rgb = frame.getRGB(x, y);
                    int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
                    if (r <= g + 20 || b <= g + 20 || b < 150) continue;
                    first = Math.min(first, x);
                    last = Math.max(last, x);
                    count++;
                }
            }
            return count >= 24 && last - first >= width / 8;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read the stream capture", failure);
        }
    }

    private void stream() {
        // Aim a bright stream across the field of view, away from the hotbar and crosshair.
        var look = mc.player.getLookAngle();
        var right = look.cross(new Vec3(0, 1, 0)).normalize();
        var center = mc.player.getEyePosition().add(look.scale(3)).add(0, 0.45, 0);
        var from = center.add(right.scale(-2));
        var to = center.add(right.scale(2));
        try {
            var streams = Class.forName("com.klikli_dev.magicparticleslib.premade.particle.essentiastream.EssentiaStreams");
            // The speed is in blocks per second. Keep the tail anchored and use the same
            // initial direction and seed on OpenGL and Vulkan so the ribbon crosses the sky.
            var options = Class.forName("com.klikli_dev.magicparticleslib.premade.particle.essentiastream.EssentiaStreamParticleOptions");
            var builder = options.getMethod("builder", int.class).invoke(null, 0xff22ee);
            var type = builder.getClass();
            type.getMethod("from", Vec3.class).invoke(builder, from);
            type.getMethod("to", Vec3.class).invoke(builder, to);
            type.getMethod("launchDirection", Vec3.class).invoke(builder, right);
            type.getMethod("seed", int.class).invoke(builder, 47);
            type.getMethod("anchorTail", boolean.class).invoke(builder, true);
            type.getMethod("length", int.class).invoke(builder, 40);
            type.getMethod("speed", float.class).invoke(builder, 4.0f);
            streams.getMethod("spawn", net.minecraft.client.multiplayer.ClientLevel.class, options)
                    .invoke(null, mc.level, type.getMethod("build").invoke(builder));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot display the publisher's essentia stream", failure);
        }
    }

    public void schedule(HostedSteps steps, Consumer<String> capture) {
        if (!fabric && (version.equals("26.1.2") || version.equals("26.3"))) {
            steps.add("editor-stream", this::stream, () -> active.get() == null,
                    () -> capture.accept("editor-stream"), 17);
        }
        steps.add("editor-parent", () -> {
            parent = new PauseScreen(true);
            show.accept(parent);
        }, this::atParent, () -> {
            townsEnabled = towns("structure_enable_or_disable_new");
            townsRarity = towns("structure_rarity_new");
        }, 5);
        if (!version.equals("1.20.1")) {
            cloth(steps, capture, "editor-cristel", "cristellib");
            cloth(steps, capture, "editor-towns", "t_and_t");
        }
        if (!version.equals("1.21.11")) jupiter(steps, capture);
        if (!fabric && version.startsWith("26.")) {
            steps.add("editor-particles", () -> {
                // NeoForge ignores the empty spec but the publisher still exposes its factory.
                try {
                    var spec = Class.forName("com.klikli_dev.magicparticleslib.Config").getField("SPEC").get(null);
                    if (!(boolean) spec.getClass().getMethod("isEmpty").invoke(spec))
                        throw new IllegalStateException("Magic Particles now has editable settings");
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot inspect the particle config", failure);
                }
                show.accept(BuildingSettings.factory(version, false, "magicparticleslib", parent));
            }, () -> active.get() instanceof Screen screen
                    && screen.getClass().getName().equals("net.neoforged.neoforge.client.gui.ConfigurationScreen")
                    && !screen.children().isEmpty(), () -> capture.accept("editor-particles"), 9);
            steps.add("editor-particles-close", this::escape, this::atParent, () -> {}, 6);
        }
        new LibraryControls(version, fabric, () -> show.accept(parent))
                .schedule(steps, version, active, show, this::atParent, capture);
        steps.add("editor-packs", () -> {
            LibraryControls.verifyOwners(version, fabric);
            if (!version.equals("1.20.1")) verifyPackDefaults();
            var repo = mc.getResourcePackRepository();
            selected = List.copyOf(repo.getSelectedIds());
            show.accept(new PackSelectionScreen(repo, ignored -> show.accept(parent),
                    mc.getResourcePackDirectory(), Component.translatable("resourcePack.title")));
        }, this::vanillaVisible, () -> capture.accept("editor-packs"), 10);
        if (version.startsWith("26.")) {
            steps.add("editor-refresh", () -> {
                try {
                    var hook = Class.forName("it.crystalnest.cobweb.api.pack.presentation.EditorPackPresentations$Screen");
                    hook.getMethod("refreshPackPresentation").invoke(hook.cast(active.get()));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot refresh Cobweb pack rows", failure);
                }
            }, this::vanillaVisible, () -> capture.accept("editor-refresh"), 6);
        }
        steps.add("editor-packs-close", this::escape, () -> atParent()
                && selected.equals(List.copyOf(mc.getResourcePackRepository().getSelectedIds())), () -> {}, 8);
        steps.add("editor-exit", this::escape, () -> active.get() == null, () -> {
            if (!townsEnabled.equals(towns("structure_enable_or_disable_new"))
                    || !townsRarity.equals(towns("structure_rarity_new")))
                throw new IllegalStateException("Cancel changed the Towns and Towers configuration");
        }, 6);
    }

    private String towns(String name) {
        var root = mc.gameDirectory.toPath().resolve("config/towns_and_towers");
        try (var files = Files.list(root)) {
            var path = files.filter(p -> p.getFileName().toString().startsWith(name + ".")).findFirst().orElseThrow();
            String contents = Files.readString(path);
            // Both templates use towns_and_towers for the directory. Cristel writes
            // the structure set paths ("towns", "towers") inside their JSON5 files.
            if (!contents.contains("Towns and Towers") || !contents.contains("towns") || !contents.contains("towers"))
                throw new IllegalStateException("Missing towns or towers group in " + path);
            return contents;
        } catch (IOException failure) {
            throw new IllegalStateException("Cannot read Cristel Lib's generated town settings", failure);
        }
    }

    private void cloth(HostedSteps steps, Consumer<String> capture, String label, String mod) {
        steps.add(label, () -> show.accept(BuildingSettings.factory(version, fabric, mod, parent)),
                () -> DiscoveryTabs.settingsOpen(active.get(), true), () -> capture.accept(label), 12);
        steps.add(label + "-close", () -> DiscoveryTabs.dismissSettings(active.get(), true, version),
                this::atParent, () -> {}, 6);
    }

    private static void verifyPackDefaults() {
        String base = "de.cristelknight.cristellib.";
        try {
            var config = Class.forName(base + "builtinpacks.BuiltInPackConfig");
            Object options = Class.forName(base + "config.simple.ConfigRegistry").getMethod("get", Class.class)
                    .invoke(null, config);
            if ((boolean) config.getMethod("hideAllPacksInScreen").invoke(options))
                throw new IllegalStateException("Unexpected hidden-pack override in a fresh world");
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect Cristel's active pack filter", failure);
        }
    }

    private boolean vanillaVisible() {
        if (!(active.get() instanceof PackSelectionScreen packs) || !selected.contains("vanilla")) return false;
        var shown = (TransferableSelectionList) field(packs, "selectedPackList");
        List<?> entries = shown.children();
        return entries.stream().anyMatch(row -> row instanceof TransferableSelectionList.PackEntry pack
                && pack.getPackId().equals("vanilla"));
    }

    private void jupiter(HostedSteps steps, Consumer<String> capture) {
        steps.add("editor-list", () -> {
            list = BuildingSettings.factory(version, fabric, "jupiter", parent);
            show.accept(list);
        }, () -> active.get() == list && row() >= 0, () -> capture.accept("editor-list"), 10);
        steps.add("editor-filter", this::filter, () -> active.get() == list && row() >= 0
                && search().getValue().equals("jupiter.json"), () -> {}, 6);
        steps.add("editor-jupiter", this::selectJupiter, () -> active.get() == list
                && local().active && !remote().active && selectedJupiter(),
                () -> capture.accept("editor-jupiter"), 6);
        steps.add("editor-local", () -> click(local()), () -> active.get() instanceof Screen selected
                && selected.getClass().getSimpleName().equals("SingleConfigScreen")
                && field(selected, "container") == settings, () -> {
            option = field(field(settings, "general"), "loadClothConfigs");
            original = value();
            capture.accept("editor-local");
        }, 10);
        steps.add("editor-changed", this::toggle, () -> value() != original, () -> capture.accept("editor-changed"), 8);
        steps.add("editor-restore", this::toggle, () -> value() == original, () -> {}, 6);
        steps.add("editor-back", this::escape, () -> active.get() == list && value() == original, () -> {}, 6);
        steps.add("editor-list-close", this::escape, () -> atParent() && value() == original, () -> {}, 6);
    }

    private void filter() {
        var input = search();
        CreativeInput.clickSearch(list, version, input, false);
        try { CreativeInput.replace(list, input, "jupiter.json", CreativeInput.classic(version)); }
        catch (ReflectiveOperationException failure) { throw new IllegalStateException("Cannot filter Jupiter", failure); }
    }

    private EditBox search() {
        return list.children().stream().filter(EditBox.class::isInstance).map(EditBox.class::cast).findFirst().orElseThrow();
    }

    private AbstractSelectionList<?> widget() { return (AbstractSelectionList<?>) field(list, "widget"); }
    private AbstractWidget local() { return (AbstractWidget) field(list, "editLocalButton"); }
    private AbstractWidget remote() { return (AbstractWidget) field(list, "editRemoteButton"); }
    private boolean value() { return (boolean) read(option, "getValue"); }

    private int row() {
        List<?> rows = widget().children();
        for (int i = 0; i < rows.size(); i++) {
            if (field(rows.get(i), "handler").getClass().getSimpleName().equals("JupiterSettings")) return i;
        }
        return -1;
    }

    private boolean selectedJupiter() {
        Object selected = widget().getSelected();
        return selected != null && field(selected, "handler") == settings;
    }

    private void selectJupiter() {
        var widget = widget();
        int index = row();
        List<?> rows = widget.children();
        settings = field(rows.get(index), "handler");
        try {
            var top = AbstractSelectionList.class.getDeclaredMethod("getRowTop", int.class);
            top.setAccessible(true);
            HostedInput.click(list, version, widget.getRowLeft() + widget.getRowWidth() / 2.,
                    (int) top.invoke(widget, index) + 7);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot locate Jupiter's settings row", failure);
        }
    }

    private void toggle() {
        for (Object entry : (List<?>) field(active.get(), "configWidgets")) {
            if (field(entry, "config") == option) {
                click((AbstractWidget) field(entry, "button"));
                return;
            }
        }
        throw new IllegalStateException("Missing Jupiter Cloth setting");
    }

    private void click(AbstractWidget button) {
        if (!button.active || !button.visible) throw new IllegalStateException("Inactive " + button.getMessage());
        HostedInput.click((Screen) active.get(), version, button.getX() + button.getWidth() / 2.,
                button.getY() + button.getHeight() / 2.);
    }

    private boolean atParent() { return active.get() == parent; }
    private void escape() { CreativeInput.tap((Screen) active.get(), InputConstants.KEY_ESCAPE, CreativeInput.classic(version)); }
}
