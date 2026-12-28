package org.siu.fixture;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Check the real item selected through Creative, including Shift while the same tooltip stays open. */
public final class MerryMaking {
    private final String version;
    private final boolean classic;
    private final String mod;
    public final String item;

    public MerryMaking(String version) {
        this.version = version;
        classic = version.equals("1.20.1");
        mod = classic ? "maidensmerrymaking" : "merrymaking";
        item = mod + (classic ? ":easter_card" : ":mug_cocoa");
    }

    public List<CatalogProbe> items() {
        if (classic) return List.of(
                new CatalogProbe("holiday-spring", mod, mod + ":spring", item, "easter card", false),
                new CatalogProbe("holiday-fall", mod, mod + ":fall", mod + ":candy_corn", "candy corn", false),
                new CatalogProbe("holiday-winter", mod, mod + ":winter", mod + ":gingerbread_cookie", "gingerbread cookie", false));
        return List.of(
                new CatalogProbe("holiday-winter", mod, mod + ":winter", item, "mug of unheated cocoa", false),
                new CatalogProbe("holiday-sleigh", mod, mod + ":winter", mod + ":sleigh", "horse-drawn-sleigh", false));
    }

    public void schedule(HostedSteps steps, Supplier<?> screen, Consumer<Screen> show, Runnable inventory,
                         BooleanSupplier ready, Runnable hover, Runnable close, Consumer<String> capture) {
        steps.add("holiday-open", inventory, ready, () -> {}, 8);
        steps.add("holiday-hint", hover, () -> tooltip().contains("SHIFT"), () -> capture.accept("holiday-hint"), 10);
        steps.add("holiday-detail", () -> HostedInput.shift(true), () -> tooltip().contains(classic ? "dusty Easter card" : "cold mug of cocoa"),
                () -> capture.accept("holiday-detail"), 10);
        steps.add("holiday-release", () -> HostedInput.shift(false), () -> tooltip().contains("SHIFT"), () -> {}, 5);
        steps.add("holiday-stow", close, () -> screen.get() == null, () -> {}, 6);
        if (classic) return;
        var parent = new PauseScreen(true);
        steps.add("holiday-parent", () -> show.accept(parent), () -> screen.get() == parent, () -> {}, 6);
        steps.add("holiday-options", () -> show.accept(BuildingSettings.factory(version, false, mod, parent)),
                () -> screen.get() != null && screen.get().getClass().getName().equals(BuildingSettings.SECTION),
                () -> capture.accept("holiday-options"), 9);
        steps.add("holiday-back", () -> CreativeInput.tap((Screen) screen.get(), InputConstants.KEY_ESCAPE, true),
                () -> screen.get() == parent, () -> {}, 6);
        steps.add("holiday-resume", parent::onClose, () -> screen.get() == null, () -> {}, 6);
    }

    private static String tooltip() {
        var mc = Minecraft.getInstance();
        return String.join(" ", Screen.getTooltipFromItem(mc, mc.player.inventoryMenu.getSlot(36).getItem())
                .stream().map(Component::getString).toList());
    }
}
