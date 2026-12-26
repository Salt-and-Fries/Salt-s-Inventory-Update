package com.salts_inventory_update.api.client.desktop;

import net.minecraft.world.inventory.Slot;

/**
 * Optional on an original container screen whose wheel gesture uses a player
 * slot removed from its hosted layout. The slot belongs to that menu and
 * corresponds to the frontmost unlocked Inventory or hotbar cell. Core calls
 * the focused session, or the only visible session from Inventory, in its
 * authenticated native input scope. Use the normal publisher operation.
 */
@FunctionalInterface
public interface DesktopNativeInventoryScroll {
    /** Return false for ordinary scrolling so other handlers can still run. */
    boolean desktopInventoryScrolled(Slot slot, double horizontal, double vertical, boolean shiftDown);
}
