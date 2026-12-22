package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.compat.sophisticated.SophisticatedCoreCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackSettingsContainerMenu;
import net.p3pp3rf1y.sophisticatedbackpacks.network.SyncClientInfoPayload;

/** Apply publisher state in the authenticated menu's scope, including column and linked-item updates. */
final class SophisticatedBackpackClientState {
    private SophisticatedBackpackClientState() {}

    static void apply(Minecraft minecraft, AbstractContainerMenu menu, String channel, byte[] data) {
        var player = minecraft.player;
        if (player == null || !SyncClientInfoPayload.TYPE.id().toString().equals(channel)) return;
        var payload = SophisticatedCoreClientState.decode(minecraft, data, SyncClientInfoPayload.STREAM_CODEC);
        int index = payload.slotIndex();
        if (menu instanceof BackpackContainer backpack) {
            if (index < -1 || index >= Inventory.INVENTORY_SIZE || !backpack.canApplyClientInfo(index)) return;
        } else if (!(menu instanceof BackpackSettingsContainerMenu) || index != -1) {
            return;
        }
        // The handler compares current and new column counts to decide whether to rebuild slots.
        // Mutating the cached item wrapper first can hide that change from the menu.
        var saved = player.containerMenu;
        player.containerMenu = menu;
        try {
            SyncClientInfoPayload.handlePayload(payload, SophisticatedCoreCompat.officialPayloadContext(player));
        } finally {
            player.containerMenu = saved;
        }
    }
}
