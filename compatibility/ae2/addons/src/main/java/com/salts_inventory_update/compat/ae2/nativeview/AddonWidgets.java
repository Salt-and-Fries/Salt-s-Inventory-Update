package com.salts_inventory_update.compat.ae2.nativeview;

import static com.salts_inventory_update.compat.ae2.nativeview.AddonFields.field;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.ICompositeWidget;
import appeng.client.gui.TextOverride;
import appeng.client.gui.WidgetContainer;
import appeng.client.gui.style.WidgetStyle;
import appeng.client.gui.widgets.TabButton;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Keep native add-on controls when AE2 clears and repopulates a desktop screen. */
final class AddonWidgets {
    private AddonWidgets() {}

    static void prepareTitle(AEBaseScreen<?> screen) {
        // Flow's constructors always override dialog_title, even with an
        // unnamed part. Let the desktop style provide the localized fallback.
        // The terminal can still hide that title on its detail page.
        if (screen.getClass().getName().startsWith("com.ultramega.appliedflowanalytics.screen.")
                && screen.desktopManagementTitle().getString().isBlank()) {
            ((Map<?, ?>) field(screen, "textOverrides")).remove("dialog_title");
        }
        // These document styles draw a fixed name. Use the scoped menu title
        // for the Essentia variants and the compact EMC headings.
        if (!(screen.getTitle().getContents() instanceof TranslatableContents key)) return;
        switch (key.getKey()) {
            case "gui.ae2.DesktopWindow.essentia_import_bus", "gui.ae2.DesktopWindow.essentia_export_bus",
                 "gui.ae2.DesktopWindow.essentia_storage_bus", "gui.ae2.DesktopWindow.mega_emc_interface",
                 "gui.ae2.DesktopWindow.ex_emc_interface", "gui.ae2.DesktopWindow.ex_emc_import_bus",
                 "gui.ae2.DesktopWindow.ex_emc_export_bus" -> {
                @SuppressWarnings("unchecked")
                var overrides = (Map<String, TextOverride>) field(screen, "textOverrides");
                var title = overrides.computeIfAbsent("dialog_title", ignored -> new TextOverride());
                if (title.getContent() == null) title.setContent(screen.getTitle());
            }
        }
    }

    static boolean createsGaugesInInit(AEBaseScreen<?> screen) {
        return screen.getClass().getName().equals("net.pedroksl.advanced_ae.client.gui.ReactionChamberScreen");
    }

    static boolean restoreAfterInit(AEBaseScreen<?> screen) {
        if (screen.getClass().getName().equals("com.neuvillette.ae2ct.gui.SettingScreen")) {
            // The settings page uses a white hammer in place of AE2's BACK
            // arrow. The white CORNER tab would obscure that icon too.
            var widgets = (Map<?, ?>) field(field(screen, "widgets"), "widgets");
            ((TabButton) widgets.get("back")).setStyle(TabButton.Style.BOX);
            return false;
        }
        if (!createsGaugesInInit(screen)) return false;
        // Reaction Chamber creates both gauges inside init(), outside the widget container.
        // Their original callbacks, fluid state and native placement must survive each rebuild.
        Object input = field(screen, "inputSlot");
        Object output = field(screen, "outputSlot");
        if (screen.children().contains(input) && screen.children().contains(output)) return false;
        retain(screen, "siu_input_tank", input, 9, 21);
        retain(screen, "siu_output_tank", output, 151, 21);
        screen.refreshDesktopLayout();
        return true;
    }

    @SuppressWarnings("unchecked")
    static void retain(AEBaseScreen<?> screen, String name, Object widget, int x, int y) {
        var container = (WidgetContainer) field(screen, "widgets");
        var retained = (Map<?, ?>) field(container, widget instanceof AbstractWidget ? "widgets" : "compositeWidgets");
        if (retained.get(name) == widget) return;
        // AE2 rejects duplicate IDs even when an add-on replaces its own controls.
        retained.remove(name);
        var styles = (Map<String, WidgetStyle>) field(screen.getStyle(), "widgets");
        var style = new WidgetStyle();
        style.setLeft(x);
        style.setTop(y);
        styles.put(name, style);
        if (widget instanceof AbstractWidget button) {
            style.setWidth(button.getWidth());
            style.setHeight(button.getHeight());
            container.add(name, button);
        } else if (widget instanceof ICompositeWidget composite) {
            container.add(name, composite);
        } else {
            throw new IllegalStateException("Unsupported AE add-on control " + widget.getClass().getName());
        }
    }
}
