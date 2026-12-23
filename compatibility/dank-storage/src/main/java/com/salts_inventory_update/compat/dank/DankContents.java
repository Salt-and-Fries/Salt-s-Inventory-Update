package com.salts_inventory_update.compat.dank;

import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** The tier and filter state used by both the menu synchronizer and the slot renderer. */
public interface DankContents {
    int siu$dankRows();
    ItemStack siu$dankGhost(int slot);

    default boolean siu$dankLocked(int slot) {
        return slot >= 0 && slot < siu$dankRows() * 9 && !siu$dankGhost(slot).isEmpty();
    }

    /** One snapshot per real menu. The publisher's ordinary menus keep their own transport. */
    default ItemStack[] siu$publishDankLocks(ServerPlayer player, ItemStack[] previous) {
        var menu = (AbstractContainerMenu) this;
        if (!DesktopSessions.hasOpenSessionMatching(player, open -> open == menu)) return null;
        int count = siu$dankRows() * 9;
        if (previous == null || previous.length != count) previous = new ItemStack[count];
        for (int slot = 0; slot < count; slot++) {
            var stack = siu$dankGhost(slot);
            var last = previous[slot];
            if (last == null ? stack.isEmpty() : ItemStack.matches(last, stack)) continue;
            if (DankWindows.sendGhost(player, menu.containerId, slot, stack)) previous[slot] = stack.copy();
        }
        return previous;
    }
}
