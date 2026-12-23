package com.salts_inventory_update.api.client.desktop;

import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Explicit opt-in to Core's native host. Register through DesktopClientApi like any other definition.
 * Ordinary definition hooks add controls, artwork, overlays, input and lifecycle behavior to this base.
 */
public interface DesktopNativeTemplate<T extends AbstractContainerMenu,S> extends DesktopWindowDefinition<T,S> {
    /** Opt in only when a browser handler accepts samples on this original
     * screen and its actions use the hosted menu's validated transport. */
    default boolean supportsGhostIngredients() { return false; }

    default DesktopNativeLayout nativeLayout(DesktopNativeContext<T,S> context) {
        return DesktopNativeLayout.automatic(context.nativeView().automaticBounds());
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
