package com.salts_inventory_update.compat.nativewindows;

import de.maxhenkel.easyvillagers.events.TradeCycleEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

final class VillagerVersion {
    static final Identifier SELECT = Identifier.tryParse("salts_inventory_compat:easy_villagers/select");
    static final Identifier CYCLE = Identifier.tryParse("salts_inventory_compat:easy_villagers/cycle");

    private VillagerVersion() {}

    static void cycle(ServerPlayer player) {
        TradeCycleEvents.onCycleTrades(player);
    }
}
