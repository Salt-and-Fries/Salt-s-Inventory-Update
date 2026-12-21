package com.salts_inventory_update.api.integration;

import java.util.function.Consumer;
import net.minecraft.server.MinecraftServer;

/** Loader-neutral integration lifecycle. Client hooks live in DesktopClientApi. */
public final class DesktopEnvironment {
    private DesktopEnvironment() { }
    /** Whether the user's detailed console logging or development diagnostics are enabled. */
    public static boolean diagnosticsEnabled() { return com.salts_inventory_update.debug.DesktopDebug.enabled(); }
    public static boolean traceDiagnosticsEnabled() { return com.salts_inventory_update.debug.DesktopDebug.traceEnabled(); }
    public static boolean isModLoaded(String id) {
        return com.salts_inventory_update.platform.loader.api.FabricLoader.getInstance().isModLoaded(id);
    }
    public static DesktopSubscription onServerStarting(Consumer<MinecraftServer> action) {
        return com.salts_inventory_update.integration.DesktopIntegrationBootstrap.SERVER_STARTING.subscribe(action);
    }
    /** Undo local bookkeeping if the current integration aborts. Outside registration this does nothing. */
    public static void onRegistrationRollback(Runnable action) {
        com.salts_inventory_update.integration.DesktopRegistrationScope.onRollback(java.util.Objects.requireNonNull(action));
    }
    /** A nested registration commits with its parent. Unrelated integrations stay independent. */
    public static void registerIntegration(String owner, Runnable action) {
        com.salts_inventory_update.integration.DesktopRegistrationScope.run(owner, action);
    }
}
