package com.salts_inventory_update.api.client.desktop;

import java.util.Optional;

/** Read-only capture geometry for libraries that calculate their own pixel scissors.
 * Empty outside an active native-template render; do not retain it between frames. */
public record DesktopNativeRenderTarget(int pixelWidth, int pixelHeight, double guiScale) {
    /**
     * Translation in GUI units added to a native scissor by the desktop.
     * A library that reads already translated coordinates from the pose must
     * subtract this once before enabling its scissor. True selects the X axis.
     * Returns zero outside a native render or on targets without this offset.
     */
    public static int scissorOffset(boolean horizontal) {
        return com.salts_inventory_update.client.automatic.AutomaticNativeScope.nativeScissor(0, horizontal);
    }

    public static Optional<DesktopNativeRenderTarget> current() {
        return com.salts_inventory_update.client.automatic.AutomaticNativeScope.captureTarget();
    }
}
