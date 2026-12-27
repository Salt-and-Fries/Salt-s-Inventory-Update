package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.core.network.serverbound.FillCraftingGridFromRecipePacket;
import appeng.core.network.serverbound.InventoryActionPacket;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.compat.ae2.menu.MenuPacketScope;
import com.salts_inventory_update.compat.recipebrowser.NativeRecipeMenu;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** AE2's crafting and pattern helpers send straight to NeoForge, outside AEBaseMenu. */
public final class RecipePackets {
    private RecipePackets() {}

    public static boolean route(CustomPacketPayload packet) {
        if (!(MenuPacketScope.current() instanceof AEBaseMenu menu)
                || !(menu instanceof NativeRecipeMenu.Network) || menu.desktopSyncId() == null) return false;
        if (packet instanceof FillCraftingGridFromRecipePacket fill) menu.sendPacketToServer(fill);
        else if (packet instanceof InventoryActionPacket action) menu.sendPacketToServer(action);
        else return false;
        return true;
    }
}
