package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.function.IntPredicate;
import org.jspecify.annotations.Nullable;

/** Ender IO replaces its inventory with the side configuration scene.
 * The wired charger keeps a separate equipment column outside that inventory. */
public final class EnderStationLayout {
    private EnderStationLayout() {}

    public static DesktopNativeLayout coordinates() {
        return DesktopNativeLayout.builder()
                .keep("sheet", new DesktopWindowBounds(4, 4, 168, 108), 0, 0)
                .move("confirm", new DesktopWindowBounds(146, 86, 20, 20), 142, 82).build();
    }

    /** Split the native nine-tab strip into columns no taller than the detached body.
     * The selected tab overlaps its frame by three pixels. Keep those pixels behind the frame. */
    public static DesktopNativeLayout conduit(int tabs) {
        var layout = DesktopNativeLayout.builder().keep("connection", new DesktopWindowBounds(4, 4, 198, 108), 0, 0);
        for (int i = 0; i < tabs; i++) {
            layout.exterior("conduit-tab-" + i, new DesktopWindowBounds(203, 4 + 24 * i, 24, 24),
                    207 + 24 * (i / 4), 20 + 24 * (i % 4));
        }
        return layout.build();
    }

    /** Keep the nine-column grid. Fit the protruding back button in the
     * empty left end of the options strip, clear of the desktop title. */
    public static DesktopNativeLayout filter(DesktopNativeView view) {
        int rows = view.slots().stream().filter(slot -> !slot.player())
                .mapToInt(slot -> slot.bounds().y() + slot.bounds().height()).max().orElseThrow() - 26;
        return DesktopNativeLayout.builder()
                .keep("filters", new DesktopWindowBounds(13, 26, 162, rows), 0, 0)
                .keep("back", new DesktopWindowBounds(3, 3, 16, 16), 0, rows + 2)
                .keep("options", new DesktopWindowBounds(31, 26 + rows, 144, 18), 18, rows + 1)
                .build();
    }

    /** Only these controls are interactive. The redstone editor texture
     * has a blank protrusion where the other filters keep their back arrow. */
    public static DesktopNativeLayout redstone(String path) {
        var layout = DesktopNativeLayout.builder();
        if (path.equals("redstone_and_filter")) {
            return layout.canvas(162, 16)
                    .keep("first", new DesktopWindowBounds(15, 30, 16, 16), 43, 0)
                    .keep("second", new DesktopWindowBounds(75, 30, 16, 16), 103, 0).build();
        }
        boolean counter = path.equals("redstone_count_filter");
        if (counter) layout.keep("channel", new DesktopWindowBounds(15, 30, 16, 16), 28, 10);
        return layout.canvas(162, 41)
                .keep("number", new DesktopWindowBounds(60, 20, 60, 41), counter ? 73 : 51, 0).build();
    }

    public static DesktopNativeLayout build(DesktopNativeView view, boolean labelled, IntPredicate equipment,
                                             @Nullable DesktopWindowBounds panel) {
        int top = labelled ? 17 : 4;
        int player = view.slots().stream().filter(slot -> slot.player() && !equipment.test(slot.menuSlotId()))
                .mapToInt(slot -> slot.bounds().y()).min().orElse(view.imageBounds().height());
        // 6.x parks its player slots 1,000 pixels above the texture while setting up I/O.
        if (player < 0 && panel != null) player = panel.y();
        int bottom = player - (labelled ? 11 : 4);
        for (var slot : view.slots()) {
            if (slot.player() || !slot.active()) continue;
            var box = slot.bounds();
            top = Math.min(top, box.y());
            bottom = Math.max(bottom, box.y() + box.height());
        }
        // The XP vacuum has a redstone button alongside the native title.
        for (var widget : view.widgets()) {
            var box = widget.bounds();
            if (!widget.visible() || box.y() < 0 || box.y() >= player || widget.type().endsWith(".IOConfigWidget")) continue;
            top = Math.min(top, box.y());
            bottom = Math.max(bottom, Math.min(player, box.y() + box.height()));
        }
        // XP Obelisk draws in place. Other scenes need their own region below the station.
        boolean below = panel != null && panel.y() >= top && panel.y() + panel.height() > player;
        if (below) bottom = Math.min(bottom, panel.y());
        var body = new DesktopWindowBounds(4, top, view.imageBounds().width() - 8, bottom - top);
        var layout = DesktopNativeLayout.builder().keep("station", body, 0, 0);
        if (below) layout.keep("io", panel, panel.x() - body.x(), body.height() + 3);
        // The charger's armor column starts below a second top bevel.
        // Drop the bevel without cutting into its first slot or the I/O scene.
        int first = Integer.MAX_VALUE;
        for (var slot : view.slots()) {
            if (!slot.player() || !equipment.test(slot.menuSlotId())) continue;
            first = Math.min(first, slot.bounds().y());
            var box = slot.bounds();
            if (box.y() + box.height() > bottom) {
                layout.move("equipment-" + slot.menuSlotId(), box, box.x() - body.x(), box.y() - top);
            }
        }
        if (first != Integer.MAX_VALUE && first > top)
            layout.hide(new DesktopWindowBounds(body.x(), top, 22, first - top));
        return layout.build();
    }
}
