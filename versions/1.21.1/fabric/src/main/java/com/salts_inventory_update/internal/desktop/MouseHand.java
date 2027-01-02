package com.salts_inventory_update.internal.desktop;

import net.minecraft.world.entity.player.Player;

/** A temporary view of the real menu cursor. No second stack or invalid selected-slot index. */
public interface MouseHand {
    boolean salts_inventory_update$mouseHand();
    void salts_inventory_update$mouseHand(boolean active);
    boolean salts_inventory_update$usingCursorItem();
    void salts_inventory_update$usingCursorItem(boolean using);

    /** Only direct main-hand item use lacks a stable slot for a new menu.
     * Block/entity interaction, the offhand and unrelated opens retain their
     * ordinary behavior even while the pointer carries an item. */
    static net.minecraft.world.InteractionResult use(Player player, net.minecraft.world.InteractionHand hand,
            java.util.function.Supplier<net.minecraft.world.InteractionResult> action) {
        if (hand != net.minecraft.world.InteractionHand.MAIN_HAND
                || !(PhysicalPlayerInventory.get(player) instanceof MouseHand cursor)
                || !cursor.salts_inventory_update$mouseHand() || player.inventoryMenu.getCarried().isEmpty())
            return action.get();
        boolean previous = cursor.salts_inventory_update$usingCursorItem();
        cursor.salts_inventory_update$usingCursorItem(true);
        try { return action.get(); }
        finally { cursor.salts_inventory_update$usingCursorItem(previous); }
    }

    static boolean usingItem(Player player) {
        return player != null && PhysicalPlayerInventory.get(player) instanceof MouseHand hand
            && hand.salts_inventory_update$usingCursorItem();
    }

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
