package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopHudLayout;
import com.salts_inventory_update.api.client.desktop.DesktopHudSlot;

/** Keep the cache's 80-pixel bar and its label clear of the detached offhand
 * cell, including an empty cell. The item's own option chooses the side. */
public record AuraCachePlacement(int x, int y) {
    public static AuraCachePlacement resolve(DesktopHudLayout layout, int width, int x, int y) {
        for (var slot : layout.slots()) {
            if (slot.kind() != DesktopHudSlot.Kind.OFFHAND || !slot.visible()) continue;
            var t = slot.transform();
            double left = t.screenX(-3), right = t.screenX(19);
            if (x + 80 <= left || x >= right || y + 6 <= t.screenY(-3) || y - 7 >= t.screenY(19))
                break;
            int moved = x < width / 2 ? (int) Math.floor(left) - 82 : (int) Math.ceil(right) + 2;
            if (moved >= 0 && moved + 80 <= width) return new AuraCachePlacement(moved, y);
            // At narrow GUI widths the unmodified left position itself may
            // already be offscreen. Put the bar above the survival HUD.
            return new AuraCachePlacement(Math.max(0, Math.min(width - 82, x)),
                    Math.max(8, Math.min(y - 56, (int) Math.floor(t.screenY(-3)) - 8)));
        }
        return null;
    }
}
