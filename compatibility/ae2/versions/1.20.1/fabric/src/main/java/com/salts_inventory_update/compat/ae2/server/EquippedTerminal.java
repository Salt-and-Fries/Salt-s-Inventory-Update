package com.salts_inventory_update.compat.ae2.server;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.nativewindows.TrinketItemSources;
import dev.emi.trinkets.TrinketSlot;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** WTLib 15 passes a null inventory index when its locator resolves an equipped terminal. */
final class EquippedTerminal {
    static final String PROVIDER = "trinkets";

    private EquippedTerminal() {}

    static DesktopExternalItemSources.Lease acquire(ServerPlayer player, ItemStack source) {
        if (source.isEmpty()) return null;
        for (var slot : player.inventoryMenu.slots) {
            if (slot instanceof TrinketSlot && slot.getItem() == source) {
                return TrinketItemSources.acquire(player, slot, source, () -> !source.isEmpty()
                        && player.inventoryMenu.slots.contains(slot));
            }
        }
        return null;
    }
}
