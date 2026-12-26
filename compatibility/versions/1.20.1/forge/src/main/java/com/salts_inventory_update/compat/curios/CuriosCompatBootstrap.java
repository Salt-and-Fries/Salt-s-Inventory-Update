package com.salts_inventory_update.compat.curios;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import com.salts_inventory_update.compat.CompatibilityLog;

/** The optional native implementation is resolved only after its supported dependency is present. */
public final class CuriosCompatBootstrap {
    private static final String AETHER_RELEASE = "5.6.1+1.20.1";
    private static final String STANDALONE_RELEASE = "5.14.1+1.20.1";
    private static boolean originalLayout;
    private CuriosCompatBootstrap() { }
    static boolean originalLayout() { return originalLayout; }
    public static void initialize(IEventBus bus) {
        var mod = ModList.get().getModContainerById("curios");
        if (mod.isEmpty()) return;
        String version = mod.get().getModInfo().getVersion().toString();
        originalLayout = AETHER_RELEASE.equals(version);
        if (!originalLayout && !STANDALONE_RELEASE.equals(version)) {
            CompatibilityLog.log("Curios desktop adapter retains native UI for unsupported release {}", version);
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
