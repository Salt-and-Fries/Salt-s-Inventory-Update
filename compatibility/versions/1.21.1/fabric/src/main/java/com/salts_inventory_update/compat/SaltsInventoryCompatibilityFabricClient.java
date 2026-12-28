package com.salts_inventory_update.compat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.loader.api.FabricLoader;

public final class SaltsInventoryCompatibilityFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        CompatibilityBootstrap.initializeClient();
        CorgiNotice.register();
        if (FabricLoader.getInstance().getModContainer("artifacts")
                .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("13.2.4")).isPresent()) {
            ItemTooltipCallback.EVENT.register((stack, context, flags, lines) -> ArtifactToggle.append(stack, lines));
        }
    }
}
