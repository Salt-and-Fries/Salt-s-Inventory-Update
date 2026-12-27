package com.salts_inventory_update.api.client.desktop;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.inventory.Slot;

/**
 * Opt in on a native template when the publisher observes a player
 * Shift-click before delegating normal quick move. Runs synchronously
 * in the focused target's authenticated input scope. Never retain the
 * screen or slot, mutate stock, or send a second quick move.
 */
@FunctionalInterface
public interface DesktopNativeInventoryShiftClick {
    /** The original screen and its matching unlocked main inventory or hotbar slot. */
    void beforeInventoryShiftClick(Screen screen, Slot slot);
}
