package com.salts_inventory_update.layout;

import com.salts_inventory_update.api.client.desktop.DesktopHudSlot;
import com.salts_inventory_update.api.client.desktop.DesktopHitRole;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.client.desktop.DesktopWindowRegion;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Initial placement of the player's inventory beside an already open container.
 * All inputs are visible footprints, including tabs and built-in attachments. */
public final class InventoryPlacement {
    private InventoryPlacement() {}

    /** Only a newly populated control rail can trigger another initial placement.
     * Sliding or animating existing controls and opening popups leave windows alone. */
    public static boolean firstRail(List<DesktopWindowRegion> previous, List<DesktopWindowRegion> next) {
        if (!previous.isEmpty() || next.isEmpty()) return false;
        for (var region : next) {
            if (region.constrainsWindow() && region.interactive() && region.visual()
                    && region.role() == DesktopHitRole.CONTENT && region.width() > 0 && region.height() > 0) return true;
        }
        return false;
    }

    /** A new attachment has no previous footprint until it docks.
     * A replacement may add rows or tabs to a window that already fit.
     * Existing overlaps and page switches that only move a window are intentional. */
    public static boolean grewOver(DesktopWindowBounds previous, DesktopWindowBounds next, DesktopWindowBounds inventory) {
        if (previous == null) return intersects(next, inventory);
        return (next.height() > previous.height() || next.width() > previous.width())
                && !intersects(previous, inventory) && intersects(next, inventory);
    }

    public static DesktopWindowBounds fit(DesktopWindowBounds inventory, int width, int height, int margin, int gap,
            List<DesktopWindowBounds> windows, List<DesktopHudSlot> hud) {
        int w = inventory.width(), h = inventory.height();
        int right = width - margin - w, bottom = height - margin - h;
        if (right < margin || bottom < margin || windows.stream().noneMatch(other -> intersects(inventory, other)))
            return inventory;

        var occupied = new ArrayList<>(windows);
        for (var slot : hud) {
            if (!slot.visible()) continue;
            var t = slot.transform();
            int left = (int) Math.floor(t.screenX(-4)), top = (int) Math.floor(t.screenY(-4));
            int extent = slot.kind() == DesktopHudSlot.Kind.HOTBAR ? 20 : 26;
            occupied.add(new DesktopWindowBounds(left, top,
                    Math.max(1, (int) Math.ceil(t.screenX(extent)) - left),
                    Math.max(1, (int) Math.ceil(t.screenY(20)) - top)));
        }
        occupied.sort(Comparator.comparingInt(DesktopWindowBounds::y));

        // A nearest free rectangle has either the requested x or an edge
        // against an obstacle. Scan sorted vertical gaps at each such x.
        // Work depends on window count, never on monitor resolution.
        var columns = new java.util.LinkedHashSet<Integer>();
        columns.add(Math.max(margin, Math.min(right, inventory.x())));
        for (var box : occupied) {
            long after = (long) box.x() + box.width() + gap;
            long before = (long) box.x() - gap - w;
            if (after <= right && after >= margin) columns.add((int) after);
            if (before <= right && before >= margin) columns.add((int) before);
        }
        var best = inventory;
        double distance = Double.POSITIVE_INFINITY;
        for (int x : columns) {
            long first = margin;
            for (int i = 0; i <= occupied.size() && first <= bottom; i++) {
                var box = i < occupied.size() ? occupied.get(i) : null;
                if (box != null && ((long) x + w + gap <= box.x() || (long) box.x() + box.width() + gap <= x)) continue;
                long last = box == null ? bottom : Math.min(bottom, (long) box.y() - gap - h);
                if (first <= last) {
                    int y = (int) Math.max(first, Math.min(last, inventory.y()));
                    double dx = (double) x - inventory.x(), dy = (double) y - inventory.y();
                    double score = dx * dx + dy * dy;
                    if (score < distance) {
                        best = new DesktopWindowBounds(x, y, w, h);
                        distance = score;
                    }
                }
                if (box != null) first = Math.max(first, (long) box.y() + box.height() + gap);
            }
        }
        return best;
    }

    private static boolean intersects(DesktopWindowBounds a, DesktopWindowBounds b) {
        return a.x() < b.x() + b.width() && b.x() < a.x() + a.width()
                && a.y() < b.y() + b.height() && b.y() < a.y() + a.height();
    }
}
