package com.salts_inventory_update.compat;

import com.salts_inventory_update.compat.nativewindows.CropGuide;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

public final class SaltsInventoryCompatibilityFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CompatibilityBootstrap.initializeClient();
        if (CropGuide.missingReader()) {
            ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> CropGuide.append(stack, lines));
        }
    }
}
