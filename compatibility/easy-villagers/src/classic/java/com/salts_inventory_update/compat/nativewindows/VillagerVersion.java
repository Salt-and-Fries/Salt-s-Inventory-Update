package com.salts_inventory_update.compat.nativewindows;

import de.maxhenkel.easyvillagers.events.GuiEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

final class VillagerVersion {
    static final ResourceLocation SELECT = ResourceLocation.tryParse("salts_inventory_compat:easy_villagers/select");
    static final ResourceLocation CYCLE = ResourceLocation.tryParse("salts_inventory_compat:easy_villagers/cycle");

    private VillagerVersion() {}

    static void cycle(ServerPlayer player) {
        GuiEvents.onCycleTrades(player);
    }
}
