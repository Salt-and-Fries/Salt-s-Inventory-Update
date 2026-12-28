package com.salts_inventory_update.compat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class SaltsInventoryCompatibilityFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        CompatibilityBootstrap.initializeClient();
        ShatterParticles.register();
        registerPendingShrinkScreen();
    }

    private static void registerPendingShrinkScreen() {
        // Shrink 2.1.1 queues its screen during common init but has no Fabric client
        // entrypoint to apply it. PolyLib clears the queue after registration.
        var loader = FabricLoader.getInstance();
        var shrink = loader.getModContainer("shrink");
        if (shrink.isEmpty() || !"2.1.1".equals(shrink.get().getMetadata().getVersion().getFriendlyString())
                || !loader.isModLoaded("polylib")) return;
        try {
            Class.forName("net.creeperhost.polylib.registry.PolyScreens").getMethod("flush").invoke(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Could not register Shrink's queued PolyLib screen", failure);
        }
    }
}
