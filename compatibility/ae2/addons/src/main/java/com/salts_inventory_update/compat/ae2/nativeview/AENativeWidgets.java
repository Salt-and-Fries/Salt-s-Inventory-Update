package com.salts_inventory_update.compat.ae2.nativeview;

import static com.salts_inventory_update.compat.ae2.nativeview.AddonFields.field;

import appeng.client.gui.AEBaseScreen;
import appeng.client.gui.WidgetContainer;
import appeng.client.gui.style.WidgetStyle;
import appeng.client.gui.widgets.AETextField;
import appeng.client.gui.widgets.Scrollbar;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.Rect2i;

/** ME Requester creates its row controls after AE2's ordinary style population. */
public final class AENativeWidgets {
    private AENativeWidgets() {}

    /** Keep the initial footprint stable during filtering, but exclude an invisible scrollbar from hit testing. */
    static int visibleWidth(AEBaseScreen<?> screen, int width) {
        if (!screen.getClass().getName().startsWith("com.almostreliable.merequester.")
                || AddonFields.optionalField(screen, "texture") != null) return width;
        return ((Scrollbar) field(screen, "scrollbar")).isVisible() ? width : Math.min(176, width);
    }

    /** Called when the addon creates a row, before desktop placement changes its origin. */
    @SuppressWarnings("unchecked")
    public static void remember(Object nativeScreen, String name, Object nativeWidget) {
        if (!com.salts_inventory_update.compat.ae2.mixin.NativeDesktopPatchPlugin.active()) return;
        var screen = (AEBaseScreen<?>) nativeScreen;
        if (!screen.isDesktopHosted()) return;
        var styles = (Map<String, WidgetStyle>) field(screen.getStyle(), "widgets");
        styles.put(name, geometry(screen, (AbstractWidget) nativeWidget));
    }

    @SuppressWarnings("unchecked")
    public static void retainRuntimeRows(WidgetContainer container, Rect2i bounds, AEBaseScreen<?> screen) {
        if (!screen.getClass().getName().startsWith("com.almostreliable.merequester.")) return;
        var widgets = (Map<String, AbstractWidget>) field(container, "widgets");
        var styles = (Map<String, WidgetStyle>) field(screen.getStyle(), "widgets");
        // The native terminal's free-standing search box starts 104 px from the left.
        // Make room for the two desktop controls without moving any request row. Keep
        // its right edge inside the 176 px panel even when filtering hides the rail.
        var search = styles.get("search");
        if (search != null && widgets.get("search") instanceof AETextField box) {
            int width = AddonFields.optionalField(screen, "texture") == null ? 48 : 60;
            search.setLeft(125);
            search.setWidth(width);
            // AE2 repositions existing fields using the style but retains their initial width.
            // Resize the native field too, including its border and reserved cursor space.
            var boxArea = box.getTooltipArea();
            if (boxArea.getWidth() != width) box.resize(width, boxArea.getHeight());
        }
        for (var entry : widgets.entrySet()) {
            if (!styles.containsKey(entry.getKey())) styles.put(entry.getKey(), geometry(screen, entry.getValue()));
        }
    }

    private static WidgetStyle geometry(AEBaseScreen<?> screen, AbstractWidget widget) {
        // AETextField.move/resize add the text inset and reserve cursor width. Use the
        // outer bounds so a second layout pass does not inset or shrink the field again.
        var area = widget instanceof AETextField text ? text.getTooltipArea()
                : new Rect2i(widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight());
        var style = new WidgetStyle();
        style.setLeft(area.getX() - screen.getGuiLeft());
        style.setTop(area.getY() - screen.getGuiTop());
        style.setWidth(area.getWidth());
        style.setHeight(area.getHeight());
        return style;
    }
}
