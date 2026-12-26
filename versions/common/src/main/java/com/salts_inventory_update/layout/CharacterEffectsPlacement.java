package com.salts_inventory_update.layout;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;

/** Recompute the read-only effect stack in GUI pixels. Its owner and neighbors never move. */
public record CharacterEffectsPlacement(int x, int y, int rows) {
    public static final int WIDTH = 120;
    public static final int ROW_HEIGHT = 32;
    private static final int MARGIN = 2;
    private static final int GAP = 4;

    /** Vanilla's bottom-center region includes the hotbar, hearts, armor and extra health rows. */
    public static int hudHeight(boolean visible, boolean survival, float health) {
        if (!visible) return 0;
        if (!survival) return 24;
        int heartRows = Math.max(1, (int) Math.ceil(health / 20));
        return 51 + (heartRows - 1) * Math.max(3, 12 - heartRows);
    }

    public static CharacterEffectsPlacement fit(DesktopWindowBounds owner, int preferredY, int count,
            int width, int height, int hudHeight, List<DesktopWindowBounds> neighbors) {
        int right = owner.x() + owner.width() + GAP;
        int left = owner.x() - WIDTH - GAP;
        int center = Math.max(MARGIN, Math.min(width - MARGIN - WIDTH, owner.x() + (owner.width() - WIDTH) / 2));
        CharacterEffectsPlacement best = null;
        int bestOverlap = Integer.MAX_VALUE;
        for (int side = 0; side < 4; side++) {
            int x = side == 0 ? right : side == 1 ? left : center;
            if (x < MARGIN || x + WIDTH > width - MARGIN) continue;
            int top = side == 3 ? owner.y() + owner.height() + GAP : MARGIN;
            int bottom = side == 2 ? owner.y() - GAP : height - MARGIN;
            // Account for the offhand slot on either side of the hotbar.
            if (x < width / 2 + 122 && x + WIDTH > width / 2 - 122)
                bottom = Math.min(bottom, height - hudHeight - MARGIN);
            int rows = Math.min(count, (bottom - top) / ROW_HEIGHT);
            if (rows < 1) continue;
            int y = Math.max(top, Math.min(preferredY, bottom - rows * ROW_HEIGHT));
            int overlap = 0;
            for (var box : neighbors) {
                int dx = Math.min(x + WIDTH, box.x() + box.width()) - Math.max(x, box.x());
                int dy = Math.min(y + rows * ROW_HEIGHT, box.y() + box.height()) - Math.max(y, box.y());
                if (dx > 0 && dy > 0) overlap += dx * dy;
            }
            if (overlap == 0 && rows == count) return new CharacterEffectsPlacement(x, y, rows);
            if (best == null || overlap < bestOverlap || overlap == bestOverlap && rows > best.rows) {
                best = new CharacterEffectsPlacement(x, y, rows);
                bestOverlap = overlap;
            }
        }
        if (best != null) return best;
        // Even a single row cannot fit outside the owner on this viewport.
        int rows = Math.min(count, Math.max(1, (height - 2 * MARGIN) / ROW_HEIGHT));
        return new CharacterEffectsPlacement(center, Math.max(0, Math.min(preferredY, height - rows * ROW_HEIGHT)), rows);
    }
}
