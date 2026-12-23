package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.mininggadgets.common.network.data.ExtractUpgradePayload;
import com.direwolf20.mininggadgets.common.network.data.InsertUpgradePayload;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityNeoForge;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class MiningControls {
    private MiningControls() {}

    static void bindFilter(MenuType<AbstractContainerMenu> type) {
        MiningFilter.bind(type, SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS, true);
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS.bind(type);
        DesktopServerApi.registerNativePayload(type, InsertUpgradePayload.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var message = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    InsertUpgradePayload.STREAM_CODEC, context.data());
            MiningTable.insert(context, message.pos(), message.upgrade());
        });
        DesktopServerApi.registerNativePayload(type, ExtractUpgradePayload.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var message = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                    ExtractUpgradePayload.STREAM_CODEC, context.data());
            MiningTable.extract(context, message.pos(), message.upgrade());
        });
    }
}
