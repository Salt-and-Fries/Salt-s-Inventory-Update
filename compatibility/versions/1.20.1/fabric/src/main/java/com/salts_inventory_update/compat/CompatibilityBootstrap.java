package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.ReviewedNativeWindows;

/** Resolves optional implementations only after the owning mod is present. */
public final class CompatibilityBootstrap {
    private CompatibilityBootstrap() { }
    public static void initializeCommon() {
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeSessions", "initializeCommon");
            initialize("framedblocks", "com.salts_inventory_update.compat.nativewindows.FramedMenus", "initializeCommon");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenMachines", "initializeCommon");
            initialize("bigreactors", "com.salts_inventory_update.compat.reactors.ExtremeMenus", "initializeCommon");
            initialize("envirocore", "com.salts_inventory_update.compat.enviro.EnviroMenus", "initializeCommon");
            initialize("draconicevolution", "com.salts_inventory_update.compat.draconic.DraconicMachines", "initializeCommon");
            initialize("xycraft_machines", "com.salts_inventory_update.compat.nativewindows.XyMachines", "initializeCommon");
        }
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("apotheosis", "com.salts_inventory_update.compat.apotheosis.ApothMenus", "initializeCommon");
            initialize("irons_lib", "com.salts_inventory_update.compat.ironslib.ForgeTable", "initializeCommon");
        }
        initialize("techreborn", "com.salts_inventory_update.compat.techreborn.TechRebornWindows", "initializeCommon");
        initialize("ad_astra", "com.salts_inventory_update.compat.adastra.AdAstraWindows", "initializeCommon");
        initialize("kibe", "com.salts_inventory_update.compat.kibe.KibeWindows", "initializeCommon");
        initialize("powah", "com.salts_inventory_update.compat.powah.PowahWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("enderio", "com.salts_inventory_update.compat.enderio.ForgeMachines", "initializeCommon");
        initialize("dankstorage", "com.salts_inventory_update.compat.dank.DankWindows", "initializeCommon");
        initialize("redstonepen", "com.salts_inventory_update.compat.nativewindows.PenSessions", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("functionalstorage", "com.salts_inventory_update.compat.drawers.DrawerWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("mekanism", "com.salts_inventory_update.compat.mekanism.MekanismMachines", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("industrialforegoing", "com.salts_inventory_update.compat.titanium.TitaniumWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("sushigocrafting", "com.salts_inventory_update.compat.titanium.TitaniumWindows", "initializeSushi");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("refinedstorage", "com.salts_inventory_update.compat.refined.ClassicWindows", "initializeCommon");
        initialize("storagenetwork", "com.salts_inventory_update.compat.ssn.SsnWindows", "initializeCommon");
        initialize("zenith", "com.salts_inventory_update.compat.zenith.ZenithWindows", "initializeCommon");
        initialize("aether", "com.salts_inventory_update.compat.aether.AetherWindows", "initializeCommon");
        initialize("enchanted", "com.salts_inventory_update.compat.enchanted.EnchantedWindows", "initializeCommon");
        initialize("quark", "com.salts_inventory_update.compat.quark.QuarkWindows", "initializeCommon");
        initialize("modern_industrialization", "com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationWindows", "initializeCommon");
        initialize("blue_skies", "com.salts_inventory_update.compat.blueskies.BlueSkiesIntegration", "initializeCommon");
        initialize("minecells", "com.salts_inventory_update.compat.minecells.MineCellsWindows", "initializeCommon");
        initialize("prominentbase", "com.salts_inventory_update.compat.prominent.ProminentWindows", "initializeCommon");
        initialize("prominentbase", "com.salts_inventory_update.compat.prominent.ProminentShopWindows", "initializeCommon");
        initialize("cataclysm", "com.salts_inventory_update.compat.cataclysm.WeaponFusionWindows", "initializeCommon");
        initialize("alexsmobs", "com.salts_inventory_update.compat.alexsmobs.TransmutationWindows", "initializeCommon");
        initialize("immersive_aircraft", "com.salts_inventory_update.compat.aircraft.AircraftWindows", "initializeCommon");
        initialize("accessories", "com.salts_inventory_update.compat.accessories.AccessoriesIntegration", "initializeCommon");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeCommon");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("modularrouters", "com.salts_inventory_update.compat.modular.RouterMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsMenus", "initializeCommon");
            initialize("immersiveengineering", "com.salts_inventory_update.compat.engineering.EngineeringMenus", "initializeCommon");
            initialize("railcraft", "com.salts_inventory_update.compat.railcraft.RailMenus", "initializeCommon");
            initialize("stevescarts", "com.salts_inventory_update.compat.steves.SteveMenus", "initializeCommon");
            initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.EvilMenus", "initializeCommon");
        }
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeCommon");
        initialize("bountiful", "com.salts_inventory_update.compat.bountiful.BountifulWindows", "initializeCommon");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeCommon");
        initialize("the_bumblezone", "com.salts_inventory_update.compat.bumblezone.BumblezoneWindows", "initializeCommon");
        initialize("create", "com.salts_inventory_update.compat.create.CreateWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge"))
            initialize("pocketstorage", "com.salts_inventory_update.compat.pocket.PocketSessions", "initializeCommon");
        initialize("cookingforblockheads", "com.salts_inventory_update.compat.nativewindows.KitchenSessions", "initializeCommon");
        initialize("classicpipes", "com.salts_inventory_update.compat.nativewindows.ClassicPipeMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("moderndynamics", "com.salts_inventory_update.compat.nativewindows.FlowMenus", "initializeCommon");
        initialize("farmingforblockheads", "com.salts_inventory_update.compat.nativewindows.FarmMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("securitycraft", "com.salts_inventory_update.compat.nativewindows.SecurityCraftMenus", "initializeCommon");
            initialize("dimstorage", "com.salts_inventory_update.compat.nativewindows.DimMenus", "initializeCommon");
        }
        initialize("quarryplus", "com.salts_inventory_update.compat.nativewindows.ClassicQuarryMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("easy_villagers", "com.salts_inventory_update.compat.nativewindows.VillagerMenus", "initializeCommon");
            initialize("easy_piglins", "com.salts_inventory_update.compat.nativewindows.PiglinBarterer", "initializeCommon");
            initialize("mininggadgets", "com.salts_inventory_update.compat.nativewindows.GadgetMenus", "initializeMining");
            initialize("buildinggadgets2", "com.salts_inventory_update.compat.nativewindows.GadgetMenus", "initializeBuilding");
            initialize("laserio", "com.salts_inventory_update.compat.nativewindows.LaserMenus", "initializeCommon");
            initialize("logisticsnetworks", "com.salts_inventory_update.compat.logistics.LogisticsMenus", "initializeCommon");
            initialize("pneumaticcraft", "com.salts_inventory_update.compat.pneumatic.PneumaticMenus", "initializeCommon");
            initialize("extendedcrafting", "com.salts_inventory_update.compat.nativewindows.ExtendedCraftingMenus", "initializeCommon");
            initialize("mysticalagriculture", "com.salts_inventory_update.compat.nativewindows.MysticalMenus", "initializeCommon");
        }
        CompatibilityRegistrations.register("salts_inventory_compat", () -> ReviewedNativeWindows.initializeCommon());
        initialize("simplyswords", "com.salts_inventory_update.compat.simplyswords.SimplySwordsIntegration", "initializeCommon");
        initialize("chipped", "com.salts_inventory_update.compat.chipped.ChippedIntegration", "initializeCommon");
        initialize("extendeddrawersaddon", "com.salts_inventory_update.compat.extendeddrawersaddon.ExtendedDrawersAddonIntegration", "initializeCommon");
        initialize("additionz", "com.salts_inventory_update.compat.additionz.AdditionZIntegration", "initializeCommon");
        initialize("tiered", "com.salts_inventory_update.compat.tieredz.TieredZIntegration", "initializeCommon");
        initialize("smitherz", "com.salts_inventory_update.compat.smitherz.SmitherZIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("inmis", "com.salts_inventory_update.compat.inmis.InmisIntegration", "initializeCommon");
        initialize("animal_feeding_trough", "com.salts_inventory_update.compat.feedingtrough.FeedingTroughIntegration", "initializeCommon");
        initialize("ironchests", "com.salts_inventory_update.compat.ironchests.IronChestsIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("trinkets", "com.salts_inventory_update.compat.trinkets.TrinketsIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("sophisticatedcore", "com.salts_inventory_update.compat.sophisticated.SophisticatedFabricBootstrap", "initializeCommon");
        initialize("toms_storage", "com.salts_inventory_update.compat.toms_storage.server.TomsStorageServerCompat", "initialize");
        initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeCommon");
    }
    public static void initializeClient() {
        initialize("endermanoverhaul", "com.salts_inventory_update.compat.nativewindows.EndermanFlash", "initialize");
        initialize("jade", "com.salts_inventory_update.compat.nativewindows.AdvancedTooltips", "initialize");
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeWindow", "initializeClient");
            initialize("framedblocks", "com.salts_inventory_update.compat.nativewindows.FramedWindows", "initializeClient");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenClient", "initializeClient");
            initialize("bigreactors", "com.salts_inventory_update.compat.reactors.ExtremeWindows", "initializeClient");
            initialize("envirocore", "com.salts_inventory_update.compat.enviro.EnviroWindows", "initializeClient");
            initialize("draconicevolution", "com.salts_inventory_update.compat.draconic.DraconicClient", "initializeClient");
            initialize("xycraft_machines", "com.salts_inventory_update.compat.nativewindows.XyWindow", "initializeClient");
        }
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("apotheosis", "com.salts_inventory_update.compat.apotheosis.ApothWindows", "initializeClient");
            initialize("irons_lib", "com.salts_inventory_update.compat.ironslib.ForgeTable", "initializeClient");
            initialize("crystalix", "com.salts_inventory_update.compat.nativewindows.CrystalixControls", "initializeClient");
        }
        if (DesktopEnvironment.isModLoaded("forge")) initialize("relics", "com.salts_inventory_update.compat.nativewindows.RelicResearchClient", "initialize");
        initialize("techreborn", "com.salts_inventory_update.compat.techreborn.TechRebornClient", "initializeClient");
        initialize("ad_astra", "com.salts_inventory_update.compat.adastra.AdAstraClient", "initializeClient");
        initialize("kibe", "com.salts_inventory_update.compat.kibe.KibeClient", "initializeClient");
        initialize("powah", "com.salts_inventory_update.compat.powah.PowahClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("enderio", "com.salts_inventory_update.compat.enderio.ForgeEnderClient", "initializeClient");
        initialize("dankstorage", "com.salts_inventory_update.compat.dank.DankClient", "initializeClient");
        initialize("redstonepen", "com.salts_inventory_update.compat.nativewindows.PenEditor", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("functionalstorage", "com.salts_inventory_update.compat.drawers.DrawerClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("mekanism", "com.salts_inventory_update.compat.mekanism.MekanismClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("industrialforegoing", "com.salts_inventory_update.compat.titanium.IndustrialClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("sushigocrafting", "com.salts_inventory_update.compat.titanium.SushiClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge"))
            initialize("hostilenetworks", "com.salts_inventory_update.compat.neural.NeuralWindow", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("refinedstorage", "com.salts_inventory_update.compat.refined.ClassicClient", "initializeClient");
        initialize("storagenetwork", "com.salts_inventory_update.compat.ssn.SsnClient", "initializeClient");
        initialize("zenith", "com.salts_inventory_update.compat.zenith.ZenithClient", "initializeClient");
        initialize("aether", "com.salts_inventory_update.compat.aether.AetherWindows", "initializeClient");
        initialize("enchanted", "com.salts_inventory_update.compat.enchanted.EnchantedWindows", "initializeClient");
        initialize("quark", "com.salts_inventory_update.compat.quark.QuarkWindows", "initializeClient");
        initialize("modern_industrialization", "com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationWindows", "initializeClient");
        initialize("blue_skies", "com.salts_inventory_update.compat.blueskies.BlueSkiesIntegration", "initializeClient");
        initialize("minecells", "com.salts_inventory_update.compat.minecells.MineCellsClient", "initializeClient");
        initialize("prominentbase", "com.salts_inventory_update.compat.prominent.ProminentWindows", "initializeClient");
        initialize("prominentbase", "com.salts_inventory_update.compat.prominent.ProminentShopWindows", "initializeClient");
        initialize("cataclysm", "com.salts_inventory_update.compat.cataclysm.MinistrosityWindows", "initializeClient");
        initialize("cataclysm", "com.salts_inventory_update.compat.cataclysm.WeaponFusionWindows", "initializeClient");
        initialize("alexsmobs", "com.salts_inventory_update.compat.alexsmobs.TransmutationWindows", "initializeClient");
        initialize("immersive_aircraft", "com.salts_inventory_update.compat.aircraft.AircraftWindows", "initializeClient");
        initialize("accessories", "com.salts_inventory_update.compat.accessories.AccessoriesIntegration", "initializeClient");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeClient");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) initialize("modularrouters", "com.salts_inventory_update.compat.modular.RouterClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("mffs", "com.salts_inventory_update.compat.fieldnet.BatteryWindow", "initializeClient");
            initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsClient", "initializeClient");
            initialize("immersiveengineering", "com.salts_inventory_update.compat.engineering.EngineeringClient", "initializeClient");
            initialize("railcraft", "com.salts_inventory_update.compat.railcraft.RailWindows", "initializeClient");
            initialize("stevescarts", "com.salts_inventory_update.compat.steves.SteveWindows", "initializeClient");
            initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.EvilClient", "initializeClient");
        }
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeClient");
        initialize("bountiful", "com.salts_inventory_update.compat.bountiful.BountifulWindows", "initializeClient");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeClient");
        initialize("the_bumblezone", "com.salts_inventory_update.compat.bumblezone.BumblezoneWindows", "initializeClient");
        initialize("create", "com.salts_inventory_update.compat.create.CreateWindows", "initializeClient");
        initialize("ponder", "com.salts_inventory_update.compat.create.PonderFocus", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge"))
            initialize("pocketstorage", "com.salts_inventory_update.compat.pocket.PocketWindow", "initializeClient");
        initialize("cookingforblockheads", "com.salts_inventory_update.compat.nativewindows.KitchenView", "initializeClient");
        initialize("classicpipes", "com.salts_inventory_update.compat.nativewindows.ClassicPipeWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("moderndynamics", "com.salts_inventory_update.compat.nativewindows.FlowWindow", "initializeClient");
        initialize("farmingforblockheads", "com.salts_inventory_update.compat.nativewindows.FarmWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("securitycraft", "com.salts_inventory_update.compat.nativewindows.SecurityCraftWindows", "initializeClient");
            initialize("dimstorage", "com.salts_inventory_update.compat.nativewindows.DimWindow", "initializeClient");
        }
        initialize("quarryplus", "com.salts_inventory_update.compat.nativewindows.ClassicQuarryWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("forge")) {
            initialize("easy_villagers", "com.salts_inventory_update.compat.nativewindows.VillagerWindows", "initializeClient");
            initialize("easy_piglins", "com.salts_inventory_update.compat.nativewindows.PiglinBarterer", "initializeClient");
            initialize("mininggadgets", "com.salts_inventory_update.compat.nativewindows.GadgetWindows", "initializeMining");
            initialize("buildinggadgets2", "com.salts_inventory_update.compat.nativewindows.GadgetWindows", "initializeBuilding");
            initialize("laserio", "com.salts_inventory_update.compat.nativewindows.LaserWindows", "initializeClient");
            initialize("logisticsnetworks", "com.salts_inventory_update.compat.logistics.LogisticsWindows", "initializeClient");
            initialize("pneumaticcraft", "com.salts_inventory_update.compat.pneumatic.PneumaticWindows", "initializeClient");
            initialize("gateways", "com.salts_inventory_update.compat.nativewindows.GatePearlFocus", "initializeClient");
            initialize("cucumber", "com.salts_inventory_update.compat.nativewindows.CucumberFocus", "initializeClient");
            initialize("extendedcrafting", "com.salts_inventory_update.compat.nativewindows.ExtendedCraftingWindows", "initializeClient");
            initialize("mysticalagriculture", "com.salts_inventory_update.compat.nativewindows.MysticalWindows", "initializeClient");
        }
        CompatibilityRegistrations.register("salts_inventory_compat", () -> ReviewedNativeWindows.initializeClient());
        initialize("simplyswords", "com.salts_inventory_update.compat.simplyswords.SimplySwordsClient", "initialize");
        initialize("chipped", "com.salts_inventory_update.compat.chipped.ChippedClient", "initialize");
        initialize("extendeddrawersaddon", "com.salts_inventory_update.compat.extendeddrawersaddon.ExtendedDrawersAddonIntegration", "initializeClient");
        initialize("graveyard", "com.salts_inventory_update.compat.graveyard.GraveyardNativeUi", "initialize");
        initialize("betterend", "com.salts_inventory_update.compat.betterend.BetterEndNativeUi", "initialize");
        initialize("runes", "com.salts_inventory_update.compat.runes.RunesNativeUi", "initialize");
        initialize("deep_aether", "com.salts_inventory_update.compat.deepaether.DeepAetherNativeUi", "initialize");
        initialize("tiered", "com.salts_inventory_update.compat.tieredz.TieredZIntegration", "initializeClient");
        initialize("smitherz", "com.salts_inventory_update.compat.smitherz.SmitherZIntegration", "initializeClient");
        initialize("additionz", "com.salts_inventory_update.compat.additionz.AdditionZIntegration", "initializeClient");
        initialize("barteringstation", "com.salts_inventory_update.compat.barteringstation.BarteringStationNativeUi", "initialize");
        initialize("alloy_forgery", "com.salts_inventory_update.compat.alloyforgery.AlloyForgeryNativeUi", "initialize");
        initialize("seasonsextras", "com.salts_inventory_update.compat.seasonsextras.SeasonsExtrasNativeUi", "initialize");
        initialize("farmersdelight", "com.salts_inventory_update.compat.farmersdelight.FarmersDelightNativeUi", "initialize");
        initialize("miners_delight", "com.salts_inventory_update.compat.minersdelight.MinersDelightNativeUi", "initialize");
        initialize("betterarcheology", "com.salts_inventory_update.compat.betterarcheology.BetterArcheologyNativeUi", "initialize");
        initialize("illagerinvasion", "com.salts_inventory_update.compat.illagerinvasion.IllagerInvasionNativeUi", "initialize");
        initialize("galosphere", "com.salts_inventory_update.compat.galosphere.GalosphereNativeUi", "initialize");
        initialize("sawmill", "com.salts_inventory_update.compat.sawmill.SawmillNativeUi", "initialize");
        initialize("oxidized", "com.salts_inventory_update.compat.oxidized.OxidizedNativeUi", "initialize");
        initialize("brick_and_mortar", "com.salts_inventory_update.compat.brickmortar.BrickMortarNativeUi", "initialize");
        initialize("crabbersdelight", "com.salts_inventory_update.compat.crabbersdelight.CrabbersDelightNativeUi", "initialize");
        initialize("expandeddelight", "com.salts_inventory_update.compat.expandeddelight.ExpandedDelightNativeUi", "initialize");
        initialize("netherchested", "com.salts_inventory_update.compat.netherchested.NetherChestedNativeUi", "initialize");
        initialize("inmis", "com.salts_inventory_update.compat.inmis.InmisNativeUi", "initialize");
        initialize("animal_feeding_trough", "com.salts_inventory_update.compat.feedingtrough.FeedingTroughClientIntegration", "initialize");
        initialize("ironchests", "com.salts_inventory_update.compat.ironchests.IronChestsClientIntegration", "initialize");
        initialize("backslot", "com.salts_inventory_update.compat.backslot.BackSlotIntegration", "initializeClient");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("trinkets", "com.salts_inventory_update.compat.trinkets.TrinketsIntegration", "initializeClient");
        initialize("libz", "com.salts_inventory_update.compat.libz.LibzCharacterTabs", "initializeClient");
        initialize("nutritionz", "com.salts_inventory_update.compat.libz.LibzCharacterTabs", "initializeClient");
        initialize("raised", "com.salts_inventory_update.compat.raised.RaisedHudIntegration", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("sophisticatedcore", "com.salts_inventory_update.compat.sophisticated.SophisticatedFabricBootstrap", "initializeClient");
        initialize("toms_storage", "com.salts_inventory_update.compat.toms_storage.client.TomsStorageClientCompat", "initialize");
        initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeClient");
        initialize("emi", "com.salts_inventory_update.compat.emi.EmiRecipeBrowserBootstrap", "initialize");
    }
    public static void initialize(String modId, String implementation, String method) {
        CompatibilityRegistrations.initialize(modId, implementation, method, DesktopEnvironment::isModLoaded);
    }
}
