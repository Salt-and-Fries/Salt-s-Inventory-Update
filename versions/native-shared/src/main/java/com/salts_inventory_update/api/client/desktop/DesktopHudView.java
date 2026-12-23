package com.salts_inventory_update.api.client.desktop;

import org.jspecify.annotations.Nullable;

/** Read-only access for an overlay rendering beside Salt's detached HUD.
 * Test the current client screen for this interface. Do not retain the screen
 * or the result between frames. Layout providers must use the layout supplied
 * to them instead of querying the screen recursively. */
public interface DesktopHudView {
    /** The current visible desktop's immutable layout, including provider
     * transforms. Returns null off the client thread, for an inactive screen
     * or while the hotbar is hosted inside a window. Hidden slots remain in
     * the snapshot with {@link DesktopHudSlot#visible()} set to false. */
    @Nullable DesktopHudLayout desktopHudLayout();
}
