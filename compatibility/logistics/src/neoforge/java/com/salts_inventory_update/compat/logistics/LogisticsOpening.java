package com.salts_inventory_update.compat.logistics;

import net.minecraft.client.gui.screens.Screen;

final class LogisticsOpening {
    private LogisticsOpening() {}

    static void apply(Screen screen, Object update) {
        throw new IllegalArgumentException("Unexpected deferred Logistics Networks update");
    }
}
