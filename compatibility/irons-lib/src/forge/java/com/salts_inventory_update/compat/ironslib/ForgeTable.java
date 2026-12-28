package com.salts_inventory_update.compat.ironslib;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import io.redspace.ironslib.transmog.block.transmog_table.TransmogTableMenu;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Iron's Lib 1.20.1 uses a SimpleChannel for Apply. Newer releases use ordinary menu buttons. */
public final class ForgeTable {
    private ForgeTable() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> register());
    }

    public static void initializeClient() {
        IronWindow.install(ForgeTable::register);
    }

    private static void register() {
        IronMenus.register(type -> DesktopServerApi.registerNativePayload(type, ResourceIds.of(IronMenus.MOD, "messages"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) ForgeTable::apply));
    }

    private static void apply(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        if (!(context.menu() instanceof TransmogTableMenu table) || !context.visible() || player.isSpectator()
                || table.containerId != context.sessionId() || DesktopSessions.activeNetworkMenu(player).orElse(null) != table
                || !table.stillValid(player)) return;
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            // Discriminator 1 is ApplyTransmogPacket. Never dispatch unrelated statue or attribute messages.
            if (data.readVarInt() != 1 || data.readVarInt() != table.containerId || data.readableBytes() != 4) {
                context.reject("Invalid Iron's Lib transmog request");
                return;
            }
            if (table.applySelectedTransmog(player, data.readInt())) context.broadcastChanges();
        } finally {
            data.release();
        }
    }
}
