package com.salts_inventory_update.compat.curios;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import com.salts_inventory_update.compat.CompatibilityLog;

/** The optional native implementation is resolved only after its supported dependency is present. */
public final class CuriosCompatBootstrap {
    private CuriosCompatBootstrap() { }
    public static void initialize(IEventBus bus) {
        var mod = ModList.get().getModContainerById("curios");
        if (mod.isEmpty()) return;
        String version = mod.get().getModInfo().getVersion().toString();
        if (!version.equals("18.0.0-beta.2+26.4")) {
            CompatibilityLog.log("Curios desktop adapter supports 18.0.0-beta.2+26.4. Native UI retained for {}", version);
            return;
        }
        CuriosIntegration.register(bus);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() ->
            com.salts_inventory_update.compat.CompatibilityBootstrap.initialize("curios",
                "com.salts_inventory_update.compat.curios.CuriosIntegration", "initializeCommon")));
        bus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() ->
            com.salts_inventory_update.compat.CompatibilityBootstrap.initialize("curios",
                "com.salts_inventory_update.compat.curios.CuriosClientIntegration", "initialize")));
    }
}
