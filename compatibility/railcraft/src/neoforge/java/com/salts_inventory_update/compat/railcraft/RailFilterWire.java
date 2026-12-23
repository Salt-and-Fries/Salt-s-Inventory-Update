package com.salts_inventory_update.compat.railcraft;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import mods.railcraft.network.to_server.SetFilterSlotMessage;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class RailFilterWire {
    private RailFilterWire() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, SetFilterSlotMessage.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                    var update = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                            SetFilterSlotMessage.STREAM_CODEC, context.data());
                    RailMenus.sample(context, update.slotIndex(), update.stack());
                });
    }
}
