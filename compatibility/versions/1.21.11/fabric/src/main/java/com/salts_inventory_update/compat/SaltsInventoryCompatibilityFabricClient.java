package com.salts_inventory_update.compat;

import dev.architectury.registry.client.gui.MenuScreenRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.gigabit101.shrink.client.ShrinkScreen;
import net.gigabit101.shrink.init.ModContainers;

public final class SaltsInventoryCompatibilityFabricClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        CompatibilityBootstrap.initializeClient();
        // The 1.21.11 Fabric release reports this development version and ships an empty ModScreens.init().
        FabricLoader.getInstance().getModContainer("shrink")
                .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("2.0.1.9999"))
                .ifPresent(mod -> ShrinkRegistration.register());
    }

    private static final class ShrinkRegistration {
        static void register() {
            MenuScreenRegistry.registerScreenFactory(ModContainers.SHRINKING_DEVICE.get(), ShrinkScreen::create);
        }
    }
}
