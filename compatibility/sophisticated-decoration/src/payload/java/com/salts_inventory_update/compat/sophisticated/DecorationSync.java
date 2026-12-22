package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import java.util.function.BiPredicate;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedcore.network.SyncContainerClientDataPayload;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.DecorationTableMenu;

final class DecorationSync {
    private DecorationSync() {}

    static void register(MenuType<DecorationTableMenu> type, boolean nativeOpening,
                         BiPredicate<DecorationTableMenu, Integer> active) {
        DesktopServerPayloadHandler<DecorationTableMenu> handler = context -> {
            var menu = context.menu();
            if (!menu.stillValid(context.player())) return;
            var payload = DesktopPayloadCodecs.decode(context.player().registryAccess(),
                SyncContainerClientDataPayload.STREAM_CODEC, context.data());
            if (!DecorationAction.valid(payload.data(), slot -> active.test(menu, slot))) return;
            menu.handlePacket(payload.data());
            context.broadcastChanges();
        };
        var channel = SyncContainerClientDataPayload.TYPE.id();
        // The Fabric port uses its own menu writer and an explicit desktop factory.
        if (nativeOpening) DesktopServerApi.registerNativePayload(type, channel, handler);
        else DesktopServerApi.registerPayload(type, channel, handler);
    }
}
