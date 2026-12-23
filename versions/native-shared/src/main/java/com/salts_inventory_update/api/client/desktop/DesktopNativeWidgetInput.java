package com.salts_inventory_update.api.client.desktop;

import java.util.List;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jspecify.annotations.Nullable;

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

    /**
     * Borrow the screen's own widget list for identity checks during a hosted
     * callback. Only widgets which need their native parent should be listed.
     * This may run on every hover. Return the existing list without copying it.
     */
    default List<? extends GuiEventListener> desktopWidgets() {
        return List.of();
    }

    /**
     * Resolve a listed widget's own container screen during its native input
     * or rendering callback. Returns null outside an active, visible session.
     * Never retain the result or use it to replace the global screen.
     */
    static @Nullable AbstractContainerScreen<?> hostedScreenFor(GuiEventListener widget) {
        return DesktopNativeOwner.screenFor(widget);
    }
}
