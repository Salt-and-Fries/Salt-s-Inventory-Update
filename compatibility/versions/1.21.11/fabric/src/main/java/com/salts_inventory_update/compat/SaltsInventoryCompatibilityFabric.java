package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import java.util.HashMap;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class SaltsInventoryCompatibilityFabric implements ModInitializer {
    @Override public void onInitialize() {
        CompatibilityBootstrap.initializeCommon();
        FabricLoader.getInstance().getModContainer("naturescompass")
                .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("1.21.11-2.5.0-fabric"))
                .ifPresent(mod -> DesktopEnvironment.onServerStarting(server -> initializeBiomeCosts()));
    }

    // 2.5.0's fresh-file path omits the empty map supplied by its JSON reader.
    // Wait for the publisher to finish loading saved values, before the first server-side use.
    private static void initializeBiomeCosts() {
        try {
            var field = Class.forName("com.chaosthedude.naturescompass.config.NaturesCompassConfig")
                    .getField("perBiomeXpLevels");
            if (field.get(null) == null) field.set(null, new HashMap<String, Integer>());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot restore Nature's Compass 2.5.0 biome costs", e);
        }
    }
}
