package com.salts_inventory_update.layout;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;

/** Position of the recipe page. The category tabs extend to the left of x. */
public record RecipeBookPosition(int x, int y) {
    public static final int WIDTH = 147;
    public static final int HEIGHT = 166;
    public static final int TABS = 30;
    private static final int GAP = 4;
    private static final int FOOTPRINT = TABS + WIDTH;

    public static RecipeBookPosition external(int left, int anchorY) {
        return new RecipeBookPosition(left - WIDTH - GAP, anchorY);
    }

    /** Keep the original side preference. Slide out around a wider inventory directly below
     * a compact machine, without moving either window or covering the recipe browser tabs. */
    public static RecipeBookPosition fit(DesktopWindowBounds owner, int anchorX, int anchorY, int width, int height,
            DesktopWindowBounds inventory, DesktopWindowBounds browser) {
        int bestX = Math.max(0, Math.min(owner.x() - FOOTPRINT - GAP, width - FOOTPRINT));
        int bestY = Math.max(0, Math.min(anchorY, height - HEIGHT));
        int leastOverlap = Integer.MAX_VALUE;
        for (int side = 0; side < 4; side++) {
            int x = side == 0 ? owner.x() - FOOTPRINT - GAP : side == 1 ? owner.x() + owner.width() + GAP : anchorX;
            int y = side == 2 ? owner.y() - HEIGHT - GAP : side == 3 ? owner.y() + owner.height() + GAP : anchorY;
            if (x < 0 || y < 0 || x + FOOTPRINT > width || y + HEIGHT > height) continue;
            int covered = overlap(x, y, inventory);
            int total = covered + overlap(x, y, browser);
            if (total == 0) return new RecipeBookPosition(x + TABS, y);
            if (total < leastOverlap) {
                bestX = x;
                bestY = y;
                leastOverlap = total;
            }
            if (covered == 0 || side >= 2) continue;
            int shifted = side == 0 ? inventory.x() - GAP - FOOTPRINT : inventory.x() + inventory.width() + GAP;
            if (shifted >= 0 && shifted + FOOTPRINT <= width && overlap(shifted, y, browser) == 0)
                return new RecipeBookPosition(shifted + TABS, y);
        }
        return new RecipeBookPosition(bestX + TABS, bestY);
    }

    private static int overlap(int x, int y, DesktopWindowBounds other) {
        if (other == null) return 0;
        int dx = Math.min(x + FOOTPRINT, other.x() + other.width()) - Math.max(x, other.x());
        int dy = Math.min(y + HEIGHT, other.y() + other.height()) - Math.max(y, other.y());
        return Math.max(0, dx) * Math.max(0, dy);
    }
}
