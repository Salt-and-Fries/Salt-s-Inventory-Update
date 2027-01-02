package com.salts_inventory_update.compat;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.compat.nativewindows.ReviewedNativeWindows;

/** Resolves optional implementations only after the owning mod is present. */
public final class CompatibilityBootstrap {
    private CompatibilityBootstrap() { }
    public static void initializeCommon() {
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("relics", "com.salts_inventory_update.compat.nativewindows.RelicsDrops", "initialize");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("neovitae", "com.salts_inventory_update.compat.neovitae.VitaeMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeSessions", "initializeCommon");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenMachines", "initializeCommon");
            initialize("bigreactors", "com.salts_inventory_update.compat.reactors.ExtremeMenus", "initializeCommon");
            initialize("envirocore", "com.salts_inventory_update.compat.enviro.EnviroMenus", "initializeCommon");
            initialize("draconicevolution", "com.salts_inventory_update.compat.draconic.DraconicMachines", "initializeCommon");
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
        initialize("ad_astra", "com.salts_inventory_update.compat.adastra.AdAstraWindows", "initializeCommon");
        initialize("kibe", "com.salts_inventory_update.compat.kibe.KibeWindows", "initializeCommon");
        initialize("powah", "com.salts_inventory_update.compat.powah.PowahWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("enderio", "com.salts_inventory_update.compat.enderio.EnderMachines", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("mekanism", "com.salts_inventory_update.compat.mekanism.MekanismMachines", "initializeCommon");
        initialize("dankstorage", "com.salts_inventory_update.compat.dank.DankWindows", "initializeCommon");
        initialize("oritech", "com.salts_inventory_update.compat.oritech.OritechMenus", "initializeCommon");
        initialize("redstonepen", "com.salts_inventory_update.compat.nativewindows.PenSessions", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("functionalstorage", "com.salts_inventory_update.compat.drawers.DrawerWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("industrialforegoing", "com.salts_inventory_update.compat.titanium.TitaniumWindows", "initializeCommon");
            initialize("sushigocrafting", "com.salts_inventory_update.compat.titanium.TitaniumWindows", "initializeSushi");
            initialize("dysoncubeproject", "com.salts_inventory_update.compat.titanium.TitaniumWindows", "initializeDyson");
        }
        initialize("refinedstorage", "com.salts_inventory_update.compat.refined.RefinedWindows", "initializeCommon");
        initialize("refinedstorage", "com.salts_inventory_update.compat.refined.LinkedRefinedMenus", "initialize");
        initialize("storagenetwork", "com.salts_inventory_update.compat.ssn.SsnWindows", "initializeCommon");
        initialize("aether", "com.salts_inventory_update.compat.aether.AetherWindows", "initializeCommon");
        initialize("enchanted", "com.salts_inventory_update.compat.enchanted.EnchantedWindows", "initializeCommon");
        initialize("quark", "com.salts_inventory_update.compat.quark.QuarkWindows", "initializeCommon");
        initialize("modern_industrialization", "com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationWindows", "initializeCommon");
        initialize("minecells", "com.salts_inventory_update.compat.minecells.MineCellsWindows", "initializeCommon");
        initialize("cataclysm", "com.salts_inventory_update.compat.cataclysm.WeaponFusionWindows", "initializeCommon");
        initialize("immersive_aircraft", "com.salts_inventory_update.compat.aircraft.AircraftWindows", "initializeCommon");
        initialize("accessories", "com.salts_inventory_update.compat.accessories.AccessoriesIntegration", "initializeCommon");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeCommon");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("immersiveengineering", "com.salts_inventory_update.compat.engineering.EngineeringMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("railcraft", "com.salts_inventory_update.compat.railcraft.RailMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("stevescarts", "com.salts_inventory_update.compat.steves.SteveMenus", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.EvilMenus", "initializeInventories");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("modularrouters", "com.salts_inventory_update.compat.modular.RouterMenus", "initializeCommon");
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeCommon");
        initialize("bountiful", "com.salts_inventory_update.compat.bountiful.BountifulWindows", "initializeCommon");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeCommon");
        initialize("the_bumblezone", "com.salts_inventory_update.compat.bumblezone.BumblezoneWindows", "initializeCommon");
        initialize("create", "com.salts_inventory_update.compat.create.CreateWindows", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("pocketstorage", "com.salts_inventory_update.compat.pocket.PocketSessions", "initializeCommon");
            initialize("pocketstorage", "com.salts_inventory_update.compat.pocket.PocketData", "initializeIdentity");
        }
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
            initialize("pneumaticcraft", "com.salts_inventory_update.compat.pneumatic.PneumaticMenus", "initializeCommon");
            initialize("extendedcrafting", "com.salts_inventory_update.compat.nativewindows.ExtendedCraftingMenus", "initializeCommon");
            initialize("mysticalagriculture", "com.salts_inventory_update.compat.nativewindows.MysticalMenus", "initializeCommon");
            initialize("mysticalautomation", "com.salts_inventory_update.compat.nativewindows.AutomationMenus", "initializeCommon");
        }
        CompatibilityRegistrations.register("salts_inventory_compat", () -> ReviewedNativeWindows.initializeCommon());
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("extendeddrawersaddon", "com.salts_inventory_update.compat.extendeddrawersaddon.ExtendedDrawersAddonIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("tiered", "com.salts_inventory_update.compat.tieredz.TieredZIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("smitherz", "com.salts_inventory_update.compat.smitherz.SmitherZIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("additionz", "com.salts_inventory_update.compat.additionz.AdditionZIntegration", "initializeCommon");
        initialize("chipped", "com.salts_inventory_update.compat.chipped.ChippedIntegration", "initializeCommon");
        initialize("simplyswords", "com.salts_inventory_update.compat.simplyswords.SimplySwordsIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("inmis", "com.salts_inventory_update.compat.inmis.InmisIntegration", "initializeCommon");
        initialize("animal_feeding_trough", "com.salts_inventory_update.compat.feedingtrough.FeedingTroughIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("trinkets", "com.salts_inventory_update.compat.trinkets.TrinketsIntegration", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("sophisticatedcore", "com.salts_inventory_update.compat.sophisticated.SophisticatedFabricBootstrap", "initializeCommon");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeCommon");
        initialize("toms_storage", "com.salts_inventory_update.compat.toms_storage.server.TomsStorageServerCompat", "initialize");
    }
    public static void initializeClient() {
        initialize("endermanoverhaul", "com.salts_inventory_update.compat.nativewindows.EndermanFlash", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("jade", "com.salts_inventory_update.compat.nativewindows.AdvancedTooltips", "initialize");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("neovitae", "com.salts_inventory_update.compat.neovitae.VitaeWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("pipez", "com.salts_inventory_update.compat.nativewindows.PipeWindow", "initializeClient");
            initialize("forbidden_arcanus", "com.salts_inventory_update.compat.nativewindows.ForbiddenClient", "initializeClient");
            initialize("bigreactors", "com.salts_inventory_update.compat.reactors.ExtremeWindows", "initializeClient");
            initialize("envirocore", "com.salts_inventory_update.compat.enviro.EnviroWindows", "initializeClient");
            initialize("draconicevolution", "com.salts_inventory_update.compat.draconic.DraconicClient", "initializeClient");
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
            initialize("apothic_enchanting", "com.salts_inventory_update.compat.apotheosis.EnchantingInfoView", "install");
        }
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("witchery", "com.salts_inventory_update.compat.nativewindows.WitcheryGraphics", "initialize");
            initialize(DesktopEnvironment.isModLoaded("betteradvancedtooltips") ? "betteradvancedtooltips" : "jade",
                    "com.salts_inventory_update.compat.nativewindows.AdvancedTooltips", "initialize");
            initialize("thaumaturge", "com.salts_inventory_update.compat.thaumaturge.InventoryScanning", "initialize");
            initialize("relics", "com.salts_inventory_update.compat.nativewindows.RelicsSatchel", "initialize");
            initialize("relics", "com.salts_inventory_update.compat.nativewindows.RelicResearchClient", "initialize");
        }
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("techreborn", "com.salts_inventory_update.compat.techreborn.TechRebornClient", "initializeClient");
        initialize("ad_astra", "com.salts_inventory_update.compat.adastra.AdAstraClient", "initializeClient");
        initialize("kibe", "com.salts_inventory_update.compat.kibe.KibeClient", "initializeClient");
        initialize("powah", "com.salts_inventory_update.compat.powah.PowahClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("enderio", "com.salts_inventory_update.compat.enderio.EnderClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("mekanism", "com.salts_inventory_update.compat.mekanism.MekanismClient", "initializeClient");
        initialize("dankstorage", "com.salts_inventory_update.compat.dank.DankClient", "initializeClient");
        initialize("oritech", "com.salts_inventory_update.compat.oritech.OritechWindows", "initializeClient");
        initialize("redstonepen", "com.salts_inventory_update.compat.nativewindows.PenEditor", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("functionalstorage", "com.salts_inventory_update.compat.drawers.DrawerClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) {
            initialize("industrialforegoing", "com.salts_inventory_update.compat.titanium.IndustrialClient", "initializeClient");
            initialize("sushigocrafting", "com.salts_inventory_update.compat.titanium.SushiClient", "initializeClient");
            initialize("dysoncubeproject", "com.salts_inventory_update.compat.titanium.DysonClient", "initializeClient");
        }
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("hostilenetworks", "com.salts_inventory_update.compat.neural.NeuralClient", "initializeClient");
        initialize("refinedstorage", "com.salts_inventory_update.compat.refined.RefinedClient", "initializeClient");
        initialize("storagenetwork", "com.salts_inventory_update.compat.ssn.SsnClient", "initializeClient");
        initialize("aether", "com.salts_inventory_update.compat.aether.AetherWindows", "initializeClient");
        initialize("enchanted", "com.salts_inventory_update.compat.enchanted.EnchantedWindows", "initializeClient");
        initialize("quark", "com.salts_inventory_update.compat.quark.QuarkWindows", "initializeClient");
        initialize("modern_industrialization", "com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationWindows", "initializeClient");
        initialize("minecells", "com.salts_inventory_update.compat.minecells.MineCellsClient", "initializeClient");
        initialize("cataclysm", "com.salts_inventory_update.compat.cataclysm.MinistrosityWindows", "initializeClient");
        initialize("cataclysm", "com.salts_inventory_update.compat.cataclysm.WeaponFusionWindows", "initializeClient");
        initialize("immersive_aircraft", "com.salts_inventory_update.compat.aircraft.AircraftWindows", "initializeClient");
        initialize("accessories", "com.salts_inventory_update.compat.accessories.AccessoriesIntegration", "initializeClient");
        initialize("universal-graves", "com.salts_inventory_update.compat.graves.UniversalGravesWindows", "initializeClient");
        initialize("travelersbackpack", "com.salts_inventory_update.compat.travelersbackpack.TravelersWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("mffs", "com.salts_inventory_update.compat.fieldnet.FieldWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("little_big_redstone", "com.salts_inventory_update.compat.circuitry.LogicWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("routers", "com.salts_inventory_update.compat.fieldnet.RouterPanel", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("integrateddynamics", "com.salts_inventory_update.compat.cyclops.DynamicsClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("immersiveengineering", "com.salts_inventory_update.compat.engineering.EngineeringClient", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("railcraft", "com.salts_inventory_update.compat.railcraft.RailWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("stevescarts", "com.salts_inventory_update.compat.steves.SteveWindows", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("evilcraft", "com.salts_inventory_update.compat.cyclops.BloodChestWindow", "install");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("modularrouters", "com.salts_inventory_update.compat.modular.RouterClient", "initializeClient");
        initialize("toms_trading_network", "com.salts_inventory_update.compat.tomstrading.TomsTradingWindows", "initializeClient");
        initialize("bountiful", "com.salts_inventory_update.compat.bountiful.BountifulWindows", "initializeClient");
        initialize("tradingpost", "com.salts_inventory_update.compat.tradingpost.TradingPostWindows", "initializeClient");
        initialize("the_bumblezone", "com.salts_inventory_update.compat.bumblezone.BumblezoneWindows", "initializeClient");
        initialize("create", "com.salts_inventory_update.compat.create.CreateWindows", "initializeClient");
        initialize("ponder", "com.salts_inventory_update.compat.create.PonderFocus", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("pocketstorage", "com.salts_inventory_update.compat.pocket.PocketWindow", "initializeClient");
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
            initialize("pneumaticcraft", "com.salts_inventory_update.compat.pneumatic.PneumaticWindows", "initializeClient");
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
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("deep_aether", "com.salts_inventory_update.compat.deepaether.DeepAetherNativeUi", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("extendeddrawersaddon", "com.salts_inventory_update.compat.extendeddrawersaddon.ExtendedDrawersAddonIntegration", "initializeClient");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("tiered", "com.salts_inventory_update.compat.tieredz.TieredZIntegration", "initializeClient");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("smitherz", "com.salts_inventory_update.compat.smitherz.SmitherZIntegration", "initializeClient");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("additionz", "com.salts_inventory_update.compat.additionz.AdditionZIntegration", "initializeClient");
        initialize("chipped", "com.salts_inventory_update.compat.chipped.ChippedClient", "initialize");
        initialize("simplyswords", "com.salts_inventory_update.compat.simplyswords.SimplySwordsClient", "initialize");
        initialize("barteringstation", "com.salts_inventory_update.compat.barteringstation.BarteringStationNativeUi", "initialize");
        initialize("alloy_forgery", "com.salts_inventory_update.compat.alloyforgery.AlloyForgeryNativeUi", "initialize");
        initialize("seasonsextras", "com.salts_inventory_update.compat.seasonsextras.SeasonsExtrasNativeUi", "initialize");
        initialize("farmersdelight", "com.salts_inventory_update.compat.farmersdelight.FarmersDelightNativeUi", "initialize");
        initialize("minersdelight", "com.salts_inventory_update.compat.minersdelight.MinersDelightNativeUi", "initialize");
        initialize("betterarcheology", "com.salts_inventory_update.compat.betterarcheology.BetterArcheologyNativeUi", "initialize");
        initialize("illagerinvasion", "com.salts_inventory_update.compat.illagerinvasion.IllagerInvasionNativeUi", "initialize");
        initialize("galosphere", "com.salts_inventory_update.compat.galosphere.GalosphereNativeUi", "initialize");
        initialize("sawmill", "com.salts_inventory_update.compat.sawmill.SawmillNativeUi", "initialize");
        initialize("alloyed", "com.salts_inventory_update.compat.alloyed.AlloyedNativeUi", "initialize");
        initialize("animal_feeding_trough", "com.salts_inventory_update.compat.feedingtrough.FeedingTroughClientIntegration", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("oxidized", "com.salts_inventory_update.compat.oxidized.OxidizedNativeUi", "initialize");
        initialize("brick_and_mortar", "com.salts_inventory_update.compat.brickmortar.BrickMortarNativeUi", "initialize");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("expandeddelight", "com.salts_inventory_update.compat.expandeddelight.ExpandedDelightNativeUi", "initialize");
        if (DesktopEnvironment.isModLoaded("neoforge")) initialize("crabbersdelight", "com.salts_inventory_update.compat.crabbersdelight.CrabbersDelightNativeUi", "initialize");
        initialize("netherchested", "com.salts_inventory_update.compat.netherchested.NetherChestedNativeUi", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("inmis", "com.salts_inventory_update.compat.inmis.InmisNativeUi", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("trinkets", "com.salts_inventory_update.compat.trinkets.TrinketsIntegration", "initializeClient");
        if (DesktopEnvironment.isModLoaded("fabricloader")) {
            initialize("backslot", "com.salts_inventory_update.compat.backslot.BackSlotIntegration", "initializeClient");
            initialize("libz", "com.salts_inventory_update.compat.libz.LibzCharacterTabs", "initializeClient");
            initialize("nutritionz", "com.salts_inventory_update.compat.libz.LibzCharacterTabs", "initializeClient");
        }
        initialize("raised", "com.salts_inventory_update.compat.raised.RaisedHudIntegration", "initialize");
        if (DesktopEnvironment.isModLoaded("fabricloader")) initialize("sophisticatedcore", "com.salts_inventory_update.compat.sophisticated.SophisticatedFabricBootstrap", "initializeClient");
        if (DesktopEnvironment.isModLoaded("neoforge"))
            initialize("ae2", "com.salts_inventory_update.compat.ae2.AE2Bootstrap", "initializeClient");
        initialize("toms_storage", "com.salts_inventory_update.compat.toms_storage.client.TomsStorageClientCompat", "initialize");
        initialize("emi", "com.salts_inventory_update.compat.emi.EmiRecipeBrowserBootstrap", "initialize");
    }
    public static void initialize(String modId, String implementation, String method) {
        CompatibilityRegistrations.initialize(modId, implementation, method, DesktopEnvironment::isModLoaded);
    }
}
