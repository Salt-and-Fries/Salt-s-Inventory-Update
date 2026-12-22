package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import net.minecraft.world.inventory.ResultContainer;

/** Identify the server-owned preview for the paired client menu reconstruction. */
final class TransmogOpening {
    static final String MENU = "com.hidoni.transmog.inventory.TransmogMenu";
    static final int OUTPUT = 3;

    private TransmogOpening() {}

    static void initialize() {
        var type = NativeMenuSupport.type("transmog:transmog");
        if (type == null) return;
        DesktopServerApi.registerOpeningData(type, (player, menu, buffer) -> {
            boolean preview = menu.getClass().getName().equals(MENU) && menu.slots.size() > OUTPUT
                && menu.getSlot(OUTPUT).container instanceof ResultContainer;
            buffer.writeByte(preview ? OUTPUT : -1);
        });
    }
}
