package com.salts_inventory_update.compat.nativewindows;

import net.minecraft.world.inventory.Slot;

/** Temporary slot selection when forwarding a translated click or wheel event. */
public interface NativeHoverOverride {
    Slot salts_inventory_compat$hoveredSlot();
    void salts_inventory_compat$hoveredSlot(Slot slot);
}
