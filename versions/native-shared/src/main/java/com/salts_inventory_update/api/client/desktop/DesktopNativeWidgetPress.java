package com.salts_inventory_update.api.client.desktop;

/** Implement on the original screen to host an upstream widget that would otherwise
 * push a separate screen. The callback runs in the owning menu's native input scope
 * so registered payloads use its authenticated session. Only explicit native
 * templates participate. The context exposes the template's state and committed
 * geometry, and is valid only during the callback. */
@FunctionalInterface
public interface DesktopNativeWidgetPress {
    /** Coordinates are in desktop GUI pixels. Return true only for a consumed press. */
    boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button);
}
