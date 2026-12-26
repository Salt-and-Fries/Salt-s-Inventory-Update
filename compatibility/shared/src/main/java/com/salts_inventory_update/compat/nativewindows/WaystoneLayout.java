package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** The legacy Warp Plate and newer modifier menu share the same five connected sockets. */
final class WaystoneLayout {
    private WaystoneLayout() {}

    static DesktopNativeLayout modifiers(DesktopNativeView view) {
        var cells = view.slots().stream().filter(slot -> !slot.player() && slot.active())
                .map(DesktopNativeView.Slot::bounds).toList();
        var sockets = DesktopNativeView.union(cells).orElse(view.automaticBounds());
        int width = Math.max(160, sockets.width());
        var layout = DesktopNativeLayout.builder().canvas(width, sockets.height() + 16)
                .keep("modifier-sockets", sockets, (width - sockets.width()) / 2, 16);
        if (view.imageBounds().width() == 176) {
            // Waystones draws up to eight Galactic glyphs ending five pixels from the right edge.
            // Include the full label, its shadow and room for wider glyphs without taking the title.
            var name = new DesktopWindowBounds(107, 4, 65, 12);
            layout.keep("waystone-name", name, width - name.width(), 0);
        }
        return layout.build();
    }
}
