package com.salts_inventory_update.platform;

import com.salts_inventory_update.platform.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import com.salts_inventory_update.platform.fabric.api.event.lifecycle.v1.ServerTickEvents;
import com.salts_inventory_update.platform.fabric.api.networking.v1.ForgeNetworking;
import com.salts_inventory_update.platform.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import com.salts_inventory_update.debug.DesktopDebug;

public final class ForgePlatform {
    private static boolean initialized;

    private ForgePlatform() {
    }

    public static void initialize() {
        if (initialized) {
            DesktopDebug.log("forge platform server hooks already initialized");
            return;
        }
        initialized = true;

        DesktopDebug.log("forge platform server hooks initializing dist={}", FMLEnvironment.dist);
        ForgeNetworking.initialize();
        MinecraftForge.EVENT_BUS.addListener(ServerTickEvents::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(ServerPlayConnectionEvents::onPlayerLoggedOut);
        MinecraftForge.EVENT_BUS.addListener(ServerLifecycleEvents::onServerStarting);
        DesktopDebug.log("forge platform server hooks registered");
    }

    public static void initializeClient(FMLJavaModLoadingContext context) {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            DesktopDebug.log("forge client hooks skipped dist={}", FMLEnvironment.dist);
            return;
        }

        ForgeClientPlatform.initialize(context);
    }
}
