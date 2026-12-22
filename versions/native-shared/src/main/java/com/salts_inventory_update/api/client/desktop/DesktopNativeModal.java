package com.salts_inventory_update.api.client.desktop;

import org.jspecify.annotations.Nullable;

/** A modal drawn by the native screen over its own slots and controls. */
public interface DesktopNativeModal {
    /**
     * Bounds relative to the original menu origin, including the modal frame.
     * Return null while inactive. A visible modal owns pointer and keyboard input.
     */
    @Nullable DesktopWindowBounds desktopNativeModalBounds();
}
