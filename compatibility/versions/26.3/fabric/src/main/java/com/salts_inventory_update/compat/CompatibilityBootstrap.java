package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.ReviewedNativeWindows;

/** Resolves optional implementations only after the owning mod is present. */
public final class CompatibilityBootstrap {
    private CompatibilityBootstrap() { }
    public static void initializeCommon() {
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("create", "com.salts_inventory_update.compat.create.FlyMenus", "initialize");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("neovitae", "com.salts_inventory_update.compat.neovitae.VitaeMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.EvilMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeSessions", "initializeCommon");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenMachines", "initializeCommon");
            initialize("moderndynamics", "com.salts_inventory_update.compat.nativewindows.FlowMenus", "initializeCommon");
        }
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("techreborn", "com.salts_inventory_update.compat.techreborn.TechRebornWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("powah", "com.salts_inventory_update.compat.powah.PowahWindows", "initializeCommon");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeCommon");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeCommon");
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeCommon");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeCommon");
        initialize("cookingforblockheads", "com.salts_inventory_update.compat.nativewindows.KitchenSessions", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("securitycraft", "com.salts_inventory_update.compat.nativewindows.SecurityCraftMenus", "initializeCommon");
            initialize("dimstorage", "com.salts_inventory_update.compat.nativewindows.DimMenus", "initializeCommon");
        }
        initialize("quarryplus", "com.salts_inventory_update.compat.nativewindows.QuarryMenus", "initializeCommon");
        initialize("farmingforblockheads", "com.salts_inventory_update.compat.nativewindows.FarmMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("easy_villagers", "com.salts_inventory_update.compat.nativewindows.VillagerMenus", "initializeCommon");
            initialize("easy_piglins", "com.salts_inventory_update.compat.nativewindows.PiglinBarterer", "initializeCommon");
        }
        CompatibilityRegistrations.register("salts_inventory_compat", () -> ReviewedNativeWindows.initializeCommon());
        initialize("graveyard", "com.salts_inventory_update.compat.graveyard.OssuarySync", "initializeCommon");
        initialize("animal_feeding_trough", "com.salts_inventory_update.compat.feedingtrough.FeedingTroughIntegration", "initializeCommon");
        initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeCommon");
        initialize("toms_storage", "com.salts_inventory_update.compat.toms_storage.server.TomsStorageServerCompat", "initialize");
    }
    public static void initializeClient() {
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("jade", "com.salts_inventory_update.compat.nativewindows.AdvancedTooltips", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("create", "com.salts_inventory_update.compat.create.FlyScreens", "initialize");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("neovitae", "com.salts_inventory_update.compat.neovitae.VitaeWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.EvilClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeWindow", "initializeClient");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenClient", "initializeClient");
            initialize("moderndynamics", "com.salts_inventory_update.compat.nativewindows.FlowWindow", "initializeClient");
        }
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize(DesktopEnvironment.isModLoaded("betteradvancedtooltips") ? "betteradvancedtooltips" : "jade",
                    "com.salts_inventory_update.compat.nativewindows.AdvancedTooltips", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("techreborn", "com.salts_inventory_update.compat.techreborn.TechRebornClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("powah", "com.salts_inventory_update.compat.powah.PowahClient", "initializeClient");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeClient");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeClient");
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeClient");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeClient");
        initialize("cookingforblockheads", "com.salts_inventory_update.compat.nativewindows.KitchenClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("securitycraft", "com.salts_inventory_update.compat.nativewindows.SecurityCraftWindows", "initializeClient");
            initialize("dimstorage", "com.salts_inventory_update.compat.nativewindows.DimWindow", "initializeClient");
        }
        initialize("quarryplus", "com.salts_inventory_update.compat.nativewindows.QuarryWindows", "initializeClient");
        initialize("farmingforblockheads", "com.salts_inventory_update.compat.nativewindows.FarmWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("easy_villagers", "com.salts_inventory_update.compat.nativewindows.VillagerWindows", "initializeClient");
            initialize("easy_piglins", "com.salts_inventory_update.compat.nativewindows.PiglinBarterer", "initializeClient");
        }
        CompatibilityRegistrations.register("salts_inventory_compat", () -> ReviewedNativeWindows.initializeClient());
        initialize("graveyard", "com.salts_inventory_update.compat.graveyard.GraveyardNativeUi", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("betterend", "com.salts_inventory_update.compat.betterend.BetterEndNativeUi", "initialize");
        initialize("runes", "com.salts_inventory_update.compat.runes.RunesNativeUi", "initialize");
        initialize("barteringstation", "com.salts_inventory_update.compat.barteringstation.BarteringStationNativeUi", "initialize");
        initialize("farmersdelight", "com.salts_inventory_update.compat.farmersdelight.FarmersDelightNativeUi", "initialize");
        initialize("betterarcheology", "com.salts_inventory_update.compat.betterarcheology.BetterArcheologyNativeUi", "initialize");
        initialize("alloyed", "com.salts_inventory_update.compat.alloyed.AlloyedNativeUi", "initialize");
        initialize("animal_feeding_trough", "com.salts_inventory_update.compat.feedingtrough.FeedingTroughClientIntegration", "initialize");
        initialize("netherchested", "com.salts_inventory_update.compat.netherchested.NetherChestedNativeUi", "initialize");
        initialize("backslot", "com.salts_inventory_update.compat.backslot.BackSlotIntegration", "initializeClient");
        initialize("libz", "com.salts_inventory_update.compat.libz.LibzCharacterTabs", "initializeClient");
        initialize("nutritionz", "com.salts_inventory_update.compat.libz.LibzCharacterTabs", "initializeClient");
        initialize("raised", "com.salts_inventory_update.compat.raised.RaisedHudIntegration", "initialize");
        initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeClient");
        initialize("toms_storage", "com.salts_inventory_update.compat.toms_storage.client.TomsStorageClientCompat", "initialize");
    }
    public static void initialize(String modId, String implementation, String method) {
        CompatibilityRegistrations.initialize(modId, implementation, method, DesktopEnvironment::isModLoaded);
    }
}
