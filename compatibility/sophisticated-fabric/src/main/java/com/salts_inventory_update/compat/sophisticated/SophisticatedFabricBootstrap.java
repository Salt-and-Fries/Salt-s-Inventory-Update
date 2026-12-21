package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;

/** Waits for Fabric's native registry and screen initializers before installing each optional adapter. */
public final class SophisticatedFabricBootstrap {
    private static final RegistrationSet<String> SCHEDULED = new RegistrationSet<>();
    private static final RegistrationSet<String> COMMON = new RegistrationSet<>();
    private static final RegistrationSet<String> CLIENT = new RegistrationSet<>();
    private SophisticatedFabricBootstrap() { }
    public static synchronized void initializeCommon() {
        if (!SCHEDULED.add("common")) return;
        DesktopEnvironment.onServerStarting(server -> registerCommon());
    }
    public static synchronized void initializeClient() {
        if (!SCHEDULED.add("client")) return;
        DesktopClientApi.onClientStarted(client -> {
            registerCommon();
            register(CLIENT, "sophisticatedcore", () -> SophisticatedCoreCompat.initializeClient());
            register(CLIENT, "sophisticatedbackpacks", () -> SophisticatedBackpacksCompat.initializeClient());
            register(CLIENT, "sophisticatedstorage", () -> SophisticatedStorageCompat.initializeClient());
        });
    }
    private static synchronized void registerCommon() {
        register(COMMON, "sophisticatedcore", () -> SophisticatedCoreCompat.initializeCommon());
        register(COMMON, "sophisticatedbackpacks", () -> SophisticatedBackpacksCompat.initializeCommon());
        register(COMMON, "sophisticatedstorage", () -> SophisticatedStorageCompat.initializeCommon());
    }
    private static void register(RegistrationSet<String> phase, String modId, Runnable action) {
        if (!DesktopEnvironment.isModLoaded(modId)) return;
        CompatibilityRegistrations.register(modId, () -> {
            if (phase.add(modId)) action.run();
        });
    }
}
