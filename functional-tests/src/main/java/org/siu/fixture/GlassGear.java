package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Real Creative handoff, McJty tooltip expansion and the loader's CTM configuration factory. */
public final class GlassGear {
    private final String version;
    private final boolean desktop;
    private Screen parent;
    private String initial;
    private List<String> shortTip;

    public GlassGear(String version, boolean desktop) {
        this.version = version;
        this.desktop = desktop;
    }

    public List<CatalogProbe> items() {
        return List.of(new CatalogProbe("restrictions", "restrictions", null,
                "restrictions:glassboots", "glass boots", false));
    }

    public void schedule(HostedSteps steps, Supplier<Screen> screen, Consumer<Screen> show, Runnable inventory,
                         BooleanSupplier ready, Runnable hover, Runnable close, Consumer<String> capture) {
        steps.add("glass-open", inventory, ready, () -> {}, 7);
        steps.add("glass-short", hover, ready, () -> {
            shortTip = lines();
            if (!shortTip.contains("Glass Boots")) throw new IllegalStateException("Wrong boots " + shortTip);
            capture.accept("glass-short");
        }, 8);
        steps.add("glass-shift", () -> HostedInput.shift(true), () -> ready.getAsBoolean() && !lines().equals(shortTip), () -> {
            var key = "message.restrictions.glassboots.header";
            var expanded = lines();
            if (!String.join(" ", expanded).contains("Attractor") || expanded.contains(key))
                throw new IllegalStateException("Missing Restrictions description " + expanded);
            if (desktop && (!expanded.contains("Equip in the feet slot.")
                    || expanded.stream().anyMatch(line -> line.contains("message.restrictions."))
                    || !String.join(" ", expanded).contains("Glass Boots protect you")))
                throw new IllegalStateException("Unresolved Glass Boots localization " + expanded);
            capture.accept("glass-shift");
        }, 8);
        steps.add("glass-release", () -> HostedInput.shift(false), () -> ready.getAsBoolean() && lines().equals(shortTip),
                () -> {}, 5);
        steps.add("glass-stow", close, () -> screen.get() == null && Minecraft.getInstance().player.inventoryMenu.getCarried().isEmpty(),
                () -> {}, 6);
        steps.add("ctm-parent", () -> show.accept(parent = new PauseScreen(true)), () -> screen.get() == parent, () -> {}, 5);
        if (version.equals("1.20.1")) {
            steps.add("ctm-file", () -> {
                if (BuildingSettings.registration(version, "ctm").isPresent())
                    throw new IllegalStateException("Review new Forge CTM screen");
            }, () -> screen.get() == parent, () -> {}, 3);
        } else {
            steps.add("ctm-options", () -> show.accept(BuildingSettings.factory(version, false, "ctm", parent)),
                    () -> screen.get() != null && screen.get().getClass().getName().equals(BuildingSettings.SECTION),
                    () -> { initial = option(screen.get()).getMessage().getString(); capture.accept("ctm-options"); }, 10);
            steps.add("ctm-changed", () -> toggle(screen.get()),
                    () -> !option(screen.get()).getMessage().getString().equals(initial), () -> capture.accept("ctm-changed"), 6);
            steps.add("ctm-restored", () -> toggle(screen.get()),
                    () -> option(screen.get()).getMessage().getString().equals(initial), () -> {}, 6);
            steps.add("ctm-close", () -> CreativeInput.tap(screen.get(), InputConstants.KEY_ESCAPE, true),
                    () -> screen.get() == parent, () -> {}, 7);
        }
        steps.add("ctm-return", () -> parent.onClose(), () -> screen.get() == null, () -> {}, 6);
    }

    private static List<String> lines() {
        var mc = Minecraft.getInstance();
        return Screen.getTooltipFromItem(mc, mc.player.inventoryMenu.getSlot(36).getItem())
                .stream().map(Component::getString).toList();
    }

    private static AbstractWidget option(Screen page) {
        var controls = BuildingSettings.widgets(page).stream()
                .filter(w -> w instanceof CycleButton<?> && w.visible && w.active).toList();
        if (controls.size() != 2) throw new IllegalStateException("Expected two CTM switches, got " + controls.size());
        return controls.get(0);
    }

    private void toggle(Screen page) {
        var control = option(page);
        HostedInput.click(page, version, control.getX() + 5, control.getY() + 5);
    }
}
