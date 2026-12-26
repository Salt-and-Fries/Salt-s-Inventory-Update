package com.salts_inventory_update.compat.ae2.server;

import com.salts_inventory_update.api.desktop.DesktopExternalItemSources;
import com.salts_inventory_update.compat.curios.CuriosEquipment;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** WTLib 15 passes a null inventory index when its locator resolves an equipped terminal. */
final class EquippedTerminal {
    static final String PROVIDER = "curios";

    private EquippedTerminal() {}

    static DesktopExternalItemSources.Lease acquire(ServerPlayer player, ItemStack source) {
        return CuriosEquipment.acquireIfEquipped(player, source);
    }
}
