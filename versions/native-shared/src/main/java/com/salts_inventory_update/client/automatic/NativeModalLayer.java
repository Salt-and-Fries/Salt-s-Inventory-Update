package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.jspecify.annotations.Nullable;

/** The captured native overlay must remain above slots painted separately by the desktop. */
final class NativeModalLayer {
    private NativeModalLayer() {}

    static @Nullable DesktopWindowBounds bounds(Object screen) {
        return screen instanceof DesktopNativeModal modal ? modal.desktopNativeModalBounds() : null;
    }

    static void slot(DesktopRenderContext<?, ?> c, DesktopNativeView.Slot slot, int x, int y,
                     boolean nativeFrame, @Nullable DesktopWindowBounds overlay) {
        var cell = slot.bounds();
        if (overlay == null || !DesktopNativeRegion.intersects(cell, overlay)) {
            paint(c, slot.menuSlotId(), x, y, nativeFrame);
            return;
        }
        for (var piece : new DesktopNativeRegion("slot", cell, 0, 0).cut(overlay).pieces()) {
            c.withClip(x - 1 + piece.x() - cell.x(), y - 1 + piece.y() - cell.y(),
                piece.width(), piece.height(), () -> paint(c, slot.menuSlotId(), x, y, nativeFrame));
        }
    }

    private static void paint(DesktopRenderContext<?, ?> c, int id, int x, int y, boolean nativeFrame) {
        if (nativeFrame) c.texturelessSlot(id, x, y);
        else c.slot(id, x, y);
    }
}
