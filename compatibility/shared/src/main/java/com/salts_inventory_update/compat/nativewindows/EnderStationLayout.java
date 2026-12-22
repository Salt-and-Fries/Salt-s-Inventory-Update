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
        for (var slot : view.slots()) {
            if (!slot.player() || !equipment.test(slot.menuSlotId())) continue;
            var box = slot.bounds();
            if (box.y() + box.height() > bottom) {
                layout.move("equipment-" + slot.menuSlotId(), box, box.x() - body.x(), box.y() - top);
            }
        }
        return layout.build();
    }
}
