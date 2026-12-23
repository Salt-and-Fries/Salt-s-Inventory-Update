package com.salts_inventory_update.compat.rftools;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** The source card stays in the real hotbar and cannot be moved while editing it. */
public final class LockedCardSlot extends Slot {
    public LockedCardSlot(Player player, int index, int x, int y) {
        super(player.getInventory(), index, x, y);
    }

    @Override public boolean mayPickup(Player player) { return false; }
    @Override public boolean mayPlace(ItemStack stack) { return false; }
}
