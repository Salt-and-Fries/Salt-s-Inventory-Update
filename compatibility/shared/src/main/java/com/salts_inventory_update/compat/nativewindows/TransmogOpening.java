package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import net.minecraft.world.inventory.ResultContainer;

/** Identify the server-owned preview for the paired client menu reconstruction. */
final class TransmogOpening {
    static final String MENU = "com.hidoni.transmog.inventory.TransmogMenu";
    static final int OUTPUT = 3;

    private TransmogOpening() {}

    static void initialize() {
        // NeoForge defers menu entries until after mod construction.
        DesktopEnvironment.onServerStarting(server -> register());
    }

    private static synchronized void register() {
        var type = NativeMenuSupport.type("transmog:transmog");
        if (type == null || DesktopServerApi.findOpeningDataWriter(type) != null) return;
        DesktopServerApi.registerOpeningData(type, (player, menu, buffer) -> {
            boolean preview = menu.getClass().getName().equals(MENU) && menu.slots.size() > OUTPUT
                && menu.getSlot(OUTPUT).container instanceof ResultContainer;
            buffer.writeByte(preview ? OUTPUT : -1);
        });
    }
}
