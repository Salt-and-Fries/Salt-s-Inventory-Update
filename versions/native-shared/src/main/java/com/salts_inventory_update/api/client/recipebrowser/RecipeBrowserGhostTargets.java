package com.salts_inventory_update.api.client.recipebrowser;

import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/** Optional catalog drags to a native menu's own sample fields. A drag
 * represents an ingredient, never a real cursor stack or an item transfer. */
public interface RecipeBrowserGhostTargets extends RecipeBrowserAccess {
    /** A side-effect-free eligibility query on the client thread. */
    boolean offersGhost(AbstractContainerScreen<?> screen, RecipeBrowserEntry entry);

    /** Called once when dragging actually starts. Do not replace the active screen. */
    Optional<Drag> beginGhost(AbstractContainerScreen<?> screen, RecipeBrowserEntry entry);

    /** Absolute native screen pixels, before projection into a desktop window. */
    record Target(DesktopWindowBounds bounds, boolean highlight) { }

    interface Drag extends AutoCloseable {
        List<Target> targets();

        /**
         * Explicitly authorize a sample edit on a real inventory slot that also
         * supports a publisher-defined filter or lock. Require the exact handler
         * and slot type. This pure query never authorizes a stack transfer.
         */
        default boolean supportsSlotSample(Target target, Slot slot) { return false; }

        /** Recheck the destination before acting. Core supplies the menu's
         * normal live input scope. Server-side payload checks still apply. */
        void accept(Target target);

        /** Release provider state on every exit, including cancellation.
         * This is not an input callback and must not send menu actions. */
        @Override void close();
    }
}
