package com.salts_inventory_update.compat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;

public final class SaltsInventoryCompatibilityFabric implements ModInitializer {
    @Override public void onInitialize() {
        CompatibilityBootstrap.initializeCommon();
        FabricLoader.getInstance().getModContainer("iron-jetpacks")
                .filter(mod -> mod.getMetadata().getVersion().getFriendlyString().equals("0.4.7"))
                .ifPresent(mod -> registerJetpacksTab());
    }

    // This port constructs a complete FabricItemGroup but never publishes it.
    // Register that instance while registries are writable, before search indexes are built.
    private static void registerJetpacksTab() {
        var tabs = BuiltInRegistries.CREATIVE_MODE_TAB;
        var key = ResourceIds.of("iron-jetpacks", "iron-jetpacks");
        if (tabs.containsKey(key)) return;
        try {
            var owner = Class.forName("com.blakebr0.ironjetpacks.IronJetpacks");
            var tab = (CreativeModeTab) owner.getField("ITEM_GROUP").get(null);
            if (tabs.getKey(tab) == null) Registry.register(tabs, key, tab);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot access the Iron Jetpacks 0.4.7 item group", failure);
        }
    }
}
