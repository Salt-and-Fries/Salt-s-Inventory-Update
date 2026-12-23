package com.salts_inventory_update.api.desktop;

import com.salts_inventory_update.internal.desktop.ItemSelections;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Wheel selection inside an item in a real menu slot. Register on both logical sides for
 * the exact item. Vanilla bundles retain their built-in behavior. Use an adapter only
 * for items whose native interaction already selects an entry by scrolling.
 *
 * <p>Core authorizes the slot and synchronizes the result. Do not send a packet, open
 * a menu, move items, or retain the player or stack. Reads must be side-effect free.
 * Selection may be mirrored on the client after its request is accepted for dispatch.
 */
public interface DesktopItemSelection {
    /** Number of currently selectable entries. Return zero to leave the wheel available. */
    int visibleCount(ItemStack stack);

    /** Current zero-based selection or -1. Some legacy items store this on the player. */
    int selectedIndex(Player player, ItemStack stack);

    /** Set the selection to an in-range index or -1 to clear. Only change selection state. */
    void select(Player player, ItemStack stack, int index);

    /** One adapter per item, registered under its owning integration. */
    static void register(Item item, DesktopItemSelection selection) {
        ItemSelections.register(item, selection);
    }
}
