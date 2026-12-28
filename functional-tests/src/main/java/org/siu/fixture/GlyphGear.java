package org.siu.fixture;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Follow the real Ars radial binding into both remote settings and read the saved modes back from the item. */
public final class GlyphGear {
    private final Minecraft mc = Minecraft.getInstance();
    private final String version;
    private final boolean desktop;
    private final List<CatalogProbe> items;

    public GlyphGear(String version, boolean desktop) {
        this.desktop = desktop;
        this.version = version;
        var remote = sample("remote", "ars_controle", "remote", "remote");
        var scroll = sample("scroll", "starbunclemania", "fluid_scroll_allow", "fluid scroll");
        items = version.equals("1.20.1") ? List.of(remote, scroll) : List.of(remote, scroll,
                sample("focus", "ars_elemancy", "cinder_focus", "focus of cinder"),
                sample("relay", "ars_controle", "portable_brazier_relay", "portable brazier relay"));
    }

    private static CatalogProbe sample(String name, String mod, String id, String query) {
        return new CatalogProbe("glyph-" + name, mod, mod + ":general", mod + ":" + id, query, false);
    }

    public List<CatalogProbe> items() { return items; }

    public void schedule(HostedSteps steps, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done,
                         Runnable open, BooleanSupplier ready, IntConsumer hover, Runnable close,
                         Supplier<Screen> current, Consumer<Screen> show, Consumer<String> capture) {
        steps.add("glyph-open", open, ready, () -> {}, 8);
        for (int i = 0; i < items.size(); i++) {
            int index = i;
            String label = items.get(i).label + "-inspect";
            steps.add(label, () -> hover.accept(index), ready, () -> {
                var stack = mc.player.inventoryMenu.getSlot(36 + index).getItem();
                if (!items.get(index).matches(stack) || stack.getCount() != 1)
                    throw new IllegalStateException("Unexpected stack at " + label);
                if (index == 0 && !version.equals("1.20.1")) checkModes("First", "Single");
                capture.accept(label);
            }, 10);
        }
        steps.add("glyph-stowed", close, () -> current.get() == null, () -> {}, 8);
        checkServer(steps, "glyph-server", server, done);
        if (version.equals("1.20.1")) return;
        var page = ArsFixture.Page.RADIAL;
        for (boolean shift : new boolean[]{false, true}) {
            String label = shift ? "glyph-last" : "glyph-multiple";
            if (shift) steps.add(label + "-sneak", () -> HostedInput.shift(true),
                    () -> mc.player.isShiftKeyDown(), () -> {}, 4);
            steps.add(label + "-open", () -> page.open(mc, BlockPos.ZERO),
                    () -> OccultGuide.displayed(mc, current.get(), page.type(version)), () -> {
                        if (shift) HostedInput.shift(false);
                    }, 11);
            // Ars rotates rendered sectors by half a turn before applying the logical index. The second is below center.
            steps.add(label, () -> {
                var wheel = current.get();
                HostedInput.moveWindow(mc, version, wheel.width / 2., wheel.height / 2. + 65);
            }, () -> Integer.valueOf(1).equals(WorkshopFixture.member(current.get(), "selectedItem")),
                    () -> capture.accept(label), 9);
            var before = new ItemStack[1];
            steps.add(label + "-apply", () -> {
                before[0] = mc.player.getMainHandItem().copy();
                var wheel = current.get();
                HostedInput.clickWindow(mc, version, wheel.width / 2., wheel.height / 2. + 65);
            }, () -> current.get() == null && !ItemStack.matches(before[0], mc.player.getMainHandItem()), () -> {}, 7);
            steps.add(label + "-reopen", open, ready, () -> {}, 8);
            steps.add(label + "-saved", () -> hover.accept(0), ready, () -> {
                checkModes(shift ? "Last" : "First", "Multiple");
                capture.accept(label + "-saved");
            }, 10);
            steps.add(label + "-close", close, () -> current.get() == null, () -> {}, 7);
            checkServer(steps, label + "-server", server, done);
        }
        var parent = new PauseScreen(true);
        steps.add("glyph-pause", () -> show.accept(parent), () -> current.get() == parent, () -> {}, 6);
        steps.add("glyph-config", () -> show.accept(BuildingSettings.lookup(version, false, "ars_controle", parent)
                .orElseThrow()), () -> buttonFor(current.get(), SECTIONS.get(0)) != null, () -> capture.accept("glyph-config"), 9);
        steps.add("glyph-labels", () -> {}, () -> current.get() != null, () -> {
            for (var section : SECTIONS) {
                var button = buttonFor(current.get(), section);
                if (button == null || desktop && !button.getMessage().getString().startsWith(section.title()))
                    throw new IllegalStateException("Missing or mislabeled Ars Controle button " + section);
            }
        }, 3);
        for (var section : SECTIONS) {
            var label = section.label();
            steps.add(label, () -> {
                var button = buttonFor(current.get(), section);
                HostedInput.click(current.get(), version, button.getX() + 6, button.getY() + 6);
            }, () -> current.get() != null && current.get().getClass().getName().equals(BuildingSettings.SECTION),
                    () -> {
                        var title = current.get().getTitle().getString();
                        if (desktop && !title.endsWith(section.title()))
                            throw new IllegalStateException("Opened " + title + " for " + section);
                        if (section == SECTIONS.get(0) && desktop && !BuildingSettings.widgets(current.get()).stream()
                                .anyMatch(w -> w.getMessage().getString().contains("General")))
                            throw new IllegalStateException("Missing General section in Precise Delay");
                        capture.accept(label);
                    }, 10);
            editors(steps, section, current, capture);
            steps.add(label + "-return", () -> current.get().onClose(),
                    () -> buttonFor(current.get(), section) != null, () -> {}, 7);
        }
        steps.add("glyph-settings-closed", () -> current.get().onClose(), () -> current.get() == parent, () -> {}, 6);
        steps.add("glyph-world", parent::onClose, () -> current.get() == null &&
                mc.player.containerMenu == mc.player.inventoryMenu, () -> checkModes("Last", "Multiple"), 6);
    }

    private void editors(HostedSteps steps, Section section, Supplier<Screen> current, Consumer<String> capture) {
        int count = section.file().equals("ars_controle-server") ? 3 : 1;
        for (int index = 0; index < count; index++) {
            int row = index;
            var label = section.label() + "-edit-" + row;
            Screen[] parent = new Screen[1];
            steps.add(label, () -> {
                parent[0] = current.get();
                var controls = BuildingSettings.widgets(parent[0]);
                if (desktop) requireLabels(controls, label);
                var buttons = controls.stream().filter(Button.class::isInstance)
                        .filter(b -> b.visible && b.active && b.getY() > 0 && b.getY() < parent[0].height - 34)
                        .sorted(java.util.Comparator.comparingInt(b -> b.getY())).toList();
                if (buttons.size() != count) throw new IllegalStateException("Unexpected editors in " + label + " " + buttons);
                var button = buttons.get(row);
                HostedInput.click(parent[0], version, button.getX() + 6, button.getY() + 6);
            }, () -> current.get() != null && current.get() != parent[0]
                    && current.get().getClass().getName().equals(BuildingSettings.SECTION), () -> {
                if (desktop) requireLabels(BuildingSettings.widgets(current.get()), label);
                capture.accept(label);
            }, 9);
            steps.add(label + "-back", () -> current.get().onClose(), () -> current.get() == parent[0], () -> {}, 8);
        }
    }

    private static void requireLabels(List<net.minecraft.client.gui.components.AbstractWidget> controls, String label) {
        for (var control : controls) {
            String name = control.getMessage().getString();
            if (control.visible && name.contains("ars_controle.config"))
                throw new IllegalStateException("Untranslated field on " + label + " " + name);
        }
    }

    private record Section(String file, String title) {
        String label() {
            return file.equals("glyph_precise_delay") ? "glyph-section" : "glyph-" + file.replace('_', '-');
        }
    }

    private static final List<Section> SECTIONS = List.of(
            new Section("glyph_precise_delay", "Precise Delay"),
            new Section("glyph_filter_above", "Filter: Above"),
            new Section("glyph_filter_below", "Filter: Below"),
            new Section("glyph_filter_level", "Filter: Level"),
            new Section("glyph_filter_or", "Filter: OR"),
            new Section("glyph_filter_xor", "Filter: XOR"),
            new Section("glyph_filter_xnor", "Filter: XNOR"),
            new Section("glyph_filter_not", "Filter: NOT"),
            new Section("glyph_filter_random", "Filter: Random"),
            new Section("ars_controle-server", "Server Settings"),
            new Section("ars_controle-startup", "Startup Settings"));

    private static Button buttonFor(Screen screen, Section section) {
        if (screen == null || !screen.getClass().getName().equals("net.neoforged.neoforge.client.gui.ConfigurationScreen"))
            return null;
        return BuildingSettings.widgets(screen).stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(b -> b.visible && b.active && b.getY() > 0 && b.getY() < screen.height - 34)
                .filter(b -> {
                    var tooltip = WorkshopFixture.read(b, "getTooltip");
                    return tooltip != null && ((Component) WorkshopFixture.member(tooltip, "message"))
                            .getString().contains(section.file() + ".toml");
                })
                .findFirst().orElse(null);
    }

    private void checkModes(String lock, String selection) {
        var lines = Screen.getTooltipFromItem(mc, mc.player.getMainHandItem()).stream().map(Component::getString).toList();
        if (!lines.contains("Locking " + lock) || !lines.contains(selection + " Selection"))
            throw new IllegalStateException("Unexpected remote modes " + lines);
    }

    private void checkServer(HostedSteps steps, String label, Consumer<Consumer<ServerPlayer>> server, BooleanSupplier done) {
        steps.add(label, () -> {
            var menu = mc.player.inventoryMenu;
            var copies = java.util.stream.IntStream.range(0, items.size())
                    .mapToObj(i -> menu.getSlot(36 + i).getItem().copy()).toList();
            server.accept(player -> {
                var inventory = player.inventoryMenu;
                if (player.containerMenu != inventory || !inventory.getCarried().isEmpty())
                    throw new IllegalStateException("Open menu or carried item after " + label);
                for (int i = 0; i < items.size(); i++) {
                    var stack = inventory.getSlot(36 + i).getItem();
                    if (!items.get(i).matches(stack) || stack.getCount() != 1 || !ItemStack.matches(stack, copies.get(i)))
                        throw new IllegalStateException("Server mismatch at glyph slot " + i);
                }
            });
        }, done, () -> {}, 6);
    }
}
