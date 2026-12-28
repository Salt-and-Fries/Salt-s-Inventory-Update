package com.salts_inventory_update.compat.ironslib;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.ResourceIds;
import java.nio.ByteBuffer;
import io.redspace.ironslib.transmog.block.transmog_table.TransmogTableMenu;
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
        var data = ByteBuffer.wrap(context.data());
        // Only ApplyTransmogPacket (discriminator 1), this menu's VarInt id and a single color.
        if (data.remaining() < 6 || data.get() != 1 || !matchesMenu(data, table.containerId)) {
            context.reject("Invalid Iron's Lib transmog request");
            return;
        }
        if (table.applySelectedTransmog(player, data.getInt())) context.broadcastChanges();
    }

    private static boolean matchesMenu(ByteBuffer data, int id) {
        while ((id & ~127) != 0) {
            if (!data.hasRemaining() || data.get() != (byte) (id | 128)) return false;
            id >>>= 7;
        }
        return data.remaining() == 5 && data.get() == id;
    }
}
