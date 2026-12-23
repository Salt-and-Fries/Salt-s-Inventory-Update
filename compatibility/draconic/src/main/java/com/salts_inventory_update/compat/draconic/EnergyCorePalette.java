package com.salts_inventory_update.compat.draconic;

import codechicken.lib.gui.modular.elements.GuiColourPicker;
import codechicken.lib.gui.modular.elements.GuiElement;
import codechicken.lib.gui.modular.lib.geometry.Constraint;
import codechicken.lib.gui.modular.lib.geometry.GeoParam;
import com.brandon3055.draconicevolution.client.gui.EnergyCoreGui;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.concurrent.atomic.AtomicBoolean;

/** Keep the three original pickers draggable inside their shared modal.
 * Their normal absolute screen anchors would otherwise lie outside capture. */
final class EnergyCorePalette extends EnergyCoreGui implements DraconicExpansion {
    static final DesktopWindowBounds BOUNDS = new DesktopWindowBounds(0, 0, 180, 220);
    private final AtomicBoolean active;
    private boolean positioned;

    EnergyCorePalette() {
        this(new AtomicBoolean());
    }

    private EnergyCorePalette(AtomicBoolean active) {
        super(active);
        this.active = active;
    }

    @Override public boolean siu$expanded() { return active.get(); }

    void reset() { positioned = false; }

    void arrange(GuiElement<?> root, int left, int top) {
        if (positioned || !active.get()) return;
        int count = 0;
        for (var element : root.getChildren()) {
            if (!(element instanceof GuiColourPicker picker)) continue;
            // DE anchors frame, inner and effect at Y 0, 100 and 200.
            int row = Math.max(0, Math.min(2, picker.yMin / 100));
            picker.constrain(GeoParam.LEFT, Constraint.literal(left + 50));
            picker.constrain(GeoParam.TOP, Constraint.literal(top + 3 + 72 * row));
            confine(picker, left, top, BOUNDS);
            count++;
        }
        positioned = count == 3;
    }

    static void confine(GuiColourPicker picker, int left, int top, DesktopWindowBounds panel) {
        picker.setPositionRestraint(box -> {
            int width = box.xMax - box.xMin;
            int height = box.yMax - box.yMin;
            box.xMin = Math.max(left, Math.min(left + panel.width() - width, box.xMin));
            box.yMin = Math.max(top + 3, Math.min(top + panel.height() - height, box.yMin));
            box.xMax = box.xMin + width;
            box.yMax = box.yMin + height;
        });
    }
}
