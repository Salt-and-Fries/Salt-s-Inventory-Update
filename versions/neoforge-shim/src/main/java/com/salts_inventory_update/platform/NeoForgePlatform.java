package com.salts_inventory_update.platform;

import com.salts_inventory_update.platform.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import com.salts_inventory_update.platform.fabric.api.event.lifecycle.v1.ServerTickEvents;
import com.salts_inventory_update.platform.fabric.api.networking.v1.PayloadTypeRegistry;
import com.salts_inventory_update.platform.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;

public final class NeoForgePlatform {
    private static boolean initialized;

    private NeoForgePlatform() {
    }

    public static void initialize(IEventBus modBus) {
        if (initialized) {
            return;
        }
        initialized = true;

        modBus.addListener(PayloadTypeRegistry::register);
        NeoForge.EVENT_BUS.addListener(ServerTickEvents::onEndServerTick);
        NeoForge.EVENT_BUS.addListener(ServerPlayConnectionEvents::onPlayerLoggedOut);
        NeoForge.EVENT_BUS.addListener(ServerLifecycleEvents::onServerStarting);
    }

    public static void initializeClient(IEventBus modBus, ModContainer container, Dist dist) {
        if (dist == Dist.CLIENT) {
            NeoForgeClientPlatform.initialize(modBus, container);
        }
    }
}
