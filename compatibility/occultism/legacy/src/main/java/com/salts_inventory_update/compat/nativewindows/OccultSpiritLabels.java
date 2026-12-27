package com.salts_inventory_update.compat.nativewindows;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;

/** The original name is explicitly gold and bold. Keep the formatting and use
 * a deeper gold on light panels. The job and lifetime keep the default panel ink. */
public final class OccultSpiritLabels {
    private static final int GOLD = 0xffaa00;
    private static final String NAME = ChatFormatting.GOLD.toString() + ChatFormatting.BOLD;
    private static volatile Palette spirit, transporter;
    private final boolean carrier;
    private final List<Label> labels = new ArrayList<>();
    private final Method setColor;
    private Palette last;

    record Palette(int text, int name) {}
    private record Label(Object widget, List<String> lines, String original, int color) {}

    static Palette palette(int abgr) {
        int text = OccultCapacity.ink(abgr);
        double background = OccultCapacity.luminance(abgr);
        // Minecraft gold is #FFAA00, while NativeImage returns ABGR.
        double contrast = (OccultCapacity.luminance(0xff00aaff) + 0.05) / (background + 0.05);
        int heading = contrast >= 4.5 ? GOLD : text == 0x404040 ? 0x603400 : text;
        return new Palette(text, heading);
    }

    static void reload(int plain, int filtered) {
        spirit = palette(plain);
        transporter = palette(filtered);
    }

    @SuppressWarnings("unchecked")
    public OccultSpiritLabels(Screen screen) {
        try {
            var gui = OccultStorage.ROOT + "client.gui.";
            carrier = Class.forName(gui + "spirit.SpiritTransporterGui").isInstance(screen);
            var type = Class.forName(gui + "controls.LabelWidget");
            setColor = type.getMethod("setFGColor", int.class);
            var getColor = type.getMethod("getFGColor");
            var lines = type.getField("lines");
            for (var widget : screen.children()) {
                if (!type.isInstance(widget)) continue;
                var text = (List<String>) lines.get(widget);
                if (text.size() != 1 || text.get(0) == null) continue;
                labels.add(new Label(widget, text, text.get(0), (int) getColor.invoke(widget)));
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Occultism spirit labels", failure);
        }
    }

    public void update(boolean hosted) {
        Palette next = hosted ? carrier ? transporter : spirit : null;
        if (next == last) return;
        try {
            for (var label : labels) {
                boolean name = label.original.startsWith(NAME);
                int ink = next == null ? label.color : name ? next.name : next.text;
                if (name) {
                    // The formatting prefix takes precedence over the widget color.
                    label.lines.set(0, next != null && ink != GOLD ? label.original.substring(2) : label.original);
                }
                setColor.invoke(label.widget, ink);
            }
            last = next;
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot color Occultism spirit labels", failure);
        }
    }
}
