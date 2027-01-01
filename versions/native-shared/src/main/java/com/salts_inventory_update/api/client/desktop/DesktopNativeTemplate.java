package com.salts_inventory_update.api.client.desktop;

import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/**
 * Explicit opt-in to Core's native host. Register through DesktopClientApi like any other definition.
 * Ordinary definition hooks add controls, artwork, overlays, input and lifecycle behavior to this base.
 */
public interface DesktopNativeTemplate<T extends AbstractContainerMenu,S> extends DesktopWindowDefinition<T,S> {
    @FunctionalInterface
    interface NativeScope extends AutoCloseable {
        @Override void close();
    }

    /**
     * Temporarily bind publisher state shared between screens. Core enters on the client thread
     * before native construction and initialization, resize, render, input, tick and removal.
     * Return null when no binding is needed. Otherwise restore the previous binding on close,
     * including nested calls. Roll back any partial change before throwing from this method.
     * The first call precedes creation of this template's desktop state.
     */
    default @Nullable NativeScope enterNativeScope(T menu) { return null; }

    /**
     * Prepare a final publisher action for a visible, authenticated menu on an
     * explicit user close (including a non-persistent workspace dismissal).
     * Return null for normal closing. Preparation must not change state.
     * The returned action runs at most once, in this menu's native input scope,
     * after earlier inventory actions settle and before cleanup and the close
     * packet. Send one native operation only. Do not close or replace the screen.
     * Hiding, replacement, loss of authority or teardown cancels a waiting action.
     * Use closed() for unconditional resource cleanup.
     */
    default @Nullable Runnable userCloseAction(T menu) { return null; }

    /**
     * Opt in a publisher's action glyph beside a carried stack. Core replays the
     * captured tooltip only if every component qualifies and the pointer is idle
     * over this window. Item details and normal hover text should return false.
     */
    default boolean isCarriedActionHint(ClientTooltipComponent component) { return false; }

    /** Opt in only when a browser handler accepts samples on this original
     * screen and its actions use the hosted menu's validated transport. */
    default boolean supportsGhostIngredients() { return false; }

    default DesktopNativeLayout nativeLayout(DesktopNativeContext<T,S> context) {
        return DesktopNativeLayout.automatic(context.nativeView().automaticBounds());
    }

    /**
     * Policy for an exterior native region on hosts that support hover retraction.
     * A strip up to two vanilla slot cells deep is a control rail by default.
     * Override for a fixed button or an unusually deep tab. Native popups are
     * separate and never retract with the host window.
     */
    default boolean canRetractNativeRegion(DesktopNativeContext<T,S> context, DesktopNativeRegion region) {
        return Math.min(region.source().width(), region.source().height()) <= 2 * 18;
    }
    /** Draw before native pixels. render() adds controls/artwork above the composed native regions and slots. */
    default void renderNativeUnderlay(DesktopRenderContext<T,S> context) { }
    /**
     * Position a real slot's 18 by 18 cell within custom artwork. The native
     * screen has already positioned any dynamic cells. Do not mutate the menu.
     * Override slotAt as well when the item's entire well is interactive.
     */
    default DesktopWindowBounds nativeSlotBounds(int menuSlotId, DesktopWindowBounds cell) { return cell; }
    /** False replaces only this real cell's captured background with the standard SIU slot frame. */
    default boolean nativeSlotBackground(DesktopNativeContext<T,S> context,int menuSlotId) { return true; }
    /**
     * Opt in individual player cells when they are part of this tool's purpose
     * (for example, selecting inventory slots as tool sources). The original
     * menu still handles each click. Ordinary templates omit player inventory.
     */
    default boolean retainPlayerSlot(DesktopNativeContext<T,S> context,int menuSlotId) { return false; }
}
