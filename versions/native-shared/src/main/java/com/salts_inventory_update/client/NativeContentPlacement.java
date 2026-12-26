package com.salts_inventory_update.client;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.jspecify.annotations.Nullable;

/** Per-window placement displaced by the temporary expansion of native content. */
final class NativeContentPlacement {
    private @Nullable DesktopWindowBounds regular;

    void clear() {
        regular = null;
    }

    /** The caller still fits the returned position to the current viewport and exterior regions. */
    @Nullable DesktopWindowBounds resized(int oldX, int oldY, int oldWidth, int oldHeight,
            int x, int y, int width, int height) {
        if (regular != null) {
            if (width > regular.width() || height > regular.height()) return null;
            var prior = regular;
            clear();
            return prior;
        }
        if ((width > oldWidth || height > oldHeight) && (x != oldX || y != oldY))
            regular = new DesktopWindowBounds(oldX, oldY, oldWidth, oldHeight);
        return null;
    }
}
