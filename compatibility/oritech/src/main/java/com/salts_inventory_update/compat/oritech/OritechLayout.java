package com.salts_inventory_update.compat.oritech;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

final class OritechLayout {
    private OritechLayout() {}

    static DesktopNativeLayout machine(DesktopNativeView view, int titleWidth, String key) {
        for (var widget : view.widgets()) {
            if (!widget.type().equals("oritech:overlay")) continue;
            var bounds = widget.bounds();
            int width = Math.max(bounds.width(), titleWidth + 72);
            return DesktopNativeLayout.builder().canvas(width, bounds.height())
                    .keep("overlay", bounds, (width - bounds.width()) / 2, 0).build();
        }
        var image = view.imageBounds();
        // Both panel heights finish with an 83 px player tray. The bottom
        // pixel above it belongs to the energy output slider on storage.
        var face = new DesktopWindowBounds(4, 4, image.width() - 8, image.height() - 87);
        if (key.equals(OritechMenus.FILTER)) {
            // The publisher draws Components almost flush with the right
            // bevel. Retain the full text and all three rows of samples.
            face = new DesktopWindowBounds(3, 15, image.width() - 5, 64);
        } else if (key.equals("fuel_port")) {
            // Both reactor port variants have one well and no meters.
            var sockets = view.slots().stream().filter(s -> !s.player() && s.active()).toList();
            if (sockets.size() == 1) face = sockets.get(0).bounds();
        }
        int bodyWidth = Math.max(face.width(), titleWidth + 72);
        var layout = DesktopNativeLayout.builder().canvas(bodyWidth, face.height())
                .keep("machine", face, (bodyWidth - face.width()) / 2, 0);
        for (var widget : view.widgets()) {
            var box = widget.bounds();
            if (widget.type().equals("oritech:help")) {
                layout.exterior("help", box, -box.width(), 0);
            } else if (widget.type().equals("oritech:panel")) {
                // Recipe exclusions include part of the native tray. Taller
                // panels can expose this sliver below the detached machine.
                var outside = box.x() < 0
                        ? new DesktopWindowBounds(box.x(), box.y(), -box.x(), box.height())
                        : new DesktopWindowBounds(image.width(), box.y(), box.x() + box.width() - image.width(), box.height());
                layout.exterior(widget.id(), outside, box.x() < 0 ? box.x() : bodyWidth + 12, Math.max(20, 16 + box.y()));
            }
        }
        return layout.build();
    }
}
