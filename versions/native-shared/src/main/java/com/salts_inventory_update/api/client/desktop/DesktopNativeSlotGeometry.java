package com.salts_inventory_update.api.client.desktop;

import org.jspecify.annotations.Nullable;

/** Opt in on a native screen whose cells can move independently of the menu,
 * for example when a secondary tool panel opens. Coordinates are relative
 * to the native image. Both queries must be side-effect free. */
public interface DesktopNativeSlotGeometry {
    /** Return the full 18 by 18 cell, or null when the native view has no
     * position for this slot. Returning the supplied bounds keeps a fixed cell. */
    @Nullable DesktopWindowBounds desktopSlotBounds(int menuSlotId, DesktopWindowBounds original);

    /** Additional widgets that position cells but aren't in Screen.children(),
     * such as floating tool panels. Use unique IDs outside the widget/ namespace
     * and native image coordinates. Return layers in back-to-front order. */
    default java.util.List<DesktopNativeView.Widget> desktopSlotPanels() {
        return java.util.List.of();
    }

    /** Ask the real screen to resolve overlapping widgets and slots. Return
     * a menu index or -1. The desktop still checks placement and eligibility. */
    int desktopSlotAt(double x, double y);
}
