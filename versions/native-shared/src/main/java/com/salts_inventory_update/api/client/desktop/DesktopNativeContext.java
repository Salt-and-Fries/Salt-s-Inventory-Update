package com.salts_inventory_update.api.client.desktop;

import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;

/** Native geometry and ordinary public window context, using the consumer's state. */
public interface DesktopNativeContext<T,S> extends DesktopWindowContext<T,S> {
    DesktopNativeView nativeView();
    /**
     * Run one synchronous input action from another desktop control, such as a
     * recipe browser, against this native template. The supplied screen is the
     * original parent for native dialogs and must not be retained by the caller.
     * All targets require the client thread, the active desktop, a visible open
     * window and the same authenticated menu. Nested native callbacks, hidden
     * or replaced owners and ordinary non-template contexts cannot claim input.
     * Returns true if the callback ran. Server payload checks still apply.
     */
    boolean runNativeAction(Consumer<Screen> action);

    /** Inverse of the committed composition, including native scrolling and exterior controls. */
    default java.util.Optional<DesktopNativeLayout.Point> nativeSourceAt(double desktopX,double desktopY) {
        return java.util.Optional.empty();
    }
}
