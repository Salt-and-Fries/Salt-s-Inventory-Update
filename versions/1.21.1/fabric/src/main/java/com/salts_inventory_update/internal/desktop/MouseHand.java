package com.salts_inventory_update.internal.desktop;

import net.minecraft.world.entity.player.Player;

/** A temporary view of the real menu cursor. No second stack or invalid selected-slot index. */
public interface MouseHand {
    boolean salts_inventory_update$mouseHand();
    void salts_inventory_update$mouseHand(boolean active);

    static boolean active(Player player) {
        return player != null && PhysicalPlayerInventory.get(player) instanceof MouseHand hand
            && hand.salts_inventory_update$mouseHand();
    }

    static void set(Player player, boolean active) {
        if (PhysicalPlayerInventory.get(player) instanceof MouseHand hand) {
            hand.salts_inventory_update$mouseHand(active);
        }
    }
}
