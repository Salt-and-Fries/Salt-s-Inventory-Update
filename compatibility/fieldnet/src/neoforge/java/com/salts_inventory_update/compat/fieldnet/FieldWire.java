package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import dev.su5ed.mffs.network.SetItemInSlotPacket;
import dev.su5ed.mffs.network.ToggleModePacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FieldWire {
    private FieldWire() {}

    static void install(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, SetItemInSlotPacket.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> FieldMenus.handle(context,
                        DesktopPayloadCodecs.decode(context.player().registryAccess(),
                                SetItemInSlotPacket.STREAM_CODEC, context.data())));
        DesktopServerApi.registerNativePayload(type, ToggleModePacket.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> FieldMenus.handle(context,
                        DesktopPayloadCodecs.decode(context.player().registryAccess(),
                                ToggleModePacket.STREAM_CODEC, context.data())));
    }
}
