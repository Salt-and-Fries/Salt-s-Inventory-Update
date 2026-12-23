package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import edivad.dimstorage.menu.DimChestMenu;
import edivad.dimstorage.menu.DimTankMenu;
import edivad.dimstorage.network.to_server.UpdateDimChest;
import edivad.dimstorage.network.to_server.UpdateDimTank;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class DimUpdates {
    private DimUpdates() {}

    static void register(MenuType<AbstractContainerMenu> type, boolean chest) {
        var id = chest ? UpdateDimChest.TYPE.id() : UpdateDimTank.TYPE.id();
        DesktopServerApi.registerNativePayload(type, id, (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (chest && context.menu() instanceof DimChestMenu menu && menu.owner != null && menu.owner.canAccess(player)) {
                var packet = DesktopPayloadCodecs.decode(player.registryAccess(), UpdateDimChest.STREAM_CODEC, context.data());
                DimMenus.update(context, menu.owner, packet.pos(),
                        () -> UpdateDimChest.handle(packet, new ServerPayloadContext(player.connection, id)));
            } else if (!chest && context.menu() instanceof DimTankMenu menu && menu.owner != null && menu.owner.canAccess(player)) {
                var packet = DesktopPayloadCodecs.decode(player.registryAccess(), UpdateDimTank.STREAM_CODEC, context.data());
                DimMenus.update(context, menu.owner, packet.pos(),
                        () -> UpdateDimTank.handle(packet, new ServerPayloadContext(player.connection, id)));
            } else context.reject("Dimensional storage owner unavailable");
        });
    }
}
