package com.salts_inventory_update.internal.desktop;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

/** One position in the backing storage, even when several menus expose it through wrappers. */
public record PhysicalSlotKey(Object owner, int index) {
    public static PhysicalSlotKey of(AbstractContainerMenu menu, Slot slot) {
        return new PhysicalSlotKey(DesktopMenuBindings.physicalOwner(menu, slot),
            DesktopMenuBindings.physicalIndex(menu, slot));
    }

    @Override public boolean equals(Object other) {
        return other instanceof PhysicalSlotKey key && owner == key.owner && index == key.index;
    }

    @Override public int hashCode() {
        return 31 * System.identityHashCode(owner) + index;
    }
}
