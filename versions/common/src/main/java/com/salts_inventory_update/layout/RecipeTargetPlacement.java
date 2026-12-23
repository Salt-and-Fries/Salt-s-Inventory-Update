package com.salts_inventory_update.layout;

import com.salts_inventory_update.api.client.desktop.DesktopInsets;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.stream.Stream;

/** One-time spacing for the default right-hand recipe browser and its transfer target. */
public final class RecipeTargetPlacement {
    private RecipeTargetPlacement() {}

    /** Both footprints include tabs. Return zero when sliding left would create a new obstruction. */
    public static int offset(DesktopWindowBounds target, DesktopWindowBounds browser,
                             int margin, int gap, Stream<DesktopWindowBounds> neighbors) {
        if (!overlaps(target, browser, 0)) return 0;
        long x = (long) browser.x() - gap - target.width();
        if (x < margin || x >= target.x()) return 0;
        var candidate = new DesktopWindowBounds((int) x, target.y(), target.width(), target.height());
        // A tall terminal can already overlap the centered inventory behind it.
        // Sliding left only adds coverage to the left of its old boundary. Keep
        // every previously exposed neighbor pixel and the terminal's own title
        // controls clear, even if that neighbor is above it in the stack.
        return neighbors.anyMatch(other -> overlaps(candidate, other, gap)
                && (other.x() < target.x() || other.y() < (long) target.y() + DesktopInsets.SALT.top()))
                ? 0 : candidate.x() - target.x();
    }

    private static boolean overlaps(DesktopWindowBounds first, DesktopWindowBounds second, int gap) {
        return first.x() < (long) second.x() + second.width() + gap
                && second.x() < (long) first.x() + first.width() + gap
                && first.y() < (long) second.y() + second.height() + gap
                && second.y() < (long) first.y() + first.height() + gap;
    }
}
