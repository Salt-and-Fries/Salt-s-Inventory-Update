package com.salts_inventory_update.api.client.desktop;

/** Implement on the original screen for widgets that open a separate screen
 * or lose wheel events in container handlers. Each callback runs in the owning menu's native input scope
 * so registered payloads use its authenticated session. Only explicit native
 * templates participate. The context exposes the template's state and committed
 * geometry, and is valid only during the callback. */
@FunctionalInterface
public interface DesktopNativeWidgetInput {
    /** Coordinates are in desktop GUI pixels. Return true only for a consumed press. */
    boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button);

    /** Use desktop coordinates and the original wheel deltas. Return false to continue normal scrolling. */
    default boolean desktopWidgetScrolled(DesktopNativeContext<?, ?> context, double x, double y,
                                          double horizontal, double vertical) {
        return false;
    }
}
