package com.salts_inventory_update.compat.sophisticated.client;

import com.salts_inventory_update.compat.sophisticated.SophisticatedTank;
import com.salts_inventory_update.compat.sophisticated.TankUpdate;
import com.salts_inventory_update.compat.sophisticated.MountedBackpackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class SophisticatedHostedScreenPayloads {
    private SophisticatedHostedScreenPayloads() {
    }

    public static void apply(Minecraft minecraft, AbstractContainerMenu menu, ResourceLocation channel, byte[] data) {
        if (MountedBackpackInfo.CHANNEL.equals(channel.toString())) {
            if (minecraft.player != null) MountedBackpackInfo.apply(minecraft.player, menu,
                    SophisticatedCoreClientState.decode(minecraft, data, MountedBackpackInfo.codec()));
            return;
        }
        if (TankUpdate.CHANNEL.equals(channel.toString())) {
            SophisticatedTank.applyUpdate(menu, data);
            return;
        }
        switch (channel.getNamespace()) {
            case "sophisticatedcore" -> SophisticatedCoreClientState.apply(minecraft, menu, channel, data);
            case "sophisticatedbackpacks" -> SophisticatedBackpackClientState.apply(minecraft, menu, channel.toString(), data);
        }
    }
}
