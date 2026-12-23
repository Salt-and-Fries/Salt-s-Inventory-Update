package com.salts_inventory_update.api.client.desktop;

import net.minecraft.client.gui.navigation.ScreenRectangle;

/**
 * Opts a mod's picture-in-picture render state into native desktop composition.
 * Implement this on the concrete state, directly or through a client mixin.
 * The host translates the original picture and intersects its scissor with
 * the current native region. Fully clipped pictures do not call the adapter.
 *
 * @param <T> the renderer's concrete picture-in-picture state type
 */
public interface DesktopNativePicture<T> {
    /**
     * Resolve the full, unclipped rectangle in native screen coordinates.
     * Override for renderers that submit local coordinates with a separate pose.
     */
    default ScreenRectangle desktopPictureBounds(ScreenRectangle raw) { return raw; }

    /**
     * Return a new instance of the same state type, retaining the original
     * model, pose and animation data. The two rectangles are in GUI pixels.
     *
     * @param area full destination rectangle before clipping
     * @param scissor visible part of the destination, including host clipping
     * @return a state carrying exactly the supplied rectangle and scissor
     */
    T moveDesktopPicture(ScreenRectangle area, ScreenRectangle scissor);
}
