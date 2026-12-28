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
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeSessions", "initializeCommon");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenMachines", "initializeCommon");
            initialize("framedblocks", "com.salts_inventory_update.compat.nativewindows.FramedMenus", "initializeCommon");
            initialize("playershells", "com.salts_inventory_update.compat.nativewindows.ShellMachines", "initializeCommon");
            initialize("moderndynamics", "com.salts_inventory_update.compat.nativewindows.FlowMenus", "initializeCommon");
            initialize("xycraft_machines", "com.salts_inventory_update.compat.nativewindows.XyMachines", "initializeCommon");
        }
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("apotheosis", "com.salts_inventory_update.compat.apotheosis.ApothMenus", "initializeCommon");
            initialize("irons_lib", "com.salts_inventory_update.compat.ironslib.IronMenus", "initializeCommon");
            initialize("irons_jewelry", "com.salts_inventory_update.compat.jewelry.JewelryMenu", "initializeCommon");
            initialize("apothic_enchanting", "com.salts_inventory_update.compat.apotheosis.ApothMenus", "initializeEnchanting");
        }
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("techreborn", "com.salts_inventory_update.compat.techreborn.TechRebornWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("powah", "com.salts_inventory_update.compat.powah.PowahWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("enderio", "com.salts_inventory_update.compat.enderio.EnderMachines", "initializeCommon");
        initialize("dankstorage", "com.salts_inventory_update.compat.dank.DankWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("oritech", "com.salts_inventory_update.compat.oritech.OritechMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("functionalstorage", "com.salts_inventory_update.compat.drawers.DrawerWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("industrialforegoing", "com.salts_inventory_update.compat.titanium.TitaniumWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("sushigocrafting", "com.salts_inventory_update.compat.titanium.TitaniumWindows", "initializeSushi");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("railcraft", "com.salts_inventory_update.compat.railcraft.RailMenus", "initializeCommon");
        initialize("refinedstorage", "com.salts_inventory_update.compat.refined.RefinedWindows", "initializeCommon");
        initialize("storagenetwork", "com.salts_inventory_update.compat.ssn.SsnWindows", "initializeCommon");
        initialize("immersive_aircraft", "com.salts_inventory_update.compat.aircraft.AircraftWindows", "initializeCommon");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeCommon");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.EvilMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("modularrouters", "com.salts_inventory_update.compat.modular.RouterMenus", "initializeCommon");
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeCommon");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeCommon");
        initialize("the_bumblezone", "com.salts_inventory_update.compat.bumblezone.BumblezoneWindows", "initializeCommon");
        initialize("cookingforblockheads", "com.salts_inventory_update.compat.nativewindows.KitchenSessions", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("securitycraft", "com.salts_inventory_update.compat.nativewindows.SecurityCraftMenus", "initializeCommon");
            initialize("dimstorage", "com.salts_inventory_update.compat.nativewindows.DimMenus", "initializeCommon");
        }
        initialize("quarryplus", "com.salts_inventory_update.compat.nativewindows.QuarryMenus", "initializeCommon");
        initialize("classicpipes", "com.salts_inventory_update.compat.nativewindows.ClassicPipeMenus", "initializeCommon");
        initialize("farmingforblockheads", "com.salts_inventory_update.compat.nativewindows.FarmMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("easy_villagers", "com.salts_inventory_update.compat.nativewindows.VillagerMenus", "initializeCommon");
            initialize("easy_piglins", "com.salts_inventory_update.compat.nativewindows.PiglinBarterer", "initializeCommon");
            initialize("mininggadgets", "com.salts_inventory_update.compat.nativewindows.GadgetMenus", "initializeMining");
            initialize("buildinggadgets2", "com.salts_inventory_update.compat.nativewindows.GadgetMenus", "initializeBuilding");
            initialize("laserio", "com.salts_inventory_update.compat.nativewindows.LaserMenus", "initializeCommon");
            initialize("justdirethings", "com.salts_inventory_update.compat.nativewindows.DireMenus", "initializeCommon");
            initialize("transfer_labels", "com.salts_inventory_update.compat.titanium.TransferLabelMenus", "initializeCommon");
            initialize("logisticsnetworks", "com.salts_inventory_update.compat.logistics.LogisticsMenus", "initializeCommon");
            initialize("extendedcrafting", "com.salts_inventory_update.compat.nativewindows.ExtendedCraftingMenus", "initializeCommon");
            initialize("mysticalagriculture", "com.salts_inventory_update.compat.nativewindows.MysticalMenus", "initializeCommon");
            initialize("mysticalautomation", "com.salts_inventory_update.compat.nativewindows.AutomationMenus", "initializeCommon");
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
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeWindow", "initializeClient");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenClient", "initializeClient");
            initialize("framedblocks", "com.salts_inventory_update.compat.nativewindows.FramedWindows", "initializeClient");
            initialize("playershells", "com.salts_inventory_update.compat.nativewindows.ShellWindows", "initializeClient");
            initialize("moderndynamics", "com.salts_inventory_update.compat.nativewindows.FlowWindow", "initializeClient");
            initialize("xycraft_machines", "com.salts_inventory_update.compat.nativewindows.XyWindow", "initializeClient");
        }
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("apotheosis", "com.salts_inventory_update.compat.apotheosis.ApothWindows", "initializeClient");
            initialize("irons_lib", "com.salts_inventory_update.compat.ironslib.IronWindow", "initializeClient");
            initialize("irons_jewelry", "com.salts_inventory_update.compat.jewelry.JewelryWindow", "initializeClient");
            initialize("apothic_enchanting", "com.salts_inventory_update.compat.apotheosis.ApothWindows", "initializeEnchanting");
        }
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("witchery", "com.salts_inventory_update.compat.nativewindows.WitcheryGraphics", "initialize");
            initialize(DesktopEnvironment.isModLoaded("betteradvancedtooltips") ? "betteradvancedtooltips" : "jade",
                    "com.salts_inventory_update.compat.nativewindows.AdvancedTooltips", "initialize");
            initialize("thaumaturge", "com.salts_inventory_update.compat.thaumaturge.InventoryScanning", "initialize");
        }
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("techreborn", "com.salts_inventory_update.compat.techreborn.TechRebornClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("powah", "com.salts_inventory_update.compat.powah.PowahClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("enderio", "com.salts_inventory_update.compat.enderio.EnderClient", "initializeClient");
        initialize("dankstorage", "com.salts_inventory_update.compat.dank.DankClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("oritech", "com.salts_inventory_update.compat.oritech.OritechWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("functionalstorage", "com.salts_inventory_update.compat.drawers.DrawerClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("industrialforegoing", "com.salts_inventory_update.compat.titanium.IndustrialClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("sushigocrafting", "com.salts_inventory_update.compat.titanium.SushiClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("railcraft", "com.salts_inventory_update.compat.railcraft.RailWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("hostilenetworks", "com.salts_inventory_update.compat.neural.NeuralClient", "initializeClient");
        initialize("refinedstorage", "com.salts_inventory_update.compat.refined.RefinedClient", "initializeClient");
        initialize("storagenetwork", "com.salts_inventory_update.compat.ssn.SsnClient", "initializeClient");
        initialize("immersive_aircraft", "com.salts_inventory_update.compat.aircraft.AircraftWindows", "initializeClient");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeClient");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("mffs", "com.salts_inventory_update.compat.fieldnet.FieldWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("little_big_redstone", "com.salts_inventory_update.compat.circuitry.LogicWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("routers", "com.salts_inventory_update.compat.fieldnet.BblWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("routers", "com.salts_inventory_update.compat.fieldnet.ManagerWindow", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.EvilClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("modularrouters", "com.salts_inventory_update.compat.modular.RouterClient", "initializeClient");
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeClient");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeClient");
        initialize("the_bumblezone", "com.salts_inventory_update.compat.bumblezone.BumblezoneWindows", "initializeClient");
        initialize("cookingforblockheads", "com.salts_inventory_update.compat.nativewindows.KitchenClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("securitycraft", "com.salts_inventory_update.compat.nativewindows.SecurityCraftWindows", "initializeClient");
            initialize("dimstorage", "com.salts_inventory_update.compat.nativewindows.DimWindow", "initializeClient");
        }
        initialize("quarryplus", "com.salts_inventory_update.compat.nativewindows.QuarryWindows", "initializeClient");
        initialize("classicpipes", "com.salts_inventory_update.compat.nativewindows.ClassicPipeWindows", "initializeClient");
        initialize("farmingforblockheads", "com.salts_inventory_update.compat.nativewindows.FarmWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("easy_villagers", "com.salts_inventory_update.compat.nativewindows.VillagerWindows", "initializeClient");
            initialize("easy_piglins", "com.salts_inventory_update.compat.nativewindows.PiglinBarterer", "initializeClient");
            initialize("mininggadgets", "com.salts_inventory_update.compat.nativewindows.GadgetWindows", "initializeMining");
            initialize("buildinggadgets2", "com.salts_inventory_update.compat.nativewindows.GadgetWindows", "initializeBuilding");
            initialize("laserio", "com.salts_inventory_update.compat.nativewindows.LaserWindows", "initializeClient");
            initialize("justdirethings", "com.salts_inventory_update.compat.nativewindows.DireWindows", "initializeClient");
            initialize("transfer_labels", "com.salts_inventory_update.compat.titanium.TransferLabelClient", "initializeClient");
            initialize("logisticsnetworks", "com.salts_inventory_update.compat.logistics.LogisticsWindows", "initializeClient");
            initialize("gateways", "com.salts_inventory_update.compat.nativewindows.GatePearlFocus", "initializeClient");
            initialize("cucumber", "com.salts_inventory_update.compat.nativewindows.CucumberFocus", "initializeClient");
            initialize("extendedcrafting", "com.salts_inventory_update.compat.nativewindows.ExtendedCraftingWindows", "initializeClient");
            initialize("mysticalagriculture", "com.salts_inventory_update.compat.nativewindows.MysticalWindows", "initializeClient");
            initialize("mysticalautomation", "com.salts_inventory_update.compat.nativewindows.AutomationWindows", "initializeClient");
        }
        CompatibilityRegistrations.register("salts_inventory_compat", () -> ReviewedNativeWindows.initializeClient());
        initialize("graveyard", "com.salts_inventory_update.compat.graveyard.GraveyardNativeUi", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("betterend", "com.salts_inventory_update.compat.betterend.BetterEndNativeUi", "initialize");
        initialize("runes", "com.salts_inventory_update.compat.runes.RunesNativeUi", "initialize");
        initialize("barteringstation", "com.salts_inventory_update.compat.barteringstation.BarteringStationNativeUi", "initialize");
        initialize("alloy-forgery", "com.salts_inventory_update.compat.alloyforgery.AlloyForgeryNativeUi", "initialize");
        initialize("farmersdelight", "com.salts_inventory_update.compat.farmersdelight.FarmersDelightNativeUi", "initialize");
        initialize("betterarcheology", "com.salts_inventory_update.compat.betterarcheology.BetterArcheologyNativeUi", "initialize");
        initialize("illagerinvasion", "com.salts_inventory_update.compat.illagerinvasion.IllagerInvasionNativeUi", "initialize");
        initialize("sawmill", "com.salts_inventory_update.compat.sawmill.SawmillNativeUi", "initialize");
        initialize("alloyed", "com.salts_inventory_update.compat.alloyed.AlloyedNativeUi", "initialize");
        initialize("animal_feeding_trough", "com.salts_inventory_update.compat.feedingtrough.FeedingTroughClientIntegration", "initialize");
        initialize("netherchested", "com.salts_inventory_update.compat.netherchested.NetherChestedNativeUi", "initialize");
        initialize("raised", "com.salts_inventory_update.compat.raised.RaisedHudIntegration", "initialize");
        initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeClient");
        initialize("toms_storage", "com.salts_inventory_update.compat.toms_storage.client.TomsStorageClientCompat", "initialize");
    }
    public static void initialize(String modId, String implementation, String method) {
        CompatibilityRegistrations.initialize(modId, implementation, method, DesktopEnvironment::isModLoaded);
    }
}
