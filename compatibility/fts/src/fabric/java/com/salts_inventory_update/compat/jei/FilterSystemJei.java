package com.salts_inventory_update.compat.jei;

import com.salts_inventory_update.compat.ResourceIds;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;

/**
 * Fabric 20.0.1 ships its JEI plugin but omits the entrypoint. JEI loads
 * this entrypoint only on Fabric, leaving both dependencies optional.
 */
public final class FilterSystemJei implements IModPlugin {
    @Override public ResourceLocation getPluginUid() {
        return ResourceIds.of("salts_inventory_compat", "filter_system");
    }

    @Override public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        var loader = FabricLoader.getInstance();
        var filter = loader.getModContainer("ftbfiltersystem").orElse(null);
        if (filter == null || !"20.0.1".equals(filter.getMetadata().getVersion().getFriendlyString())) return;
        if (loader.getEntrypointContainers("jei_mod_plugin", IModPlugin.class).stream()
                .anyMatch(entry -> entry.getProvider().getMetadata().getId().equals("ftbfiltersystem"))) return;
        try {
            var plugin = Class.forName("dev.ftb.mods.ftbfiltersystem.integration.jei.JEIIntegration")
                    .asSubclass(IModPlugin.class).getConstructor().newInstance();
            plugin.registerGuiHandlers(registration);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot register the FTB Filter System 20.0.1 JEI handlers", failure);
        }
    }
}
