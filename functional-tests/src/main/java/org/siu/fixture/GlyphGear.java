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
                .orElseThrow()), () -> sectionButton(current.get()) != null, () -> capture.accept("glyph-config"), 9);
        steps.add("glyph-labels", () -> {}, () -> sectionButton(current.get()) != null, () -> {
            var sections = BuildingSettings.widgets(current.get()).stream().filter(Button.class::isInstance)
                    .filter(b -> b.visible && b.getY() > 0 && b.getY() < current.get().height - 34)
                    .map(b -> b.getMessage().getString()).toList();
            if (sections.size() != 11 || desktop && sections.stream().distinct().count() != sections.size())
                throw new IllegalStateException("Indistinguishable Ars Controle configuration entries " + sections);
        }, 3);
        steps.add("glyph-section", () -> {
            var button = sectionButton(current.get());
            HostedInput.click(current.get(), version, button.getX() + 6, button.getY() + 6);
        }, () -> current.get() != null && current.get().getClass().getName().equals(BuildingSettings.SECTION),
                () -> {
                    if (desktop && !BuildingSettings.widgets(current.get()).stream()
                            .anyMatch(w -> w.getMessage().getString().contains("General")))
                        throw new IllegalStateException("Missing General section in Precise Delay");
                    capture.accept("glyph-section");
                }, 10);
        steps.add("glyph-settings-return", () -> current.get().onClose(),
                () -> sectionButton(current.get()) != null, () -> {}, 7);
        steps.add("glyph-settings-closed", () -> current.get().onClose(), () -> current.get() == parent, () -> {}, 6);
        steps.add("glyph-world", parent::onClose, () -> current.get() == null &&
                mc.player.containerMenu == mc.player.inventoryMenu, () -> checkModes("Last", "Multiple"), 6);
    }

    private static Button sectionButton(Screen screen) {
        if (screen == null || !screen.getClass().getName().equals("net.neoforged.neoforge.client.gui.ConfigurationScreen"))
            return null;
        return BuildingSettings.widgets(screen).stream().filter(Button.class::isInstance).map(Button.class::cast)
                .filter(b -> b.visible && b.active && b.getY() > 0 && b.getY() < screen.height - 34)
                .filter(b -> {
                    var tooltip = WorkshopFixture.read(b, "getTooltip");
                    return tooltip != null && ((Component) WorkshopFixture.member(tooltip, "message"))
                            .getString().contains("glyph_precise_delay.toml");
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
