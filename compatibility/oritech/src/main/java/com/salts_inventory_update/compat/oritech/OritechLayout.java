package com.salts_inventory_update.compat.oritech;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

final class OritechLayout {
    private OritechLayout() {}

    static DesktopNativeLayout machine(DesktopNativeView view, int titleWidth) {
        var image = view.imageBounds();
        // Both panel heights finish with an 83 px player tray. The bottom
        // pixel above it belongs to the energy output slider on storage.
        var face = new DesktopWindowBounds(4, 4, image.width() - 8, image.height() - 87);
        int bodyWidth = Math.max(face.width(), titleWidth + 72);
        var layout = DesktopNativeLayout.builder().canvas(bodyWidth, face.height())
                .keep("machine", face, (bodyWidth - face.width()) / 2, 0);
        for (var widget : view.widgets()) {
            var box = widget.bounds();
            if (widget.type().equals("oritech:help")) {
                layout.exterior("help", box, -box.width(), 0);
            } else if (widget.type().equals("oritech:panel")) {
                // Exclusion rectangles include the pixels tucked under the
                // native frame. Leave these behind the new SIU bevel too.
                int x = box.x() < 0 ? box.x() : bodyWidth + 12 + box.x() - image.width();
                layout.exterior(widget.id(), box, x, Math.max(20, 16 + box.y()));
            }
        }
        return layout.build();
    }
}
