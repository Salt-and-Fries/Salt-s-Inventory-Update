package com.salts_inventory_update.api.client.desktop;

import org.jspecify.annotations.Nullable;

/** Opt in on a native screen whose cells can move independently of the menu,
 * for example when a secondary tool panel opens. Coordinates are relative
 * to the native image. Slot queries must be side-effect free. */
public interface DesktopNativeSlotGeometry {
    /** Return the full 18 by 18 cell, or null when the native view has no
     * position for this slot. Returning the supplied bounds keeps a fixed cell. */
    @Nullable DesktopWindowBounds desktopSlotBounds(int menuSlotId, DesktopWindowBounds original);

    /** Before measuring the native children and slots, position the screen's
     * controls for capture and report any floating panels outside Screen.children().
     * This may run repeatedly. Keep placement idempotent, leave the menu untouched
     * and return panels back-to-front with IDs outside the widget/ namespace. */
    default java.util.List<DesktopNativeView.Widget> prepareDesktopPanels() {
        return java.util.List.of();
    }

    /**
     * Project independent native panels after their owner has been measured. Each region must be
     * exterior, with a unique stable ID and a source clear of the ordinary native artwork.
     * The host paints these back-to-front above the owner and maps native slots and controls
     * through the same regions. Panel movement does not resize or reposition the owner.
     */
    default java.util.List<DesktopNativeRegion> desktopPopupRegions(DesktopWindowContext<?, ?> context,
                                                                  DesktopNativeLayout parent) {
        return java.util.List.of();
    }

    /** Ask the real screen to resolve overlapping widgets and slots. Return
     * a menu index or -1. The desktop still checks placement and eligibility. */
    int desktopSlotAt(double x, double y);

    /**
     * Opt in to a live sample widget with no menu slot. Return true only for
     * an exact visible, enabled widget rectangle in native image coordinates.
     * This query must not change state. Core also requires an opted-in
     * template, a matching recipe browser target, an unobstructed pointer and
     * a complete projection of the cell. Physical slots are never eligible.
     */
    default boolean desktopGhostWidget(DesktopWindowBounds bounds) { return false; }
}
