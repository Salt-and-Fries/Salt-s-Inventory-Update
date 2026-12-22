package com.salts_inventory_update.compat.sophisticated.client;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class SophisticatedHostedScreenPayloads {
    private SophisticatedHostedScreenPayloads() {
    }

    public static void apply(Minecraft minecraft, AbstractContainerMenu menu, Identifier channel, byte[] data) {
        switch (channel.getNamespace()) {
            case "sophisticatedcore" -> SophisticatedCoreClientState.apply(minecraft, menu, channel, data);
            case "sophisticatedbackpacks" -> SophisticatedBackpackClientState.apply(minecraft, menu, channel.toString(), data);
        }
    }
}
