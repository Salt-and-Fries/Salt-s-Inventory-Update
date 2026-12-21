package com.salts_inventory_update.platform.fabric.api.client.command.v2;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;

public final class ClientCommandManager {
    private ClientCommandManager() {
    }

    public static LiteralArgumentBuilder<FabricClientCommandSource> literal(String literal) {
        return LiteralArgumentBuilder.literal(literal);
    }
}
