package com.salts_inventory_update.api.desktop;

import com.salts_inventory_update.internal.desktop.ItemVariants;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;

/**
 * Scroll a registered family of interchangeable items with a modifier (1.20.1 and 1.21.1).
 * Unlike transient selections inside an item, this changes the item in the slot, on the server only.
 * A family must permit carrying the same count and custom data between every adjacent pair.
 */
public interface DesktopItemVariants {
    /** Queried on the client thread for a hovered family member. Respect the player's current binding. */
    boolean modifierHeld();

    /** Additional publisher restrictions on a real slot. Called on both sides. Do not mutate the menu. */
    boolean allows(Slot slot);

    /**
     * Register disjoint, ordered families on both logical sides after item registration.
     * Returns the member items for reserving a conflicting input with DesktopMouseFocus.
     * A downward scroll selects the next item. The last and first are adjacent.
     */
    static Set<Item> register(Collection<? extends List<Item>> families, DesktopItemVariants policy) {
        return ItemVariants.register(families, policy);
    }
}
