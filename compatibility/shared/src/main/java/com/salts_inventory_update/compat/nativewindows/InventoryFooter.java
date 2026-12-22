package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import java.util.List;

/** Place a native button beside a movable trash tab or below it when neither side fits. */
final class InventoryFooter {
    private InventoryFooter() { }

    static List<DesktopWindowRegion> place(int requested, int y, int w, int h, int windowWidth,
                                           DesktopWindowRegion trash, DesktopWindowRegion book,
                                           List<DesktopWindowRegion> previous) {
        int x = Math.max(0, Math.min(windowWidth - w, requested));
        // An installed guidebook owns the top row. The theme button can use the first row
        // when the book moved down to avoid a centered trash tab.
        if (book != null && book.y() < y + h && book.y() + book.height() > y) {
            y = book.y() + book.height() + 2;
        }
        if (trash != null && trash.y() < y + h && trash.y() + trash.height() > y
                && trash.x() < x + w && trash.x() + trash.width() > x) {
            int before = trash.x() - w - 2;
            int after = trash.x() + trash.width() + 2;
            if (before >= 0 && (after + w > windowWidth || x - before <= after - x)) x = before;
            else if (after + w <= windowWidth) x = after;
            else y = trash.y() + trash.height() + 2;
        }
        if (!previous.isEmpty()) {
            var bounds = previous.get(0);
            if (bounds.x() == x && bounds.y() == y && bounds.width() == w && bounds.height() == h) return previous;
        }
        return List.of(DesktopWindowRegion.visualAndInteractive(x, y, w, h).withRole(DesktopHitRole.CONTROL));
    }
}
