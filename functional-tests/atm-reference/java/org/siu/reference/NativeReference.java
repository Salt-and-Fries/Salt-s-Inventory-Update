package org.siu.reference;

import com.google.gson.Gson;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.siu.fixture.MountedStorageFixture;
import org.siu.fixture.DecorationFixture;
import org.siu.fixture.CreativeSectionsFixture;
import org.siu.fixture.RebornFixture;
import org.siu.fixture.CreativeCategoriesFixture;
import org.siu.fixture.StarlightFixture;
import org.siu.fixture.StorageOpeners;
import org.siu.fixture.MahouFixture;
import org.siu.fixture.GuideMeBook;
import org.siu.fixture.HerbsGuide;
import org.siu.fixture.HostFixture;
import org.siu.fixture.SolderingStock;
import org.siu.fixture.Workbenches;
import org.siu.fixture.CataclysmFixture;
import org.siu.fixture.Landmark;
import org.siu.fixture.VillageSites;
import org.siu.fixture.YungSites;
import org.siu.fixture.HamletSites;
import org.siu.fixture.LivingThings;
import org.siu.fixture.Elevators;
import org.siu.fixture.FlightGear;
import org.siu.fixture.PackChat;
import org.siu.fixture.CloudGlass;
import org.siu.fixture.DiscoveryTabs;
import org.siu.fixture.HostRecipeBook;
import org.siu.fixture.DungeonStorage;
import org.siu.fixture.UncraftingFixture;
import org.siu.fixture.HostEffects;
import org.siu.fixture.SupplementaryEditor;
import org.siu.fixture.ApplianceFixture;
import org.siu.fixture.WorkshopFixture;
import org.siu.fixture.FtbFixture;
import org.siu.fixture.PackOverlays;
import org.siu.fixture.FtbRanks;
import org.siu.fixture.UltimineHud;
import org.siu.fixture.FlyPonder;
import org.siu.fixture.FlyGoggles;
import org.siu.fixture.FlyRecipe;
import org.siu.fixture.OccultismFixture;
import org.siu.fixture.ApothFixture;
import org.siu.fixture.JewelryFixture;
import org.siu.fixture.SpellbookFixture;
import org.siu.fixture.HeartFixture;
import org.siu.fixture.PortableCrafting;
import org.siu.fixture.ArtificeFixture;
import org.siu.fixture.ArsFixture;
import org.siu.fixture.MagicaFixture;
import org.siu.fixture.VestFixture;
import org.siu.fixture.AstralFixture;
import org.siu.fixture.AuraFixture;
import org.siu.fixture.PatchouliFixture;
import org.siu.fixture.ReliquaryFixture;
import org.siu.fixture.ForbiddenFixture;
import org.siu.fixture.DraconicFixture;
import org.siu.fixture.AmendmentsFixture;
import org.siu.fixture.SmartFilterFixture;
import org.siu.fixture.OccultNetwork;
import org.siu.fixture.FireproofBoat;
import org.siu.fixture.FishingBoat;
import org.siu.fixture.FishingTournament;
import org.siu.fixture.InheritedMenus;
import org.siu.fixture.JeiLookup;
import org.siu.fixture.StellarVehicle;
import org.siu.fixture.TamedMount;
import org.siu.fixture.StellarTablet;
import org.siu.fixture.MythMachine;
import org.siu.fixture.TheurgyDerivative;
import org.siu.fixture.TheurgySulfur;
import org.siu.fixture.ModonomiconGuide;
import org.siu.fixture.OccultGuide;
import org.siu.fixture.SpiritFixture;
import org.siu.fixture.SatchelFixture;
import org.siu.fixture.TransmogFixture;
import org.siu.fixture.RelicsFixture;
import org.siu.fixture.CreativeInput;
import org.siu.fixture.LightsFixture;
import org.siu.fixture.LightingDevices;
import org.siu.fixture.WitcheryFixture;
import org.siu.fixture.FastBenchFixture;
import org.siu.fixture.StationFixture;
import org.siu.fixture.LootrFixture;
import org.siu.fixture.ScanFixture;
import org.siu.fixture.MovingStorageFixture;
import org.siu.fixture.StorageTankFixture;
import org.siu.fixture.MekanismStructures;
import org.siu.fixture.MoreMachineFixture;
import org.siu.fixture.AetherFixture;
import org.siu.fixture.AetherIIControls;
import org.siu.fixture.BumblezoneFixture;
import org.siu.fixture.AutomationFixture;
import org.siu.fixture.ColonyFixture;
import org.siu.fixture.EngineeringFixture;
import org.siu.fixture.EngineeringStructure;
import org.siu.fixture.RailFixture;
import org.siu.fixture.RailEditors;
import org.siu.fixture.SteveCartFixture;
import org.siu.fixture.OritechFixture;
import org.siu.fixture.ReactorFixture;
import org.siu.fixture.ColonistFixture;
import org.siu.fixture.BblEditors;
import org.siu.fixture.FieldNetworkFixture;
import org.siu.fixture.CircuitFixture;
import org.siu.fixture.CrashUtilitiesFixture;
import org.siu.fixture.EnderLink;
import org.siu.fixture.CompactRoom;
import org.siu.fixture.WaystoneJourney;
import org.siu.fixture.ShogiCooldown;
import org.siu.fixture.ShogiEditor;
import org.siu.fixture.BalmModList;
import org.siu.fixture.HostedMerchant;
import org.siu.fixture.WitchTrade;
import org.siu.fixture.WitchMagic;
import org.siu.fixture.EpitaphFixture;
import org.siu.fixture.LogicFixture;
import org.siu.fixture.DynamicsFixture;
import org.siu.fixture.CyclopsRecipe;
import org.siu.fixture.EvilFixture;
import org.siu.fixture.RouterFixture;
import org.siu.fixture.MekanismDevices;
import org.siu.fixture.CollectorFixture;
import org.siu.fixture.DummyFixture;
import org.siu.fixture.MagnetFixture;
import org.siu.fixture.RechiseledFixture;
import org.siu.fixture.PowahFixture;
import org.siu.fixture.RefinedFixture;
import org.siu.fixture.RefinedAlternatives;
import org.siu.fixture.RefinedCard;
import org.siu.fixture.RefinedAnalytics;
import org.siu.fixture.RefinedCrafterName;
import org.siu.fixture.RefinedShortcuts;
import org.siu.fixture.RefinedBurst;
import org.siu.fixture.RefinedRadio;
import org.siu.fixture.RefinedStickJob;
import org.siu.fixture.RefinedDisks;
import org.siu.fixture.RefinedGrid;
import org.siu.fixture.RefinedGridPreview;
import org.siu.fixture.RefinedChemical;
import org.siu.fixture.RefinedStorageGauge;
import org.siu.fixture.CatalogFixture;
import org.siu.fixture.EasyVillagerFixture;
import org.siu.fixture.MysticalFixture;
import org.siu.fixture.GadgetFixture;
import org.siu.fixture.GadgetCharge;
import org.siu.fixture.TemplateTransfer;
import org.siu.fixture.LaserFixture;
import org.siu.fixture.LaserPages;
import org.siu.fixture.ClassicPipeFixture;
import org.siu.fixture.TransferLabelFixture;
import org.siu.fixture.LogisticsFixture;
import org.siu.fixture.PneumaticFixture;
import org.siu.fixture.PneumaticTools;
import org.siu.fixture.PneumaticWork;
import org.siu.fixture.ArsenalFixture;
import org.siu.fixture.ShellFixture;
import org.siu.fixture.ProductiveFixture;
import org.siu.fixture.ModularBeeFixture;
import org.siu.fixture.GrindingFixture;
import org.siu.fixture.TheurgyFixture;
import org.siu.fixture.ForceCraftFixture;
import org.siu.fixture.MachineTransfer;
import org.siu.fixture.AgritechCapacitor;
import org.siu.fixture.AgritechCycle;
import org.siu.fixture.EquipmentFixture;
import org.siu.fixture.DimNetwork;
import org.siu.fixture.OwnedDeviceFixture;
import org.siu.fixture.SecurityVisit;
import org.siu.fixture.KeypadFixture;
import org.siu.fixture.RollerFixture;
import org.siu.fixture.ForceEditor;
import org.siu.fixture.VitaeFixture;
import org.siu.fixture.SellingFixture;
import org.siu.fixture.TempadFixture;
import org.siu.fixture.GraveRecovery;
import org.siu.fixture.TombstoneFixture;
import org.siu.fixture.SilentFixture;
import org.siu.fixture.SilentWork;
import org.siu.fixture.DireFixture;
import org.siu.fixture.AstraDrawer;
import org.siu.fixture.AstraFlight;
import org.siu.fixture.AstraMachine;
import org.siu.fixture.AstraSuit;
import org.siu.fixture.McJtyFixture;
import org.siu.fixture.RfTool;
import org.siu.fixture.RfStorage;
import org.siu.fixture.QuarryFixture;
import org.siu.fixture.FarmingFixture;
import org.siu.fixture.KitchenFixture;
import org.siu.fixture.CookbookPreferences;
import org.siu.fixture.CookbookNavigation;
import org.siu.fixture.ConnectedKitchen;
import org.siu.fixture.ElectricOven;
import org.siu.fixture.PocketFixture;
import org.siu.fixture.NeuralCenter;
import org.siu.fixture.NeuralFixture;
import org.siu.fixture.RefinedGear;
import org.siu.fixture.StepCrafterFixture;
import org.siu.fixture.DankFixture;
import org.siu.fixture.HostedInput;
import org.siu.fixture.MeterFixture;
import org.siu.fixture.LanternFixture;
import org.siu.fixture.PipeFixture;
import org.siu.fixture.XyFixture;
import org.siu.fixture.DrawerFixture;
import org.siu.fixture.IndustrialFixture;
import org.siu.fixture.TransportFixture;
import org.siu.fixture.EnergizedFixture;
import org.siu.fixture.EnderIoFixture;
import org.siu.fixture.BiblioFixture;
import org.siu.fixture.ComputerMedia;
import org.siu.fixture.CosmeticFixture;
import org.siu.fixture.FurnitureFixture;
import org.siu.fixture.FurnitureHud;
import org.siu.fixture.EnderIoFixture.Bundle;
import org.siu.fixture.CraftingTweakFixture;
import org.siu.fixture.ExtendedCraftingCase;
import org.siu.fixture.CucumberHints;
import org.siu.fixture.CraftingTerminalFixture;
import org.siu.fixture.ExtendedAeFixture;
import org.siu.fixture.WirelessTerminalFixture;
import org.siu.fixture.UniversalTerminalFixture;
import org.siu.fixture.AeCardFixture;
import org.siu.fixture.WirelessTerminalFixture.PatternAmount;
import org.siu.fixture.AeCraftingTreeFixture;
import org.siu.fixture.GigaProviderFixture;
import org.siu.fixture.AePartFixture;
import org.siu.fixture.AeNetworkFixture;
import org.siu.fixture.AePanelFixture;
import org.siu.fixture.AeConnectorFixture;
import org.siu.fixture.AeRequesterFixture;
import org.siu.fixture.AeRequesterFixture.RequestState;
import org.siu.fixture.StickFixture;
import org.siu.fixture.AeFluxFixture;
import org.siu.fixture.EnderTeam;
import org.siu.fixture.AeKeyFixture;
import org.siu.fixture.AeArcaneFixture;
import org.siu.fixture.AePatternNameFixture;
import org.siu.fixture.AeArmorFixture;
import org.siu.fixture.ReactionChamberFixture;

/** Comparison fixture. The installed client and server own screen creation, interaction and rendering. */
final class NativeReference {
    private static final String CABLE = "powah-energy_cable";
    private static final String BOUNDARY = CABLE + "-synthetic-boundary";
    private record Plan(String scenario, String minecraft, LinkedHashMap<String, String> blocks,
                        LinkedHashMap<String, String> items, boolean refinedStick, Boolean timingOnly, Boolean energizedJei) {}
    private record Step(String name, Runnable start, BooleanSupplier ready, int ticks, Runnable finish) {}
    private record Frame(String block, String screen, String menu, int slots, double guiScale, long elapsedMs) {}

    private final Path output = Path.of(System.getenv("ATM_REFERENCE_OUTPUT"));
    private final Gson gson = new Gson();
    private final Plan plan;
    private final Map<String, String> loaded = new TreeMap<>();
    private final Map<String, Frame> frames = new LinkedHashMap<>();
    private final List<String> closed = new ArrayList<>();
    private final List<String> gated = new ArrayList<>();
    private final List<String> missedFlowClicks = new ArrayList<>();
    private final ArrayDeque<Step> steps = new ArrayDeque<>();
    private final long started = System.currentTimeMillis();
    private Minecraft mc;
    private CompletableFuture<Void> pending = CompletableFuture.completedFuture(null);
    private BlockPos origin;
    private Slot waterSlot;
    private long deadline;
    private int ticks, settled;
    private Step step;
    private boolean finished;

    NativeReference() throws IOException {
        plan = gson.fromJson(Files.readString(output.resolve("plan.json")), Plan.class);
        Files.createDirectory(output.resolve("screenshots"));
        steps.add(new Step("world-create-and-connect", this::createWorld,
                () -> mc.player != null && mc.level != null && mc.getSingleplayerServer() != null, 40, () -> {}));
    }

    private void schedule() {
        // Match InWorldGameplayHarness world, placement, click and settling intervals.
        steps.add(new Step("dismiss-loading-screen", () -> Client.screen(mc, null),
                () -> Client.screen(mc) == null, 15, () -> {}));
        steps.add(new Step("world-fixture", () -> server(this::platform), () -> origin != null, 10, () -> {}));
        if (plan.scenario.startsWith("atm")) {
            steps.add(new Step("pack-menus", () -> org.siu.fixture.PackMenus.record(output), () -> true, 1, () -> {}));
            steps.add(new Step("pack-recipes-ready", () -> {}, org.siu.fixture.PackFrames::recipesReady,
                    20, () -> {}));
            var packFrames = new org.siu.fixture.PackFrames();
            steps.add(new Step("pack-world-timing", packFrames::begin, packFrames::done,
                    0, () -> packFrames.finish(output, "world", mc)));
            steps.add(new Step("pack-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                    () -> Client.screen(mc) instanceof InventoryScreen, 20, () -> capture("pack-inventory", "")));
            steps.add(new Step("pack-inventory-timing", packFrames::begin,
                    () -> Client.screen(mc) instanceof InventoryScreen && packFrames.done(),
                    0, () -> packFrames.finish(output, "inventory", mc)));
            close("pack-inventory", false);
            if (Boolean.TRUE.equals(plan.timingOnly())) return;
            if (plan.scenario.equals("atm10")) packOverlays();
            if (!plan.scenario.equals("atm11")) creativeSearch();
        }
        if (plan.scenario.equals("tabfocus")) creativeSearch();
        if (plan.scenario.equals("sticks")) {
            if (loaded.containsKey("curios")) equippedStation();
            portableAnvil(false);
            portableAnvil(true);
            if (!plan.minecraft.equals("1.20.1")) stationWheel();
        }
        if (plan.scenario.equals("sections")) creativeSections();
        if (plan.scenario.equals("categories") || plan.scenario.equals("refurbished")) creativeCategories();
        if (plan.scenario.equals("mahou")) mahou();
        if (plan.scenario.equals("security")) securityBoat();
        if (plan.scenario.equals("security") || plan.scenario.equals("securitydevices")) securityLectern();
        if (plan.scenario.equals("keypads")) for (var device : KeypadFixture.values()) keypad(device);
        if (plan.scenario.equals("boats")) boats();
        if (plan.scenario.equals("fishing")) fishingBoat();
        if (plan.scenario.equals("wearables")) wearables();
        if (plan.scenario.equals("cosmetic")) cosmeticArmor();
        if (plan.scenario.equals("aether")) aetherCloud();
        if (plan.scenario.equals("aetherii")) guidebook();
        if (plan.scenario.equals("cloudcurios")) {
            aetherCloud();
            wearableScreen("wearables-curios", "g", "CuriosScreen");
        }
        if (plan.scenario.equals("stellarcraft")) for (var vehicle : StellarVehicle.values())
            mount(vehicle.label, p -> vehicle.spawn(p, Client.level(p), origin, plan.minecraft), vehicle::open);
        if (plan.scenario.equals("villages") || plan.scenario.equals("villagesdata")
                || plan.scenario.equals("villagesprod")) villages();
        if (plan.scenario.equals("living")) living();
        if (plan.scenario.equals("elevators")) new ElevatorProbe().run();
        if (plan.scenario.equals("discoveries") || plan.scenario.equals("yungs") || plan.scenario.equals("hamlets")) discoveries();
        if (plan.scenario.equals("landmarks")) {
            for (var site : Landmark.ORIGINALS) visitLandmark(site);
            merchant(HostedMerchant.vagabond());
        }
        if (plan.scenario.equals("cataclysm")) {
            var encounter = new CataclysmFixture.Encounter();
            java.util.function.Consumer<String> command = text -> {
                var integrated = mc.getSingleplayerServer();
                integrated.getCommands().performPrefixedCommand(
                        integrated.createCommandSourceStack().withSuppressedOutput(), text);
            };
            steps.add(new Step("ignis-summon", () -> server(p -> encounter.start(p, Client.level(p), command)),
                    () -> pending.isDone() && Client.screen(mc) == null && encounter.visible(mc.player, mc.level),
                    20, () -> worldFrame("ignis-hud")));
            inventory("ignis-gear", 10);
            steps.add(new Step("ignis-remove", () -> server(p -> encounter.end(p, Client.level(p), command)),
                    () -> pending.isDone() && Client.screen(mc) == null && encounter.gone(mc.player, mc.level),
                    12, () -> worldFrame("ignis-clear")));
            mount(CataclysmFixture.PET, p -> CataclysmFixture.spawn(p, Client.level(p), origin), CataclysmFixture::companion, false);
        }
        if (plan.scenario.equals("tamed")) for (var mount : TamedMount.values())
            mount(mount.label, p -> mount.spawn(p, Client.level(p), origin, plan.minecraft), mount::open);
        if (plan.scenario.equals("jewelry")) jewelryGuide();
        if (plan.scenario.equals("spells")) spellResearch();
        if (plan.scenario.equals("astral")) astral();
        if (plan.scenario.equals("vest")) vest();
        if (plan.scenario.equals("reliq")) reliquary();
        if (plan.scenario.equals("amendments")) amendments();
        if (plan.scenario.equals("ftb")) ftbSidebar();
        if (plan.scenario.equals("esm") || plan.scenario.equals("trashslot")) inventoryControl();
        if (plan.scenario.equals("fts")) filters();
        if (plan.scenario.equals("draconic")) draconicGear();
        if (plan.scenario.equals("actual")) additionsBooklet();
        if (plan.scenario.equals("biblioforms")) for (var editor : BiblioFixture.Editor.values()) biblioEditor(editor);
        if (plan.scenario.equals("tombstone")) {
            for (var page : TombstoneFixture.values()) {
                double[] scale = new double[1];
                steps.add(new Step(page.label + "-open", () -> {
                    scale[0] = mc.getWindow().getGuiScale();
                    page.open(plan.minecraft);
                }, () -> page.visible(Client.screen(mc)), 10, () -> captureStandalone(page.label, page.label)));
                steps.add(new Step(page.label + "-close", () -> Client.screen(mc).onClose(),
                        () -> Client.screen(mc) == null && page.restored(mc, scale[0]), 8, () -> {}));
            }
            graveRecovery();
        }
        if (plan.scenario.equals("tempad") && plan.minecraft.equals("1.20.1"))
            standaloneItem("tp-map", "tempad:tempad", "ConsolidatedScreen");
        if (plan.scenario.equals("enviro")) steps.add(new Step("enviro-registry",
                org.siu.fixture.EnviroFixture::checkRegistry, () -> true, 4, () -> {}));
        if (plan.scenario.equals("trainingdummy") || plan.scenario.equals("dummysolo")) trainingDummy();
        if (plan.scenario.equals("collectors")) collector(false);
        if (plan.scenario.equals("disposal")) wirelessChargers();
        if (plan.scenario.equals("magica")) magicaRift();
        if (plan.scenario.equals("ars")) for (var page : ArsFixture.Page.values()) arsPage(page);
        if (plan.scenario.equals("spirits")) {
            spirits(SpiritFixture.FOLIOT);
            spirits(SpiritFixture.TRANSPORTER);
            // 1.268.1 is missing the timed transporter layout node (native crash 51244235933).
            if (CreativeInput.classic(plan.minecraft)) spirits(SpiritFixture.TIMED_TRANSPORTER);
            for (var book : OccultGuide.values()) if (book.present(plan.minecraft)) occultGuide(book);
        }
        if (plan.scenario.equals("toolbelt")) toolBelt();
        if (plan.scenario.equals("occnet")) for (var fixture : OccultNetwork.values()) occultStorage(fixture);
        if (plan.scenario.equals("satchels")) for (var fixture : SatchelFixture.values())
            if (fixture.present(plan.minecraft)) satchels(fixture);
        if (plan.scenario.equals("refurbished")) furnitureHud();
        if (plan.scenario.equals("workshop") || plan.scenario.equals("refurbished")) workshopTools();
        if (plan.scenario.equals("advancements")) advancements();
        if (plan.scenario.equals("attributes")) attributes();
        if (plan.scenario.equals("overlays")) searchOverlays();
        if (plan.scenario.equals("relics")) relics();
        if (plan.scenario.equals("fastbench")) fastbench();
        if (plan.scenario.equals("darkmode")) darkmode();
        if (plan.scenario.equals("witchery")) witchery();
        if (plan.scenario.equals("lights")) lights();
        if (plan.scenario.equals("scans")) scans();
        if (plan.scenario.equals("tooltips")) tooltips();
        if (plan.scenario.equals("derivatives")) derivatives();
        if (plan.scenario.equals("modonomicon")) modonomicon();
        if (plan.scenario.equals("patchouli")) patchouli();
        if (plan.scenario.equals("tanks") || plan.scenario.startsWith("mobile") || plan.scenario.startsWith("mounted")) {
            steps.add(new Step("tank-seed", () -> server(p -> {
                p.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
                if (plan.scenario.startsWith("mobile") && plan.blocks.containsKey("sophisticated-netherite-tank"))
                    p.getInventory().setItem(10, new ItemStack(Client.item("sophisticatedstorage:advanced_pump_upgrade")));
                p.inventoryMenu.broadcastChanges();
            }), () -> mc.player.getInventory().getItem(9).is(Items.WATER_BUCKET) && mc.player.getMainHandItem().isEmpty(),
                    8, () -> {}));
        }
        if (plan.scenario.equals("stash")) new MobileReference().stash();
        // Follow the desktop sequence so detached transport components from
        // the teardown cannot refill the selected slot as the bag is placed.
        // On Modular Routers 26.1.2 the original installed editor can fail
        // to open. Capture the independent handheld dialogs before that use.
        boolean itemsFirst = plan.scenario.equals("infinity") || plan.scenario.equals("modular");
        if (itemsFirst) plan.items.forEach(this::heldItem);
        if (plan.scenario.equals("modular")) {
            heldRouterDialog(RouterFixture.Dialog.SYNC);
            for (var dialog : RouterFixture.Dialog.FILTERS) heldRouterDialog(dialog);
        }
        boolean mcjty = plan.scenario.equals("rftools");
        if (mcjty) breakProjectors(true);
        plan.blocks.forEach((name, id) -> {
            if (name.equals("det-auto")) automaticTable(id, true);
            if (name.equals(DecorationFixture.PLACED)) {
                steps.add(new Step("placed-barrel-seed", () -> server(p -> DecorationFixture.seedPlaced(p, decorationBarrel())),
                        () -> MovingStorageFixture.sample(mc.player.getInventory().getItem(11)), 6, () -> {}));
            }
            if (name.equals("sophisticated-netherite-tank") && plan.scenario.equals("tanks")) {
                // Both tiers share a block entity type. Direct replacement can retain the old tank.
                steps.add(new Step("tank-remove-base", () -> server(p -> {
                    var level = Client.level(p);
                    level.removeBlock(origin, false);
                    require(level.isEmptyBlock(origin) && level.getBlockEntity(origin) == null, "Tank survived removal");
                }), () -> mc.level.isEmptyBlock(origin) && mc.level.getBlockEntity(origin) == null, 6, () -> {}));
                steps.add(new Step("tank-pump-seed", () -> server(p -> {
                    p.getInventory().setItem(10, new ItemStack(Client.item(MobileReference.PUMP)));
                    p.inventoryMenu.broadcastChanges();
                }), () -> mc.player.getInventory().getItem(10).is(Client.item(MobileReference.PUMP)), 6, () -> {}));
            }
            if (name.equals("sophisticated-tank") && plan.scenario.startsWith("atm")) {
                var water = new StorageTankFixture.PackSample();
                steps.add(new Step("tank-seed", () -> server(water::seed),
                        () -> mc.player.getInventory().getItem(9).is(Items.WATER_BUCKET) && mc.player.getMainHandItem().isEmpty(),
                        8, () -> {}));
                container(name, id);
                steps.add(new Step("tank-restore", () -> server(water::restore), () -> true, 6, () -> {}));
                new MobileReference().stash();
            } else if (!name.equals(BOUNDARY)) container(name, id);
            if (name.equals("det-auto")) automaticTable(id, false);
        });
        if (mcjty) breakProjectors(false);
        if (plan.scenario.equals("inherited")) {
            if (loaded.containsKey("everythingcopper")) weathering();
            for (var sign : InheritedMenus.Sign.aspen()) nativeSign(sign);
            // As on the desktop, mount last. Dismounting beside the fixture
            // puts the sign's ceiling support between the player's eyes and the board.
            boats();
        }
        if (plan.scenario.equals("hosted")) {
            if (loaded.containsKey("auroral")) guideMe();
            if (loaded.containsKey("herbsandharvest")) herbsGuide();
            if (loaded.containsKey("undergarden")) hostEffects(HostEffects.UNDERGARDEN);
        }
        if (plan.scenario.equals("aenet") && GuideMeBook.useAe(plan.minecraft) && loaded.containsKey("guideme")) guideMe();
        if (plan.scenario.equals("transmog")) transmogCharacter();
        if (plan.scenario.equals("energized")) for (var cart : EnergizedFixture.Cart.routes(plan.minecraft))
            cart(cart.label, cart.menu, p -> cart.place(Client.level(p), p, origin));
        if (plan.scenario.equals("fieldnet") && plan.minecraft.equals("26.1.2"))
            new BblEditors(plan.minecraft, () -> Client.screen(mc), this::server, () -> pending.isDone(),
                    this::captureStandalone, (name, start, ready, verify, ticks) ->
                        steps.add(new Step(name, start, ready, ticks, verify))).schedule();
        if (plan.scenario.equals("railedit"))
            new RailEditors(plan.minecraft, () -> origin, () -> Client.screen(mc),
                    action -> server(p -> action.accept(p, Client.level(p))), () -> pending.isDone(),
                    this::captureStandalone, (name, start, ready, verify, ticks) ->
                        steps.add(new Step(name, start, ready, ticks, verify))).schedule();
        if (plan.scenario.equals("railfleet")) for (var cart : RailFixture.Cart.values())
            if (cart.supported(plan.minecraft)) cart(cart.label, cart.menu, p -> cart.place(Client.level(p), p, origin));
        if (plan.scenario.equals("steves")) cart(SteveCartFixture.CART, SteveCartFixture.MENU,
                p -> SteveCartFixture.vehicle(p, Client.level(p), origin));
        if (!itemsFirst) plan.items.forEach(this::heldItem);
        if (plan.scenario.equals("modular")) {
            steps.add(new Step("mr-filter-sync", () -> require(staleRegex.isEmpty(),
                    "Modular Routers did not apply its own GUI replies " + staleRegex),
                    () -> true, 0, () -> {}));
        }
        if (plan.scenario.equals("aeworn")) wornTerminal();
        if (plan.scenario.equals("aenet")) remoteTerminal();
        if (mcjty) rfTools();
        if (plan.scenario.equals("energized")) {
            standaloneItem("energy-book", EnergizedFixture.BOOK, "EnergizedPowerBookScreen");
            energyLectern();
        }
        if (plan.items.containsKey("logic-array")) noteBoard();
        if (plan.scenario.equals("engineering")) crateCart();
        if (plan.scenario.equals("colony")) {
            blockUi();
            settlement();
        }
        if (plan.scenario.equals("crashui")) {
            steps.add(new Step("cu-prepare", () -> server(CrashUtilitiesFixture::prepare),
                    () -> pending.isDone() && CrashUtilitiesFixture.conserved(mc.player), 7, () -> {}));
            steps.add(new Step("cu-dashboard", () -> CrashUtilitiesFixture.open(mc),
                    () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().equals(CrashUtilitiesFixture.DASHBOARD),
                    12, () -> {
                frames.put("cu-dashboard", new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                        mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("cu-dashboard");
            }));
            steps.add(new Step("cu-player", () -> CrashUtilitiesFixture.request(mc.player),
                    () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().equals(CrashUtilitiesFixture.VIEWER)
                            && CrashUtilitiesFixture.inspecting(mc.player), 12, () -> capture("cu-player", "")));
            close("cu-player", false);
            for (boolean ender : new boolean[]{false, true}) {
                String name = ender ? "cu-ender" : "cu-open";
                boolean viewer = !ender && plan.minecraft.equals("1.20.1");
                steps.add(new Step(name, () -> server(p ->
                        CrashUtilitiesFixture.inspectByCommand(mc.getSingleplayerServer(), p, ender)),
                        () -> pending.isDone() && Client.screen(mc) instanceof AbstractContainerScreen<?>
                                && (viewer ? CrashUtilitiesFixture.inspecting(mc.player)
                                        : CrashUtilitiesFixture.commandMenu(mc.player.containerMenu, ender)),
                        10, () -> capture(name, "")));
                close(name, false);
            }
            steps.add(new Step("cu-verify", () -> server(p -> require(CrashUtilitiesFixture.conserved(p),
                    "Viewer altered inventory")), () -> pending.isDone() && CrashUtilitiesFixture.conserved(mc.player), 6, () -> {}));
        }
        if (plan.scenario.equals("enderlinks")) enderLinks();
        if (plan.scenario.equals("compactrooms")) compactRooms();
        if (plan.scenario.equals("pantry") && plan.blocks.containsKey("host-rice")) {
            for (var sign : InheritedMenus.Sign.canvas(plan.minecraft)) nativeSign(sign);
            hostEffects(HostEffects.DELIGHT);
        }
        if (plan.scenario.equals("pantry") && plan.blocks.containsKey("host-supp-safe")) {
            merchant(HostedMerchant.red());
            for (var editor : SupplementaryEditor.values()) supplementaryEditor(editor);
        }
        if (plan.scenario.equals("witchtrades")) witchTrades();
        if (plan.scenario.equals("witchmagic")) witchMagic();
        if (plan.scenario.equals("waystones")) waystones();
        if (plan.scenario.equals("epitaphs")) {
            var backup = new EpitaphFixture();
            steps.add(new Step("ep-save", () -> server(p -> backup.save(mc.getSingleplayerServer(), p)),
                    () -> pending.isDone(), 6, () -> {}));
            if (plan.minecraft.equals("26.1.2")) {
                steps.add(new Step("ep-preview", () -> server(p -> backup.preview(mc.getSingleplayerServer(), p)),
                        () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && EpitaphFixture.previewing(mc.player),
                        9, () -> capture("ep-preview", "")));
                close("ep-preview", false);
            }
            steps.add(new Step("ep-recover", () -> server(p -> backup.recover(mc.getSingleplayerServer(), p)),
                    () -> pending.isDone() && EpitaphFixture.restored(mc.player), 12, () -> {}));
            inventory("ep-restored", 8);
        }
        if (plan.scenario.equals("pncwork")) pneumaticHelmet();
        if (plan.refinedStick) refinedStick();
        if (plan.scenario.equals("mekdevices")) {
            moduleTweaker();
            robit();
        }
        if (plan.scenario.equals("aeflux") || plan.scenario.equals("enderdrives"))
            for (var disk : AeFluxFixture.disks()) enderDisk(disk);
        if (plan.scenario.equals("endfilter")) enderCoordinates();
        if (plan.scenario.equals("enderio") && !plan.minecraft.equals("1.20.1")) enderBundle();
        if (plan.scenario.startsWith("mobile") || plan.scenario.startsWith("mounted")) new MobileReference().schedule();
        if (plan.scenario.equals("backpack")) new MobileReference().portableBackpack();
        if (plan.scenario.equals("stash")) new MobileReference().stashReopen();
        for (var scene : FlyPonder.scenes(plan.scenario, plan.minecraft)) ponder(scene);
        if (plan.scenario.equals("flyjei") || plan.scenario.equals("flycolor")) {
            for (var recipe : FlyRecipe.pages(plan.scenario)) flyRecipe(recipe);
            if (plan.scenario.equals("flyjei")) flyGoggles();
        }
        if (plan.scenario.equals("silent") && !plan.minecraft.equals("1.20.1")) {
            steps.add(new Step("gems-seed", () -> server(p -> SilentFixture.seedFlavor(p, Client.item(SilentFixture.MEAL))),
                    () -> mc.player.getInventory().getItem(9).is(Client.item(SilentFixture.MEAL)), 6, () -> {}));
            steps.add(new Step("gems-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                    () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
            steps.add(new Step("gems-flavor", () -> {
                var slot = playerSource(9);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(9), 10, () -> {
                require(SilentFixture.flavor(mc), "Expected one translated Silent's Gems description");
                capture("gems-flavor", "");
            }));
            close("gems-flavor", false);
        }
        if (plan.scenario.equals("atm10")) amendments();
        if (plan.scenario.equals("atm10") || plan.scenario.equals("atm11")) laserGuide();
        if (plan.scenario.equals("cloudglass")) for (var phase : CloudGlass.values()) {
            steps.add(new Step(phase.label, () -> server(p -> phase.place(p, this::placeStructure)),
                    () -> pending.isDone() && Client.screen(mc) == null && phase.present(mc.player), 10,
                    () -> worldFrame(phase.label)));
            if (phase != CloudGlass.CLEAR) inventory(phase.label + "-gear", 9);
        }
        if (plan.scenario.equals("atm10") || plan.scenario.equals("colorwheel")) query(new PackChat(plan.minecraft, false));
        steps.add(new Step("resource-pack-reload", () -> pending = mc.reloadResourcePacks(),
                () -> !Client.overlay(mc), 15, () -> {}));
        inventory("inventory-after-resource-reload", 10);
        // The original ATM11 pack can abort Creative population on Theurgy's
        // duplicate stack. Preserve independent block captures and still fail the run.
        if (plan.scenario.equals("atm11")) creativeSearch();
        if (plan.scenario.equals("atm10") || plan.scenario.equals("atm11")) filters();
        if (plan.scenario.equals("adastra")) astraFlight();
        if (plan.scenario.equals("theurgy")) {
            theurgyHud();
            theurgyCreative();
        }
        if (plan.scenario.equals("flow") && plan.minecraft.equals("26.3"))
            steps.add(new Step("pipe-md-physical-tabs", () -> require(missedFlowClicks.isEmpty(),
                    "Modern Dynamics ignored SDL left " + missedFlowClicks
                            + ". Legacy button frames are diagnostic only."), () -> true, 0, () -> {}));
        // This deliberately synthetic hit can disconnect the upstream game. Keep it last.
        if (plan.blocks.containsKey(BOUNDARY)) container(BOUNDARY, plan.blocks.get(BOUNDARY));
    }

    private net.minecraft.client.gui.components.AbstractWidget advancementButton() {
        var buttons = containerScreen().children().stream().filter(child -> child.getClass().getName()
                .equals("betteradvancements.common.gui.BetterAdvancementsScreenButton")).toList();
        require(buttons.size() == 1, "Expected a single Better Advancements inventory tab");
        return (net.minecraft.client.gui.components.AbstractWidget) buttons.get(0);
    }

    private Object attributeField(String name) {
        String mod = plan.minecraft.equals("1.20.1") ? "attributeslib" : "apothic_attributes";
        var panels = containerScreen().children().stream().filter(child -> child.getClass().getName()
                .equals("dev.shadowsoffire." + mod + ".client.AttributesGui")).toList();
        require(panels.size() == 1, "Expected one attributes panel on the inventory");
        try {
            var panel = panels.get(0);
            var field = panel.getClass().getDeclaredField(name);
            field.setAccessible(true);
            return field.get(panel);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot inspect native attribute panel " + name, error);
        }
    }

    private void clickAttributeButton(String name) {
        var button = (net.minecraft.client.gui.components.AbstractWidget) attributeField(name);
        Client.clickAbsolute(containerScreen(), button.getX() + 5, button.getY() + 5);
    }

    private void attributes() {
        int[] total = new int[1];
        steps.add(new Step("attributes-setup", () -> server(p -> {
            var server = mc.getSingleplayerServer();
            var source = server.createCommandSourceStack().withSuppressedOutput();
            server.getCommands().performPrefixedCommand(source, "gamemode survival @a");
            server.getCommands().performPrefixedCommand(source, "effect give @a minecraft:strength infinite 1 true");
        }), () -> !mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("attributes-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 12, () -> {}));
        steps.add(new Step("attributes-expand", () -> clickAttributeButton("toggleBtn"),
                () -> (boolean) attributeField("open"), 9, () -> {
                    total[0] = ((List<?>) attributeField("data")).size();
                    require(total[0] > 6, "Not enough attribute rows for a full page");
                    capture("attributes-native", "");
                }));
        steps.add(new Step("attributes-hover", () -> pointer(mc, containerScreen(),
                (int) attributeField("leftPos") + 45, (int) attributeField("topPos") + 24),
                () -> true, 8, () -> capture("attributes-tooltip", "")));
        steps.add(new Step("attributes-filter", () -> clickAttributeButton("hideUnchangedBtn"), () -> {
            int count = ((List<?>) attributeField("data")).size();
            return count > 0 && count < total[0];
        }, 9, () -> capture("attributes-filtered", "")));
        close("attributes", false);
    }

    private void advancements() {
        steps.add(new Step("advancements-seed", () -> server(player -> {
            var server = mc.getSingleplayerServer();
            var source = server.createCommandSourceStack().withSuppressedOutput();
            server.getCommands().performPrefixedCommand(source, "gamemode survival @a");
            server.getCommands().performPrefixedCommand(source, "advancement grant @a until minecraft:story/mine_stone");
        }), () -> true, 15, () -> {}));
        steps.add(new Step("advancements-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {}));
        boolean missingTab = plan.minecraft.equals("1.20.1") && loaded.containsKey("fabricloader");
        if (missingTab) {
            steps.add(new Step("advancements-missing-tab", () -> {}, () -> true, 8, () -> {
                require(containerScreen().children().stream().noneMatch(child -> child.getClass().getName()
                        .equals("betteradvancements.common.gui.BetterAdvancementsScreenButton")),
                        "Recheck the Fabric 1.20.1 release, a native tab is now present");
                capture("advancements-native", "");
            }));
            close("advancements-inventory", false);
        } else {
            steps.add(new Step("advancements-hover", () -> {
                var tab = advancementButton();
                pointer(mc, containerScreen(), tab.getX() + 14, tab.getY() + 14);
            }, () -> advancementButton().isHoveredOrFocused(), 8, () -> capture("advancements-native", "")));
        }
        steps.add(new Step("advancements-tree", () -> {
            if (missingTab) {
                // Exercise the release's MinecraftMixin interception of the vanilla screen.
                try {
                    var connection = mc.player.connection;
                    var tracker = connection.getClass().getMethod("getAdvancements").invoke(connection);
                    var type = Class.forName("net.minecraft.client.gui.screens.advancements.AdvancementsScreen");
                    Client.screen(mc, (net.minecraft.client.gui.screens.Screen)
                            type.getConstructor(tracker.getClass()).newInstance(tracker));
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Could not open the vanilla advancement tree", failure);
                }
            } else {
                var tab = advancementButton();
                Client.clickAbsolute(containerScreen(), tab.getX() + 14, tab.getY() + 14);
            }
        }, () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().endsWith(".BetterAdvancementsScreen"),
                16, () -> {
            frames.put("advancements-tree", new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
            saveFrame("advancements-tree");
        }));
        steps.add(new Step("advancements-return", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 6, () -> {}));
    }

    private void flyGoggles() {
        var test = FlyGoggles.resolve(Client::block, Client::item);
        steps.add(new Step("fly-drain-ready", () -> server(p -> test.prepare(Client.level(p), p, origin)),
                () -> test.ready(mc, origin), 8, () -> {}));
        steps.add(new Step("fly-drain-apply", () -> FlyGoggles.install(mc, origin),
                () -> Client.screen(mc) == null && test.installed(mc.level, mc.player, origin, false)
                        && !FlyGoggles.visible(origin), 10, () -> flyHudFrame("fly-drain")));
        steps.add(new Step("fly-drain-cost", () -> server(p -> {
            require(test.installed(Client.level(p), p, origin, false), "Missing installed grindstone");
            FlyGoggles.give(p, test.goggles());
        }), () -> mc.player.getMainHandItem().is(test.goggles()), 5, () -> {}));
        steps.add(new Step("fly-goggles-equip", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) == null && test.installed(mc.level, mc.player, origin, true)
                        && FlyGoggles.visible(origin), 16, () -> flyHudFrame("fly-goggles")));
        steps.add(new Step("fly-goggles-leave", () -> FlyGoggles.lookAway(mc), () -> !FlyGoggles.visible(origin),
                6, () -> server(p -> require(test.installed(Client.level(p), p, origin, true), "Lost goggles or drain"))));
    }

    private void flyHudFrame(String label) {
        frames.put(label, new Frame("create_enchantment_industry:grindstone_drain", "", "minecraft:inventory",
                mc.player.inventoryMenu.slots.size(), mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(label);
    }

    private void flyRecipe(FlyRecipe recipe) {
        String label = recipe.label;
        var item = Client.item(recipe.source);
        steps.add(new Step(label + "-seed", () -> server(p -> FlyPonder.seed(p, item)),
                () -> FlyPonder.retained(mc.player, item), 6, () -> {}));
        steps.add(new Step(label + "-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 6, () -> {}));
        steps.add(new Step(label + "-hover", () -> {
            var slot = playerSource(FlyPonder.SLOT);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(FlyPonder.SLOT), 5, () -> {}));
        steps.add(new Step(label + "-lookup", () -> recipe.lookup(mc), () -> NativeJei.open(Client.screen(mc)),
                7, () -> recipe.selectNative(Client.screen(mc))));
        steps.add(new Step(label, () -> {}, () -> NativeJei.open(Client.screen(mc)), 10,
                () -> captureStandalone(label, recipe.source)));
        steps.add(new Step(label + "-return", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) instanceof InventoryScreen, 5, () -> server(p ->
                    require(FlyPonder.retained(p, item), "Lost recipe subject " + recipe.source))));
        close(label, false);
    }

    private void ponder(FlyPonder scene) {
        String label = scene.label;
        var item = Client.item(scene.source);
        steps.add(new Step(label + "-seed", () -> server(p -> FlyPonder.seed(p, item)),
                () -> FlyPonder.retained(mc.player, item), 5, () -> {}));
        steps.add(new Step(label + "-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 6, () -> {}));
        steps.add(new Step(label + "-hover", () -> {
            var slot = playerSource(FlyPonder.SLOT);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> scene.tracking(item), 7, () -> capture(label + "-hover", scene.source)));
        steps.add(new Step(label + "-hold", () -> {
            FlyPonder.referenceHeldKey = scene.key();
            scene.requireHeld(mc, plan.minecraft, true);
        }, () -> scene.open(Client.screen(mc)), 0, () -> {
            FlyPonder.referenceHeldKey = -1;
            scene.requireHeld(mc, plan.minecraft, false);
        }));
        steps.add(new Step(label, () -> {}, () -> scene.playing(Client.screen(mc), item),
                4, () -> captureStandalone(label, scene.source)));
        steps.add(new Step(label + "-back", () -> scene.back(Client.screen(mc)),
                () -> Client.screen(mc) instanceof InventoryScreen, 6, () -> {
                    require(FlyPonder.retained(mc.player, item), "Lost Ponder subject " + scene.source);
                    server(p -> require(FlyPonder.retained(p, item), "Server lost " + scene.source));
                }));
        close(label, false);
    }

    private void inventory(String name, int delay) {
        steps.add(new Step(name, () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, delay, () -> capture(name, "")));
        close(name, false);
    }

    private net.minecraft.client.gui.components.Button patchouliButton() {
        for (var child : containerScreen().children())
            if (child instanceof net.minecraft.client.gui.components.Button button
                && child.getClass().getName().equals(PatchouliFixture.BUTTON)) return button;
        throw new IllegalStateException("Patchouli did not replace the native inventory recipe button");
    }

    private Slot playerSource(int slot) {
        return containerScreen().getMenu().slots.stream()
            .filter(s -> s.container == mc.player.getInventory() && s.getContainerSlot() == slot)
            .findFirst().orElseThrow();
    }

    private void scans() {
        steps.add(new Step("scans-seed", () -> server(p -> ScanFixture.seed(p, Client.item(ScanFixture.TOOL))),
            () -> mc.player.getInventory().getItem(ScanFixture.HELD).is(Client.item(ScanFixture.TOOL)), 8, () -> {}));
        steps.add(new Step("scans-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        steps.add(new Step("scans-hold", () -> Client.click(containerScreen(), playerSource(ScanFixture.HELD)),
            () -> mc.player.inventoryMenu.getCarried().is(Client.item(ScanFixture.TOOL)), 6, () -> {}));
        steps.add(new Step("scans-hover", () -> {
            var slot = playerSource(ScanFixture.CLAY);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 10, () -> capture("scans-hover", "")));
        steps.add(new Step("scans-learned", () -> {}, () -> ScanFixture.known(mc.player, Items.CLAY_BALL),
            10, () -> capture("scans-learned", "")));
        steps.add(new Step("scans-self", () -> Client.hover(mc, containerScreen(), 51, 39),
            () -> true, 10, () -> capture("scans-self", "")));
        steps.add(new Step("scans-store", () -> Client.click(containerScreen(), playerSource(ScanFixture.HELD)),
            () -> mc.player.inventoryMenu.getCarried().isEmpty()
                && mc.player.getInventory().getItem(ScanFixture.HELD).is(Client.item(ScanFixture.TOOL)), 6, () -> {}));
        close("scans-inventory", false);
    }

    private void researchRelic() {
        steps.add(new Step("relics-necklace", () -> server(p ->
            RelicsFixture.researchItem(p, Client.item(RelicsFixture.NECKLACE))),
            () -> mc.player.getInventory().getItem(10).is(Client.item(RelicsFixture.NECKLACE)), 8, () -> {}));
        steps.add(new Step("relics-research-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {}));
        steps.add(new Step("relics-hint", () -> {
            var slot = playerSource(10);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 8, () -> capture("relics-hint", "")));
        steps.add(new Step("relics-hold", () -> RelicsFixture.researchHeld = true,
            () -> RelicsFixture.progress() > 0, 5, () -> capture("relics-hold", "")));
        steps.add(new Step("relics-research", () -> {}, () -> RelicsFixture.description(Client.screen(mc)),
            14, () -> {
                RelicsFixture.researchHeld = false;
                frames.put("relics-research", new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("relics-research");
            }));
        steps.add(new Step("relics-return", () -> Client.screen(mc).onClose(),
            () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        close("relics-research", false);
    }

    private void relics() {
        researchRelic();
        if (plan.minecraft.equals("1.20.1")) return;
        steps.add(new Step("relics-seed", () -> server(p ->
            RelicsFixture.seed(p, Client.item("relics:astral_satchel"), true)),
            () -> RelicsFixture.eligible(mc.player, Client.item("relics:astral_satchel")), 8, () -> {}));
        steps.add(new Step("relics-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {}));
        steps.add(new Step("relics-point", () -> {
            var slot = playerSource(RelicsFixture.BAG);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 8, () -> {}));
        steps.add(new Step("relics-open", () -> RelicsFixture.click(mc, 1), RelicsFixture::ready, 16,
            () -> capture("relics-open", "")));
        steps.add(new Step("relics-center", () -> {
            var center = RelicsFixture.center();
            pointer(mc, containerScreen(), (int) center[0], (int) center[1]);
        }, () -> true, 6, () -> {}));
        steps.add(new Step("relics-drag", () -> RelicsFixture.drag(mc, containerScreen(), RelicsFixture.center(),
                new double[] {mc.getWindow().getGuiScaledWidth() - 132, 100}),
            RelicsFixture::ready, 9, () -> capture("relics-dragged", "")));
        steps.add(new Step("relics-stone", () -> Client.click(containerScreen(), playerSource(RelicsFixture.SOURCE)),
            () -> mc.player.inventoryMenu.getCarried().getCount() == 7, 6, () -> {}));
        steps.add(new Step("relics-deposit", () -> {
            var center = RelicsFixture.center();
            pointer(mc, containerScreen(), (int) center[0], (int) center[1]);
            RelicsFixture.click(mc, 0);
            pointer(mc, containerScreen(), 5, 5);
        }, () -> RelicsFixture.ready() && RelicsFixture.conserved(mc.player, 7), 12,
            () -> capture("relics-filled", "")));
        steps.add(new Step("relics-hover", () -> {
            var icon = RelicsFixture.icon();
            pointer(mc, containerScreen(), (int) icon[0], (int) icon[1]);
        }, RelicsFixture::hovered, 8, () -> capture("relics-hovered", "")));
        close("relics-inventory", false);
        steps.add(new Step("relics-server", () -> server(p ->
            require(RelicsFixture.conserved(p, 7), "Satchel changed item totals")), RelicsFixture::clear, 4, () -> {}));
        steps.add(new Step("relics-large", () -> server(p -> RelicsFixture.largeEntry(p, false)),
            () -> RelicsFixture.stored(mc.player, 72), 8, () -> {}));
        steps.add(new Step("relics-large-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 9, () -> {
                var slot = playerSource(RelicsFixture.BAG);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }));
        steps.add(new Step("relics-large-point", () -> {}, () -> true, 6, () -> RelicsFixture.click(mc, 1)));
        steps.add(new Step("relics-large-open", () -> {}, RelicsFixture::ready, 14, () -> {
            var point = RelicsFixture.emptySpace();
            pointer(mc, containerScreen(), (int) point[0], (int) point[1]);
        }));
        steps.add(new Step("relics-large-move", () -> RelicsFixture.moveFull(mc, containerScreen()), RelicsFixture::ready, 12, () -> {
            var icon = RelicsFixture.icon();
            pointer(mc, containerScreen(), (int) icon[0], (int) icon[1]);
        }));
        steps.add(new Step("relics-large-hover", () -> {}, RelicsFixture::hovered, 7, () -> RelicsFixture.click(mc, 0)));
        steps.add(new Step("relics-large-hold", () -> {}, RelicsFixture::held, 6, () -> {
            var slot = playerSource(RelicsFixture.SOURCE);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }));
        steps.add(new Step("relics-large-ready", () -> {}, () -> true, 6, () -> {
            var screen = containerScreen();
            var first = playerSource(RelicsFixture.SOURCE);
            var second = playerSource(RelicsFixture.SOURCE + 1);
            int left = (int) screenField(screen, "leftPos") + 8;
            int top = (int) screenField(screen, "topPos") + 8;
            RelicsFixture.button(mc, 0, 1);
            Client.hover(mc, screen, second.x + 8, second.y + 8);
            RelicsFixture.crossing(screen, new double[]{left + first.x, top + first.y},
                new double[]{left + second.x, top + second.y});
        }));
        steps.add(new Step("relics-preview", () -> {}, () -> RelicsFixture.previewing(mc.player),
            8, () -> capture("relics-preview", "")));
        steps.add(new Step("relics-distributed", () -> RelicsFixture.button(mc, 0, 0),
            () -> RelicsFixture.distributed(mc.player) && RelicsFixture.released(), 9, () -> capture("relics-distributed", "")));
        close("relics-distribution", false);
        steps.add(new Step("relics-distribution-server", () -> server(p ->
            require(RelicsFixture.distributed(p), "Distributed items changed on the server")), RelicsFixture::clear, 5, () -> {}));
    }

    private void transmogTable(String id) {
        steps.add(new Step("transmog-seed", () -> server(p -> {
            TransmogFixture.seed(p);
            p.containerMenu.broadcastFullState();
        }), () -> playerSource(11).getItem().is(Items.AMETHYST_SHARD), 6, () -> {}));
        for (int index : List.of(0, 1, 2)) {
            steps.add(new Step("transmog-grab-" + index, () -> Client.click(containerScreen(), playerSource(9 + index)),
                () -> !mc.player.containerMenu.getCarried().isEmpty(), 4, () -> {}));
            steps.add(new Step("transmog-insert-" + index, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(index)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        }
        steps.add(new Step("transmog-preview", () -> {}, () ->
            TransmogFixture.state(mc.player.containerMenu, mc.player, false, false), 10, () -> capture("transmog-preview", id)));
        for (int index : List.of(3, 1)) {
            steps.add(new Step("transmog-retrieve-" + index, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(index)),
                () -> !mc.player.containerMenu.getCarried().isEmpty(), 4, () -> {}));
            steps.add(new Step("transmog-store-" + index, () -> Client.click(containerScreen(), playerSource(index == 3 ? 9 : 10)),
                () -> TransmogFixture.state(mc.player.containerMenu, mc.player, true, index == 1),
                8, () -> { if (index == 3) capture("transmog-used", id); }));
        }
        steps.add(new Step("transmog-server", () -> server(p -> require(TransmogFixture.state(p.containerMenu, p, true, true),
            "Transmog did not preserve its source helmet or charge exactly one use")), () -> true, 3, () -> {}));
    }

    private void transmogCharacter() {
        steps.add(new Step("transmog-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 9, () -> {}));
        steps.add(new Step("transmog-equip-grab", () -> Client.click(containerScreen(), mc.player.inventoryMenu.getSlot(9)),
            () -> TransmogFixture.transformed(mc.player.inventoryMenu.getCarried()), 4, () -> {}));
        steps.add(new Step("transmog-equip", () -> Client.click(containerScreen(), mc.player.inventoryMenu.getSlot(5)),
            () -> TransmogFixture.equipped(mc.player, true), 5, () -> {}));
        for (String mode : List.of("OFF", "IN_WORLD", "EVERYWHERE")) {
            String name = "transmog-" + (mode.equals("IN_WORLD") ? "world" : mode.toLowerCase(java.util.Locale.ROOT));
            steps.add(new Step(name, () -> {
                TransmogFixture.mode(mode);
                Client.hover(mc, containerScreen(), 51, 36);
            }, () -> TransmogFixture.equipped(mc.player, true), 11, () -> capture(name, "")));
        }
        steps.add(new Step("transmog-restore", () -> TransmogFixture.mode("IN_WORLD"), () -> true, 2, () -> {}));
        steps.add(new Step("transmog-unequip", () -> Client.click(containerScreen(), mc.player.inventoryMenu.getSlot(5)),
            () -> TransmogFixture.transformed(mc.player.inventoryMenu.getCarried()), 5, () -> {}));
        steps.add(new Step("transmog-store", () -> Client.click(containerScreen(), mc.player.inventoryMenu.getSlot(9)),
            () -> TransmogFixture.equipped(mc.player, false), 5, () -> {}));
        close("transmog-inventory", false);
        String table = "transmog:transmogrification_table";
        steps.add(new Step("transmog-reopen", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin)),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && mc.player.containerMenu != mc.player.inventoryMenu
                    && TransmogFixture.state(mc.player.containerMenu, mc.player, true, true),
            9, () -> capture("transmog-reopen", table)));
        steps.add(new Step("transmog-take", () -> Client.click(containerScreen(), playerSource(9)),
            () -> TransmogFixture.transformed(mc.player.containerMenu.getCarried()), 5, () -> {}));
        steps.add(new Step("transmog-strip", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
            () -> TransmogFixture.removal(mc.player.containerMenu, mc.player, false), 8, () -> capture("transmog-strip", table)));
        steps.add(new Step("transmog-strip-sync", () -> server(p ->
            require(TransmogFixture.removal(p.containerMenu, p, false), "Missing removal preview")), () -> pending.isDone(), 4, () -> {}));
        steps.add(new Step("transmog-shift", () -> {
            var screen = containerScreen();
            var slot = screen.getMenu().getSlot(3);
            HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                (int) screenField(screen, "topPos") + slot.y + 8);
        }, () -> TransmogFixture.removal(mc.player.containerMenu, mc.player, true), 9, () -> capture("transmog-shift", table)));
        steps.add(new Step("transmog-shift-sync", () -> server(p ->
            require(TransmogFixture.removal(p.containerMenu, p, true), "Invalid payment or duplicate helmet")),
            () -> pending.isDone(), 4, () -> {}));
        close("transmog-reopen", false);
    }

    private void tooltips() {
        steps.add(new Step("tooltips-mode", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
            () -> mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("tooltips-open", () -> Client.screen(mc, new CreativeModeInventoryScreen(
            mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
            () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 12, () -> {}));
        for (String mode : org.siu.fixture.TooltipFixture.MODES) {
            String frame = "tooltips-" + mode;
            steps.add(new Step(frame, () -> {
                org.siu.fixture.TooltipFixture.mode(mc, mode);
                if (mode.equals("search")) Client.click(containerScreen(), 178, -14);
                var slot = containerScreen().getMenu().getSlot(0);
                if (!slot.hasItem()) throw new IllegalStateException("Empty creative first slot");
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> true, 11, () -> capture(frame, "")));
        }
        close("tooltips-creative", false);
        steps.add(new Step("tooltips-reset", () -> {
            org.siu.fixture.TooltipFixture.mode(mc, "reset");
            server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL));
        }, () -> !mc.player.isCreative(), 8, () -> {}));
    }

    private void laserGuide() {
        var node = Client.item(PatchouliFixture.NODE);
        var guide = Client.item(PatchouliFixture.GUIDE);
        steps.add(new Step("laser-guide-seed", () -> server(p -> PatchouliFixture.seed(p, plan.minecraft, node)),
                () -> PatchouliFixture.ready(mc.player, guide, node), 8, () -> {}));
        steps.add(new Step("laser-guide-book", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> PatchouliFixture.opened(Client.screen(mc), false), 12,
                () -> captureStandalone("laser-guide-book", PatchouliFixture.LASER)));
        steps.add(new Step("laser-guide-close", () -> Client.screen(mc).onClose(), () -> Client.screen(mc) == null,
                8, () -> {}));
        steps.add(new Step("laser-guide-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {
            require(containerScreen().children().stream().noneMatch(c -> c.getClass().getName().equals(PatchouliFixture.BUTTON)),
                    "Unexpected inventory guide under default settings");
            var slot = playerSource(9);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }));
        steps.add(new Step("laser-guide-hover", () -> {}, () -> true, 10, () -> capture("laser-guide-tooltip", "")));
        steps.add(new Step("laser-guide-control", () -> PatchouliFixture.control(true),
                () -> !(Client.screen(mc) instanceof InventoryScreen), 15, () -> {
            PatchouliFixture.control(false);
            require(PatchouliFixture.opened(Client.screen(mc), true), "Unexpected Laser Node entry");
            captureStandalone("laser-guide-entry", PatchouliFixture.NODE);
        }));
        steps.add(new Step("laser-guide-exit", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && PatchouliFixture.ready(mc.player, guide, node),
                8, () -> server(p -> require(PatchouliFixture.ready(p, guide, node), "Laser guide changed inventory"))));
    }

    private void patchouli() {
        steps.add(new Step("patchouli-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 15, () -> capture("patchouli-inventory", "")));
        steps.add(new Step("patchouli-hover", () -> {
            var widget = patchouliButton();
            pointer(mc, containerScreen(), widget.getX() + 8, widget.getY() + 8);
        }, () -> true, 8, () -> capture("patchouli-hover", "")));
        steps.add(new Step("patchouli-book", () -> {
            var widget = patchouliButton();
            Client.clickAbsolute(containerScreen(), widget.getX() + 8, widget.getY() + 8);
        }, () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().startsWith("vazkii.patchouli.client.book.gui.GuiBook"),
            10, () -> {
                frames.put("patchouli-book", new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("patchouli-book");
            }));
        steps.add(new Step("close-patchouli", () -> Client.screen(mc).onClose(),
            () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 6, () -> {}));
    }

    private void searchOverlays() {
        steps.add(new Step("overlays-seed", () -> server(player -> {
            player.getInventory().setItem(9, new ItemStack(Items.DIRT, 3));
            player.getInventory().setItem(10, new ItemStack(Items.CRAFTING_TABLE));
            player.inventoryMenu.broadcastChanges();
        }), () -> mc.player.getInventory().getItem(10).is(Items.CRAFTING_TABLE), 6, () -> {}));
        steps.add(new Step("overlays-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 25, () -> {}));
        steps.add(new Step("overlays-filter", () -> toggleSearch("crafting table"), () -> true, 14,
            () -> capture("overlays-filter", "")));
        steps.add(new Step("overlays-off", () -> toggleSearch("crafting table"), () -> true, 10,
            () -> capture("overlays-off", "")));
        close("overlays-inventory", false);
    }

    private void toggleSearch(String text) {
        try {
            var module = Class.forName("at.ridgo8.moreoverlays.itemsearch.JeiModule");
            var renderer = Class.forName("at.ridgo8.moreoverlays.itemsearch.GuiRenderer");
            var instance = renderer.getField("INSTANCE").get(null);
            var active = renderer.getMethod("isEnabled");
            boolean initial = (boolean) active.invoke(instance);
            var edit = (net.minecraft.client.gui.components.EditBox) module.getMethod("getJEITextField").invoke(null);
            Class.forName("mezz.jei.api.runtime.IIngredientFilter").getMethod("setFilterText", String.class)
                .invoke(module.getField("filter").get(null), text);
            pointer(mc, containerScreen(), edit.getX() + 5, edit.getY() + 5);
            NativeJei.leftClick(mc);
            NativeJei.leftClick(mc);
            if (loaded.containsKey("fabricloader") && "1.24.4".equals(loaded.get("moreoverlays"))) {
                // This publisher mixin ignores alternating EditBox.onClick invocations.
                // Document the missed double-click, then reach the actual active state
                // through the same input callback. Never write the mod's state here.
                var first = net.minecraft.client.gui.components.EditBox.class.getDeclaredField("firstClick");
                var handled = net.minecraft.client.gui.components.EditBox.class.getDeclaredField("handleThisInvocation");
                first.setAccessible(true);
                handled.setAccessible(true);
                require(initial == (boolean) active.invoke(instance) && first.getLong(edit) > 0,
                        "Expected one accepted press from the 1.24.4 Fabric double-click");
                System.out.println("ATM_REFERENCE_OVERLAYS missed-double-click enabled=" + initial);
                boolean skipNext = handled.getBoolean(edit);
                NativeJei.leftClick(mc);
                System.out.println("ATM_REFERENCE_OVERLAYS third-click enabled=" + active.invoke(instance));
                if (skipNext) {
                    require(initial == (boolean) active.invoke(instance) && !handled.getBoolean(edit),
                            "Publisher did not skip the alternate press");
                    NativeJei.leftClick(mc);
                    System.out.println("ATM_REFERENCE_OVERLAYS fourth-click enabled=" + active.invoke(instance));
                }
                require(first.getLong(edit) == 0 && initial != (boolean) active.invoke(instance),
                        "More Overlays failed after two accepted EditBox clicks");
            } else {
                require(initial != (boolean) active.invoke(instance), "Native JEI double-click did not toggle highlighting");
            }
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot operate native JEI search", failure);
        }
    }

    private void selectCreativeCategory(net.minecraft.world.item.CreativeModeTab tab) {
        try {
            // Tab pagination differs by loader. Use the actual vanilla selection method.
            var select = CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", net.minecraft.world.item.CreativeModeTab.class);
            select.setAccessible(true);
            select.invoke(containerScreen(), tab);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private void darkmode() {
        steps.add(new Step("darkmode-native", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 12, () -> capture("darkmode-native", "")));
        steps.add(new Step("darkmode-native-dark", () -> {
            var button = org.siu.fixture.DarkModeFixture.original(containerScreen().children(), plan.minecraft);
            Client.clickAbsolute(containerScreen(), button.getX() + 30, button.getY() + 10);
        }, () -> Client.screen(mc) instanceof InventoryScreen, 15, () -> capture("darkmode-native-dark", "")));
        close("darkmode-native-dark", false);
    }

    private void fastbench() {
        for (boolean visible : new boolean[]{false, true}) {
            String name = "fastbench-character" + (visible ? "-restored" : "");
            steps.add(new Step(name, () -> {
                require(FastBenchFixture.hidden(), "Expected the default FastWorkbench setting");
                if (visible) FastBenchFixture.hide(false);
                Client.screen(mc, new InventoryScreen(mc.player));
            }, () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {
                FastBenchFixture.assertNativeButton(containerScreen(), visible);
                capture(name, "");
            }));
            close(name, false);
        }
        steps.add(new Step("fastbench-reset", () -> FastBenchFixture.hide(true),
            FastBenchFixture::hidden, 4, () -> {}));
    }

    private void witchery() {
        steps.add(new Step("witchery-seed", () -> server(p -> WitcheryFixture.lock(p, true)),
            () -> WitcheryFixture.synced(mc.player, true), 8, () -> {}));
        steps.add(new Step("witchery-locked", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 9, () -> capture("witchery-locked", "")));
        steps.add(new Step("witchery-pick", () -> Client.click(containerScreen(), playerSource(WitcheryFixture.SOURCE)),
            () -> mc.player.inventoryMenu.getCarried().getCount() == 5, 6, () -> {}));
        steps.add(new Step("witchery-denied", () -> Client.click(containerScreen(), playerSource(WitcheryFixture.TARGET)),
            () -> mc.player.inventoryMenu.getCarried().getCount() == 5
                && mc.player.getInventory().getItem(WitcheryFixture.TARGET).isEmpty(), 8, () -> {}));
        steps.add(new Step("witchery-return", () -> Client.click(containerScreen(), playerSource(WitcheryFixture.SOURCE)),
            () -> mc.player.inventoryMenu.getCarried().isEmpty(), 7, () -> {}));
        steps.add(new Step("witchery-unlocked", () -> server(p -> WitcheryFixture.lock(p, false)),
            () -> WitcheryFixture.synced(mc.player, false), 8, () -> capture("witchery-unlocked", "")));
        steps.add(new Step("witchery-repick", () -> Client.click(containerScreen(), playerSource(WitcheryFixture.SOURCE)),
            () -> mc.player.inventoryMenu.getCarried().getCount() == 5, 6, () -> {}));
        steps.add(new Step("witchery-place", () -> Client.click(containerScreen(), playerSource(WitcheryFixture.TARGET)),
            () -> WitcheryFixture.moved(mc.player), 7, () -> server(p -> require(WitcheryFixture.moved(p), "Items lost after unlock"))));
        close("witchery-inventory", false);
        steps.add(new Step("witchery-mode", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
            () -> mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("witchery-open", () -> Client.screen(mc, new CreativeModeInventoryScreen(
            mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
            () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 12, () -> {}));
        steps.add(new Step("witchery-category", () -> selectCreativeCategory(WitcheryFixture.tab()),
            () -> WitcheryFixture.tab().getDisplayItems().size() > 45, 10, () -> capture("witchery-category", "")));
        steps.add(new Step("witchery-type", () -> Client.click(containerScreen(), 178, -14),
            () -> containerScreen().children().stream().anyMatch(child ->
                child instanceof net.minecraft.client.gui.components.EditBox box && box.visible),
            6, () -> CreativeInput.type(containerScreen(), WitcheryFixture.QUERY, plan.minecraft.equals("1.21.1"))));
        steps.add(new Step("witchery-result", () -> {}, () -> WitcheryFixture.result(containerScreen().getMenu().getSlot(0).getItem()),
            5, () -> {
                var slot = containerScreen().getMenu().getSlot(0);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }));
        steps.add(new Step("witchery-search", () -> {}, () -> true, 8, () -> capture("witchery-search", "")));
        close("witchery-creative", false);
        steps.add(new Step("witchery-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
            () -> !mc.player.isCreative(), 8, () -> {}));
    }

    private void astraFlight() {
        for (var flight : AstraFlight.values()) {
            var id = new java.util.concurrent.atomic.AtomicInteger(-1);
            String name = flight.name;
            steps.add(new Step(name + "-spawn", () -> server(p -> id.set(flight.spawn(p, Client.level(p), origin))),
                () -> mc.level.getEntity(id.get()) != null, 8, () -> {}));
            steps.add(new Step(name + "-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), 7, () -> {}));
            steps.add(new Step(name, () -> HostedInput.interact(mc, id.get(), plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && flight.contents(mc.player.containerMenu, mc.player, false),
                10, () -> {
                    mc.options.keyShift.setDown(false);
                    capture(name, flight.entity);
                }));
            steps.add(new Step(name + "-transfer", () -> {
                var slot = mc.player.containerMenu.getSlot(flight.sample);
                if (flight == AstraFlight.LANDER) {
                    // Upstream incorrectly treats recovery index 10 as a player slot on Shift-click.
                    Client.click(containerScreen(), slot);
                    Client.click(containerScreen(), playerSource(9));
                } else {
                    var screen = containerScreen();
                    HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                        (int) screenField(screen, "topPos") + slot.y + 8);
                }
            }, () -> flight.contents(mc.player.containerMenu, mc.player, true), 9, () -> server(p ->
                require(flight.contents(p.containerMenu, p, true), "Missing cargo " + name))));
            close(name, false);
            steps.add(new Step(name + "-remove", () -> server(p -> Client.level(p).getEntity(id.get()).discard()),
                () -> mc.level.getEntity(id.get()) == null && !mc.player.isCrouching(), 7, () -> {}));
        }
        steps.add(new Step("ada-planets", () -> server(p -> AstraFlight.planets(p, Client.level(p))),
            () -> AstraFlight.page(Client.screen(mc), 0), 10, () -> capture("ada-planets", "")));
        for (int index = 1; index <= 2; index++) {
            int page = index;
            steps.add(new Step("ada-page-" + page, () -> AstraFlight.selectFirst(Client.screen(mc)),
                () -> AstraFlight.page(Client.screen(mc), page), 9, () -> capture("ada-page-" + page, "")));
        }
        for (int index = 1; index >= 0; index--) {
            int page = index;
            steps.add(new Step("ada-back-" + page, () -> CreativeInput.tap(Client.screen(mc), 256, true),
                () -> AstraFlight.page(Client.screen(mc), page), 7, () -> {}));
        }
        close("ada-planets", false);
        steps.add(new Step("ada-suit", () -> server(p -> AstraSuit.prepare(p, Client.level(p), origin,
            Client.block(AstraSuit.RADIO), Client::item)), () -> pending.isDone() && Client.screen(mc) == null
                && AstraSuit.suited(mc.player) && mc.level.getBlockState(origin).getBlock() == Client.block(AstraSuit.RADIO),
            12, () -> {
                frames.put("ada-suit", new Frame(AstraSuit.SUIT, "", "minecraft:inventory", mc.player.inventoryMenu.slots.size(),
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("ada-suit");
            }));
        steps.add(new Step("ada-radio", () -> AstraSuit.open(mc, origin),
            () -> AstraSuit.radio(Client.screen(mc), 50), 10, () -> captureBlockUi("ada-radio", AstraSuit.RADIO)));
        for (boolean restore : List.of(false, true)) {
            steps.add(new Step(restore ? "ada-restore" : "ada-volume", () -> AstraSuit.volume(Client.screen(mc), restore),
                () -> AstraSuit.radio(Client.screen(mc), restore ? 50 : 49), 7, () -> {
                    if (!restore) captureBlockUi("ada-volume", AstraSuit.RADIO);
                }));
        }
        steps.add(new Step("ada-radio-close", () -> CreativeInput.tap(Client.screen(mc), 256, true),
            () -> Client.screen(mc) == null && AstraSuit.suited(mc.player), 8, () -> {}));
        steps.add(new Step("ada-flag-place", () -> server(p -> AstraSuit.flag(p, Client.level(p), origin, Client.block(AstraSuit.FLAG))),
            () -> mc.level.getBlockState(origin).getBlock() == Client.block(AstraSuit.FLAG)
                    && mc.level.getBlockEntity(origin.above()) != null, 10, () -> {}));
        steps.add(new Step("ada-flag", () -> AstraSuit.open(mc, origin), () -> AstraSuit.blankFlag(Client.screen(mc)),
            10, () -> captureBlockUi("ada-flag", AstraSuit.FLAG)));
        steps.add(new Step("ada-flag-cancel", () -> CreativeInput.tap(Client.screen(mc), 256, true),
            () -> Client.screen(mc) == null, 7, () -> {}));
        steps.add(new Step("gis-can-held", () -> server(p -> AstraSuit.holdCan(p, Client.item(AstraSuit.CAN))),
            () -> mc.player.getMainHandItem().is(Client.item(AstraSuit.CAN)), 5,
            () -> require(!AstraSuit.charging(mc.player, plan.minecraft), "Oxygen can already in armor mode")));
        steps.add(new Step("gis-can", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
            () -> Client.screen(mc) == null && AstraSuit.charging(mc.player, plan.minecraft), 12, () -> {
                frames.put("gis-can", new Frame(AstraSuit.CAN, "", "minecraft:inventory", mc.player.inventoryMenu.slots.size(),
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("gis-can");
            }));
        steps.add(new Step("gis-can-sync", () -> server(p ->
            require(AstraSuit.charging(p, plan.minecraft), "Missing armor charge mode")), () -> pending.isDone(), 5, () -> {}));
    }

    private void theurgyHud() {
        var hud = new TheurgyFixture.Hud(Client.item(TheurgyFixture.WAND), Client.block(TheurgyFixture.CATALYST),
            plan.minecraft.startsWith("26."));
        steps.add(new Step("wand-setup", () -> server(p -> hud.prepare(p, Client.level(p), origin)),
            () -> pending.isDone() && Client.screen(mc) == null && hud.held(mc.player), 6, () -> {}));
        steps.add(new Step("wand-target", () -> HostedInput.aim(mc, Vec3.atCenterOf(origin)),
            () -> hud.targeted(mc, origin), 14, () -> {
                hud.requireMode(mc);
                wandFrame("wand-hud");
            }));
        steps.add(new Step("wand-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen && hud.held(mc.player), 10,
            () -> capture("wand-inventory", TheurgyFixture.WAND)));
        close("wand-inventory", false);
        steps.add(new Step("wand-return", () -> {}, () -> hud.targeted(mc, origin), 8, () -> hud.requireMode(mc)));
        steps.add(new Step("wand-away", () -> mc.player.setYRot(0), () -> hud.cleared(mc, origin),
            9, () -> wandFrame("wand-away")));
        steps.add(new Step("wand-remove", () -> server(p -> {
            require(hud.held(p), "Missing Mercurial Wand on server");
            Client.level(p).removeBlock(origin, false);
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }), () -> mc.level.getBlockState(origin).isAir() && mc.player.getMainHandItem().isEmpty(), 6, () -> {}));
    }

    private void wandFrame(String name) {
        require(Client.screen(mc) == null, "Expected unobstructed Wand HUD");
        frames.put(name, new Frame(TheurgyFixture.WAND, "", "minecraft:inventory", mc.player.inventoryMenu.slots.size(),
            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void theurgyCreative() {
        steps.add(new Step("filter-creative", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
            () -> mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("filter-open", () -> Client.screen(mc, new CreativeModeInventoryScreen(
            mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
            () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 12, () -> {}));
        steps.add(new Step("filter-tab", () -> selectCreativeCategory(CreativeSectionsFixture.tab("theurgy")),
            () -> containerScreen().getMenu().getSlot(0).hasItem(), 12, () -> {
                for (var path : TheurgyFixture.tabItems(plan.minecraft))
                    require(TheurgyFixture.singleEntry(path), "Missing or duplicated tab entry " + path);
                capture("filter-tab", "");
            }));
        close("filter-tab", false);
        steps.add(new Step("filter-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
            () -> !mc.player.isCreative(), 8, () -> {}));
    }

    private void lights() {
        var light = new LightsFixture();
        steps.add(new Step("lights-mode", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
            () -> mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("lights-open", () -> Client.screen(mc, new CreativeModeInventoryScreen(
            mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
            () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 12, () -> {}));
        steps.add(new Step("lights-category", () -> selectCreativeCategory(CreativeSectionsFixture.tab(LightsFixture.TAB)),
            () -> containerScreen().getMenu().getSlot(0).hasItem(), 12, () -> capture("lights-category", "")));
        steps.add(new Step("lights-type", () -> Client.click(containerScreen(), 178, -14),
            () -> containerScreen().children().stream().anyMatch(child ->
                child instanceof net.minecraft.client.gui.components.EditBox box && box.visible),
            5, () -> CreativeInput.type(containerScreen(), LightsFixture.QUERY, CreativeInput.classic(plan.minecraft))));
        steps.add(new Step("lights-search", () -> {}, () -> light.lamp(containerScreen().getMenu().getSlot(0).getItem()),
            9, () -> { light.sample(); capture("lights-search", ""); }));
        steps.add(new Step("lights-cycle", () -> {}, light::changed, 6, () -> {
            require(light.outside(), "Lamp preview escaped its catalogue");
            capture("lights-cycle", "");
        }));
        close("lights-creative", false);
        steps.add(new Step("lights-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
            () -> !mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("lights-lamp", () -> server(p -> LightsFixture.prepare(p, Client.item(LightsFixture.LAMP))),
                () -> light.lamp(mc.player.getInventory().getItem(9)), 6, () -> {}));
        steps.add(new Step("lights-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {}));
        steps.add(new Step("lights-jei", () -> NativeJei.filter(LightsFixture.QUERY),
                () -> NativeJei.visible(LightsFixture.LAMP), 9, () -> {
                    light.sample();
                    capture("lights-jei", "");
                }));
        steps.add(new Step("lights-jei-cycle", () -> {}, light::changed, 6, () -> {
            require(light.outside() && NativeJei.visible(LightsFixture.LAMP)
                    && light.lamp(mc.player.getInventory().getItem(9)), "JEI lamp preview escaped the catalogue");
            capture("lights-jei-cycle", "");
        }));
        steps.add(new Step("lights-jei-clear", () -> NativeJei.filter(""), () -> light.outside(), 4, () -> {}));
        close("lights-jei", false);
        steps.add(new Step("lights-linker", () -> server(p -> LightingDevices.prepare(p, Client.level(p), origin,
                Client.block(LightingDevices.SWITCH), Client.item(LightingDevices.LINKER))),
                () -> pending.isDone() && LightingDevices.mode(mc.player.getMainHandItem(), false), 7, () -> {}));
        steps.add(new Step("lights-crouch", () -> mc.options.keyShift.setDown(true),
                () -> LightingDevices.crouching(mc), 6, () -> {}));
        steps.add(new Step("lights-aim", () -> LightingDevices.aim(mc, origin),
                () -> LightingDevices.aimed(mc, origin), 7, () -> {}));
        steps.add(new Step("lights-wheel", () -> HostedInput.wheel(mc, plan.minecraft),
                () -> LightingDevices.mode(mc.player.getMainHandItem(), true), 7, () -> {}));
        steps.add(new Step("lights-remote", () -> server(p -> LightingDevices.equipRemote(p, Client.item(LightingDevices.REMOTE))),
                () -> pending.isDone() && LightingDevices.linked(mc.player.getMainHandItem(), 0), 6, () -> {}));
        steps.add(new Step("lights-link", () -> LightingDevices.toggleLink(mc, origin),
                () -> LightingDevices.linked(mc.player.getMainHandItem(), 1), 6, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step("lights-release", () -> {}, () -> !mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step("lights-use", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> LightingDevices.switched(mc.level, origin), 6, () -> {}));
        steps.add(new Step("lights-stored", () -> server(p -> {
            LightingDevices.store(p, Client.level(p), origin);
            require(LightingDevices.stored(p), "Missing linked remote or changed linker mode");
        }), () -> pending.isDone() && LightingDevices.stored(mc.player), 6, () -> {}));
        steps.add(new Step("lights-tools", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        for (var tip : LightingDevices.Tooltip.values()) {
            steps.add(new Step(tip.label, () -> {
                var slot = playerSource(tip.slot);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
                tip.shift(mc, plan.minecraft, true);
            }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(tip.slot)
                    && tip.shown(mc, origin), 8, () -> capture(tip.label, "")));
        }
        steps.add(new Step("lights-shift-up", () -> LightingDevices.Tooltip.POSITION.shift(mc, plan.minecraft, false),
                () -> LightingDevices.stored(mc.player), 5, () -> {}));
        close("lights-tools", false);
    }

    private void trainingDummy() {
        var id = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step("dummy-place", () -> server(p -> id.set(DummyFixture.place(
                Client.level(p), p, origin, Client.item(DummyFixture.SPAWNER)))),
                () -> mc.level.getEntity(id.get()) != null && mc.player.getMainHandItem().is(Items.STICK), 8, () -> {}));
        for (boolean reopen : new boolean[]{false, true}) {
            String label = reopen ? "dummy-reopened" : "dummy-open";
            steps.add(new Step(label, () -> HostedInput.interact(mc, id.get(), plan.minecraft),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && DummyFixture.menu(mc.player.containerMenu)
                            && mc.player.containerMenu.getSlot(0).hasItem() == reopen, 8,
                    () -> capture(label, DummyFixture.SPAWNER)));
            if (!reopen) {
                steps.add(new Step("dummy-helmet", () -> Client.click(containerScreen(), playerSource(9)),
                        () -> mc.player.containerMenu.getCarried().is(Items.IRON_HELMET), 5, () -> {}));
                steps.add(new Step("dummy-equip", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(0)
                                .getItem().is(Items.IRON_HELMET), 8, () -> capture("dummy-equipped", DummyFixture.SPAWNER)));
                steps.add(new Step("dummy-metric", () -> Client.click(containerScreen(), 48, 150),
                        () -> true, 5, () -> {}));
                steps.add(new Step("dummy-focus", () -> Client.click(containerScreen(), 60, 170),
                        () -> true, 5, () -> DummyFixture.health(containerScreen(), plan.minecraft)));
                steps.add(new Step("dummy-set", () -> Client.click(containerScreen(), 132, 170),
                        () -> true, 5, () -> {}));
                steps.add(new Step("dummy-effects", () -> Client.click(containerScreen(), 88, 190),
                        () -> !((net.minecraft.world.entity.LivingEntity) mc.level.getEntity(id.get()))
                                .hasEffect(net.minecraft.world.effect.MobEffects.GLOWING),
                        6, () -> capture("dummy-configured", DummyFixture.SPAWNER)));
                steps.add(new Step("dummy-settings", () -> Client.click(containerScreen(), 164, 170),
                        () -> DummyFixture.settings(Client.screen(mc)), 6, () -> {}));
                steps.add(new Step("dummy-return", () -> Client.screen(mc).onClose(),
                        () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && DummyFixture.menu(mc.player.containerMenu),
                        6, () -> {}));
            }
            close(label, false);
        }
        steps.add(new Step("dummy-cleanup", () -> server(p -> {
            var level = Client.level(p);
            require(DummyFixture.equipped(level, p, id.get()), "Dummy helmet was lost or duplicated");
            require(DummyFixture.configured(level, id.get()), "Dummy health, effects or display metric did not persist");
            level.getEntity(id.get()).discard();
        }), () -> mc.level.getEntity(id.get()) == null, 8, () -> {}));
    }

    private void mount(String label, java.util.function.ToIntFunction<ServerPlayer> spawn,
                       java.util.function.Predicate<AbstractContainerMenu> opened) {
        mount(label, spawn, opened, true);
    }

    private void mount(String label, java.util.function.ToIntFunction<ServerPlayer> spawn,
                       java.util.function.Predicate<AbstractContainerMenu> opened, boolean crouch) {
        var id = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step(label + "-spawn", () -> server(player -> id.set(spawn.applyAsInt(player))),
                () -> mc.level.getEntity(id.get()) != null, 10, () -> {}));
        if (crouch) steps.add(new Step(label + "-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), 7, () -> {}));
        steps.add(new Step(label + "-use", () -> HostedInput.interact(mc, id.get(), plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && mc.player.containerMenu != mc.player.inventoryMenu
                        && opened.test(mc.player.containerMenu), 10, () -> {
                    mc.options.keyShift.setDown(false);
                    capture(label, "");
                }));
        close(label, false);
        steps.add(new Step(label + "-discard", () -> server(player -> Client.level(player).getEntity(id.get()).discard()),
                () -> mc.level.getEntity(id.get()) == null, 6, () -> {}));
    }

    private net.minecraft.client.gui.components.Button waystoneButton() {
        for (var child : containerScreen().children()) {
            if (child instanceof net.minecraft.client.gui.components.Button button &&
                    child.getClass().getName().equals("net.blay09.mods.waystones.client.gui.widget.WaystoneInventoryButton"))
                return button;
        }
        throw new IllegalStateException("Missing native Waystones inventory button");
    }

    private void waystones() {
        if (BalmModList.available(plan.minecraft, ReferenceLoader.FABRIC)) {
            for (var step : BalmModList.values()) {
                steps.add(new Step(step.label, () -> step.perform(mc, Client.screen(mc)),
                        () -> step.ready(Client.screen(mc)), 8, () -> {
                    if (step.capture()) captureStandalone(step.label, "waystones");
                }));
            }
        }
        if (plan.minecraft.startsWith("26.")) for (var action : ShogiCooldown.values()) {
            var chat = action.chat(plan.minecraft);
            query(chat);
            steps.add(new Step(chat.name + "-server", () -> server(action::verify), () -> pending.isDone(), 3, () -> {}));
        }
        if (ShogiEditor.available(plan.minecraft)) for (var step : ShogiEditor.values()) {
            steps.add(new Step(step.label, () -> step.perform(plan.minecraft, Client.screen(mc),
                    screen -> Client.screen(mc, screen)), () -> step.ready(Client.screen(mc)), 8, () -> {
                if (step.capture()) captureStandalone(step.label, "waystones");
            }));
        }
        steps.add(new Step("waystones-activate", () -> server(p ->
                require(WaystoneJourney.activate(plan.minecraft, p, Client.level(p), origin), "Waystone not activated")),
                () -> pending.isDone() && WaystoneJourney.activated(mc.player), 5, () -> {}));
        steps.add(new Step("waystones-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 12, () -> {}));
        steps.add(new Step("waystones-native", () -> {
            var button = waystoneButton();
            pointer(mc, containerScreen(), button.getX() + 8, button.getY() + 8);
        }, () -> waystoneButton().isHoveredOrFocused(), 10, () -> capture("waystones-native", "")));
        steps.add(new Step("waystones-selection", () -> {
            var button = waystoneButton();
            Client.clickAbsolute(containerScreen(), button.getX() + 8, button.getY() + 8);
        }, () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("WaystoneSelectionScreen"),
                12, () -> {
            require(WaystoneJourney.listed(mc.player.containerMenu), "Missing destination in the original selector");
            capture("waystones-selection", "");
        }));
        close("waystones-selection", false);
        boolean classic = plan.minecraft.equals("1.20.1");
        String editor = classic ? "WaystoneSettingsScreen" : "WaystoneEditScreen";
        steps.add(new Step("waystones-stand", () -> server(p -> WaystoneJourney.prepareEditor(p, origin)),
                () -> pending.isDone() && mc.player.getInventory().getItem(9).is(Items.DIAMOND), 8, () -> {}));
        steps.add(new Step("waystones-shift", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step("waystones-editor", () -> WaystoneJourney.edit(mc, origin),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals(editor),
                10, () -> capture("waystones-editor", "")));
        if (classic) {
            close("waystones-editor", false);
            steps.add(new Step("waystones-plate-item", () -> server(p ->
                    WaystoneJourney.supplyPlate(p, Client.item(WaystoneJourney.PLATE))),
                    () -> pending.isDone() && !mc.player.isShiftKeyDown()
                            && mc.player.getMainHandItem().is(Client.item(WaystoneJourney.PLATE)), 5, () -> {}));
            steps.add(new Step("waystones-plate-place", () -> WaystoneJourney.usePlate(mc, origin, true),
                    () -> mc.player.getMainHandItem().isEmpty(), 4, () -> {}));
            steps.add(new Step("waystones-plate", () -> WaystoneJourney.usePlate(mc, origin, false),
                    () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("WarpPlateScreen"),
                    6, () -> capture("waystones-plate", WaystoneJourney.PLATE)));
            steps.add(new Step("waystones-attuned", () -> {},
                    () -> mc.player.containerMenu.getSlot(0).getItem().is(Client.item(WaystoneJourney.SHARD)), 8,
                    () -> capture("waystones-attuned", WaystoneJourney.PLATE)));
            close("waystones-plate", false);
            return;
        }
        steps.add(new Step("waystones-modifiers", () -> {
            var button = WaystoneJourney.modifierButton(Client.screen(mc));
            Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }, () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("WaystoneModifierScreen"),
                12, () -> capture("waystones-modifiers", "")));
        close("waystones-modifiers", false);
    }

    private void witchMagic() {
        for (var route : WitchMagic.values()) {
            String name = route.label;
            var expected = new java.util.concurrent.atomic.AtomicReference<String>();
            steps.add(new Step(name + "-prepare", () -> server(p -> route.prepare(p, Client::item)),
                    () -> pending.isDone() && route.ready(mc.player, Client::item), 8, () -> {}));
            steps.add(new Step(name + "-open", () -> route.open(mc), () -> route.shown(Client.screen(mc))
                    && mc.player.containerMenu == mc.player.inventoryMenu, 16, () -> {
                var view = route.view(Client.screen(mc));
                frames.put(name, new Frame(route.item, view.getClass().getName(), "", 0,
                        mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame(name);
            }));
            if (route == WitchMagic.TAROT) steps.add(new Step("magic-drawn",
                    () -> WitchMagic.draw(Client.screen(mc), (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)),
                    () -> WitchMagic.drawn(Client.screen(mc)), 9, () -> captureStandalone("magic-drawn", route.item)));
            steps.add(new Step(name + "-close", () -> expected.set(route.close(Client.screen(mc))),
                    () -> route.view(Client.screen(mc)) == null && route.saved(mc.player, expected.get()), 7, () -> {}));
            steps.add(new Step(name + "-server", () -> server(p -> require(route.saved(p, expected.get()),
                    "Server did not retain " + name)), () -> pending.isDone(), 5, () -> {}));
        }
    }

    private void merchant(HostedMerchant trade) {
        String label = trade.label;
        steps.add(new Step(label + "-spawn", () -> server(p -> trade.spawn(p, Client.level(p), origin)),
                () -> pending.isDone() && mc.level.getEntity(trade.id()) != null && trade.funded(mc.player), 9, () -> {}));
        steps.add(new Step(label, () -> HostedInput.interact(mc, trade.id(), plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && trade.opened(mc.player.containerMenu),
                9, () -> capture(label, "")));
        steps.add(new Step(label + "-pay", () -> Client.click(containerScreen(), 36, 26 + 20 * HostedMerchant.ROW),
                () -> trade.prepared(mc.player.containerMenu), 8, () -> capture(label + "-pay", "")));
        steps.add(new Step(label + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(2)),
                () -> !mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        steps.add(new Step(label + "-store", () -> Client.click(containerScreen(), playerSource(12)),
                () -> trade.paid(mc.player), 7, () -> {}));
        close(label, false);
        steps.add(new Step(label + "-server", () -> server(p -> trade.finish(p, Client.level(p))),
                () -> pending.isDone() && mc.level.getEntity(trade.id()) == null && trade.paid(mc.player), 8, () -> {}));
    }

    private void witchTrades() {
        for (var trade : WitchTrade.routes(plan.minecraft)) {
            String name = trade.label;
            steps.add(new Step(name + "-spawn", () -> server(p -> trade.spawn(p, Client.level(p), origin, Client::item)),
                    () -> pending.isDone() && mc.level.getEntity(trade.id()) != null, 9, () -> {}));
            steps.add(new Step(name + "-interact", () -> HostedInput.interact(mc, trade.id(), plan.minecraft),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && trade.opened(mc.player.containerMenu),
                    9, () -> {}));
            steps.add(new Step(name, () -> {
                var screen = containerScreen();
                Client.click(screen, trade.buttonX(), trade.buttonY(screen.getMenu()));
            }, () -> trade.prepared(mc.player, mc.player.containerMenu), 9, () -> capture(name, "")));
            if (trade.output >= 0) {
                steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(trade.output)),
                        () -> !mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
                steps.add(new Step(name + "-store", () -> Client.click(containerScreen(), playerSource(12)),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && trade.completed(mc.player), 6, () -> {}));
            }
            close(name, false);
            steps.add(new Step(name + "-server", () -> server(p -> trade.finish(p, Client.level(p))),
                    () -> pending.isDone() && mc.level.getEntity(trade.id()) == null && trade.completed(mc.player), 7, () -> {}));
        }
    }

    private void compactRooms() {
        boolean forge = plan.minecraft.equals("1.20.1");
        String machine = CompactRoom.machine(forge);
        if (forge) standaloneItem("room-guide", CompactRoom.DEVICE, "PersonalShrinkingDeviceScreen");
        steps.add(new Step("room-place", () -> server(p -> CompactRoom.prepare(p, Client.level(p), origin,
                        Client.block(machine), Client.item(CompactRoom.DEVICE), forge)),
                () -> pending.isDone() && mc.level.getBlockState(origin).is(Client.block(machine))
                        && mc.player.getMainHandItem().is(Client.item(CompactRoom.DEVICE)), 8, () -> {}));
        steps.add(new Step("room-enter", () -> CompactRoom.useBlock(mc, origin),
                () -> CompactRoom.inside(mc) && Client.screen(mc) == null, 24, () -> {}));
        steps.add(new Step("room-marker", () -> server(p -> CompactRoom.mark(p, Client.level(p))),
                () -> pending.isDone(), 8, () -> {}));
        if (!forge) {
            steps.add(new Step("room-isolated", () -> CompactRoom.isolatedReference(mc),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && mc.player.containerMenu.slots.size() == 45,
                    9, () -> capture("room-isolated", machine)));
            close("room-isolated", false);
        }
        steps.add(new Step("room-exit", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> !CompactRoom.inside(mc) && mc.level != null && Client.screen(mc) == null, 16, () -> {}));
        steps.add(new Step("room-clear", () -> server(CompactRoom::clearHand),
                () -> pending.isDone() && mc.player.getMainHandItem().isEmpty(), 7, () -> {}));
        steps.add(new Step("room-preview", () -> CompactRoom.useBlock(mc, origin), () -> CompactRoom.preview(Client.screen(mc)),
                30, () -> captureStandalone("room-preview", machine)));
        if (forge) {
            steps.add(new Step("room-preview-close", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null, 7, () -> {}));
            return;
        }
        steps.add(new Step("room-upgrades-open", () -> CompactRoom.requestUpgrades(Client.screen(mc)),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && mc.player.containerMenu.slots.size() == 45,
                9, () -> {}));
        steps.add(new Step("room-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Items.DIAMOND_AXE), 6, () -> {}));
        steps.add(new Step("room-apply", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> CompactRoom.installed(mc.player, mc.player.containerMenu), 7, () -> {}));
        steps.add(new Step("room-upgrades", () -> server(p -> require(CompactRoom.installed(p, p.containerMenu),
                "Missing tree cutter")), () -> pending.isDone(), 8, () -> capture("room-upgrades", machine)));
        close("room-upgrades", false);
    }

    private void enderLid(String name, boolean open) {
        String label = name + (open ? "-active" : "-shut");
        steps.add(new Step(label + "-settle", () -> {}, () -> true, 16, () -> {}));
        steps.add(new Step(label + "-recount", () -> server(p -> {
            int count = StorageOpeners.count(Client.level(p), origin);
            require(count == (open ? 1 : 0), label + " unexpected opener count " + count);
        }), () -> pending.isDone(), 4, () -> require(StorageOpeners.lid(mc.level, origin, open), label + " wrong lid position")));
    }

    private void enderLinks() {
        var pack = EnderLink.PACK.source;
        steps.add(new Step("link-seed", () -> server(p -> EnderLink.seed(p, Client.item(pack))),
                () -> mc.player.getMainHandItem().is(Client.item(pack))
                        && mc.player.getInventory().countItem(Items.EMERALD) == 7, 5, () -> {}));
        steps.add(new Step("link-editor", () -> EnderLink.PACK.use(mc, origin),
                () -> EnderLink.editing(Client.screen(mc)), 7, () -> {}));
        steps.add(new Step("link-code", () -> Client.click(containerScreen(), playerSource(9)),
                () -> EnderLink.selected(Client.screen(mc), false), 7, () -> capture("link-code", pack)));
        steps.add(new Step("link-set", () -> EnderLink.type(Client.screen(mc), plan.minecraft),
                () -> EnderLink.selected(Client.screen(mc), true), 7, () -> capture("link-set", pack)));
        steps.add(new Step("link-save", () -> Client.click(containerScreen(), 187, 105),
                () -> Client.screen(mc) == null && EnderLink.configured(mc.player), 6, () -> {}));
        for (var route : EnderLink.routes(plan.minecraft)) {
            var label = route.label;
            steps.add(new Step(label + "-prepare", () -> server(p ->
                    route.prepare(p, Client.level(p), origin, plan.minecraft, Client::block, Client::item)),
                    () -> pending.isDone() && route.ready(mc, origin, Client::block, Client::item), 7, () -> {}));
            if (route.boundLock()) {
                steps.add(new Step(label + "-crouch", () -> mc.options.keyShift.setDown(true),
                        () -> mc.player.isCrouching(), 6, () -> {}));
                steps.add(new Step(label + "-install", () -> route.use(mc, origin),
                        () -> EnderLink.VAULT.ready(mc, origin, Client::block, Client::item), 8, () -> mc.options.keyShift.setDown(false)));
                steps.add(new Step(label + "-stand", () -> server(p -> require(route.installed(p, Client.level(p), origin),
                        label + " bound owner")), () -> pending.isDone() && !mc.player.isCrouching(), 6, () -> {}));
            }
            if (route.frequencyChest()) {
                steps.add(new Step(label + "-aim", () -> EnderLink.aim(mc, origin),
                        () -> EnderLink.targeted(mc, origin), 6, () -> {}));
                steps.add(new Step(label + "-retrace", () -> server(p -> EnderLink.confirmAim(p, origin)),
                        () -> pending.isDone(), 2, () -> {}));
            }
            steps.add(new Step(label + "-open", () -> route.use(mc, origin),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?>, 9, () -> {}));
            if (route.deposits()) {
                steps.add(new Step(label + "-pick", () -> Client.click(containerScreen(), playerSource(9)),
                        () -> mc.player.containerMenu.getCarried().getCount() == (route == EnderLink.PRIVATE ? 11 : 7), 5, () -> {}));
                steps.add(new Step(label + "-deposit", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                        () -> route.verified(mc.player, mc.player.containerMenu), 7, () -> {}));
            }
            int expected = 36 + route.storageSlots(plan.minecraft);
            steps.add(new Step(label, () -> server(p -> require(route.verified(p, p.containerMenu)
                            && p.containerMenu.slots.size() == expected, label + " server stack and size")),
                    () -> pending.isDone() && route.verified(mc.player, mc.player.containerMenu)
                            && mc.player.containerMenu.slots.size() == expected, 8,
                    () -> capture(label, route.source)));
            if (route == EnderLink.CHEST) steps.add(new Step(label + "-retune", () -> server(p -> {
                EnderLink.retune(p, Client.level(p), origin, plan.minecraft);
                require(route.verified(p, p.containerMenu), "Active chest retained the wrong channel");
            }), () -> pending.isDone() && route.verified(mc.player, mc.player.containerMenu), 8, () -> {}));
            if (route == EnderLink.VAULT || route.boundLock()) enderLid(label, true);
            close(label, false);
            if (route == EnderLink.VAULT || route.boundLock()) enderLid(label, false);
        }
        steps.add(new Step("link-key-equip", () -> server(p -> {
            Client.level(p).setBlockAndUpdate(origin, Client.block("minecraft:ender_chest").defaultBlockState());
            EnderLink.equip(p, Client.item("enderthing:key"));
        }), () -> pending.isDone() && mc.level.getBlockState(origin).is(Client.block("minecraft:ender_chest"))
                && mc.player.getMainHandItem().is(Client.item("enderthing:key")) && EnderLink.saved(mc.player), 6, () -> {}));
        steps.add(new Step("link-key-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step("link-key-open", () -> EnderLink.VAULT.use(mc, origin),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && EnderLink.VAULT.verified(mc.player, mc.player.containerMenu), 9, () -> mc.options.keyShift.setDown(false)));
        enderLid("link-key", true);
        close("link-key", false);
        enderLid("link-key", false);
    }

    private void supplementaryEditor(SupplementaryEditor editor) {
        String id = editor.block(plan.minecraft), label = editor.label;
        var block = Client.block(id);
        steps.add(new Step(label + "-place", () -> server(p -> editor.place(p, Client.level(p), origin, block)),
                () -> pending.isDone() && editor.ready(mc, origin, block), 6, () -> {}));
        if (editor == SupplementaryEditor.WAY_SIGN)
            steps.add(new Step(label + "-attach", () -> editor.use(mc, origin),
                    () -> mc.level.getBlockState(origin).is(block) && mc.player.getMainHandItem().isEmpty(), 7, () -> {}));
        steps.add(new Step(label + "-open", () -> editor.use(mc, origin),
                () -> editor.open(Client.screen(mc)), 7, () -> {}));
        steps.add(new Step(label + "-input", () -> editor.edit(Client.screen(mc), plan.minecraft,
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)),
                () -> editor.open(Client.screen(mc)), 6, () -> captureStandalone(label, id)));
        steps.add(new Step(label + "-finish", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && editor.saved(mc.level, origin), 7, () -> {}));
        steps.add(new Step(label + "-persist", () -> server(p -> {
            var level = Client.level(p);
            require(editor.saved(level, origin), "Server did not save " + label);
            level.removeBlock(origin, false);
        }), () -> pending.isDone(), 6, () -> {}));
    }

    private void nativeSign(InheritedMenus.Sign sign) {
        nativeSign(sign, p -> sign.place(p, Client.level(p), origin, Client.block(sign.block())));
    }

    private void nativeSign(InheritedMenus.Sign sign, Consumer<ServerPlayer> place) {
        steps.add(new Step(sign.label() + "-place", () -> server(place),
                () -> pending.isDone() && mc.level.getBlockState(origin).getBlock() == Client.block(sign.block())
                        && mc.player.getMainHandItem().isEmpty(), 6, () -> {}));
        steps.add(new Step(sign.label() + "-open", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                HostedInput.hit(mc, origin)), () -> Client.screen(mc) != null
                && Client.screen(mc).getClass().getName().equals(sign.screen()), 7, () -> {}));
        steps.add(new Step(sign.label() + "-edit", () -> CreativeInput.type(Client.screen(mc), sign.text(),
                CreativeInput.classic(plan.minecraft)), () -> true, 6, () -> captureStandalone(sign.label(), sign.block())));
        steps.add(new Step(sign.label() + "-finish", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && sign.saved(mc.level, origin), 7, () -> {}));
        steps.add(new Step(sign.label() + "-persist", () -> server(p -> {
            var level = Client.level(p);
            require(sign.saved(level, origin), "Server did not save " + sign.label());
            level.removeBlock(origin, false);
            level.removeBlock(origin.above(), false);
        }), () -> pending.isDone(), 6, () -> {}));
    }

    private void weathering() {
        steps.add(new Step("copper-seed", () -> server(InheritedMenus::seedWeathering),
                () -> pending.isDone() && InheritedMenus.retained(mc.player), 8, () -> {}));
        steps.add(new Step("copper-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        steps.add(new Step("copper-point", () -> {
            var slot = playerSource(InheritedMenus.WEATHERING_SLOT);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(InheritedMenus.WEATHERING_SLOT),
                8, () -> {}));
        steps.add(new Step("copper-lookup", () -> JeiLookup.lookup(mc),
                () -> OccultGuide.displayed(mc, Client.screen(mc), JeiLookup.VIEWER), 8,
                () -> JeiLookup.select(Client.screen(mc), "cy.jdkdigital.everythingcopper.integration.JeiPlugin",
                        "WEATHERING_RECIPE_TYPE")));
        steps.add(new Step("copper-recipe", () -> {}, () -> InheritedMenus.retained(mc.player), 8,
                () -> captureStandalone("copper-jei", "")));
        steps.add(new Step("copper-return", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        steps.add(new Step("copper-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && InheritedMenus.retained(mc.player), 7, () -> {}));
        steps.add(new Step("copper-server", () -> server(p -> require(InheritedMenus.retained(p), "Copper changed")),
                () -> pending.isDone(), 6, () -> {}));
    }

    private void cosmeticArmor() {
        steps.add(new Step("cosmetic-seed", () -> server(CosmeticFixture::seed),
                () -> pending.isDone() && mc.player.inventoryMenu.getSlot(10).getItem().is(Items.DIAMOND_HELMET),
                8, () -> {}));
        steps.add(new Step("cosmetic-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> capture("cosmetic-native", "")));
        Runnable open = () -> CosmeticFixture.launch(containerScreen(), plan.minecraft);
        steps.add(new Step("cosmetic-open", open, () -> CosmeticFixture.visible(Client.screen(mc)),
                9, () -> capture("cosmetic-armor", "")));
        steps.add(new Step("cosmetic-take", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().is(Items.DIAMOND_HELMET), 5, () -> {}));
        steps.add(new Step("cosmetic-equip", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(46)),
                () -> CosmeticFixture.worn(mc.player, mc.player.containerMenu, false), 8,
                () -> capture("cosmetic-equipped", "")));
        Runnable toggle = () -> {
            var head = mc.player.containerMenu.getSlot(46);
            Client.click(containerScreen(), head.x + 1, head.y + 1);
        };
        steps.add(new Step("cosmetic-hide", toggle, () -> CosmeticFixture.worn(mc.player, mc.player.containerMenu, true),
                7, () -> capture("cosmetic-hidden", "")));
        steps.add(new Step("cosmetic-show", toggle, () -> CosmeticFixture.worn(mc.player, mc.player.containerMenu, false),
                7, () -> server(p -> require(CosmeticFixture.worn(p, p.containerMenu, false), "Server helmet mismatch"))));
        steps.add(new Step("cosmetic-death", () -> server(p -> {
            var integrated = mc.getSingleplayerServer();
            integrated.getCommands().performPrefixedCommand(integrated.createCommandSourceStack().withSuppressedOutput(), "kill @a");
        }), () -> pending.isDone() && HostedInput.respawn(Client.screen(mc)) != null, 6,
                () -> server(p -> require(CosmeticFixture.dropped(p), "Expected one of each helmet"))));
        steps.add(new Step("cosmetic-revive", () -> HostedInput.revive(Client.screen(mc), plan.minecraft),
                () -> mc.player != null && mc.player.isAlive() && Client.screen(mc) == null, 14, () -> {}));
        steps.add(new Step("cosmetic-reopen", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        steps.add(new Step("cosmetic-return", open, () -> CosmeticFixture.visible(Client.screen(mc))
                && CosmeticFixture.cleared(mc.player, mc.player.containerMenu), 8, () -> capture("cosmetic-recovered", "")));
        steps.add(new Step("cosmetic-server", () -> server(p -> require(CosmeticFixture.cleared(p, p.containerMenu),
                "Stale cosmetic helmet on respawn")), () -> pending.isDone(), 6, () -> {}));
        close("cosmetic", false);
    }

    private void wearables() {
        if (loaded.containsKey("curios"))
            wearableScreen("wearables-curios", "g", plan.minecraft.equals("1.20.1") ? "CuriosScreenV2" : "CuriosScreen");
        if (!loaded.containsKey("accessories")) return;
        boolean styles = plan.minecraft.equals("1.21.1");
        if (styles) {
            steps.add(new Step("wearables-style", () -> wearableKey("h"),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("ScreenVariantSelectionScreen"),
                10, () -> captureStandalone("wearables-style", "")));
            steps.add(new Step("wearables-select-classic", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null, 5, () -> accessoryStyle("ORIGINAL")));
        }
        wearableScreen("wearables-open", "h", "AccessoriesScreen");
        if (styles) {
            steps.add(new Step("wearables-select-experimental", () -> accessoryStyle("EXPERIMENTAL_V1"),
                () -> true, 3, () -> {}));
            wearableScreen("wearables-experimental", "h", "AccessoriesExperimentalScreen");
            steps.add(new Step("wearables-reset", () -> accessoryStyle("NONE"), () -> true, 3, () -> {}));
        }
    }

    private void graveRecovery() {
        var recovery = new GraveRecovery();
        steps.add(new Step("tb-seed", () -> server(p -> recovery.seed(p, Client.level(p), origin)),
                () -> pending.isDone() && GraveRecovery.chestReady(mc, origin), 8, () -> {}));
        graveChest("tb-before");
        steps.add(new Step("tb-death", () -> server(p -> {
            require(GraveRecovery.chestOpen(p.containerMenu), "No live chest");
            GraveRecovery.die(Client.level(p));
        }), () -> pending.isDone() && HostedInput.respawn(Client.screen(mc)) != null, 6, () -> {}));
        steps.add(new Step("tb-respawn", () -> HostedInput.revive(Client.screen(mc), plan.minecraft),
                () -> GraveRecovery.waiting(mc.player) && Client.screen(mc) == null, 14, () -> {}));
        steps.add(new Step("tb-locate", () -> server(p -> recovery.locate(p, Client.level(p))),
                () -> pending.isDone() && recovery.ready(mc), 8, () -> {
            require(Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, "Unexpected grave HUD owner");
            frames.put("tb-key", new Frame("tombstone:grave_key", "", "minecraft:inventory",
                    mc.player.inventoryMenu.slots.size(), mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
            saveFrame("tb-key");
        }));
        steps.add(new Step("tb-use", () -> recovery.recover(mc),
                () -> recovery.restored(mc.player, mc.level) && Client.screen(mc) == null, 8, () -> {}));
        steps.add(new Step("tb-verify", () -> server(p -> recovery.verify(p, Client.level(p))),
                () -> pending.isDone() && GraveRecovery.chestReady(mc, origin), 8, () -> {}));
        graveChest("tb-after");
        close("tb-after", false);
    }

    private void graveChest(String label) {
        steps.add(new Step(label, () -> GraveRecovery.use(mc, origin), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                && GraveRecovery.chestOpen(mc.player.containerMenu), 9, () -> capture(label, "minecraft:chest")));
    }

    private void equippedStation() {
        boolean legacy = plan.minecraft.equals("1.20.1");
        String id = PortableCrafting.ID;
        steps.add(new Step("stick-curio-equip", () -> server(p -> PortableCrafting.equip(p, Client.item(id))),
                () -> pending.isDone() && PortableCrafting.ready(mc.player, Client.item(id)), 8, () -> {}));
        BooleanSupplier open = () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                && mc.player.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu;
        steps.add(new Step("stick-curio-open", () -> wearableKey("v"), open, 10,
                () -> capture("stick-curio-open", id)));
        steps.add(new Step("stick-curio-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 7, 5, () -> {}));
        steps.add(new Step("stick-curio-fill", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(5)),
                () -> PortableCrafting.filled(mc.player.containerMenu), 7, () -> capture("stick-curio-loaded", id)));
        close("stick-curio", false);
        steps.add(new Step("stick-curio-saved", () -> server(p -> require(
                PortableCrafting.saved(p, Client.item(id), legacy), "Wrong equipped crafting grid owner")),
                () -> pending.isDone() && PortableCrafting.saved(mc.player, Client.item(id), legacy), 6, () -> {}));
        steps.add(new Step("stick-curio-reopen", () -> wearableKey("v"), () -> open.getAsBoolean()
                && (legacy ? !mc.player.containerMenu.getSlot(5).hasItem() : PortableCrafting.filled(mc.player.containerMenu)),
                9, () -> capture("stick-curio-reopened", id)));
        close("stick-curio-reopened", false);
        steps.add(new Step("stick-curio-return", () -> server(PortableCrafting::unequip),
                () -> pending.isDone() && mc.player.getMainHandItem().is(Client.item(id)), 6, () -> {}));
    }

    private void stationWheel() {
        String id = PortableCrafting.ID;
        String loom = "crafting_on_a_stick:loom";
        boolean classic = CreativeInput.classic(plan.minecraft);
        String type = "com.ofekn.crafting_on_a_stick.client." + (classic ? "COAS" : "Coas");
        steps.add(new Step("stick-wheel-seed", () -> server(p -> {
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Client.item(id)));
            p.getInventory().setItem(9, new ItemStack(Client.item(loom)));
            p.inventoryMenu.broadcastFullState();
        }), () -> pending.isDone() && mc.player.getMainHandItem().is(Client.item(id))
                && mc.player.getInventory().getItem(9).is(Client.item(loom)), 8, () -> {}));
        steps.add(new Step("stick-wheel", () -> {
            // A click without a held key opens the first option directly.
            stationBinding(type).setDown(true);
            wearableKey("v");
        }, () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().equals(type + "WheelScreen"),
                10, () -> captureStandalone("stick-wheel", id)));
        steps.add(new Step("stick-wheel-crafting", () -> {
            stationBinding(type).setDown(false);
            CreativeInput.tap(Client.screen(mc), com.mojang.blaze3d.platform.InputConstants.KEY_V, classic);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && mc.player.getMainHandItem().is(Client.item(id))
                && BuiltInRegistries.MENU.getKey(mc.player.containerMenu.getType()).toString().equals("minecraft:crafting"),
                10, () -> capture("stick-wheel-crafting", id)));
        close("stick-wheel", false);
    }

    private static net.minecraft.client.KeyMapping stationBinding(String type) {
        try {
            return (net.minecraft.client.KeyMapping) Class.forName(type + "KeyMappings").getField("OPEN_CURIOS_KEY").get(null);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Missing Crafting on a Stick wheel binding", failure);
        }
    }

    private void portableAnvil(boolean lastUse) {
        String name = lastUse ? "stick-last-use" : "stick-rename";
        String undamaged = "crafting_on_a_stick:anvil";
        String chipped = "crafting_on_a_stick:chipped_anvil";
        String id = lastUse ? "crafting_on_a_stick:damaged_anvil" : undamaged;
        steps.add(new Step(name + "-prepare", () -> server(p -> PortableCrafting.anvil(p, Client.item(id))),
                () -> pending.isDone() && mc.player.getMainHandItem().is(Client.item(id))
                        && mc.player.experienceLevel == 10 && mc.player.getInventory().getItem(9).is(Items.IRON_SWORD),
                7, () -> {}));
        steps.add(new Step(name + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && mc.player.containerMenu instanceof net.minecraft.world.inventory.AnvilMenu, 10, () -> {}));
        steps.add(new Step(name + "-place", () -> {
            Client.click(containerScreen(), playerSource(9));
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(0));
        }, () -> mc.player.containerMenu.getSlot(0).hasItem() && mc.player.containerMenu.getCarried().isEmpty(), 7, () -> {}));
        steps.add(new Step(name + "-edit", () -> {
            Client.click(containerScreen(), 130, 29);
            CreativeInput.type(containerScreen(), "x", CreativeInput.classic(plan.minecraft));
        }, () -> PortableCrafting.renamed(mc.player.containerMenu.getSlot(2).getItem()), 8, () -> capture(name, id)));
        steps.add(new Step(name + "-take", () -> {
            if (lastUse) server(p -> PortableCrafting.wear(p, p.containerMenu));
            else {
                var view = containerScreen();
                var slot = mc.player.containerMenu.getSlot(2);
                HostedInput.shiftClick(view, plan.minecraft, (int) screenField(view, "leftPos") + slot.x + 8,
                        (int) screenField(view, "topPos") + slot.y + 8);
            }
        }, () -> (!lastUse || pending.isDone() && mc.player.containerMenu == mc.player.inventoryMenu)
                && PortableCrafting.anvilResult(mc.player, Client.item(undamaged), Client.item(chipped), lastUse),
                8, () -> {}));
        if (!lastUse) close(name, false);
        steps.add(new Step(name + "-server", () -> server(p -> require(
                PortableCrafting.anvilResult(p, Client.item(undamaged), Client.item(chipped), lastUse)
                        && p.containerMenu == p.inventoryMenu, "Wrong portable anvil result")),
                () -> pending.isDone(), 5, () -> {}));
    }

    private void heartCombat(String label, HeartFixture.Combat weapon, boolean loaded) {
        String name = "combat-" + label + (loaded ? "-socketed" : "-empty");
        steps.add(new Step(name + "-prepare", () -> server(p -> weapon.prepare(mc.getSingleplayerServer(), p)),
                () -> pending.isDone() && weapon.ready(mc), 5, () -> {}));
        steps.add(new Step(name + "-aim", () -> weapon.aim(mc), () -> weapon.aimed(mc), 24, () -> worldFrame(name)));
        steps.add(new Step(name + "-attack", () -> weapon.attack(mc), () -> weapon.hit(mc), 5, () -> {}));
        steps.add(new Step(name + "-verify", () -> server(p -> weapon.verify(p, loaded)),
                () -> pending.isDone(), 6, () -> mc.player.setXRot(-65)));
    }

    private void heartWear(String name, String id) {
        var wear = new HeartFixture.Wear();
        steps.add(new Step(name + "-accessory", () -> server(p -> wear.prepare(p, Client.item(id))),
                () -> pending.isDone() && wear.ready(mc.player), 7, () -> {}));
        steps.add(new Step(name + "-curios", () -> wearableKey("g"),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getClass().getSimpleName().startsWith("CuriosScreen"), 10, () -> {}));
        for (boolean equip : new boolean[]{true, false}) {
            String action = name + (equip ? "-wear" : "-remove");
            Runnable slot = () -> Client.click(containerScreen(), wear.socket(mc.player.containerMenu, plan.minecraft));
            Runnable bag = () -> Client.click(containerScreen(), playerSource(9));
            steps.add(new Step(action + "-take", equip ? bag : slot,
                    () -> mc.player.containerMenu.getCarried().is(Client.item(id)), 5, () -> {}));
            steps.add(new Step(action + "-put", equip ? slot : bag,
                    () -> wear.verified(mc.player, mc.player.containerMenu, plan.minecraft, equip), 9,
                    () -> { if (equip) capture("worn-" + name, id); }));
            steps.add(new Step(action + "-server", () -> server(p -> require(
                    wear.verified(p, p.containerMenu, plan.minecraft, equip), "Incorrect Curios health or item")),
                    () -> pending.isDone(), 5, () -> {}));
        }
        close(name + "-curios", false);
    }

    private void wearableScreen(String label, String key, String screen) {
        steps.add(new Step(label, () -> wearableKey(key),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                && view.getClass().getSimpleName().equals(screen), 10, () -> capture(label, "")));
        close(label, false);
    }

    private static void wearableKey(String key) {
        net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard." + key));
    }

    private static void accessoryStyle(String variant) {
        try {
            var config = Class.forName("io.wispforest.accessories.Accessories").getMethod("config").invoke(null);
            var options = config.getClass().getField("screenOptions").get(config);
            var type = Class.forName("io.wispforest.accessories.compat.config.ScreenType");
            options.getClass().getMethod("selectedScreenType", type).invoke(options, type.getField(variant).get(null));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot select native Accessories variant " + variant, failure);
        }
    }

    private void fishingBoat() {
        var id = new java.util.concurrent.atomic.AtomicInteger(-1);
        var rod = Client.item(FishingBoat.ROD);
        steps.add(new Step("fish-boat-create", () -> server(player -> id.set(
                FishingBoat.spawn(player, Client.level(player), origin, plan.minecraft, rod))),
            () -> FishingBoat.viewers(mc.level, id.get(), 0) && mc.player.getInventory().getItem(9).is(rod), 9, () -> {}));
        steps.add(new Step("fish-boat-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), 7, () -> {}));
        steps.add(new Step("fish-boat-use", () -> HostedInput.interact(mc, id.get(), plan.minecraft),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && FishingBoat.contents(mc.player.containerMenu, rod, false)
                    && FishingBoat.viewers(mc.level, id.get(), 1), 9, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step("fish-boat-load", () -> {
            Client.click(containerScreen(), playerSource(9));
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(0));
        }, () -> FishingBoat.contents(mc.player.containerMenu, rod, true), 8, () -> {
            capture("fish-boat", "");
            server(player -> require(FishingBoat.conserved(player, Client.level(player), id.get(), player.containerMenu, rod, true),
                    "Tackle box boat lost the deposited rod"));
        }));
        close("fish-boat", false);
        steps.add(new Step("fish-boat-stand", () -> {}, () -> !mc.player.isCrouching()
                && FishingBoat.viewers(mc.level, id.get(), 0), 8, () -> {}));
        steps.add(new Step("fish-boat-mount", () -> HostedInput.interact(mc, id.get(), plan.minecraft),
            () -> mc.player.getVehicle() != null && mc.player.getVehicle().getId() == id.get(), 10, () -> {}));
        steps.add(new Step("fish-boat-riding", () -> mc.player.sendOpenInventory(),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && FishingBoat.contents(mc.player.containerMenu, rod, true)
                    && FishingBoat.viewers(mc.level, id.get(), 1), 9, () -> capture("fish-riding", "")));
        steps.add(new Step("fish-boat-take", () -> {
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(0));
            Client.click(containerScreen(), playerSource(9));
        }, () -> FishingBoat.contents(mc.player.containerMenu, rod, false), 8, () -> {}));
        close("fish-riding", false);
        steps.add(new Step("fish-boat-shut", () -> {}, () -> FishingBoat.viewers(mc.level, id.get(), 0), 7, () -> {}));
        steps.add(new Step("fish-boat-return", () -> mc.player.sendOpenInventory(),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && FishingBoat.contents(mc.player.containerMenu, rod, false)
                    && FishingBoat.viewers(mc.level, id.get(), 1), 9, () -> {
                capture("fish-return", "");
                server(player -> require(FishingBoat.conserved(player, Client.level(player), id.get(), player.containerMenu, rod, false),
                        "Tackle box boat lost the returned rod"));
            }));
        close("fish-return", false);
        steps.add(new Step("fish-boat-remove", () -> server(player -> Client.level(player).getEntity(id.get()).discard()),
            () -> mc.player.getVehicle() == null && mc.level.getEntity(id.get()) == null, 8, () -> {}));
    }

    private void boats() {
        var id = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step("boats-spawn", () -> server(player -> id.set(plan.scenario.equals("inherited")
                ? InheritedMenus.spawnBoat(player, Client.level(player), origin, plan.minecraft)
                : FireproofBoat.spawn(player, Client.level(player), origin, plan.minecraft))),
            () -> mc.level.getEntity(id.get()) != null && mc.player.getInventory().getItem(9).is(Items.EMERALD), 10, () -> {}));
        steps.add(new Step("boats-crouch", () -> mc.options.keyShift.setDown(true),
            () -> mc.player.isCrouching(), 7, () -> {}));
        steps.add(new Step("boats-sneak", () -> HostedInput.interact(mc, id.get(), plan.minecraft),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && FireproofBoat.contents(mc.player.containerMenu, 11, 0),
            10, () -> {
                mc.options.keyShift.setDown(false);
                capture("boats-sneak", "");
            }));
        steps.add(new Step("boats-deposit", () -> {
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(27));
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(26));
        }, () -> FireproofBoat.contents(mc.player.containerMenu, 11, 7), 8, () -> server(player ->
            require(FireproofBoat.conserved(player, player.containerMenu, Client.level(player).getEntity(id.get()), false),
                "Chest boat deposit lost items"))));
        close("boats-sneak", false);
        steps.add(new Step("boats-stand", () -> {}, () -> !mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step("boats-mount", () -> HostedInput.interact(mc, id.get(), plan.minecraft),
            () -> mc.player.getVehicle() != null && mc.player.getVehicle().getId() == id.get(), 10, () -> {}));
        steps.add(new Step("boats-riding", () -> mc.player.sendOpenInventory(),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && FireproofBoat.contents(mc.player.containerMenu, 11, 7),
            8, () -> capture("boats-riding", "")));
        steps.add(new Step("boats-take", () -> {
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(0));
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(27));
        }, () -> FireproofBoat.contents(mc.player.containerMenu, 0, 7), 8, () -> {}));
        close("boats-riding", false);
        steps.add(new Step("boats-return", () -> mc.player.sendOpenInventory(),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && FireproofBoat.contents(mc.player.containerMenu, 0, 7),
            8, () -> {
                capture("boats-return", "");
                server(player -> require(FireproofBoat.conserved(player, player.containerMenu, Client.level(player).getEntity(id.get()), true),
                    "Chest boat did not persist"));
            }));
        close("boats-return", false);
        steps.add(new Step("boats-remove", () -> server(player -> Client.level(player).getEntity(id.get()).discard()),
            () -> mc.player.getVehicle() == null && mc.level.getEntity(id.get()) == null, 8, () -> {}));
    }

    private void derivatives() {
        steps.add(new Step("derivative-seed", () -> server(p -> TheurgyDerivative.seed(p, Client::item)),
            () -> pending.isDone() && TheurgyDerivative.retained(mc.player, false), 8, () -> {}));
        steps.add(new Step("derivative-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        for (var material : TheurgyDerivative.values()) {
            steps.add(new Step(material.label + "-hover", () -> {
                var slot = playerSource(material.slot);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(material.slot), 9, () -> {
                require(material.tooltip(mc), "Missing generated tooltip for " + material.label);
                capture(material.label, "");
            }));
        }
        for (var material : TheurgyDerivative.values()) {
            steps.add(new Step(material.label + "-pick", () -> Client.click(containerScreen(), playerSource(material.slot)),
                () -> material.matches(mc.player.inventoryMenu.getCarried()), 6, () -> {}));
        }
        steps.add(new Step("derivative-return", () -> Client.click(containerScreen(), playerSource(TheurgyDerivative.SULFUR.slot)),
            () -> TheurgyDerivative.retained(mc.player, true), 6, () -> {}));
        steps.add(new Step("derivative-close", () -> Client.screen(mc).onClose(), () -> Client.screen(mc) == null, 6, () -> {}));
        steps.add(new Step("derivative-server", () -> server(p ->
            require(TheurgyDerivative.retained(p, true), "Missing swapped materials")), () -> pending.isDone(), 6, () -> {}));
        steps.add(new Step("derivative-reopen", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen && TheurgyDerivative.retained(mc.player, true),
            9, () -> capture("derivative-swapped", "")));
        steps.add(new Step("derivative-finish", () -> Client.screen(mc).onClose(), () -> Client.screen(mc) == null, 6, () -> {}));
    }

    private void modonomicon() {
        var book = new ModonomiconGuide(plan.minecraft, plan.minecraft.equals("1.20.1") && !loaded.containsKey("fabricloader"));
        steps.add(new Step("book-seed", () -> server(book::seed), () -> book.retained(mc.player), 10, () -> {}));
        steps.add(new Step("book-use", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
            () -> book.overview(mc, Client.screen(mc)), 12, () -> captureStandalone("book-overview", "")));
        steps.add(new Step("book-node", () -> {
            var point = book.node(Client.screen(mc));
            Client.clickAbsolute(Client.screen(mc), point[0], point[1]);
        }, () -> book.reader(mc, Client.screen(mc)), 10, () -> captureStandalone("book-entry", "")));
        steps.add(new Step("book-back", () -> Client.screen(mc).onClose(),
            () -> book.overview(mc, Client.screen(mc)), 8, () -> {}));
        steps.add(new Step("book-escape", () -> book.escape(Client.screen(mc)),
            () -> Client.screen(mc) == null && book.retained(mc.player), 8, () -> {}));
        if (loaded.containsKey("theurgy")) {
            steps.add(new Step("sulfur-seed", () -> server(p -> TheurgySulfur.seed(p, Client.level(p))),
                () -> pending.isDone() && TheurgySulfur.retained(mc.player), 8, () -> {}));
            steps.add(new Step("sulfur-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
            steps.add(new Step("sulfur-point", () -> {
                var slot = playerSource(TheurgySulfur.SLOT);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(TheurgySulfur.SLOT),
                8, () -> {
                    require(TheurgySulfur.tooltip(mc), "Missing sulfur material tooltip");
                    capture("sulfur-tooltip", "");
                }));
            steps.add(new Step("sulfur-lookup", () -> JeiLookup.lookup(mc),
                () -> OccultGuide.displayed(mc, Client.screen(mc), JeiLookup.VIEWER), 8,
                () -> JeiLookup.select(Client.screen(mc), "com.klikli_dev.theurgy.integration.jei.JeiRecipeTypes",
                        "LIQUEFACTION")));
            steps.add(new Step("sulfur-recipe", () -> {}, () -> TheurgySulfur.retained(mc.player), 8,
                () -> captureStandalone("sulfur-jei", "")));
            steps.add(new Step("sulfur-return", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
            steps.add(new Step("sulfur-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && TheurgySulfur.retained(mc.player), 8, () -> {}));
            steps.add(new Step("sulfur-server", () -> server(p -> require(TheurgySulfur.retained(p), "Sulfur changed")),
                () -> pending.isDone(), 6, () -> {}));
        }
        steps.add(new Step("book-conservation", () -> server(p -> require(book.retained(p), "Book contents changed")),
            () -> pending.isDone(), 6, () -> {}));
    }

    private void occultGuide(OccultGuide book) {
        String label = book.label;
        steps.add(new Step(label + "-seed", () -> server(player ->
            book.seed(player, Client.level(player), origin, Client.item(book.item), plan.minecraft)),
            () -> book.ready(mc, origin, Client.item(book.item)), 10, () -> {}));
        if (book == OccultGuide.MACHINE) steps.add(new Step(label + "-crouch", () -> mc.options.keyShift.setDown(true),
            () -> mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step(label + "-use", () -> book.open(mc, origin), () -> book.isOpen(mc, Client.screen(mc), plan.minecraft),
            12, () -> {
                mc.options.keyShift.setDown(false);
                frames.put(label, new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame(label);
            }));
        if (book == OccultGuide.DICTIONARY) {
            steps.add(new Step("occult-intro-click", () -> Client.clickAbsolute(Client.screen(mc), OccultGuide.INTRO_X,
                OccultGuide.introY(plan.minecraft)), () -> OccultGuide.displayed(mc, Client.screen(mc), OccultGuide.intro(plan.minecraft)),
                10, () -> {
                    frames.put("occult-intro", new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                        mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame("occult-intro");
                }));
            steps.add(new Step("occult-intro-back", () -> Client.screen(mc).onClose(),
                () -> book.isOpen(mc, Client.screen(mc), plan.minecraft), 8, () -> {}));
        }
        // Modonomicon closes the screen stack from keyPressed. onClose only saves the current book state.
        steps.add(new Step(label + "-close", () -> {
            try {
                CreativeInput.key(Client.screen(mc), com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE,
                        CreativeInput.classic(plan.minecraft));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot send Escape to " + label, failure);
            }
        },
            () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 7, () -> {}));
    }

    private void spirits(SpiritFixture fixture) {
        var label = fixture.label;
        var entity = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step(label + "-spawn", () -> server(p -> entity.set(fixture.spawn(p, Client.level(p), origin))),
            () -> mc.level.getEntity(entity.get()) != null && mc.player.getInventory().getItem(9).is(Items.DIAMOND), 10, () -> {}));
        steps.add(new Step(label + "-crouch", () -> mc.options.keyShift.setDown(true),
            () -> mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step(label + "-interact", () -> SpiritFixture.interact(mc, entity.get(), plan.minecraft),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu,
            10, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step(label + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
            () -> mc.player.containerMenu.getCarried().is(Items.DIAMOND), 6, () -> {}));
        steps.add(new Step(label + "-store", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(36)),
            () -> fixture.stocked(mc.player.containerMenu), 7, () -> capture(label, "")));
        steps.add(new Step(label + "-server", () -> server(p -> require(fixture.stocked(p.containerMenu)
            && p.getInventory().getItem(9).isEmpty(), "Spirit lost items " + label)), () -> true, 5, () -> {}));
        steps.add(new Step(label + "-remove", () -> server(p -> Client.level(p).getEntity(entity.get()).discard()),
            () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 7,
            () -> server(p -> require(p.containerMenu == p.inventoryMenu, "Stale spirit menu " + label))));
    }

    private void occultStorage(OccultNetwork fixture) {
        String label = fixture.label;
        steps.add(new Step(label + "-seed", () -> server(p -> fixture.seed(p, Client.level(p), origin, Client::block, Client::item)),
            () -> fixture.ready(mc, Client::block, Client::item, origin), 10, () -> {}));
        steps.add(new Step(label + "-open", () -> fixture.open(mc, origin),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu,
            12, () -> {}));
        steps.add(new Step(label + "-owner", () -> server(p -> require(fixture.owner(Client.level(p), origin, p.containerMenu),
            "Wrong controller for " + label)), () -> true, 5, () -> {}));
        steps.add(new Step(label + "-snapshot", () -> {}, () -> fixture.populated(mc.player.containerMenu),
            10, () -> capture(label, "")));
        close(label, false);
    }

    private void toolBelt() {
        var belt = Client.item("toolbelt:belt");
        var tools = List.of(Items.IRON_PICKAXE, Items.IRON_AXE);
        steps.add(new Step("toolbelt-seed", () -> server(p -> {
            p.getInventory().clearContent();
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(belt));
            for (int i = 0; i < tools.size(); i++) p.getInventory().setItem(9 + i, new ItemStack(tools.get(i)));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(belt) && mc.player.getInventory().getItem(10).is(Items.IRON_AXE),
            8, () -> {}));
        steps.add(new Step("toolbelt-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                && view.getMenu().slots.size() == 38, 10, () -> {}));
        for (int i = 0; i < tools.size(); i++) {
            int cell = i;
            steps.add(new Step("toolbelt-pick-" + i, () -> Client.click(containerScreen(), playerSource(9 + cell)),
                () -> mc.player.containerMenu.getCarried().is(tools.get(cell)), 6, () -> {}));
            steps.add(new Step("toolbelt-place-" + i, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(cell)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                    && mc.player.containerMenu.getSlot(cell).getItem().is(tools.get(cell)), 6, () -> {}));
        }
        steps.add(new Step("toolbelt-owner", () -> server(p -> {
            for (int i = 0; i < tools.size(); i++) require(p.containerMenu.getSlot(i).getItem().is(tools.get(i))
                && p.getInventory().getItem(9 + i).isEmpty(), "Missing native tool " + i);
        }), () -> true, 5, () -> capture("toolbelt-storage", "")));
        close("toolbelt-storage", false);
        steps.add(new Step("toolbelt-v", () -> net.minecraft.client.KeyMapping.click(
                com.mojang.blaze3d.platform.InputConstants.getKey("key.keyboard.v")),
            () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                && view.getMenu().slots.size() == 47, 10, () -> {
                require(mc.player.getMainHandItem().is(belt) && !mc.player.containerMenu.getSlot(46).hasItem(),
                    "The independent V slot should be empty");
                capture("toolbelt-slot", "");
            }));
        close("toolbelt-slot", false);
    }

    private void satchels(SatchelFixture fixture) {
        String label = fixture.label;
        steps.add(new Step(label + "-seed", () -> server(p -> fixture.seed(p, Client::item)),
            () -> fixture.ready(mc.player, Client.item(fixture.id)), 10, () -> {}));
        if (fixture.ritual() || fixture.tablet()) steps.add(new Step(label + "-crouch", () -> mc.options.keyShift.setDown(true),
            () -> mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step(label + "-open", () -> fixture.open(mc, plan.minecraft), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
            && mc.player.containerMenu != mc.player.inventoryMenu, 10, () -> mc.options.keyShift.setDown(false)));
        if (!fixture.persisted()) {
            steps.add(new Step(label + "-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.slots.stream()
                .filter(s -> s.container == mc.player.getInventory() && s.getContainerSlot() == 9).findFirst().orElseThrow()),
                () -> mc.player.containerMenu.getCarried().is(Client.item(fixture.content())), 6, () -> {}));
            steps.add(new Step(label + "-store", () -> Client.click(containerScreen(),
                mc.player.containerMenu.getSlot(SatchelFixture.last(mc.player.containerMenu))),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        }
        steps.add(new Step(label + "-verify", () -> {},
            () -> fixture.balanced(mc.player.containerMenu, mc.player, Client.item(fixture.content())), 8,
            () -> capture(label, "")));
        steps.add(new Step(label + "-server", () -> server(p -> require(
            fixture.balanced(p.containerMenu, p, Client.item(fixture.content())), "Native bag lost item " + label)),
            () -> true, 5, () -> {}));
        close(label, false);
    }

    private void jewelryGuide() {
        int[] home = new int[1];
        steps.add(new Step("jewelry-book", () -> server(p -> JewelryFixture.guide(p, Client.item(JewelryFixture.GUIDE))),
            () -> mc.player.getMainHandItem().is(Client.item(JewelryFixture.GUIDE)), 8, () -> {}));
        steps.add(new Step("jewelry-read", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
            () -> OccultGuide.displayed(mc, Client.screen(mc), JewelryFixture.BOOK_SCREEN), 9, () -> {
                home[0] = JewelryFixture.page(Client.screen(mc));
                jewelryPage("jewelry-guide");
            }));
        steps.add(new Step("jewelry-turn", () -> JewelryFixture.turn(Client.screen(mc), -1),
            () -> JewelryFixture.page(Client.screen(mc)) == home[0] + 1, 9, () -> jewelryPage("jewelry-page")));
        steps.add(new Step("jewelry-back", () -> JewelryFixture.turn(Client.screen(mc), 1),
            () -> JewelryFixture.page(Client.screen(mc)) == home[0], 6, () -> {}));
        steps.add(new Step("jewelry-close", () -> Client.screen(mc).onClose(),
            () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 7, () -> {}));
    }

    private void jewelryPage(String label) {
        frames.put(label, new Frame("", Client.screen(mc).getClass().getName(), "", 0,
            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(label);
    }

    private void spellResearch() {
        steps.add(new Step("spells-page", () -> server(p -> SpellbookFixture.manuscript(p, Client.item(SpellbookFixture.PAGE))),
            () -> mc.player.getMainHandItem().is(Client.item(SpellbookFixture.PAGE)), 8, () -> {}));
        steps.add(new Step("spells-read", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
            () -> OccultGuide.displayed(mc, Client.screen(mc), SpellbookFixture.RESEARCH), 9, () -> {
                frames.put("spells-research", new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("spells-research");
            }));
        steps.add(new Step("spells-cancel", () -> SpellbookFixture.cancel(Client.screen(mc),
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)),
            () -> OccultGuide.displayed(mc, Client.screen(mc), SpellbookFixture.RESEARCH), 19, () -> {}));
        steps.add(new Step("spells-close", () -> Client.screen(mc).onClose(),
            () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu
                && mc.player.getMainHandItem().is(Client.item(SpellbookFixture.PAGE)), 7, () -> {}));
    }

    private void arsPage(ArsFixture.Page page) {
        steps.add(new Step(page.label + "-seed", () -> server(p -> page.seed(p, Client.level(p), origin,
                        Client.item(page.item()), Client.block(ArsFixture.Page.TABLE))),
                () -> Client.screen(mc) == null && mc.player.getMainHandItem().is(Client.item(page.item())), 14, () -> {
                    if (page != ArsFixture.Page.BOOK) return;
                    frames.put("ars-hud", new Frame(page.item(), "", "minecraft:inventory", mc.player.inventoryMenu.slots.size(),
                            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame("ars-hud");
                }));
        steps.add(new Step(page.label + "-open", () -> page.open(mc, origin),
                () -> OccultGuide.displayed(mc, Client.screen(mc), page.type(plan.minecraft)), 13, () -> {
                    frames.put(page.label, new Frame(page.item(), Client.screen(mc).getClass().getName(), "", 0,
                            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame(page.label);
                }));
        steps.add(new Step(page.label + "-close", () -> page.close(Client.screen(mc)),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu
                        && mc.player.inventoryMenu.getCarried().isEmpty()
                        && mc.player.getMainHandItem().is(Client.item(page.item())), 7, () -> {}));
    }

    private void captureStandalone(String name, String source) {
        var screen = Client.screen(mc);
        require(screen != null && !(screen instanceof AbstractContainerScreen<?>)
                && mc.player.containerMenu == mc.player.inventoryMenu, "Expected standalone screen for " + name);
        frames.put(name, new Frame(source, screen.getClass().getName(), "", 0,
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void astral() {
        steps.add(new Step("astral-learn", () -> server(p -> AstralFixture.learn(p, Client.item(AstralFixture.TOME))),
                () -> mc.player.getMainHandItem().is(Client.item(AstralFixture.TOME)), 15, () -> {}));
        astralReader(false);
        steps.add(new Step("astral-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 8, () -> {}));
        steps.add(new Step("astral-open-pages", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu
                        && AstralFixture.learned(screen.getMenu(), Client.item(AstralFixture.PAPER)), 12, () -> {
                    mc.options.keyShift.setDown(false);
                    capture("astral-pages", AstralFixture.TOME);
                }));
        steps.add(new Step("astral-leaf", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(AstralFixture.FIRST)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(AstralFixture.PAPER)), 7, () -> {}));
        steps.add(new Step("astral-save-leaf", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && mc.player.getInventory().getItem(9).is(Client.item(AstralFixture.PAPER)), 7, () -> {}));
        close("astral-pages", false);
        steps.add(new Step("astral-hold-paper", () -> server(p -> AstralFixture.holdPaper(p, Client.item(AstralFixture.PAPER))),
                () -> mc.player.getMainHandItem().is(Client.item(AstralFixture.PAPER)), 9, () -> {}));
        astralReader(true);
    }

    private void auraStock(String id) {
        steps.add(new Step("aura-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> AuraFixture.three(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step("aura-deposit", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> AuraFixture.stock(mc.player, mc.player.containerMenu, true), 9, () -> capture("aura-stock", id)));
        steps.add(new Step("aura-stored", () -> server(p -> require(AuraFixture.stock(p, p.containerMenu, true),
                "Unexpected Ender Crate contents")), () -> true, 6, () -> {}));
    }

    private void auraRemote() {
        steps.add(new Step("aura-bind", () -> server(p -> AuraFixture.eye(p, Client.level(p), origin,
                Client.item(AuraFixture.EYE), Client.item(AuraFixture.CACHE))),
                () -> mc.player.getMainHandItem().is(Client.item(AuraFixture.EYE)), 12, () -> {}));
        steps.add(new Step("aura-eye", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && AuraFixture.stock(mc.player, screen.getMenu(), true),
                12, () -> capture("aura-eye", AuraFixture.EYE)));
        steps.add(new Step("aura-paid", () -> server(p -> require(AuraFixture.paid(p, Client.item(AuraFixture.CACHE)),
                "No aura consumption for Ocular use")), () -> true, 6, () -> {}));
        steps.add(new Step("aura-withdraw", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> AuraFixture.three(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step("aura-return-stock", () -> Client.click(containerScreen(), playerSource(9)),
                () -> AuraFixture.stock(mc.player, mc.player.containerMenu, false), 9,
                () -> capture("aura-emptied", AuraFixture.EYE)));
        steps.add(new Step("aura-emptied-check", () -> server(p -> require(AuraFixture.stock(p, p.containerMenu, false),
                "Unexpected Ocular stock after return")), () -> true, 6, () -> {}));
        close("aura-eye", false);
        steps.add(new Step("aura-book-give", () -> server(p -> AuraFixture.book(p, plan.minecraft)),
                () -> mc.player.getMainHandItem().is(Client.item("patchouli:guide_book")), 12, () -> {}));
        steps.add(new Step("aura-read", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> OccultGuide.displayed(mc, Client.screen(mc), AuraFixture.GUIDE), 13,
                () -> captureStandalone("aura-book", AuraFixture.BOOK)));
        steps.add(new Step("aura-done", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 7, () -> {}));
    }

    private void astralReader(boolean paper) {
        String label = paper ? "astral-paper" : "astral-tome";
        steps.add(new Step(label + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> AstralFixture.reader(Client.screen(mc), paper), 13,
                () -> captureStandalone(label, paper ? AstralFixture.PAPER : AstralFixture.TOME)));
        steps.add(new Step(label + "-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 7, () -> {}));
    }

    private void astralAltar(String name, String block) {
        steps.add(new Step(name + "-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> AstralFixture.three(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step(name + "-insert",
                () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(AstralFixture.FIRST)),
                () -> AstralFixture.three(mc.player.containerMenu.getSlot(AstralFixture.FIRST).getItem())
                        && mc.player.containerMenu.getCarried().isEmpty(), 9, () -> capture(name + "-grid", block)));
        steps.add(new Step(name + "-check", () -> server(p -> require(AstralFixture.state(p, p.containerMenu, true),
                "Altar input was not committed")), () -> true, 5, () -> {}));
        steps.add(new Step(name + "-take",
                () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(AstralFixture.FIRST)),
                () -> AstralFixture.three(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step(name + "-put-back", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && AstralFixture.three(mc.player.getInventory().getItem(9)),
                6, () -> {}));
    }

    private void automaticTable(String id, boolean enabled) {
        steps.add(new Step("det-setting-" + enabled,
                () -> server(p -> org.siu.fixture.DisenchantFixture.automatic(Client.block(id), enabled)),
                () -> true, 3, () -> {}));
    }

    private void collector(boolean advanced) {
        var fixture = new CollectorFixture(advanced);
        String label = fixture.label;
        steps.add(new Step(label + "-place", () -> server(p ->
                fixture.place(p, Client.level(p), origin, Client.block(fixture.block))),
                () -> fixture.placed(mc, origin, Client.block(fixture.block)), 8, () -> {}));
        openCollector(fixture, false);
        collectorSettings(fixture, false);
        if (advanced) {
            Runnable sample = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(9));
            Runnable filter = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(CollectorFixture.FILTER));
            steps.add(new Step(label + "-take", sample, () -> CollectorFixture.sample(mc.player.containerMenu.getCarried()),
                    6, () -> {}));
            steps.add(new Step(label + "-filter", filter, () -> CollectorFixture.filter(mc.player.containerMenu, true),
                    8, () -> {
                require(CollectorFixture.sample(mc.player.containerMenu.getCarried()), "Collector consumed the template");
                capture(label + "-filter", fixture.block);
            }));
            steps.add(new Step(label + "-put-back", sample, () -> mc.player.containerMenu.getCarried().isEmpty()
                    && CollectorFixture.sample(mc.player.getInventory().getItem(9)), 7, () -> {}));
            close(label + "-dismiss", false);
            openCollector(fixture, true);
            steps.add(new Step(label + "-drops", () -> server(p -> fixture.drop(Client.level(p), origin)),
                    () -> true, 15, () -> server(p -> require(fixture.collected(Client.level(p), origin, false),
                    "Expected only whitelisted dirt in barrel"))));
            steps.add(new Step(label + "-clear", filter, () -> CollectorFixture.filter(mc.player.containerMenu, false),
                    7, () -> server(p -> require(CollectorFixture.filter(p.containerMenu, false)
                    && CollectorFixture.sample(p.getInventory().getItem(9)) && p.containerMenu.getCarried().isEmpty(),
                    "Collector filter did not clear cleanly"))));
        }
        collectorSettings(fixture, true);
        if (advanced) {
            steps.add(new Step(label + "-collected", () -> server(p -> require(
                    fixture.collected(Client.level(p), origin, true) && CollectorFixture.sample(p.getInventory().getItem(9)),
                    "Restored collector did not accept remaining stone")), () -> true, 5, () -> {}));
            close(label, true);
        }
        else steps.add(new Step(label + "-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 8, () -> {}));
    }

    private void openCollector(CollectorFixture fixture, boolean reopen) {
        steps.add(new Step(fixture.label + (reopen ? "-reopen" : "-open"), () -> fixture.open(mc, origin),
                () -> fixture.advanced ? Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && (!reopen || CollectorFixture.filter(screen.getMenu(), true))
                        : Client.screen(mc) != null && Client.screen(mc).getClass().getName().equals(CollectorFixture.WIDGET),
                12, () -> {
            if (!reopen) fixture.start(mc.level, origin);
            else {
                require(fixture.matches(mc.level, origin), "Collector lost its settings");
                server(p -> require(fixture.matches(Client.level(p), origin)
                        && CollectorFixture.filter(p.containerMenu, true) && p.containerMenu.getCarried().isEmpty()
                        && CollectorFixture.sample(p.getInventory().getItem(9)), "Collector lost its filter"));
            }
            if (fixture.advanced) capture(fixture.label + (reopen ? "-reopened" : ""), fixture.block);
            else captureStandalone(fixture.label, fixture.block);
        }));
    }

    private void collectorSettings(CollectorFixture fixture, boolean restore) {
        String label = fixture.label + (restore ? "-restored" : "-settings");
        for (var button : fixture.buttons()) {
            steps.add(new Step(label + "-" + button.name(), () -> {
                fixture.expect(button, restore);
                if (fixture.advanced) Client.click(containerScreen(), button.x, button.y(restore));
                else Client.clickAbsolute(Client.screen(mc), button.left(mc), button.top(mc, restore));
            }, () -> fixture.matches(mc.level, origin), 5, () -> {}));
        }
        steps.add(new Step(label + "-check", () -> server(p -> require(fixture.confirmed(Client.level(p), origin, restore)
                && (fixture.advanced || p.containerMenu == p.inventoryMenu), label)), () -> true, 8, () -> {
            if (fixture.advanced) capture(label, fixture.block);
            else if (!restore) captureStandalone(label, fixture.block);
        }));
    }

    private void wirelessChargers() {
        for (String tier : List.of("basic", "advanced")) for (String target : List.of("block", "player")) {
            String id = "wirelesschargers:" + tier + "_wireless_" + target + "_charger";
            String label = "charger-" + tier + "-" + target;
            steps.add(new Step(label + "-place", () -> server(p -> {
                p.getInventory().clearContent();
                p.inventoryMenu.broadcastFullState();
                Client.level(p).setBlock(origin, Client.block(id).defaultBlockState(), 3);
            }), () -> mc.level.getBlockState(origin).is(Client.block(id)) && mc.level.getBlockEntity(origin) != null,
                    8, () -> {}));
            steps.add(new Step(label + "-open", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(origin), Direction.UP, origin, false)),
                    () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName()
                            .equals("com.supermartijn642.core.gui.WidgetScreen"), 10,
                    () -> captureStandalone(label, id)));
            steps.add(new Step(label + "-close", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 5, () -> {}));
        }
    }

    private void biblioEditor(BiblioFixture.Editor editor) {
        String label = editor.label;
        steps.add(new Step(label + "-supply", () -> server(p ->
                editor.prepare(p, Client.level(p), origin, Client.item(editor.id))),
                () -> editor.ready(mc, origin, Client.item(editor.id)), 8, () -> {}));
        if (editor == BiblioFixture.Editor.TYPEWRITER)
            steps.add(new Step(label + "-paper", () -> editor.use(mc, origin),
                    () -> mc.player.getMainHandItem().isEmpty() && Client.screen(mc) == null, 10, () -> {}));
        steps.add(new Step(label + "-open", () -> editor.use(mc, origin),
                () -> editor.shown(Client.screen(mc), plan.minecraft), 10, () -> captureStandalone(label, editor.id)));
        if (editor == BiblioFixture.Editor.CLOCK) {
            steps.add(new Step("bc-trigger", () -> Client.clickAbsolute(Client.screen(mc),
                    mc.getWindow().getGuiScaledWidth() / 2 - 50, mc.getWindow().getGuiScaledHeight() / 2 + 97),
                    () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("ClockTriggerEditScreen"),
                    8, () -> captureStandalone("bc-trigger", editor.id)));
            steps.add(new Step("bc-trigger-back", () -> Client.screen(mc).onClose(),
                    () -> editor.shown(Client.screen(mc), plan.minecraft), 8, () -> {}));
        }
        steps.add(new Step(label + "-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 8, () -> {}));
    }

    private void additionsBooklet() {
        standaloneItem("aa-book", "actuallyadditions:booklet", "GuiBookLanding");
    }

    private void standaloneItem(String label, String book, String screen) {
        steps.add(new Step(label + "-equip", () -> server(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Client.item(book)));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(Client.item(book)), 7, () -> {}));
        steps.add(new Step(label + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals(screen),
                9, () -> captureStandalone(label, book)));
        if (book.equals(EnergizedFixture.BOOK)) for (boolean next : List.of(true, false)) {
            String page = next ? "energy-book-next" : "energy-book-back";
            steps.add(new Step(page, () -> EnergizedFixture.turn(Client.screen(mc), next,
                    (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)),
                    // Wait beyond a ten-tick catch-up frame. The page number
                    // changes on click before the next page reaches the target.
                    () -> EnergizedFixture.page(Client.screen(mc), next ? 1 : 0), 14, () -> captureStandalone(page, book)));
        }
        steps.add(new Step(label + "-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 7, () -> {}));
    }

    private void draconicGear() {
        for (var gear : DraconicFixture.Gear.values()) {
            var name = gear.label;
            steps.add(new Step(name + "-equip", () -> server(p -> gear.equip(p, Client.item(gear.item))),
                    () -> gear.returned(mc.player, Client.item(gear.item)), 7, () -> {}));
            steps.add(new Step(name + "-open", gear::open, () -> gear.shown(Client.screen(mc), mc.player), 12, () -> {
                if (gear == DraconicFixture.Gear.DISLOCATOR) captureStandalone(name, gear.item);
                else capture(name, gear.item);
            }));
            steps.add(new Step(name + "-close", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null && gear.returned(mc.player, Client.item(gear.item)), 7,
                    () -> server(p -> require(gear.returned(p, Client.item(gear.item)), "Lost " + gear.item))));
            if (gear == DraconicFixture.Gear.MODULES) draconicHud(gear);
        }
    }

    private void draconicHud(DraconicFixture.Gear gear) {
        String name = "de-hud-editor";
        var point = new int[2];
        steps.add(new Step("de-hud-reopen", gear::open, () -> gear.shown(Client.screen(mc), mc.player), 10, () -> {
            var view = containerScreen();
            try {
                var gui = view.getClass().getMethod("getModularGui").invoke(view);
                var root = gui.getClass().getMethod("getRoot").invoke(gui);
                point[0] = ((Number) root.getClass().getMethod("xMin").invoke(root)).intValue() + 22;
                point[1] = ((Number) root.getClass().getMethod("yMin").invoke(root)).intValue() + 9;
                pointer(mc, view, point[0], point[1]);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot find Draconic module panel", failure);
            }
        }));
        steps.add(new Step(name, () -> Client.clickAbsolute(containerScreen(), point[0], point[1]),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName()
                        .equals("com.brandon3055.brandonscore.client.gui.HudConfigGui$Screen"), 9, () -> {
            // The publisher goes directly from a live module menu to a non-menu
            // screen. Record the real backing menu here, even after the switch.
            var menu = mc.player.containerMenu;
            require(menu != mc.player.inventoryMenu, "Draconic now closes the original module menu");
            frames.put(name, new Frame(gear.item, Client.screen(mc).getClass().getName(),
                    BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
            saveFrame(name);
        }));
        steps.add(new Step("de-hud-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null, 8, () -> server(p -> {
            require(p.containerMenu != p.inventoryMenu && "draconicevolution:modular_item".equals(
                    String.valueOf(BuiltInRegistries.MENU.getKey(p.containerMenu.getType()))),
                    "Unexpected original HUD close");
            // Release that orphan before the next independent case.
            p.closeContainer();
        })));
        steps.add(new Step("de-hud-release", () -> {}, () -> gear.returned(mc.player, Client.item(gear.item)), 7,
                () -> server(p -> require(gear.returned(p, Client.item(gear.item)), "Lost HUD source"))));
    }

    private void inventoryControl() {
        String name = plan.scenario + "-inventory";
        steps.add(new Step(name + "-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 15, () -> {}));
        steps.add(new Step(name, () -> {
            if (plan.scenario.equals("esm")) {
                String type = "com.leobeliik.extremesoundmuffler.gui.buttons."
                        + (plan.minecraft.equals("1.20.1") ? "InvButton" : "ESMInv");
                var buttons = containerScreen().children().stream()
                        .filter(child -> child.getClass().getName().equals(type))
                        .toList();
                require(buttons.size() == 1, "Expected one ESM launcher");
                var widget = (net.minecraft.client.gui.components.AbstractWidget) buttons.get(0);
                pointer(mc, containerScreen(), widget.getX() + 5, widget.getY() + 5);
            } else {
                try {
                    var handler = Class.forName("net.blay09.mods.trashslot.client.TrashSlotGuiHandler");
                    var slot = handler.getMethod("getTrashSlotComponent").invoke(null);
                    require((boolean) slot.getClass().getMethod("isVisible").invoke(slot), "TrashSlot is hidden");
                } catch (ReflectiveOperationException failure) {
                    throw new IllegalStateException("Cannot inspect TrashSlot", failure);
                }
            }
        }, () -> true, 10, () -> capture(name, "")));
        close(name, false);
    }

    private Object ftbGroup() {
        var groups = containerScreen().children().stream()
                .filter(child -> child.getClass().getName().equals(FtbFixture.GROUP)).toList();
        require(groups.size() == 1, "Expected one FTB sidebar");
        return groups.get(0);
    }

    private void packOverlays() {
        steps.add(new Step("pack-debug", () -> PackOverlays.debug(mc, true), () -> Client.screen(mc) == null,
                15, () -> { PackOverlays.contributors(mc); worldFrame("pack-debug"); }));
        steps.add(new Step("pack-debug-close", () -> PackOverlays.debug(mc, false),
                () -> Client.screen(mc) == null, 4, () -> {}));
        steps.add(new Step("pack-quest-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 12, () -> {}));
        steps.add(new Step("pack-quest-hover", () -> {
            var pos = FtbFixture.layout(ftbGroup(), false).get(PackOverlays.QUESTS);
            pointer(mc, containerScreen(), pos.get(0) + 8, pos.get(1) + 8);
        }, () -> FtbFixture.hovered(ftbGroup(), false, PackOverlays.QUESTS), 6, () -> {}));
        steps.add(new Step("pack-quest-open", () -> {
            var pos = FtbFixture.layout(ftbGroup(), false).get(PackOverlays.QUESTS);
            HostedInput.click(containerScreen(), plan.minecraft, pos.get(0) + 8, pos.get(1) + 8);
        }, () -> PackOverlays.questScreen(Client.screen(mc)), 20, () -> {}));
        steps.add(new Step("pack-quest", () -> PackOverlays.openQuest(Client.screen(mc)),
                () -> PackOverlays.questScreen(Client.screen(mc)), 20,
                () -> captureStandalone("pack-quest", PackOverlays.QUESTS)));
        steps.add(new Step("pack-quest-close", () -> PackOverlays.close(Client.screen(mc)),
                () -> Client.screen(mc) == null || Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        steps.add(new Step("pack-quest-exit", () -> {
            if (Client.screen(mc) instanceof InventoryScreen inventory) inventory.onClose();
        }, () -> Client.screen(mc) == null && mc.player.inventoryMenu.getCarried().isEmpty(), 8, () -> {}));
    }

    private void ftbSidebar() {
        boolean legacy = plan.minecraft.equals("1.20.1");
        if (legacy) {
            var hud = new UltimineHud();
            steps.add(new Step("ultimine-setup", () -> server(hud::prepare),
                    () -> pending.isDone() && hud.ready(mc), 6, () -> {}));
            steps.add(new Step("ultimine-hold", () -> hud.hold(mc, true),
                    () -> Client.screen(mc) == null && hud.active(mc, false), 12, () -> worldFrame("ultimine-hold")));
            steps.add(new Step("ultimine-wheel", () -> hud.cycle(mc),
                    () -> Client.screen(mc) == null && hud.active(mc, true), 12, () -> worldFrame("ultimine-wheel")));
            steps.add(new Step("ultimine-release", () -> hud.hold(mc, false),
                    () -> Client.screen(mc) == null && hud.released(), 6, () -> worldFrame("ultimine-release")));
            steps.add(new Step("ultimine-server", () -> server(hud::finish), () -> pending.isDone(), 6, () -> {}));
        }
        var ranks = new FtbRanks();
        boolean refresh = plan.minecraft.equals("26.1.2") && !loaded.containsKey("fabricloader");
        steps.add(new Step("rank-setup", () -> server(p -> ranks.setup(mc.getSingleplayerServer(), p)),
                () -> pending.isDone(), 6, () -> {}));
        query(FtbRanks.membership(plan.minecraft, true));
        if (refresh) steps.add(new Step("rank-assigned-refresh", () -> server(p -> ranks.refresh(mc.getSingleplayerServer(), p, true)),
                () -> pending.isDone(), 6, () -> {}));
        steps.add(new Step("rank-active", () -> server(p -> ranks.verify(mc.getSingleplayerServer(), p, true)),
                () -> pending.isDone(), 6, () -> {}));
        query(FtbRanks.message(plan.minecraft, true));
        query(FtbRanks.membership(plan.minecraft, false));
        if (refresh) steps.add(new Step("rank-revoked-refresh", () -> server(p -> ranks.refresh(mc.getSingleplayerServer(), p, false)),
                () -> pending.isDone(), 6, () -> {}));
        steps.add(new Step("rank-cleanup", () -> server(p -> ranks.cleanup(mc.getSingleplayerServer(), p)),
                () -> pending.isDone(), 6, () -> {}));
        query(FtbRanks.message(plan.minecraft, false));
        steps.add(new Step("ftb-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 15, () -> {}));
        steps.add(new Step("ftb-inventory", () -> {
            var pos = FtbFixture.layout(ftbGroup(), legacy).get(FtbFixture.MAP);
            pointer(mc, containerScreen(), pos.get(0) + 8, pos.get(1) + 8);
        }, () -> FtbFixture.hovered(ftbGroup(), legacy, FtbFixture.MAP), 10, () -> capture("ftb-inventory", "")));
        steps.add(new Step("ftb-trash-seed", () -> server(p -> {
            p.getInventory().setItem(11, new ItemStack(Items.POPPY, 3));
            p.getInventory().setItem(12, new ItemStack(Items.APPLE, 4));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getInventory().getItem(11).getCount() == 3
                && mc.player.getInventory().getItem(12).getCount() == 4, 5, () -> {}));
        ftbTrash(legacy, "ftb-trash");
        steps.add(new Step("ftb-trash-pick", () -> Client.click(containerScreen(), playerSource(11)),
                () -> mc.player.containerMenu.getCarried().getCount() == 3, 5, () -> {}));
        steps.add(new Step("ftb-trash-deposit", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(0).getItem().getCount() == 3,
                7, () -> capture("ftb-trash-filled", "")));
        steps.add(new Step("ftb-trash-shift", () -> {
            var screen = containerScreen();
            var slot = playerSource(12);
            HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                    (int) screenField(screen, "topPos") + slot.y + 8);
        }, () -> mc.player.containerMenu.getSlot(1).getItem().getCount() == 4, 7, () -> server(p -> {
            var flowers = p.containerMenu.getSlot(0).getItem();
            var apples = p.containerMenu.getSlot(1).getItem();
            require(flowers.is(Items.POPPY) && flowers.getCount() == 3 && apples.is(Items.APPLE) && apples.getCount() == 4
                    && p.containerMenu.getCarried().isEmpty(), "Wrong server Trash Can contents");
        })));
        close("ftb-trash", false);
        steps.add(new Step("ftb-inventory-again", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 15, () -> {}));
        ftbTrash(legacy, "ftb-trash-empty");
        steps.add(new Step("ftb-trash-discard", () -> server(p -> require(
                p.getInventory().countItem(Items.POPPY) == 0 && p.getInventory().countItem(Items.APPLE) == 0
                        && p.containerMenu.slots.subList(0, 36).stream().noneMatch(Slot::hasItem)
                        && p.containerMenu.getCarried().isEmpty(), "Expected fresh server Trash Can")), () -> true, 5, () -> {}));
        close("ftb-trash-empty", false);
    }

    private void ftbTrash(boolean legacy, String name) {
        steps.add(new Step(name + "-hover", () -> {
            var pos = FtbFixture.layout(ftbGroup(), legacy).get(FtbFixture.TRASH);
            pointer(mc, containerScreen(), pos.get(0) + 8, pos.get(1) + 8);
        }, () -> FtbFixture.hovered(ftbGroup(), legacy, FtbFixture.TRASH), 6, () -> {}));
        steps.add(new Step(name + "-open", () -> {
            var pos = FtbFixture.layout(ftbGroup(), legacy).get(FtbFixture.TRASH);
            HostedInput.click(containerScreen(), plan.minecraft, pos.get(0) + 8, pos.get(1) + 8);
        }, () -> mc.player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu menu
                && menu.slots.size() == 72 && menu.slots.subList(0, 36).stream().noneMatch(Slot::hasItem)
                && containerScreen().getTitle().getString().equals("Trash Can"), 10, () -> capture(name, "")));
    }

    private void filters() {
        String item = SmartFilterFixture.ITEM;
        steps.add(new Step("fts-seed", () -> server(p -> SmartFilterFixture.seed(p, Client.item(item))),
                () -> mc.player.getOffhandItem().is(Client.item(item)) && mc.player.getMainHandItem().is(Client.item(item)),
                7, () -> {}));
        for (boolean cancel : List.of(false, true)) {
            String label = cancel ? "fts-reopen" : "fts-main";
            var sample = cancel ? Items.DIAMOND : Items.EMERALD;
            steps.add(new Step(label, () -> SmartFilterFixture.open(mc),
                    () -> SmartFilterFixture.shown(Client.screen(mc), false), 8, () -> captureStandalone(label, item)));
            steps.add(new Step(label + "-add", () -> filterClick(SmartFilterFixture.ADD),
                    () -> SmartFilterFixture.choices(Client.screen(mc)), 6, () -> {
                if (!cancel) captureStandalone("fts-options", item);
            }));
            steps.add(new Step(label + "-choose", () -> filterClick(SmartFilterFixture.MATCH),
                    () -> SmartFilterFixture.shown(Client.screen(mc), true), 8, () -> {
                if (!cancel) captureStandalone("fts-item", item);
            }));
            steps.add(new Step(label + "-select", () -> SmartFilterFixture.ghost(Client.screen(mc), sample),
                    () -> SmartFilterFixture.selected(Client.screen(mc), sample), 8, () -> {
                if (!cancel) captureStandalone("fts-ghost", item);
            }));
            String action = cancel ? SmartFilterFixture.CANCEL : SmartFilterFixture.DONE;
            steps.add(new Step(label + "-preview", () -> filterClick(action),
                    () -> SmartFilterFixture.shown(Client.screen(mc), false), 8, () -> {
                if (!cancel) captureStandalone("fts-preview", item);
            }));
            steps.add(new Step(label + "-finish", () -> filterClick(action),
                    () -> Client.screen(mc) == null && SmartFilterFixture.saved(mc.player, Client.item(item)), 9,
                    () -> server(p -> require(SmartFilterFixture.saved(p, Client.item(item)), "Original filter lost hand or selection"))));
        }
        for (var edit : SmartFilterFixture.Main.values()) {
            steps.add(new Step(edit.label, () -> edit.run(mc, Client.screen(mc), plan.minecraft),
                    () -> edit.ready(Client.screen(mc), mc.player, Client.item(item)), 8, () -> {
                if (edit.capture()) captureStandalone(edit.label, item);
                if (edit == SmartFilterFixture.Main.CLOSE)
                    server(p -> require(SmartFilterFixture.saved(p, Client.item(item), true), "Filters crossed hands"));
            }));
        }
    }

    private void filterClick(String key) {
        SmartFilterFixture.click(Client.screen(mc), key, (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y));
    }

    private void amendments() {
        for (var book : AmendmentsFixture.Book.cases(plan.minecraft)) {
            String prefix = book.prefix;
            steps.add(new Step(prefix + "setup", () -> server(p ->
                    AmendmentsFixture.prepare(p, Client.level(p), book.position(origin))),
                    () -> mc.level.getBlockState(book.position(origin)).is(Blocks.LECTERN)
                            && mc.player.getMainHandItem().is(Items.WRITABLE_BOOK), 8, () -> {}));
            steps.add(new Step(prefix + "place", () -> AmendmentsFixture.use(mc, book.position(origin)),
                    () -> AmendmentsFixture.placed(mc, book.position(origin)) && Client.screen(mc) == null, 7, () -> {}));
            for (var edit : book.steps) {
                String label = prefix + edit.label;
                steps.add(new Step(label, () -> edit.run(mc, book.position(origin), Client.screen(mc), plan.minecraft),
                        () -> edit.ready(Client.screen(mc), mc), 9, () -> {
                    if (book.capture(edit)) {
                        var menu = mc.player.containerMenu;
                        frames.put(label, new Frame("minecraft:lectern", Client.screen(mc).getClass().getName(),
                                BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                        saveFrame(label);
                    }
                }));
                if (edit.closed()) {
                    // The original 3.1.1 signer discards a title-only change. Pin that exact outcome
                    // separately from the successful fresh signature. SIU must sign both books.
                    boolean dropped = edit == AmendmentsFixture.Edit.FINALIZE && book == AmendmentsFixture.Book.REOPENED
                            && plan.minecraft.equals("26.1.2");
                    boolean signed = edit == AmendmentsFixture.Edit.FINALIZE && !dropped;
                    steps.add(new Step(label + (dropped ? "-original-unsigned" : "-verify"), () -> server(p ->
                            require(AmendmentsFixture.saved(p, Client.level(p), book.position(origin), plan.minecraft, signed),
                                    "Unexpected server book after " + label)), () -> pending.isDone(), 6, () -> {}));
                }
            }
        }
        if (!plan.minecraft.equals("1.20.1")) steps.add(new Step("amendments-pickup", () -> server(p -> {
            AmendmentsFixture.Held.SHULKER.equip(p);
            require(AmendmentsFixture.pickup(p, Client.level(p), AmendmentsFixture.Destination.OFFHAND, plan.minecraft),
                    "Original offhand pickup failed");
            if (plan.minecraft.equals("26.1.2")) {
                AmendmentsFixture.Held.BUNDLE.equip(p);
                require(AmendmentsFixture.pickup(p, Client.level(p), AmendmentsFixture.Destination.OFFHAND, plan.minecraft),
                        "Original bundle pickup failed");
            }
            if (plan.scenario.equals("amendments") && loaded.containsKey("neoforge")) {
                AmendmentsFixture.Held.BOTH.equip(p);
                require(AmendmentsFixture.pickup(p, Client.level(p), AmendmentsFixture.Destination.OFFHAND, plan.minecraft),
                        "Original offhand priority failed");
                p.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
                require(AmendmentsFixture.pickup(p, Client.level(p), AmendmentsFixture.Destination.MAIN, plan.minecraft),
                        "Original main hand pickup failed");
            }
        }), () -> true, 8, () -> {}));
    }

    private void reliquary() {
        String belt = ReliquaryFixture.BELT;
        String charm = ReliquaryFixture.CHARM;
        String tome = ReliquaryFixture.TOME;
        steps.add(new Step("reliq-seed", () -> server(p -> ReliquaryFixture.prepare(p,
                Client.item(belt), Client.item(charm), plan.minecraft)),
                () -> mc.player.getMainHandItem().is(Client.item(belt))
                        && mc.player.getInventory().getItem(10).is(Client.item(charm)), 10, () -> {}));
        for (boolean reopening : new boolean[]{false, true}) {
            String label = reopening ? "reliq-reopen" : "reliq-empty";
            steps.add(new Step(label + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                            && screen.getMenu() == mc.player.containerMenu
                            && ReliquaryFixture.ring(screen.getMenu(), reopening ? 2 : 0, Client.item(charm)),
                    12, () -> capture(label, belt)));
            for (int i = 0; i < 2; i++) {
                int index = reopening ? 1 - i : i;
                String frame = i == 0 ? "reliq-loaded" : "reliq-pair";
                steps.add(new Step(label + "-pick-" + i, () -> Client.click(containerScreen(),
                        reopening ? mc.player.containerMenu.getSlot(index) : playerSource(9 + index)),
                        () -> mc.player.containerMenu.getCarried().is(Client.item(charm)), 6, () -> {}));
                steps.add(new Step(label + "-put-" + i, () -> Client.click(containerScreen(),
                        reopening ? playerSource(9 + index) : mc.player.containerMenu.getSlot(index)),
                        () -> ReliquaryFixture.ring(mc.player.containerMenu, reopening ? index : index + 1, Client.item(charm)),
                        9, () -> { if (!reopening) capture(frame, belt); }));
            }
            steps.add(new Step(label + "-server", () -> server(p -> require(ReliquaryFixture.stored(p, p.containerMenu,
                    reopening ? 0 : 2, Client.item(charm), plan.minecraft), "Wrong charms or belt owner")),
                    () -> true, 6, () -> {}));
            close(label, false);
        }
        steps.add(new Step("reliq-book", () -> server(p -> ReliquaryFixture.giveTome(p, Client.item(tome))),
                () -> mc.player.getMainHandItem().is(Client.item(tome)), 10, () -> {}));
        steps.add(new Step("reliq-read", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && screen.getMenu().slots.isEmpty(),
                12, () -> capture("reliq-tome", tome)));
        close("reliq-tome", false);
        var full = new ReliquaryFixture.FullBelt();
        steps.add(new Step("reliq-dense-seed", () -> server(p -> full.prepare(p, Client.item(belt), Client.item(charm), Client.item(tome))),
                () -> pending.isDone() && full.ready(mc.player, Client.item(belt), Client.item(tome)), 8, () -> {}));
        steps.add(new Step("reliq-dense", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && full.visible(mc.player.containerMenu, -1),
                12, () -> capture("reliq-dense", belt)));
        steps.add(new Step("reliq-dense-server", () -> server(p -> require(full.matches(p, p.containerMenu, -1),
                "Full belt inventory disagrees with the charm registry")), () -> pending.isDone(), 4, () -> {}));
        close("reliq-dense", false);
    }

    private void vest() {
        vestHeld(false);
        steps.add(new Step("vest-equip", () -> server(VestFixture.BODY::exchange),
                () -> VestFixture.BODY.equipped(mc.player).is(Client.item(VestFixture.LARGE))
                        && mc.player.getMainHandItem().isEmpty(), 8, () -> {}));
        steps.add(new Step("vest-open-worn", VestFixture::worn, () ->
                Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu
                        && VestFixture.contents(mc.player.containerMenu, false, true), 10,
                () -> capture("vest-worn", VestFixture.LARGE)));
        close("vest-worn", false);
        steps.add(new Step("vest-hold", () -> VestFixture.wheel(true),
                () -> VestFixture.row(Client.screen(mc), true), 9, () -> captureStandalone("vest-wheel", VestFixture.LARGE)));
        steps.add(new Step("vest-next", () -> VestFixture.scroll(Client.screen(mc)),
                () -> VestFixture.row(Client.screen(mc), false), 7, () -> captureStandalone("vest-next", VestFixture.LARGE)));
        steps.add(new Step("vest-release", () -> VestFixture.wheel(false),
                () -> Client.screen(mc) == null, 7, () -> {}));
        vestHeld(true);
    }

    // Vest player slots are SlotItemHandlers over an InvWrapper. Their container
    // field is NeoForge's placeholder, and the first main slot follows the banks.
    private Slot vestPlayerSlot() {
        var menu = containerScreen().getMenu();
        return menu.getSlot(menu.slots.size() - 36);
    }

    private void vestHeld(boolean filter) {
        String label = filter ? "vest-filter" : "vest-banks";
        String item = filter ? VestFixture.SMALL : VestFixture.LARGE;
        steps.add(new Step(label + "-seed", () -> server(p -> VestFixture.seed(p, Client.item(item))),
                () -> mc.player.getMainHandItem().is(Client.item(item)), 10, () -> {}));
        if (filter) steps.add(new Step("vest-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 8, () -> {}));
        steps.add(new Step(label + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu
                        && VestFixture.contents(mc.player.containerMenu, filter, false), 12, () -> {
                    mc.options.keyShift.setDown(false);
                    capture(label, item);
                }));
        steps.add(new Step(label + "-pick", () -> Client.click(containerScreen(), vestPlayerSlot()),
                () -> VestFixture.three(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step(label + "-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().getCount() == (filter ? 3 : 0)
                        && VestFixture.contents(mc.player.containerMenu, filter, true), 7, () -> {}));
        if (filter) steps.add(new Step(label + "-put-back", () -> Client.click(containerScreen(), vestPlayerSlot()),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 8, () -> {}));
        steps.add(new Step(label + "-server", () -> server(p -> require(
                VestFixture.stored(p, p.containerMenu, filter, true), "Unexpected vest state")), () -> true,
                6, () -> capture(filter ? "vest-template" : "vest-stored", item)));
        if (filter) steps.add(new Step("vest-clear",
                () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> VestFixture.contents(mc.player.containerMenu, true, false)
                        && VestFixture.three(mc.player.getInventory().getItem(9))
                        && mc.player.containerMenu.getCarried().isEmpty(), 7, () -> {}));
        close(label, false);
    }

    private void magicaRift() {
        steps.add(new Step("rift-seed", () -> server(p ->
                MagicaFixture.rift(p, plan.minecraft, Client.item(MagicaFixture.SPELL))),
                () -> mc.player.getMainHandItem().is(Client.item(MagicaFixture.SPELL)), 12, () -> {}));
        steps.add(new Step("rift-cast", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && screen.getMenu().slots.size() == 45,
                12, () -> capture("magica-rift", MagicaFixture.SPELL)));
        steps.add(new Step("rift-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 3, 6, () -> {}));
        steps.add(new Step("rift-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && mc.player.containerMenu.getSlot(0).getItem().getCount() == 3,
                6, () -> capture("magica-rift-loaded", MagicaFixture.SPELL)));
        steps.add(new Step("rift-storage", () -> server(p -> require(p.containerMenu.getSlot(0).getItem().getCount() == 3
                && p.getInventory().getItem(9).isEmpty() && p.containerMenu.getCarried().isEmpty(),
                "Unexpected Rift contents")), () -> true, 6, () -> {}));
        close("magica-rift", false);
    }

    private void arsRemote(String block) {
        var ready = new java.util.concurrent.atomic.AtomicBoolean();
        steps.add(new Step("ars-nether", () -> {}, () -> {
            if (ready.get()) return true;
            server(p -> ready.set(ArsFixture.prepareRemote(Client.level(p))));
            return false;
        }, 4, () -> {}));
        steps.add(new Step("ars-bind", () -> server(p -> ArsFixture.bind(p, Client.level(p), Client.block(block),
                        Client.item(ArsFixture.INDEX))),
                () -> mc.player.getMainHandItem().is(Client.item(ArsFixture.INDEX)), 12, () -> {}));
        steps.add(new Step("ars-index", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && ArsFixture.listed(view, mc.player.containerMenu),
                12, () -> {}));
        steps.add(new Step("ars-remote-point", () -> Client.hover(mc, containerScreen(), 21, 29),
                () -> true, 5, () -> {}));
        steps.add(new Step("ars-remote-pull", () -> Client.click(containerScreen(), 21, 29),
                () -> mc.player.containerMenu.getCarried().getCount() == 7 && ArsFixture.catalog(mc.player.containerMenu, 1),
                14, () -> capture("ars-remote", block)));
        steps.add(new Step("ars-remote-fill", () -> Client.click(containerScreen(), 21, 29),
                () -> mc.player.containerMenu.getCarried().isEmpty() && ArsFixture.catalog(mc.player.containerMenu, 2),
                14, () -> {}));
        close("ars-remote", false);
        steps.add(new Step("ars-wear", () -> server(ArsFixture::wear),
                () -> mc.player.getMainHandItem().isEmpty()
                        && ArsFixture.BELT.equipped(mc.player).is(Client.item(ArsFixture.INDEX)), 8, () -> {}));
        steps.add(new Step("ars-worn-index", ArsFixture::openWorn,
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && ArsFixture.listed(view, mc.player.containerMenu),
                10, () -> capture("ars-worn", block)));
        close("ars-worn", false);
        steps.add(new Step("ars-unwear", () -> server(p -> ArsFixture.BELT.exchange(p)),
                () -> mc.player.getMainHandItem().is(Client.item(ArsFixture.INDEX)), 8, () -> {}));
        steps.add(new Step("ars-release", () -> server(p -> {
            var home = Client.level(p);
            require(ArsFixture.stored(ArsFixture.remote(home), ArsFixture.REMOTE, 7, false),
                    "Remote lectern stock lost");
            ArsFixture.release(home);
        }), () -> true, 5, () -> {}));
        steps.add(new Step("ars-link", () -> server(p -> ArsFixture.link(p, Client.level(p), origin, Client.block(block))),
                () -> mc.player.getMainHandItem().isEmpty()
                        && mc.level.getBlockEntity(ArsFixture.satellite(origin)) != null, 12, () -> {}));
        steps.add(new Step("ars-linked", () -> ArsFixture.openLink(mc, origin),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && ArsFixture.listed(view, mc.player.containerMenu),
                12, () -> capture("ars-linked", block)));
        close("ars-linked", false);
    }

    private void arsTerminal(String block) {
        steps.add(new Step("ars-contents", () -> {}, () -> ArsFixture.listed(Client.screen(mc), mc.player.containerMenu), 12,
                () -> capture("ars-listed", block)));
        steps.add(new Step("ars-search", () -> {
            Client.click(containerScreen(), 145, 10);
            CreativeInput.type(containerScreen(), "amethyst", true);
        }, () -> ArsFixture.filtered(containerScreen(), mc.player.containerMenu),
                8, () -> capture("ars-filter", block)));
        steps.add(new Step("ars-cell", () -> Client.hover(mc, containerScreen(), 21, 29),
                () -> true, 5, () -> {}));
        steps.add(new Step("ars-pull", () -> Client.click(containerScreen(), 21, 29), () ->
                mc.player.containerMenu.getCarried().getCount() == 7 && ArsFixture.catalog(mc.player.containerMenu, 1),
                16, () -> capture("ars-withdrawn", block)));
        arsStored("ars-taken", 0, false);
        steps.add(new Step("ars-deposit", () -> Client.click(containerScreen(), 21, 29), () ->
                mc.player.containerMenu.getCarried().isEmpty() && ArsFixture.catalog(mc.player.containerMenu, 2),
                16, () -> {}));
        arsStored("ars-restored", 7, false);
        steps.add(new Step("ars-away", () -> Client.hover(mc, containerScreen(), 93, 79),
                () -> true, 5, () -> {}));
        steps.add(new Step("ars-expand", () -> Client.click(containerScreen(), 93, 79),
                () -> !mc.player.containerMenu.getSlot(0).isActive(), 12, () -> capture("ars-expanded", block)));
        arsStored("ars-full", 7, true);
        steps.add(new Step("ars-collapse", () -> Client.click(containerScreen(), 93, 148),
                () -> mc.player.containerMenu.getSlot(0).isActive(), 12, () -> {}));
        arsStored("ars-grid", 7, false);
    }

    private void arsStored(String label, int count, boolean expanded) {
        steps.add(new Step(label, () -> server(p -> require(ArsFixture.stored(Client.level(p), origin, count, expanded)
                && p.containerMenu.getCarried().getCount() == 7 - count, "Incorrect lectern state " + label)),
                () -> true, 6, () -> {}));
    }

    private void spellcraft(String label, String block) {
        var inputs = SpellbookFixture.inputs(label);
        for (int i = 0; i < inputs.length; i++) {
            int source = 9 + i, target = inputs[i];
            steps.add(new Step(label + "-pick-" + source, () -> Client.click(containerScreen(), playerSource(source)),
                () -> mc.player.containerMenu.getCarried().getCount() == 1, 6, () -> {}));
            steps.add(new Step(label + "-put-" + target, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(target)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(target).hasItem(),
                8, () -> {}));
        }
        if (SpellbookFixture.BOOK.equals(label)) {
            steps.add(new Step(label + "-write", () -> Client.click(containerScreen(), 50, 42),
                () -> SpellbookFixture.inscribed(mc.player.containerMenu), 9, () -> {}));
            // Changing the book resets native selection. Click its first inscribed socket to offer extraction.
            steps.add(new Step(label + "-socket", () -> Client.click(containerScreen(), 95, 33),
                () -> mc.player.containerMenu.getSlot(38).hasItem(), 9, () -> {}));
        }
        if (SpellbookFixture.FORGE.equals(label)) {
            steps.add(new Step(label + "-select", () -> Client.click(containerScreen(), 136, 25),
                () -> mc.player.containerMenu.getSlot(39).hasItem(), 9, () -> {}));
        }
        int output = SpellbookFixture.output(label);
        steps.add(new Step(label + "-preview", () -> {},
            () -> SpellbookFixture.scroll(label, mc.player.containerMenu.getSlot(output).getItem()),
            9, () -> capture(label + "-preview", block)));
        steps.add(new Step(label + "-extract", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(output)),
            () -> SpellbookFixture.scroll(label, mc.player.containerMenu.getCarried()), 8, () -> {}));
        steps.add(new Step(label + "-keep", () -> Client.click(containerScreen(), playerSource(9)),
            () -> SpellbookFixture.complete(label, mc.player, mc.player.containerMenu), 9, () -> {
                server(p -> require(SpellbookFixture.complete(label, p, p.containerMenu), "Unbalanced " + label));
                capture(label + "-crafted", block);
            }));
    }

    private void jewelcrafting(String block) {
        steps.add(new Step("jewelry-pattern", () -> Client.click(containerScreen(), 14,
            JewelryFixture.patternY(containerScreen(), "gemset_ring")),
            () -> JewelryFixture.layout(mc.player.containerMenu, 2), 9, () -> capture("jewelry-gemset", block)));
        steps.add(new Step("jewelry-switch", () -> Client.click(containerScreen(), 14,
            JewelryFixture.patternY(containerScreen(), "simple_band")),
            () -> JewelryFixture.layout(mc.player.containerMenu, 1), 9, () -> capture("jewelry-band", block)));
        steps.add(new Step("jewelry-gold", () -> server(p -> {
            require(JewelryFixture.layout(p.containerMenu, 1), "Server still has old pattern");
            p.getInventory().setItem(9, new ItemStack(Items.GOLD_INGOT, 4));
            p.containerMenu.broadcastChanges();
        }), () -> mc.player.getInventory().getItem(9).getCount() == 4, 6, () -> {}));
        steps.add(new Step("jewelry-take", () -> Client.click(containerScreen(), playerSource(9)),
            () -> mc.player.containerMenu.getCarried().getCount() == 4, 7, () -> {}));
        steps.add(new Step("jewelry-fill", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
            () -> mc.player.containerMenu.getCarried().isEmpty() && JewelryFixture.preview(mc.player.containerMenu),
            9, () -> capture("jewelry-preview", block)));
        steps.add(new Step("jewelry-make", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(10)),
            () -> JewelryFixture.ring(mc.player.containerMenu.getCarried()), 8, () -> {}));
        steps.add(new Step("jewelry-keep", () -> Client.click(containerScreen(), playerSource(9)),
            () -> JewelryFixture.complete(mc.player, mc.player.containerMenu), 8, () -> {
                server(p -> require(JewelryFixture.complete(p, p.containerMenu), "Unbalanced simple band"));
                capture("jewelry-crafted", block);
            }));
    }

    private void apotheosis(String label, String block) {
        int cell = ApothFixture.cell(label);
        steps.add(new Step(label + "-seed", () -> server(p -> ApothFixture.seed(label, p, p.containerMenu, plan.minecraft)),
            () -> ApothFixture.ready(label, mc.player.containerMenu), 12, () -> capture(label + "-loaded", block)));
        steps.add(new Step(label + "-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(cell)),
            () -> mc.player.containerMenu.getCarried().getCount() == 1 && !mc.player.containerMenu.getSlot(cell).hasItem(),
            8, () -> {}));
        steps.add(new Step(label + "-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(cell)),
            () -> mc.player.containerMenu.getCarried().isEmpty() && ApothFixture.ready(label, mc.player.containerMenu), 8,
            () -> server(p -> require(ApothFixture.ready(label, p.containerMenu) && p.containerMenu.getCarried().isEmpty(),
                "Missing " + label + " input after return"))));
        if (ApothFixture.table(label)) {
            steps.add(new Step(label + "-offers", () -> {},
                () -> ApothFixture.clues(containerScreen(), mc.player.containerMenu), 8, () -> {}));
        }
        if (label.equals("apoth-gem_case")) {
            steps.add(new Step(label + "-select", () -> {
                require(ApothFixture.selection(mc.player.containerMenu).isEmpty(), "Gem selected before first click");
                Client.click(containerScreen(), 29, 38);
            }, () -> !ApothFixture.selection(mc.player.containerMenu).isEmpty(), 8, () -> capture(label + "-selected", block)));
            steps.add(new Step(label + "-authority", () -> {
                String selected = ApothFixture.selection(mc.player.containerMenu);
                server(p -> require(selected.equals(ApothFixture.selection(p.containerMenu))
                    && p.containerMenu.getCarried().isEmpty(), "Gem Case selection was not synchronized"));
            }, () -> true, 6, () -> {}));
        }
        if (label.equals("apoth-vanilla")) {
            steps.add(new Step(label + "-information", () -> Client.click(containerScreen(), 158, -8),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().endsWith(".EnchantingInfoScreen"),
                8, () -> captureMenuDialog(label + "-info", block)));
            steps.add(new Step(label + "-back", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && ApothFixture.ready(label, mc.player.containerMenu)
                    && ApothFixture.clues(containerScreen(), mc.player.containerMenu), 8, () -> {}));
        }
        boolean raven = label.equals("apoth-raven");
        if (!raven && !label.equals("apoth-salvaging_table")) return;
        steps.add(new Step(label + "-operate", () -> Client.click(containerScreen(), raven ? 145 : 107, raven ? 87 : 43),
            () -> mc.player.containerMenu.getCarried().isEmpty() && (raven
                ? ApothFixture.ravenAdjusted(mc.player.containerMenu) : ApothFixture.salvaged(mc.player.containerMenu)),
            12, () -> capture(label + "-operated", block)));
        steps.add(new Step(label + "-authority", () -> server(p -> require(p.containerMenu.getCarried().isEmpty()
                && (raven ? ApothFixture.ravenAdjusted(p.containerMenu) : ApothFixture.salvaged(p.containerMenu)),
                "Server mismatch after " + label)), () -> true, 6, () -> {}));
    }

    private void occultism(OccultismFixture fixture) {
        var name = fixture.label;
        steps.add(new Step(name + "-seed", () -> server(p -> fixture.seed(p, p.containerMenu)),
            () -> fixture.ready(mc.player.containerMenu), 10, () -> capture(name + "-loaded", fixture.block)));
        steps.add(new Step(name + "-pickup",
            () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.output)),
            () -> fixture.matches(mc.player.containerMenu.getCarried()), 9, () -> server(p ->
                require(fixture.consumed(p.containerMenu, p.containerMenu.getCarried()), "Unconsumed " + name))));
        steps.add(new Step(name + "-store",
            () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.slots)),
            () -> mc.player.containerMenu.getCarried().isEmpty(), 9, () -> server(p ->
                require(fixture.transferred(p, p.containerMenu), "Missing output " + name))));
    }

    private void furnitureHud() {
        var hud = new FurnitureHud[1];
        steps.add(new Step("household-place", () -> {
            hud[0] = new FurnitureHud(origin, plan.minecraft);
            server(p -> hud[0].prepare(p, Client.level(p), Client::block, Client.item(FurnitureHud.KELP)));
        }, () -> mc.player.getMainHandItem().is(Client.item(FurnitureHud.KELP))
            && mc.level.getBlockEntity(origin) != null, 8, () -> {}));
        for (var view : FurnitureHud.View.values()) {
            if (view == FurnitureHud.View.SOURCE) steps.add(new Step("household-equip",
                () -> server(p -> hud[0].equip(p, Client.item(FurnitureHud.TOOL))),
                () -> mc.player.getMainHandItem().is(Client.item(FurnitureHud.TOOL)), 8, () -> {}));
            steps.add(new Step(view.label, () -> hud[0].start(mc, view),
                () -> Client.screen(mc) == null && hud[0].ready(mc, view), 10, () -> {
                    frames.put(view.label, new Frame(view.subject, "", "minecraft:inventory", mc.player.inventoryMenu.slots.size(),
                            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame(view.label);
                }));
        }
        steps.add(new Step("household-cable", () -> server(p -> require(hud[0].connected(Client.level(p), true),
            "Wrench did not link both nodes")), () -> true, 6, () -> {}));
        steps.add(new Step("household-attack", () -> hud[0].attack(mc), () -> hud[0].connected(mc.level, false), 8,
            () -> server(p -> require(hud[0].finish(p, Client.level(p)), "Unreleased wire or missing board ingredient"))));
    }

    private void workshopTools() {
        for (boolean mat : new boolean[]{true, false}) {
            String id = mat ? WorkshopFixture.MAT : WorkshopFixture.COMPUTER;
            String label = mat ? "workshop-mat" : "workshop-computer";
            var type = WorkshopFixture.SCREEN + (mat ? "DoorMatScreen" : "ComputerScreen");
            steps.add(new Step(label + "-fixture", () -> server(p ->
                WorkshopFixture.place(p, Client.level(p), origin, id, Client::block)),
                () -> mat ? mc.player.getMainHandItem().is(Client.block(id).asItem())
                          : WorkshopFixture.powered(mc.level, origin, Client.block(id)), 10, () -> {}));
            steps.add(new Step(label + "-use", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                WorkshopFixture.hit(origin, mat)), () -> Client.screen(mc) != null
                    && Client.screen(mc).getClass().getName().equals(type), 14, () -> {
                        require(mc.player.containerMenu.slots.isEmpty(), "Expected a standalone " + label);
                        capture(label, id);
                    }));
            if (mat) {
                var painting = new WorkshopFixture.Painting();
                steps.add(new Step("workshop-mat-draw", () -> painting.draw(containerScreen(),
                        (x, y) -> Client.click(containerScreen(), x, y)), () -> true, 6,
                    () -> capture("workshop-mat-painted", id)));
                steps.add(new Step("workshop-mat-save", () -> Client.click(containerScreen(), 100, 87),
                    () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 8,
                    () -> server(p -> require(p.containerMenu == p.inventoryMenu && painting.saved(Client.level(p), origin),
                        "Door mat design lost"))));
                continue;
            }
            steps.add(new Step("workshop-computer-boot", () -> {},
                () -> WorkshopFixture.computerReady(Client.screen(mc), false), 6,
                () -> capture("workshop-computer-ready", id)));
            for (boolean open : new boolean[]{true, false}) {
                String action = open ? "workshop-computer-launch" : "workshop-computer-exit";
                steps.add(new Step(action, () -> {
                    var button = WorkshopFixture.computerButton(containerScreen(), !open);
                    Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
                }, () -> WorkshopFixture.computerReady(Client.screen(mc), open), 8,
                    () -> { if (open) capture("workshop-computer-program", id); }));
                steps.add(new Step(action + "-server", () -> server(p -> require(p.containerMenu != p.inventoryMenu
                        && WorkshopFixture.smartHome(Client.level(p).getBlockEntity(origin), open), action)), () -> true, 6, () -> {}));
            }
            close(label, false);
        }
        steps.add(new Step("mailbox-create", () -> server(p ->
            WorkshopFixture.place(p, Client.level(p), WorkshopFixture.mailbox(origin),
                WorkshopFixture.MOD + "oak_mail_box", Client::block)),
            () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().equals(WorkshopFixture.SCREEN + "TextInputScreen"),
            8, () -> {
                frames.put("workshop-name", new Frame("", Client.screen(mc).getClass().getName(), "", 0,
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("workshop-name");
            }));
        steps.add(new Step("mailbox-accept", () -> {
            var screen = Client.screen(mc);
            var button = WorkshopFixture.nameMailbox(screen);
            Client.clickAbsolute(screen, button.getX() + 5, button.getY() + 5);
        }, () -> Client.screen(mc) == null, 10, () -> {}));
    }

    private void workshopTable() {
        boolean[] initial = new boolean[1];
        steps.add(new Step("workshop-neighbors", () -> {
            initial[0] = (boolean) WorkshopFixture.read(mc.player.containerMenu, "shouldSearchNeighbours");
            Client.click(containerScreen(), 197, 70);
        }, () -> initial[0] != (boolean) WorkshopFixture.read(mc.player.containerMenu, "shouldSearchNeighbours"), 10,
            () -> capture("workshop-search", WorkshopFixture.TABLE)));
        steps.add(new Step("workshop-filter", () -> {
            var screen = containerScreen();
            if (!(boolean) WorkshopFixture.member(screen, "craftableOnly")) Client.click(screen, 197, 52);
            pointer(mc, screen, (int) screenField(screen, "leftPos") + 56, (int) screenField(screen, "topPos") + 28);
        }, () -> (int) WorkshopFixture.member(containerScreen(), "hoveredIndex") >= 0, 10, () -> {}));
        steps.add(new Step("workshop-make", () -> Client.click(containerScreen(), 56, 28),
            () -> mc.player.containerMenu.getSlot(12).hasItem(), 10, () -> {
                pointer(mc, containerScreen(), 5, 5);
                capture("workshop-crafted", WorkshopFixture.TABLE);
            }));
        steps.add(new Step("workshop-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(12)),
            () -> !mc.player.containerMenu.getCarried().isEmpty(), 8, () -> server(p -> {
                require(p.containerMenu.getSlot(0).getItem().getCount() < 64 && !p.containerMenu.getCarried().isEmpty(),
                    "Missing crafted item or material debit");
            })));
        steps.add(new Step("workshop-store", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(13)),
            () -> mc.player.containerMenu.getCarried().isEmpty(), 8, () -> {}));
    }

    private void workshopPost() {
        steps.add(new Step("workshop-address", () -> {
            require(WorkshopFixture.addressed(mc.player.containerMenu), "Missing named mailbox");
            Client.click(containerScreen(), 30, 41);
            WorkshopFixture.writeMessage(containerScreen());
        }, () -> WorkshopFixture.member(containerScreen(), "selected") != null, 10,
            () -> capture("workshop-letter", WorkshopFixture.POST)));
        steps.add(new Step("workshop-send", () -> Client.click(containerScreen(), 293, 31),
            () -> (boolean) WorkshopFixture.member(containerScreen(), "responseSuccess")
                && !mc.player.containerMenu.getSlot(0).hasItem(), 12, () -> {
                    capture("workshop-sent", WorkshopFixture.POST);
                    server(p -> require(WorkshopFixture.delivered(Client.level(p), origin), "Mail was not delivered once"));
                }));
    }

    private boolean applianceBookVisible() {
        for (var child : containerScreen().children()) {
            if (child instanceof net.minecraft.client.gui.screens.recipebook.RecipeBookComponent book)
                return book.isVisible();
        }
        throw new IllegalStateException("Appliance has no native recipe book");
    }

    private void appliance(ApplianceFixture fixture) {
        String name = fixture.label;
        boolean[] initial = new boolean[1];
        for (boolean switched : new boolean[]{true, false}) {
            String action = name + (switched ? "-switched" : "-restored");
            steps.add(new Step(action, () -> {
                if (switched) initial[0] = ApplianceFixture.enabled(mc.player.containerMenu);
                Client.click(containerScreen(), 159, 11);
            }, () -> ApplianceFixture.powerDisplayed(containerScreen(), initial[0] ^ switched), 9, () -> {
                if (switched) capture(action, fixture.block);
                server(p -> require(ApplianceFixture.enabled(p.containerMenu) == (initial[0] ^ switched)
                    && ApplianceFixture.openers(Client.level(p), origin) == 1
                    && fixture.balanced(p.containerMenu, p.containerMenu.getCarried(), false), action));
            }));
        }
        if (fixture.recipes() && ReferenceLoader.FABRIC) {
            steps.add(new Step(name + "-fabric-screen", () -> {}, () -> true, 2, () ->
                require(fixture.fabricScreen(containerScreen()), "Unexpected Fabric processing screen for " + name)));
        } else if (fixture.recipes() && loaded.containsKey("fastbench")) {
            String action = name + "-book-hidden";
            steps.add(new Step(action, () -> {
                require(FastBenchFixture.hidden() && !applianceBookVisible(), "Expected pack recipe button suppression");
                FastBenchFixture.assertNativeButton(containerScreen(), false);
                Client.click(containerScreen(), fixture.buttonX(), 43);
            }, () -> true, 10, () -> {
                require(!applianceBookVisible() && mc.player.containerMenu.getCarried().isEmpty(),
                        "Hidden recipe toggle intercepted a click");
                capture(action, fixture.block);
            }));
        } else if (fixture.recipes()) {
            for (boolean visible : new boolean[]{true, false}) {
                String action = name + (visible ? "-book" : "-hide");
                steps.add(new Step(action, () -> Client.click(containerScreen(), fixture.buttonX(), 43),
                    () -> applianceBookVisible() == visible, 9, () -> {
                        if (visible) capture(action, fixture.block);
                    }));
            }
        }
        if (fixture == ApplianceFixture.RECYCLER) {
            steps.add(new Step(name + "-withdrawn", () -> {
                require(ApplianceFixture.recycled(mc.player.containerMenu) == 512, "Missing recycling sample");
                Client.click(containerScreen(), 88, 85);
            }, () -> ApplianceFixture.recycled(mc.player.containerMenu) == 0, 10, () -> {
                capture(name + "-withdrawn", fixture.block);
                server(p -> require(ApplianceFixture.recycled(p.containerMenu) == 0, "Recycling did not pay out"));
            }));
        }
    }

    private void mahou() {
        steps.add(new Step("mahou-seed", () -> server(p -> {
            MahouFixture.seed(p, Client::item);
            var server = mc.getSingleplayerServer();
            var source = server.createCommandSourceStack().withSuppressedOutput();
            for (var effect : MahouFixture.EFFECTS) server.getCommands().performPrefixedCommand(source, effect);
        }), () -> MahouFixture.effects(mc.player) && mc.player.getMainHandItem().is(Client.item(MahouFixture.CODE)),
            10, () -> {}));
        inventory("mahou-effects", 10);
        for (var hand : List.of(InteractionHand.MAIN_HAND, InteractionHand.OFF_HAND)) {
            boolean main = hand == InteractionHand.MAIN_HAND;
            String label = main ? "mahou-code" : "mahou-offhand";
            if (!main) steps.add(new Step("mahou-equip", () -> server(p -> {
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                p.setItemInHand(hand, new ItemStack(Client.item(MahouFixture.SPECIAL)));
                p.inventoryMenu.broadcastFullState();
            }), () -> mc.player.getOffhandItem().is(Client.item(MahouFixture.SPECIAL)), 8, () -> {}));
            steps.add(new Step(label + "-sneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), 6, () -> {}));
            steps.add(new Step(label + "-use", () -> mc.gameMode.useItem(mc.player, hand),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getName().equals(MahouFixture.SCREEN),
                10, () -> {
                    mc.options.keyShift.setDown(false);
                    capture(label, "");
                }));
            if (main) {
                steps.add(new Step("mahou-dirt", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> MahouFixture.dirt(mc.player, mc.player.containerMenu, mc.player.containerMenu.getCarried(), true),
                    7, () -> {}));
                steps.add(new Step("mahou-reject", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> MahouFixture.dirt(mc.player, mc.player.containerMenu, mc.player.containerMenu.getCarried(), true),
                    6, () -> server(p -> require(MahouFixture.dirt(p, p.containerMenu, p.containerMenu.getCarried(), true),
                        "Invalid stack entered Mystic Code"))));
                steps.add(new Step("mahou-put", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> MahouFixture.dirt(mc.player, mc.player.containerMenu, mc.player.containerMenu.getCarried(), false),
                    6, () -> {}));
                steps.add(new Step("mahou-take", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(MahouFixture.SCROLL)), 7, () -> {}));
                steps.add(new Step("mahou-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(2)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && MahouFixture.balanced(
                        mc.player.containerMenu, mc.player, Client.item(MahouFixture.SCROLL), true), 9,
                    () -> capture("mahou-scroll", "")));
                steps.add(new Step("mahou-server", () -> server(p -> require(
                    MahouFixture.balanced(p.containerMenu, p, Client.item(MahouFixture.SCROLL), true), "Scroll lost")),
                    () -> true, 5, () -> {}));
            }
            close(label, false);
        }
    }

    private void creativeCategories() {
        steps.add(new Step("categories-mode", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
            () -> mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("categories-open", () -> Client.screen(mc, new CreativeModeInventoryScreen(
            mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
            () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 10, () -> {}));
        // Fabric cancels a vanilla selectTab for tabs on another page. The
        // isolated Refurbished profile has one mod tab on the second page.
        if (ReferenceLoader.FABRIC) steps.add(new Step("categories-page", () -> {
            var arrow = containerScreen().children().stream()
                .filter(child -> child.getClass().getName().contains(".FabricCreativeGuiComponents$"))
                .map(net.minecraft.client.gui.components.AbstractWidget.class::cast)
                .max(java.util.Comparator.comparingInt(net.minecraft.client.gui.components.AbstractWidget::getX))
                .orElseThrow(() -> new IllegalStateException("Missing Fabric creative page controls"));
            Client.clickAbsolute(containerScreen(), arrow.getX() + arrow.getWidth() / 2, arrow.getY() + arrow.getHeight() / 2);
        }, () -> true, 5, () -> {}));
        steps.add(new Step("categories-all", () -> selectCreativeCategory(
            CreativeCategoriesFixture.tab(CreativeCategoriesFixture.FURNITURE)),
            () -> CreativeCategoriesFixture.enabled().size() > 4
                && containerScreen().children().stream().anyMatch(child ->
                    child instanceof net.minecraft.client.gui.components.AbstractWidget widget && widget.visible
                    && child.getClass().getName().endsWith(".CreativeFilters$FilterTab")),
            10, () -> capture("categories-all", "")));
        steps.add(new Step("categories-first", () -> Client.click(containerScreen(), -12, 24),
            () -> CreativeCategoriesFixture.enabled().equals(java.util.Set.of(0)), 10,
            () -> capture("categories-first", "")));
        if (plan.scenario.equals("categories") && plan.minecraft.equals("1.21.1")) {
            steps.add(new Step("categories-starlight", () -> selectCreativeCategory(
                CreativeCategoriesFixture.tab(CreativeCategoriesFixture.STARLIGHT)),
                () -> CreativeCategoriesFixture.sections().size() > 1, 10, () -> capture("categories-starlight", "")));
            steps.add(new Step("categories-section", () -> Client.click(containerScreen(), -15, 22),
                () -> CreativeCategoriesFixture.sections().equals(java.util.Set.of(0)), 10,
                () -> capture("categories-section", "")));
        }
        close("categories-creative", false);
        steps.add(new Step("categories-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
            () -> !mc.player.isCreative(), 8, () -> {}));
    }

    private void creativeSections() {
        steps.add(new Step("sections-mode", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
            () -> mc.player.isCreative(), 8, () -> {}));
        steps.add(new Step("sections-open", () -> Client.screen(mc, new CreativeModeInventoryScreen(
            mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
            () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 10, () -> {}));
        for (String namespace : List.of("selling_bin", "starcatcher")) {
            String frame = namespace.equals("selling_bin") ? "sections-selling" : "sections-animated";
            steps.add(new Step(frame, () -> {
                selectCreativeCategory(CreativeSectionsFixture.tab(namespace));
            }, () -> !CreativeSectionsFixture.sections(namespace).isEmpty(), 12, () -> capture(frame, "")));
        }
        steps.add(new Step("sections-collapsed", () -> Client.click(containerScreen(), 161,
            25 + 18 * CreativeSectionsFixture.row(1)), () -> CreativeSectionsFixture.collapsed(1),
            10, () -> capture("sections-collapsed", "")));
        close("sections-creative", false);
        steps.add(new Step("sections-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
            () -> !mc.player.isCreative(), 8, () -> {}));
    }

    private void creativeSearch() {
        steps.add(new Step("pack-mode-creative", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
            () -> mc.player.isCreative(), 8, () -> {}));
        // Match vanilla's creative handoff directly. With deferred screen events, an intermediate
        // survival screen can tick after it skips recipe book initialization in creative mode.
        steps.add(new Step("pack-creative", () -> Client.screen(mc, new CreativeModeInventoryScreen(
            mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
            () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 16, () -> capture("pack-creative", "")));
        boolean ordinarySearch = plan.scenario.equals("tabfocus");
        steps.add(new Step("creative-tab-search", () -> Client.click(containerScreen(), 178, -14),
            () -> containerScreen().children().stream().anyMatch(child ->
                child instanceof net.minecraft.client.gui.components.EditBox box && box.visible && box.isFocused() == ordinarySearch),
            10, () -> capture("creative-tab-search", "")));
        if (ordinarySearch) {
            boolean star = plan.minecraft.equals("1.20.1");
            String query = star ? "atm star" : "crafting table";
            steps.add(new Step("pack-creative-filter", () -> CreativeInput.type(containerScreen(), query, star),
                () -> containerScreen().children().stream().anyMatch(child ->
                    child instanceof net.minecraft.client.gui.components.EditBox box && query.equals(box.getValue()))
                    && containerScreen().getMenu().slots.stream().anyMatch(slot ->
                        slot.getItem().is(Client.item(star ? "allthetweaks:atm_star" : "minecraft:crafting_table"))),
                10, () -> capture("pack-creative-filter", "")));
        }
        close("pack-creative", false);
        steps.add(new Step("pack-mode-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
            () -> !mc.player.isCreative(), 8, () -> {}));
    }

    private void magnet(String label, String id, boolean held) {
        boolean filtered = held || label.equals(plan.scenario.equals("coils") ? "magnet-basic" : "magnet-advanced");
        var panel = new MagnetFixture(held, filtered);
        steps.add(new Step(label + "-settings", () -> panel.start(mc.level, origin, mc.player),
                () -> true, 2, () -> {}));
        for (boolean restore : new boolean[]{false, true}) {
            String action = label + (restore ? "-restore" : "-changed");
            for (var button : panel.buttons(restore)) {
                steps.add(new Step(action + "-" + button.name(), () -> {
                    panel.expect(button, restore);
                    Client.click(containerScreen(), button.x(restore), button.y(restore));
                }, () -> panel.matches(mc.level, origin, mc.player), 4, () -> {
                    if (button == MagnetFixture.Button.X && !restore) capture(label + "-axis", id);
                }));
            }
            steps.add(new Step(action, () -> server(p -> require(panel.confirmed(Client.level(p), origin, p, restore), action)),
                    () -> panel.confirmed(mc.level, origin, mc.player, restore), 6, () -> {
                if (!restore) capture(action, id);
            }));
            if (filtered) {
                if (!restore) magnetFilter(label, id, held, panel);
                int scale = restore ? 2 : 3;
                String frame = label + "-scale-" + scale;
                steps.add(new Step(frame, () -> {
                    mc.options.guiScale().set(scale);
                    Client.resize(mc);
                }, () -> mc.getWindow().getGuiScale() == scale && Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu, 8, () -> {
                    require(panel.confirmed(mc.level, origin, mc.player, restore)
                            && !mc.player.containerMenu.getSlot(0).hasItem() && mc.player.containerMenu.getCarried().isEmpty()
                            && mc.player.getInventory().getItem(9).getCount() == 13, "Lost magnet settings on resize");
                    if (!restore) capture(frame, id);
                }));
            }
        }
    }

    private void magnetFilter(String name, String id, boolean held, MagnetFixture panel) {
        steps.add(new Step(name + "-sample", () -> server(p -> {
            p.getInventory().setItem(9, new ItemStack(Client.item("minecraft:dirt"), 13));
            p.containerMenu.broadcastFullState();
        }), () -> mc.player.containerMenu.getSlot(9).getItem().getCount() == 13, 6, () -> {}));
        Runnable sample = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(9));
        Runnable filter = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0));
        steps.add(new Step(name + "-take", sample, () -> mc.player.containerMenu.getCarried().getCount() == 13, 6, () -> {}));
        steps.add(new Step(name + "-filter", filter, () -> mc.player.containerMenu.getSlot(0).hasItem(), 8, () -> {
            require(mc.player.containerMenu.getCarried().getCount() == 13, "Magnet took a filter item");
            capture(name + "-filter", id);
        }));
        steps.add(new Step(name + "-return", sample, () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        close(name + "-dismiss", false);
        if (held) steps.add(new Step(name + "-resneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step(name + "-reopen", () -> {
            if (held) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            else mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin));
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && view.getMenu() == mc.player.containerMenu && view.getMenu().getSlot(0).getItem().is(Items.DIRT)
                && view.getMenu().getCarried().isEmpty() && mc.player.getInventory().getItem(9).getCount() == 13, 10, () -> {
            if (held) mc.options.keyShift.setDown(false);
            require(panel.confirmed(mc.level, origin, mc.player, false), "Magnet settings lost on reopen");
            capture(name + "-reopened", id);
            server(p -> require(panel.confirmed(Client.level(p), origin, p, false)
                    && p.containerMenu.getSlot(0).getItem().is(Items.DIRT)
                    && p.containerMenu.getSlot(0).getItem().getCount() == 1
                    && p.getInventory().getItem(9).getCount() == 13, "Filter lost after reopen"));
        }));
        steps.add(new Step(name + "-clear", filter, () -> !mc.player.containerMenu.getSlot(0).hasItem(), 6, () ->
                server(p -> require(p.getInventory().getItem(9).getCount() == 13 && !p.containerMenu.getSlot(0).hasItem(),
                        "Filter did not clear cleanly"))));
    }

    private void moduleTweaker() {
        steps.add(new Step("mek-equip", () -> server(p -> MekanismDevices.equip(p, Client.item("mekanism:meka_tool"),
                Client.item("mekanism:mekasuit_helmet"))), () -> Client.screen(mc) == null &&
                MekanismDevices.equipped(mc.player, Client.item("mekanism:meka_tool"), Client.item("mekanism:mekasuit_helmet")),
                6, () -> {}));
        steps.add(new Step("mek-module", MekanismDevices::moduleKey,
                () -> mc.player.containerMenu != mc.player.inventoryMenu, 10, () -> capture("mek-module", "")));
        steps.add(new Step("mek-options", () -> {
            var selector = MekanismDevices.helmet(mc.player.containerMenu);
            Client.click(containerScreen(), selector.x + 8, selector.y + 8);
            Client.click(containerScreen(), 90, 145);
        }, () -> MekanismDevices.helmetOptions(containerScreen()), 8, () -> capture("mek-options", "")));
        close("mek-module", false);
    }

    private void robit() {
        var entity = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step("mek-deploy", () -> server(p -> entity.set(MekanismDevices.deploy(Client.level(p), p,
                origin, Client.block("mekanism:chargepad"), Client.item(MekanismDevices.ROBIT)))),
                () -> mc.player.getMainHandItem().isEmpty() && mc.level.getEntity(entity.get()) != null, 10, () -> {}));
        steps.add(new Step("mek-robit", () -> MekanismDevices.interact(mc, entity.get()),
                () -> mc.player.containerMenu != mc.player.inventoryMenu, 12, () -> capture("mek-robit", MekanismDevices.ROBIT)));
        boolean[] before = new boolean[1];
        steps.add(new Step("mek-robit-drop", () -> {
            before[0] = MekanismDevices.pickup(mc.level, entity.get());
            Client.click(containerScreen(), 161, 44);
        }, () -> MekanismDevices.pickup(mc.level, entity.get()) != before[0], 8,
                () -> capture("mek-robit-drop", MekanismDevices.ROBIT)));
        for (var page : MekanismStructures.pages("mek-robit"))
            machinePage(page.label(), MekanismDevices.ROBIT, page.x(), page.y(), page.menu());
        steps.add(new Step("mek-robit-remove", () -> server(p -> Client.level(p).getEntity(entity.get()).discard()),
                () -> mc.level.getEntity(entity.get()) == null && mc.player.containerMenu == mc.player.inventoryMenu,
                8, () -> {}));
    }

    private void cart(String label, String menu, java.util.function.ToIntFunction<ServerPlayer> spawn) {
        var entity = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step("place-" + label, () -> server(p -> entity.set(spawn.applyAsInt(p))),
                () -> mc.player.getMainHandItem().isEmpty() && mc.level.getEntity(entity.get()) != null, 8, () -> {}));
        steps.add(new Step("use-" + label, () -> {
                    var vehicle = mc.level.getEntity(entity.get());
                    if (label.equals(SteveCartFixture.CART)) SteveCartFixture.use(mc, vehicle);
                    else Client.interact(mc, vehicle);
                },
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu, 12, () -> capture(label, menu)));
        // Both mod authors leave the controls open while their carts move.
        if (menu.endsWith("_locomotive") || label.equals(SteveCartFixture.CART)) close(label, false);
        steps.add(new Step("remove-" + label, () -> server(p -> Client.level(p).getEntity(entity.get()).discard()),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 6,
                () -> server(p -> require(p.containerMenu == p.inventoryMenu, "Stale cart menu " + label))));
    }

    private void refinedItem(String name, String id) {
        boolean equipped = name.startsWith("rs-worn-");
        boolean quartz = name.equals(RefinedGear.QUARTZ);
        var power = RefinedGear.power(name, plan.minecraft);
        steps.add(new Step("seed-" + name, () -> server(p -> {
            RefinedFixture.prepareHeld(p, Client.level(p), origin, Client.item(id), Client::block);
            if (name.equals("rs-security_card")) RefinedCard.bindVisitor(p, Client.level(p));
            if (power != null) power.prepare(p, Client.level(p), origin, Client::block);
            if (name.equals(RefinedFixture.CRAFTING)) {
                for (var upgrade : RefinedFixture.UPGRADES)
                    p.getInventory().setItem(upgrade.source(), new ItemStack(Client.item(upgrade.id())));
                p.inventoryMenu.broadcastChanges();
            }
        }),
                () -> mc.player.getMainHandItem().is(Client.item(id)), 24, () -> {}));
        if (RefinedFixture.wireless(name)) {
            steps.add(new Step("sneak-" + name, () -> mc.options.keyShift.setDown(true),
                    () -> mc.player.isShiftKeyDown(), 5, () -> {}));
            steps.add(new Step("bind-" + name, () -> RefinedFixture.bind(mc, origin),
                    () -> RefinedFixture.bound(mc.player.getMainHandItem()), 6,
                    () -> mc.options.keyShift.setDown(false)));
            steps.add(new Step("release-" + name, () -> {}, () -> !mc.player.isShiftKeyDown(), 5, () -> {}));
        }
        if (quartz) steps.add(new Step("rs-quartz-stow", () -> server(RefinedGear::stowQuartz),
                () -> RefinedGear.quartzReady(mc.player, Client.item(id)), 8, () -> {}));
        if (equipped) steps.add(new Step("equip-" + name, () -> server(RefinedGear::exchange),
                () -> mc.player.getMainHandItem().isEmpty() && RefinedGear.equipped(mc.player).is(Client.item(id)), 8, () -> {}));
        steps.add(new Step("open-" + name, () -> {
            if (equipped || quartz) RefinedGear.open(name);
            else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        },
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && mc.player.containerMenu != mc.player.inventoryMenu && view.getMenu() == mc.player.containerMenu,
                12, () -> {
                    var source = quartz ? mc.player.getInventory().getItem(RefinedGear.QUARTZ_SLOT)
                            : equipped ? RefinedGear.equipped(mc.player) : mc.player.getMainHandItem();
                    require(source.is(Client.item(id)), "Item source changed at " + name);
                    capture(name, id);
                }));
        if (power != null) {
            steps.add(new Step(name + (power.empty() ? "-uncharged" : "-debited"),
                    () -> server(p -> power.verify(quartz ? p.getInventory().getItem(RefinedGear.QUARTZ_SLOT)
                            : RefinedGear.equipped(p))), () -> pending.isDone(), 3, () -> {}));
            if (quartz) quartzCraft(id, power);
            if (power.grid()) refinedGrid(id, power);
        }
        if (RefinedFixture.classicUpgrade(name)) {
            steps.add(new Step(name + "-ready", () -> {
                var slot = RefinedFixture.classicSelector(mc.player.containerMenu);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> mc.player.containerMenu.getCarried().isEmpty(), 25, () -> {}));
            steps.add(new Step(name + "-select", () ->
                    Client.click(containerScreen(), RefinedFixture.classicSelector(mc.player.containerMenu)),
                    () -> RefinedFixture.classicSelected(mc.player.getMainHandItem())
                            && mc.player.containerMenu.getCarried().isEmpty(),
                    8, () -> capture(name + "-selected", id)));
        }
        if (name.equals(RefinedRadio.CLASSIC_SOURCE)) classicUniversalModes(id);
        if (RefinedCard.applies(name)) refinedCard(name, id);
        if (name.equals(RefinedFixture.CRAFTING))
            for (var upgrade : RefinedFixture.UPGRADES) refinedUpgrade(id, upgrade);
        close(name, false);
        if (equipped) steps.add(new Step("unequip-" + name, () -> server(p -> {
            RefinedGear.exchange(p);
            if (power != null) require(power.retained(p, Client.level(p)), "Inventory mismatch after " + name);
        }),
                () -> RefinedGear.equipped(mc.player).isEmpty() && mc.player.getMainHandItem().is(Client.item(id)), 8, () -> {}));
        steps.add(new Step("retained-" + name, () -> server(p -> require(
                p.containerMenu == p.inventoryMenu && p.inventoryMenu.getCarried().isEmpty()
                        && (quartz ? p.getInventory().getItem(RefinedGear.QUARTZ_SLOT).is(Client.item(id))
                                && RefinedFixture.bound(p.getInventory().getItem(RefinedGear.QUARTZ_SLOT))
                                && power.retained(p, Client.level(p))
                            : p.getMainHandItem().is(Client.item(id))
                                && (!RefinedFixture.wireless(name) || RefinedFixture.bound(p.getMainHandItem())))
                        && (!RefinedFixture.classicUpgrade(name) || RefinedFixture.classicSelected(p.getMainHandItem())),
                "Refined Storage item was not retained after " + name)), () -> true, 3, () -> {}));
        if (name.equals(RefinedRadio.SOURCE) || name.equals(RefinedRadio.CLASSIC_SOURCE))
            universalRadio(id, name.equals(RefinedRadio.CLASSIC_SOURCE));
    }

    private void classicUniversalModes(String id) {
        for (var mode : RefinedRadio.ClassicMode.values()) {
            steps.add(new Step(mode.label + "-switch", () -> {
                var button = RefinedRadio.ClassicMode.button(containerScreen());
                Client.clickAbsolute(containerScreen(), button.getX() + 9, button.getY() + 9);
            }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                    && mode.active(mc.player.containerMenu, mc.player), 12, () -> {}));
            steps.add(new Step(mode.label, () -> Client.hover(mc, containerScreen(), 48, 10),
                    () -> mode.active(mc.player.containerMenu, mc.player), 6, () -> {
                        RefinedRadio.ClassicMode.button(containerScreen());
                        capture(mode.label, id);
                        server(p -> require(mode.active(p.containerMenu, p), "Wrong Universal Grid mode " + mode));
                    }));
        }
    }

    private void quartzCraft(String id, RefinedGear.Power power) {
        steps.add(new Step("rs-quartz-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Items.OAK_LOG), 5, () -> {}));
        steps.add(new Step("rs-quartz-recipe", () -> Client.click(containerScreen(), RefinedGear.matrix(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && RefinedGear.matrix(mc.player.containerMenu).getItem().is(Items.OAK_LOG)
                        && RefinedGear.planks(RefinedGear.result(mc.player.containerMenu).getItem()),
                8, () -> capture("rs-quartz-recipe", id)));
        steps.add(new Step("rs-quartz-take", () -> Client.click(containerScreen(), RefinedGear.result(mc.player.containerMenu)),
                () -> RefinedGear.planks(mc.player.containerMenu.getCarried())
                        && !RefinedGear.matrix(mc.player.containerMenu).hasItem()
                        && !RefinedGear.result(mc.player.containerMenu).hasItem(), 6, () -> {}));
        steps.add(new Step("rs-quartz-store", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && RefinedGear.planks(playerSource(9).getItem()),
                6, () -> capture("rs-quartz-store", id)));
        steps.add(new Step("rs-quartz-debit", () -> server(power::crafted), () -> pending.isDone(), 3, () -> {}));
    }

    private void universalRadio(String id, boolean classic) {
        var radio = new RefinedRadio(classic);
        steps.add(new Step("rs-radio-travel", () -> server(p ->
                radio.travel(mc.getSingleplayerServer(), p, origin, Client::block)),
                () -> mc.level != null && mc.level.dimension().equals(net.minecraft.world.level.Level.NETHER)
                        && mc.player != null && mc.player.getMainHandItem().is(Client.item(id))
                        && mc.player.getInventory().getItem(9).getCount() == 32
                        && Client.screen(mc) == null && !Client.overlay(mc), 24, () -> {}));
        if (classic) {
            steps.add(new Step("rs-classic-radio-offline", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    () -> true, 20, () -> require(Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu,
                    "Offline transmitter accepted a cross-dimensional request")));
            steps.add(new Step("rs-classic-radio-power", () -> server(p -> require(
                    RefinedRadio.classicReconnect(mc.getSingleplayerServer(), p, origin),
                    "Wrong inventory after denied opening")), () -> pending.isDone(), 18, () -> {}));
        }
        steps.add(new Step("rs-radio-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && mc.player.containerMenu != mc.player.inventoryMenu
                        && RefinedFixture.active(view, false), 12, () -> {}));
        steps.add(new Step("rs-radio-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 32, 5, () -> {}));
        for (var action : RefinedRadio.Action.values()) {
            if (classic && action == RefinedRadio.Action.OFFLINE) continue;
            String label = action.frame(classic);
            if (!classic && action != RefinedRadio.Action.DEPOSIT)
                steps.add(new Step(label + "-switch", () -> server(p ->
                        radio.switchAntenna(mc.getSingleplayerServer(), origin, action)), () -> pending.isDone(), 18, () -> {}));
            steps.add(new Step(label + "-hover", () -> Client.hover(mc, containerScreen(), 15, 27),
                    () -> true, 6, () -> {}));
            steps.add(new Step(label, () -> Client.click(containerScreen(), 15, 27),
                    () -> mc.player.containerMenu.getCarried().getCount() == action.cursor()
                            && (action == RefinedRadio.Action.OFFLINE
                                || RefinedFixture.active(containerScreen(), action == RefinedRadio.Action.DEPOSIT)),
                    10, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    radio.valid(mc.getSingleplayerServer(), p, origin, action),
                    "Wireless transfer mismatch at " + label)), () -> pending.isDone(), 4, () -> {}));
        }
        steps.add(new Step("rs-radio-restore", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(9).getCount() == 32,
                5, () -> {}));
        if (!classic) for (var tab : RefinedRadio.Tab.values()) {
            steps.add(new Step(tab.label + "-hover", () -> {
                var point = tab.original(containerScreen());
                pointer(mc, containerScreen(), point[0], point[1]);
            }, () -> true, 6, () -> {}));
            steps.add(new Step(tab.label + "-open", () -> {
                var point = tab.original(containerScreen());
                Client.clickAbsolute(containerScreen(), point[0], point[1]);
            }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                    && tab.menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(view.getMenu().getType()))),
                    12, () -> {}));
            steps.add(new Step(tab.label, () -> Client.hover(mc, containerScreen(), 48, 7),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getMainHandItem().is(Client.item(id)),
                    5, () -> {
                        tab.original(containerScreen());
                        capture(tab.label, id);
                    }));
        }
        close("rs-radio", false);
        steps.add(new Step("rs-radio-home", () -> server(p -> require(
                RefinedRadio.returnHome(mc.getSingleplayerServer(), p, origin), "Wireless source or storage changed after close")),
                () -> mc.level != null && mc.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
                        && mc.player != null && mc.player.getMainHandItem().is(Client.item(id))
                        && Client.screen(mc) == null && !Client.overlay(mc), 18, () -> {}));
    }

    private void refinedUpgrade(String id, RefinedFixture.Upgrade upgrade) {
        String action = upgrade.action();
        steps.add(new Step(action + "-pickup", () -> Client.click(containerScreen(), playerSource(upgrade.source())),
                () -> mc.player.containerMenu.getCarried().is(Client.item(upgrade.id())), 6, () -> {}));
        steps.add(new Step(action + "-install", () ->
                Client.click(containerScreen(), upgrade.socket(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && upgrade.socket(mc.player.containerMenu).getItem().is(Client.item(upgrade.id())),
                10, () -> capture(action + "-installed", id)));
        if (upgrade.picker()) {
            steps.add(new Step(action + "-open", () -> {
                var button = upgrade.button(containerScreen());
                Client.clickAbsolute(containerScreen(), button.getX() + 9, button.getY() + 9);
            }, () -> RefinedFixture.pickerAmount(Client.screen(mc), 1), 8, () -> {}));
            steps.add(new Step(action + "-preset", () -> RefinedFixture.pickerIncrement(Client.screen(mc), plan.minecraft, 10),
                    () -> RefinedFixture.pickerAmount(Client.screen(mc), 10), 4, () -> {}));
            steps.add(new Step(action + "-increment", () -> RefinedFixture.pickerIncrement(Client.screen(mc), plan.minecraft, 1),
                    () -> RefinedFixture.pickerAmount(Client.screen(mc), 11), 8, () -> captureMenuDialog(action + "-amount", id)));
            steps.add(new Step(action + "-return", () -> RefinedFixture.pickerConfirm(Client.screen(mc), plan.minecraft),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                            && screen.getMenu() == mc.player.containerMenu
                            && upgrade.stored(mc.player.containerMenu, Client.item(upgrade.id())),
                    10, () -> server(p -> require(upgrade.stored(p.containerMenu, Client.item(upgrade.id()))
                            && p.getInventory().getItem(upgrade.source()).isEmpty(), "Block picker amount did not persist"))));
            return;
        }
        steps.add(new Step(action + "-open", () -> {
            var button = upgrade.button(containerScreen());
            Client.clickAbsolute(containerScreen(), button.getX() + 9, button.getY() + 9);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                && screen.getClass().getSimpleName().equals(upgrade.magnet() ? "MagnetScreen" : "UpgradeScreen")
                && screen.getMenu() == mc.player.containerMenu, 10, () -> capture(upgrade.label() + "-upgrade", id)));
        steps.add(new Step(action + "-select", () -> {
            if (upgrade.magnet()) {
                var toggle = RefinedFixture.magnetTarget(containerScreen());
                Client.clickAbsolute(containerScreen(), toggle.getX() + 9, toggle.getY() + 9);
            } else Client.click(containerScreen(), playerSource(9));
        }, () -> upgrade.selected(containerScreen()) && mc.player.containerMenu.getCarried().isEmpty(),
                8, () -> capture(upgrade.label() + "-selected", id)));
        steps.add(new Step(action + "-return", () -> containerScreen().onClose(),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getClass().getSimpleName().equals("CraftingGridScreen") && screen.getMenu() == mc.player.containerMenu,
                10, () -> server(p -> require(upgrade.stored(p.containerMenu, Client.item(upgrade.id()))
                        && p.getInventory().getItem(upgrade.source()).isEmpty(), "Upgrade choice or slot ownership changed"))));
    }

    private void keyCatalog(String name, String id) {
        boolean bus = id.equals(AeKeyFixture.SOULS);
        steps.add(new Step(name + "-seed", () -> server(p -> {
            if (bus) AeKeyFixture.connectLaser(mc.getSingleplayerServer(), p, origin, Client::item);
            else WirelessTerminalFixture.prepare(mc.getSingleplayerServer(), p, origin, id, name,
                    plan.minecraft, false, Client::item);
        }), () -> bus ? AePartFixture.ready(mc, origin, Client.item(id)) : mc.player.getMainHandItem().is(Client.item(id)),
                bus ? 35 : 6, () -> {}));
        steps.add(new Step(name, () -> {
            if (bus) AePartFixture.use(mc, origin); else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && mc.player.containerMenu == view.getMenu()
                && AeKeyFixture.listed(WirelessTerminalFixture.firstCell(view.getMenu().slots), id), 8, () -> capture(name, id)));
        steps.add(new Step(name + "-hover", () -> {
            var cell = WirelessTerminalFixture.firstCell(mc.player.containerMenu.slots);
            Client.hover(mc, containerScreen(), cell.x + 8, cell.y + 8);
        }, () -> true, 8, () -> capture(name + "-hover", id)));
        steps.add(new Step(name + "-authority", () -> server(p -> require(
                AeKeyFixture.stored(mc.getSingleplayerServer(), p, origin, id), "Server storage mismatch for " + id)),
                () -> true, 3, () -> {}));
        close(name, false);
    }

    private void noteBoard() {
        steps.add(new Step("logic-note-seed", () -> server(p -> LogicFixture.seedNote(p,
                new ItemStack(Client.item(LogicFixture.NOTE)))),
                () -> LogicFixture.note(mc.player.getInventory().getItem(9)), 4, () -> {}));
        steps.add(new Step("logic-notes", LogicFixture::openNotes,
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && mc.player.containerMenu != mc.player.inventoryMenu && view.getMenu() == mc.player.containerMenu
                        && LogicFixture.NOTES.equals(String.valueOf(BuiltInRegistries.MENU.getKey(view.getMenu().getType()))),
                12, () -> capture("logic-notes", LogicFixture.NOTES)));
        for (var step : LogicFixture.Note.values()) {
            var label = step.label();
            if (step == LogicFixture.Note.REOPEN) close("logic-note-dismiss", false);
            steps.add(new Step(label, () -> step.apply((net.minecraft.client.gui.screens.Screen) Client.screen(mc), plan.minecraft),
                    () -> step.ready(Client.screen(mc), mc.player), 7, () -> capture(label, LogicFixture.NOTES)));
            steps.add(new Step(label + "-server", () -> server(p -> require(step.installed(p),
                    "Unexpected note board or inventory after " + label)), () -> true, 4, () -> {}));
        }
        close("logic-notes", false);
    }

    private void logicGate(String label, String id, boolean board) {
        steps.add(new Step(label + "-grab", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(LogicFixture.GATE)), 6, () -> {}));
        steps.add(new Step(label + "-place", () -> {
            if (board) Client.click(containerScreen(), LogicFixture.BOARD_X, LogicFixture.BOARD_Y);
            else Client.click(containerScreen(), mc.player.containerMenu.getSlot(0));
        }, () -> mc.player.containerMenu.getCarried().isEmpty() && (board
                ? LogicFixture.oneComponent(mc.player.containerMenu)
                : mc.player.containerMenu.getSlot(0).getItem().is(Client.item(LogicFixture.GATE))),
                12, () -> capture(label + "-loaded", id)));
        steps.add(new Step(label + "-server", () -> server(p ->
                require(p.getInventory().getItem(9).isEmpty() && p.containerMenu.getCarried().isEmpty() && (board
                        ? LogicFixture.oneComponent(p.containerMenu)
                        : p.containerMenu.getSlot(0).getItem().is(Client.item(LogicFixture.GATE))), "Missing gate")),
                () -> true, 4, () -> {}));
    }

    private void logicMode(String id) {
        steps.add(new Step("logic-mode", () -> Client.click(containerScreen(), LogicFixture.MODE_X, LogicFixture.MODE_Y),
                () -> true, 8, () -> capture("logic-mode", id)));
        steps.add(new Step("logic-save", () -> Client.click(containerScreen(), LogicFixture.SAVE_X, LogicFixture.SAVE_Y),
                () -> mc.player.containerMenu == mc.player.inventoryMenu && Client.screen(mc) == null, 8, () -> {}));
        steps.add(new Step("logic-reopen", () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                        && LogicFixture.strong(view.getMenu()), 8, () -> capture("logic-restored", id)));
    }

    private void controlBox(String id) {
        steps.add(new Step("pen-focus", () -> Client.click(containerScreen(), CircuitFixture.EDIT_X, CircuitFixture.EDIT_Y),
                () -> true, 4, () -> {}));
        for (var edit : CircuitFixture.Change.values()) {
            String label = edit.label();
            boolean reopen = edit == CircuitFixture.Change.REOPEN;
            if (reopen) close("pen-dismiss", false);
            steps.add(new Step(label, () -> {
                if (reopen) mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.outlineHit(mc, origin));
                else edit.apply(containerScreen(), (x, y) -> Client.click(containerScreen(), x, y), () -> Client.resize(mc));
            }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                    && edit.ready(view), 10, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p ->
                    require(edit.installed(p.containerMenu), "Control box did not apply " + label)),
                    () -> true, 4, () -> {}));
        }
    }

    private void fieldContents(String label) {
        steps.add(new Step(label + "-fluid", () -> {},
                () -> FieldNetworkFixture.filterFluid(mc.player.containerMenu, label), 3, () -> {}));
        if (plan.scenario.equals("fieldchem")) steps.add(new Step(label + "-chemical", () -> {},
                () -> FieldNetworkFixture.filterChemical(mc.player.containerMenu, label), 3, () -> {}));
    }

    private void chargeDeriver(String id) {
        var battery = Client.item(FieldNetworkFixture.BATTERY);
        steps.add(new Step("mffs-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(battery), 6, () -> {}));
        steps.add(new Step("mffs-load", () -> Client.click(containerScreen(), FieldNetworkFixture.battery(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && FieldNetworkFixture.battery(mc.player.containerMenu).getItem().is(battery), 6, () -> {}));
        steps.add(new Step("mffs-integrate", () -> Client.click(containerScreen(), 105, 90),
                () -> FieldNetworkFixture.integrate(mc.player.containerMenu, false), 7, () -> capture("mffs-integrate", id)));
        steps.add(new Step("mffs-start", () -> Client.click(containerScreen(), 15, 13),
                () -> FieldNetworkFixture.integrate(mc.player.containerMenu, true), 16, () -> {}));
        steps.add(new Step("mffs-check-charge", () -> server(p -> require(
                FieldNetworkFixture.powered(p.containerMenu, battery), "Server did not charge installed battery")),
                () -> true, 3, () -> {
            if (!FieldNetworkFixture.powered(mc.player.containerMenu, battery)) {
                System.err.println("Charged on server, awaiting MFFS client battery state");
                capture("mffs-awaiting-charge", id);
            }
        }));
        steps.add(new Step("mffs-charging", () -> {},
                () -> FieldNetworkFixture.powered(mc.player.containerMenu, battery), 10, () -> capture("mffs-charging", id)));
        steps.add(new Step("mffs-stop", () -> Client.click(containerScreen(), 15, 13),
                () -> FieldNetworkFixture.integrate(mc.player.containerMenu, false), 7, () -> {}));
        steps.add(new Step("mffs-return", () -> {
            var screen = containerScreen();
            var slot = FieldNetworkFixture.battery(mc.player.containerMenu);
            HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                    (int) screenField(screen, "topPos") + slot.y + 8);
        }, () -> FieldNetworkFixture.returned(mc.player.containerMenu, mc.player, battery), 8, () -> capture("mffs-return", id)));
        steps.add(new Step("mffs-charged", () -> server(p -> require(
                FieldNetworkFixture.returned(p.containerMenu, p, battery) && p.containerMenu.getCarried().isEmpty(),
                "Missing charged battery after transfer")), () -> true, 5, () -> {}));
    }

    private void matrixFilter(String id) {
        steps.add(new Step("mffs-take-filter", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(Items.DIAMOND), 6, () -> {}));
        steps.add(new Step("mffs-sample", () -> Client.click(containerScreen(), FieldNetworkFixture.sample(mc.player.containerMenu)),
                () -> FieldNetworkFixture.copied(mc.player.containerMenu, mc.player.containerMenu.getCarried()),
                6, () -> capture("mffs-sample", id)));
        steps.add(new Step("mffs-sample-read", () -> server(p -> require(
                FieldNetworkFixture.copied(p.containerMenu, p.containerMenu.getCarried()),
                "Filter altered carried items")), () -> true, 4, () -> {}));
        steps.add(new Step("mffs-put", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        steps.add(new Step("mffs-clear", () -> {
            var slot = FieldNetworkFixture.sample(mc.player.containerMenu);
            Client.click(containerScreen(), slot.x + 8, slot.y + 8, 1);
        }, () -> !FieldNetworkFixture.sample(mc.player.containerMenu).hasItem(), 6, () -> server(p -> require(
                !FieldNetworkFixture.sample(p.containerMenu).hasItem() && p.containerMenu.getCarried().isEmpty()
                        && p.getInventory().getItem(9).is(Items.DIAMOND) && p.getInventory().getItem(9).getCount() == 5,
                "Filter failed to clear or changed inventory"))));
    }

    private void fieldPages(String label, String id) {
        if (label.endsWith("_block")) fieldContents(label);
        if (label.equals("bbl-exporter")) {
            steps.add(new Step("bbl-grab", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(FieldNetworkFixture.UPGRADE)), 5, () -> {}));
            steps.add(new Step("bbl-upgrade", () -> Client.click(containerScreen(),
                    FieldNetworkFixture.upgrade(mc.player.containerMenu)), () -> mc.player.containerMenu.getCarried().isEmpty()
                    && FieldNetworkFixture.upgrade(mc.player.containerMenu).getItem().is(Client.item(FieldNetworkFixture.UPGRADE)),
                    12, () -> capture("bbl-upgrade", id)));
        }
        for (var page : FieldNetworkFixture.pages(label)) {
            steps.add(new Step(page.label(), () -> Client.click(containerScreen(), page.x(), page.y()),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && BuiltInRegistries.MENU.getKey(view.getMenu().getType()).toString().equals(page.target()),
                    9, () -> capture(page.label(), id)));
            if (label.endsWith("_block")) fieldContents(page.label());
        }
        if (label.equals("bbl-importer_exporter")) {
            steps.add(new Step("bbl-switched", () -> Client.click(containerScreen(), 161, 13),
                    () -> FieldNetworkFixture.importing(mc.player.containerMenu), 10, () -> capture("bbl-switched", id)));
        }
        if (label.equals("bbl-router_manager")) {
            steps.add(new Step("bbl-chart", () -> {}, () -> FieldNetworkFixture.chart(containerScreen()),
                    6, () -> capture("bbl-chart", id)));
        }
    }

    private void factoryLabel() {
        var gun = Client.item(AutomationFixture.GUN);
        boolean classic = CreativeInput.classic(plan.minecraft);
        steps.add(new Step("sfm-equip", () -> server(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(gun));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(gun), 6, () -> {}));
        steps.add(new Step("sfm-label-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("LabelGunScreen"),
                6, () -> {}));
        steps.add(new Step("sfm-label", () -> CreativeInput.type(Client.screen(mc), AutomationFixture.NAME, classic),
                () -> AutomationFixture.named(Client.screen(mc)), 5, () -> captureStandalone("sfm-label", AutomationFixture.GUN)));
        steps.add(new Step("sfm-label-confirm", () -> AutomationFixture.confirmLabel(Client.screen(mc), classic),
                () -> Client.screen(mc) == null && AutomationFixture.labelled(mc.player.getMainHandItem()), 8,
                () -> server(p -> require(AutomationFixture.labelled(p.getMainHandItem()), "Label Gun lost its selected label"))));
    }

    private void managerPages(String id) {
        var menu = new net.minecraft.world.inventory.AbstractContainerMenu[1];
        for (var page : AutomationFixture.Page.values()) {
            steps.add(new Step(page.label(), () -> {
                menu[0] = mc.player.containerMenu;
                var screen = containerScreen();
                page.open(screen, (x, y) -> Client.clickAbsolute(screen, x, y));
            }, () -> page.showing(Client.screen(mc)) && mc.player.containerMenu == menu[0],
                    8, () -> captureMenuDialog(page.label(), id)));
            if (page == AutomationFixture.Page.EDIT) {
                steps.add(new Step("sfm-program", () -> AutomationFixture.typeProgram(Client.screen(mc), plan.minecraft),
                        () -> page.showing(Client.screen(mc)), 8, () -> captureMenuDialog("sfm-program", id)));
                steps.add(new Step("sfm-save", () -> AutomationFixture.saveProgram(Client.screen(mc), plan.minecraft),
                        () -> Client.screen(mc) instanceof AbstractContainerScreen<?> owner && owner.getMenu() == menu[0]
                                && AutomationFixture.saved(menu[0].getSlot(0).getItem()), 30, () -> capture("sfm-running", id)));
                steps.add(new Step("sfm-run", () -> server(p -> require(AutomationFixture.transferred(Client.level(p), origin),
                        "SFM program did not transfer exactly seven emeralds")), () -> true, 4, () -> {}));
                steps.add(new Step("sfm-review", () -> {
                    var screen = containerScreen();
                    page.open(screen, (x, y) -> Client.clickAbsolute(screen, x, y));
                }, () -> AutomationFixture.reopened(Client.screen(mc)) && mc.player.containerMenu == menu[0],
                        8, () -> captureMenuDialog("sfm-review", id)));
            }
            steps.add(new Step(page.label() + "-return", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> owner && owner.getMenu() == menu[0]
                            && mc.player.containerMenu == menu[0], 8, () -> {}));
        }
        steps.add(new Step("sfm-take", () -> Client.click(containerScreen(), menu[0].getSlot(0)),
                () -> menu[0].getCarried().is(Client.item("sfm:disk")) && !menu[0].getSlot(0).hasItem(),
                6, () -> capture("sfm-take", id)));
        steps.add(new Step("sfm-put", () -> Client.click(containerScreen(), menu[0].getSlot(0)),
                () -> menu[0].getCarried().isEmpty() && AutomationFixture.saved(menu[0].getSlot(0).getItem()), 6, () -> {}));
    }

    private void dynamicsActions(String label, String id) {
        for (var action : DynamicsFixture.actions(label)) {
            steps.add(new Step(action.label(), () -> Client.click(containerScreen(), action.x(), action.y()),
                    () -> action.matches(mc.player.containerMenu), 8, () -> capture(action.label(), id)));
            steps.add(new Step(action.label() + "-server", () -> server(p -> require(action.matches(p.containerMenu),
                    "Server did not apply " + action.label())), () -> true, 5, () -> {}));
        }
    }

    private void routerSettings(String id) {
        boolean[] initial = new boolean[1];
        steps.add(new Step("mr-eco", () -> {
            initial[0] = RouterFixture.eco(mc.player.containerMenu);
            Client.click(containerScreen(), 140, 18);
        }, () -> RouterFixture.eco(mc.player.containerMenu) != initial[0], 7, () -> capture("mr-eco", id)));
        steps.add(new Step("mr-socket", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(RouterFixture.PULLER)), 5, () -> {}));
        steps.add(new Step("mr-installed", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(RouterFixture.MODULE)),
                () -> RouterFixture.installed(mc.player.containerMenu, Client.item(RouterFixture.PULLER))
                        && mc.player.containerMenu.getCarried().isEmpty(), 7, () -> capture("mr-installed", id)));
        steps.add(new Step("mr-hover", () -> {
            var slot = mc.player.containerMenu.getSlot(RouterFixture.MODULE);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 7, () -> {}));
        steps.add(new Step("mr-child", () -> {
            var slot = mc.player.containerMenu.getSlot(RouterFixture.MODULE);
            Client.click(containerScreen(), slot.x + 8, slot.y + 8, 2);
        }, () -> mc.player.containerMenu != mc.player.inventoryMenu
                && RouterFixture.BASIC.equals(String.valueOf(BuiltInRegistries.MENU.getKey(mc.player.containerMenu.getType()))),
                8, () -> capture("mr-child", id)));
        nestedFilter(id);
        for (var dialog : RouterFixture.Dialog.EDITS) routerDialog(id, dialog);
        machinePage("mr-back", id, 9, 8, id);
        steps.add(new Step("mr-persisted", () -> server(p -> require(
                RouterFixture.installed(p.containerMenu, Client.item(RouterFixture.PULLER))
                        && RouterFixture.eco(p.containerMenu) != initial[0] && p.containerMenu.getCarried().isEmpty()
                        && p.getInventory().getItem(9).isEmpty()
                        && p.getInventory().countItem(Client.item(RouterFixture.MOD_FILTER)) == 1,
                "Router settings, module or filter missing after return")),
                () -> true, 5, () -> {}));
    }

    private final List<String> staleRegex = new ArrayList<>();

    private void routerDialog(String id, RouterFixture.Dialog dialog) {
        String label = dialog.label;
        var item = Client.item(dialog.item);
        if (dialog != RouterFixture.Dialog.APPEND) {
            steps.add(new Step(label + "-take", () -> Client.click(containerScreen(), playerSource(dialog.source())),
                    () -> mc.player.containerMenu.getCarried().is(item), 5, () -> {}));
            steps.add(new Step(label + "-copy", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(dialog.slot)),
                    () -> mc.player.containerMenu.getSlot(dialog.slot).getItem().is(item)
                            && mc.player.containerMenu.getCarried().is(item), 6, () -> {}));
            steps.add(new Step(label + "-put", () -> Client.click(containerScreen(), playerSource(dialog.source())),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(dialog.source()).getItem().is(item),
                    6, () -> {}));
        }
        steps.add(new Step(label + "-hover", () -> {
            var slot = mc.player.containerMenu.getSlot(dialog.slot);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 7, () -> {}));
        steps.add(new Step(label + "-open", () -> {
            var slot = mc.player.containerMenu.getSlot(dialog.slot);
            Client.click(containerScreen(), slot.x + 8, slot.y + 8, 2);
        }, () -> dialog.open(Client.screen(mc)) && (dialog != RouterFixture.Dialog.APPEND
                || RouterFixture.Dialog.REGEX.displayed(Client.screen(mc))), 8, () -> {}));
        steps.add(new Step(label + "-type", () -> dialog.type(Client.screen(mc), plan.minecraft),
                () -> true, 4, () -> routerDialogFrame(label + "-entered", id)));
        boolean immutable = dialog != RouterFixture.Dialog.INSPECT && !plan.minecraft.equals("1.20.1");
        steps.add(new Step(label, () -> dialog.addEntry(Client.screen(mc), plan.minecraft),
                () -> immutable ? dialog.open(Client.screen(mc)) : dialog.displayed(Client.screen(mc)),
                immutable ? 25 : 7, () -> routerDialogFrame(routerReplyLabel(dialog, label), id)));
        steps.add(new Step(label + "-return", () -> RouterFixture.Dialog.close(Client.screen(mc), plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> host
                        && RouterFixture.BASIC.equals(String.valueOf(BuiltInRegistries.MENU.getKey(host.getMenu().getType())))
                        && dialog.saved(host.getMenu().getSlot(dialog.slot).getItem(), item),
                8, () -> capture(label + "-return", id)));
        steps.add(new Step(label + "-persisted", () -> server(p -> require(
                dialog.saved(p.containerMenu.getSlot(dialog.slot).getItem(), item)
                        && ItemStack.matches(p.getInventory().getItem(dialog.source()), new ItemStack(item)),
                "Lost installed filter or changed original " + label)), () -> true, 4, () -> {}));
    }

    private void routerDialogFrame(String label, String id) {
        frames.put(label, new Frame(id, Client.screen(mc).getClass().getName(), "", 0,
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(label);
    }

    private void heldRouterDialog(RouterFixture.Dialog dialog) {
        String label = dialog.heldLabel();
        var item = Client.item(dialog.item);
        steps.add(new Step(label + "-equip", () -> server(p -> RouterFixture.Dialog.equip(p, item)),
                () -> mc.player.getMainHandItem().is(item), 7, () -> {}));
        Runnable open = () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        Runnable close = () -> RouterFixture.Dialog.close(Client.screen(mc), plan.minecraft);
        steps.add(new Step(label + "-open", open, () -> dialog.open(Client.screen(mc)), 7, () -> {}));
        boolean immutable = dialog == RouterFixture.Dialog.REGEX && !plan.minecraft.equals("1.20.1");
        steps.add(new Step(label, () -> {
            dialog.type(Client.screen(mc), plan.minecraft);
            if (dialog != RouterFixture.Dialog.SYNC) dialog.addEntry(Client.screen(mc), plan.minecraft);
        }, () -> immutable ? dialog.open(Client.screen(mc)) : dialog.displayed(Client.screen(mc)),
                immutable ? 25 : 7, () -> captureStandalone(routerReplyLabel(dialog, label), dialog.item)));
        steps.add(new Step(label + "-save", close, () -> Client.screen(mc) == null
                && dialog.saved(mc.player.getMainHandItem(), item), 7, () -> {}));
        steps.add(new Step(label + "-check", () -> server(p -> require(
                p.containerMenu == p.inventoryMenu && dialog.saved(p.getMainHandItem(), item),
                "Lost handheld settings for " + label)), () -> true, 5, () -> {}));
        steps.add(new Step(label + "-reopen", open, () -> dialog.displayed(Client.screen(mc)), 7,
                () -> captureStandalone(label + "-reopen", dialog.item)));
        steps.add(new Step(label + "-close", close, () -> Client.screen(mc) == null
                && dialog.saved(mc.player.getMainHandItem(), item), 5, () -> {}));
        if (dialog == RouterFixture.Dialog.INSPECT && !plan.minecraft.equals("1.20.1")) {
            steps.add(new Step("mr-inspect-list", open,
                    () -> RouterFixture.Comparisons.displayed(Client.screen(mc), 1), 7, () -> {}));
            for (int i = 2; i <= 7; i++) {
                int size = i;
                steps.add(new Step("mr-inspect-row-" + i, () -> RouterFixture.Comparisons.append(Client.screen(mc), plan.minecraft, size),
                        () -> RouterFixture.Comparisons.displayed(Client.screen(mc), size), 6, () -> {}));
            }
            steps.add(new Step("mr-inspect-seven", () -> server(p -> require(
                    RouterFixture.Comparisons.saved(p.getMainHandItem(), 7), "Missing seventh comparison")),
                    () -> true, 6, () -> captureStandalone("mr-inspect-overflow", dialog.item)));
            steps.add(new Step("mr-inspect-down", () -> RouterFixture.Comparisons.last(Client.screen(mc), plan.minecraft, false),
                    () -> RouterFixture.Comparisons.displayed(Client.screen(mc), 7), 6,
                    () -> captureStandalone("mr-inspect-scroll", dialog.item)));
            steps.add(new Step("mr-inspect-end", close, () -> Client.screen(mc) == null
                    && RouterFixture.Comparisons.saved(mc.player.getMainHandItem(), 7), 6, () -> {}));
        }
    }

    private String routerReplyLabel(RouterFixture.Dialog dialog, String label) {
        if (dialog.displayed(Client.screen(mc))) return label;
        staleRegex.add(label);
        System.err.println("Stale Regex Filter after server reply. This reference will fail at mr-filter-sync.");
        return label + "-stale";
    }

    private void nestedFilter(String id) {
        steps.add(new Step("mr-nested-source", () -> {
            var slot = playerSource(10);
            require(slot.getItem().is(Client.item(RouterFixture.MOD_FILTER)), "Wrong filter source");
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 5, () -> {}));
        steps.add(new Step("mr-nested-take", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(RouterFixture.MOD_FILTER)), 5, () -> {}));
        steps.add(new Step("mr-nested-copy", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> RouterFixture.nested(mc.player.containerMenu, Client.item(RouterFixture.MOD_FILTER))
                        && mc.player.containerMenu.getCarried().is(Client.item(RouterFixture.MOD_FILTER)), 5, () -> {}));
        steps.add(new Step("mr-nested-put", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && playerSource(10).getItem().is(Client.item(RouterFixture.MOD_FILTER)), 5, () -> {}));
        for (boolean adding : new boolean[]{true, false}) {
            String open = adding ? "mr-nested" : "mr-nested-reopen";
            String label = adding ? "mr-nested-added" : "mr-nested-removed";
            var filter = Client.item(RouterFixture.MOD_FILTER);
            steps.add(new Step(open + "-hover", () -> {
                var slot = mc.player.containerMenu.getSlot(0);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> true, 5, () -> {}));
            steps.add(new Step(open, () -> {
                var slot = mc.player.containerMenu.getSlot(0);
                Client.click(containerScreen(), slot.x + 8, slot.y + 8, 2);
            }, () -> mc.player.containerMenu != mc.player.inventoryMenu && RouterFixture.MOD_FILTER.equals(
                    String.valueOf(BuiltInRegistries.MENU.getKey(mc.player.containerMenu.getType())))
                    && RouterFixture.displayed(containerScreen(), !adding), 8, () -> capture(open, id)));
            if (adding) routerModSample("mr-nested-mod", 13);
            steps.add(new Step(label, () -> Client.click(containerScreen(), adding ? 162 : 16, adding ? 27 : 52),
                    () -> RouterFixture.displayed(containerScreen(), adding), 8, () -> capture(label, id)));
            machinePage(adding ? "mr-parent" : "mr-parent-cleared", id, -4, 8, RouterFixture.BASIC);
            steps.add(new Step(label + "-check", () -> server(p -> require(
                    RouterFixture.nestedSaved(p.containerMenu, p, filter, adding), "Wrong source or list after " + label)),
                    () -> RouterFixture.nestedSaved(mc.player.containerMenu, mc.player, filter, adding), 5, () -> {}));
        }
    }

    private void chemicalModule(String id, RouterFixture.Chemical control) {
        String[] selected = new String[1];
        steps.add(new Step(control.step(), () -> {
            selected[0] = control.read(mc.player.getMainHandItem());
            Client.click(containerScreen(), control.x(), control.y());
        }, () -> mc.player.getMainHandItem().is(Client.item(id))
                && !selected[0].equals(control.read(mc.player.getMainHandItem())), 8, () -> {
            selected[0] = control.read(mc.player.getMainHandItem());
            capture(control.step(), id);
        }));
        steps.add(new Step(control.step() + "-state", () -> server(p -> require(
                p.getMainHandItem().is(Client.item(id)) && selected[0].equals(control.read(p.getMainHandItem())),
                "Chemical module setting did not reach server")), () -> true, 6, () -> {}));
    }

    private void routerModSample(String label, int source) {
        steps.add(new Step(label + "-take", () -> Client.click(containerScreen(), playerSource(source)),
                () -> mc.player.containerMenu.getCarried().getCount() == 5, 5, () -> {}));
        steps.add(new Step(label + "-select", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> RouterFixture.copied(mc.player.containerMenu, mc.player.containerMenu.getCarried()), 7, () -> {}));
        steps.add(new Step(label + "-put", () -> Client.click(containerScreen(), playerSource(source)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(source).getItem().getCount() == 5, 6, () -> {}));
    }

    private void routerTagFilter(String id) {
        var sword = Client.item(RouterFixture.SWORD);
        var choice = new RouterFixture.TagChoice[1];
        steps.add(new Step("mr-tag-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(sword), 5, () -> {}));
        steps.add(new Step("mr-tag-sample", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getSlot(0).getItem().is(sword)
                        && mc.player.containerMenu.getCarried().is(sword), 7, () -> {}));
        steps.add(new Step("mr-tag-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(9).getItem().is(sword), 6, () -> {}));
        steps.add(new Step("mr-tag-options", () -> Client.click(containerScreen(), 225, 27),
                () -> RouterFixture.TagChoice.showing(containerScreen()), 12, () -> {
                    choice[0] = RouterFixture.TagChoice.last(containerScreen());
                    capture("mr-tag-options", id);
                }));
        steps.add(new Step("mr-tag-choose", () -> Client.click(containerScreen(), 20, choice[0].lastY() + 4),
                () -> choice[0].selected(containerScreen()), 6, () -> {}));
        steps.add(new Step("mr-tag-added", () -> Client.click(containerScreen(), 242, 27),
                () -> choice[0].saved(mc.player.getMainHandItem()), 10, () -> capture("mr-tag-added", id)));
        steps.add(new Step("mr-tag-server", () -> server(p -> require(choice[0].saved(p.getMainHandItem())
                && p.getInventory().countItem(sword) == 1 && p.containerMenu.getCarried().isEmpty(),
                "Lost selected tag or sword")), () -> true, 6, () -> {}));
    }

    private void routerModFilter(String id) {
        routerModSample("mr-mod", 9);
        for (boolean add : new boolean[]{true, false}) {
            String label = add ? "mr-mod-added" : "mr-mod-removed";
            steps.add(new Step(label, () -> Client.click(containerScreen(), add ? 162 : 16, add ? 27 : 52),
                    () -> RouterFixture.displayed(containerScreen(), add) && RouterFixture.saved(mc.player.getMainHandItem(), add),
                    8, () -> capture(label, id)));
            steps.add(new Step(label + "-state", () -> server(p -> require(RouterFixture.saved(p.getMainHandItem(), add)
                    && p.getInventory().countItem(Items.DIAMOND) == 5, "Wrong filter list or counts")), () -> true, 6, () -> {}));
        }
    }

    private void routerFilter(String id) {
        steps.add(new Step("mr-help-on", () -> Client.click(containerScreen(), 183, 8),
                () -> RouterFixture.help(containerScreen()), 6, () -> {}));
        steps.add(new Step("mr-help", () -> Client.hover(mc, containerScreen(), 16, 26),
                () -> RouterFixture.help(containerScreen()), 7, () -> capture("mr-help", id)));
        steps.add(new Step("mr-help-off", () -> Client.click(containerScreen(), 183, 8),
                () -> !RouterFixture.help(containerScreen()), 6, () -> {}));
        ItemStack[] before = new ItemStack[1];
        steps.add(new Step("mr-toggle", () -> {
            before[0] = mc.player.getMainHandItem().copy();
            Client.click(containerScreen(), 15, 83);
        }, () -> !ItemStack.matches(before[0], mc.player.getMainHandItem()), 9, () -> capture("mr-toggle", id)));
        steps.add(new Step("mr-ghost-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 5, 5, () -> {}));
        steps.add(new Step("mr-ghost", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> RouterFixture.copied(mc.player.containerMenu, mc.player.containerMenu.getCarried()),
                8, () -> capture("mr-ghost", id)));
        steps.add(new Step("mr-check", () -> server(p -> require(
                RouterFixture.copied(p.containerMenu, p.containerMenu.getCarried())
                        && !ItemStack.matches(before[0], p.getMainHandItem()), "Filter or settings did not reach server")),
                () -> true, 6, () -> {}));
        steps.add(new Step("mr-put", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(9).getItem().getCount() == 5, 5, () -> {}));
        steps.add(new Step("mr-clear", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> !mc.player.containerMenu.getSlot(0).hasItem() && mc.player.containerMenu.getCarried().isEmpty(),
                6, () -> {}));
    }

    private void bumbleMachine(String name, String id) {
        boolean flower = name.equals("bz-flower");
        int slot = flower ? 1 : 0;
        int amount = flower ? 1 : 8;
        steps.add(new Step(name + "-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == amount, 5, () -> {}));
        steps.add(new Step(name + "-load", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(slot)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && mc.player.containerMenu.getSlot(slot).getItem().getCount() == amount, 8, () -> {
                    if (!flower) capture("bz-cocoon-loaded", id);
                }));
        if (flower) {
            int[] before = new int[1];
            steps.add(new Step("bz-flower-tier", () -> {
                before[0] = BumblezoneFixture.tier(mc.player.containerMenu);
                Client.click(containerScreen(), 54, 21);
            }, () -> BumblezoneFixture.tier(mc.player.containerMenu) > before[0], 12, () -> capture("bz-flower-tier", id)));
            steps.add(new Step("bz-flower-search", () -> {
                Client.click(containerScreen(), 95, 44);
                CreativeInput.type(containerScreen(), "aqua", CreativeInput.classic(plan.minecraft));
            }, () -> BumblezoneFixture.catalog().filtered(), 5, () -> capture("bz-flower-search", id)));
            steps.add(new Step("bz-flower-clear", () -> Client.click(containerScreen(), 95, 44, 1),
                    () -> BumblezoneFixture.catalog().query().isEmpty() && BumblezoneFixture.catalog().rows().size() > 3,
                    5, () -> {}));
            for (int step = 1; step <= 4; step++) {
                int order = step % 4;
                steps.add(new Step("bz-flower-sort-" + step, () -> Client.click(containerScreen(), 166, 44),
                        () -> BumblezoneFixture.catalog().order().ordinal() == order, 4, () -> {}));
            }
            steps.add(new Step("bz-flower-selected", () -> Client.click(containerScreen(), 95, 55),
                    () -> mc.player.containerMenu.getSlot(2).getItem().is(Items.ENCHANTED_BOOK),
                    10, () -> capture("bz-flower-selected", id)));
        } else {
            steps.add(new Step("bz-cocoon-owned", () -> server(p -> require(
                    BumblezoneFixture.stored(p.containerMenu, p, true), "Cocoon did not retain eight bottles")),
                    () -> pending.isDone(), 4, () -> {}));
        }
        steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(flower ? 2 : 0)),
                () -> mc.player.containerMenu.getCarried().getCount() == amount, 6, () -> {}));
        steps.add(new Step(name + "-put", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        steps.add(new Step(name + "-balance", () -> server(p -> require(
                flower ? BumblezoneFixture.enchanted(p.containerMenu, p) : BumblezoneFixture.stored(p.containerMenu, p, false),
                "Inventory mismatch at " + name)), () -> pending.isDone(), 5, () -> {}));
    }

    private boolean bumbleHeld(int bees) {
        var hand = mc.player.getMainHandItem();
        return hand.is(Client.item(BumblezoneFixture.CASE)) && BumblezoneFixture.count(hand) == bees;
    }

    private void bumbleOpen(String name) {
        steps.add(new Step(name + "-shift", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step(name + "-use", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && bumbleHeld(1), 12, () -> {
                    mc.options.keyShift.setDown(false);
                    capture(name, BumblezoneFixture.CASE);
                }));
    }

    private void bumbleCase() {
        int[] id = new int[1];
        steps.add(new Step("bz-spawn", () -> server(p -> id[0] =
                BumblezoneFixture.spawn(p, Client.level(p), origin, plan.minecraft, Client::item)),
                () -> pending.isDone() && mc.level.getEntity(id[0]) != null && bumbleHeld(0), 10, () -> {}));
        steps.add(new Step("bz-capture", () -> Client.interact(mc, mc.level.getEntity(id[0])),
                () -> mc.level.getEntity(id[0]) == null && bumbleHeld(1), 25, () -> {}));
        bumbleOpen("bz-case");
        for (var care : BumblezoneFixture.Care.values()) {
            String name = "bz-care-" + care.name().toLowerCase(java.util.Locale.ROOT);
            if (care == BumblezoneFixture.Care.HEAL) steps.add(new Step("bz-supply",
                    () -> server(p -> BumblezoneFixture.supply(p, Client::item)),
                    () -> pending.isDone() && mc.player.getInventory().getItem(9).getCount() == 6, 8, () -> {}));
            steps.add(new Step(name, () -> Client.click(containerScreen(), care.x, care.y),
                    () -> bumbleHeld(1), 8, () -> {}));
            steps.add(new Step(name + "-server", () -> server(p -> require(care.matches(p, Client::item),
                    "Bee state or cost mismatch at " + name)), () -> pending.isDone(), 5, () -> {
                if (care == BumblezoneFixture.Care.REPEAT) capture("bz-case-ready", BumblezoneFixture.CASE);
            }));
        }
        close("bz-case", false);
        bumbleOpen("bz-case-reopen");
        steps.add(new Step("bz-case-verify", () -> server(p -> require(BumblezoneFixture.Care.REPEAT.matches(p, Client::item),
                "Care lost on reopen")), () -> pending.isDone(), 5, () -> {}));
        // The ordinary menu only syncs its hidden case slot. The hotbar copy
        // refreshes when control returns to the player's own inventory.
        steps.add(new Step("bz-case-release", () -> Client.click(containerScreen(), 16, 51),
                () -> BumblezoneFixture.count(mc.player.containerMenu.getSlot(0).getItem()) == 0,
                10, () -> capture("bz-case-empty", BumblezoneFixture.CASE)));
        steps.add(new Step("bz-world", () -> server(p -> require(BumblezoneFixture.released(p, Client.level(p), origin),
                "Bee was not released intact")), () -> pending.isDone(), 5, () -> {}));
        close("bz-case-reopen", false);
        steps.add(new Step("bz-case-hand", () -> {}, () -> bumbleHeld(0), 5, () -> {}));
        steps.add(new Step("essence-stock", () -> server(p -> BumblezoneFixture.essence(p, Client::item)),
                () -> mc.player.getMainHandItem().is(Client.item(BumblezoneFixture.DRINK))
                        && mc.player.getOffhandItem().is(Client.item(BumblezoneFixture.CALM)), 6, () -> {}));
        steps.add(new Step("essence-drink", () -> BumblezoneFixture.drink(mc),
                () -> mc.player.getMainHandItem().isEmpty(), 0, () -> mc.options.keyUse.setDown(false)));
        steps.add(new Step("essence-hud", () -> {}, () -> Client.screen(mc) == null
                && BumblezoneFixture.active(mc.player.getOffhandItem(), plan.minecraft), 16, () -> worldFrame("essence-hud")));
        inventory("essence-inventory", 10);
        steps.add(new Step("essence-clear", BumblezoneFixture::swap,
                () -> mc.player.getOffhandItem().isEmpty() && mc.player.getMainHandItem().is(Client.item(BumblezoneFixture.CALM))
                        && !BumblezoneFixture.active(mc.player.getMainHandItem(), plan.minecraft), 12,
                () -> worldFrame("essence-clear")));
        if (BumblezoneFixture.travel(plan.minecraft, loaded.containsKey("fabricloader"))) {
            var loading = new BumblezoneFixture.Loading();
            steps.add(new Step("hive-enter", () -> server(p -> BumblezoneFixture.teleport(p, Client.level(p), true)), () -> {
                loading.observe(Client.screen(mc), type -> {
                    frames.put("hive-loading", new Frame("", type, "", 0,
                            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame("hive-loading");
                });
                return Client.screen(mc) == null && BumblezoneFixture.arrived(mc, true);
            }, 12, () -> {
                require(loading.saved(), "Missing native dimension loading frame");
                worldFrame("hive-arrival");
            }));
            steps.add(new Step("hive-leave", () -> server(p -> BumblezoneFixture.teleport(p, Client.level(p), false)),
                    () -> Client.screen(mc) == null && BumblezoneFixture.arrived(mc, false), 12, () -> {}));
            inventory("hive-inventory", 10);
        }
    }

    private void aetherCloud() {
        String screen = plan.minecraft.equals("1.20.1") ? "AccessoriesScreen" : "AetherAccessoriesScreen";
        steps.add(new Step("cloud-seed", () -> server(p -> {
            p.getInventory().setItem(9, new ItemStack(Client.item(AetherFixture.RING)));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getInventory().getItem(9).is(Client.item(AetherFixture.RING)), 6, () -> {}));
        steps.add(new Step("cloud-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
            () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> capture("cloud-inventory", "")));
        steps.add(new Step("cloud-button", () -> {
            var button = (net.minecraft.client.gui.components.AbstractWidget) containerScreen().children().stream()
                .filter(child -> child.getClass().getName().equals("com.aetherteam.aether.client.gui.component.inventory.AccessoryButton"))
                .findFirst().orElseThrow();
            Client.clickAbsolute(containerScreen(), button.getX() + 6, button.getY() + 4);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
            && view.getClass().getSimpleName().equals(screen), 10, () -> capture("cloud-open", "")));
        steps.add(new Step("cloud-take", () -> Client.click(containerScreen(), playerSource(9)),
            () -> mc.player.containerMenu.getCarried().is(Client.item(AetherFixture.RING)), 6, () -> {}));
        int[] ring = {-1};
        steps.add(new Step("cloud-equip", () -> {
            var menu = mc.player.containerMenu;
            var slot = menu.slots.stream().filter(s -> s.index > 8 && s.container != mc.player.getInventory()
                && s.mayPlace(menu.getCarried())).findFirst().orElseThrow();
            ring[0] = slot.index;
            Client.click(containerScreen(), slot);
        }, () -> mc.player.containerMenu.getSlot(ring[0]).getItem().is(Client.item(AetherFixture.RING))
            && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> capture("cloud-ring", "")));
        steps.add(new Step("cloud-server", () -> server(p -> require(
            p.containerMenu.getSlot(ring[0]).getItem().is(Client.item(AetherFixture.RING))
                && p.getInventory().getItem(9).isEmpty(), "Aether ring missing on server")), () -> true, 4, () -> {}));
        steps.add(new Step("cloud-remove", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(ring[0])),
            () -> mc.player.containerMenu.getCarried().is(Client.item(AetherFixture.RING)), 6, () -> {}));
        steps.add(new Step("cloud-store", () -> Client.click(containerScreen(), playerSource(9)),
            () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(9).getItem().is(Client.item(AetherFixture.RING)),
            5, () -> {}));
        close("cloud", false);
    }

    private void guidebook() {
        steps.add(new Step("aetherii-gloves", () -> server(p -> AetherIIControls.seedGloves(p, Client::item)),
                () -> pending.isDone() && mc.player.getInventory().getItem(9).getCount() == 1, 5, () -> {}));
        steps.add(new Step("aetherii-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> capture("aetherii-inventory", "")));
        steps.add(new Step("aetherii-guidebook",
                () -> AetherIIControls.button(Client.screen(mc), plan.minecraft, "GuidebookButton", 0),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("GuidebookEquipmentScreen")
                        && mc.player.containerMenu != mc.player.inventoryMenu, 8, () -> capture("aetherii-guidebook", "")));
        for (boolean equip : new boolean[]{true, false}) {
            var label = equip ? "aetherii-equip" : "aetherii-return";
            steps.add(new Step(label + "-take", () -> Client.click(containerScreen(),
                    equip ? playerSource(9) : AetherIIControls.gloves(mc.player.containerMenu)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 1, 5, () -> {}));
            steps.add(new Step(label, () -> Client.click(containerScreen(),
                    equip ? AetherIIControls.gloves(mc.player.containerMenu) : playerSource(9)),
                    () -> AetherIIControls.equipped(mc.player, equip), 6, () -> capture(label, "")));
            steps.add(new Step(label + "-server", () -> server(p -> require(AetherIIControls.equipped(p, equip),
                    "Incorrect server handwear after " + label)), () -> pending.isDone(), 3, () -> {}));
            if (equip) for (boolean discover : new boolean[]{true, false}) {
                String tab = discover ? "aetherii-discovery" : "aetherii-equipment";
                String target = discover ? "GuidebookDiscoveryScreen" : "GuidebookEquipmentScreen";
                steps.add(new Step(tab, () -> AetherIIControls.button(Client.screen(mc), plan.minecraft,
                        "GuidebookTab", discover ? 1 : 0), () -> Client.screen(mc) != null
                        && target.equals(Client.screen(mc).getClass().getSimpleName())
                        && AetherIIControls.equipped(mc.player, true), 8, () -> captureMenuDialog(tab, "")));
            }
        }
        close("aetherii-guidebook", false);
        // Escape stores the current tab in Aether II. Its own Inventory button is
        // the way back to vanilla, including after a resource reload.
        steps.add(new Step("aetherii-resumed", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getClass().getSimpleName().equals("GuidebookEquipmentScreen")
                        && view.getMenu() == mc.player.containerMenu && mc.player.containerMenu != mc.player.inventoryMenu
                        && AetherIIControls.equipped(mc.player, false), 8, () -> capture("aetherii-resumed", "")));
        steps.add(new Step("aetherii-back", () -> AetherIIControls.button(Client.screen(mc), plan.minecraft,
                "GuidebookButton", 0), () -> Client.screen(mc) instanceof InventoryScreen
                && mc.player.containerMenu == mc.player.inventoryMenu, 8, () -> capture("aetherii-back", "")));
        close("aetherii-back", false);
    }

    private void arkeniumForge(String id) {
        steps.add(new Step("aetherii-forge-stock", () -> server(p -> AetherIIControls.seedForge(p, p.containerMenu, Client::item)),
                () -> pending.isDone() && AetherIIControls.ready(mc.player.containerMenu), 10, () -> {}));
        steps.add(new Step("aetherii-forge-tier", () -> Client.click(containerScreen(), 129, 120),
                () -> AetherIIControls.tierThree(containerScreen()), 6, () -> capture("aetherii-forge-tier", id)));
        steps.add(new Step("aetherii-forge-upgrade", () -> Client.click(containerScreen(), 140, 73),
                () -> AetherIIControls.upgraded(mc.player.containerMenu), 10, () -> capture("aetherii-forge-upgrade", id)));
        steps.add(new Step("aetherii-forge-upgraded", () -> server(p -> require(AetherIIControls.acceptsCharm(p, p.containerMenu),
                "Server did not spend Forge materials and open the weapon socket")), () -> pending.isDone(), 3, () -> {}));
        steps.add(new Step("aetherii-forge-pick", () -> Client.click(containerScreen(), playerSource(AetherIIControls.CHARM_SLOT)),
                () -> mc.player.containerMenu.getCarried().getCount() == 1, 5, () -> {}));
        steps.add(new Step("aetherii-forge-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(3)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(3).hasItem(), 6, () -> {}));
        steps.add(new Step("aetherii-forge-lock", () -> Client.click(containerScreen(), 140, 73),
                () -> AetherIIControls.locked(mc.player, mc.player.containerMenu), 8, () -> capture("aetherii-forge-lock", id)));
        steps.add(new Step("aetherii-forge-locked", () -> server(p -> require(AetherIIControls.locked(p, p.containerMenu),
                "The server did not lock the charm")), () -> pending.isDone(), 3, () -> {}));
        steps.add(new Step("aetherii-forge-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().getCount() == 1, 5, () -> {}));
        steps.add(new Step("aetherii-forge-store", () -> Client.click(containerScreen(), playerSource(AetherIIControls.CHARM_SLOT)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        steps.add(new Step("aetherii-forge-collected", () -> server(p -> require(AetherIIControls.collected(p, p.containerMenu),
                "The upgraded sword or embedded charm was lost or duplicated")), () -> pending.isDone(), 3, () -> {}));
    }

    private void aetherCycle(String name, String id, AetherFixture.Cycle cycle) {
        java.util.function.Supplier<Object> book = () -> HostRecipeBook.book(containerScreen());
        Runnable toggle = () -> Client.click(containerScreen(), cycle.buttonX + 10, cycle.buttonY + 9);
        steps.add(new Step(name + "-grant", () -> server(p -> {
            var integrated = mc.getSingleplayerServer();
            integrated.getCommands().performPrefixedCommand(
                integrated.createCommandSourceStack().withSuppressedOutput(), cycle.grant());
        }), () -> pending.isDone(), 8, () -> {}));
        steps.add(new Step(name + "-recipes", toggle,
                () -> HostRecipeBook.open(book.get()) && cycle.recipeButton(book.get()) != null,
                6, () -> capture(name + "-recipes", id)));
        steps.add(new Step(name + "-placed", () -> {
            var button = cycle.recipeButton(book.get());
            Client.clickAbsolute(containerScreen(), button.getX() + 10, button.getY() + 10);
        }, () -> cycle.loaded(mc.player.containerMenu), 6, () -> capture(name + "-placed", id)));
        steps.add(new Step(name + "-recipe-server", () -> server(p -> require(cycle.placed(p, p.containerMenu),
                "Unexpected Aether recipe placement at " + id)), () -> pending.isDone(), 4, () -> {}));
        steps.add(new Step(name + "-hide-book", toggle, () -> !HostRecipeBook.open(book.get()), 4, () -> {}));
        steps.add(new Step(name + "-unload", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().getCount() == 1, 4, () -> {}));
        steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 4, () -> {}));
        steps.add(new Step(name + "-ingredient", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 1, 4, () -> {}));
        steps.add(new Step(name + "-load", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && cycle.loaded(mc.player.containerMenu), 4, () -> {}));
        steps.add(new Step(name + "-fuel", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().getCount() == cycle.fuelCount(), 4, () -> {}));
        steps.add(new Step(name + "-burning", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && cycle.progress(mc.player.containerMenu, 1),
                4, () -> capture(name + "-burning", id)));
        steps.add(new Step(name + "-advanced", () -> {}, () -> cycle.progress(mc.player.containerMenu, 2),
                4, () -> capture(name + "-advanced", id)));
        steps.add(new Step(name + "-finished", () -> {}, () -> cycle.finished(mc.player.containerMenu),
                4, () -> capture(name + "-finished", id)));
        if (cycle != AetherFixture.Cycle.INCUBATOR) {
            steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(cycle.resultSlot)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 1, 4, () -> {}));
            steps.add(new Step(name + "-store", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 4, () -> {}));
        }
        steps.add(new Step(name + "-cycle-server", () -> server(p -> require(cycle.collected(p, p.containerMenu, origin),
                "Aether recipe did not consume the expected ingredients or deliver its result at " + id)),
                () -> true, 4, () -> {}));
    }

    private void readLore() {
        steps.add(new Step("aether-lore-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(AetherFixture.SAMPLE)), 5, () -> {}));
        steps.add(new Step("aether-lore-loaded", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getSlot(0).getItem().is(Client.item(AetherFixture.SAMPLE))
                        && mc.player.containerMenu.getCarried().isEmpty() && AetherFixture.page(containerScreen()) == 0,
                9, () -> capture("aether-lore-loaded", AetherFixture.BOOK)));
        for (boolean next : new boolean[]{true, false}) {
            String label = next ? "aether-lore-next" : "aether-lore-back";
            steps.add(new Step(label, () -> Client.click(containerScreen(), next ? 231 : 24, 179),
                    () -> AetherFixture.page(containerScreen()) == (next ? 1 : 0),
                    8, () -> capture(label, AetherFixture.BOOK)));
        }
        steps.add(new Step("aether-lore-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(AetherFixture.SAMPLE)), 5, () -> {}));
        steps.add(new Step("aether-lore-store", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(9).getItem().is(Client.item(AetherFixture.SAMPLE)), 5, () -> {}));
    }

    // ATM10 hides the external sort button. Forge predates quick stack.
    private int printerPaper(String id) {
        boolean sort = !plan.scenario.equals("ccnext");
        steps.add(new Step("cc-printer-extra-paper", () -> server(p -> {
            if (sort) p.containerMenu.getSlot(6).set(new ItemStack(Items.PAPER, 3));
            p.getInventory().setItem(10, new ItemStack(Items.PAPER, 2));
            p.containerMenu.broadcastChanges();
        }), () -> (!sort || mc.player.containerMenu.getSlot(6).getItem().getCount() == 3)
                && mc.player.getInventory().countItem(Items.PAPER) == 2, 6, () -> {}));
        if (sort) {
            steps.add(new Step("cc-printer-sort", () -> refoxedControl("InvTweaksButtonSort", false),
                    () -> sortedPaper(mc.player, 4, 2), 6, () -> {}));
            steps.add(new Step("cc-printer-sorted", () -> server(p -> require(sortedPaper(p, 4, 2),
                    "Printer sort did not preserve paper and ink")), () -> true, 5,
                    () -> capture("cc-printer-sorted", id)));
        }
        if (plan.minecraft.equals("1.20.1")) return 4;
        int total = sort ? 6 : 3;
        steps.add(new Step("cc-printer-stack", () -> refoxedControl("InvTweaksButtonQuickStack", true),
                () -> sortedPaper(mc.player, total, 0), 6, () -> {}));
        steps.add(new Step("cc-printer-stacked", () -> server(p -> require(sortedPaper(p, total, 0),
                "Printer quick stack did not preserve paper and ink")), () -> true, 5,
                () -> capture("cc-printer-stacked", id)));
        return total;
    }

    private static boolean sortedPaper(net.minecraft.world.entity.player.Player owner, int paper, int held) {
        var menu = owner.containerMenu;
        return menu.slots.size() == 49 && menu.getCarried().isEmpty()
            && menu.getSlot(0).getItem().is(Client.item("minecraft:black_dye")) && menu.getSlot(0).getItem().getCount() == 1
            && menu.getSlot(1).getItem().is(Items.PAPER) && menu.getSlot(1).getItem().getCount() == paper
            && java.util.stream.IntStream.range(2, 13).noneMatch(i -> menu.getSlot(i).hasItem())
            && owner.getInventory().countItem(Items.PAPER) == held;
    }

    private void refoxedControl(String type, boolean playerSide) {
        var buttons = containerScreen().children().stream()
            .filter(child -> child.getClass().getName().equals("invtweaks.gui." + type))
            .map(child -> (net.minecraft.client.gui.components.AbstractWidget) child)
            .filter(button -> button.visible && button.active)
            .sorted(java.util.Comparator.comparingInt(button -> button.getY())).toList();
        // Forge ReFoxed 1.2.2 tests slot.container instanceof Inventory. Iron
        // Furnaces wraps all 36 player cells in SlotItemHandler, so its only
        // native button sorts the external side even though it sits by that row.
        boolean wrapped = plan.minecraft.equals("1.20.1") && plan.scenario.equals("furnaces");
        if (wrapped) require(!playerSide && containerScreen().getMenu().slots.stream()
            .noneMatch(s -> s.container instanceof net.minecraft.world.entity.player.Inventory),
            "Expected Forge furnace slots to use the native inventory wrapper");
        int expected = wrapped ? 1 : 2;
        require(buttons.size() == expected, "Expected " + expected + " " + type + " buttons, got " + buttons.size());
        var button = buttons.get(playerSide ? 1 : 0);
        Client.clickAbsolute(containerScreen(), button.getX() + 7, button.getY() + 8);
    }

    private static boolean factoryBalance(net.minecraft.world.entity.player.Player owner, int count, int stacks) {
        var menu = owner.containerMenu;
        return menu.slots.size() == 55 && menu.getCarried().isEmpty()
            && menu.getSlot(5).getItem().is(Client.item("ironfurnaces:augment_factory"))
            && menu.slots.subList(7, 13).stream().allMatch(Slot::isActive)
            && menu.slots.subList(7, 13).stream().filter(Slot::hasItem).count() == stacks
            && menu.slots.subList(7, 13).stream().map(Slot::getItem).filter(s -> s.is(Items.RAW_IRON))
                .mapToInt(ItemStack::getCount).sum() == count
            && menu.slots.subList(13, 19).stream().noneMatch(Slot::hasItem)
            && owner.getInventory().countItem(Items.RAW_IRON) == 5 - count;
    }

    private void ironFactory(String id) {
        // Forge predates quick stack. Exercise its external sort on two ore stacks.
        boolean sort = plan.minecraft.equals("1.20.1");
        int initial = sort ? 5 : 3;
        int stacks = sort ? 2 : 1;
        String result = sort ? "if-factory-sorted" : "if-factory-stacked";
        steps.add(new Step("if-factory-install", () -> server(p -> {
            // The tile's first tick after a blue augment change ejects the previous
            // inputs. Let both sides complete that transition before supplying ore.
            p.containerMenu.getSlot(5).set(new ItemStack(Client.item("ironfurnaces:augment_factory")));
            p.containerMenu.broadcastFullState();
        }), () -> mc.player.containerMenu.slots.subList(7, 13).stream().allMatch(Slot::isActive), 10, () -> {}));
        steps.add(new Step("if-factory-supply", () -> server(p -> {
            require(p.containerMenu.slots.subList(7, 13).stream().allMatch(Slot::isActive), "Inactive factory inputs");
            p.containerMenu.getSlot(9).set(new ItemStack(Items.RAW_IRON, 3));
            if (sort) p.containerMenu.getSlot(10).set(new ItemStack(Items.RAW_IRON, 2));
            else p.getInventory().setItem(9, new ItemStack(Items.RAW_IRON, 2));
            p.containerMenu.broadcastFullState();
        }), () -> factoryBalance(mc.player, initial, stacks), 10, () -> {}));
        close("if-netherite", true);
        steps.add(new Step("if-factory-open", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                HostedInput.hit(mc, origin)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                && factoryBalance(mc.player, initial, stacks), 10, () -> capture("if-factory", id)));
        steps.add(new Step("if-factory-action", () -> refoxedControl(sort ? "InvTweaksButtonSort" : "InvTweaksButtonQuickStack", !sort),
            () -> factoryBalance(mc.player, 5, 1), 7, () -> {}));
        steps.add(new Step(result, () -> server(p -> require(factoryBalance(p, 5, 1),
            "Factory action did not preserve the augment and inputs")), () -> true, 5, () -> capture(result, id)));
        close("if-factory", false);
    }

    private void computerMedia(ComputerMedia source) {
        // The reference plan is assembled before deferred mod items register.
        String name = source.label;
        steps.add(new Step(name + "-supply", () -> server(p ->
                source.supply(p, Client.level(p), origin, Client.item(source.id), plan.minecraft)),
                () -> source.supplied(mc, origin, Client.item(source.id)), 7, () -> source.face(mc, origin)));
        boolean sneak = source.sneakInsert(plan.minecraft);
        if (sneak) steps.add(new Step(name + "-sneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        if (source.lectern()) steps.add(new Step(name + "-insert", () -> source.interact(mc, origin),
                () -> source.inserted(mc, origin), 8, () -> {}));
        if (sneak) steps.add(new Step(name + "-release", () -> mc.options.keyShift.setDown(false),
                () -> !mc.player.isShiftKeyDown(), 6, () -> source.face(mc, origin)));
        steps.add(new Step(name + "-use", () -> source.interact(mc, origin),
                () -> true, 6, () -> server(p -> require(p.containerMenu != p.inventoryMenu,
                        name + " lost server menu, main " + p.getMainHandItem() + ", off " + p.getOffhandItem()))));
        steps.add(new Step(name + "-open", () -> {},
                () -> source.opened(mc, Client.screen(mc)), 12, () -> {
                    // The typing-only views have a real menu without an AbstractContainerScreen.
                    var menu = mc.player.containerMenu;
                    frames.put(name, new Frame(source.id, Client.screen(mc).getClass().getName(),
                            BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame(name);
                }));
        steps.add(new Step(name + "-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 6,
                () -> server(p -> require(p.containerMenu == p.inventoryMenu, "Server did not close " + name))));
    }

    private void glasses(String id) {
        steps.add(new Step("ap-shell", () -> {}, () -> AutomationFixture.echoed(mc.player, ">"), 7, () -> {}));
        steps.add(new Step("ap-type", () -> CreativeInput.type(containerScreen(), "siuglasses", true),
                () -> AutomationFixture.echoed(mc.player, "siuglasses"), 6, () -> {}));
        for (var part : AutomationFixture.Glasses.values()) {
            String page = "ap-" + part.name();
            var item = Client.item(part.item);
            steps.add(new Step(page, () -> part.select(containerScreen()), () -> part.visible(mc.player.containerMenu),
                    6, () -> capture(page, id)));
            steps.add(new Step(part.label + "-pick", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(part.from)),
                    () -> mc.player.containerMenu.getCarried().is(item), 6, () -> {}));
            steps.add(new Step(part.label, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(part.to)),
                    () -> mc.player.containerMenu.getSlot(part.to).getItem().is(item)
                            && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> capture(part.label, id)));
            steps.add(new Step(part.label + "-verify", () -> server(p -> require(
                    p.containerMenu.getSlot(part.to).getItem().is(item) && p.getInventory().getItem(part.from).isEmpty()
                            && p.containerMenu.getCarried().isEmpty(), "Unconfirmed " + part.label)), () -> true, 5, () -> {}));
        }
        close("ap-glasses-save", false);
        steps.add(new Step("ap-glasses-sneak-again", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 7, () -> {}));
        steps.add(new Step("ap-glasses-reopen", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && AutomationFixture.Glasses.retained(mc.player, Client::item), 8, () -> {
            mc.options.keyShift.setDown(false);
            capture("ap-glasses-reopen", id);
        }));
        steps.add(new Step("ap-glasses-saved", () -> server(p -> require(AutomationFixture.Glasses.retained(p, Client::item),
                "Missing glasses upgrades after reopening")), () -> true, 5, () -> {}));
    }

    private void peripheralKeyboard() {
        String computer = "computercraft:computer_normal";
        Runnable use = () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin));
        steps.add(new Step("ap-computer-place", () -> server(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            place(p, computer);
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().isEmpty() && mc.level.getBlockState(origin).is(Client.block(computer)), 8, () -> {}));
        steps.add(new Step("ap-computer-open", use, () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                && AutomationFixture.echoed(mc.player, ">"), 8, () -> {}));
        steps.add(new Step("ap-computer-type", () -> CreativeInput.type(containerScreen(), "siuqa42", true),
                () -> AutomationFixture.echoed(mc.player, "siuqa42"), 6, () -> capture("ap-computer", computer)));
        close("ap-computer", false);
        var keyboard = Client.item(AutomationFixture.KEYBOARD);
        steps.add(new Step("ap-keyboard-equip", () -> server(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(keyboard));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(keyboard), 8, () -> {}));
        steps.add(new Step("ap-sneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step("ap-bind", use, () -> Client.screen(mc) == null, 7, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step("ap-release", () -> {}, () -> !mc.player.isShiftKeyDown(), 5, () -> {}));
        steps.add(new Step("ap-keyboard-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("KeyboardScreen")
                        && mc.player.containerMenu != mc.player.inventoryMenu, 8, () -> {}));
        steps.add(new Step("ap-keyboard-type", () -> CreativeInput.type(Client.screen(mc), "keys", true), () -> true, 8, () -> {
            // KeyboardScreen implements MenuAccess directly, outside the container-screen hierarchy.
            var menu = mc.player.containerMenu;
            frames.put("ap-keyboard", new Frame(AutomationFixture.KEYBOARD, Client.screen(mc).getClass().getName(),
                    BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
            saveFrame("ap-keyboard");
        }));
        close("ap-keyboard", false, () -> CreativeInput.tap(Client.screen(mc), 256, true));
        steps.add(new Step("ap-review", use, () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                && AutomationFixture.echoed(mc.player, "siuqa42keys"), 8, () -> capture("ap-echo", computer)));
        close("ap-echo", false);
    }

    private void cardReader(String id) {
        var card = Client.item(AutomationFixture.CARD);
        for (int slot : new int[]{0, 1}) {
            String label = slot == 0 ? "ap-insert" : "ap-bound";
            steps.add(new Step(label + "-pick", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(slot)),
                    () -> mc.player.containerMenu.getCarried().is(card), 6, () -> {}));
            steps.add(new Step(label, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(36)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(36).getItem().is(card)
                            && AutomationFixture.owner(mc.level, origin, plan.minecraft, slot == 0 ? null : mc.player.getUUID()),
                    14, () -> capture(label, id)));
            steps.add(new Step(label + "-verify", () -> server(p -> require(
                    AutomationFixture.owner(Client.level(p), origin, plan.minecraft, slot == 0 ? null : p.getUUID())
                            && p.containerMenu.getSlot(36).getItem().is(card) && p.getInventory().getItem(9 + slot).isEmpty(),
                    "Wrong manager owner or card at " + label)), () -> true, 5, () -> {}));
            steps.add(new Step(label + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(36)),
                    () -> mc.player.containerMenu.getCarried().is(card), 6, () -> {}));
            steps.add(new Step(label + "-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(slot)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && !mc.player.containerMenu.getSlot(36).hasItem()
                            && AutomationFixture.owner(mc.level, origin, plan.minecraft, null), 7, () -> {
                if (slot == 1) capture("ap-cleared", id);
            }));
        }
        steps.add(new Step("ap-cleared-server", () -> server(p -> require(
                AutomationFixture.owner(Client.level(p), origin, plan.minecraft, null)
                        && p.getInventory().getItem(9).is(card) && p.getInventory().getItem(10).is(card)
                        && !p.containerMenu.getSlot(36).hasItem(), "Manager retained a card or owner")), () -> true, 5, () -> {}));
        for (boolean bound : new boolean[]{false, true}) {
            for (boolean insert : new boolean[]{true, false}) {
                String label = (bound ? "ap-bound-shift" : "ap-shift") + (insert ? "-in" : "-out");
                steps.add(new Step(label, () -> {
                    var owner = containerScreen();
                    var slot = owner.getMenu().getSlot(insert ? (bound ? 3 : 0) : 36);
                    HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                            (int) screenField(owner, "topPos") + slot.y + 8);
                }, () -> mc.player.containerMenu.getCarried().isEmpty()
                        && AutomationFixture.transferredCard(mc.player, mc.player.containerMenu, mc.level,
                                origin, plan.minecraft, card, bound, insert), 8, () -> {}));
                steps.add(new Step(label + "-verify", () -> server(p -> require(AutomationFixture.transferredCard(
                        p, p.containerMenu, Client.level(p), origin, plan.minecraft, card, bound, insert),
                        "Manager transfer changed ownership or card count at " + label)), () -> true, 5, () -> {}));
            }
        }
    }

    private void chiselScale(int scale) {
        steps.add(new Step("chisel-scale-" + scale, () -> {
            mc.options.guiScale().set(scale);
            Client.resize(mc);
        }, () -> mc.getWindow().getGuiScale() == scale && Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && view.getMenu() == mc.player.containerMenu, 8, () ->
                require(mc.player.containerMenu.getSlot(0).getItem().getCount() == 13, "Lost chisel contents on resize")));
    }

    private void chiselKey(String id, boolean belt) {
        String name = belt ? "chisel-belt" : "chisel-inventory";
        var tool = Client.item(id);
        var bricks = Client.item("minecraft:stone_bricks");
        steps.add(new Step(name + "-move", () -> server(p -> RechiseledFixture.move(p, belt)),
                () -> Client.screen(mc) == null && RechiseledFixture.ready(mc.player, belt, tool, bricks), 8, () -> {}));
        steps.add(new Step(name, RechiseledFixture::open,
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && RechiseledFixture.Selection.RETURN.matches(mc.player.containerMenu, mc.player, bricks, bricks),
                10, () -> {
            require(RechiseledFixture.source(mc.player.containerMenu, belt), "Wrong chisel key source");
            capture(name, id);
        }));
        steps.add(new Step(name + "-server", () -> server(p -> require(RechiseledFixture.source(p.containerMenu, belt)
                && RechiseledFixture.Selection.RETURN.matches(p.containerMenu, p, bricks, bricks),
                "Wrong chisel source or contents on the server")), () -> true, 5, () -> {}));
        close(name, false);
        steps.add(new Step(name + "-restore", () -> server(p -> RechiseledFixture.restore(p, belt, tool, bricks)),
                () -> mc.player.getMainHandItem().is(tool) && mc.player.getInventory().getItem(12).isEmpty()
                        && (!belt || RechiseledFixture.equipped(mc.player).isEmpty()),
                7, () -> require(RechiseledFixture.Selection.RETURN.saved(mc.player, bricks), "Missing chisel input")));
    }

    private void selectChiselResult(net.minecraft.world.item.Item target) {
        var view = containerScreen();
        int index = RechiseledFixture.gridIndex(view, target, delta -> HostedInput.scroll(view, plan.minecraft,
                (int) screenField(view, "leftPos") + 70, (int) screenField(view, "topPos") + 80, delta));
        Client.click(view, 20 + 20 * (index % 6), 46 + 22 * (index / 6));
    }

    private void heldChisel(String name, String id) {
        boolean chipped = name.equals("pack-chipped");
        boolean expanded = loaded.containsKey("rechiseled_chipped");
        boolean classic = CreativeInput.classic(plan.minecraft);
        var filter = chipped ? RechiseledFixture.CHIPPED_QUERY : RechiseledFixture.QUERY;
        var outputItem = Client.item(chipped ? RechiseledFixture.CHIPPED_ITEM : "minecraft:stone_bricks");
        steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> mc.player.containerMenu.getCarried().getCount() == 13, 6, () -> {}));
        steps.add(new Step(name + "-loaded", () -> Client.click(containerScreen(), 194, 121),
                () -> mc.player.containerMenu.getSlot(0).getItem().getCount() == 13
                        && mc.player.containerMenu.getCarried().isEmpty(), 10, () -> capture(name + "-loaded", id)));
        steps.add(new Step(name + "-search", () -> {
            Client.click(containerScreen(), 38, 25);
            CreativeInput.type(containerScreen(), filter, classic);
        }, () -> filter.equals(RechiseledFixture.search()), 8, () -> capture(name + "-search", id)));
        var clear = new Step(name + "-clear", () -> {
            Client.click(containerScreen(), 38, 25);
            RechiseledFixture.clear(containerScreen(), filter, classic);
        }, () -> RechiseledFixture.search().isEmpty(), 5, () -> capture(name + "-clear", id));
        if (!chipped) steps.add(clear);
        String selected = name + (chipped ? "-selected" : "-bricks");
        steps.add(new Step(selected, () -> {
            if (expanded) selectChiselResult(outputItem);
            else Client.click(containerScreen(), 40, 46);
        }, () -> mc.player.containerMenu.getSlot(0).getItem().is(outputItem),
                8, () -> capture(selected, id)));
        steps.add(new Step(name + "-all", () -> Client.click(containerScreen(), 167, 121),
                () -> mc.player.getInventory().getItem(10).is(outputItem),
                8, () -> capture(name + "-all", id)));
        steps.add(new Step(name + "-server", () -> server(p -> require(
                RechiseledFixture.converted(p.containerMenu, p, outputItem), "Wrong chisel conversion for " + name)),
                () -> pending.isDone(), 4, () -> {}));
        if (chipped) {
            steps.add(clear);
            return;
        }
        chiselScale(3);
        var bricks = Client.item("minecraft:stone_bricks");
        for (var choice : RechiseledFixture.Selection.values()) {
            var expected = Client.item(choice.item);
            steps.add(new Step(choice.label, () -> {
                        if (expanded && choice.gridChoice()) selectChiselResult(expected);
                        else Client.click(containerScreen(), choice.x, choice.y);
                    },
                    () -> choice.matches(mc.player.containerMenu, mc.player, expected, bricks),
                    7, () -> capture(choice.label, id)));
            steps.add(new Step(choice.label + "-saved", () -> server(p -> require(
                    choice.matches(p.containerMenu, p, expected, bricks) && choice.saved(p, expected),
                    "Wrong chisel contents after " + choice.label)), () -> true, 5, () -> {}));
        }
        chiselScale(2);
    }

    private void heldItem(String name, String id) {
        var laserPages = LaserPages.forLabel(name);
        boolean compact = name.equals(RebornFixture.COMPACT);
        if (id.startsWith("computercraft:")) {
            for (var source : ComputerMedia.values()) {
                if (source.label.equals(name) && source.id.equals(id)) {
                    computerMedia(source);
                    return;
                }
            }
            throw new IllegalArgumentException("Unknown CC media " + name);
        }
        if (plan.scenario.equals("aekeys") || id.equals(AeKeyFixture.ESSENTIA)) {
            keyCatalog(name, id);
            return;
        }
        if (plan.scenario.equals("bumblezone")) {
            bumbleCase();
            return;
        }
        if (plan.scenario.equals("rsroutes") || plan.scenario.equals("rsaddons") || plan.scenario.equals("rsclassic")
                || plan.scenario.equals("rsgear") || plan.scenario.equals("rstiers")) {
            refinedItem(name, id);
            return;
        }
        if (id.equals(AeArmorFixture.HELMET)) {
            if (name.equals("ae2-" + AeArmorFixture.CONFIG)) {
                steps.add(new Step("equip-" + name, () -> server(p -> AeArmorFixture.equip(p, Client.item(id))),
                        () -> mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Client.item(id)),
                        8, () -> {}));
            }
            steps.add(new Step("open-" + name, () -> {
                if (name.equals("ae2-" + AeArmorFixture.STYLE))
                    AeArmorFixture.palette(containerScreen(), (x, y) -> Client.clickAbsolute(containerScreen(), x, y));
                else AeArmorFixture.open(name.substring(4));
            }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                    && view.getMenu() == mc.player.containerMenu && mc.player.containerMenu != mc.player.inventoryMenu
                    && BuiltInRegistries.MENU.getKey(view.getMenu().getType()).toString().equals("advanced_ae:" + name.substring(4)),
                    16, () -> capture(name, id)));
            if (name.equals("ae2-" + AeArmorFixture.CONFIG)) {
                for (boolean enabled : List.of(false, true)) {
                    String label = enabled ? "ae2-armor-enabled" : "ae2-armor-disabled";
                    steps.add(new Step(label, () -> AeArmorFixture.toggle(containerScreen(),
                            (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                            () -> AeArmorFixture.selected(containerScreen()) == enabled, 10, () -> capture(label, id)));
                    steps.add(new Step(label + "-server", () -> server(p -> require(
                            AeArmorFixture.enabled(p) == enabled, "Equipped upgrade did not change at " + label)),
                            () -> true, 3, () -> {}));
                }
            } else {
                if (name.equals("ae2-" + AeArmorFixture.STYLE)) {
                    int[] tint = new int[2];
                    steps.add(new Step("ae2-armor-preview", () -> {
                        tint[0] = AeArmorFixture.helmetColor(mc.player);
                        AeArmorFixture.previewGreen((x, y) -> Client.click(containerScreen(), x, y));
                    }, () -> AeArmorFixture.changedToGreen(containerScreen(), tint[0]), 6, () -> {
                        tint[1] = AeArmorFixture.pickerColor(containerScreen());
                        capture("ae2-armor-preview", id);
                    }));
                    steps.add(new Step("armor-preview-server", () -> server(p ->
                            require(AeArmorFixture.helmetColor(p) == tint[0], "Preview changed the helmet before confirmation")),
                            () -> true, 3, () -> {}));
                    steps.add(new Step("ae2-armor-tint", () -> AeArmorFixture.confirm(containerScreen(),
                            (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                            () -> AeArmorFixture.helmetColor(mc.player) == tint[1], 10, () -> capture("ae2-armor-tint", id)));
                    steps.add(new Step("armor-tint-server", () -> server(p ->
                            require(AeArmorFixture.helmetColor(p) == tint[1] && AeArmorFixture.enabled(p),
                                    "Incorrect tint or upgrade state on the equipped helmet")),
                            () -> true, 3, () -> {}));
                }
                close(name, false);
            }
            return;
        }
        if (name.startsWith("ae2-part-")) {
            steps.add(new Step("mount-" + name, () -> server(p ->
                    AePartFixture.mount(mc.getSingleplayerServer(), p, AeRequesterFixture.part(origin, id), id, Client::item)),
                    () -> AePartFixture.ready(mc, AeRequesterFixture.part(origin, id), Client.item(id)), 14, () -> {}));
            steps.add(new Step("open-" + name, () -> AePartFixture.use(mc, AeRequesterFixture.part(origin, id)),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && mc.player.containerMenu != mc.player.inventoryMenu && view.getMenu() == mc.player.containerMenu
                            && (!AePartFixture.FLOW_TERMINAL.equals(id) || AePartFixture.receivedFlowSnapshot(view)),
                    15, () -> capture(name, id)));
            var panel = AePanelFixture.forMenu(name);
            if (panel != null) poweredPanel(panel, id);
            if (id.equals(AeArcaneFixture.TERMINAL)) {
                Runnable inventory = () -> Client.click(containerScreen(), playerSource(AeArcaneFixture.PLAYER_SLOT));
                steps.add(new Step("ae2-arcane-pick", inventory,
                        () -> mc.player.containerMenu.getCarried().is(Items.OAK_LOG), 6, () -> {}));
                steps.add(new Step("ae2-arcane-recipe", () -> Client.click(containerScreen(),
                        AeArcaneFixture.grid(mc.player.containerMenu)), () -> AeArcaneFixture.craftable(mc.player.containerMenu),
                        8, () -> capture("ae2-arcane-recipe", id)));
                steps.add(new Step("ae2-arcane-result", () -> Client.click(containerScreen(),
                        AeArcaneFixture.result(mc.player.containerMenu)), () -> AeArcaneFixture.planks(mc.player.containerMenu.getCarried()),
                        8, () -> capture("ae2-arcane-result", id)));
                steps.add(new Step("ae2-arcane-deposit", inventory, () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
                steps.add(new Step("ae2-arcane-authority", () -> server(p -> require(AeArcaneFixture.crafted(p, p.containerMenu),
                        "Expected four crafted planks and an empty grid")), () -> true, 4, () -> {}));
            }
            if (id.equals(AeArcaneFixture.INSCRIBER) || id.equals(AeArcaneFixture.EMITTER)) {
                var edit = new AeArcaneFixture.Edit(id);
                steps.add(new Step(edit.label, () -> edit.press(containerScreen(), (x, y) ->
                        Client.clickAbsolute(containerScreen(), x, y)), () -> edit.changed(mc.player.containerMenu),
                        8, () -> capture(edit.label, id)));
                steps.add(new Step(edit.label + "-server", () -> server(p -> require(edit.changed(p.containerMenu),
                        "Server did not retain " + edit.label)), () -> true, 4, () -> {}));
            }
            for (var edit : AePartFixture.flowEdits(id)) {
                steps.add(new Step(edit.label, () -> edit.press(containerScreen(), (x, y) ->
                        Client.clickAbsolute(containerScreen(), x, y)), () -> edit.changed(mc.player.containerMenu),
                        7, () -> capture(edit.label, id)));
                steps.add(new Step(edit.label + "-server", () -> server(p -> require(edit.stored(p.containerMenu),
                        "Mounted part did not retain " + edit.label)), () -> true, 3, () -> {}));
            }
            if (AePartFixture.FLOW_TERMINAL.equals(id)) {
                steps.add(new Step("ae2-flow-stock", () -> server(p -> AePartFixture.insertFlow(mc.getSingleplayerServer(), origin, Items.COPPER_INGOT)),
                        () -> AePartFixture.flowListed(containerScreen(), Items.COPPER_INGOT), 4, () -> {}));
                steps.add(new Step("ae2-flow-list", () -> Client.hover(mc, containerScreen(), 30, 31),
                        () -> AePartFixture.flowListed(containerScreen(), Items.COPPER_INGOT), 5, () -> capture("ae2-flow-list", id)));
                steps.add(new Step("ae2-flow-details", () -> Client.click(containerScreen(), 30, 31),
                        () -> AePartFixture.flowDetailed(containerScreen()), 6, () -> capture("ae2-flow-details", id)));
                steps.add(new Step("ae2-flow-estimates", () -> Client.hover(mc, containerScreen(), 176, 162),
                        () -> AePartFixture.flowDetailed(containerScreen()), 5, () -> capture("ae2-flow-estimates", id)));
                // The list displays only the last interval. Require a fresh resource after Back.
                steps.add(new Step("ae2-flow-return", () -> {
                    Client.click(containerScreen(), 30, 31, 3);
                    server(p -> AePartFixture.insertFlow(mc.getSingleplayerServer(), origin, Items.IRON_INGOT));
                }, () -> AePartFixture.flowListed(containerScreen(), Items.IRON_INGOT), 5, () -> capture("ae2-flow-return", id)));
                steps.add(new Step("ae2-flow-forward", () -> Client.click(containerScreen(), 30, 31, 4),
                        () -> AePartFixture.flowDetailed(containerScreen()), 5, () -> capture("ae2-flow-forward", id)));
                steps.add(new Step("ae2-flow-resume-list", () -> Client.click(containerScreen(), 30, 31, 3),
                        () -> AePartFixture.flowListVisible(containerScreen()), 5, () -> {}));
            }
            terminalActions(name, id);
            close(name, false);
            if (id.equals(AeRequesterFixture.TERMINAL) && plan.minecraft.equals("1.20.1")) removeRequester();
            return;
        }
        steps.add(new Step("seed-" + name, () -> server(p -> {
            if (id.equals(AeFluxFixture.PORTABLE) || id.equals(AeRequesterFixture.WIRELESS) || plan.scenario.equals("aearcane") ||
                    WirelessTerminalFixture.items(plan.minecraft, plan.scenario.equals("aefabric")).contains(id)) {
                WirelessTerminalFixture.prepare(mc.getSingleplayerServer(), p, origin, id, name, plan.minecraft, false, Client::item);
                return;
            }
            var held = name.equals(IndustrialFixture.DRILL) && plan.minecraft.equals("1.20.1")
                    ? IndustrialFixture.forgeDrill(Client.item(id)) : new ItemStack(Client.item(id));
            if (plan.scenario.equals("forcecraft")) ForceCraftFixture.prepare(p, id, plan.minecraft, Client::item);
            if (id.equals(OwnedDeviceFixture.DISGUISE)) {
                p.getInventory().setItem(9, new ItemStack(Items.OAK_STAIRS));
                p.getInventory().setItem(10, new ItemStack(Client.item(SecurityVisit.SAMPLE)));
            }
            if (plan.scenario.equals("theurgy")) TheurgyFixture.prepare(p);
            if (LaserFixture.FILTER.equals(name) || LaserFixture.COUNT.equals(name))
                p.getInventory().setItem(9, new ItemStack(Items.COAL, 3));
            if (laserPages != null) laserPages.seed(held);
            if (PneumaticWork.MARKET.equals(name)) PneumaticWork.charge(held);
            if (SilentFixture.contents(id) != null)
                p.getInventory().setItem(9, new ItemStack(Client.item(SilentFixture.contents(id))));
            if (SilentFixture.BOOK.equals(name)) {
                held = SilentFixture.loaded(held);
                if (plan.minecraft.equals("1.20.1")) SilentFixture.readLegacyBook(held);
            }
            if (name.startsWith("ln-")) LogisticsFixture.seed(p, name, held);
            if (id.equals(DireFixture.TOOL)) DireFixture.secondTool(p, held);
            if (id.equals(GadgetFixture.LASER)) held = GadgetFixture.filter(p, held, Client::item);
            if (name.startsWith("rf-item-tablet_"))
                held = McJtyFixture.linkedTablet(name, p, Client.level(p), origin, Client::item);
            if (name.startsWith("idnet-tool-")) DynamicsFixture.prepareTool(p, Client.level(p), origin, held, Client::item);
            if (name.equals("ie-item-dual")) p.setItemInHand(InteractionHand.OFF_HAND,
                    new ItemStack(Client.item("immersiveengineering:revolver")));
            if (name.equals("logic-array")) p.getInventory().setItem(9, new ItemStack(Client.item(LogicFixture.GATE)));
            if (id.equals(QuarryFixture.FILTER)) QuarryFixture.seedFilter(Client.level(p), origin, p, held, name, plan.minecraft);
            if (name.startsWith("pocket-")) PocketFixture.seed(p);
            if (name.startsWith("cookbook-")) KitchenFixture.ingredients(p);
            if (id.equals(DankFixture.ITEM)) DankFixture.seed(p);
            if (name.equals(IndustrialFixture.BAG)) IndustrialFixture.seedSample(p);
            if (id.equals(MekanismDevices.DASHBOARD)) MekanismDevices.craftingIngredients(p);
            if (id.equals(AetherFixture.BOOK)) p.getInventory().setItem(9, new ItemStack(Client.item(AetherFixture.SAMPLE)));
            if (id.equals(AutomationFixture.GLASSES)) AutomationFixture.Glasses.stock(p, Client::item);
            if (id.equals(RouterFixture.PULLER) || id.equals(RouterFixture.MOD_FILTER))
                p.getInventory().setItem(9, new ItemStack(Items.DIAMOND, 5));
            if (id.equals(RouterFixture.TAG_FILTER)) p.getInventory().setItem(9, new ItemStack(Client.item(RouterFixture.SWORD)));
            if (name.equals("carving-tool") || compact) p.getInventory().setItem(9, new ItemStack(Client.item("minecraft:stone"), 13));
            if (id.equals("rechiseled:chisel")) {
                p.getInventory().setItem(9, new ItemStack(Client.item("minecraft:stone"), 13));
                p.getInventory().setItem(10, new ItemStack(Client.item("minecraft:stone"), 5));
            }
            if (id.equals(MekanismDevices.READER))
                MekanismDevices.powerReader(Client.level(p), p, held, Client.block("mekanism:seismic_vibrator"));
            p.setItemInHand(InteractionHand.MAIN_HAND, held);
            if (plan.scenario.equals("bhearts"))
                p.getInventory().setItem(9, new ItemStack(Client.item(HeartFixture.INSERT)));
            if (plan.scenario.equals("magica")) MagicaFixture.held(p, plan.minecraft, id, Client::item);
            if (id.equals(EvilFixture.CRAFTER)) p.getInventory().setItem(9, new ItemStack(Items.OAK_LOG));
            if (plan.scenario.equals("ars"))
                p.getInventory().setItem(9, new ItemStack(Client.item(ArsFixture.insert(id))));
            if (id.startsWith("irons_artifice:")) {
                p.getInventory().setItem(9, new ItemStack(Client.item(ArtificeFixture.INSERT)));
                if (name.equals("artifice-musket"))
                    ArtificeFixture.bullets(p, Client.item(ArtificeFixture.BOX), Client.item(ArtificeFixture.AMMO));
            }
            if (plan.scenario.equals("energized"))
                p.getInventory().setItem(9, new ItemStack(Client.item(EnergizedFixture.insert(id))));
            if (id.equals("neovitae:training_bracelet"))
                p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Client.item("neovitae:sentient_plate")));
            if (name.equals("st-tablet") && plan.minecraft.equals("26.1.2"))
                p.getInventory().setItem(9, new ItemStack(Client.item(StellarTablet.CARD)));
            if (EnderIoFixture.edit(id) != null) p.getInventory().setItem(9, EnderIoFixture.edit(id).sample());
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(Client.item(id)), WirelessTerminalFixture.startsGrid(id) ? 35 : 8, () -> {}));
        if (id.equals(AeNetworkFixture.ANALYSER)) {
            steps.add(new Step("ae2-scan-aim", () -> AeNetworkFixture.aim(mc, origin),
                    () -> mc.player.isCrouching(), 6, () -> {}));
            steps.add(new Step("ae2-scan-bind", () -> AeNetworkFixture.bind(mc, origin),
                    () -> Client.screen(mc) == null && AeNetworkFixture.scanned(origin),
                    15, () -> mc.options.keyShift.setDown(false)));
            steps.add(new Step("ae2-scan-world", () -> {}, () -> Client.screen(mc) == null
                    && !mc.player.isCrouching() && AeNetworkFixture.scanned(origin),
                    5, () -> worldFrame("ae2-scan-world")));
        }
        if (id.equals(DynamicsFixture.PORTABLE)) {
            steps.add(new Step("idnet-tool-aim", () -> HostedInput.aim(mc, net.minecraft.world.phys.Vec3.atCenterOf(origin)),
                    () -> true, 6, () -> {}));
            steps.add(new Step("idnet-tool-link", () -> DynamicsFixture.link(mc, origin),
                    () -> DynamicsFixture.linked(mc.player.getMainHandItem()), 6, () -> {}));
        }
        var weapon = HeartFixture.Combat.forWeapon(id, plan.minecraft);
        if (weapon != null) heartCombat(name, weapon, false);
        if (plan.scenario.equals("mekdevices") && MekanismDevices.claim(id))
            steps.add(new Step("claim-" + name, () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    () -> mc.player.containerMenu == mc.player.inventoryMenu, 10, () -> {}));
        boolean sneak = id.equals("create:linked_controller") || ForceCraftFixture.CARD.equals(id) || PneumaticWork.EDIT.equals(name) || PneumaticTools.sneaking(id) || id.equals(DireFixture.TOOL) || id.equals(GadgetFixture.LASER) || id.equals(MagnetFixture.ITEM) || id.equals(EnergizedFixture.TELEPORTER) || plan.scenario.equals("endfilter")
                || id.equals(MekanismDevices.DICTIONARY) || id.equals("immersiveengineering:revolver")
                || IndustrialFixture.sneak(id) || HeartFixture.sneak(id)
                || MagicaFixture.book(id) || id.equals(AutomationFixture.GLASSES) || id.equals("actuallyadditions:drill_blue")
                || id.equals("neovitae:sigil_holding");
        if (sneak) steps.add(new Step("sneak-" + name,
                () -> mc.options.keyShift.setDown(true), () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        if (id.equals(WirelessTerminalFixture.OMNI) || id.equals(WirelessTerminalFixture.OMNI_LARGE)) {
            // Alternate use disassembles a portable cell. Queue the normal use
            // only after the server and client agree on the held device.
            steps.add(new Step("ready-" + name, () -> server(p -> {
                require(p.containerMenu == p.inventoryMenu && p.getMainHandItem().is(Client.item(id)),
                        "Server has the wrong device or menu before " + name);
                require(!p.isShiftKeyDown(), "Server still has alternate use active before " + name);
            }), () -> !mc.player.isShiftKeyDown() && mc.player.getMainHandItem().is(Client.item(id))
                    && mc.player.containerMenu == mc.player.inventoryMenu && Client.screen(mc) == null,
                    1, () -> {}));
        }
        if (id.equals(GadgetFixture.LASER)) steps.add(new Step("settings-" + name,
                () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> GadgetFixture.settings(Client.screen(mc)), 8, () -> {}));
        steps.add(new Step("open-" + name, () -> {
            if (compact) RebornFixture.compact(true);
            if (id.equals(GadgetFixture.LASER)) GadgetFixture.edit(Client.screen(mc), plan.minecraft);
            else if (ForceCraftFixture.ROD.equals(id)) ForceCraftFixture.openTool();
            else if (id.equals(QuarryFixture.FILTER)) QuarryFixture.openFilter(mc, origin, plan.minecraft);
            else if (plan.scenario.equals("bhearts")) HeartFixture.open(mc, id);
            else if (id.startsWith("irons_artifice:")) ArtificeFixture.open();
            else if (plan.scenario.equals("ars")) ArsFixture.open(mc, id);
            else if (id.equals("fluxnetworks:flux_configurator"))
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin.below()));
            else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        },
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && mc.player.containerMenu != mc.player.inventoryMenu && view.getMenu() == mc.player.containerMenu,
                15, () -> {
                    if (sneak) mc.options.keyShift.setDown(false);
                    require(mc.player.getMainHandItem().is(Client.item(id)), "Held item changed at " + name);
                    capture(name, id);
                }));
        if (id.equals(AutomationFixture.GLASSES)) glasses(id);
        if (name.equals("iaf-bestiary")) {
            for (var turn : MythMachine.Turn.values()) {
                steps.add(new Step(turn.label, () -> turn.click(containerScreen(), plan.minecraft),
                        () -> turn.opened(containerScreen()), 8, () -> {
                    require(mc.player.containerMenu.getCarried().isEmpty(), "Carried stack on " + turn.label);
                    if (turn == MythMachine.Turn.INTRO || turn == MythMachine.Turn.NEXT) capture(turn.label, id);
                }));
            }
        }
        if (name.equals("st-tablet") && plan.minecraft.equals("26.1.2")) {
            stellarApp("st-wiki", "wiki", "stellaris:wiki");
            stellarApp("st-reader", "sd_card_reader", StellarTablet.READER);
        }
        if (ForceCraftFixture.CARD.equals(id)) forceCard(name, id);
        if (plan.scenario.equals("theurgy")) editTheurgy(name, id);
        if (name.equals(SilentFixture.BOOK)) {
            steps.add(new Step(name + "-aim", () -> Client.hover(mc, containerScreen(), 34, 26),
                    () -> mc.player.containerMenu.getSlot(SilentFixture.PAGE).hasItem()
                            && screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(SilentFixture.PAGE),
                    7, () -> SilentFixture.requireBookSource(mc.player.containerMenu, mc.player.getMainHandItem())));
            steps.add(new Step(name + "-select", () -> HostedInput.control(plan.minecraft,
                    () -> Client.click(containerScreen(), 34, 26)),
                    () -> SilentFixture.selected(mc.player.getMainHandItem(), plan.minecraft), 8, () -> capture(name + "-selected", id)));
            steps.add(new Step(name + "-selected-server", () -> server(p -> require(
                    SilentFixture.selected(p.getMainHandItem(), plan.minecraft) && p.containerMenu.getCarried().isEmpty(),
                    "Blueprint selection did not persist")), () -> true, 6, () -> {}));
        }
        if (name.equals("logic-array")) logicGate(name, id, false);
        if (name.equals("logic-sequencer")) logicMode(id);
        if (name.equals("bbl-mod") || name.equals("bbl-tag")) {
            steps.add(new Step(name + "-focus", () -> Client.click(containerScreen(), 48, 36), () -> true, 6, () -> {}));
            boolean previewOnly = plan.minecraft.equals("1.21.11");
            if (previewOnly) steps.add(new Step(name + "-invalid", () -> CreativeInput.type(containerScreen(), "unknown", false),
                    () -> !FieldNetworkFixture.preview(containerScreen()), 6, () -> capture(name + "-invalid", id)));
            steps.add(new Step(name + "-type", () -> FieldNetworkFixture.type(containerScreen(), containerScreen(), name, plan.minecraft),
                    () -> FieldNetworkFixture.preview(containerScreen())
                            && (previewOnly || FieldNetworkFixture.serverValue(mc.player.getMainHandItem(), name, false)),
                    12, () -> capture(name + "-preview", id)));
            steps.add(new Step(name + "-read", () -> server(p ->
                    require(FieldNetworkFixture.serverValue(p.getMainHandItem(), name, previewOnly),
                            "Unexpected router configuration for " + name)), () -> true, 4, () -> {}));
        }
        if (LaserFixture.edited(name)) {
            steps.add(new Step(name + "-control", () -> Client.hover(mc, containerScreen(), 13, 13),
                    () -> screenField(containerScreen(), "hoveredSlot") == null, 5, () -> {}));
            steps.add(new Step(name + "-toggle", () -> Client.click(containerScreen(), 13, 13),
                    () -> LaserFixture.changed(name, containerScreen()), 6, () -> capture(name + "-toggle", id)));
        }
        if (plan.scenario.equals("pncwork")) pneumaticPages(name, id);
        if (PneumaticTools.FILTER.equals(name)) pneumaticPickers(id);
        if (LogisticsFixture.edits(name)) logisticsControls(name, id);
        if (LogisticsFixture.PATTERN.equals(name)) steps.add(new Step(name + "-feedback",
                () -> Client.click(containerScreen(), 100, 44), () -> LogisticsFixture.feedback(containerScreen()),
                4, () -> capture(name + "-feedback", id)));
        if (id.equals(DireFixture.TOOL)) direTool(id);
        if (id.equals(GadgetFixture.LASER) || LaserFixture.FILTER.equals(name)) ghostFilter(name, id);
        if (LaserFixture.COUNT.equals(name)) laserCount(id);
        if (laserPages != null) laserFilterPages(name, id, laserPages);
        if (id.equals(AetherFixture.BOOK)) readLore();
        if (id.equals(EvilFixture.CRAFTER)) evilCrafting(id);
        if (id.equals(DynamicsFixture.BOOK) || id.equals(EvilFixture.BOOK)) {
            var nav = id.equals(EvilFixture.BOOK) ? DynamicsFixture.DARKNESS : DynamicsFixture.DYNAMICS;
            String prefix = nav.prefix();
            var initial = new DynamicsFixture.BookPage[1];
            steps.add(new Step(prefix + "next", () -> {
                initial[0] = DynamicsFixture.page(containerScreen());
                Client.clickAbsolute(containerScreen(), (containerScreen().width - 283) / 2 + nav.next(),
                        (containerScreen().height - 180) / 2 + nav.y());
            }, () -> !DynamicsFixture.page(containerScreen()).equals(initial[0]), 9, () -> capture(prefix + "next", id)));
            steps.add(new Step(prefix + "previous", () -> Client.clickAbsolute(containerScreen(),
                    (containerScreen().width - 283) / 2 + nav.previous(), (containerScreen().height - 180) / 2 + nav.y()),
                    () -> DynamicsFixture.page(containerScreen()).equals(initial[0]), 9, () -> capture(prefix + "previous", id)));
        }
        if (id.equals("integrateddynamics:portable_logic_programmer")) dynamicsActions("id-portable_logic_programmer", id);
        if (id.equals(RouterFixture.PULLER)) routerFilter(id);
        if (id.equals(RouterFixture.MOD_FILTER)) routerModFilter(id);
        if (id.equals(RouterFixture.TAG_FILTER)) routerTagFilter(id);
        var chemical = RouterFixture.Chemical.forItem(id);
        if (chemical != null) chemicalModule(id, chemical);
        if (plan.scenario.equals("bhearts") || id.startsWith("irons_artifice:")
                || plan.scenario.equals("magica") || plan.scenario.equals("ars")) {
            boolean hearts = plan.scenario.equals("bhearts");
            String insert = hearts ? HeartFixture.INSERT
                    : plan.scenario.equals("magica") ? MagicaFixture.insert(plan.minecraft, id)
                    : plan.scenario.equals("ars") ? ArsFixture.insert(id) : ArtificeFixture.INSERT;
            steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(insert)), 6, () -> {}));
            if (hearts) steps.add(new Step(name + "-wrong-tier", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> mc.player.containerMenu.getCarried().getCount() == 1 && !mc.player.containerMenu.getSlot(1).hasItem(),
                6, () -> {}));
            steps.add(new Step(name + "-place", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                    && mc.player.containerMenu.getSlot(0).getItem().is(Client.item(insert)),
                8, () -> capture(name + "-loaded", id)));
            steps.add(new Step(name + "-authority", () -> server(p -> require(p.containerMenu.getSlot(0).getItem()
                    .is(Client.item(insert)) && p.getInventory().getItem(9).isEmpty()
                    && p.containerMenu.getCarried().isEmpty(), "Incorrect socket state for " + name)),
                () -> true, 6, () -> {}));
        }
        if (name.equals("artifice-musket")) {
            boolean legacy = plan.minecraft.equals("1.20.1");
            steps.add(new Step("artifice-hover", () -> {
                var slot = playerSource(10);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> ArtificeFixture.selection(mc.player, playerSource(10).getItem(), -1, legacy), 7, () -> {}));
            steps.add(new Step("artifice-wheel", () -> HostedInput.wheel(mc, plan.minecraft),
                () -> ArtificeFixture.selection(mc.player, playerSource(10).getItem(), 0, legacy), 12,
                () -> capture("artifice-bullets", id)));
            steps.add(new Step("artifice-bullets-server", () -> server(p -> require(
                ArtificeFixture.selection(p, p.getInventory().getItem(10), 0, legacy), "Wrong selected bullet")),
                () -> true, 7, () -> {}));
            steps.add(new Step("artifice-away", () -> Client.hover(mc, containerScreen(), 4, 4),
                () -> ArtificeFixture.selection(mc.player, playerSource(10).getItem(), -1, legacy), 8, () -> {}));
            steps.add(new Step("artifice-clear-server", () -> server(p -> require(
                ArtificeFixture.selection(p, p.getInventory().getItem(10), -1, legacy), "Selection retained after leaving box")),
                () -> true, 7, () -> {}));
        }
        if (name.equals(IndustrialFixture.DRILL) || name.equals(IndustrialFixture.BAG)) infinity(name, id);
        if (id.equals("rechiseled:chisel")) heldChisel(name, id);
        if (name.equals("carving-tool") || compact) {
            String prefix = compact ? "carving-compact-" : "carving-";
            int input = id.equals("chisel:chisel") ? 0 : 54;
            steps.add(new Step(prefix + "pick", () -> {
                var menu = mc.player.containerMenu;
                if (compact) require(menu.getSlot(0).x == 8 && menu.getSlot(0).y == 145, "Expected compact Chisel input");
                Client.click(containerScreen(), menu.slots.stream().filter(s -> s.getItem().is(Client.item("minecraft:stone")))
                        .findFirst().orElseThrow());
            }, () -> mc.player.containerMenu.getCarried().getCount() == 13, 6, () -> {}));
            steps.add(new Step(prefix + "loaded", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(input)),
                    () -> mc.player.containerMenu.getSlot(input).getItem().getCount() == 13
                            && mc.player.containerMenu.getCarried().isEmpty(), 12, () -> capture(prefix + "loaded", id)));
            steps.add(new Step(prefix + "select", () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(input == 0 ? 2 : 1)),
                    () -> input == 0 ? mc.player.containerMenu.getCarried().getCount() == 13
                            : mc.player.containerMenu.getSlot(input).getItem().getCount() == 13
                            && !mc.player.containerMenu.getSlot(input).getItem().is(Client.item("minecraft:stone")),
                    10, () -> capture(prefix + "selected", id)));
        }
        if (id.equals(MagnetFixture.ITEM)) magnet(name, id, true);
        if (id.equals(MekanismDevices.DASHBOARD)) {
            machinePage("mek-portable-frequency", id, -13, 15, "mekanism:qio_frequency_select_item");
            machinePage("mek-portable-return", id, 13, 13, "mekanism:portable_qio_dashboard");
            steps.add(new Step("mek-portable-crafting", () -> Client.click(containerScreen(), -13, 43),
                    () -> MekanismDevices.selectedGrid(mc.player.containerMenu) == 0, 8, () ->
                    capture("mek-portable-crafting", id)));
        }
        if (id.equals(AeNetworkFixture.ANALYSER) && !plan.minecraft.equals("1.20.1")) {
            steps.add(new Step("ae2-color", () -> Client.click(containerScreen(), 207, 26),
                    () -> AeNetworkFixture.nativeScreen(Client.screen(mc), "ae2-color"), 5, () -> capture("ae2-color", id)));
            steps.add(new Step("ae2-color-return", () -> Client.click(containerScreen(), 84, 75),
                    () -> AeNetworkFixture.nativeScreen(Client.screen(mc), "ae2-color-return"), 5, () -> capture("ae2-color-return", id)));
        }
        if (id.equals(AeNetworkFixture.PROFILER)) {
            for (boolean start : List.of(true, false)) {
                String action = start ? "ae2-profile-start" : "ae2-profile-abort";
                steps.add(new Step(action, () -> Client.click(containerScreen(), start ? 44 : 160, 106),
                        () -> AeNetworkFixture.nativeScreen(Client.screen(mc), name), 6, () -> {}));
                steps.add(new Step(action + "-authority", () -> server(p -> require(
                        start == AeNetworkFixture.profiling(), "Wrong request state at " + action)),
                        () -> !AeNetworkFixture.receivedProfile(), 3, () -> {}));
            }
            steps.add(new Step("ae2-profile-duration", () -> {
                Client.click(containerScreen(), 99, 25);
                AeNetworkFixture.duration(containerScreen(), plan.minecraft);
            }, () -> AeNetworkFixture.nativeScreen(Client.screen(mc), name), 6, () -> capture("ae2-profile-duration", id)));
            steps.add(new Step("ae2-profile-finish", () -> Client.click(containerScreen(), 44, 106),
                    AeNetworkFixture::receivedProfile, 6, () -> {}));
            steps.add(new Step("ae2-profile-idle", () -> server(p -> require(!AeNetworkFixture.profiling(),
                    "Profiler job retained after completion")), () -> AeNetworkFixture.nativeScreen(Client.screen(mc), name),
                    3, () -> {}));
        }
        if (EnderIoFixture.edit(id) != null) editEnderFilter(name, id, EnderIoFixture.edit(id));
        for (var signal : EnderIoFixture.signals(name)) {
            steps.add(new Step(signal.label, () -> {
                var view = containerScreen();
                boolean choose = !signal.number() && plan.minecraft.equals("26.1.2");
                signal.adjust(view, (x, y) -> Client.click(view, x, y), choose);
                if (choose) closeEnderPicker(view);
            }, () -> signal.changed(mc.player.containerMenu), 8, () -> capture(signal.label, id)));
            steps.add(new Step(signal.label + "-server", () -> server(p -> require(signal.stored(p.containerMenu),
                    "Unsaved redstone setting " + signal.label)), () -> true, 6, () -> {}));
        }
        boolean disguise = id.equals(OwnedDeviceFixture.DISGUISE);
        String storedItem = disguise ? "minecraft:oak_stairs"
                : id.startsWith("silentgems:") ? SilentFixture.contents(id) : ForceCraftFixture.storageItem(id);
        if (plan.scenario.equals("energized") || id.equals(QuarryFixture.FILTER) || storedItem != null) {
            boolean filter = id.equals(QuarryFixture.FILTER);
            boolean gridFirst = filter || storedItem != null;
            String item = storedItem != null ? storedItem : filter ? "minecraft:coal" : EnergizedFixture.insert(id);
            int target = filter ? QuarryFixture.target(name) : gridFirst ? 0 : 36;
            if (filter && target > 0) steps.add(new Step(name + "-stock",
                    () -> server(p -> QuarryFixture.stockFilter(p.containerMenu)),
                    () -> QuarryFixture.filterMatches(mc.player.containerMenu, name, false), 8, () -> {}));
            steps.add(new Step(name + "-pickup", () -> Client.click(containerScreen(), gridFirst ? playerSource(9) : mc.player.containerMenu.getSlot(0)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(item)), 5, () -> {}));
            steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(target)),
                    () -> mc.player.containerMenu.getSlot(target).getItem().is(Client.item(item))
                            && mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
            if (disguise) steps.add(new Step(name + "-rotate", () -> Client.click(containerScreen(), -50, 22),
                    () -> true, 7, () -> {}));
            close(name + "-save", false);
            if (id.equals(EnergizedFixture.TELEPORTER)) steps.add(new Step("resneak-" + name,
                    () -> mc.options.keyShift.setDown(true), () -> mc.player.isShiftKeyDown(), 6, () -> {}));
            steps.add(new Step("reopen-" + name, () -> {
                if (filter) QuarryFixture.openFilter(mc, origin, plan.minecraft);
                else mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            },
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                            && view.getMenu().getSlot(target).getItem().is(Client.item(item)), 10, () -> {
                        if (sneak) mc.options.keyShift.setDown(false);
                        capture(name + "-loaded", id);
                    }));
            steps.add(new Step("verify-" + name, () -> server(p -> require(p.getInventory().getItem(9).isEmpty()
                    && p.containerMenu.getSlot(target).getItem().is(Client.item(item))
                    && (!filter || QuarryFixture.filterMatches(p.containerMenu, name, true))
                    && (!disguise || OwnedDeviceFixture.savedStairs(p.containerMenu)), "Lost item or state " + item)),
                    () -> !disguise || OwnedDeviceFixture.savedStairs(mc.player.containerMenu), 5, () -> {}));
            if (disguise) disguisePages(name, id);
        }
        if (id.equals(AeKeyFixture.ARCANE_WT)) {
            steps.add(new Step("ae2-arcane-hold", () -> Client.click(containerScreen(), playerSource(ScanFixture.HELD)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(ScanFixture.TOOL)), 6, () -> {}));
            steps.add(new Step("ae2-arcane-scan", () -> {
                var slot = WirelessTerminalFixture.firstCell(mc.player.containerMenu.slots);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> true, 9, () -> capture("ae2-arcane-scan", id)));
            steps.add(new Step("ae2-arcane-learned", () -> {}, () -> ScanFixture.known(mc.player, Items.CLAY_BALL),
                    10, () -> capture("ae2-arcane-learned", id)));
            steps.add(new Step("ae2-arcane-sync", () -> server(p -> require(ScanFixture.known(p, Items.CLAY_BALL)
                            && p.containerMenu.getCarried().is(Client.item(ScanFixture.TOOL))
                            && WirelessTerminalFixture.serverStock(mc.getSingleplayerServer(), origin, Items.CLAY_BALL,
                                    WirelessTerminalFixture.STOCK), "Arcane scan did not preserve server state")),
                    () -> true, 5, () -> {}));
            steps.add(new Step("ae2-arcane-put-away", () -> Client.click(containerScreen(), playerSource(ScanFixture.HELD)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        }
        if (id.equals(WirelessTerminalFixture.CRAFTING) || id.equals(WirelessTerminalFixture.OMNI)) wirelessStock(id);
        if (id.equals(WirelessTerminalFixture.OMNI_LARGE)) omniFluid(id);
        if (id.equals("extendedae:void_cell")) {
            steps.add(new Step("ae2-void-matter", () -> ExtendedAeFixture.selectMatterBalls(containerScreen(),
                    (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                    () -> ExtendedAeFixture.matterBalls(mc.player.containerMenu), 8, () -> capture("ae2-void-matter", id)));
            steps.add(new Step("ae2-void-server", () -> server(p -> require(
                    ExtendedAeFixture.matterBalls(p.containerMenu), "Void Cell mode differs on server")),
                    () -> true, 3, () -> {}));
        }
        terminalActions(name, id);
        if (id.equals(WirelessTerminalFixture.CRAFTING) && plan.scenario.equals("aeaddons")
                && WirelessTerminalFixture.hasCraftingTree(plan.minecraft)) craftingTree(id);
        if (name.equals("ae2-pattern_modifier")) {
            for (int page : ExtendedAeFixture.pages(plan.minecraft)) {
                String label = "ae2-pattern-page-" + page;
                steps.add(new Step(label, () -> ExtendedAeFixture.changePage(containerScreen(), id,
                        (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                        () -> ExtendedAeFixture.page(mc.player.containerMenu) == page, 8, () -> capture(label, id)));
                steps.add(new Step(label + "-server", () -> server(p -> require(
                        ExtendedAeFixture.page(p.containerMenu) == page, "Server page mismatch for " + label)),
                        () -> true, 3, () -> {}));
            }
        }
        if (name.startsWith("pocket-")) pocketControls(name, id);
        if (name.startsWith("cookbook-")) cookbookControls(name, id);
        if (id.equals(NeuralFixture.LEARNER)) neuralControls(name, id);
        if (id.equals(DankFixture.ITEM)) dankControls(id);
        if (name.equals("rf-item-tablet_scanner")) rfTransfer(name, id);
        close(name, false);
        if (HeartFixture.amulet(id)) heartWear(name, id);
        if (weapon != null) heartCombat(name, weapon, true);
        if (id.equals(AutomationFixture.GLASSES)) peripheralKeyboard();
        if (name.equals("chisel") && id.equals("rechiseled:chisel")) {
            chiselKey(id, false);
            if (plan.scenario.equals("chisel") || loaded.containsKey("trinkets")
                    || loaded.containsKey("trinkets_updated")) chiselKey(id, true);
        }
        if (compact) steps.add(new Step("carving-compact-restore",
                () -> RebornFixture.compact(false), () -> true, 1, () -> {}));
        if (ForceEditor.supports(id)) forceEditor(name, id);
        if (LaserFixture.edited(name)) steps.add(new Step(name + "-saved", () -> server(p ->
                require(LaserFixture.saved(name, p), "Lost setting on " + name)), () -> true, 5, () -> {}));
        if (id.equals(NeuralFixture.LEARNER)) learnerHands(id);
        if (id.equals(NeuralFixture.LEARNER) && !plan.minecraft.equals("1.20.1")) wornLearner(name + "-worn", id);
        if (id.equals(DankFixture.ITEM)) dankDock();
        if (name.equals(IndustrialFixture.BAG) && !plan.minecraft.equals("1.20.1")) placedBackpack();
        if (id.equals(AeRequesterFixture.WIRELESS)) removeRequester();
    }

    private void pocketControls(String label, String id) {
        var actions = PocketFixture.actions(label);
        if (actions.isEmpty()) return;
        for (var action : actions) {
            steps.add(new Step(action.name(), () -> {
                if (action.inventory()) Client.click(containerScreen(), playerSource(9));
                else Client.click(containerScreen(), action.x(), action.y(), action.button());
            }, () -> action.matches(mc.player.containerMenu, mc.player.containerMenu.getCarried()), 8, () -> {
                if (action.capture()) capture(action.name(), id);
            }));
        }
        steps.add(new Step(label + "-verify", () -> server(p -> require(PocketFixture.delivered(p, p.containerMenu, label),
                "Server Pocket Storage contents mismatch " + label)), () -> true, 5, () -> {}));
    }

    private void catalogSearch(String name, String id, int first, BooleanSupplier restored) {
        steps.add(new Step(name + "-search", () -> {
            Client.click(containerScreen(), 125, 0);
            CatalogFixture.search(containerScreen(), plan.minecraft);
        }, () -> CatalogFixture.empty(mc.player.containerMenu, first), 8, () -> capture(name + "-search", id)));
        steps.add(new Step(name + "-clear-search", () -> Client.click(containerScreen(), 125, 0, 1),
                restored, 7, () -> {}));
    }

    private void evilInfusion(String id) {
        boolean ejects = EvilFixture.Infusion.ejectsBucket(plan.minecraft);
        steps.add(new Step("evil-infuse-stock", () -> server(p ->
            EvilFixture.Infusion.supply(p, p.containerMenu, Client::item)),
            () -> EvilFixture.Infusion.stocked(mc.player, Client::item), 6, () -> {}));
        for (var step : EvilFixture.Infusion.values()) {
            if (step == EvilFixture.Infusion.BUCKET && ejects) continue;
            if (step == EvilFixture.Infusion.OUTPUT) steps.add(new Step("evil-infuse-done", () -> {},
                () -> EvilFixture.Infusion.finished(mc.player.containerMenu, Client.item(step.id)),
                22, () -> capture("evil-infuse-done", id)));
            steps.add(new Step(step.label + "-take", () -> Client.click(containerScreen(),
                    step.insert ? playerSource(step.playerSlot) : mc.player.containerMenu.getSlot(step.slot)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(step.id)), 6, () -> {}));
            steps.add(new Step(step.label, () -> Client.click(containerScreen(),
                    step.insert ? mc.player.containerMenu.getSlot(step.slot) : playerSource(step.playerSlot)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                    && step.changed(mc.player, mc.player.containerMenu, Client.item(step.id), ejects), 12,
                () -> { if (step.insert) capture(step.label, id); }));
        }
        steps.add(new Step("evil-infuse-check", () -> server(p ->
            require(EvilFixture.Infusion.balanced(p, origin, p.containerMenu, Client::item, ejects), "Infusion contents changed")),
            () -> true, 6, () -> {}));
    }

    private void evilCrafting(String id) {
        var original = new boolean[1];
        steps.add(new Step("evil-toggle", () -> {
            original[0] = EvilFixture.returnToCrafter(mc.player.containerMenu);
            Client.click(containerScreen(), 56, 76);
        }, () -> EvilFixture.returnToCrafter(mc.player.containerMenu) != original[0], 6, () -> capture("evil-toggle", id)));
        cyclopsRecipe(id, CyclopsRecipe.CRAFTER);
        steps.add(new Step("evil-result-server", () -> server(p -> require(EvilFixture.crafted(p, p.containerMenu,
                original[0]), "Crafter did not retain state and produce four planks")), () -> true, 4, () -> {}));
        steps.add(new Step("evil-pick-planks", () -> Client.click(containerScreen(), playerSource(9)),
                () -> CyclopsRecipe.planks(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step("evil-split", () -> {
            var slot = mc.player.containerMenu.getSlot(0);
            Client.click(containerScreen(), slot.x + 8, slot.y + 8, plan.minecraft.equals("26.3") ? 3 : 1);
        }, () -> mc.player.containerMenu.getCarried().getCount() == 3, 6, () -> {}));
        steps.add(new Step("evil-distribute", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && EvilFixture.split(mc.player.containerMenu, 1),
                6, () -> {}));
        steps.add(new Step("evil-balance", () -> Client.click(containerScreen(), 109, 64),
                () -> EvilFixture.split(mc.player.containerMenu, 2), 6, () -> capture("evil-balance", id)));
        steps.add(new Step("evil-return", () -> Client.click(containerScreen(), 94, 64),
                () -> EvilFixture.cleared(mc.player, mc.player.containerMenu), 6, () -> capture("evil-return", id)));
        steps.add(new Step("evil-return-check", () -> server(p -> require(EvilFixture.cleared(p, p.containerMenu),
                "Crafter did not return four planks to its own storage")), () -> true, 5, () -> {}));
    }

    private void cyclopsRecipe(String id, CyclopsRecipe grid) {
        Runnable source = () -> Client.click(containerScreen(), playerSource(9));
        String prefix = grid.prefix;
        steps.add(new Step(prefix + "-pick", source,
                () -> mc.player.containerMenu.getCarried().is(Items.OAK_LOG), 5, () -> {}));
        steps.add(new Step(prefix + "-recipe", () -> Client.click(containerScreen(), grid.input(mc.player.containerMenu)),
                () -> CyclopsRecipe.planks(grid.output(mc.player.containerMenu).getItem()), 8,
                () -> capture(prefix + "-recipe", id)));
        steps.add(new Step(prefix + "-result", () -> Client.click(containerScreen(), grid.output(mc.player.containerMenu)),
                () -> CyclopsRecipe.planks(mc.player.containerMenu.getCarried()), 6,
                () -> capture(prefix + "-result", id)));
        steps.add(new Step(prefix + "-store", source,
                () -> CyclopsRecipe.planks(playerSource(9).getItem()), 6, () -> {}));
    }

    private void forceEditor(String label, String id) {
        var editor = new ForceEditor(id, plan.minecraft);
        if (ForceCraftFixture.ROD.equals(id)) steps.add(new Step(label + "-ender",
                () -> server(editor::upgrade), () -> editor.ready(mc.player), 7, () -> {}));
        java.util.function.BiConsumer<Integer, Integer> click = (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y);
        for (boolean cancel : new boolean[]{false, true}) {
            String name = label + (cancel ? "-cancel" : "-edit");
            steps.add(new Step(name + "-sneak", () -> mc.options.keyShift.setDown(true),
                    () -> mc.player.isShiftKeyDown(), 6, () -> {}));
            steps.add(new Step(name + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    () -> editor.shown(Client.screen(mc)), 8, () -> mc.options.keyShift.setDown(false)));
            steps.add(new Step(name + "-input", () -> editor.edit(Client.screen(mc), click, cancel),
                    () -> editor.shown(Client.screen(mc)), 6, () -> captureStandalone(name, id)));
            steps.add(new Step(name + "-finish", () -> editor.finish(Client.screen(mc), click, cancel),
                    () -> Client.screen(mc) == null && editor.saved(mc.player), 9, () -> server(p ->
                        require(editor.saved(p) && p.containerMenu == p.inventoryMenu && p.getMainHandItem().is(Client.item(id)),
                                "ForceCraft standalone action failed " + name))));
        }
    }

    private void keypad(KeypadFixture device) {
        String name = device.label;
        steps.add(new Step(name + "-prepare", () -> server(p -> device.prepare(p, Client.level(p), origin,
                Client::block, Client::item, plan.minecraft)), () -> device.ready(mc, origin), 10, () -> {}));
        steps.add(new Step(name + "-setup", () -> device.use(mc, origin), () -> device.prompt(Client.screen(mc), true),
                8, () -> captureStandalone(name + "-setup", device.id)));
        steps.add(new Step(name + "-confirm", () -> device.confirm(Client.screen(mc), plan.minecraft),
                () -> device.prompt(Client.screen(mc), false), 10, () -> captureStandalone(name + "-confirm", device.id)));
        steps.add(new Step(name + "-access", () -> device.confirm(Client.screen(mc), plan.minecraft),
                () -> mc.player.containerMenu != mc.player.inventoryMenu && Client.screen(mc) instanceof AbstractContainerScreen<?>,
                8, () -> capture(name, device.id)));
        steps.add(new Step(name + "-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(device.input()), 6, () -> {}));
        steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> device.inserted(mc.player.containerMenu, mc.player), 6, () -> capture(name + "-loaded", device.id)));
        if (device.portable()) {
            close(name, false);
            steps.add(new Step(name + "-return", () -> device.use(mc, origin),
                    () -> device.prompt(Client.screen(mc), false), 8, () -> {}));
            steps.add(new Step(name + "-reopen", () -> device.confirm(Client.screen(mc), plan.minecraft),
                    () -> mc.player.containerMenu != mc.player.inventoryMenu && device.inserted(mc.player.containerMenu, mc.player),
                    8, () -> server(p -> require(device.inserted(p.containerMenu, p), "Lost briefcase contents"))));
        } else {
            steps.add(new Step(name + "-pick-fuel", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().is(Items.COAL), 6, () -> {}));
            steps.add(new Step(name + "-ignite", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                    () -> device.inserted(mc.player.containerMenu, mc.player) && !mc.player.containerMenu.getSlot(1).hasItem(),
                    10, () -> capture(name + "-lit", device.id)));
            steps.add(new Step(name + "-cooked", () -> {}, () -> device.cooked(mc.player.containerMenu, mc.player),
                    6, () -> {
                        capture(name + "-cooked", device.id);
                        server(p -> require(device.cooked(p.containerMenu, p), "Missing result from " + name));
                    }));
        }
        close(name, false);
    }

    private void securityLectern() {
        String id = SecurityVisit.LECTERN;
        Runnable use = () -> Landmark.use(mc, origin);
        steps.add(new Step("security-book-place", () -> server(player ->
                SecurityVisit.prepareBook(player, Client.level(player), origin, Client.block(id), plan.minecraft, text -> {
                    var integrated = mc.getSingleplayerServer();
                    integrated.getCommands().performPrefixedCommand(
                            integrated.createCommandSourceStack().withSuppressedOutput(), text);
                })), () -> pending.isDone() && SecurityVisit.loaded(mc.level, origin, Client.block(id), false)
                && mc.player.getMainHandItem().is(Items.WRITABLE_BOOK), 8, () -> {}));
        steps.add(new Step("security-book-insert", use, () -> SecurityVisit.loaded(mc.level, origin, Client.block(id), true)
                && mc.player.getMainHandItem().isEmpty(), 8, () -> {}));
        steps.add(new Step("security-book-open", use, () -> SecurityVisit.reading(Client.screen(mc), mc.player, 0),
                9, () -> captureNativeMenu("security-book", id)));
        steps.add(new Step("security-book-page", () -> SecurityVisit.nextPage(Client.screen(mc), plan.minecraft),
                () -> SecurityVisit.reading(Client.screen(mc), mc.player, 1), 7,
                () -> captureNativeMenu("security-book-next", id)));
        close("security-book", false, () -> Client.screen(mc).onClose());
        steps.add(new Step("security-book-reopen", use, () -> SecurityVisit.reading(Client.screen(mc), mc.player, 1),
                9, () -> captureNativeMenu("security-book-restored", id)));
        steps.add(new Step("security-book-take", () -> Landmark.take(Client.screen(mc), plan.minecraft),
                () -> Client.screen(mc) == null && SecurityVisit.retrieved(mc.player, mc.level, origin, Client.block(id)), 8,
                () -> server(p -> require(SecurityVisit.retrieved(p, Client.level(p), origin, Client.block(id)),
                        "Missing reinforced lectern book"))));
    }

    private void securityBoat() {
        var id = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step("security-boat-spawn", () -> server(player -> id.set(OwnedDeviceFixture.boat(
                player, Client.level(player), origin, plan.minecraft, Client::item))),
                () -> mc.level.getEntity(id.get()) != null && mc.player.getMainHandItem().is(Client.item(OwnedDeviceFixture.TOOL)),
                10, () -> {}));
        steps.add(new Step("security-boat-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), 7, () -> {}));
        steps.add(new Step("security-boat-modifier", () -> HostedInput.interact(mc, id.get(), plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && OwnedDeviceFixture.editingBoat(mc.player.containerMenu, mc.level.getEntity(id.get())),
                8, () -> {
                    mc.options.keyShift.setDown(false);
                    capture("security-boat", OwnedDeviceFixture.BOAT);
                }));
        machineControls("security-boat", OwnedDeviceFixture.BOAT);
        close("security-boat", false);
        steps.add(new Step("security-boat-remove", () -> server(player -> Client.level(player).getEntity(id.get()).discard()),
                () -> mc.level.getEntity(id.get()) == null, 5, () -> {}));
    }

    private void equipmentControls(String name, String id) {
        if (id.equals(GadgetCharge.STATION)) {
            var version = plan.minecraft;
            steps.add(new Step(name + "-uncharged", () -> server(p -> require(
                    GadgetCharge.empty(p, Client.item(GadgetFixture.LASER), version), "Mining Gadget already charged")),
                    () -> pending.isDone() && GadgetCharge.empty(mc.player, Client.item(GadgetFixture.LASER), version), 5, () -> {}));
            steps.add(new Step(name + "-take-laser", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(GadgetFixture.LASER)), 6, () -> {}));
            steps.add(new Step(name + "-install", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(GadgetCharge.SOCKET)),
                    () -> GadgetCharge.charging(mc.player.containerMenu, mc.player, Client.item(GadgetFixture.LASER), version),
                    10, () -> capture(name + "-laser", id)));
            steps.add(new Step(name + "-powered", () -> server(p -> require(
                    GadgetCharge.charging(p.containerMenu, p, Client.item(GadgetFixture.LASER), version), "Missing laser charge")),
                    () -> pending.isDone(), 6, () -> {}));
            steps.add(new Step(name + "-retrieve", () -> {
                var owner = containerScreen();
                var slot = mc.player.containerMenu.getSlot(GadgetCharge.SOCKET);
                HostedInput.shiftClick(owner, version, (int) screenField(owner, "leftPos") + slot.x + 8,
                        (int) screenField(owner, "topPos") + slot.y + 8);
            }, () -> GadgetCharge.returned(mc.player.containerMenu, mc.player, Client.item(GadgetFixture.LASER), version) > 0,
                    8, () -> capture(name + "-returned", id)));
            steps.add(new Step(name + "-delivered", () -> {
                var laser = Client.item(GadgetFixture.LASER);
                int charge = GadgetCharge.returned(mc.player.containerMenu, mc.player, laser, version);
                server(p -> require(charge > 0 && charge == GadgetCharge.returned(p.containerMenu, p, laser, version),
                        "Lost charge or device on retrieval"));
            }, () -> pending.isDone(), 5, () -> {}));
            return;
        }
        if (id.equals(EquipmentFixture.TACKLE)) {
            steps.add(new Step(name + "-pick-hook", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(EquipmentFixture.HOOK)), 7, () -> {}));
            steps.add(new Step(name + "-attach", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                    () -> EquipmentFixture.attached(mc.player.containerMenu, mc.player, Client.item(EquipmentFixture.HOOK)),
                    7, () -> capture(name + "-hook", id)));
            steps.add(new Step(name + "-attached", () -> server(p -> require(
                    EquipmentFixture.attached(p.containerMenu, p, Client.item(EquipmentFixture.HOOK)), "Missing iron hook")),
                    () -> true, 5, () -> {}));
            steps.add(new Step(name + "-spare", () -> Client.click(containerScreen(), playerSource(11)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(EquipmentFixture.HOOK)), 6, () -> {}));
            steps.add(new Step(name + "-last-cell", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(20)),
                    () -> EquipmentFixture.spare(mc.player.containerMenu, mc.player, Client.item(EquipmentFixture.HOOK), 20),
                    7, () -> capture(name + "-last-cell", id)));
            // Stock quick-move treats cells 16 through 20 as player slots. Forge's merge
            // pass uses the placeholder handler's stack limit before trying a free cell.
            int spare = plan.minecraft.equals("1.20.1") ? 1 : 5;
            steps.add(new Step(name + "-original-move", () -> {
                var owner = containerScreen();
                var box = mc.player.containerMenu;
                var slot = box.getSlot(20);
                HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                        (int) screenField(owner, "topPos") + slot.y + 8);
                System.out.println("ATM_REFERENCE_TACKLE hook=" + box.getSlot(1).getItem() + " first="
                        + box.getSlot(5).getItem() + " last=" + slot.getItem() + " cursor=" + box.getCarried());
            }, () -> EquipmentFixture.spare(mc.player.containerMenu, mc.player, Client.item(EquipmentFixture.HOOK), spare),
                    7, () -> capture(name + "-quick-move", id)));
            steps.add(new Step(name + "-stock-server", () -> server(p -> require(EquipmentFixture.spare(
                    p.containerMenu, p, Client.item(EquipmentFixture.HOOK), spare), "Unexpected stock transfer boundary")),
                    () -> true, 5, () -> {}));
            for (var part : EquipmentFixture.Accessory.values()) {
                steps.add(new Step(name + "-pick-" + part.socket, () -> Client.click(containerScreen(), playerSource(part.source)),
                        () -> mc.player.containerMenu.getCarried().is(Client.item(part.item)), 6, () -> {}));
                steps.add(new Step(name + "-attach-" + part.socket, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(part.socket)),
                        () -> part.installed(mc.player.containerMenu, mc.player, Client.item(part.item)), 7, () -> {}));
            }
            steps.add(new Step(name + "-rig", () -> server(p -> require(EquipmentFixture.restored(p.containerMenu, p,
                    Client::item, spare), "Missing rod parts")), () -> pending.isDone(), 6, () -> capture(name + "-rigged", id)));
            steps.add(new Step(name + "-lift", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(EquipmentFixture.ROD)), 6, () -> {}));
            steps.add(new Step(name + "-stow", () -> Client.click(containerScreen(), playerSource(EquipmentFixture.ROD_SLOT)),
                    () -> EquipmentFixture.stowed(mc.player.containerMenu, mc.player, Client.item(EquipmentFixture.ROD)),
                    7, () -> capture(name + "-stowed", id)));
            steps.add(new Step(name + "-hidden", () -> server(p -> require(EquipmentFixture.stowed(
                    p.containerMenu, p, Client.item(EquipmentFixture.ROD)), "Rod slots remained active")), () -> pending.isDone(), 6, () -> {}));
            steps.add(new Step(name + "-unpack", () -> Client.click(containerScreen(), playerSource(EquipmentFixture.ROD_SLOT)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(EquipmentFixture.ROD)), 6, () -> {}));
            steps.add(new Step(name + "-reinsert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> EquipmentFixture.restored(mc.player.containerMenu, mc.player, Client::item, spare),
                    8, () -> capture(name + "-restored", id)));
            steps.add(new Step(name + "-check-rod", () -> server(p -> require(EquipmentFixture.restored(p.containerMenu,
                    p, Client::item, spare), "Missing rod parts after reinsertion")), () -> pending.isDone(), 6, () -> {}));
            return;
        }
        boolean tank = id.equals(EquipmentFixture.TANK);
        if (!tank && !id.equals(EquipmentFixture.CHEST)) return;
        if (tank) steps.add(new Step(name + "-water", () -> server(p -> require(
                EquipmentFixture.filled(p.containerMenu, p), "Tank missing water on server")),
                () -> pending.isDone() && EquipmentFixture.filled(mc.player.containerMenu, mc.player),
                8, () -> capture(name + "-filled", id)));
        var previous = new java.util.concurrent.atomic.AtomicInteger();
        steps.add(new Step(name + "-panel", () -> {
            previous.set(mc.player.containerMenu.containerId);
            Client.click(containerScreen(), 186, 26);
        }, () -> containerScreen().children().stream().anyMatch(w -> w instanceof net.minecraft.client.gui.components.AbstractWidget widget
                && widget.visible && w.getClass().getSimpleName().equals("OwnerButton")), 12, () -> capture(name + "-settings", id)));
        steps.add(new Step(name + "-configure", () -> Client.click(containerScreen(), 214, tank ? 195 : 67),
                () -> mc.player.containerMenu != mc.player.inventoryMenu && mc.player.containerMenu.containerId != previous.get()
                        && EquipmentFixture.configured(mc.player.containerMenu, tank)
                        && (!tank || EquipmentFixture.filled(mc.player.containerMenu, mc.player)), 9, () -> capture(name + "-changed", id)));
        steps.add(new Step(name + "-configured", () -> server(p -> require(
                EquipmentFixture.configured(p.containerMenu, tank) && (!tank || EquipmentFixture.filled(p.containerMenu, p)),
                "Storage settings or retained fluid incorrect")),
                () -> true, 5, () -> {}));
        if (tank) for (int channel : new int[]{42, 1}) {
            var step = name + "-channel-" + channel;
            steps.add(new Step(step + "-edit", () -> {
                previous.set(mc.player.containerMenu.containerId);
                var owner = containerScreen();
                Client.click(owner, 214, 105);
                EquipmentFixture.typeChannel(owner, owner, plan.minecraft, channel);
            }, () -> true, 5, () -> {}));
            steps.add(new Step(step, () -> Client.click(containerScreen(), 214, 127),
                    () -> mc.player.containerMenu != mc.player.inventoryMenu && mc.player.containerMenu.containerId != previous.get()
                            && EquipmentFixture.channel(mc.player.containerMenu, mc.player, plan.minecraft, channel),
                    10, () -> capture(step, id)));
            steps.add(new Step(step + "-verify", () -> server(p -> require(
                    EquipmentFixture.channel(p.containerMenu, p, plan.minecraft, channel), "Wrong retained water on " + channel)),
                    () -> pending.isDone(), 6, () -> {}));
        }
        if (tank && DimNetwork.applies(plan.minecraft)) {
            steps.add(new Step(name + "-pipe", () -> server(p ->
                    DimNetwork.connect(Client.level(p), p, p.containerMenu, Client.block(DimNetwork.PIPE))),
                    () -> pending.isDone() && DimNetwork.empty(mc.player.containerMenu, mc.player),
                    10, () -> capture(name + "-drained", id)));
            steps.add(new Step(name + "-conserved", () -> server(p -> require(
                    DimNetwork.transferred(Client.level(p), p, p.containerMenu, plan.minecraft), "Missing transfer through Pipez")),
                    () -> pending.isDone(), 6, () -> {}));
        }
    }

    /** The previous chest is now private. Link it through the item's crouch-use path. */
    private void dimensionalTablet() {
        String name = "eq-dimensional_tablet";
        String id = EquipmentFixture.TABLET;
        var transfer = MachineTransfer.forDevice(id, Client::item);
        steps.add(new Step(name + "-prepare", () -> server(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Client.item(id)));
            p.getInventory().setItem(9, new ItemStack(transfer.item(), transfer.count()));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(Client.item(id)), 7, () -> {}));
        steps.add(new Step(name + "-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step(name + "-bind", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                HostedInput.hit(mc, origin)), () -> EquipmentFixture.linked(mc.player, Client.item(id)),
                7, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step(name + "-stand", () -> {}, () -> !mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step(name + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> mc.player.containerMenu != mc.player.inventoryMenu && mc.player.containerMenu.slots.size() == 90,
                8, () -> capture(name, id)));
        machineControls(name, id);
        close(name, false);
        steps.add(new Step(name + "-chest", () -> server(p -> require(
                EquipmentFixture.stored(Client.level(p).getBlockEntity(origin), transfer), "Linked chest missing diamonds")),
                () -> true, 5, () -> {}));
        if (!DimNetwork.applies(plan.minecraft)) return;
        var trip = new DimNetwork.TabletTrip();
        steps.add(new Step(name + "-travel", () -> server(p -> trip.travel(mc.getSingleplayerServer(), p, true)),
                () -> pending.isDone() && Client.screen(mc) == null && trip.arrived(mc.player, true), 20, () -> {}));
        steps.add(new Step(name + "-remote", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && trip.balance(mc.player, mc.player.containerMenu, transfer, false), 9,
                () -> capture(name + "-nether", id)));
        steps.add(new Step(name + "-withdraw", () -> {
            var owner = containerScreen();
            var slot = mc.player.containerMenu.getSlot(transfer.slot());
            HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                    (int) screenField(owner, "topPos") + slot.y + 8);
        }, () -> trip.balance(mc.player, mc.player.containerMenu, transfer, true), 8,
                () -> capture(name + "-withdrawn", id)));
        steps.add(new Step(name + "-remote-server", () -> server(p -> require(
                trip.balance(p, p.containerMenu, transfer, true), "Tablet withdrawal missing on server")),
                () -> pending.isDone(), 5, () -> {}));
        close(name + "-remote", false);
        steps.add(new Step(name + "-return", () -> server(p -> trip.travel(mc.getSingleplayerServer(), p, false)),
                () -> pending.isDone() && Client.screen(mc) == null && trip.arrived(mc.player, false), 20,
                () -> server(p -> require(trip.settled(p, origin, transfer), "Remote withdrawal did not reach the chest"))));
    }

    private void witcheryOven(String id) {
        for (int index : new int[]{3, 1}) {
            boolean jar = index == 3;
            steps.add(new Step("cov-pick-" + index, () -> Client.click(containerScreen(), playerSource(jar ? 10 : 11)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 1, 5, () -> {}));
            steps.add(new Step("cov-fill-" + index,
                    () -> Client.click(containerScreen(), WitcheryFixture.oven(mc.player.containerMenu, index)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && (jar ? WitcheryFixture.oven(mc.player.containerMenu, 3).hasItem()
                                    : !WitcheryFixture.oven(mc.player.containerMenu, 1).hasItem()), 8,
                    () -> { if (!jar) capture("cov-oven-burning", id); }));
        }
        steps.add(new Step("cov-ash", () -> {},
                () -> WitcheryFixture.oven(mc.player.containerMenu, 2).getItem().is(Client.item("witchery:wood_ash")),
                5, () -> capture("cov-oven-finished", id)));
        steps.add(new Step("cov-take", () -> {
            var owner = containerScreen();
            var slot = WitcheryFixture.oven(mc.player.containerMenu, 2);
            HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                    (int) screenField(owner, "topPos") + slot.y + 8);
        }, () -> WitcheryFixture.collected(mc.player.containerMenu, mc.player, Client.item("witchery:wood_ash")),
                6, () -> server(p -> require(WitcheryFixture.collected(p.containerMenu, p, Client.item("witchery:wood_ash")),
                        "Witchery oven did not transfer its output"))));
    }

    private void disguisePages(String name, String id) {
        steps.add(new Step("disguise-take", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(SecurityVisit.SAMPLE)), 6, () -> {}));
        steps.add(new Step("disguise-swap", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(Items.OAK_STAIRS) && SecurityVisit.page(containerScreen(), 1),
                6, () -> {}));
        steps.add(new Step("disguise-store", () -> Client.click(containerScreen(), playerSource(11)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(11).getItem().is(Items.OAK_STAIRS),
                6, () -> {}));
        steps.add(new Step("disguise-next", () -> Client.click(containerScreen(), -54, 142),
                () -> SecurityVisit.page(containerScreen(), 2), 7, () -> capture(name + "-second", id)));
        steps.add(new Step("disguise-west", () -> Client.click(containerScreen(), -50, 22),
                () -> SecurityVisit.edited(containerScreen()), 7, () -> capture(name + "-edited", id)));
        steps.add(new Step("disguise-previous", () -> Client.click(containerScreen(), -111, 142),
                () -> SecurityVisit.page(containerScreen(), 1) && SecurityVisit.edited(containerScreen()), 7,
                () -> capture(name + "-first", id)));
        close("disguise-save", false);
        steps.add(new Step("disguise-reopen", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && SecurityVisit.restored(view.getMenu(), mc.player) && SecurityVisit.edited(view),
                9, () -> capture(name + "-restored", id)));
        steps.add(new Step("disguise-check", () -> server(p -> require(SecurityVisit.restored(p.containerMenu, p),
                "Lost the second-page disguise edit")), () -> pending.isDone(), 6, () -> {}));
    }

    private void scannerCrossing(String name, String id) {
        var visit = new SecurityVisit();
        close("scanner-exit", false);
        steps.add(new Step("scanner-enter", () -> server(p -> visit.enter(p, origin)), () -> pending.isDone()
                && mc.player.blockPosition().equals(origin.east()) && SecurityVisit.scanned(mc.player), 6, () -> {}));
        steps.add(new Step("scanner-leave", () -> server(visit::leave), () -> pending.isDone()
                && !mc.player.blockPosition().equals(origin.east()), 8, () -> {}));
        steps.add(new Step("scanner-reopen", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                HostedInput.hit(mc, origin)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && SecurityVisit.confiscated(view.getMenu(), mc.player), 8, () -> capture(name + "-confiscated", id)));
        steps.add(new Step("scanner-check", () -> server(p -> require(SecurityVisit.confiscated(p.containerMenu, p),
                "Scanner did not conserve the samples, confiscated stacks and legal items")), () -> pending.isDone(), 5, () -> {}));
    }

    private void agritechCycle(String name, String id) {
        var cycle = AgritechCycle.find(name);
        if (cycle == null) return;
        for (int input : cycle.inputs()) {
            steps.add(new Step(name + "-pick-" + input, () -> Client.click(containerScreen(), playerSource(cycle.source(input))),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(cycle.input(input))), 5, () -> {}));
            steps.add(new Step(name + "-plant-" + input, () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(input)), () -> mc.player.containerMenu.getCarried().isEmpty()
                    && mc.player.containerMenu.getSlot(input).getItem().is(Client.item(cycle.input(input))), 6, () -> {}));
        }
        steps.add(new Step(name + "-power", () -> server(p -> cycle.start(p, p.containerMenu, Client::block, Client::item)),
                () -> pending.isDone() && cycle.running(mc.player.containerMenu), 6, () -> capture(name + "-running", id)));
        var recipe = cycle.recipe(plan.minecraft);
        if (recipe != null) {
            var owner = new AbstractContainerScreen<?>[1];
            steps.add(new Step(name + "-recipe", () -> {
                owner[0] = containerScreen();
                Client.click(owner[0], recipe.x(), recipe.y());
            }, () -> recipe.selected(Client.screen(mc)), 9, () -> {
                require(mc.player.containerMenu == owner[0].getMenu(), "Lost machine behind JEI");
                captureNativeMenu(name + "-jei", id);
            }));
            steps.add(new Step(name + "-return", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == owner[0] && mc.player.containerMenu == owner[0].getMenu()
                            && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> {}));
        }
        int[] amount = new int[1];
        steps.add(new Step(name + "-work", () -> {}, () -> cycle.completed(mc.player.containerMenu, Client::item), 6, () -> {
            amount[0] = cycle.output(mc.player.containerMenu, Client::item);
            capture(name + "-finished", id);
        }));
        steps.add(new Step(name + "-yield", () -> server(p -> require(cycle.verified(p, p.containerMenu,
                Client::item, amount[0]), "Unexpected AgriTech result for " + name)), () -> pending.isDone(), 5, () -> {}));
        if (cycle == AgritechCycle.SPREADER) return;
        if (cycle == AgritechCycle.SILO) {
            close(name + "-close-full", false);
            steps.add(new Step(name + "-reopen", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    HostedInput.hit(mc, origin)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                    && cycle.output(mc.player.containerMenu, Client::item) == amount[0], 9, () -> {
                var module = mc.player.containerMenu.getSlot(99).getItem();
                boolean stockRefusal = plan.minecraft.equals("26.2") || plan.minecraft.equals("26.3");
                require(stockRefusal ? module.isEmpty() : module.is(Client.item("agritechevolved:rm_mk1")),
                        "Silo changed its range module after reopen");
                capture(name + "-reopened", id);
            }));
        }
        steps.add(new Step(name + "-quick", () -> {
            var owner = containerScreen();
            var slot = mc.player.containerMenu.getSlot(cycle.productSlot(mc.player.containerMenu, Client::item));
            HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                    (int) screenField(owner, "topPos") + slot.y + 8);
        }, () -> cycle.collected(mc.player, mc.player.containerMenu, Client::item, amount[0]), 8,
                () -> capture(name + "-collected", id)));
        steps.add(new Step(name + "-quick-authority", () -> server(p -> require(cycle.collected(p,
                p.containerMenu, Client::item, amount[0]), "AgriTech transfer failed for " + name)),
                () -> pending.isDone(), 6, () -> {}));
    }

    private void machineControls(String name, String id) {
        if (name.startsWith("ate-capacitor_tier")) {
            int tier = Integer.parseInt(name.substring("ate-capacitor_tier".length()));
            steps.add(new Step(name + "-fuel", () -> server(p -> AgritechCapacitor.fuel(p, p.containerMenu,
                    Client.block(AgritechCapacitor.BURNER), new ItemStack(Client.item(AgritechCapacitor.FUEL)))),
                    () -> AgritechCapacitor.charging(mc.player.containerMenu, tier), 10,
                    () -> capture(name + "-active", id)));
            steps.add(new Step(name + "-verify", () -> server(p -> require(
                    AgritechCapacitor.charging(p.containerMenu, tier), "Capacitor is not charging")),
                    () -> true, 6, () -> {}));
            return;
        }
        if (name.equals("sc-laser_block")) {
            steps.add(new Step(name + "-down", () -> Client.click(containerScreen(), 50, 35),
                    () -> OwnedDeviceFixture.downDisabled(mc.player.containerMenu, false), 8,
                    () -> capture(name + "-active", id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    OwnedDeviceFixture.downDisabled(p.containerMenu, true), "Laser DOWN side is still on")),
                    () -> true, 5, () -> {}));
            return;
        }
        var transfer = MachineTransfer.forMenu(name, id, Client::item);
        if (transfer == null) return;
        steps.add(new Step(name + "-aim-player", () -> {
            var slot = playerSource(9);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> playerSource(9).getItem().is(transfer.item()), 4, () -> {}));
        steps.add(new Step(name + "-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(transfer.item())
                        && mc.player.containerMenu.getCarried().getCount() == transfer.count(), 6, () -> {}));
        if (name.equals("ate-silo")) {
            steps.add(new Step(name + "-output", () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(98)), () -> !mc.player.containerMenu.getSlot(98).hasItem()
                    && mc.player.containerMenu.getCarried().is(transfer.item()), 5, () -> {}));
        }
        steps.add(new Step(name + "-aim-machine", () -> {
            var slot = mc.player.containerMenu.getSlot(transfer.slot());
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 4, () -> {}));
        if (name.equals("ate-silo") && (plan.minecraft.equals("26.2") || plan.minecraft.equals("26.3"))) {
            // The pinned original jars omit the range-module tag. Check that exact
            // rejection, including the server cursor. SIU must accept this upgrade.
            steps.add(new Step(name + "-stock-socket", () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(transfer.slot())), () -> missingRangeUpgrade(mc.player.containerMenu, transfer),
                    7, () -> capture(name + "-active", id)));
            steps.add(new Step(name + "-stock-refusal", () -> server(p -> require(
                    missingRangeUpgrade(p.containerMenu, transfer), "Unexpected original range socket state")),
                    () -> true, 5, () -> {}));
            steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && playerSource(9).getItem().is(transfer.item()), 6, () -> {}));
            return;
        }
        steps.add(new Step(name + "-insert", () -> {
            var slot = mc.player.containerMenu.getSlot(transfer.slot());
            Client.click(containerScreen(), slot);
        }, () -> transfer.delivered(mc.player.containerMenu), 8, () -> {}));
        if (transfer.sample()) {
            steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> transfer.complete(mc.player.containerMenu, mc.player), 7, () -> {}));
        }
        if (name.equals("sc-keycard_reader")) {
            steps.add(new Step(name + "-link", () -> Client.click(containerScreen(), 43, 136),
                    () -> transfer.linked(mc.player.containerMenu), 9, () -> {}));
        }
        if (name.equals(OwnedDeviceFixture.STORAGE)) {
            // The loader creates this plan before Security Craft registers its items.
            java.util.function.Supplier<net.minecraft.world.item.Item> lens = () -> Client.item(OwnedDeviceFixture.LENS);
            steps.add(new Step(name + "-take-lens", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().is(lens.get()), 5, () -> {}));
            steps.add(new Step(name + "-fit", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(37)),
                    () -> mc.player.containerMenu.getSlot(37).getItem().is(lens.get()), 7, () -> {}));
            steps.add(new Step(name + "-collect", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(36)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 2, 6, () -> {}));
            steps.add(new Step(name + "-stash", () -> Client.click(containerScreen(), playerSource(11)),
                    () -> OwnedDeviceFixture.collected(mc.player.containerMenu, mc.player, lens.get()), 6, () -> {}));
            steps.add(new Step(name + "-storage", () -> server(p -> require(
                    OwnedDeviceFixture.collected(p.containerMenu, p, lens.get()), "Scanner storage mismatch")),
                    () -> true, 5, () -> {}));
        }
        steps.add(new Step(name + "-verify", () -> server(p -> require(
                transfer.complete(p.containerMenu, p) && (!name.equals("sc-keycard_reader") || transfer.linked(p.containerMenu)),
                "Device transfer failed " + name)),
                () -> transfer.complete(mc.player.containerMenu, mc.player), 8, () -> capture(name + "-active", id)));
    }

    @SuppressWarnings("unchecked")
    private static boolean missingRangeUpgrade(net.minecraft.world.inventory.AbstractContainerMenu menu, MachineTransfer transfer) {
        try {
            var tag = (net.minecraft.tags.TagKey<net.minecraft.world.item.Item>) Class.forName(
                    "com.misterd.agritechevolved.util.ATETags$Items").getField("ATE_RANGE_MODULES").get(null);
            var slot = menu.getSlot(transfer.slot());
            return menu.getCarried().is(transfer.item()) && menu.getCarried().getCount() == 1
                    && !slot.hasItem() && !slot.mayPlace(menu.getCarried()) && !menu.getSlot(98).hasItem()
                    && net.minecraft.core.registries.BuiltInRegistries.ITEM.stream()
                            .noneMatch(item -> item.builtInRegistryHolder().is(tag));
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect AgriTech range module tag", failure);
        }
    }

    private void forceMachine(String label, String id) {
        var actions = ForceCraftFixture.actions(id, plan.minecraft);
        if (actions.isEmpty()) return;
        for (var action : actions) {
            String name = label + "-" + action.target();
            steps.add(new Step(name + "-pick", () -> Client.click(containerScreen(), playerSource(action.playerSlot())),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(action.input())), 6, () -> {}));
            steps.add(new Step(name + "-insert",
                    () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(action.target())),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && action.delivered(mc.player.containerMenu, mc.player, Client::item), 9, () -> {}));
        }
        steps.add(new Step(label + "-verify", () -> server(p -> require(
                ForceCraftFixture.complete(id, plan.minecraft, p.containerMenu, p, Client::item),
                "Incomplete ForceCraft machine transfer " + label)),
                () -> ForceCraftFixture.complete(id, plan.minecraft, mc.player.containerMenu, mc.player, Client::item),
                10, () -> capture(label + "-active", id)));
    }

    private void forceGuide(String id) {
        String name = ForceCraftFixture.GUIDE;
        steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(ForceCraftFixture.TOME)), 6, () -> {}));
        steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(10)),
                () -> mc.player.containerMenu.getSlot(10).getItem().is(Client.item(ForceCraftFixture.TOME))
                        && mc.player.containerMenu.getCarried().isEmpty(), 10, () -> {}));
        steps.add(new Step(name + "-open", () -> Client.click(containerScreen(), 129, 22),
                () -> Boolean.TRUE.equals(ForceCraftFixture.guide(containerScreen(), "guideShown")), 9, () -> capture(name, id)));
        steps.add(new Step(name + "-entry", () -> Client.click(containerScreen(), 3, 165),
                () -> ((Number) ForceCraftFixture.guide(containerScreen(), "selectedEntry")).intValue() == 0,
                6, () -> capture(name + "-entry", id)));
        steps.add(new Step(name + "-exit", () -> Client.click(containerScreen(), 176, 31),
                () -> Boolean.FALSE.equals(ForceCraftFixture.guide(containerScreen(), "guideShown"))
                        && mc.player.containerMenu.getCarried().isEmpty(), 7, () -> server(p -> require(
                        p.containerMenu.getSlot(10).getItem().is(Client.item(ForceCraftFixture.TOME))
                        && p.getInventory().getItem(9).isEmpty() && p.containerMenu.getCarried().isEmpty(),
                        "ForceCraft guide changed inventory"))));
    }

    private void forceCard(String name, String id) {
        steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 3, 5, () -> {}));
        steps.add(new Step(name + "-sample", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> mc.player.containerMenu.getCarried().getCount() == 3 && mc.player.containerMenu.getSlot(0).hasItem(),
                7, () -> {}));
        steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> ForceCraftFixture.edited(mc.player.containerMenu, mc.player), 7, () -> {}));
        steps.add(new Step(name + "-record", () -> Client.click(containerScreen(), 160, 17),
                () -> true, 10, () -> {}));
        close(name + "-save", false);
        steps.add(new Step(name + "-resneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step(name + "-reopen", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && ForceCraftFixture.edited(view.getMenu(), mc.player),
                12, () -> {
                    mc.options.keyShift.setDown(false);
                    capture(name + "-loaded", id);
                }));
        steps.add(new Step(name + "-verify", () -> server(p -> require(ForceCraftFixture.edited(p.containerMenu, p),
                "ForceCraft card recipe or original logs changed on reopen")), () -> true, 5, () -> {}));
    }

    private void editTheurgy(String name, String id) {
        var editor = TheurgyFixture.of(name, plan.minecraft);
        steps.add(new Step(name + "-mode", () -> Client.click(containerScreen(), editor.modeX(), editor.modeY()),
                () -> editor.switched(mc.player.containerMenu), 7, () -> {}));
        for (String action : List.of("take", "sample", "return")) {
            boolean sample = action.equals("sample");
            boolean release = action.equals("return");
            var target = (java.util.function.Supplier<net.minecraft.world.inventory.Slot>) () -> sample
                    ? TheurgyFixture.reference(mc.player.containerMenu) : TheurgyFixture.source(mc.player.containerMenu);
            steps.add(new Step(name + "-" + action + "-aim", () -> {
                var slot = target.get();
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == target.get(), 5, () -> {}));
            steps.add(new Step(name + "-" + action, () -> Client.click(containerScreen(), target.get()),
                    () -> mc.player.containerMenu.getCarried().getCount() == (release ? 0 : 3)
                            && (!sample || TheurgyFixture.sampled(mc.player.containerMenu)), 6, () -> {}));
        }
        if (!editor.list()) steps.add(new Step(name + "-rule",
                () -> Client.click(containerScreen(), editor.addX(), 31),
                () -> editor.hasRule(mc.player.containerMenu), 8, () -> {}));
        steps.add(new Step(name + "-authority", () -> server(p -> require(editor.saved(p.containerMenu, p),
                "Filter edit did not reach its server menu")), () -> true, 4, () -> {}));
        steps.add(new Step(name + "-confirm", () -> Client.click(containerScreen(), editor.confirmX(), editor.modeY()),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 9, () -> {}));
        steps.add(new Step(name + "-reopen", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && editor.saved(view.getMenu(), mc.player),
                12, () -> capture(name + "-loaded", id)));
        steps.add(new Step(name + "-saved", () -> server(p -> require(editor.saved(p.containerMenu, p),
                "Filter changes were lost on reopen")), () -> true, 4, () -> {}));
    }

    private void ghostFilter(String name, String id) {
        boolean laser = LaserFixture.FILTER.equals(name);
        int source = laser ? 15 : 9;
        int sample = laser ? 0 : 36;
        for (boolean set : new boolean[]{true, false}) {
            String label = name + (set ? "-sample" : "-clear");
            // The original checks the previous frame's hoveredSlot before delegating player clicks.
            steps.add(new Step(label + "-inventory", () -> {
                var screen = containerScreen();
                var slot = mc.player.containerMenu.getSlot(source);
                pointer(mc, screen, (int) screenField(screen, "leftPos") + slot.x + 8,
                        (int) screenField(screen, "topPos") + slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(source), 6, () -> {}));
            steps.add(new Step(label + "-cursor", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(source)),
                    () -> mc.player.containerMenu.getCarried().getCount() == (set ? 3 : 0), 5, () -> {}));
            steps.add(new Step(label + "-aim", () -> {
                var screen = containerScreen();
                var slot = mc.player.containerMenu.getSlot(sample);
                pointer(mc, screen, (int) screenField(screen, "leftPos") + slot.x + 8,
                        (int) screenField(screen, "topPos") + slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(sample), 6, () -> {}));
            steps.add(new Step(label, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(sample)),
                    () -> (laser ? LaserFixture.sample(mc.player.containerMenu, set) : GadgetFixture.filterState(mc.player.containerMenu, set))
                            && mc.player.containerMenu.getCarried().getCount() == (set ? 3 : 0),
                    7, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require((laser ? LaserFixture.sample(p.containerMenu, set)
                    : GadgetFixture.filterState(p.containerMenu, set))
                    && p.containerMenu.getCarried().getCount() == (set ? 3 : 0), "Wrong sample or cursor")), () -> true, 4, () -> {}));
        }
    }

    private void direTool(String id) {
        // ToolSettingContainer uses an InvWrapper in 1.21.1. Menu slot zero is player slot 9 on both releases.
        java.util.function.Supplier<Slot> tool = () -> containerScreen().getMenu().slots.get(0);
        steps.add(new Step("dire-tool-select", () -> {
            var slot = tool.get();
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot") == tool.get(), 7, () -> {}));
        steps.add(new Step("dire-tool-upgraded", () -> Client.click(containerScreen(), tool.get()),
                () -> DireFixture.state(containerScreen(), "toolSlot", 9) && DireFixture.upgraded(mc.player, true, false),
                7, () -> capture("dire-tool-upgraded", id)));
        steps.add(new Step("dire-tool-hover", () -> Client.hover(mc, containerScreen(), 13, 33),
                () -> screenField(containerScreen(), "hoveredSlot") == null, 5, () -> {}));
        steps.add(new Step("dire-tool-disabled", () -> Client.click(containerScreen(), 13, 33),
                () -> DireFixture.upgraded(mc.player, false, false), 7, () -> capture("dire-tool-disabled", id)));
        steps.add(new Step("dire-tool-options", () -> Client.click(containerScreen(), 13, 33, 1),
                () -> !DireFixture.state(containerScreen(), "shownAbilityButton", null), 6, () -> {}));
        steps.add(new Step("dire-tool-listen", () -> Client.click(containerScreen(), 156, 15),
                () -> DireFixture.state(containerScreen(), "bindingEnabled", true), 6, () -> {}));
        steps.add(new Step("dire-tool-bound", () -> DireFixture.bind(containerScreen(), plan.minecraft),
                () -> DireFixture.state(containerScreen(), "bindingEnabled", false)
                        && DireFixture.upgraded(mc.player, false, true), 7, () -> capture("dire-tool-bound", id)));
        steps.add(new Step("dire-tool-authority", () -> server(p -> require(DireFixture.upgraded(p, false, true),
                "Wrong tool or missing ability binding")), () -> true, 5, () -> {}));
    }

    private void direControls(String name, String id) {
        if (name.equals(DireFixture.BREAKER)) {
            steps.add(new Step("dire-breaker-crouch", () -> Client.click(containerScreen(), 15, 25),
                    () -> DireFixture.state(containerScreen(), "sneaking", true), 6, () -> {}));
            steps.add(new Step("dire-breaker-settings", () -> Client.click(containerScreen(), 123, 43),
                    () -> DireFixture.state(containerScreen(), "direction", 1), 7,
                    () -> capture("dire-breaker-settings", id)));
            steps.add(new Step("dire-breaker-authority", () -> server(p ->
                    require(DireFixture.breaker(p.containerMenu), "Breaker settings lost")), () -> true, 5, () -> {}));
        }
        if (name.equals(DireFixture.HOLDER)) {
            for (boolean send : new boolean[]{true, false}) {
                String frame = send ? "dire-holder-sent" : "dire-holder-restored";
                steps.add(new Step(frame, () -> Client.click(containerScreen(), send ? 141 : 33, 89),
                        () -> DireFixture.sent(mc.player.containerMenu, mc.player, send), 9, () -> capture(frame, id)));
                steps.add(new Step(frame + "-authority", () -> server(p ->
                        require(DireFixture.sent(p.containerMenu, p, send), "Transfer lost")), () -> true, 5, () -> {}));
            }
        }
        if (!name.equals(DireFixture.SENSOR)) return;
        for (boolean set : new boolean[]{true, false}) {
            int target = set ? 9 : 0;
            String step = set ? "dire-sensor-pickup" : "dire-sensor-sample";
            steps.add(new Step(step + "-aim", () -> {
                var slot = mc.player.containerMenu.getSlot(target);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(target), 5, () -> {}));
            steps.add(new Step(step, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(target)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 3
                            && (set || DireFixture.stairs(mc.player.containerMenu.getSlot(0).getItem(), 1)), 7, () -> {}));
        }
        steps.add(new Step("dire-sensor-return-aim", () -> {
            var slot = mc.player.containerMenu.getSlot(9);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(9), 5, () -> {}));
        steps.add(new Step("dire-sensor-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && DireFixture.sensor(mc.player.containerMenu, mc.player), 6, () -> {}));
        steps.add(new Step("dire-sensor-state-aim", () -> Client.hover(mc, containerScreen(), 16, 62),
                () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(0), 5, () -> {}));
        steps.add(new Step("dire-sensor-states", () -> Client.click(containerScreen(), 16, 62, 1),
                () -> DireFixture.state(containerScreen(), "showBlockStates", true), 8, () -> capture("dire-sensor-states", id)));
        steps.add(new Step("dire-sensor-authority", () -> server(p -> require(DireFixture.sensor(p.containerMenu, p),
                "Sensor consumed the sample")), () -> true, 5, () -> {}));
    }

    private void pneumaticHelmet() {
        steps.add(new Step("pnc-helmet-equip", () -> server(p ->
                PneumaticWork.equip(p, Client.item(PneumaticWork.HELMET))),
                () -> PneumaticWork.wearing(mc.player, Client.item(PneumaticWork.HELMET)), 15, () -> {}));
        steps.add(new Step(PneumaticWork.ARMOR, PneumaticWork::openHelmet, () -> Client.screen(mc) != null
                && Client.screen(mc).getClass().getName().equals(PneumaticWork.ARMOR_SCREEN),
                8, () -> captureStandalone(PneumaticWork.ARMOR, PneumaticWork.HELMET)));
        steps.add(new Step("pnc-helmet-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu
                        && PneumaticWork.wearing(mc.player, Client.item(PneumaticWork.HELMET)), 7, () -> {}));
    }

    private void pneumaticPages(String name, String id) {
        PneumaticWork.controls(name, plan.minecraft, (label, start, ready, ticks, finish) ->
                steps.add(new Step(label, start, ready, ticks, finish)), this::containerScreen, (x, y, click) -> {
            pointer(mc, containerScreen(), x, y);
            if (click) Client.clickAbsolute(containerScreen(), x, y);
        }, label -> capture(label, id));
        if (name.equals(PneumaticWork.PUZZLE)) {
            steps.add(new Step(PneumaticWork.BOARD, () -> Client.click(containerScreen(), 140, 117),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                            && screen.getMenu() == mc.player.containerMenu && screen.getMenu().slots.size() == 35
                            && PneumaticWork.playing(mc.level.getBlockEntity(origin), true), 12, () -> {
                capture(PneumaticWork.BOARD, id);
                server(p -> require(PneumaticWork.playing(Client.level(p).getBlockEntity(origin), true),
                        "Missing server practice board"));
            }));
            // Closing the practice puzzle schedules a fresh security-station menu on the server.
            steps.add(new Step(PneumaticWork.RETURN, () -> containerScreen().onClose(),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                            && screen.getMenu() == mc.player.containerMenu
                            && screen.getClass().getSimpleName().equals("SecurityStationInventoryScreen"),
                    9, () -> capture(PneumaticWork.RETURN, id)));
        }
    }

    private void pneumaticPickers(String id) {
        var owner = new AbstractContainerScreen<?>[1];
        for (boolean fluid : new boolean[]{false, true}) {
            String name = fluid ? "pnc-fluid-" : "pnc-item-";
            steps.add(new Step(name + "open", () -> {
                owner[0] = containerScreen();
                // 6.0.23 reads the creative display lists as-is. The stock comparison
                // needs the same populated catalog as after opening Creative once.
                if (!fluid && plan.minecraft.equals("1.20.1"))
                    net.minecraft.world.item.CreativeModeTabs.tryRebuildTabContents(mc.level.enabledFeatures(),
                            mc.player.canUseGameMasterBlocks(), mc.level.registryAccess());
                Client.click(owner[0], 16, fluid ? 109 : 37);
            }, () -> PneumaticTools.picker(Client.screen(mc), fluid), 6, () -> {}));
            steps.add(new Step(name + "picker", () -> {
                var dialog = Client.screen(mc);
                Client.clickAbsolute(dialog, dialog.width / 2 - 88 + 16, dialog.height / 2 - (fluid ? 83 : 88) + 60);
            }, () -> PneumaticTools.selected(Client.screen(mc), fluid), 6, () -> {
                if (!fluid) capture(name + "picker", id);
                else {
                    var menu = owner[0].getMenu();
                    frames.put(name + "picker", new Frame(id, Client.screen(mc).getClass().getName(),
                            BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame(name + "picker");
                }
            }));
            steps.add(new Step(name + "filtered", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == owner[0] && mc.player.containerMenu == owner[0].getMenu()
                            && PneumaticTools.filtered(mc.player.containerMenu, fluid),
                    12, () -> capture(name + "filtered", id)));
        }
        steps.add(new Step("pnc-filters-readback", () -> server(p -> require(
                PneumaticTools.filtered(p.containerMenu, true), "Frame lost item or fluid filter")), () -> true, 5, () -> {}));
    }

    private void pneumaticControls(String name, String id) {
        steps.add(new Step(name + "-upgrades", () -> Client.click(containerScreen(), 136, 87),
                () -> PneumaticFixture.configured(mc.player.containerMenu, plan.minecraft, 0),
                6, () -> capture(name + "-upgrades", id)));
        steps.add(new Step(name + "-tab-hover", () -> Client.hover(mc, containerScreen(), -8, 33),
                () -> true, 6, () -> {}));
        steps.add(new Step(name + "-tab", () -> Client.click(containerScreen(), -8, 33),
                () -> PneumaticFixture.expanded(containerScreen()), 7, () -> {}));
        steps.add(new Step(name + "-mode-hover", () -> Client.hover(mc, containerScreen(), -59, 59),
                () -> true, 6, () -> {}));
        steps.add(new Step(name + "-redstone", () -> Client.click(containerScreen(), -59, 59),
                () -> PneumaticFixture.configured(mc.player.containerMenu, plan.minecraft, 1), 8, () -> {
            capture(name + "-redstone", id);
            server(p -> require(PneumaticFixture.configured(p.containerMenu, plan.minecraft, 1),
                    "Charging Station lost the selected mode"));
        }));
    }

    private void logisticsNode(String name, String id) {
        steps.add(new Step(name + "-network", () -> {}, () -> LogisticsFixture.listed(containerScreen()),
                6, () -> capture(name + "-network", id)));
        steps.add(new Step(name + "-assign", () -> Client.click(containerScreen(), 45,
                LogisticsFixture.networkRow(plan.minecraft)), () -> LogisticsFixture.assigned(mc.player.containerMenu),
                9, () -> {}));
        steps.add(new Step(name + "-channel", () -> Client.click(containerScreen(), 47, 28),
                () -> LogisticsFixture.channel(mc.player.containerMenu), 9, () -> {
            capture(name + "-assigned", id);
            server(p -> require(LogisticsFixture.assigned(p.containerMenu) && LogisticsFixture.channel(p.containerMenu),
                    "Network or channel selection failed on server"));
        }));
        logisticsSettings(name, id);
    }

    private void logisticsSettings(String name, String id) {
        steps.add(new Step(name + "-settings", () -> Client.click(containerScreen(), 222, 187),
                () -> LogisticsFixture.settings(containerScreen()), 6, () -> capture(name + "-settings", id)));
        steps.add(new Step(name + "-cancel", () -> Client.click(containerScreen(), 201, 85),
                () -> !LogisticsFixture.settings(containerScreen()), 6, () -> {}));
    }

    private void logisticsControls(String name, String id) {
        boolean filter = name.equals(LogisticsFixture.FILTER);
        boolean clipboard = name.equals(LogisticsFixture.CLIPBOARD);
        if (clipboard) {
            steps.add(new Step(name + "-channel", () -> Client.click(containerScreen(), 47, 28),
                    () -> LogisticsFixture.channel(mc.player.containerMenu), 9, () -> {}));
        } else {
            steps.add(new Step(name + "-pick", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 3, 5, () -> {}));
            steps.add(new Step(name + "-sample", () -> Client.click(containerScreen(), 16, filter ? 42 : 49),
                    () -> mc.player.containerMenu.getCarried().getCount() == 3
                            && LogisticsFixture.sample(mc.player.containerMenu, name), 9, () -> {}));
            steps.add(new Step(name + "-restore", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        }
        steps.add(new Step(name + "-edit", () -> Client.click(containerScreen(),
                clipboard ? 23 : 144, filter ? 12 : clipboard ? 10 : 28),
                () -> LogisticsFixture.toggled(mc.player.containerMenu, name), 9, () -> {
            capture(name + "-configured", id);
            server(p -> require(LogisticsFixture.saved(p, p.containerMenu, name), "Logistics edit failed for " + name));
        }));
        if (clipboard) logisticsSettings(name, id);
    }

    private void transferLabelControls(String name, String id) {
        // The plan is scheduled before mod item registration completes.
        java.util.function.Supplier<net.minecraft.world.item.Item> item = () -> Client.item(TransferLabelFixture.item(name));
        int count = TransferLabelFixture.count(name);
        steps.add(new Step(name + "-rule", () -> Client.click(containerScreen(), 22, 73),
                () -> TransferLabelFixture.whitelist(mc.player.containerMenu), 8, () -> {}));
        steps.add(new Step(name + "-mode", () -> {
            var screen = containerScreen();
            int x = (int) screenField(screen, "leftPos") + 23, y = (int) screenField(screen, "topPos") + 38;
            pointer(mc, screen, x, y);
            try {
                screen.getClass().getMethod("mouseScrolled", double.class, double.class, double.class, double.class)
                        .invoke(screen, (double) x, (double) y, 0d, -1d);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot scroll Transfer Labels", failure);
            }
        }, () -> TransferLabelFixture.regulating(mc.player.containerMenu), 8, () -> {}));
        steps.add(new Step(name + "-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == count, 4, () -> {}));
        steps.add(new Step(name + "-sample", () -> Client.click(containerScreen(), 52, 29),
                () -> mc.player.containerMenu.getCarried().getCount() == count
                        && TransferLabelFixture.sampled(mc.player.containerMenu, name), 8, () -> {}));
        steps.add(new Step(name + "-restore", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 4, () -> {}));
        steps.add(new Step(name + "-take-label", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().getCount() == 1, 4, () -> {}));
        steps.add(new Step(name + "-upgrade-aim", () -> {
            var slot = mc.player.containerMenu.getSlot(TransferLabelFixture.upgrade(name));
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot")
                == mc.player.containerMenu.getSlot(TransferLabelFixture.upgrade(name)), 6, () -> {
            var menu = mc.player.containerMenu;
            var slot = menu.getSlot(TransferLabelFixture.upgrade(name));
            require(menu.getCarried().is(item.get()), "Unexpected spare label " + menu.getCarried());
            require(slot.mayPlace(menu.getCarried()),
                    "Label refused by upgrade slot " + slot.index + " at " + slot.x + "," + slot.y
                            + ", carried " + menu.getCarried());
        }));
        steps.add(new Step(name + "-upgrade", () -> {
            var menu = mc.player.containerMenu;
            var slot = menu.getSlot(TransferLabelFixture.upgrade(name));
            Client.click(containerScreen(), slot);
        }, () -> mc.player.containerMenu.getCarried().isEmpty()
                        && TransferLabelFixture.upgraded(mc.player.containerMenu, name, item.get()), 9, () -> {
            capture(name + "-configured", id);
            server(p -> require(TransferLabelFixture.configured(p, p.containerMenu, name, item.get()),
                    "Failed to save label settings or return the sample"));
        }));
    }

    private void classicProvider(String id) {
        steps.add(new Step("classic-provider-leave", () -> Client.click(containerScreen(), 14, 60),
                () -> true, 6, () -> {}));
        steps.add(new Step("classic-provider-pick", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 3, 5, () -> {}));
        steps.add(new Step("classic-provider-set", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().getCount() == 3
                        && ClassicPipeFixture.sampled(mc.player.containerMenu), 5, () -> {}));
        steps.add(new Step("classic-provider-sample", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 7, () -> {
            capture("classic-provider-sample", id);
            server(p -> require(ClassicPipeFixture.provider(p, Client.level(p), origin, p.containerMenu),
                    "Expected Leave One, one sample and three original coal"));
        }));
    }

    private void classicRequest(String id) {
        var original = new java.util.concurrent.atomic.AtomicReference<AbstractContainerScreen<?>>();
        steps.add(new Step("classic-request-sort", () -> {
            original.set(containerScreen());
            Client.click(containerScreen(), 140, 205);
        }, () -> ClassicPipeFixture.ascending(mc.player.containerMenu), 7, () -> {}));
        steps.add(new Step("classic-request-updated", () -> server(p -> ClassicPipeFixture.restock(Client.level(p), origin)),
                () -> ClassicPipeFixture.listed(mc.player.containerMenu, 17), 7,
                () -> capture("classic-request-updated", id)));
        steps.add(new Step("classic-request-open", () -> Client.click(containerScreen(), 16, 44),
                () -> ClassicPipeFixture.amount(Client.screen(mc), 1), 7, () -> {}));
        steps.add(new Step("classic-request-amount", () -> classicAmount(106, 30),
                () -> ClassicPipeFixture.amount(Client.screen(mc), 2), 7, () -> captureMenuDialog("classic-request-amount", id)));
        steps.add(new Step("classic-request-return", () -> classicAmount(45, 80),
                () -> Client.screen(mc) == original.get() && ClassicPipeFixture.ascending(mc.player.containerMenu)
                        && ClassicPipeFixture.listed(mc.player.containerMenu, 17),
                7, () -> capture("classic-request-return", id)));
        steps.add(new Step("classic-request-one", () -> Client.click(containerScreen(), 16, 44,
                com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT),
                () -> ClassicPipeFixture.listed(mc.player.containerMenu, 16), 14, () -> {
            capture("classic-request-one", id);
            server(p -> require(ClassicPipeFixture.stock(Client.level(p), origin, 16), "Expected one ingot extracted"));
        }));
        steps.add(new Step("classic-request-stock", () -> server(p ->
                ClassicPipeFixture.colours(Client.level(p), origin, Client::item)),
                () -> ClassicPipeFixture.page(mc.player.containerMenu, "", 0, 1, 72),
                12, () -> capture("classic-request-stock", id)));
        steps.add(new Step("classic-request-next", () -> Client.click(containerScreen(), 140, 184),
                () -> ClassicPipeFixture.page(mc.player.containerMenu, "", 1, 1, 1)
                        && ClassicPipeFixture.listed(mc.player.containerMenu, 16),
                7, () -> capture("classic-request-next", id)));
        boolean classic = CreativeInput.classic(plan.minecraft);
        steps.add(new Step("classic-request-page", () -> {
            Client.click(containerScreen(), 40, 26);
            CreativeInput.type(containerScreen(), "e", classic);
        // The publisher divides the filtered count by 72 and leaves page two blank.
        }, () -> ClassicPipeFixture.page(mc.player.containerMenu, "e", 1, 1, 0),
                7, () -> capture("classic-request-page", id)));
        steps.add(new Step("classic-request-search", () -> ClassicPipeFixture.findCarpet(containerScreen(), classic),
                () -> ClassicPipeFixture.carpet(mc.player.containerMenu, 4),
                7, () -> capture("classic-request-search", id)));
        steps.add(new Step("classic-request-filtered", () -> Client.click(containerScreen(), 16, 44,
                com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT),
                () -> ClassicPipeFixture.carpet(mc.player.containerMenu, 3), 14, () -> {
            capture("classic-request-filtered", id);
            server(p -> require(ClassicPipeFixture.withdrawn(Client.level(p), origin), "Wrong filtered stock"));
        }));
    }

    private void classicAmount(int x, int y) {
        var screen = Client.screen(mc);
        Client.clickAbsolute(screen, (screen.width - 176) / 2 + x, (screen.height - 96) / 2 + y);
    }

    private void laserSetting(int x, int y) {
        var screen = Client.screen(mc);
        Client.clickAbsolute(screen, (screen.width - 176) / 2 + x, (screen.height - 181) / 2 + y);
    }

    private void laserFilterPages(String name, String id, LaserPages pages) {
        // The original starts with row nine under the pointer and tests its
        // last rendered hover before checking the actual field coordinates.
        steps.add(new Step(name + "-aim-field", () -> Client.hover(mc, containerScreen(), 30, 31),
                () -> (int) screenField(containerScreen(), "overSlot") == -1, 5, () -> {}));
        for (var action : LaserPages.Action.values()) {
            // A stale selection on the original can index beyond the short
            // last page. Observe it, then use the buttons and a fresh selection.
            if (action == LaserPages.Action.STALE_REMOVE || action.wheel()) continue;
            steps.add(new Step(name + "-" + action, () -> {
                var view = containerScreen();
                if (action == LaserPages.Action.ENTER) pages.type(view, plan.minecraft);
                else if (action.pointer()) Client.hover(mc, view, action.x, action.y);
                else Client.click(view, action.x, action.y);
            }, () -> pages.ready(action, containerScreen(), false), 5, () -> {
                if (action.frame != null) capture(name + "-" + action.frame, id);
            }));
        }
        close(name + "-edited", false);
        steps.add(new Step(name + "-saved", () -> server(p -> require(pages.saved(p.getMainHandItem()),
                "LaserIO did not save the selected filter row")), () -> true, 4, () -> {}));
        steps.add(new Step(name + "-reopen", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && pages.ready(LaserPages.Action.REMOVE, view, false), 6, () -> capture(name + "-reopen", id)));
    }

    private void laserCount(String id) {
        String name = LaserFixture.COUNT;
        for (int i = 0; i < 4; i++) {
            int index = i % 2 == 0 ? 15 : 0;
            steps.add(new Step(name + "-point-" + i, () -> {
                var slot = mc.player.containerMenu.getSlot(index);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(index), 5, () -> {}));
            if (i == 3) break;
            int carried = i < 2 ? 3 : 0;
            steps.add(new Step(name + "-copy-" + i, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(index)),
                    () -> mc.player.containerMenu.getCarried().getCount() == carried, 5, () -> {}));
        }
        // On NeoForge the publisher reads horizontal delta for the wheel.
        // Use the equivalent visible controls as the quantity reference.
        for (int amount : new int[]{3, 6, 4}) {
            String frame = name + (amount == 3 ? "-sample" : amount == 6 ? "-raise" : "-lower");
            int start = amount == 4 ? 6 : 3;
            int delta = Integer.signum(amount - start);
            for (int value = start; value != amount; value += delta) {
                int expected = value + delta;
                steps.add(new Step(frame + "-" + expected, () -> {
                    var slot = mc.player.containerMenu.getSlot(0);
                    Client.click(containerScreen(), slot.x + 8, slot.y + 8, amount > start ? 0 : 1);
                }, () -> LaserFixture.counted(mc.player.containerMenu, mc.player, expected), 4, () -> {}));
            }
            steps.add(new Step(frame, () -> server(p -> require(LaserFixture.counted(p.containerMenu, p, amount),
                    "Wrong counting filter quantity or real coal stack")), () -> LaserFixture.counted(mc.player.containerMenu, mc.player, amount),
                    5, () -> capture(frame, id)));
        }
    }

    private void laserHolder(String id) {
        steps.add(new Step("laser-holder-seed", () -> server(p -> LaserFixture.supplyHolder(p,
                Client.item(LaserFixture.HOLDER_ID), Client.item(LaserFixture.EXTRA_ID))),
                () -> mc.player.getInventory().getItem(12).is(Client.item(LaserFixture.HOLDER_ID)), 6, () -> {}));
        steps.add(new Step("laser-node-holder", () -> Client.click(containerScreen(), 158, 10),
                () -> laserHolderState(2), 8, () -> capture("laser-node-holder", id)));
        for (int left : new int[]{1, 2}) {
            String frame = left == 1 ? "laser-node-removed" : "laser-node-restored";
            steps.add(new Step(frame, () -> {
                var slot = mc.player.containerMenu.getSlot(10);
                Client.click(containerScreen(), slot.x + 8, slot.y + 8, left == 1 ? 1 : 0);
            }, () -> laserHolderState(left), 6, () -> capture(frame, id)));
        }
        steps.add(new Step("laser-holder-source", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(28)),
                () -> laserHolderState(2) && mc.player.getInventory().getItem(12).is(Client.item(LaserFixture.HOLDER_ID)), 5,
                () -> server(p -> require(LaserFixture.holder(p.containerMenu, p.containerMenu.getCarried(),
                        Client.item(LaserFixture.EXTRA_ID), 2) && p.getInventory().getItem(12).is(Client.item(LaserFixture.HOLDER_ID)),
                        "Card holder or card count changed"))));
    }

    private boolean laserHolderState(int count) {
        var menu = mc.player.containerMenu;
        return LaserFixture.holder(menu, menu.getCarried(), Client.item(LaserFixture.EXTRA_ID), count);
    }

    private void laserNode(String id) {
        steps.add(new Step("laser-node-east", () -> Client.click(containerScreen(), 158, 10),
                () -> LaserFixture.side(mc.player.containerMenu, 5), 8, () -> capture("laser-node-east", id)));
        steps.add(new Step("laser-node-settings", () -> Client.click(containerScreen(), 163, 33),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals(LaserFixture.SETTINGS),
                8, () -> captureMenuDialog("laser-node-settings", id)));
        steps.add(new Step("laser-node-red", () -> laserSetting(70, 52), () -> true, 6, () -> {}));
        steps.add(new Step("laser-node-apply", () -> laserSetting(48, 160), () -> true, 9,
                () -> captureMenuDialog("laser-node-apply", id)));
        steps.add(new Step("laser-node-authority", () -> server(p ->
                require(LaserFixture.color(p.containerMenu), "Laser color not applied")), () -> true, 5, () -> {}));
        steps.add(new Step("laser-node-north", () -> laserSetting(74, 10),
                () -> LaserFixture.side(mc.player.containerMenu, 2), 9, () -> capture("laser-node-north", id)));
        steps.add(new Step("laser-node-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(25)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(LaserFixture.CARD_ID)), 6, () -> {}));
        steps.add(new Step("laser-node-installed", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(0).hasItem(),
                8, () -> capture("laser-node-installed", id)));
        steps.add(new Step("laser-node-hover", () -> Client.hover(mc, containerScreen(), 70, 40),
                () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(0), 6, () -> {}));
        steps.add(new Step("laser-node-card", () -> Client.click(containerScreen(), 70, 40, 1),
                () -> mc.player.containerMenu.getClass().getSimpleName().equals("CardItemContainer"),
                8, () -> capture("laser-node-card", id)));
        steps.add(new Step("laser-node-extract", () -> Client.click(containerScreen(), 13, 13),
                () -> LaserFixture.changed(LaserFixture.CARD, containerScreen()), 6, () -> {}));
        steps.add(new Step("laser-node-return", () -> Client.click(containerScreen(), -12, 10),
                () -> LaserFixture.side(mc.player.containerMenu, 2)
                        && LaserFixture.saved(LaserFixture.CARD, mc.player.containerMenu.getSlot(0).getItem()),
                9, () -> capture("laser-node-return", id)));
        steps.add(new Step("laser-node-return-server", () -> server(p -> require(LaserFixture.side(p.containerMenu, 2)
                && LaserFixture.color(p.containerMenu) && LaserFixture.saved(LaserFixture.CARD, p.containerMenu.getSlot(0).getItem())
                && p.getInventory().getItem(9).isEmpty(), "Incorrect returned card")), () -> true, 5, () -> {}));
        steps.add(new Step("laser-cloner-target", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(26)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(LaserFixture.CARD_ID)), 6, () -> {}));
        steps.add(new Step("laser-cloner-installed", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(1).hasItem()
                        && !LaserFixture.saved(LaserFixture.CARD, mc.player.containerMenu.getSlot(1).getItem()), 6, () -> {}));
        steps.add(new Step("laser-cloner-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(27)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(LaserFixture.CLONER_ID)), 6, () -> {}));
        for (boolean paste : new boolean[]{false, true}) {
            String frame = paste ? "laser-node-paste" : "laser-node-copy";
            int index = paste ? 1 : 0;
            steps.add(new Step(frame + "-hover", () -> {
                var slot = mc.player.containerMenu.getSlot(index);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(index), 6, () -> {}));
            steps.add(new Step(frame, () -> {
                var slot = mc.player.containerMenu.getSlot(index);
                Client.click(containerScreen(), slot.x + 8, slot.y + 8, paste ? 1 : 0);
            }, () -> LaserFixture.copied(mc.player.containerMenu, mc.player.containerMenu.getCarried(), paste),
                    8, () -> capture(frame, id)));
            steps.add(new Step(frame + "-server", () -> server(p -> require(LaserFixture.copied(p.containerMenu,
                    p.containerMenu.getCarried(), paste) && p.getInventory().getItem(11).isEmpty(), frame)), () -> true, 5, () -> {}));
        }
        steps.add(new Step("laser-cloner-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(27)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && LaserFixture.copied(mc.player.containerMenu, mc.player.getInventory().getItem(11), true),
                6, () -> {}));
        steps.add(new Step("laser-cloner-server", () -> server(p -> require(LaserFixture.conserved(p, p.containerMenu),
                "Lost or duplicated card or cloner")), () -> true, 5, () -> {}));
        laserHolder(id);
    }

    private void gadgetControls(String name, String id) {
        boolean table = name.equals(GadgetFixture.TABLE);
        // The 1.x modification table wraps its 36 player cells in SlotItemHandler.
        steps.add(new Step(name + "-take", () -> Client.click(containerScreen(),
                        table ? mc.player.containerMenu.getSlot(1) : playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(table ? GadgetFixture.LASER : GadgetFixture.COPY)),
                6, () -> {}));
        steps.add(new Step(name + "-loaded", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(0).hasItem(),
                7, () -> capture(name + "-loaded", id)));
        if (name.equals(GadgetFixture.TEMPLATE)) {
            for (boolean materials : new boolean[]{true, false}) {
                String label = name + (materials ? "-materials" : "-preview");
                steps.add(new Step(label, () -> Client.click(containerScreen(), 190, 92),
                        () -> GadgetFixture.materials(containerScreen()) == materials, 6, () -> capture(label, id)));
            }
            steps.add(new Step(name + "-blank", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item("buildinggadgets2:template")), 5, () -> {}));
            steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(1).hasItem(), 6, () -> {}));
            steps.add(new Step(name + "-type", () -> {
                Client.click(containerScreen(), 35, 0);
                EnderIoFixture.typeName(containerScreen(), GadgetFixture.EDIT);
            }, () -> GadgetFixture.typed(containerScreen()), 6, () -> {}));
            steps.add(new Step(name + "-saved", () -> Client.click(containerScreen(), 190, 22),
                    () -> GadgetFixture.saved(mc.player.containerMenu), 8, () -> capture(name + "-saved", id)));
            steps.add(new Step(name + "-authority", () -> server(p -> require(GadgetFixture.saved(p.containerMenu),
                    "Missing saved template name")), () -> true, 5, () -> {}));
            new TemplateTransfer(plan.minecraft) {
                @Override protected net.minecraft.client.gui.screens.Screen inputScreen() { return containerScreen(); }
                @Override protected Object manager() { return containerScreen(); }
                @Override protected double[] pointerAt(int x, int y) {
                    Client.hover(mc, containerScreen(), x, y);
                    return new double[]{(int) screenField(containerScreen(), "leftPos") + x,
                            (int) screenField(containerScreen(), "topPos") + y};
                }
                @Override protected AbstractContainerMenu menu() { return mc.player.containerMenu; }
                @Override protected void inventory(int index) { Client.click(containerScreen(), playerSource(index)); }
                @Override protected void device(int slot) { Client.click(containerScreen(), menu().getSlot(slot)); }
                @Override protected void button(int y) { Client.click(containerScreen(), 190, y); }
                @Override protected void schedule(String step, Runnable start, BooleanSupplier done, boolean shot) {
                    steps.add(new Step(step, start, done, 8, () -> { if (shot) capture(step, id); }));
                }
            }.addSteps();
            steps.add(new Step(name + "-copied", () -> server(p -> require(
                    TemplateTransfer.conserved(p.containerMenu, p, Client.level(p)), "Missing or altered template data")),
                    () -> pending.isDone(), 7, () -> {}));
            return;
        }
        steps.add(new Step(name + "-card", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(2)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(GadgetFixture.CARD)), 6, () -> {}));
        steps.add(new Step(name + "-installed", () -> Client.click(containerScreen(), 80, 40),
                () -> mc.player.containerMenu.getCarried().isEmpty() && GadgetFixture.upgraded(mc.player.containerMenu, true),
                8, () -> capture(name + "-installed", id)));
        steps.add(new Step(name + "-hover", () -> {
            var s = containerScreen();
            pointer(mc, s, (int) screenField(s, "leftPos") + 12, (int) screenField(s, "topPos") + 18);
        }, () -> GadgetFixture.hover(containerScreen()), 7, () -> capture(name + "-hover", id)));
        steps.add(new Step(name + "-retrieved", () -> Client.click(containerScreen(), 12, 18),
                () -> GadgetFixture.upgraded(mc.player.containerMenu, false)
                        && mc.player.getInventory().countItem(Client.item(GadgetFixture.CARD)) == 1,
                8, () -> capture(name + "-retrieved", id)));
        steps.add(new Step(name + "-server", () -> server(p -> require(
                GadgetFixture.retrieved(p.containerMenu, p, Client.item(GadgetFixture.CARD)), "Missing retrieved upgrade")),
                () -> true, 5, () -> {}));
    }

    private void quarryControls(String name, String id) {
        if (name.equals("quarry-debug_storage")) {
            steps.add(new Step(name + "-refresh", () -> server(p -> QuarryFixture.stockList(p.containerMenu)),
                    () -> QuarryFixture.stocked(containerScreen()), 8, () -> capture(name + "-refresh", id)));
            steps.add(new Step(name + "-scroll", () -> QuarryFixture.scrollList(containerScreen()),
                    () -> QuarryFixture.scrolled(containerScreen()), 8, () -> capture(name + "-scroll", id)));
            return;
        }
        if (name.equals(QuarryFixture.MOVER)) {
            boolean classic = plan.minecraft.equals("1.20.1");
            for (int i = 0; i < 2; i++) {
                int slot = i;
                steps.add(new Step(name + "-take-" + i, () -> Client.click(containerScreen(), playerSource(9 + slot)),
                        () -> mc.player.containerMenu.getCarried().getCount() == 1, 5, () -> {}));
                steps.add(new Step(name + "-insert-" + i, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(slot)),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(slot).hasItem(),
                        5, () -> {}));
            }
            steps.add(new Step(name + "-ready", () -> {}, () -> QuarryFixture.moverState(mc.player.containerMenu, classic, false),
                    6, () -> capture(name + "-ready", id)));
            steps.add(new Step(name + "-moved", () -> Client.click(containerScreen(), 88, classic ? 50 : 47),
                    () -> QuarryFixture.moverState(mc.player.containerMenu, classic, true), 8, () -> capture(name + "-moved", id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    QuarryFixture.moverState(p.containerMenu, classic, true), "Enchantment not transferred")), () -> true, 4, () -> {}));
            return;
        }
        var control = QuarryFixture.control(name, plan.minecraft, plan.blocks.containsKey("quarry-quarry"));
        if (control == null) return;
        int[] initial = new int[1];
        for (boolean changed : new boolean[]{true, false}) {
            String label = name + (changed ? "-changed" : "-restored");
            steps.add(new Step(label, () -> {
                if (changed) initial[0] = control.current(mc.player.containerMenu);
                Client.click(containerScreen(), changed ? control.x() : control.resetX(),
                        changed ? control.y() : control.resetY());
            }, () -> control.current(mc.player.containerMenu) == control.expected(initial[0], changed),
                    8, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    control.current(p.containerMenu) == control.expected(initial[0], changed),
                    "Wrong quarry setting " + label)), () -> true, 4, () -> {}));
        }
        if (!plan.minecraft.equals("1.20.1") && !plan.blocks.containsKey("quarry-quarry")
                && (name.equals("quarry-adv_pump") || name.equals("quarry-adv_quarry"))) {
            String label = name + "-modules";
            steps.add(new Step(label, () -> Client.click(containerScreen(), 31, 62),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && view.getMenu() == mc.player.containerMenu && view.getClass().getSimpleName().equals("ModuleScreen"),
                    8, () -> capture(label, id)));
        }
    }

    private void mysticalControls(String name, String id) {
        var selector = MysticalFixture.selector(name);
        if (selector != null) for (int value : new int[]{selector.selected(), 0}) {
            String label = name + (value == 0 ? "-reset" : "-selected");
            steps.add(new Step(label, () -> Client.click(containerScreen(), selector.x(), selector.y()),
                    () -> selector.matches(mc.player.containerMenu, value), 6, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require(selector.matches(p.containerMenu, value),
                    "Wrong machine selection " + label)), () -> true, 4, () -> {}));
        }
        int target = MysticalFixture.target(name);
        if (target < 0) return;
        steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == MysticalFixture.initialCount(name), 6, () -> {}));
        for (boolean filled : new boolean[]{true, false}) {
            String label = name + (filled ? "-loaded" : "-cleared");
            steps.add(new Step(label, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(target)),
                    () -> mc.player.containerMenu.getCarried().getCount() == MysticalFixture.cursorAfterClick(name, filled)
                            && MysticalFixture.loaded(name, mc.player.containerMenu, filled), 8, () -> capture(label, id)));
            if (MysticalFixture.cursorAfterClick(name, filled) > 0) steps.add(new Step(label + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    MysticalFixture.authoritative(name, p, p.containerMenu, filled),
                    "Incorrect machine contents " + label)), () -> true, 4, () -> {}));
        }
    }

    private void villagerControls(String name, String id) {
        var fixture = new EasyVillagerFixture();
        if (name.equals(EasyVillagerFixture.BARTERER)) {
            steps.add(new Step(name + "-stone", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().is(Items.STONE), 5, () -> {}));
            steps.add(new Step(name + "-reject", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> true, 7, () -> require(mc.player.containerMenu.getCarried().is(Items.STONE)
                            && !mc.player.containerMenu.getSlot(0).hasItem(), "Barterer accepted stone")));
            steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
            steps.add(new Step(name + "-gold", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().is(Items.GOLD_INGOT), 5, () -> {}));
            steps.add(new Step(name + "-pay", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && fixture.bartered(mc.player.containerMenu),
                    6, () -> capture(name + "-bartered", id)));
            steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(4)),
                    () -> !mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
            steps.add(new Step(name + "-store", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> capture(name + "-retrieved", id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(fixture.retrieved(p, p.containerMenu),
                    "Missing barter output")), () -> true, 5, () -> {}));
        } else if (name.equals(EasyVillagerFixture.AUTO)) {
            for (int index : new int[]{1, 0}) {
                var label = name + (index == 1 ? "-next" : "-previous");
                var trade = new EasyVillagerFixture.AutoTrade(index);
                steps.add(new Step(label, () -> Client.click(containerScreen(), index == 1 ? 160 : 16, 29), () -> {
                    if (trade.selected()) return trade.shown(mc.player.containerMenu);
                    server(p -> trade.read(p.containerMenu));
                    return false;
                }, 6, () -> capture(label, id)));
                steps.add(new Step(label + "-server", () -> server(p -> require(trade.authoritative(p.containerMenu),
                        "Wrong Auto Trader selection " + index)),
                        () -> true, 4, () -> {}));
            }
        } else if (name.equals(EasyVillagerFixture.TRADER)) {
            steps.add(new Step(name + "-cycle", () -> {
                fixture.rememberOffers(mc.player.containerMenu);
                Client.click(containerScreen(), 116, 15);
            }, () -> fixture.rerolled(mc.player.containerMenu), 8, () -> capture(name + "-cycle", id)));
            var purchase = new EasyVillagerFixture.Purchase();
            steps.add(new Step(name + "-supply", () -> server(p -> purchase.supply(p, p.containerMenu)),
                () -> purchase.stocked(mc.player), 6, () -> {}));
            steps.add(new Step(name + "-first-offer", () -> Client.click(containerScreen(), 43, 28),
                () -> purchase.prepared(mc.player.containerMenu) && mc.player.getInventory().getItem(9).isEmpty(),
                8, () -> capture(name + "-ready", id)));
            steps.add(new Step(name + "-collect", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(2)),
                () -> !mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
            steps.add(new Step(name + "-store", () -> Client.click(containerScreen(), playerSource(12)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && purchase.stored(mc.player, mc.player.containerMenu),
                7, () -> capture(name + "-bought", id)));
            steps.add(new Step(name + "-transaction", () -> server(p ->
                require(purchase.completed(p, p.containerMenu), "Farmer did not record exactly one trade")),
                () -> true, 6, () -> {}));
        } else if (EasyVillagerFixture.target(name) >= 0) {
            steps.add(new Step(name + "-take", () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(mc.player.containerMenu.slots.size() - 36)),
                    () -> !mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
            steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(EasyVillagerFixture.target(name))),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && EasyVillagerFixture.loaded(
                            mc.player.containerMenu, name, Client.item(EasyVillagerFixture.VILLAGER)),
                    6, () -> capture(name + "-loaded", id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    EasyVillagerFixture.loaded(p.containerMenu, name, Client.item(EasyVillagerFixture.VILLAGER))
                            && p.getInventory().getItem(9).isEmpty(), "Villager input not committed " + name)),
                    () -> true, 4, () -> {}));
        }
        var run = EasyVillagerFixture.Production.forBlock(name);
        if (run == null) return;
        steps.add(new Step(name + "-stock", () -> server(p -> run.stock(p, p.containerMenu)),
            () -> run.ready(mc.player, mc.player.containerMenu), 7, () -> {}));
        if (run.input >= 0) steps.add(new Step(name + "-input",
            () -> Client.click(containerScreen(), playerSource(9)), () -> !mc.player.containerMenu.getCarried().isEmpty(),
            6, () -> {}));
        steps.add(new Step(name + "-wait", () -> {
            if (run.input >= 0) Client.click(containerScreen(), mc.player.containerMenu.getSlot(run.input));
        }, () -> mc.player.containerMenu.getCarried().isEmpty() && run.produced(mc.player.containerMenu),
            9, () -> capture(name + "-product", id)));
        steps.add(new Step(name + "-collect", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(run.output)),
            () -> !mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(run.output)),
            () -> true, 6, () -> require(!mc.player.containerMenu.getCarried().isEmpty()
                && !mc.player.containerMenu.getSlot(run.output).hasItem(), "Accepted return into output " + name)));
        steps.add(new Step(name + "-store", () -> Client.click(containerScreen(), playerSource(9)),
            () -> mc.player.containerMenu.getCarried().isEmpty() && run.stored(mc.player), 6, () -> {}));
        steps.add(new Step(name + "-summary", () -> server(p -> require(run.completed(p, p.containerMenu),
            "Unbalanced machine transfer " + name)), () -> true, 6, () -> {}));
    }

    private void farmControls(String name, String id) {
        java.util.function.IntConsumer click = index -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(index));
        if (!name.equals("farm-market")) {
            steps.add(new Step(name + "-take", () -> click.accept(FarmingFixture.storageSlots(name)),
                    () -> !mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
            steps.add(new Step(name + "-insert", () -> click.accept(0),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && FarmingFixture.loaded(mc.player.containerMenu, name),
                    6, () -> capture(name + "-loaded", id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(FarmingFixture.loaded(p.containerMenu, name),
                    "Incorrect Farming machine input")), () -> true, 4, () -> {}));
            int output = FarmingFixture.output(name);
            var result = new java.util.concurrent.atomic.AtomicReference<ItemStack>();
            steps.add(new Step(name + "-wait-output", () -> {}, () -> FarmingFixture.finished(mc.player.containerMenu, name),
                    6, () -> {
                result.set(mc.player.containerMenu.getSlot(output).getItem().copy());
                capture(name + "-finished", id);
            }));
            steps.add(new Step(name + "-collect", () -> click.accept(output),
                    () -> ItemStack.matches(result.get(), mc.player.containerMenu.getCarried()), 4, () -> {}));
            steps.add(new Step(name + "-store", () -> click.accept(FarmingFixture.storageSlots(name)),
                    () -> FarmingFixture.collected(mc.player, mc.player.containerMenu, name, result.get()), 5, () -> {}));
            steps.add(new Step(name + "-verify-output", () -> server(p -> require(
                    FarmingFixture.collected(p, p.containerMenu, name, result.get()),
                    "Incorrect Farming machine delivery")), () -> true, 4, () -> {}));
            return;
        }
        steps.add(new Step(name + "-list", () -> {}, () -> FarmingFixture.seeds(mc.player.containerMenu) >= 0, 7, () -> {}));
        catalogSearch(name, id, 2, () -> FarmingFixture.seeds(mc.player.containerMenu) >= 0);
        Runnable filter = () -> Client.click(containerScreen(), 185, 17);
        steps.add(new Step(name + "-filter", filter, () -> FarmingFixture.filtered(mc.player.containerMenu),
                7, () -> capture(name + "-filtered", id)));
        steps.add(new Step(name + "-reset", filter, () -> mc.player.containerMenu.getSlot(13).hasItem()
                && FarmingFixture.seeds(mc.player.containerMenu) >= 0, 7, () -> {}));
        steps.add(new Step(name + "-select", () -> click.accept(FarmingFixture.seeds(mc.player.containerMenu)),
                () -> FarmingFixture.selected(mc.player.containerMenu), 8, () -> capture(name + "-selected", id)));
        steps.add(new Step(name + "-buy", () -> click.accept(1),
                () -> FarmingFixture.purchase(mc.player.containerMenu.getCarried()), 7, () -> {}));
        steps.add(new Step(name + "-deposit", () -> click.accept(15),
                () -> FarmingFixture.delivered(mc.player, mc.player.containerMenu), 7, () -> capture(name + "-bought", id)));
        steps.add(new Step(name + "-server", () -> server(p -> require(FarmingFixture.delivered(p, p.containerMenu),
                "Market did not exchange one emerald for one seed")), () -> true, 4, () -> {}));
    }

    private void cuttingBoardControls(String label, String id) {
        java.util.function.IntConsumer click = index -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(index));
        steps.add(new Step(label + "-log", () -> click.accept(10),
                () -> mc.player.containerMenu.getCarried().is(Items.OAK_LOG), 5, () -> {}));
        steps.add(new Step(label + "-place", () -> click.accept(1),
                () -> KitchenFixture.planks(mc.player.containerMenu.getSlot(0).getItem()), 6,
                () -> capture(label + "-result", id)));
        steps.add(new Step(label + "-take", () -> click.accept(0),
                () -> KitchenFixture.planks(mc.player.containerMenu.getCarried()), 5, () -> {}));
        steps.add(new Step(label + "-deposit", () -> click.accept(10),
                () -> KitchenFixture.delivered(mc.player, mc.player.containerMenu), 6, () -> server(p ->
                require(KitchenFixture.delivered(p, p.containerMenu), "Server cutting board result mismatch"))));
    }

    private void cookbookPreferences(String label, String id) {
        boolean table = label.equals("cookbook-table");
        var version = plan.minecraft;
        steps.add(new Step(label + "-preferences", () -> {}, () -> CookbookPreferences.starred(mc.player, mc.player.containerMenu, !table)
                && CookbookPreferences.sorted(mc.player.containerMenu, !table && version.equals("26.1.2")), 6, () -> {
            if (!table) capture(label + "-remembered", id);
        }));
        steps.add(new Step(label + "-sort", () -> {
            var owner = containerScreen();
            HostedInput.click(owner, version, (int) screenField(owner, "leftPos") + 185,
                    (int) screenField(owner, "topPos") + (table ? 37 : 17));
        }, () -> CookbookPreferences.sorted(mc.player.containerMenu, table), 6, () -> {}));
        steps.add(new Step(label + "-hover-bread", () -> {
            var slot = mc.player.containerMenu.getSlot(KitchenFixture.recipe(mc.player.containerMenu, label));
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 6, () -> {}));
        steps.add(new Step(label + "-favorite", () -> {
            var owner = containerScreen();
            var slot = mc.player.containerMenu.getSlot(KitchenFixture.recipe(mc.player.containerMenu, label));
            HostedInput.altClick(owner, version, (int) screenField(owner, "leftPos") + slot.x + 8,
                    (int) screenField(owner, "topPos") + slot.y + 8);
            Client.hover(mc, owner, 85, 8);
        }, () -> CookbookPreferences.starred(mc.player, mc.player.containerMenu, table), 8,
                () -> capture(label + "-favorite", id)));
        steps.add(new Step(label + "-saved", () -> server(p -> require(CookbookPreferences.saved(p, version, table),
                "Missing saved favorite, changed ingredients or wrong sort order")), () -> pending.isDone(), 4, () -> {}));
    }

    private void cookbookNavigation(String label, String id) {
        new CookbookNavigation(plan.minecraft) {
            @Override protected AbstractContainerScreen<?> owner() { return containerScreen(); }
            @Override protected AbstractContainerMenu menu() { return mc.player.containerMenu; }
            @Override protected double[] point(int x, int y) {
                return new double[]{(int) screenField(owner(), "leftPos") + x, (int) screenField(owner(), "topPos") + y};
            }
            @Override protected void hover(int x, int y) { Client.hover(mc, containerScreen(), x, y); }
            @Override protected void schedule(String name, Runnable start, java.util.function.BooleanSupplier done, boolean shot) {
                steps.add(new Step(name, start, done, 7, () -> { if (shot) capture(name, id); }));
            }
        }.addSteps();
        steps.add(new Step(label + "-unmodified", () -> server(p -> require(CookbookPreferences.untouched(p),
                "Recipe history changed ingredients")), () -> pending.isDone(), 4, () -> {}));
    }

    private void cookbookControls(String label, String id) {
        steps.add(new Step(label + "-list", () -> {},
                () -> KitchenFixture.recipe(mc.player.containerMenu, label) >= 0, 7, () -> {}));
        catalogSearch(label, id, 0, () -> KitchenFixture.recipe(mc.player.containerMenu, label) >= 0);
        if (CookbookPreferences.applies(label, plan.minecraft)) cookbookPreferences(label, id);
        steps.add(new Step(label + "-select", () -> Client.click(containerScreen(),
                mc.player.containerMenu.getSlot(KitchenFixture.recipe(mc.player.containerMenu, label))),
                () -> KitchenFixture.selected(mc.player.containerMenu, label), 10, () -> capture(label + "-selected", id)));
        if (CookbookNavigation.applies(label, plan.minecraft)) cookbookNavigation(label, id);
        if (!KitchenFixture.crafts(label)) return;
        steps.add(new Step(label + "-craft", () -> {
            var owner = containerScreen();
            var slot = mc.player.containerMenu.getSlot(KitchenFixture.recipe(mc.player.containerMenu, label));
            HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                    (int) screenField(owner, "topPos") + slot.y + 8);
        }, () -> KitchenFixture.cursorBatch(plan.minecraft) ? KitchenFixture.cursorBread(mc.player.containerMenu.getCarried())
                : KitchenFixture.crafted(mc.player), 12, () -> {}));
        if (KitchenFixture.cursorBatch(plan.minecraft)) {
            steps.add(new Step(label + "-server-cursor", () -> server(p -> require(
                    KitchenFixture.cursorBread(p.containerMenu.getCarried()), "Wrong bread on cursor")), () -> true, 3, () -> {}));
            steps.add(new Step(label + "-deposit", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(21)),
                    () -> KitchenFixture.crafted(mc.player) && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> {}));
        }
        steps.add(new Step(label + "-crafted", () -> {}, () -> KitchenFixture.crafted(mc.player)
                && mc.player.containerMenu.getCarried().isEmpty(), 6, () -> capture(label + "-crafted", id)));
        steps.add(new Step(label + "-server", () -> server(p -> require(KitchenFixture.crafted(p),
                "Server did not consume six wheat and give two bread")), () -> true, 3, () -> {}));
        if (ConnectedKitchen.applies(label, plan.minecraft)) {
            Runnable potato = () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(ConnectedKitchen.recipe(mc.player.containerMenu)));
            steps.add(new Step(label + "-potato", () -> {}, () -> ConnectedKitchen.recipe(mc.player.containerMenu) >= 0, 4, () -> {}));
            steps.add(new Step(label + "-oven-select", potato, () -> ConnectedKitchen.selected(mc.player.containerMenu),
                    6, () -> capture(label + "-oven-select", id)));
            steps.add(new Step(label + "-queue", potato, () -> ConnectedKitchen.nativeFeedback(containerScreen()),
                    4, () -> capture(label + "-queue", id)));
            steps.add(new Step(label + "-queued-server", () -> server(p -> require(
                    ConnectedKitchen.queued(p, Client.level(p), origin), "Counter did not supply the connected oven")),
                    () -> pending.isDone(), 3, () -> {}));
        }
    }

    private void collectConnectedOven() {
        String block = KitchenFixture.OVEN.block;
        steps.add(new Step("connected-oven-open", () -> KitchenFixture.OVEN.reopen(mc, origin.east()),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && KitchenFixture.cooking(mc.player.containerMenu, plan.minecraft),
                5, () -> capture("connected-oven-active", block)));
        steps.add(new Step("connected-oven-bake", () -> {}, () -> KitchenFixture.baked(mc.player.containerMenu),
                5, () -> capture("connected-oven-finished", block)));
        steps.add(new Step("connected-oven-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(4)),
                () -> mc.player.containerMenu.getCarried().is(Items.BAKED_POTATO), 4, () -> {}));
        steps.add(new Step("connected-oven-store", () -> Client.click(containerScreen(), playerSource(14)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        steps.add(new Step("connected-oven-server", () -> server(p -> require(
                ConnectedKitchen.delivered(p, Client.level(p), origin), "Wrong connected kitchen result")),
                () -> pending.isDone(), 3, () -> {}));
        close("connected-oven", false);
    }

    private void reopenKitchen(KitchenFixture fixture, String id) {
        close(fixture.label + "-save", false);
        steps.add(new Step(fixture.label + "-reopen", () -> fixture.reopen(mc, origin),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && fixture.restored(mc.player.containerMenu, plan.minecraft),
                6, () -> capture(fixture.label + "-reopened", id)));
    }

    private void ovenTransfer(int index) {
        var screen = containerScreen();
        var slot = mc.player.containerMenu.getSlot(index);
        HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                (int) screenField(screen, "topPos") + slot.y + 8);
    }

    private void electricOven(String label, String id) {
        steps.add(new Step(label + "-unfuel", () -> ovenTransfer(3), () -> !mc.player.containerMenu.getSlot(3).hasItem()
                && mc.player.getInventory().countItem(Items.COAL) == 3, 5, () -> {}));
        steps.add(new Step(label + "-idle", () -> server(p -> ElectricOven.load(p.containerMenu, p)),
                () -> pending.isDone() && ElectricOven.idle(mc.player.containerMenu), 12, () -> capture(label + "-idle", id)));
        steps.add(new Step(label + "-charge", () -> server(p -> ElectricOven.charge(p.containerMenu)),
                () -> pending.isDone() && ElectricOven.nativePreview(mc.player.containerMenu, plan.minecraft), 3, () -> {}));
        steps.add(new Step(label + "-drawing", () -> server(p -> require(
                ElectricOven.active(p.containerMenu, plan.minecraft), "Server oven did not draw power during cooking")),
                () -> pending.isDone(), 3, () -> {}));
        steps.add(new Step(label + "-powered", () -> Client.hover(mc, containerScreen(), 182, 57),
                () -> true, 6, () -> capture(label + "-powered", id)));
        steps.add(new Step(label + "-baked", () -> {}, () -> ElectricOven.done(mc.player.containerMenu),
                6, () -> capture(label + "-baked", id)));
        steps.add(new Step(label + "-collect", () -> ovenTransfer(4), () -> !mc.player.containerMenu.getSlot(4).hasItem()
                && mc.player.getInventory().countItem(Items.BAKED_POTATO) == 1, 5, () -> {}));
        steps.add(new Step(label + "-confirm", () -> {
            int displayed = ElectricOven.remaining(mc.player.containerMenu);
            server(p -> require(ElectricOven.delivered(p.containerMenu, p, displayed),
                    "Wrong electric oven consumption, gauge or result"));
        }, () -> pending.isDone(), 4, () -> {}));
    }

    private void kitchenControls(String label, String id) {
        var fixture = KitchenFixture.find(label);
        steps.add(new Step(label + "-populate", () -> server(p -> fixture.seed(p.containerMenu)),
                () -> fixture.loaded(mc.player.containerMenu), 12, () -> capture(label + "-loaded", id)));
        if (fixture == KitchenFixture.ELECTRIC_OVEN) steps.add(new Step(label + "-energy",
                () -> Client.hover(mc, containerScreen(), 182, 57), () -> true, 10, () -> capture(label + "-energy", id)));
        Runnable click = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.slot));
        steps.add(new Step(label + "-pickup", click, () -> mc.player.containerMenu.getCarried().getCount() == 3, 6, () -> {}));
        steps.add(new Step(label + "-return", click, () -> fixture.loaded(mc.player.containerMenu), 6,
                () -> server(p -> require(fixture.loaded(p.containerMenu), "Server slot not restored for " + label))));
        if (fixture == KitchenFixture.DOUBLE_FRIDGE) reopenKitchen(fixture, id);
        if (fixture == KitchenFixture.ELECTRIC_OVEN && ElectricOven.supported(plan.minecraft)) electricOven(label, id);
        if (fixture == KitchenFixture.OVEN) {
            steps.add(new Step(label + "-bake", () -> server(p -> KitchenFixture.bake(p.containerMenu, p)),
                    () -> KitchenFixture.cooking(mc.player.containerMenu, plan.minecraft), 9,
                    () -> capture(label + "-active", id)));
            reopenKitchen(fixture, id);
            steps.add(new Step(label + "-output", () -> {}, () -> KitchenFixture.baked(mc.player.containerMenu), 6,
                    () -> capture(label + "-done", id)));
            steps.add(new Step(label + "-server", () -> server(p ->
                    require(KitchenFixture.baked(p.containerMenu), "Oven output did not match the server")),
                    () -> true, 3, () -> {}));
        }
    }

    private void fabricationDirective() {
        // Scheduled in the mod constructor, before Forge-family item registration.
        steps.add(new Step("directive-seed", () -> server(p -> NeuralFixture.prepareDirective(
                p, Client.level(p), origin, Client.item(NeuralFixture.DIRECTIVE))),
                () -> mc.player.getMainHandItem().is(Client.item(NeuralFixture.DIRECTIVE))
                        && mc.level.getBlockState(origin.south()).is(mc.level.getBlockState(origin).getBlock()), 8, () -> {}));
        steps.add(new Step("directive-copy", () -> NeuralFixture.useDirective(mc, origin),
                () -> Client.screen(mc) == null && NeuralFixture.copied(mc.player.getMainHandItem(), Client.item(NeuralFixture.DIRECTIVE)), 8, () -> {}));
        steps.add(new Step("directive-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step("directive-paste", () -> NeuralFixture.useDirective(mc, origin.south()),
                () -> true, 8, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step("directive-authority", () -> server(p -> NeuralFixture.storeDirective(p, Client.level(p), origin)),
                () -> !mc.player.isShiftKeyDown() && NeuralFixture.copied(mc.player.getInventory().getItem(9), Client.item(NeuralFixture.DIRECTIVE)), 8, () -> {}));
        steps.add(new Step("directive-open", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 8, () -> {}));
        steps.add(new Step("directive-tooltip", () -> {
            var slot = playerSource(9);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> true, 10, () -> capture("directive-tooltip", NeuralFixture.DIRECTIVE)));
        close("directive-tooltip", false);
    }

    private void learnerHands(String id) {
        var off = InteractionHand.OFF_HAND;
        steps.add(new Step("learner-held-hud", () -> {}, () -> Client.screen(mc) == null
                && NeuralFixture.copied(mc.player.getMainHandItem(), Client.item(id)), 15, () -> learnerHud("learner-held-hud")));
        steps.add(new Step("learner-swap", () -> server(NeuralFixture::swapHands),
                () -> mc.player.getMainHandItem().isEmpty() && NeuralFixture.copied(mc.player.getItemInHand(off), Client.item(id)),
                15, () -> learnerHud("learner-offhand-hud")));
        steps.add(new Step("learner-offhand-open", () -> mc.gameMode.useItem(mc.player, off),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && NeuralFixture.loaded(mc.player.containerMenu, id),
                22, () -> capture("neural-deep_learner-offhand", id)));
        close("neural-deep_learner-offhand", false);
        steps.add(new Step("learner-unswap", () -> server(NeuralFixture::swapHands),
                () -> mc.player.getItemInHand(off).isEmpty() && NeuralFixture.copied(mc.player.getMainHandItem(), Client.item(id)),
                8, () -> {}));
    }

    private void learnerHud(String name) {
        require(Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, "Unexpected learner HUD owner");
        frames.put(name, new Frame(NeuralFixture.LEARNER, "", "minecraft:inventory", mc.player.inventoryMenu.slots.size(),
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void wornLearner(String name, String id) {
        var gear = NeuralFixture.GEAR;
        steps.add(new Step(name + "-equip", () -> server(gear::exchange),
                () -> Client.screen(mc) == null && mc.player.getMainHandItem().isEmpty()
                        && gear.equipped(mc.player).is(Client.item(id)), 8, () -> {}));
        steps.add(new Step("learner-worn-hud", () -> {}, () -> Client.screen(mc) == null
                && NeuralFixture.copied(gear.equipped(mc.player), Client.item(id)), 15, () -> learnerHud("learner-worn-hud")));
        steps.add(new Step(name + "-open", NeuralFixture::openWorn, () ->
                Client.screen(mc) instanceof AbstractContainerScreen<?> && NeuralFixture.loaded(mc.player.containerMenu, id),
                22, () -> capture(name, id)));
        close(name, false);
        steps.add(new Step(name + "-unequip", () -> server(gear::exchange),
                () -> gear.equipped(mc.player).isEmpty() && mc.player.getMainHandItem().is(Client.item(id)), 8, () -> {}));
    }

    private void neuralControls(String name, String id) {
        steps.add(new Step(name + "-populate", () -> server(p -> NeuralFixture.load(p.containerMenu, id, Client::item)),
                () -> NeuralFixture.loaded(mc.player.containerMenu, id), 32, () -> capture(name + "-loaded", id)));
        if (id.equals(NeuralFixture.SIM)) steps.add(new Step(name + "-energy",
                () -> Client.hover(mc, containerScreen(), 214, 91), () -> true, 10, () -> capture(name + "-energy", id)));
        for (var action : NeuralFixture.actions(id, plan.minecraft.equals("1.20.1"))) {
            String key = action.frame(name);
            steps.add(new Step(key, () -> {
                var view = Client.screen(mc);
                if (action == NeuralFixture.Action.ESC) view.onClose();
                else if (view instanceof AbstractContainerScreen<?>)
                    Client.click(containerScreen(), action.x, action.y, action.opens() ? 1 : 0);
                else Client.clickAbsolute(view, (view.width - 176) / 2 + action.x, (view.height - 100) / 2 + action.y);
            }, () -> action.ready(id, mc.player.containerMenu, Client.screen(mc), Client.screen(mc)), 8, () -> {
                if (action == NeuralFixture.Action.BEZOAR)
                    require(NeuralFixture.forwardArrow(Client.screen(mc)), "Recheck upstream page count for " + key);
                if (Client.screen(mc) instanceof AbstractContainerScreen<?>) capture(key, id);
                else captureMenuDialog(key, id);
            }));
            if (action.changesMenu()) {
                steps.add(new Step(key + "-server", () -> server(p ->
                        require(action.accepted(id, p.containerMenu), "Machine rejected " + key)), () -> true, 2, () -> {}));
            }
        }
        if (id.equals(NeuralFixture.CENTER)) {
            for (var phase : NeuralCenter.values()) {
                String key = phase.label(name);
                steps.add(new Step(key, () -> server(p -> phase.prepare(p.containerMenu, Client::item, plan.minecraft)),
                        () -> pending.isDone() && phase.observed(mc.player.containerMenu, Client::item), 8, () -> capture(key, id)));
                steps.add(new Step(key + "-server", () -> server(p -> phase.verify(p.containerMenu, Client::item)),
                        () -> pending.isDone(), 2, () -> {}));
            }
        }
    }

    private void dankControls(String id) {
        for (int source : List.of(9, 10)) {
            steps.add(new Step("dank-transfer-" + source, () -> {
                var slot = playerSource(source);
                var owner = containerScreen();
                HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                        (int) screenField(owner, "topPos") + slot.y + 8);
            },
                    () -> DankFixture.contains(mc.player.containerMenu, source == 9 ? 64 : 97), 7, () -> {}));
        }
        steps.add(new Step("dank-point", () -> Client.hover(mc, containerScreen(), 16, 26),
                () -> true, 7, () -> capture("dank-count", id)));
        steps.add(new Step("dank-ghost", () -> DankFixture.lock(containerScreen(), plan.minecraft),
                () -> DankFixture.locked(mc.player.containerMenu), 8, () -> capture("dank-ghost", id)));
        int lockX = DankFixture.frequencyButtonX(plan.minecraft) + 6;
        boolean[] locked = new boolean[1];
        steps.add(new Step("dank-frequency-toggle", () -> {
            locked[0] = DankFixture.privateFrequency(mc.player.containerMenu, plan.minecraft);
            Client.click(containerScreen(), lockX, 10);
        }, () -> DankFixture.privateFrequency(mc.player.containerMenu, plan.minecraft) != locked[0], 6,
                () -> capture("dank-frequency-toggle", id)));
        steps.add(new Step("dank-frequency-restore", () -> Client.click(containerScreen(), lockX, 10),
                () -> DankFixture.privateFrequency(mc.player.containerMenu, plan.minecraft) == locked[0], 6, () -> {}));
        steps.add(new Step("dank-frequency-type", () -> {
            Client.click(containerScreen(), 120, 42);
            CreativeInput.type(containerScreen(), "99", plan.minecraft.startsWith("1."));
        }, () -> DankFixture.unavailableFrequency(mc.player.containerMenu, plan.minecraft), 7,
                () -> capture("dank-frequency-unavailable", id)));
        steps.add(new Step("dank-frequency-save", () -> Client.click(containerScreen(), 162, 41),
                () -> DankFixture.contains(mc.player.containerMenu, 97), 6, () -> {}));
        steps.add(new Step("dank-frequency-server", () -> server(p -> require(DankFixture.persisted(p, p.containerMenu)
                && DankFixture.privateFrequency(p.containerMenu, plan.minecraft) == locked[0]
                && DankFixture.unavailableFrequency(p.containerMenu, plan.minecraft),
                "Invalid frequency changed the bag or lost the validation result")), () -> true, 5, () -> {}));
        if (plan.minecraft.equals("1.20.1")) {
            // Before the wrench drawer was added, only the inline Sort button existed.
            steps.add(new Step("dank-sort", () -> Client.click(containerScreen(), 156, 10), () -> true, 7, () -> {}));
            steps.add(new Step("dank-authority", () -> server(p -> require(DankFixture.persisted(p, p.containerMenu),
                    "Dank count or lock did not reach the server")), () -> true, 5, () -> {}));
            return;
        }
        Object[] before = new Object[2];
        steps.add(new Step("dank-config", () -> {
            before[0] = DankFixture.sorting(mc.player.containerMenu);
            before[1] = DankFixture.auto(mc.player.containerMenu);
            Client.click(containerScreen(), 163, 10);
        }, () -> true, 6, () -> capture("dank-config", id)));
        steps.add(new Step("dank-sort", () -> Client.click(containerScreen(), -44, 32),
                () -> !before[0].equals(DankFixture.sorting(mc.player.containerMenu)), 7, () -> {}));
        steps.add(new Step("dank-auto", () -> Client.click(containerScreen(), -44, 52),
                () -> !before[1].equals(DankFixture.auto(mc.player.containerMenu)), 7, () -> capture("dank-auto", id)));
        steps.add(new Step("dank-hide", () -> Client.click(containerScreen(), 163, 10), () -> true, 5, () -> {}));
        steps.add(new Step("dank-authority", () -> server(p -> require(DankFixture.persisted(p, p.containerMenu)
                && !before[0].equals(DankFixture.sorting(p.containerMenu)) && !before[1].equals(DankFixture.auto(p.containerMenu)),
                "Dank count, lock or configuration did not reach the server")), () -> true, 5, () -> {}));
    }

    private void dankDock() {
        steps.add(new Step("dank-place", () -> server(p -> Client.level(p).setBlockAndUpdate(origin,
                Client.block(DankFixture.DOCK).defaultBlockState())),
                () -> mc.level.getBlockState(origin).getBlock() == Client.block(DankFixture.DOCK), 7, () -> {}));
        steps.add(new Step("dank-insert", () -> DankFixture.useDock(mc, origin),
                () -> mc.player.getMainHandItem().isEmpty() && Client.screen(mc) == null, 8, () -> {}));
        steps.add(new Step("dank-reopen", () -> DankFixture.useDock(mc, origin),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                        && DankFixture.contains(view.getMenu(), 97) && DankFixture.locked(view.getMenu()),
                13, () -> capture("dank-dock", DankFixture.DOCK)));
        steps.add(new Step("dank-dock-authority", () -> server(p -> require(DankFixture.persisted(p, p.containerMenu)
                && p.getMainHandItem().isEmpty(), "Dock lost the stored contents or filter")), () -> true, 5, () -> {}));
        if (!plan.minecraft.equals("1.20.1")) dankDockAuto(false);
        BooleanSupplier bulk = () -> plan.minecraft.equals("1.20.1") && loaded.containsKey("fabricloader");
        for (int target : List.of(9, 10)) {
            steps.add(new Step("dank-cursor-" + target, () -> {
                if (target == 9 || !bulk.getAsBoolean()) Client.click(containerScreen(), 16, 26);
            }, () -> DankFixture.extracted(mc.player.containerMenu, mc.player.containerMenu.getCarried(),
                    target, bulk.getAsBoolean()), 5, () -> {
                if (target == 9) capture("dank-cursor", DankFixture.DOCK);
            }));
            steps.add(new Step("dank-return-" + target, () -> Client.click(containerScreen(), playerSource(target)),
                    () -> DankFixture.returned(playerSource(target).getItem(), target)
                            && DankFixture.deposited(mc.player.containerMenu, mc.player.containerMenu.getCarried(),
                                    target, bulk.getAsBoolean()), 5, () -> {}));
        }
        steps.add(new Step("dank-empty-filter", () -> Client.hover(mc, containerScreen(), 16, 26),
                () -> DankFixture.locked(mc.player.containerMenu), 6, () -> capture("dank-empty-filter", DankFixture.DOCK)));
        steps.add(new Step("dank-unlock", () -> DankFixture.lock(containerScreen(), plan.minecraft),
                () -> !DankFixture.locked(mc.player.containerMenu), 8, () -> capture("dank-cleared", DankFixture.DOCK)));
        steps.add(new Step("dank-cleared-server", () -> server(p -> require(DankFixture.cleared(p, p.containerMenu),
                "Dock did not clear its filter or return the oversized stack intact")), () -> true, 5, () -> {}));
        if (!plan.minecraft.equals("1.20.1")) {
            dankDockAuto(true);
            steps.add(new Step("dank-repick", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> DankFixture.returned(mc.player.containerMenu.getCarried(), 10), 5, () -> {}));
            steps.add(new Step("dank-refill", () -> Client.click(containerScreen(), 16, 26),
                    () -> DankFixture.contains(mc.player.containerMenu, 33), 5, () -> {}));
            steps.add(new Step("dank-repoint", () -> Client.hover(mc, containerScreen(), 16, 26), () -> true, 5, () -> {}));
            steps.add(new Step("dank-relock", () -> DankFixture.lock(containerScreen(), plan.minecraft),
                    () -> DankFixture.locked(mc.player.containerMenu), 7, () -> {}));
            steps.add(new Step("dank-redrain", () -> Client.click(containerScreen(), 16, 26),
                    () -> DankFixture.returned(mc.player.containerMenu.getCarried(), 10), 5, () -> {}));
            steps.add(new Step("dank-auto-clear", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> DankFixture.contains(mc.player.containerMenu, 0) && !DankFixture.locked(mc.player.containerMenu),
                    7, () -> capture("dank-auto-clear", DankFixture.DOCK)));
            steps.add(new Step("dank-auto-server", () -> server(p -> require(DankFixture.auto(p.containerMenu)
                    && DankFixture.cleared(p, p.containerMenu), "Auto Sort lost items or retained an empty reservation")),
                    () -> true, 5, () -> {}));
        }
        close("dank-dock", false);
    }

    private void dankDockAuto(boolean enabled) {
        String label = "dank-dock-auto-" + enabled;
        steps.add(new Step(label + "-open", () -> Client.click(containerScreen(), 163, 10), () -> true, 5, () -> {}));
        steps.add(new Step(label, () -> {
            if (DankFixture.auto(mc.player.containerMenu) != enabled) Client.click(containerScreen(), -44, 52);
        }, () -> DankFixture.auto(mc.player.containerMenu) == enabled, 6, () -> {}));
        steps.add(new Step(label + "-hide", () -> Client.click(containerScreen(), 163, 10), () -> true, 5, () -> {}));
    }

    private void craftingTree(String id) {
        var tree = new AeCraftingTreeFixture();
        steps.add(new Step("ae2-tree-pattern", () -> server(p ->
                AeCraftingTreeFixture.prepare(mc.getSingleplayerServer(), origin, plan.minecraft)),
                () -> AeCraftingTreeFixture.recipe(mc.player.containerMenu.slots) != null, 6, () -> {}));
        steps.add(new Step(AeCraftingTreeFixture.AMOUNT, () -> Client.click(containerScreen(),
                AeCraftingTreeFixture.recipe(mc.player.containerMenu.slots)),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                        && view.getClass().getSimpleName().equals("CraftAmountScreen"), 10,
                () -> capture(AeCraftingTreeFixture.AMOUNT, id)));
        for (var action : AeCraftingTreeFixture.ACTIONS) {
            steps.add(new Step(action.label(), () -> action.press(containerScreen(),
                    (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && view.getMenu() == mc.player.containerMenu && tree.ready(action, view, view.getMenu()),
                    12, () -> capture(action.label(), id)));
        }
        steps.add(new Step("ae2-tree-stock", () -> server(p -> require(
                WirelessTerminalFixture.serverStock(mc.getSingleplayerServer(), origin, WirelessTerminalFixture.STOCK),
                "Inspecting a plan consumed ME stock")), () -> true, 3, () -> {}));
    }

    private void enderBundle() {
        var bundle = new Bundle();
        steps.add(new Step("eio-bundle-place", () -> server(p -> bundle.place(Client.level(p), p, origin,
                Client.block("enderio:conduit"), Client.block("enderio:alloy_smelter"), Client.item(Bundle.FILTER))),
                () -> mc.level.getBlockState(origin).getBlock() == Client.block("enderio:conduit"), 16, () -> {}));
        steps.add(new Step("eio-bundle-open", () -> bundle.open(mc),
                () -> Bundle.is(mc.player.containerMenu, "Item"), 10, () -> {
            bundle.remember(mc.player.containerMenu);
            capture("eio-conduit-item", "enderio:conduit");
        }));
        steps.add(new Step("eio-bundle-toggle", () -> Client.click(containerScreen(), 30, 15),
                () -> bundle.changed(mc.player.containerMenu), 8, () -> {}));
        steps.add(new Step("eio-bundle-server", () -> server(p -> require(bundle.changed(p.containerMenu),
                "Insert setting did not reach the bundle")), () -> true, 5, () -> {}));
        for (String kind : List.of("Energy", "Item")) {
            steps.add(new Step("eio-tab-" + kind,
                    () -> Client.click(containerScreen(), 216, 16 + 24 * Bundle.otherTab(mc.player.containerMenu)),
                    () -> Bundle.is(mc.player.containerMenu, kind), 10, () -> {
                if (kind.equals("Energy")) capture("eio-conduit-energy", "enderio:conduit");
                else require(bundle.changed(mc.player.containerMenu), "Insert setting lost after switching tabs");
            }));
        }
        steps.add(new Step("eio-bundle-enable", () -> {
            if (!Bundle.inserting(mc.player.containerMenu)) Client.click(containerScreen(), 30, 15);
        }, () -> Bundle.inserting(mc.player.containerMenu), 8, () -> {}));
        steps.add(new Step("eio-bundle-edit", () -> Client.click(containerScreen(), 31, 97),
                () -> mc.player.containerMenu.getClass().getSimpleName().contains("FilterMenu"), 10,
                () -> capture("eio-conduit-filter", "enderio:conduit")));
        steps.add(new Step("eio-bundle-back", () -> Client.click(containerScreen(), 11, 11),
                () -> Bundle.is(mc.player.containerMenu, "Item"), 10, () -> capture("eio-conduit-return", "enderio:conduit")));
        steps.add(new Step("eio-bundle-close", () -> containerScreen().onClose(),
                () -> Client.screen(mc) == null, 6, () -> {}));
    }

    private void enderCoordinates() {
        steps.add(new Step("eio-paper", () -> server(p ->
                EnderIoFixture.prepareSelector(p, Client.item(EnderIoFixture.SELECTOR))),
                () -> mc.player.getMainHandItem().is(Client.item(EnderIoFixture.SELECTOR))
                        && mc.player.getInventory().getItem(9).is(Items.PAPER), 8, () -> {}));
        steps.add(new Step("eio-selector", () -> EnderIoFixture.useSelector(mc, origin),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu, 10, () -> {}));
        steps.add(new Step("eio-name", () -> {
            Client.click(containerScreen(), 88, 30);
            EnderIoFixture.typeName(containerScreen(), "Home");
        }, () -> true, 8, () -> capture("eio-coordinate", EnderIoFixture.SELECTOR)));
        steps.add(new Step("eio-server-name", () -> server(p -> require(EnderIoFixture.named(p.containerMenu, origin),
                "Incorrect coordinate or printout name")), () -> true, 5, () -> {}));
        steps.add(new Step("eio-ok", () -> Client.click(containerScreen(), 156, 96),
                () -> Client.screen(mc) == null && EnderIoFixture.printed(mc.player, Client.item(EnderIoFixture.PRINTOUT)), 10, () -> {}));
        steps.add(new Step("eio-consumed", () -> server(p -> require(EnderIoFixture.printed(p, Client.item(EnderIoFixture.PRINTOUT)),
                "Incorrect printout or paper count")), () -> true, 5, () -> {}));
        steps.add(new Step("eio-sheet", () -> server(p ->
                EnderIoFixture.holdPrintout(p, Client.item(EnderIoFixture.PRINTOUT), false)),
                () -> mc.player.getMainHandItem().is(Client.item(EnderIoFixture.PRINTOUT)), 8, () -> {}));
        steps.add(new Step("eio-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step("eio-rename", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu,
                10, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step("eio-suffix", () -> {
            Client.click(containerScreen(), 121, 30);
            EnderIoFixture.typeName(containerScreen(), "2");
        }, () -> containerScreen().children().stream().anyMatch(widget ->
                widget instanceof net.minecraft.client.gui.components.EditBox box && box.getValue().equals("Home2")),
                8, () -> capture("eio-printout", EnderIoFixture.PRINTOUT)));
        // The native editor has no inventory slots. Its client hand refreshes after close.
        steps.add(new Step("eio-sheet-authority", () -> server(p -> require(EnderIoFixture.renamed(p, false),
                "Printout name did not reach its server stack")), () -> true, 5, () -> {}));
        steps.add(new Step("eio-sheet-ok", () -> Client.click(containerScreen(), 156, 96),
                () -> Client.screen(mc) == null && EnderIoFixture.renamed(mc.player, false), 6, () -> {}));
        steps.add(new Step("eio-sheet-stored", () -> server(p -> require(EnderIoFixture.renamed(p, false),
                "Rename consumed a second sheet or did not persist")), () -> true, 5, () -> {}));
    }

    private void editEnderFilter(String name, String id, EnderIoFixture.Edit edit) {
        Runnable sample = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(9 * edit.rows()));
        steps.add(new Step(name + "-pickup", sample, () -> mc.player.containerMenu.getCarried().getCount()
                == edit.sample().getCount(), 6, () -> {}));
        steps.add(new Step(name + "-copy", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> edit.matches(mc.player.containerMenu), 8, () -> require(mc.player.containerMenu.getCarried().getCount()
                        == edit.sample().getCount(), "Ghost consumed the sample")));
        steps.add(new Step(name + "-return", sample, () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        steps.add(new Step(name + "-deny", () -> Client.click(containerScreen(), edit.toggleX(), 35 + 18 * edit.rows()),
                () -> edit.saved(mc.player.containerMenu), 8, () -> {}));
        steps.add(new Step(name + "-back", () -> Client.click(containerScreen(), 11, 11),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 6, () -> {}));
        steps.add(new Step(name + "-resneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> {}));
        steps.add(new Step(name + "-reload", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && edit.saved(mc.player.containerMenu), 12, () -> {
                    mc.options.keyShift.setDown(false);
                    capture(name + "-loaded", id);
                }));
        steps.add(new Step(name + "-server", () -> server(p -> require(edit.saved(p.containerMenu),
                "Server did not restore filter " + name)), () -> true, 3, () -> {}));
    }

    private void requesterAuthority(String label, RequestState expected) {
        steps.add(new Step(label + "-authority", () -> server(p -> require(
                expected.stored(mc.getSingleplayerServer(), p, origin, plan.minecraft),
                "Server request or template stock diverged at " + label)), () -> true, 4, () -> {}));
    }

    private void requesterToggle(String label, String id, RequestState before, RequestState after) {
        steps.add(new Step(label + "-row", () -> {}, () -> before.shown(containerScreen()), 6, () -> {}));
        steps.add(new Step(label, () -> AeRequesterFixture.toggle(containerScreen(), (x, y) ->
                Client.clickAbsolute(containerScreen(), x, y), false), () -> after.shown(containerScreen()), 8, () -> capture(label, id)));
        requesterAuthority(label, after);
    }

    private void requesterScroll(String id) {
        steps.add(new Step("ae2-request-bottom", () -> AeRequesterFixture.scroll(containerScreen(), containerScreen(),
                plan.minecraft, true), () -> RequestState.EMPTY.shown(containerScreen(), true), 6, () -> {}));
        for (boolean disable : new boolean[]{true, false}) {
            var label = disable ? "ae2-request-tail-disabled" : "ae2-request-tail-restored";
            var after = disable ? RequestState.DISABLED : RequestState.EMPTY;
            steps.add(new Step(label, () -> AeRequesterFixture.toggle(containerScreen(), (x, y) ->
                    Client.clickAbsolute(containerScreen(), x, y), true), () -> after.shown(containerScreen(), true),
                    8, () -> capture(label, id)));
            steps.add(new Step(label + "-authority", () -> server(p -> require(RequestState.ACTIVE.stored(
                    mc.getSingleplayerServer(), p, origin, plan.minecraft, disable),
                    "Wrong requester changed at " + label)), () -> true, 4, () -> {}));
        }
        steps.add(new Step("ae2-request-return", () -> AeRequesterFixture.scroll(containerScreen(), containerScreen(),
                plan.minecraft, false), () -> RequestState.ACTIVE.shown(containerScreen()), 6,
                () -> capture("ae2-request-return", id)));
        requesterAuthority("ae2-request-return", RequestState.ACTIVE);
        if (plan.scenario.equals("aerequests")) for (var step : AeRequesterFixture.Change.values()) {
            steps.add(new Step(step.label, () -> {
                if (step.typing()) step.search(containerScreen(), containerScreen(),
                        (x, y) -> Client.clickAbsolute(containerScreen(), x, y), plan.minecraft);
                else server(p -> step.change(mc.getSingleplayerServer(), origin));
            }, () -> (step.typing() || pending.isDone()) && (step == AeRequesterFixture.Change.DISCONNECT
                    || step.shown(containerScreen())), 12, () -> {
                // Record whether the unmodified terminal retains its cached rows without power.
                if (step == AeRequesterFixture.Change.DISCONNECT)
                    System.out.println("Native requester cleared while offline=" + step.shown(containerScreen()));
                capture(step.label, id);
            }));
        }
        if (plan.scenario.equals("aerequests")) requesterAuthority("ae2-request-reconnect", RequestState.ACTIVE);
    }

    private void requesterNumbers(String label, String id, RequestState before, RequestState after) {
        steps.add(new Step(label + "-row", () -> {}, () -> before.shown(containerScreen()), 6, () -> {}));
        steps.add(new Step(label, () -> AeRequesterFixture.edit(containerScreen(), containerScreen(),
                (x, y) -> Client.clickAbsolute(containerScreen(), x, y), plan.minecraft, id.equals(AeRequesterFixture.TERMINAL)),
                () -> after.shown(containerScreen()), 8, () -> capture(label, id)));
        requesterAuthority(label, after);
    }

    private void requester() {
        requesterToggle("ae2-request-disabled", AeRequesterFixture.BLOCK, RequestState.EMPTY, RequestState.DISABLED);
        Runnable source = () -> Client.click(containerScreen(), playerSource(AeRequesterFixture.SOURCE));
        steps.add(new Step("ae2-request-pick", source, () -> mc.player.containerMenu.getCarried().getCount() == 3, 6, () -> {}));
        steps.add(new Step("ae2-request-template", () -> Client.click(containerScreen(), AeRequesterFixture.ghost(containerScreen(), false)),
                () -> RequestState.TEMPLATE.shown(containerScreen()) && mc.player.containerMenu.getCarried().getCount() == 3,
                8, () -> capture("ae2-request-template", AeRequesterFixture.BLOCK)));
        steps.add(new Step("ae2-request-return", source, () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        requesterAuthority("ae2-request-template", RequestState.TEMPLATE);
        requesterNumbers("ae2-request-submit", AeRequesterFixture.BLOCK, RequestState.TEMPLATE, RequestState.SUBMITTED);
    }

    private void removeRequester() {
        steps.add(new Step("ae2-request-reset", () -> server(p -> AeRequesterFixture.remove(mc.getSingleplayerServer(), origin)),
                () -> true, 5, () -> {}));
    }

    private void terminalActions(String label, String id) {
        if (id.equals(AeRequesterFixture.TERMINAL)) {
            requesterNumbers("ae2-request-enter", id, RequestState.SUBMITTED, RequestState.EDITED);
            requesterToggle("ae2-request-terminal-active", id, RequestState.EDITED, RequestState.ACTIVE);
            requesterScroll(id);
        }
        if (id.equals(AeRequesterFixture.WIRELESS))
            requesterToggle("ae2-request-wireless-disabled", id, RequestState.ACTIVE, RequestState.EDITED);
        if (id.equals(AeCardFixture.ITEM)) {
            boolean legacy = plan.minecraft.equals("1.20.1");
            for (var action : AeCardFixture.steps(label, legacy)) {
                steps.add(new Step(action.label, () -> action.press(containerScreen(),
                        (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                        () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                                && view.getMenu() == mc.player.containerMenu && action.ready(view)
                                && (action != AeCardFixture.Step.REOPEN ||
                                    AeCardFixture.Capacity.REMOVE.visible(view, view.getMenu())),
                        12, () -> capture(action.label, id)));
                if (action == AeCardFixture.Step.REOPEN) {
                    steps.add(new Step(action.label + "-server", () -> server(p -> require(
                            AeCardFixture.Capacity.REMOVE.stored(p.containerMenu, p, Client.item(AeCardFixture.CAPACITY)),
                            "Reopened card lost filters or capacity")), () -> true, 3, () -> {}));
                }
                for (var edit : AeCardFixture.edits(action, legacy)) {
                    steps.add(new Step(edit.label, () -> Client.click(containerScreen(), edit.x(legacy), edit.y(legacy), edit.button),
                            () -> edit.visible(containerScreen()), 6, () -> capture(edit.label, id)));
                    steps.add(new Step(edit.label + "-server", () -> server(p -> require(
                            edit.stored(p.containerMenu), "Server did not retain " + edit.label)), () -> true, 3, () -> {}));
                }
                if (!legacy && action == AeCardFixture.Step.EXPORT) {
                    for (var change : AeCardFixture.Capacity.values()) {
                        steps.add(new Step(change.label, () -> {
                            var view = containerScreen();
                            if (change == AeCardFixture.Capacity.SELECT) {
                                Client.click(view, 49, 145 + 18 * change.count);
                                return;
                            }
                            var slot = change.playerSlot >= 0 ? playerSource(change.playerSlot)
                                    : view.getMenu().getSlot(AeCardFixture.Capacity.installedSlot(
                                            view.getMenu(), Client.item(AeCardFixture.CAPACITY)));
                            HostedInput.shiftClick(view, plan.minecraft, (int) screenField(view, "leftPos") + slot.x + 8,
                                    (int) screenField(view, "topPos") + slot.y + 8);
                        }, () -> change.visible(containerScreen(), mc.player.containerMenu),
                                10, () -> capture(change.label, id)));
                        steps.add(new Step(change.label + "-server", () -> server(p -> require(
                                change.stored(p.containerMenu, p, Client.item(AeCardFixture.CAPACITY)),
                                "Card count or filter mismatch at " + change.label)), () -> true, 3, () -> {}));
                    }
                }
            }
            return;
        }
        if (id.equals(UniversalTerminalFixture.ITEM)) {
            boolean worn = plan.scenario.equals("aeworn") && !plan.minecraft.equals("26.2");
            for (var mode : UniversalTerminalFixture.Switch.installed(false)) {
                if (plan.minecraft.equals("1.21.1"))
                    steps.add(new Step(mode.label + "-panel", () -> UniversalTerminalFixture.openPanel(containerScreen(),
                            (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                            () -> UniversalTerminalFixture.panelVisible(containerScreen()),
                            5, () -> capture(mode.label + "-panel", id)));
                steps.add(new Step(mode.label, () -> mode.select(containerScreen(),
                        (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                        () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                                && view.getMenu() == mc.player.containerMenu
                                && mode.ready(view, UniversalTerminalFixture.source(mc.player, worn)),
                        12, () -> capture(mode.label, id)));
                steps.add(new Step(mode.label + "-server", () -> server(p -> require(
                        UniversalTerminalFixture.source(p, worn).is(Client.item(id))
                                && mode.selected(UniversalTerminalFixture.source(p, worn)),
                        "Server did not retain " + mode.label)), () -> true, 3, () -> {}));
            }
            return;
        }
        for (var action : WirelessTerminalFixture.actions(id, plan.scenario.equals("aefabric"))) {
            steps.add(new Step(action.label(), () -> action.press(containerScreen(),
                    (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && view.getMenu() == mc.player.containerMenu && action.ready(view, view.getMenu()),
                    12, () -> capture(action.label(), id)));
            if (action.extendedCrafting())
                steps.add(new Step(action.label() + "-server", () -> server(p -> require(
                        action.selected(p.containerMenu), "Server mode mismatch at " + action.label())),
                        () -> true, 3, () -> {}));
            if (action.expandedProcessing(plan.scenario.equals("aeaddons") && plan.minecraft.equals("1.20.1"))) patternAmounts(id);
        }
    }

    private void patternAmounts(String id) {
        steps.add(new Step("ae2-expanded-inputs", () -> server(p -> PatternAmount.seed(p.containerMenu)),
                () -> PatternAmount.initial(mc.player.containerMenu), 5, () -> {}));
        for (var amount : PatternAmount.values()) {
            steps.add(new Step(amount.label, () -> amount.press(containerScreen(),
                    (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                    () -> amount.matches(mc.player.containerMenu), 8, () -> capture(amount.label, id)));
            steps.add(new Step(amount.label + "-server", () -> server(p -> require(
                    amount.matches(p.containerMenu), "Server pattern quantity mismatch for " + amount.label)),
                    () -> true, 3, () -> {}));
        }
        if (!plan.minecraft.equals("1.20.1")) return;
        steps.add(new Step("ae2-expanded-name", () -> AePatternNameFixture.open(mc.player.containerMenu,
                slot -> Client.click(containerScreen(), slot.x + 8, slot.y + 8, 2)),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && AePatternNameFixture.editing(view),
                8, () -> capture("ae2-expanded-name", id)));
        steps.add(new Step("ae2-expanded-edit", () -> AePatternNameFixture.edit(containerScreen()),
                () -> true, 6, () -> capture("ae2-expanded-edit", id)));
        steps.add(new Step("ae2-expanded-rename", () -> AePatternNameFixture.confirm(containerScreen(),
                (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && !AePatternNameFixture.editing(view)
                        && AePatternNameFixture.renamed(mc.player.containerMenu), 8, () -> capture("ae2-expanded-rename", id)));
        steps.add(new Step("ae2-expanded-rename-server", () -> server(p -> require(
                AePatternNameFixture.renamed(p.containerMenu), "Server did not retain the item, count and custom name")),
                () -> true, 3, () -> {}));
    }

    private void stationButton(Direction side) {
        stationButton(StationFixture.Control.tab(side));
    }

    private void stationButton(StationFixture.Control control) {
        var button = control.widget(containerScreen());
        Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2,
            button.getY() + button.getHeight() / 2);
    }

    private void stationReopen(String id) {
        close("station-save", false);
        steps.add(new Step("station-reopen", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin)),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && StationFixture.reopened(mc.player.containerMenu),
                10, () -> capture("station-reopened", id)));
        var neighbors = new StationFixture.Neighbors();
        steps.add(new Step("station-add-four", () -> server(p -> neighbors.add(Client.level(p), origin)),
                () -> StationFixture.Neighbors.discovered(mc.player.containerMenu, true), 9, () -> capture("station-six", id)));
        for (var side : Direction.values()) {
            steps.add(new Step("station-side-" + side.name().toLowerCase(java.util.Locale.ROOT), () -> stationButton(side),
                    () -> StationFixture.side(mc.player.containerMenu, side), 7, () -> server(p -> require(
                            StationFixture.side(p.containerMenu, side) && p.containerMenu.getCarried().isEmpty(),
                            "Wrong server-side station neighbor " + side))));
        }
        steps.add(new Step("station-remove-four", () -> server(p -> neighbors.remove(Client.level(p), origin)),
                () -> StationFixture.Neighbors.discovered(mc.player.containerMenu, false), 9, () -> {}));
    }

    private void stationTweak(CraftingTweakFixture action) {
        var first = mc.player.containerMenu.getSlot(1);
        Client.click(containerScreen(), first.x - 11, first.y + action.row * 18 + 8);
    }

    private void stationStore(String id) {
        steps.add(new Step("station-store-pick", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(10)),
                () -> mc.player.containerMenu.getCarried().is(Items.IRON_INGOT)
                    && mc.player.containerMenu.getCarried().getCount() == 5, 7, () -> {}));
        for (boolean returned : List.of(false, true)) {
            String label = returned ? "station-stored" : "station-to-store";
            steps.add(new Step(label, () -> {
                if (returned) stationButton(StationFixture.Control.STORE);
                else Client.click(containerScreen(), mc.player.containerMenu.getSlot(1));
            }, () -> mc.player.containerMenu.getCarried().isEmpty() && StationFixture.storing(mc.player.containerMenu, returned),
                    8, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    StationFixture.conserved(Client.level(p), origin, p, p.containerMenu, p.containerMenu.getCarried(), returned),
                    "Incorrect station stock after " + label)), () -> true, 4, () -> {}));
        }
    }

    private void inheritedActions(InheritedMenus fixture) {
        String name = fixture.label;
        steps.add(new Step(name + "-server", () -> server(p -> require(fixture.valid(p, p.containerMenu),
                "Unexpected server provider for " + name)), () -> pending.isDone() && mc.player.experienceLevel == 10,
                4, () -> {}));
        steps.add(new Step(name + "-place", () -> {
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.playerSlot));
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.input));
        }, () -> mc.player.containerMenu.getSlot(fixture.input).hasItem()
                && mc.player.containerMenu.getCarried().isEmpty(), 7, () -> {}));
        if (fixture == InheritedMenus.COPPER) {
            steps.add(new Step(name + "-rename", () -> {
                Client.click(containerScreen(), 130, 29);
                CreativeInput.type(containerScreen(), "x", true);
            }, () -> fixture.ready(mc.player.containerMenu.getSlot(fixture.output).getItem()), 6, () -> {}));
        }
        steps.add(new Step(name + "-preview", () -> {},
                () -> fixture.ready(mc.player.containerMenu.getSlot(fixture.output).getItem()),
                8, () -> capture(name + "-ready", fixture.block)));
        steps.add(new Step(name + "-take", () -> {
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.output));
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.playerSlot));
        }, () -> fixture.conserved(mc.player, mc.player.containerMenu), 6, () -> server(p -> require(
                fixture.conserved(p, p.containerMenu), "Lost item or wrong XP cost for " + name))));
    }

    private void stationControls(String name, String id) {
        boolean slab = name.equals("station-slab");
        boolean tweaks = loaded.containsKey("craftingtweaks");
        steps.add(new Step(name + "-menu", () -> {}, () -> StationFixture.menu(mc.player.containerMenu, slab), 6, () -> {}));
        if (slab) {
            steps.add(new Step("station-result", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(Items.BIRCH_PLANKS)
                    && mc.player.containerMenu.getCarried().getCount() == 4, 6, () -> {}));
            steps.add(new Step("station-put", () -> {
                var slot = mc.player.containerMenu.slots.subList(64, 100).stream().filter(s -> !s.hasItem()).findFirst().orElseThrow();
                Client.click(containerScreen(), slot);
            }, () -> mc.player.containerMenu.getCarried().isEmpty() && StationFixture.cleared(mc.player.containerMenu), 7, () -> {}));
        } else {
            steps.add(new Step("station-west", () -> {}, () -> StationFixture.side(mc.player.containerMenu, Direction.WEST), 6, () -> {}));
            steps.add(new Step("station-east", () -> stationButton(Direction.EAST),
                () -> StationFixture.side(mc.player.containerMenu, Direction.EAST), 8, () -> capture("station-east", id)));
            stationReopen(id);
            for (var preference : StationFixture.Preference.values()) {
                steps.add(new Step(preference.label, () -> stationButton(preference.button), () -> true, 8, () -> {
                    if (preference == StationFixture.Preference.REPEAT) capture(preference.label, id);
                }));
                steps.add(new Step(preference.label + "-server", () -> server(p -> require(
                        preference.matches(p.containerMenu), "Station ignored " + preference.label)), () -> true, 4, () -> {}));
            }
            steps.add(new Step("station-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(10)),
                () -> mc.player.containerMenu.getCarried().is(Items.IRON_INGOT)
                    && mc.player.containerMenu.getCarried().getCount() == 5, 6, () -> {}));
            steps.add(new Step("station-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(10)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && StationFixture.side(mc.player.containerMenu, Direction.EAST), 7, () -> {}));
            steps.add(new Step("station-clear", () -> {
                // StationScreen hides its own Clear button when Crafting Tweaks is installed.
                if (tweaks) stationTweak(CraftingTweakFixture.CLEAR);
                else stationButton(StationFixture.Control.CLEAR);
            }, () -> StationFixture.cleared(mc.player.containerMenu), 7, () -> capture("station-cleared", id)));
        }
        steps.add(new Step(name + "-server", () -> server(p -> require(
            StationFixture.balanced(p, p.containerMenu, p.containerMenu.getCarried(), slab), "Station item imbalance " + name)),
            () -> true, 6, () -> {}));
        if (!slab) {
            stationStore(id);
            steps.add(new Step("station-add-barrel", () -> server(p -> StationFixture.northBarrel(Client.level(p), origin, true)),
                () -> StationFixture.northVisible(mc.player.containerMenu), 8, () -> {}));
            steps.add(new Step("station-switch-north", () -> stationButton(Direction.NORTH),
                () -> StationFixture.northSelected(mc.player.containerMenu), 8, () -> capture("station-north", id)));
            steps.add(new Step("station-remove-barrel", () -> server(p -> StationFixture.northBarrel(Client.level(p), origin, false)),
                () -> StationFixture.rediscovered(mc.player.containerMenu), 8, () -> capture("station-rediscovered", id)));
            steps.add(new Step("station-rediscovered-server", () -> server(p -> require(
                StationFixture.rediscovered(p.containerMenu) && p.containerMenu.getCarried().isEmpty(),
                "Station did not reselect a remaining barrel")), () -> true, 6, () -> {}));
            if (tweaks) {
                steps.add(new Step("station-tweak-seed", () -> server(p -> CraftingTweakFixture.seed(p.containerMenu)),
                        () -> CraftingTweakFixture.seeded(mc.player.containerMenu, mc.player), 8, () -> {}));
                for (var action : CraftingTweakFixture.values()) {
                    String label = action.label.replace("table-", "station-tweak-");
                    steps.add(new Step(label, () -> stationTweak(action),
                            () -> action.matches(mc.player.containerMenu, mc.player), 8, () -> capture(label, id)));
                    steps.add(new Step(label + "-server", () -> server(p -> require(
                            action.matches(p.containerMenu, p) && StationFixture.rediscovered(p.containerMenu),
                            "Crafting Tweaks changed the wrong station inventory after " + label)), () -> true, 4, () -> {}));
                }
            }
        }
    }

    private void pipeControls(String id) {
        for (int index : new int[]{11, 12}) {
            steps.add(new Step("pipe-hover-" + index, () -> {
                var view = containerScreen();
                var slot = playerSource(index);
                pointer(mc, view, (int) screenField(view, "leftPos") + slot.x + 8,
                        (int) screenField(view, "topPos") + slot.y + 8);
            }, () -> true, 5, () -> {}));
            steps.add(new Step("pipe-sample-" + index, () -> {
                var view = containerScreen();
                var slot = playerSource(index);
                HostedInput.shiftClick(view, plan.minecraft, (int) screenField(view, "leftPos") + slot.x + 8,
                        (int) screenField(view, "topPos") + slot.y + 8);
            }, () -> index == 11
                    ? PipeFixture.saved(mc.player.containerMenu, PipeFixture.ITEM, "minecraft:diamond", "minecraft:emerald")
                    : PipeFixture.saved(mc.player.containerMenu, PipeFixture.ITEM, "minecraft:diamond", "minecraft:emerald",
                            "minecraft:gold_ingot"), 8, () -> capture("pipe-sample-" + index, id)));
        }
        for (int wheel : new int[]{-1, 1}) {
            steps.add(new Step(wheel < 0 ? "pipe-down" : "pipe-up", () -> {
                var view = containerScreen();
                HostedInput.scroll(view, plan.minecraft, (int) screenField(view, "leftPos") + 60,
                        (int) screenField(view, "topPos") + 18, wheel);
            }, () -> PipeFixture.listState(containerScreen(), "getOffset", wheel < 0 ? 1 : 0),
                    6, () -> { if (wheel < 0) capture("pipe-wheel", id); }));
        }
        steps.add(new Step("pipe-select", () -> Client.click(containerScreen(), 60, 18),
                () -> PipeFixture.listState(containerScreen(), "getSelected", 0), 6, () -> {}));
        pipePage(id, "pipe-inspect", "editFilterButton", "FilterScreen");
        steps.add(new Step("pipe-prior", () -> {}, () -> PipeFixture.ITEM.equals(
                PipeFixture.itemField(containerScreen()).getValue()), 5, () -> {}));
        steps.add(new Step("pipe-editor-hover", () -> {
            var view = containerScreen();
            var slot = playerSource(11);
            pointer(mc, view, (int) screenField(view, "leftPos") + slot.x + 8,
                    (int) screenField(view, "topPos") + slot.y + 8);
        }, () -> true, 5, () -> {}));
        steps.add(new Step("pipe-editor-shift", () -> {
            var view = containerScreen();
            var slot = playerSource(11);
            HostedInput.shiftClick(view, plan.minecraft, (int) screenField(view, "leftPos") + slot.x + 8,
                    (int) screenField(view, "topPos") + slot.y + 8);
        }, () -> "minecraft:emerald".equals(PipeFixture.itemField(containerScreen()).getValue())
                && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> capture("pipe-editor-shift", id)));
        steps.add(new Step("pipe-editor-clear", () -> {
            var view = containerScreen();
            HostedInput.shiftClick(view, plan.minecraft, (int) screenField(view, "leftPos") + 16,
                    (int) screenField(view, "topPos") + 26);
        }, () -> PipeFixture.itemField(containerScreen()).getValue().isEmpty(), 6, () -> {}));
        steps.add(new Step("pipe-editor-pick", () -> Client.click(containerScreen(), playerSource(12)),
                () -> mc.player.containerMenu.getCarried().getCount() == 5, 6, () -> {}));
        steps.add(new Step("pipe-editor-copy", () -> Client.click(containerScreen(), 16, 26),
                () -> "minecraft:gold_ingot".equals(PipeFixture.itemField(containerScreen()).getValue())
                        && mc.player.containerMenu.getCarried().getCount() == 5, 6, () -> capture("pipe-editor-copy", id)));
        steps.add(new Step("pipe-editor-return", () -> Client.click(containerScreen(), playerSource(12)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        pipePage(id, "pipe-discard", "cancelButton", "ExtractScreen");
        steps.add(new Step("pipe-cancelled", () -> server(p -> require(
                PipeFixture.originalFilter(p, p.containerMenu), "Cancel changed filter or physical stock")),
                () -> PipeFixture.originalFilter(mc.player, mc.player.containerMenu), 5, () -> {}));
        steps.add(new Step("pipe-reselect", () -> Client.click(containerScreen(), 60, 18),
                () -> PipeFixture.listState(containerScreen(), "getSelected", 0), 6, () -> {}));
        steps.add(new Step("pipe-remove", () -> Client.click(containerScreen(), 148, 89),
                () -> PipeFixture.finalStock(mc.player, mc.player.containerMenu), 7, () -> capture("pipe-removed", id)));
        steps.add(new Step("pipe-route-select", () -> Client.click(containerScreen(), 60, 18),
                () -> PipeFixture.listState(containerScreen(), "getSelected", 0), 6, () -> {}));
        pipePage(id, "pipe-route-edit", "editFilterButton", "FilterScreen");
        for (String pass : List.of("set", "reset")) {
            steps.add(new Step("pipe-route-pick-" + pass, () -> Client.click(containerScreen(), playerSource(13)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 1, 6, () -> {}));
            steps.add(new Step("pipe-route-" + pass, () -> Client.click(containerScreen(), 16, 91),
                    () -> mc.player.containerMenu.getCarried().getCount() == 1
                            && PipeFixture.itemField(containerScreen()).getValue().equals("minecraft:diamond")
                            && PipeFixture.routeEdit(mc.player.containerMenu, true), 6, () -> {}));
            steps.add(new Step("pipe-route-store-" + pass, () -> Client.click(containerScreen(), playerSource(13)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 6,
                    () -> { if (pass.equals("reset")) capture("pipe-route", id); }));
            if (pass.equals("set")) steps.add(new Step("pipe-route-clear", () -> Client.click(containerScreen(), 16, 91),
                    () -> PipeFixture.itemField(containerScreen()).getValue().equals("minecraft:diamond")
                            && PipeFixture.routeEdit(mc.player.containerMenu, false), 6, () -> {}));
        }
        pipePage(id, "pipe-route-saved", "submitButton", "ExtractScreen");
        steps.add(new Step("pipe-route-verify", () -> server(p -> require(
                PipeFixture.routed(p, p.containerMenu) && PipeFixture.finalStock(p, p.containerMenu),
                "Selected route or inventory changed")), () -> PipeFixture.routed(mc.player, mc.player.containerMenu),
                5, () -> {}));
        for (var control : PipeFixture.Control.values()) {
            String label = "pipe-mode-" + control.name().toLowerCase(java.util.Locale.ROOT);
            var prior = new java.util.concurrent.atomic.AtomicReference<Enum<?>>();
            steps.add(new Step(label, () -> {
                prior.set(control.value(mc.player.containerMenu));
                Client.click(containerScreen(), 17, control.y);
            }, () -> control.value(mc.player.containerMenu) != prior.get(), 7, () -> {
                if (control == PipeFixture.Control.FILTER) capture("pipe-controls", id);
            }));
            steps.add(new Step(label + "-verify", () -> {
                var expected = control.value(mc.player.containerMenu);
                server(p -> require(control.value(p.containerMenu) == expected, "Wrong " + label));
            }, () -> true, 5, () -> {}));
        }
        steps.add(new Step("pipe-stock", () -> server(p -> require(PipeFixture.finalStock(p, p.containerMenu),
                "Lost filter stock")), () -> PipeFixture.finalStock(mc.player, mc.player.containerMenu), 5, () -> {}));
        if (PipeFixture.classic(plan.minecraft)) {
            pipePage(id, "pipe-jei-editor", "addFilterButton", "FilterScreen");
            steps.add(new Step("pipe-jei-applied", () -> nativePipeSample(16, 26),
                    () -> PipeFixture.itemField(containerScreen()).getValue().equals("minecraft:crafting_table"),
                    6, () -> capture("pipe-jei-applied", id)));
            steps.add(new Step("pipe-jei-server", () -> server(p -> require(PipeFixture.finalStock(p, p.containerMenu)
                    && p.getInventory().countItem(Items.CRAFTING_TABLE) == 0, "Premature Pipez edit")),
                    () -> true, 5, () -> {}));
            pipePage(id, "pipe-jei-saved", "submitButton", "ExtractScreen");
            steps.add(new Step("pipe-jei-verify", () -> server(p -> require(PipeFixture.catalogSaved(p.containerMenu),
                    "Lost submitted Pipez filter")), () -> PipeFixture.catalogSaved(mc.player.containerMenu), 5, () -> {}));
        }
    }

    private boolean flowTabOpen() {
        try {
            var field = Class.forName("dev.technici4n.moderndynamics.client.screen.AttachedIoScreen")
                    .getDeclaredField("redstoneTabOpen");
            field.setAccessible(true);
            return field.getBoolean(containerScreen());
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot observe Modern Dynamics tab", failure);
        }
    }

    private void flowTab(String io, String id, boolean open) {
        String action = io + (open ? "-open-tab" : "-folded");
        boolean sdl = plan.scenario.equals("flow") && plan.minecraft.equals("26.3");
        steps.add(new Step(action, () -> Client.click(containerScreen(), 187, 15), () -> true, 9, () -> {
            if (sdl && flowTabOpen() != open) {
                missedFlowClicks.add(action);
                System.err.println("Modern Dynamics missed SDL left at " + action
                        + ". Reference will fail. Continuing with diagnostic legacy input only.");
                capture(action + "-missed-physical", id);
            } else if (!open) capture(flowFrame(io, action), id);
        }));
        if (sdl) steps.add(new Step(action + "-legacy-diagnostic", () -> {
            if (missedFlowClicks.contains(action)) Client.click(containerScreen(), 187, 15, 0);
        }, () -> flowTabOpen() == open, 9, () -> {
            if (!open && missedFlowClicks.contains(action)) capture(flowFrame(io, action), id);
        }));
    }

    private String flowFrame(String io, String name) {
        return missedFlowClicks.contains(io + "-open-tab") || missedFlowClicks.contains(io + "-folded")
                ? name + "-diagnostic" : name;
    }

    private static boolean originalBucket(net.minecraft.world.entity.player.Player player) {
        var inventory = player.getInventory();
        var menu = player.containerMenu;
        return inventory.getItem(0).is(Items.WATER_BUCKET) && inventory.countItem(Items.WATER_BUCKET) == 1
                && inventory.getItem(10).isEmpty() && menu.getCarried().isEmpty()
                && PipeFixture.sampled(menu, true, false) && PipeFixture.upgraded(menu) && PipeFixture.high(menu);
    }

    private void nativePipeSample(int x, int y) {
        var view = containerScreen();
        NativeJei.sample(view, new ItemStack(Items.CRAFTING_TABLE),
                (int) screenField(view, "leftPos") + x, (int) screenField(view, "topPos") + y);
    }

    private void pipePage(String id, String capture, String field, String page) {
        steps.add(new Step(capture, () -> {
            var button = PipeFixture.button(containerScreen(), field);
            Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && view.getMenu() == mc.player.containerMenu && view.getClass().getSimpleName().equals(page),
                8, () -> capture(capture, id)));
    }

    private void transportFilter(String name, String id) {
        boolean stale = name.equals("transporter-item") && plan.minecraft.equals("26.1.2");
        steps.add(new Step(name + "-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> IndustrialFixture.sample(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step(name + "-copy", () -> Client.click(containerScreen(), 29, 29),
                () -> IndustrialFixture.sample(mc.player.containerMenu.getCarried())
                        && TransportFixture.filtered(mc.level, origin, mc.player.containerMenu, name, plan.minecraft, !stale),
                9, () -> server(p -> require(IndustrialFixture.sample(p.containerMenu.getCarried())
                        && p.getInventory().getItem(9).isEmpty()
                        && TransportFixture.filtered(Client.level(p), origin, p.containerMenu, name, plan.minecraft, true),
                        "Server did not retain the source stack and copy the ghost"))));
        steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && IndustrialFixture.sample(playerSource(9).getItem()),
                7, () -> {}));
        for (boolean set : List.of(true, false)) {
            var action = name + (set ? "-ghost" : "-cleared");
            steps.add(new Step(action, () -> {
                if (set) Client.hover(mc, containerScreen(), 29, 29);
                else Client.click(containerScreen(), 29, 29);
            }, () -> TransportFixture.filtered(mc.level, origin, mc.player.containerMenu, name, plan.minecraft, set != stale),
                    8, () -> capture(stale ? action + "-stale" : action, id)));
            steps.add(new Step(action + "-server", () -> server(p -> require(
                    TransportFixture.balanced(p, Client.level(p), origin, p.containerMenu, name, plan.minecraft, set),
                    "Ghost or inventory changed after " + action)), () -> true, 4, () -> {}));
            if (stale) reloadTransporter(name, id, action, set);
        }
    }

    // Original IF 3.7.5 omits the connector map from live updates. Require the
    // actual disagreement, then observe the original artwork after re-tracking
    // the chunk. The desktop probe requires immediate agreement without travel.
    private void reloadTransporter(String name, String id, String action, boolean set) {
        close(action, false);
        steps.add(new Step(action + "-leave", () -> server(p -> {
            var away = origin.offset(512, 0, 0);
            Client.level(p).setBlockAndUpdate(away.below(), Blocks.STONE.defaultBlockState());
            travel(away);
        }), () -> mc.level.getBlockEntity(origin) == null && mc.player.blockPosition().getX() > origin.getX() + 500, 5, () -> {}));
        steps.add(new Step(action + "-return", () -> server(p -> travel(origin.offset(-2, 0, 0))),
                () -> mc.level.getBlockEntity(origin) != null && TransportFixture.ready(mc.level, origin, name),
                8, () -> HostedInput.aim(mc, TransportFixture.hit(mc, origin, name).getLocation())));
        steps.add(new Step(action + "-reopen", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                TransportFixture.hit(mc, origin, name)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && view.getMenu() == mc.player.containerMenu && TransportFixture.selected(mc.level, origin, view.getMenu(), name)
                && TransportFixture.filtered(mc.level, origin, view.getMenu(), name, plan.minecraft, set), 8,
                () -> Client.hover(mc, containerScreen(), 29, 29)));
        steps.add(new Step(action + "-reloaded", () -> server(p -> require(
                TransportFixture.balanced(p, Client.level(p), origin, p.containerMenu, name, plan.minecraft, set),
                "Ghost or inventory changed after reloading " + action)),
                () -> IndustrialFixture.sample(playerSource(9).getItem()) && mc.player.containerMenu.getCarried().isEmpty(),
                5, () -> capture(action + "-reloaded", id)));
    }

    private void travel(BlockPos destination) {
        var server = mc.getSingleplayerServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(),
                "tp @a " + (destination.getX() + 0.5) + " " + destination.getY() + " " + (destination.getZ() + 0.5));
    }

    private void placedBackpack() {
        String name = IndustrialFixture.PLACED;
        String id = IndustrialFixture.PLACED_BLOCK;
        steps.add(new Step(name + "-floor", () -> server(p -> IndustrialFixture.prepareFloor(Client.level(p), origin)),
                () -> mc.level.isEmptyBlock(origin) && mc.level.getBlockState(origin.below()).is(Blocks.STONE)
                        && mc.player.getMainHandItem().is(Client.item("industrialforegoing:infinity_backpack")), 4, () -> {}));
        steps.add(new Step(name + "-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), 6, () -> server(p -> require(p.isShiftKeyDown()
                        && p.getMainHandItem().is(Client.item("industrialforegoing:infinity_backpack")),
                        "Server not ready to place Infinity Backpack"))));
        steps.add(new Step(name + "-put", () -> IndustrialFixture.useBag(mc, origin, true),
                () -> mc.player.getMainHandItem().isEmpty() && mc.level.getBlockState(origin).getBlock() == Client.block(id),
                9, () -> mc.options.keyShift.setDown(false)));
        steps.add(new Step(name + "-release", () -> {}, () -> !mc.player.isShiftKeyDown(), 5, () -> {}));
        steps.add(new Step("open-" + name, () -> IndustrialFixture.useBag(mc, origin, false),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                        && IndustrialFixture.placed(view.getMenu(), mc.level, origin, true), 10, () -> capture(name, id)));
        infinity(name, id);
        close(name, false);
    }

    private void infinity(String name, String id) {
        boolean placed = name.equals(IndustrialFixture.PLACED);
        boolean bag = placed || name.equals(IndustrialFixture.BAG);
        for (boolean enabled : List.of(false, true)) {
            var state = name + (enabled ? "-restored" : "-paused");
            steps.add(new Step(state, () -> Client.click(containerScreen(), bag ? 188 : 61, bag ? 61 : 43),
                    () -> placed ? IndustrialFixture.placed(mc.player.containerMenu, mc.level, origin, enabled)
                            : IndustrialFixture.charging(mc.player.getMainHandItem()) == enabled, 10, () -> capture(state, id)));
            steps.add(new Step(state + "-server", () -> server(p -> require(
                    placed ? IndustrialFixture.placed(p.containerMenu, Client.level(p), origin, enabled)
                            : IndustrialFixture.charging(p.getMainHandItem()) == enabled, "Wrong charging setting")),
                    () -> true, 3, () -> {}));
        }
        if (!bag || placed) return;
        steps.add(new Step(name + "-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> IndustrialFixture.sample(mc.player.containerMenu.getCarried()), 6, () -> {}));
        steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(), 25, 30),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 10, () -> {}));
        steps.add(new Step(name + "-filled", () -> Client.hover(mc, containerScreen(), 25, 30),
                () -> true, 5, () -> capture(name + "-filled", id)));
        steps.add(new Step(name + "-stored", () -> server(p -> require(
                IndustrialFixture.backpack(p, Client.level(p), p.containerMenu, true), "Backpack deposit mismatch")),
                () -> true, 3, () -> {}));
        steps.add(new Step(name + "-extract", () -> Client.click(containerScreen(), 25, 30),
                () -> IndustrialFixture.sample(mc.player.containerMenu.getCarried()), 8, () -> {}));
        steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && IndustrialFixture.sample(playerSource(9).getItem()),
                8, () -> {}));
        steps.add(new Step(name + "-restocked", () -> server(p -> require(
                IndustrialFixture.backpack(p, Client.level(p), p.containerMenu, false), "Backpack withdrawal mismatch")),
                () -> true, 3, () -> {}));
    }

    private void chamber(String name, String id) {
        steps.add(new Step(name + "-baseline", () -> server(p -> require(
                IndustrialFixture.redstone(Client.level(p), origin, "IGNORE")
                        && IndustrialFixture.topInput(Client.level(p), origin, "ENABLED"),
                "Unexpected machine defaults")), () -> true, 3, () -> {}));
        steps.add(new Step(name + "-redstone", () -> Client.click(containerScreen(), 161, 91),
                () -> true, 10, () -> capture(name + "-redstone", id)));
        steps.add(new Step(name + "-redstone-server", () -> server(p -> require(
                IndustrialFixture.redstone(Client.level(p), origin, "NO_REDSTONE"),
                "Redstone mode did not change")), () -> true, 3, () -> {}));
        steps.add(new Step(name + "-sides", () -> Client.click(containerScreen(), 15, 91),
                () -> IndustrialFixture.sides(mc.player.containerMenu), 8, () -> capture(name + "-sides", id)));
        steps.add(new Step(name + "-top", () -> Client.click(containerScreen(), 89, 113),
                () -> true, 10, () -> capture(name + "-top", id)));
        steps.add(new Step(name + "-top-server", () -> server(p -> require(
                IndustrialFixture.topInput(Client.level(p), origin, "PUSH"), "Incorrect top input setting")),
                () -> true, 3, () -> {}));
        steps.add(new Step(name + "-close-sides", () -> Client.click(containerScreen(), 15, 91),
                () -> !IndustrialFixture.sides(mc.player.containerMenu), 8, () -> {}));
        for (var upgrade : IndustrialFixture.upgrades(plan.minecraft)) {
            var action = name + upgrade.suffix();
            steps.add(new Step(action + "-pickup", () -> Client.click(containerScreen(), playerSource(upgrade.source())),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(upgrade.id())), 6, () -> {}));
            steps.add(new Step(action + "-upgraded", () -> Client.click(containerScreen(), upgrade.slot(mc.player.containerMenu)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && upgrade.slot(mc.player.containerMenu).getItem().is(Client.item(upgrade.id())),
                    8, () -> capture(action + "-upgraded", id)));
            steps.add(new Step(action + "-upgrade-server", () -> server(p -> require(
                    upgrade.installed(p, p.containerMenu, Client.item(upgrade.id())),
                    "Add-on mismatch " + upgrade.id())), () -> true, 4, () -> {}));
            if (!upgrade.suffix().isEmpty()) steps.add(new Step(action + "-tooltip", () -> {
                var target = upgrade.slot(mc.player.containerMenu);
                Client.hover(mc, containerScreen(), target.x + 8, target.y + 8);
            }, () -> true, 7, () -> capture(action + "-tooltip", id)));
        }
    }

    private void drawerActions(String name, String id) {
        boolean classic = plan.minecraft.startsWith("1.");
        if (id.equals(DrawerFixture.OAK)) {
            if (!plan.minecraft.equals("1.20.1")) {
                steps.add(new Step(name + "-priority", () -> {
                    Client.click(containerScreen(), 143, 38);
                    CreativeInput.type(containerScreen(), "47", classic);
                }, () -> true, 10, () -> capture(name + "-priority", id)));
                steps.add(new Step(name + "-priority-server", () -> server(p -> require(
                        DrawerFixture.priority(Client.level(p), origin), "Drawer priority mismatch")), () -> true, 4, () -> {}));
            }
            steps.add(new Step(name + "-pickup", () -> {
                var source = mc.player.containerMenu.slots.stream()
                        .filter(slot -> slot.getItem().is(Client.item(DrawerFixture.COPPER))).findFirst().orElseThrow();
                Client.click(containerScreen(), source);
            }, () -> mc.player.containerMenu.getCarried().is(Client.item(DrawerFixture.COPPER)), 6, () -> {}));
            steps.add(new Step(name + "-upgraded", () -> Client.click(containerScreen(), DrawerFixture.upgrade(mc.player.containerMenu)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && DrawerFixture.upgrade(mc.player.containerMenu).getItem().is(Client.item(DrawerFixture.COPPER)),
                    8, () -> capture(name + "-upgraded", id)));
            steps.add(new Step(name + "-upgrade-server", () -> server(p -> require(
                    DrawerFixture.upgrade(p.containerMenu).getItem().is(Client.item(DrawerFixture.COPPER))
                            && p.getInventory().getItem(9).isEmpty() && p.containerMenu.getCarried().isEmpty(),
                    "Drawer upgrade mismatch")), () -> true, 4, () -> {}));
        }
        if (!id.equals(DrawerFixture.ARMORY)) return;
        steps.add(new Step(name + "-filter", () -> {
            Client.click(containerScreen(), 132, 10);
            CreativeInput.type(containerScreen(), "sword", classic);
        }, () -> DrawerFixture.filtered(mc.player.containerMenu, 0), 9, () -> capture(name + "-filter", id)));
        steps.add(new Step(name + "-scrolled", () -> Client.click(containerScreen(), 164, 87),
                () -> DrawerFixture.filtered(mc.player.containerMenu, 1), 9, () -> capture(name + "-scrolled", id)));
        steps.add(new Step(name + "-view-server", () -> server(p -> require(
                DrawerFixture.filtered(p.containerMenu, 1), "Armory Cabinet view mismatch")), () -> true, 4, () -> {}));
        steps.add(new Step(name + "-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(Items.DIAMOND_SWORD), 7, () -> {}));
        steps.add(new Step(name + "-pickup-server", () -> server(p -> require(
                p.containerMenu.getCarried().is(Items.DIAMOND_SWORD), "Wrong filtered sword")), () -> true, 4, () -> {}));
        steps.add(new Step(name + "-return", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && DrawerFixture.filtered(mc.player.containerMenu, 1),
                7, () -> {}));
    }

    private void rfTools() {
        for (var tool : RfTool.values()) {
            var label = tool.label;
            var edit = new RfTool.ShapeEdit();
            steps.add(new Step(label + "-equip", () -> server(p -> tool.equip(p, Client.level(p), origin, Client::item)),
                    () -> mc.player.getMainHandItem().is(Client.item(tool.item)), 6, () -> {}));
            if (tool == RfTool.PORTER) steps.add(new Step(label + "-sneak", () -> mc.options.keyShift.setDown(true),
                    () -> mc.player.isShiftKeyDown(), 6, () -> {}));
            steps.add(new Step(label + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    () -> tool.shown(Client.screen(mc)), 10, () -> {
                        if (tool == RfTool.PORTER) mc.options.keyShift.setDown(false);
                        captureStandalone(label, tool.item);
                    }));
            if (tool == RfTool.SHAPE) steps.add(new Step(label + "-toggle", () -> edit.toggle(Client.screen(mc),
                    (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)), () -> edit.changed(Client.screen(mc)),
                    8, () -> captureStandalone(label + "-toggle", tool.item)));
            if (tool == RfTool.PORTER) steps.add(new Step(label + "-selected", () -> RfTool.chooseSecond(Client.screen(mc),
                    (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)), () -> RfTool.porterSelected(Client.screen(mc), 1),
                    8, () -> captureStandalone(label + "-selected", tool.item)));
            steps.add(new Step(label + "-close", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null && tool.retained(mc.player, Client.item(tool.item), edit), 7, () -> {}));
            steps.add(new Step(label + "-authority", () -> server(p -> require(tool.retained(p, Client.item(tool.item), edit), label)),
                    () -> true, 5, () -> {}));
            if (tool == RfTool.PORTER) {
                steps.add(new Step(label + "-stand", () -> {}, () -> !mc.player.isShiftKeyDown(), 5, () -> {}));
                steps.add(new Step(label + "-arrived", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                        () -> Client.screen(mc) == null && RfTool.arrived(mc.player, origin, Client.item(tool.item)), 15, () -> {}));
                steps.add(new Step(label + "-arrival-owner", () -> server(p ->
                        require(RfTool.arrived(p, origin, Client.item(tool.item)), label + " teleport")), () -> true, 5, () -> {}));
            }
        }
    }

    private void breakProjectors(boolean baseline) {
        steps.add(new Step("rf-creative", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
                () -> mc.player.isCreative(), 6, () -> {}));
        // A vanilla break in the same chunk distinguishes creative prediction
        // rollback from behavior specific to the mod's shield block entity.
        String control = "rf-control-furnace";
        var furnace = net.minecraft.world.level.block.Blocks.FURNACE;
        steps.add(new Step(control + "-setup", () -> server(p -> {
            var level = Client.level(p);
            var pos = McJtyFixture.position(origin, control);
            level.setBlock(pos, furnace.defaultBlockState(), 3);
            require(McJtyFixture.ready(level, pos, furnace), "Missing furnace");
            System.out.println("ATM_PROJECTOR " + (baseline ? "initial" : "final")
                    + " control " + pos + " chunk " + level.getChunkAt(pos).getFullStatus());
        }), () -> McJtyFixture.ready(mc.level, McJtyFixture.position(origin, control), furnace), 8, () -> {}));
        var removals = new java.util.ArrayList<String>();
        if (!baseline) removals.addAll(List.of(McJtyFixture.PROJECTORS));
        removals.add(0, control);
        for (String name : removals) {
            steps.add(new Step(name + "-break", () -> require(McJtyFixture.breakBlock(mc, origin, name),
                    "Break " + name), () -> true, 8, () -> {}));
            steps.add(new Step(name + "-clear", () -> server(p -> McJtyFixture.requireCleared(Client.level(p), origin, name)),
                    () -> McJtyFixture.cleared(mc.level, origin, name), 6, () -> {}));
        }
        steps.add(new Step("rf-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
                () -> !mc.player.isCreative(), 6, () -> {}));
    }

    private void crateCart() {
        var entity = new java.util.concurrent.atomic.AtomicInteger(-1);
        steps.add(new Step("ie-cart-spawn", () -> server(p -> entity.set(EngineeringFixture.cart(Client.level(p), p, origin))),
                () -> mc.player.getMainHandItem().isEmpty() && mc.level.getEntity(entity.get()) != null, 8, () -> {}));
        steps.add(new Step("ie-cart-open", () -> Client.interact(mc, mc.level.getEntity(entity.get())),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                        && EngineeringFixture.loaded(view.getMenu()), 10, () -> capture("ie-cart", EngineeringFixture.CART)));
        steps.add(new Step("ie-cart-remove", () -> server(p -> {
            require(EngineeringFixture.loaded(p.containerMenu), "Empty server crate cart");
            Client.level(p).getEntity(entity.get()).discard();
        }), () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 6,
                () -> server(p -> require(p.containerMenu == p.inventoryMenu, "Stale crate cart menu"))));
    }

    private void itemBatcher(String id) {
        var fixture = new EngineeringFixture();
        steps.add(new Step("ie-mode", () -> {
            fixture.remember(mc.player.containerMenu);
            Client.click(containerScreen(), EngineeringFixture.X, EngineeringFixture.MODE);
        }, () -> fixture.changed(mc.player.containerMenu, false), 9, () -> capture("ie-mode", id)));
        steps.add(new Step("ie-color", () -> Client.click(containerScreen(), EngineeringFixture.X, EngineeringFixture.COLOR),
                () -> fixture.changed(mc.player.containerMenu, true), 9, () -> capture("ie-color", id)));
        steps.add(new Step("ie-grab", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == EngineeringFixture.COUNT, 5, () -> {}));
        steps.add(new Step("ie-filter", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> EngineeringFixture.sample(mc.player.containerMenu)
                        && mc.player.containerMenu.getCarried().getCount() == EngineeringFixture.COUNT, 6, () -> {}));
        steps.add(new Step("ie-sample", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> capture("ie-sample", id)));
        steps.add(new Step("ie-confirm", () -> server(p -> require(fixture.saved(p, p.containerMenu),
                "Batch mode, dye, filter or source changed unexpectedly")), () -> true, 6, () -> {}));
    }

    private void settlement() {
        var settlement = new ColonistFixture(plan.minecraft);
        steps.add(new Step("colony-settle", () -> server(p ->
                settlement.settle(p, Client.level(p), origin, Client::block)),
                () -> settlement.synced(mc, origin), 20, () -> {}));
        for (var route : ColonistFixture.Route.values()) {
            steps.add(new Step(route.label, () -> settlement.open(mc, origin, route),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                            && screen.getMenu() == mc.player.containerMenu && screen.getMenu() != mc.player.inventoryMenu
                            && route.menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(screen.getMenu().getType()))),
                    12, () -> capture(route.label, route.menu)));
            if (route == ColonistFixture.Route.CRAFTING) {
                steps.add(new Step("colony-grab", () -> Client.click(containerScreen(), playerSource(9)),
                        () -> mc.player.containerMenu.getCarried().getCount() == 7, 6, () -> {}));
                for (int index : new int[]{1, 2, 3}) {
                    steps.add(new Step("colony-teach-" + index,
                            () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(index)),
                            () -> mc.player.containerMenu.getSlot(index).hasItem()
                                    && mc.player.containerMenu.getCarried().getCount() == 7, 5, () -> {}));
                }
                steps.add(new Step("colony-result", () -> Client.click(containerScreen(), playerSource(9)),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && ColonistFixture.recipe(mc.player.containerMenu),
                        9, () -> capture("colony-result", route.menu)));
                steps.add(new Step("colony-approved", () -> server(p -> require(ColonistFixture.recipe(p.containerMenu)
                        && p.getInventory().getItem(9).getCount() == 7 && p.containerMenu.getCarried().isEmpty(),
                        "Recipe samples consumed wheat")), () -> true, 5, () -> {}));
                colonyTransfer("crafting", route.menu, Items.EMERALD_BLOCK);
            } else if (route == ColonistFixture.Route.FURNACE) {
                colonyTransfer("smelting", route.menu, Items.GLASS);
            }
            close(route.label, false);
        }
    }

    private void colonyTransfer(String kind, String menu, net.minecraft.world.item.Item output) {
        String name = "colony-jei-" + kind;
        steps.add(new Step(name + "-open", () -> NativeJei.show(new ItemStack(output)),
                () -> NativeJei.open(Client.screen(mc)), 12, () -> {}));
        steps.add(new Step(name, () -> NativeJei.hover(mc), () -> NativeJei.open(Client.screen(mc)),
                8, () -> captureMenuDialog(name, menu)));
        steps.add(new Step(name + "-preview", () -> NativeJei.click(mc),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && ColonistFixture.taught(screen.getMenu(), output),
                12, () -> capture(name + "-preview", menu)));
        steps.add(new Step(name + "-server", () -> server(p -> require(ColonistFixture.taught(p.containerMenu, output)
                && p.getInventory().getItem(9).is(Items.WHEAT) && p.getInventory().getItem(9).getCount() == 7
                && p.containerMenu.getCarried().isEmpty(), "JEI changed the player's inventory")),
                () -> true, 6, () -> {}));
    }

    private void blockUi() {
        steps.add(new Step("colony-install", () -> server(p -> {
            p.getInventory().clearContent();
            p.inventoryMenu.broadcastFullState();
            Client.level(p).setBlockAndUpdate(origin, Client.block(ColonyFixture.PISTON).defaultBlockState());
        }), () -> mc.level.getBlockState(origin).is(Client.block(ColonyFixture.PISTON))
                && mc.player.getMainHandItem().isEmpty(), 8, () -> {}));
        steps.add(new Step("colony-piston", () -> ColonyFixture.usePiston(mc, origin),
                () -> ColonyFixture.open(Client.screen(mc), true), 12,
                () -> captureBlockUi("colony-piston", ColonyFixture.PISTON)));
        steps.add(new Step("colony-range", () -> ColonyFixture.editRange(Client.screen(mc)),
                () -> ColonyFixture.edited(Client.screen(mc)), 8,
                () -> captureBlockUi("colony-range", ColonyFixture.PISTON)));
        steps.add(new Step("colony-confirm", () -> ColonyFixture.click(Client.screen(mc), "confirm"),
                () -> Client.screen(mc) == null && ColonyFixture.saved(mc.level, origin), 10, () -> {}));
        steps.add(new Step("colony-equip", () -> server(p -> {
            require(p.containerMenu == p.inventoryMenu && ColonyFixture.saved(Client.level(p), origin), "Piston range");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Client.item(ColonyFixture.TOOL)));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(Client.item(ColonyFixture.TOOL)), 6, () -> {}));
        steps.add(new Step("colony-shape", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> ColonyFixture.open(Client.screen(mc), false), 14,
                () -> captureBlockUi("colony-shape", ColonyFixture.TOOL)));
        steps.add(new Step("colony-return", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 8,
                () -> server(p -> require(p.containerMenu == p.inventoryMenu, "Shape tool stole the inventory"))));
        steps.add(new Step("colony-builder", () -> server(p -> {
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Client.item(ColonyFixture.BUILDER)));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(Client.item(ColonyFixture.BUILDER)), 6,
                () -> require(ColonyFixture.voices(mc), "Town Talk pack missing")));
        steps.add(new Step("colony-build-tool", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> ColonyFixture.builder(Client.screen(mc)), 10,
                () -> captureBlockUi("colony-build-tool", ColonyFixture.BUILDER)));
        steps.add(new Step("colony-picker", () -> ColonyFixture.click(Client.screen(mc), "switch"),
                () -> ColonyFixture.picker(Client.screen(mc)), 10, () -> {}));
        for (String style : ColonyFixture.STYLES) {
            steps.add(new Step("colony-" + style, () -> ColonyFixture.searchStyle(Client.screen(mc), style),
                    () -> ColonyFixture.styleShown(Client.screen(mc), style), 9,
                    () -> captureBlockUi("colony-" + style, ColonyFixture.BUILDER)));
        }
        steps.add(new Step("colony-picker-return", () -> ColonyFixture.click(Client.screen(mc), "cancel"),
                () -> ColonyFixture.builder(Client.screen(mc)), 8, () -> {}));
        steps.add(new Step("colony-cancel", () -> ColonyFixture.click(Client.screen(mc), "cancel"),
                () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 8,
                () -> server(p -> require(p.containerMenu == p.inventoryMenu, "Build tool stole the inventory"))));
    }

    private void captureBlockUi(String name, String id) {
        require(mc.player.containerMenu == mc.player.inventoryMenu, "Unexpected menu in BlockUI");
        frames.put(name, new Frame(id, Client.screen(mc).getClass().getName(), "", 0,
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void stellarApp(String label, String app, String menu) {
        steps.add(new Step(label, () -> {
            var icon = StellarTablet.icon(containerScreen(), app);
            Client.clickAbsolute(containerScreen(), icon.getX() + 8, icon.getY() + 8);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && mc.player.containerMenu != mc.player.inventoryMenu
                && view.getMenu() == mc.player.containerMenu && menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(view.getMenu().getType()))),
                10, () -> capture(label, "")));
        if (menu.equals(StellarTablet.READER)) {
            steps.add(new Step("st-loaded", () -> {
                Client.click(containerScreen(), playerSource(9));
                Client.click(containerScreen(), StellarTablet.input(mc.player.containerMenu, mc.player));
            }, () -> StellarTablet.input(mc.player.containerMenu, mc.player).getItem().is(Client.item(StellarTablet.CARD))
                    && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> capture("st-loaded", "")));
        }
        steps.add(new Step(label + "-return", () -> StellarTablet.back(containerScreen()),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && view.getClass().getSimpleName().equals("MainTabletScreen")
                        && mc.player.getInventory().countItem(Client.item(StellarTablet.CARD)) == 1,
                10, () -> capture(label + "-return", "")));
    }

    private void stellarTab(String label, String source, int index, String menu) {
        int center = menu.equals("laboratory_research") ? 58 : 48 + 16 * index;
        steps.add(new Step(label, () -> Client.click(containerScreen(), 188, center),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen && screen.getMenu() == mc.player.containerMenu
                        && mc.player.containerMenu != mc.player.inventoryMenu
                        && ("stellaris:" + menu).equals(String.valueOf(BuiltInRegistries.MENU.getKey(screen.getMenu().getType()))),
                12, () -> capture(label, source)));
    }

    private void guideMe() {
        var guide = new GuideMeBook(plan.minecraft);
        var book = Client.item(guide.item());
        steps.add(new Step("guideme-prepare", () -> server(p -> guide.seed(mc.getSingleplayerServer(), p, book)),
                () -> pending.isDone() && Client.screen(mc) == null && guide.retained(mc.player), 8, () -> {}));
        for (var step : GuideMeBook.Step.values()) {
            steps.add(new Step(step.label(), () -> {
                if (step == GuideMeBook.Step.INDEX) {
                    mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                } else {
                    var screen = Client.screen(mc);
                    var point = guide.target(screen, step);
                    Client.clickAbsolute(screen, point[0], point[1]);
                }
            }, () -> guide.visible(Client.screen(mc), step), 9, () -> {
                require(guide.retained(mc.player), "Reader consumed " + guide.item());
                captureStandalone(step.label(), guide.item());
            }));
        }
        steps.add(new Step("guideme-close", () -> {
            guide.close(Client.screen(mc));
            server(p -> require(guide.retained(p), "Server lost " + guide.item()));
        }, () -> Client.screen(mc) == null && pending.isDone() && guide.retained(mc.player), 6, () -> {}));
    }

    private void herbsGuide() {
        var book = Client.item(HerbsGuide.ITEM);
        steps.add(new Step("host-guide-prepare", () -> server(p -> HerbsGuide.seed(p, book)),
                () -> HerbsGuide.retained(mc.player, book), 8, () -> {}));
        for (var step : HerbsGuide.values()) {
            steps.add(new Step(step.label, () -> {
                if (step == HerbsGuide.COVER) {
                    mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                } else {
                    var screen = Client.screen(mc);
                    var point = step.target(screen);
                    Client.clickAbsolute(screen, point[0], point[1]);
                }
            }, () -> step.visible(Client.screen(mc)), 8, () -> {
                require(HerbsGuide.retained(mc.player, book), "Reader consumed the guide");
                if (step != HerbsGuide.REVISIT && step != HerbsGuide.CLEAR)
                    captureStandalone(step.label, HerbsGuide.ITEM);
            }));
        }
        steps.add(new Step("host-guide-close", () -> {
            Client.screen(mc).onClose();
            server(p -> require(HerbsGuide.retained(p, book), "Server lost the guide"));
        }, () -> Client.screen(mc) == null && pending.isDone() && HerbsGuide.retained(mc.player, book), 6, () -> {}));
    }

    private void query(PackChat chat) {
        steps.add(new Step(chat.name + "-open", () -> PackChat.open(mc),
                () -> chat.ready(Client.screen(mc), false), 8, () -> {}));
        steps.add(new Step(chat.name + "-query", () -> chat.type(Client.screen(mc)),
                () -> chat.ready(Client.screen(mc), true), 8,
                () -> captureStandalone(chat.name + "-query", chat.mod)));
        steps.add(new Step(chat.name + "-submit", () -> chat.submit(mc, Client.screen(mc)),
                () -> Client.screen(mc) == null && chat.answered(mc), 8, () -> {}));
        steps.add(new Step(chat.name + "-feedback", () -> PackChat.open(mc),
                () -> chat.ready(Client.screen(mc), false), 8,
                () -> captureStandalone(chat.name + "-feedback", chat.mod)));
        steps.add(new Step(chat.name + "-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null, 6, () -> {}));
    }

    private final class ElevatorProbe {
        private void selectTab() {
            var tab = CreativeCategoriesFixture.tab(Elevators.TAB);
            if (!ReferenceLoader.FABRIC) {
                selectCreativeCategory(tab);
                return;
            }
            // Fabric cancels vanilla selection when a tab is on another page.
            var screen = containerScreen();
            try {
                var method = plan.minecraft.startsWith("1.21.") ? "setSelectedItemGroup" : "setSelectedTab";
                screen.getClass().getMethod(method, net.minecraft.world.item.CreativeModeTab.class).invoke(screen, tab);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot select the elevator tab on Fabric", failure);
            }
        }

        void run() {
            boolean amber = loaded.containsKey("dyenamicsandfriends");
            steps.add(new Step("lift-creative", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE)),
                    () -> mc.player.isCreative(), 8, () -> {}));
            steps.add(new Step("lift-catalog", () -> Client.screen(mc, new CreativeModeInventoryScreen(
                    mc.player, mc.player.connection.enabledFeatures(), mc.options.operatorItemsTab().get())),
                    () -> Client.screen(mc) instanceof CreativeModeInventoryScreen, 10, () -> {}));
            steps.add(new Step("lift-tab", this::selectTab,
                    () -> Elevators.catalog(amber, containerScreen().getMenu().slots.stream().limit(45)
                            .map(slot -> slot.getItem()).filter(stack -> !stack.isEmpty()).toList()),
                    9, () -> capture("lift-tab", "")));
            close("lift-tab", false);
            steps.add(new Step("lift-survival", () -> server(p -> p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)),
                    () -> !mc.player.isCreative(), 8, () -> {}));
            if (amber) shulker();
            var white = new Elevators(false);
            editor(white);
            if (amber) editor(new Elevators(true));
            var travel = amber ? new Elevators(true) : white;
            steps.add(new Step("lift-platforms", () -> server(p -> travel.platforms(p, Client.level(p), origin)),
                    () -> pending.isDone() && Elevators.arrived(mc.player, origin, false), 8, () -> {}));
            for (boolean up : new boolean[]{true, false}) {
                var label = up ? "lift-up" : "lift-down";
                steps.add(new Step(label, () -> Elevators.travel(mc, plan.minecraft, up, true),
                        () -> Elevators.landed(mc, plan.minecraft, origin, up),
                        8, () -> {
                            worldFrame(label);
                            server(p -> require(Elevators.arrived(p, origin, up), "Server did not confirm " + label));
                        }));
            }
        }

        private void editor(Elevators lift) {
            steps.add(new Step(lift.name + "-place", () -> server(p -> lift.place(p, Client.level(p), origin)),
                    () -> pending.isDone() && lift.placed(mc, origin), 8, () -> {}));
            steps.add(new Step(lift.name + "-camo", () -> Elevators.use(mc, origin),
                    () -> Client.screen(mc) == null && Elevators.camo(mc.level, origin, true), 7, () -> {}));
            steps.add(new Step(lift.name + "-empty", () -> server(Elevators::emptyHand),
                    () -> pending.isDone() && mc.player.getMainHandItem().isEmpty(), 5, () -> {}));
            for (var page : Elevators.Page.values()) {
                var label = page.label(lift);
                steps.add(new Step(label, () -> Elevators.click(mc, Client.screen(mc), origin, page, plan.minecraft),
                        () -> lift.ready(mc, Client.screen(mc), origin, page), 7, () -> capture(label, lift.id)));
                if (page == Elevators.Page.RESET || page == Elevators.Page.DISABLE) {
                    close(label, false, () -> Elevators.exit(Client.screen(mc), plan.minecraft));
                    steps.add(new Step(label + "-server", () -> server(p ->
                            require(lift.configured(Client.level(p), origin, page), "Wrong settings on " + label)),
                            () -> pending.isDone(), 5, () -> {}));
                }
            }
        }

        private void shulker() {
            steps.add(new Step("amber-box-place", () -> server(p -> Elevators.shulker(p, Client.level(p), origin)),
                    () -> pending.isDone() && Elevators.shulkerReady(mc, origin), 8, () -> {}));
            steps.add(new Step("amber-box", () -> Elevators.use(mc, origin),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && Elevators.cargo(mc.player.containerMenu, false),
                    8, () -> capture("amber-box", Elevators.BOX)));
            steps.add(new Step("amber-box-pick", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 7, 6, () -> {}));
            steps.add(new Step("amber-box-loaded", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(26)),
                    () -> Elevators.cargo(mc.player.containerMenu, true), 7, () -> capture("amber-box-loaded", Elevators.BOX)));
            close("amber-box", false);
            steps.add(new Step("amber-box-server", () -> server(p ->
                    require(Elevators.stored(p, Client.level(p), origin), "Lost amber dye")), () -> pending.isDone(), 6, () -> {}));
            steps.add(new Step("amber-box-reopen", () -> Elevators.use(mc, origin),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && Elevators.cargo(mc.player.containerMenu, true),
                    8, () -> capture("amber-box-reopen", Elevators.BOX)));
            close("amber-box-reopen", false);
        }
    }

    private void flightGear() {
        var gear = new FlightGear(plan.minecraft);
        steps.add(new Step("soul-hud", () -> server(p -> gear.light(p, Client.level(p), this::placeStructure)),
                () -> pending.isDone() && Client.screen(mc) == null && gear.burning(mc.player, true), 12, () -> {
            require(FlightGear.reloadKey(mc), "Missing Auroras key binding");
            worldFrame("soul-hud");
        }));
        inventory("soul-gear", 8);
        steps.add(new Step("soul-clear", () -> server(p -> gear.extinguish(p, Client.level(p), this::placeStructure)),
                () -> pending.isDone() && Client.screen(mc) == null && gear.burning(mc.player, false),
                10, () -> worldFrame("soul-clear")));
        steps.add(new Step("caelus-ready", () -> server(gear::prepareWings),
                () -> pending.isDone() && gear.equipped(mc.player, false), 6, () -> {}));
        steps.add(new Step("caelus-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen, 7, () -> {}));
        for (boolean equip : new boolean[]{true, false}) {
            String step = equip ? "caelus-wear" : "caelus-remove";
            steps.add(new Step(step + "-pick", () -> Client.click(containerScreen(),
                    mc.player.inventoryMenu.getSlot(equip ? FlightGear.PACK : FlightGear.CHEST)),
                    () -> mc.player.inventoryMenu.getCarried().is(Items.ELYTRA), 6, () -> {}));
            steps.add(new Step(step, () -> Client.click(containerScreen(),
                    mc.player.inventoryMenu.getSlot(equip ? FlightGear.CHEST : FlightGear.PACK)),
                    () -> gear.equipped(mc.player, equip), 8, () -> capture(step, "")));
            steps.add(new Step(step + "-verify", () -> server(p ->
                    require(gear.equipped(p, equip), "Caelus server disagreement on " + step)),
                    () -> pending.isDone(), 4, () -> {}));
        }
        close("caelus", false);
    }

    private void living() {
        if (loaded.containsKey("caelus")) flightGear();
        var animal = new LivingThings();
        boolean guide = loaded.containsKey("patchouli");
        steps.add(new Step("blaze-hud", () -> server(p -> animal.encounter(p, Client.level(p), this::placeStructure)),
                () -> pending.isDone() && Client.screen(mc) == null && animal.visible(mc, plan.minecraft),
                14, () -> worldFrame("blaze-hud")));
        inventory("blaze-gear", 9);
        steps.add(new Step("blaze-clear", () -> server(p -> animal.end(Client.level(p), this::placeStructure)),
                () -> pending.isDone() && Client.screen(mc) == null && animal.gone(mc, plan.minecraft),
                10, () -> worldFrame("blaze-clear")));
        steps.add(new Step("elephant-spawn", () -> server(p -> animal.spawn(p, Client.level(p))),
                () -> pending.isDone() && animal.ready(mc), 8, () -> {}));
        steps.add(new Step("elephant-saddle", () -> animal.interact(mc, plan.minecraft),
                () -> mc.player.getMainHandItem().isEmpty(), 7, () -> {}));
        steps.add(new Step("elephant-equip", () -> server(animal::chest), () -> pending.isDone()
                && animal.holdingChest(mc.player), 7, () -> {}));
        steps.add(new Step("elephant-chest", () -> animal.interact(mc, plan.minecraft),
                () -> mc.player.getMainHandItem().isEmpty(), 7, () -> {}));
        steps.add(new Step("elephant-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), 7, () -> {}));
        steps.add(new Step("elephant-open", () -> animal.interact(mc, plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && animal.cargo(mc.player, mc.player.containerMenu, false), 10, () -> {
                    mc.options.keyShift.setDown(false);
                    capture("elephant", LivingThings.ELEPHANT);
                }));
        steps.add(new Step("elephant-store", () -> {
            Client.click(containerScreen(), playerSource(9));
            Client.click(containerScreen(), mc.player.containerMenu.getSlot(26));
        }, () -> animal.cargo(mc.player, mc.player.containerMenu, true), 8,
                () -> capture("elephant-loaded", LivingThings.ELEPHANT)));
        steps.add(new Step("elephant-distance", () -> server(p -> animal.distance(p, Client.level(p), p.containerMenu)),
                () -> pending.isDone(), 6, () -> {}));
        close("elephant", false);
        steps.add(new Step("elephant-mount", () -> animal.interact(mc, plan.minecraft),
                () -> animal.riding(mc.player), 8, () -> {}));
        steps.add(new Step("elephant-key", () -> animal.openMounted(mc),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && animal.cargo(mc.player, mc.player.containerMenu, true), 10,
                () -> capture("elephant-mounted", LivingThings.ELEPHANT)));
        steps.add(new Step("elephant-death", () -> server(p -> animal.death(p, Client.level(p), p.containerMenu,
                this::placeStructure)), () -> pending.isDone() && !animal.riding(mc.player), 7, () -> {}));
        close("elephant-mounted", false, () -> {
            if (Client.screen(mc) instanceof AbstractContainerScreen<?> screen) screen.onClose();
        });
        steps.add(new Step("living-book-equip", () -> server(animal::equipBook),
                () -> pending.isDone() && animal.holdingBook(mc.player), 7, () -> {}));
        steps.add(new Step("living-lexicon", () -> animal.useBook(mc, plan.minecraft),
                () -> animal.read(mc, plan.minecraft, Client.screen(mc), guide), 12, () -> {
                    if (guide) captureStandalone("living-lexicon", LivingThings.LEXICON);
                    else worldFrame("living-lexicon");
                }));
        steps.add(new Step("living-book-return", () -> {
            if (guide) Client.screen(mc).onClose();
        }, () -> Client.screen(mc) == null && animal.holdingBook(mc.player), 7, () -> {}));
    }

    private void hamlets(HamletSites sites) {
        query(new PackChat(sites.version(), true));
        visitLandmark(Landmark.WAGON);
        visitLandmark(Landmark.WRECK);
        if (sites.pub()) visitLandmark(Landmark.PUB);
        if (sites.castle()) journals(java.util.List.of(VillageSites.Journal.castle()));
        for (var entry : sites.options()) {
            steps.add(new Step(entry.label + "-open", () -> Client.screen(mc, entry.open()),
                    () -> Client.screen(mc) != null, 7, () -> {}));
            steps.add(new Step(entry.label + "-search", () -> entry.search(mc, Client.screen(mc)),
                    () -> entry.selected(mc, true), 7, () -> {}));
            for (boolean restore : new boolean[]{false, true}) {
                steps.add(new Step(entry.label + (restore ? "-restore" : "-change"),
                        () -> entry.click(Client.screen(mc), sites.version(), restore),
                        () -> entry.selected(mc, restore), 8,
                        () -> { if (!restore) captureStandalone(entry.label, "lithostitched"); }));
            }
            steps.add(new Step(entry.label + "-close", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null, 7, () -> {}));
        }
    }

    private void discoveries() {
        boolean yungs = plan.scenario.equals("yungs");
        var hamlets = plan.scenario.equals("hamlets") ? new HamletSites(plan.minecraft, ReferenceLoader.FABRIC) : null;
        var mods = hamlets != null ? hamlets.trees() : yungs ? YungSites.TREES : DiscoveryTabs.MODS;
        if (hamlets != null) hamlets(hamlets);
        else for (var site : yungs ? YungSites.ROOMS : Landmark.discoveries(plan.minecraft)) visitLandmark(site);
        if (mods.isEmpty()) return;
        steps.add(new Step("tree-grants", () -> server(p -> {
                    DiscoveryTabs.grant(mods, this::placeStructure);
                    if (hamlets != null) hamlets.grantGreenwood(Client.level(p), this::placeStructure);
                }),
                () -> pending.isDone(), 12, () -> {}));
        steps.add(new Step("tree-open", () -> Client.screen(mc, DiscoveryTabs.open(mc)),
                () -> DiscoveryTabs.ready(Client.screen(mc), mods), 10, () -> {}));
        for (String mod : mods) {
            String name = "tree-" + mod;
            steps.add(new Step(name, () -> DiscoveryTabs.select(Client.screen(mc), mod, plan.minecraft),
                    () -> DiscoveryTabs.selected(Client.screen(mc), mod)
                            && (hamlets == null || hamlets.selected(Client.screen(mc), mod)), 10,
                    () -> captureStandalone(name, DiscoveryTabs.id(mod))));
        }
        if (hamlets == null) for (var editor : DiscoveryTabs.editors(yungs, ReferenceLoader.FABRIC, loaded.containsKey("cloth_config"), plan.minecraft)) {
            var parent = new net.minecraft.client.gui.screens.Screen[1];
            steps.add(new Step(editor.label(), () -> {
                parent[0] = Client.screen(mc);
                Client.screen(mc, editor.open().apply(parent[0]));
            }, () -> DiscoveryTabs.settingsOpen(Client.screen(mc), editor.cloth()), 12,
                    () -> captureStandalone(editor.label(), editor.mod())));
            steps.add(new Step(editor.back(), () -> DiscoveryTabs.dismissSettings(Client.screen(mc), editor.cloth(), plan.minecraft),
                    () -> Client.screen(mc) == parent[0] && DiscoveryTabs.ready(Client.screen(mc), mods), 8, () -> {}));
        }
        steps.add(new Step("tree-close", () -> Client.screen(mc).onClose(),
                () -> Client.screen(mc) == null, 8, () -> {}));
        if (yungs) dragon();
    }

    private void dragon() {
        var encounter = new YungSites.Dragon();
        steps.add(new Step("dragon-enter", () -> server(p -> encounter.enter(p, Client.level(p), this::placeStructure)),
                () -> Client.screen(mc) == null && !Client.overlay(mc) && encounter.outside(mc), 10,
                () -> worldFrame("dragon-before")));
        steps.add(new Step("dragon-summoning", () -> server(p -> encounter.approach(p, Client.level(p), this::placeStructure)),
                () -> encounter.summoning(mc), 8, () -> worldFrame("dragon-summoning")));
        steps.add(new Step("dragon-visible", () -> {}, () -> encounter.visible(mc), 10, () -> {}));
        steps.add(new Step("dragon-authority", () -> server(p -> encounter.verify(p, Client.level(p))),
                () -> encounter.visible(mc), 5, () -> worldFrame("dragon-hud")));
        steps.add(new Step("dragon-gear", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                () -> Client.screen(mc) instanceof InventoryScreen && encounter.visible(mc), 10,
                () -> capture("dragon-gear", "")));
        close("dragon-gear", false);
        steps.add(new Step("dragon-resume", () -> {}, () -> Client.screen(mc) == null && encounter.visible(mc), 6, () -> {}));
        steps.add(new Step("dragon-return", () -> server(p -> encounter.leave(this::placeStructure)),
                () -> Client.screen(mc) == null && !Client.overlay(mc) && encounter.returned(mc), 12,
                () -> worldFrame("dragon-clear")));
    }

    private void placeStructure(String text) {
        var integrated = mc.getSingleplayerServer();
        integrated.getCommands().performPrefixedCommand(integrated.createCommandSourceStack().withSuppressedOutput(), text);
    }

    private void villages() {
        if (plan.scenario.equals("villagesprod")) VillageSites.requireProduction();
        for (var site : VillageSites.sites(plan.minecraft, ReferenceLoader.FABRIC)) visitLandmark(site);
        journals(VillageSites.Journal.journals(plan.minecraft));
        nativeSign(VillageSites.sign(plan.minecraft), p ->
                VillageSites.sign(p, Client.level(p), origin, this::placeStructure));
    }

    private void journals(java.util.List<VillageSites.Journal> journals) {
        for (var journal : journals) {
            String name = journal.label;
            steps.add(new Step(name + "-prepare", () -> server(p ->
                    journal.prepare(p, Client.level(p), origin, this::placeStructure)),
                    () -> pending.isDone() && (journal.framed() ? journal.reachable(mc) : journal.held(mc.player)), 7, () -> {}));
            if (journal.framed()) {
                steps.add(new Step(name + "-recover", () -> journal.attack(mc), () -> journal.detached(mc), 6, () -> {}));
                steps.add(new Step(name + "-collect", () -> server(p -> journal.approachDrop(p, Client.level(p))),
                        () -> pending.isDone() && journal.held(mc.player), 7, () -> {}));
            }
            steps.add(new Step(name + "-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    () -> journal.page(Client.screen(mc), 0), 7, () -> captureStandalone(name, "minecraft:writable_book")));
            if (journal.pages > 1) steps.add(new Step(name + "-next", () ->
                    VillageSites.Journal.next(Client.screen(mc), plan.minecraft), () -> journal.page(Client.screen(mc), 1),
                    7, () -> captureStandalone(name + "-next", "minecraft:writable_book")));
            steps.add(new Step(name + "-close", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null && journal.held(mc.player), 6,
                    () -> server(p -> require(journal.finish(p), "Changed " + name))));
        }
    }

    private void visitLandmark(Landmark site) {
        String name = site.label;
        steps.add(new Step(name + "-place", () -> server(p -> site.prepare(p, Client.level(p), origin, plan.minecraft,
                ReferenceLoader.FABRIC, this::placeStructure)),
                () -> pending.isDone() && site.matches(mc.level, origin), 10, () -> {}));
        if (site.lectern()) {
            steps.add(new Step(name + "-open", () -> Landmark.use(mc, origin),
                    () -> Landmark.reader(Client.screen(mc), mc.player.containerMenu), 10,
                    () -> captureNativeMenu(name, "minecraft:lectern")));
            for (var turn : site.turns()) {
                steps.add(new Step(turn.label(), () -> turn.click(Client.screen(mc), plan.minecraft),
                        () -> turn.visible(Client.screen(mc), mc.player), 7,
                        () -> captureNativeMenu(turn.label(), "minecraft:lectern")));
                steps.add(new Step(turn.label() + "-server", () -> server(p ->
                        require(turn.saved(Client.level(p), origin, p), "Wrong lectern page " + turn.label())),
                        () -> pending.isDone(), 3, () -> {}));
            }
            steps.add(new Step(name + "-take", () -> Landmark.take(Client.screen(mc), plan.minecraft),
                    () -> Client.screen(mc) == null && site.taken(mc.player, mc.level, origin), 6,
                    () -> server(p -> require(site.taken(p, Client.level(p), origin), "Missing " + name + " book"))));
            return;
        }
        steps.add(new Step(name + "-open", () -> site.open(mc, origin, plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && site.lootSlot(mc.player.containerMenu) >= 0,
                10, () -> capture(name, site.block())));
        if (site == Landmark.BEACH) {
            ItemStack[] book = {ItemStack.EMPTY};
            steps.add(new Step(name + "-pick", () -> {
                var slot = mc.player.containerMenu.getSlot(13);
                book[0] = slot.getItem().copy();
                Client.click(containerScreen(), slot);
            }, () -> ItemStack.matches(book[0], mc.player.containerMenu.getCarried()), 6, () -> {}));
            steps.add(new Step(name + "-store", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && ItemStack.matches(book[0], mc.player.getInventory().getItem(9)), 6,
                    () -> server(p -> require(p.containerMenu.getSlot(13).getItem().isEmpty()
                            && ItemStack.matches(book[0], p.getInventory().getItem(9)), "Missing beach journal"))));
        }
        close(name, false);
        if (site == Landmark.CART) steps.add(new Step(name + "-remove", () ->
                server(p -> YungSites.cart(Client.level(p), origin).discard()),
                () -> pending.isDone() && !site.matches(mc.level, origin), 5, () -> {}));
    }

    /** Screens such as a lectern or JEI can have a live menu without being container screens. */
    private void captureNativeMenu(String name, String source) {
        var menu = mc.player.containerMenu;
        frames.put(name, new Frame(source, Client.screen(mc).getClass().getName(),
                BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void worldFrame(String name) {
        frames.put(name, new Frame("", "", "minecraft:inventory", mc.player.inventoryMenu.slots.size(),
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void hostEffects(HostEffects effects) {
        java.util.function.Consumer<String> command = text -> {
            var integrated = mc.getSingleplayerServer();
            integrated.getCommands().performPrefixedCommand(
                    integrated.createCommandSourceStack().withSuppressedOutput(), text);
        };
        steps.add(new Step("host-effects-apply", () -> server(p -> effects.configure(p, command, true)),
                () -> Client.screen(mc) == null && effects.matches(mc.player, true), 12, () -> worldFrame("host-effects-hud")));
        inventory("host-effects-inventory", 10);
        steps.add(new Step("host-effects-clear", () -> server(p -> {
            effects.configure(p, command, false);
            require(effects.matches(p, false), "Server retained the equipment or effects");
        }), () -> pending.isDone() && effects.matches(mc.player, false), 8, () -> {}));
    }

    private void personalOpeners(String name, boolean open) {
        String stage = name + (open ? "-open" : "-closed");
        steps.add(new Step(stage + "-lid", () -> {}, () -> StorageOpeners.personalLid(name, mc.level, origin, open), 12, () -> {}));
        steps.add(new Step(stage + "-count", () -> server(p -> require(
                StorageOpeners.count(Client.level(p), origin) == (open ? 1 : 0), "Wrong opener count for " + stage)),
                () -> pending.isDone() && StorageOpeners.personalLid(name, mc.level, origin, open), 4, () -> {}));
    }

    private void dungeonOpeners(String name, DungeonStorage chest, boolean open) {
        String stage = name + (open ? "-open" : "-closed");
        steps.add(new Step(stage + "-lid", () -> {}, () -> chest.lid(mc.level, origin, open), 5, () -> {}));
        steps.add(new Step(stage + "-count", () -> server(p -> require(
                chest.stored(Client.level(p), origin, p, open, plan.minecraft),
                "Wrong contents or opener count for " + stage)), () -> pending.isDone(), 4, () -> {}));
    }

    private void voidStorage(String name, String id) {
        boolean disposal = id.equals(RailFixture.VOID);
        steps.add(new Step(name + "-stock", () -> server(p -> {
            p.getInventory().setItem(11, new ItemStack(Items.COBBLESTONE, 3));
            p.containerMenu.broadcastFullState();
        }), () -> playerSource(11).getItem().getCount() == 3, 5, () -> {}));
        steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), playerSource(11)),
                () -> mc.player.containerMenu.getCarried().getCount() == 3, 4, () -> {}));
        steps.add(new Step(name + "-discard", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(26)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 18, () -> {}));
        steps.add(new Step(name + "-verify", () -> server(p -> require(
                RailFixture.manualBalance(p, p.containerMenu, disposal) && StorageOpeners.count(Client.level(p), origin) == 1,
                "Unexpected manual transfer or open count for " + name)),
                () -> pending.isDone() && RailFixture.manualBalance(mc.player, mc.player.containerMenu, disposal)
                        && (!disposal || StorageOpeners.lid(mc.level, origin, true)), 4, () -> {}));
    }

    private void uncraft(String id) {
        int[] cost = new int[1];
        steps.add(new Step("tf-take", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Items.IRON_PICKAXE), 5, () -> {}));
        steps.add(new Step("tf-preview", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && mc.player.containerMenu.getSlot(2).getItem().is(Items.IRON_INGOT), 8, () -> capture("tf-preview", id)));
        Runnable first = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(11));
        steps.add(new Step("tf-unfunded", first, () -> mc.player.containerMenu.getCarried().isEmpty(), 8, () -> {}));
        steps.add(new Step("tf-check-cost", () -> server(p -> {
            cost[0] = UncraftingFixture.cost(p.containerMenu);
            require(UncraftingFixture.refused(p, p.containerMenu), "Free disassembly at zero XP");
            p.giveExperienceLevels(30);
        }), () -> pending.isDone() && mc.player.experienceLevel == 30, 7, () -> {}));
        steps.add(new Step("tf-recover", first, () -> mc.player.containerMenu.getCarried().is(Items.IRON_INGOT)
                && !mc.player.containerMenu.getSlot(0).hasItem(), 7, () -> {}));
        steps.add(new Step("tf-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(9).getItem().is(Items.IRON_INGOT),
                6, () -> {}));
        steps.add(new Step("tf-charge", () -> server(p -> require(UncraftingFixture.paid(p, p.containerMenu, cost[0]),
                "Wrong disassembly cost or materials")), () -> pending.isDone(), 5, () -> {}));
        steps.add(new Step("tf-reuse", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Items.IRON_INGOT), 6, () -> {}));
        steps.add(new Step("tf-assemble", first, () -> UncraftingFixture.assembled(mc.player.containerMenu, Items.IRON_PICKAXE),
                7, () -> capture("tf-rebuilt", id)));
        collectUncrafted(cost, false);
        if (plan.minecraft.equals("1.20.1")) {
            steps.add(new Step("tf-planks", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 4, 6, () -> {}));
            for (int cell : List.of(11, 12, 14, 15)) {
                steps.add(new Step("tf-plank-" + cell, () -> {
                    var slot = mc.player.containerMenu.getSlot(cell);
                    Client.click(containerScreen(), slot.x + 8, slot.y + 8, 1);
                }, () -> mc.player.containerMenu.getSlot(cell).getItem().is(Items.OAK_PLANKS)
                        && mc.player.containerMenu.getSlot(cell).getItem().getCount() == 1, 5, () -> {}));
            }
            steps.add(new Step("tf-grid-select", () -> {}, () -> mc.player.containerMenu.getCarried().isEmpty()
                    && UncraftingFixture.assembled(mc.player.containerMenu, Items.CRAFTING_TABLE),
                    8, () -> capture("tf-placed", id)));
        } else {
            uncraftRecipeBook(id);
        }
        collectUncrafted(cost, true);
    }

    private void uncraftRecipeBook(String id) {
        java.util.function.Supplier<Object> book = () -> HostRecipeBook.book(containerScreen());
        Runnable toggle = () -> Client.click(containerScreen(), 155, 16);
        steps.add(new Step("tf-book-grant", () -> server(p -> {
            var integrated = mc.getSingleplayerServer();
            integrated.getCommands().performPrefixedCommand(integrated.createCommandSourceStack().withSuppressedOutput(),
                    UncraftingFixture.GRANT);
        }), () -> pending.isDone(), 8, () -> {}));
        steps.add(new Step("tf-book-open", toggle,
                () -> HostRecipeBook.open(book.get()) && HostRecipeBook.recipe(book.get()) != null,
                8, () -> capture("tf-book", id)));
        steps.add(new Step("tf-book-focus", () -> {
            var box = HostRecipeBook.search(book.get());
            Client.clickAbsolute(containerScreen(), box.getX() + 5, box.getY() + 5);
        }, () -> HostRecipeBook.search(book.get()).isFocused(), 6, () -> {}));
        steps.add(new Step("tf-book-search", () -> CreativeInput.type(containerScreen(), UncraftingFixture.QUERY,
                CreativeInput.classic(plan.minecraft)),
                () -> HostRecipeBook.search(book.get()).getValue().equals(UncraftingFixture.QUERY)
                        && HostRecipeBook.recipe(book.get()) != null, 7, () -> capture("tf-search", id)));
        steps.add(new Step("tf-book-select", () -> {
            var button = HostRecipeBook.recipe(book.get());
            Client.clickAbsolute(containerScreen(), button.getX() + 10, button.getY() + 10);
        }, () -> UncraftingFixture.assembled(mc.player.containerMenu, Items.CRAFTING_TABLE),
                8, () -> capture("tf-placed", id)));
        steps.add(new Step("tf-book-hide", toggle, () -> !HostRecipeBook.open(book.get()), 6, () -> {}));
    }

    private void collectUncrafted(int[] cost, boolean table) {
        int destination = table ? 10 : 9;
        String label = table ? "tf-table" : "tf-pickaxe";
        var item = table ? Items.CRAFTING_TABLE : Items.IRON_PICKAXE;
        steps.add(new Step(label + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> mc.player.containerMenu.getCarried().is(item), 6, () -> {}));
        steps.add(new Step(label + "-return", () -> Client.click(containerScreen(), playerSource(destination)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(destination).getItem().is(item),
                6, () -> {}));
        steps.add(new Step(label + "-check", () -> server(p -> require(
                UncraftingFixture.conserved(p, p.containerMenu, cost[0], table), "Wrong materials or XP after " + label)),
                () -> pending.isDone(), 5, () -> {}));
    }

    private void hostRecipeBook(HostRecipeBook target, String id) {
        java.util.function.Supplier<Object> book = () -> HostRecipeBook.book(containerScreen());
        Runnable toggle = () -> Client.click(containerScreen(), 15, 43);
        boolean special = target.special(plan.minecraft);
        steps.add(new Step(target.label + "-grant", () -> server(p -> {
            var integrated = mc.getSingleplayerServer();
            if (special) HostRecipeBook.requireSpecial(integrated);
            integrated.getCommands().performPrefixedCommand(
                    integrated.createCommandSourceStack().withSuppressedOutput(), target.grant);
        }), () -> pending.isDone(), 8, () -> {}));
        steps.add(new Step(target.label + "-open", toggle,
                () -> HostRecipeBook.open(book.get()) && (HostRecipeBook.recipe(book.get()) == null) == special, 8,
                () -> capture(target.label + "-open", id)));
        steps.add(new Step(target.label + "-focus", () -> {
            var box = HostRecipeBook.search(book.get());
            if (target == HostRecipeBook.SOUP) box.setValue("");
            Client.clickAbsolute(containerScreen(), box.getX() + 5, box.getY() + 5);
        }, () -> HostRecipeBook.search(book.get()).isFocused(), 5, () -> {}));
        steps.add(new Step(target.label + "-query", () -> CreativeInput.type(containerScreen(), target.query,
                CreativeInput.classic(plan.minecraft)),
                () -> HostRecipeBook.search(book.get()).getValue().equals(target.query)
                    && (HostRecipeBook.recipe(book.get()) == null) == special, 6,
                () -> { if (special) capture(target.label + "-search", id); }));
        if (!special) steps.add(new Step(target.label + "-select", () -> {
            var button = HostRecipeBook.recipe(book.get());
            Client.clickAbsolute(containerScreen(), button.getX() + 10, button.getY() + 10);
        }, () -> target.preview(book.get(), mc.player.containerMenu, plan.minecraft), 9,
            () -> capture(target.label + "-ghost", id)));
        steps.add(new Step(target.label + "-close", toggle, () -> !HostRecipeBook.open(book.get()), 6,
                () -> server(p -> require(target.empty(p.containerMenu), "Recipe search changed real items"))));
        if (target == HostRecipeBook.INFUSER) workstationProduct(HostFixture.TOTEM, id);
    }

    private void sawmill(String id) {
        var cut = new Workbenches.Cut[1];
        steps.add(new Step("saw-stock", () -> Client.click(containerScreen(), playerSource(Workbenches.SOURCE)),
                () -> mc.player.containerMenu.getCarried().getCount() == 32, 5, () -> {}));
        steps.add(new Step("saw-load", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> Workbenches.loaded(mc.player.containerMenu) && mc.player.containerMenu.getCarried().isEmpty(),
                10, () -> capture("host-sawmill-recipes", id)));
        for (int wheel : new int[]{-1, 1}) {
            steps.add(new Step(wheel < 0 ? "saw-down" : "saw-up", () -> {
                var view = containerScreen();
                var tile = Workbenches.firstTile(mc.player.containerMenu, view);
                double x = (int) screenField(view, "leftPos") + tile[0];
                double y = (int) screenField(view, "topPos") + tile[1];
                HostedInput.scroll(view, plan.minecraft, x, y, wheel);
            }, () -> wheel < 0 ? Workbenches.firstVisible(containerScreen()) > 0 : Workbenches.firstVisible(containerScreen()) == 0,
                    6, () -> {
                        require(Workbenches.loaded(mc.player.containerMenu), "Scroll changed sawmill input");
                        if (wheel < 0) capture("host-sawmill-scroll", id);
                    }));
        }
        if (plan.minecraft.equals("26.1.2")) {
            steps.add(new Step("saw-focus", () -> {
                var box = Workbenches.search(containerScreen());
                Client.clickAbsolute(containerScreen(), box.getX() + 5, box.getY() + 5);
            }, () -> Workbenches.search(containerScreen()).canConsumeInput(), 6, () -> {}));
            steps.add(new Step("saw-filter", () -> CreativeInput.type(containerScreen(), "fence", false),
                    () -> Workbenches.narrowed(containerScreen()), 6, () -> capture("host-sawmill-filter", id)));
            steps.add(new Step("saw-clear", () -> {
                for (int i = 0; i < 5; i++) CreativeInput.tap(containerScreen(), 259, false);
            }, () -> Workbenches.search(containerScreen()).getValue().isEmpty(), 6,
                    () -> require(Workbenches.loaded(mc.player.containerMenu), "Search changed sawmill input")));
        }
        steps.add(new Step("saw-cut", () -> {
            var point = Workbenches.firstTile(mc.player.containerMenu, containerScreen());
            Client.click(containerScreen(), point[0], point[1]);
        }, () -> mc.player.containerMenu.getSlot(1).hasItem(), 9, () -> {
            cut[0] = Workbenches.selected(mc.player.containerMenu, plan.minecraft);
            capture("host-sawmill-selected", id);
        }));
        steps.add(new Step("saw-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                () -> ItemStack.matches(mc.player.containerMenu.getCarried(), cut[0].output()), 6, () -> {}));
        steps.add(new Step("saw-deposit", () -> Client.click(containerScreen(), playerSource(Workbenches.OTHER)),
                () -> cut[0].paid(mc.player, mc.player.containerMenu), 7, () -> capture("host-sawmill-result", id)));
        steps.add(new Step("saw-verify", () -> server(p -> require(cut[0].paid(p, p.containerMenu),
                "Sawmill payment does not match the selected recipe")), () -> pending.isDone(), 4, () -> {}));
    }

    private void storageDelight(String name, boolean open) {
        String stage = name + (open ? "-door-open" : "-door-closed");
        steps.add(new Step(stage, () -> server(p -> require(
                FurnitureFixture.cabinet(Client.level(p), origin, open, false), "Wrong state at " + stage)),
                () -> pending.isDone() && FurnitureFixture.door(mc.level, origin, open), 4, () -> {}));
    }

    private void cabinet(String id) {
        int source = HostFixture.TRANSFER_SLOT;
        var pie = HostFixture.cabinetPie(plan.minecraft, Client::item);
        steps.add(new Step("cabinet-stock", () -> server(p -> {
            p.getInventory().setItem(source, new ItemStack(pie));
            p.containerMenu.broadcastChanges();
        }), () -> playerSource(source).getItem().is(pie), 6, () -> {}));
        steps.add(new Step("cabinet-pick", () -> Client.click(containerScreen(), playerSource(source)),
                () -> mc.player.containerMenu.getCarried().is(pie), 6, () -> {}));
        steps.add(new Step("cabinet-place", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getSlot(0).getItem().is(pie)
                        && mc.player.containerMenu.getCarried().isEmpty(), 6, () -> capture("host-cabinet-action", id)));
        steps.add(new Step("cabinet-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(pie), 6, () -> {}));
        steps.add(new Step("cabinet-return", () -> Client.click(containerScreen(), playerSource(source)),
                () -> playerSource(source).getItem().is(pie)
                        && mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        steps.add(new Step("cabinet-hover", () -> {
            var slot = playerSource(source);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(source), 9, () -> {
            require(HostFixture.pieTooltip(mc, pie), "Missing Farmer's Delight pie tooltip");
            capture("cabinet-tooltip", id);
        }));
        steps.add(new Step("cabinet-held", () -> server(p ->
                require(HostFixture.cabinet(Client.level(p), origin, true), "Cabinet should still be open")),
                () -> pending.isDone(), 6, () -> {}));
    }

    private void packGift(String name, String id) {
        boolean trapped = name.equals(HostFixture.TRAPPED);
        steps.add(new Step(name + "-supply", () -> server(p -> {
            p.getInventory().setItem(HostFixture.TRANSFER_SLOT, new ItemStack(Items.DIRT));
            p.containerMenu.broadcastFullState();
        }), () -> playerSource(HostFixture.TRANSFER_SLOT).getItem().is(Items.DIRT), 6, () -> {}));
        steps.add(new Step(name + "-pick", () -> Client.click(containerScreen(), playerSource(HostFixture.TRANSFER_SLOT)),
                () -> mc.player.containerMenu.getCarried().is(Items.DIRT), 6, () -> {}));
        steps.add(new Step(name + "-place", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(0).getItem().is(Items.DIRT),
                6, () -> capture(name + "-action", id)));
        if (!trapped) steps.add(new Step("gift-note", () -> {
            Client.click(containerScreen(), 75, 39);
            CreativeInput.tap(containerScreen(), 69, CreativeInput.classic(plan.minecraft));
            CreativeInput.type(containerScreen(), HostFixture.NOTE, CreativeInput.classic(plan.minecraft));
        }, () -> true, 6, () -> capture("gift-note", id)));
        // The native seal button closes the menu. Escape would discard this transaction.
        close(name, true, () -> Client.click(containerScreen(), trapped ? 104 : 24, trapped ? 43 : 56));
        steps.add(new Step(name + "-verify", () -> server(p -> require(
                HostFixture.packedGift(Client.level(p), origin, p, trapped), "Incorrect server gift " + name)),
                () -> pending.isDone(), 5, () -> {}));
        if (trapped) return;
        steps.add(new Step("gift-reopen", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                HostedInput.hit(mc, origin)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                && mc.player.containerMenu.getSlot(0).getItem().is(Items.DIRT), 8, () -> capture("gift-reopened", id)));
        steps.add(new Step("gift-unseal", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().is(Items.DIRT), 6, () -> {}));
        steps.add(new Step("gift-keep", () -> Client.click(containerScreen(), playerSource(HostFixture.TRANSFER_SLOT)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        steps.add(new Step("gift-check", () -> server(p -> require(
                HostFixture.unwrapped(Client.level(p), origin, p), "Incorrect unwrapped gift")), () -> pending.isDone(), 5, () -> {}));
        close("gift-reopened", false);
    }

    private final class ForbiddenControls {
        private ForbiddenFixture.Alloy choice;

        private void run(String name, String id) {
            if (name.equals("fa-wand")) {
                wand(id);
                return;
            }
            int slot = name.equals("fa-forge") ? 4 : plan.minecraft.startsWith("26.") ? 0 : 2;
            // The older Valhelsia wrappers append the same ordered 27+9 player cells.
            Runnable inventory = () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(mc.player.containerMenu.slots.size() - 36));
            steps.add(new Step(name + "-grab", inventory, () -> mc.player.containerMenu.getCarried().getCount() == 3,
                    6, () -> {}));
            steps.add(new Step(name + "-insert", () -> {
                var cell = mc.player.containerMenu.getSlot(slot);
                Client.click(containerScreen(), cell.x + 8, cell.y + 8, com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT);
            }, () -> mc.player.containerMenu.getCarried().getCount() == 2
                    && mc.player.containerMenu.getSlot(slot).getItem().is(Items.COAL), 7, () -> {}));
            steps.add(new Step(name + "-keep", inventory, () -> mc.player.containerMenu.getCarried().isEmpty(),
                    7, () -> capture(name + "-loaded", id)));
            verify(name + "-stored", slot, 1);
            steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(slot)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 1, 6, () -> {}));
            steps.add(new Step(name + "-return", inventory, () -> mc.player.containerMenu.getCarried().isEmpty()
                    && mc.player.getInventory().getItem(9).getCount() == 3, 8, () -> {}));
            verify(name + "-recovered", slot, 0);
            if (name.equals("fa-clibano") && plan.minecraft.startsWith("26.")) alloys(id);
        }

        private void verify(String name, int slot, int count) {
            steps.add(new Step(name, () -> server(p -> require(ForbiddenFixture.conserved(p, p.containerMenu, slot, count),
                    "Coal did not round-trip at " + name)), () -> pending.isDone(), 6, () -> {}));
        }

        private void reopen(String prefix, boolean fill) {
            steps.add(new Step(prefix + "-close", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 6, () -> {}));
            if (fill) steps.add(new Step("fa-browser-fill", () -> server(p ->
                    ForbiddenFixture.fillBrowser(Client.level(p), origin, plan.minecraft)),
                    () -> pending.isDone(), 6, () -> {}));
            steps.add(new Step(prefix + "-open", () -> ForbiddenFixture.click(mc, origin),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?>, 10, () -> {}));
        }

        private void alloys(String id) {
            reopen("fa-browser", true);
            steps.add(new Step("fa-browser-scroll", () -> {
                var screen = containerScreen();
                HostedInput.scroll(screen, plan.minecraft, (int) screenField(screen, "leftPos") - 112,
                        (int) screenField(screen, "topPos") + 46, -4);
            }, () -> true, 8, () -> {
                choice = ForbiddenFixture.Alloy.last(containerScreen());
                capture("fa-bottom", id);
            }));
            steps.add(new Step("fa-alloy-select", () -> Client.click(containerScreen(), choice.x(), choice.y()),
                    () -> choice.selected(mc.player.containerMenu), 7, () -> capture("fa-alloy", id)));
            steps.add(new Step("fa-alloy-server", () -> server(p -> require(choice.selected(p.containerMenu),
                    "Clibano selected a different output")), () -> pending.isDone(), 6, () -> {}));
            reopen("fa-alloy", false);
            steps.add(new Step("fa-reopened", () -> server(p -> require(choice.selected(p.containerMenu),
                    "Clibano forgot its selection")), () -> pending.isDone() && choice.selected(mc.player.containerMenu),
                    8, () -> capture("fa-reopened", id)));
        }

        private void wand(String id) {
            for (String tab : List.of("edit_spells", "edit_wand")) {
                String name = "fa-" + tab;
                steps.add(new Step(name, () -> Client.click(containerScreen(), 190, tab.equals("edit_wand") ? 34 : 62),
                        () -> ForbiddenFixture.tab(mc.player.containerMenu, tab), 9, () -> capture(name, id)));
                steps.add(new Step(name + "-server", () -> server(p -> require(ForbiddenFixture.tab(p.containerMenu, tab),
                        "Wrong Wand Desk tab")), () -> pending.isDone(), 6, () -> {}));
            }
            var spruce = Client.item(ForbiddenFixture.ROOT + "spruce_wand");
            steps.add(new Step("fa-wand-grab", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().is(spruce), 6, () -> {}));
            steps.add(new Step("fa-wand-input", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(3)),
                    () -> mc.player.containerMenu.getSlot(3).getItem().is(spruce)
                            && mc.player.containerMenu.getCarried().isEmpty(), 7, () -> {}));
            steps.add(new Step("fa-wand-apply", () -> Client.click(containerScreen(), 156, 116),
                    () -> ForbiddenFixture.crafted(mc.player.containerMenu, spruce), 8, () -> capture("fa-crafted", id)));
            steps.add(new Step("fa-wand-check", () -> server(p -> require(ForbiddenFixture.crafted(p.containerMenu, spruce)
                    && p.getInventory().getItem(9).isEmpty() && p.inventoryMenu.getCarried().isEmpty(),
                    "Wand Desk did not consume the input")), () -> pending.isDone(), 6, () -> {}));
        }
    }

    private void solderingRecipe(String id) {
        var stock = SolderingStock.first(plan.minecraft, Client::item);
        steps.add(new Step("solder-materials", () -> server(stock::supply),
                () -> stock.payment(mc.player, 0), 8, () -> {}));
        steps.add(new Step("solder-select", () -> Client.click(containerScreen(), 28, stock.row()),
                () -> mc.player.containerMenu.getSlot(0).getItem().is(stock.gate()), 10, () -> capture("solder-result", id)));
        steps.add(new Step("solder-preview", () -> server(p -> require(stock.payment(p, 0)
                && p.containerMenu.getSlot(0).getItem().is(stock.gate()), "Wrong soldering preview or cost")),
                () -> pending.isDone(), 4, () -> {}));
        steps.add(new Step("solder-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> stock.payment(mc.player, 1) && mc.player.containerMenu.getCarried().is(stock.gate()),
                8, () -> {}));
        steps.add(new Step("solder-return", () -> Client.click(containerScreen(), playerSource(11)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().countItem(stock.gate()) == 1,
                7, () -> {}));
        steps.add(new Step("solder-paid", () -> server(p -> require(stock.payment(p, 1)
                && p.getInventory().countItem(stock.gate()) == 1, "Incorrect payment for one soldered gate")),
                () -> pending.isDone(), 4, () -> {}));
        steps.add(new Step("solder-bulk", () -> {
            var owner = containerScreen();
            var slot = mc.player.containerMenu.getSlot(0);
            HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                    (int) screenField(owner, "topPos") + slot.y + 8);
        }, () -> stock.complete(mc.player, mc.player.containerMenu, mc.player.containerMenu.getCarried()),
                9, () -> capture("solder-bulk", id)));
        steps.add(new Step("solder-verify", () -> server(p -> require(
                stock.complete(p, p.containerMenu, p.containerMenu.getCarried()), "Wrong bulk soldering payment")),
                () -> pending.isDone(), 4, () -> {}));
    }

    private void workstationProduct(HostFixture fixture, String id) {
        String label = fixture.label;
        steps.add(new Step(label + "-stock", () -> server(p -> {
            var integrated = mc.getSingleplayerServer();
            fixture.seed(p, Client::item, plan.minecraft, command -> integrated.getCommands().performPrefixedCommand(
                    integrated.createCommandSourceStack().withSuppressedOutput(), command));
        }), () -> fixture.ready(mc.player, Client::item), 7, () -> {}));
        if (fixture == HostFixture.BREWER) steps.add(new Step("host-cold-hover", () -> {
            var slot = playerSource(HostFixture.STAND_SLOT);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(HostFixture.STAND_SLOT), 9, () -> {
            require(fixture.tooltip(mc, plan.minecraft), "Missing cold brewing stand tooltip");
            capture("host-cold-tooltip", id);
        }));
        for (int i = 0; i < fixture.inputs.size(); i++) {
            var input = fixture.inputs.get(i);
            int source = 12 + i;
            steps.add(new Step(label + "-get-" + source, () -> Client.click(containerScreen(), playerSource(source)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(input.id())), 5, () -> {}));
            steps.add(new Step(label + "-load-" + source, () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(input.slot())), () -> mc.player.containerMenu.getCarried().isEmpty()
                            && mc.player.getInventory().getItem(source).isEmpty(), 7, () -> {}));
        }
        if (fixture.timed()) steps.add(new Step(label + "-working", () -> {},
                () -> fixture.working(mc.player.containerMenu), 5, () -> capture(label + "-working", id)));
        if (fixture.hopper()) steps.add(new Step(label + "-grow", () -> server(p ->
                fixture.grow(Client.level(p), origin, plan.minecraft.equals("1.20.1"))), () -> true, 5, () -> {}));
        var harvest = new HostFixture.Harvest[1];
        steps.add(new Step(label + "-product", () -> {}, () -> fixture.produced(mc.player.containerMenu, Client::item),
                6, () -> {
                    harvest[0] = fixture.harvest(mc.player.containerMenu);
                    capture(label + "-product", id);
                }));
        if (fixture == HostFixture.INFERIUM) {
            var growth = new java.util.concurrent.atomic.AtomicInteger();
            steps.add(new Step(label + "-preview", () -> {
                var slot = mc.player.containerMenu.getSlot(1);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
                server(p -> growth.set(HostFixture.mysticalTicks(Client.level(p), origin, true)));
            }, () -> pending.isDone() && growth.get() == HostFixture.mysticalTicks(mc.level, origin, false)
                    && screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(1),
                    10, () -> capture(label + "-preview", id)));
        }
        steps.add(new Step(label + "-collect", () -> {
            var owner = containerScreen();
            var slot = owner.getMenu().getSlot(fixture.output(owner.getMenu()));
            HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                    (int) screenField(owner, "topPos") + slot.y + 8);
        }, () -> mc.player.containerMenu.getCarried().isEmpty()
                && fixture.claimed(mc.player, mc.player.containerMenu, Client::item, harvest[0]), 8,
                () -> server(p -> require(p.containerMenu.getCarried().isEmpty()
                        && fixture.claimed(p, p.containerMenu, Client::item, harvest[0]), "Lost output from " + label))));
    }

    private void cucumberHints(String id) {
        var sample = new CucumberHints(plan.minecraft);
        steps.add(new Step("ec-hints-sample", () -> server(p -> sample.supply(p.containerMenu, true)),
                () -> pending.isDone() && sample.ready(mc.player.containerMenu), 8, () -> {}));
        for (var view : CucumberHints.View.values()) {
            steps.add(new Step(view.label, () -> {
                var slot = mc.player.containerMenu.getSlot(1);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
                sample.begin(mc, view);
            }, () -> true, 8, () -> sample.verify(mc, mc.player.containerMenu, view, () -> capture(view.label, id))));
        }
        steps.add(new Step("ec-hints-reset", () -> server(p -> sample.supply(p.containerMenu, false)),
                () -> pending.isDone() && !mc.player.containerMenu.getSlot(1).hasItem(), 8, () -> {}));
    }

    private void extendedRecipe(ExtendedCraftingCase sample, String id) {
        String version = plan.minecraft;
        String label = sample.label;
        if (sample == ExtendedCraftingCase.COMPRESSOR)
            steps.add(new Step("ec-limit", () -> Client.click(containerScreen(), 95, 80),
                    () -> ExtendedCraftingCase.unlimited(mc.level.getBlockEntity(origin)), 8, () -> {}));
        if (sample == ExtendedCraftingCase.ULTIMATE)
            steps.add(new Step("ec-pause", () -> Client.click(containerScreen(), 232, 120),
                    () -> ExtendedCraftingCase.stopped(mc.level.getBlockEntity(origin)), 8, () -> {}));
        steps.add(new Step(label + "-seed", () -> server(p -> sample.load(p.containerMenu,
                Client.level(p).getBlockEntity(origin), version, Client::item)),
                () -> sample.prepared(mc.player.containerMenu, mc.level.getBlockEntity(origin), version, sample.result(Client::item)),
                10, () -> capture(label, id)));
        if (sample == ExtendedCraftingCase.ULTIMATE)
            steps.add(new Step("ec-resume", () -> Client.click(containerScreen(), 232, 120),
                    () -> ExtendedCraftingCase.processing(mc.level.getBlockEntity(origin), version),
                    6, () -> capture("ec-processing", id)));
        if (sample != ExtendedCraftingCase.ELITE) {
            steps.add(new Step(label + "-complete", () -> {
                if (sample == ExtendedCraftingCase.COMPRESSOR) Client.click(containerScreen(), 74, 34);
            }, () -> sample.complete(mc.player.containerMenu, mc.level.getBlockEntity(origin), version,
                    sample.result(Client::item)), 8, () -> capture(label + "-result", id)));
        }
        var before = new java.util.concurrent.atomic.AtomicInteger();
        steps.add(new Step(label + "-claim", () -> {
            before.set(mc.player.getInventory().countItem(sample.result(Client::item)));
            var screen = containerScreen();
            var slot = screen.getMenu().getSlot(sample.output);
            HostedInput.shiftClick(screen, version, (int) screenField(screen, "leftPos") + slot.x + 8,
                    (int) screenField(screen, "topPos") + slot.y + 8);
        }, () -> sample.claimed(mc.player.containerMenu, mc.player, mc.level.getBlockEntity(origin),
                version, sample.result(Client::item), before.get()), 8, () -> {}));
        steps.add(new Step(label + "-verified", () -> server(p -> require(sample.claimed(p.containerMenu, p,
                        Client.level(p).getBlockEntity(origin), version, sample.result(Client::item), before.get()),
                "Server rejected " + label)), () -> pending.isDone(), 6, () -> {}));
    }

    private void dragonsteel() {
        boolean legacy = plan.minecraft.equals("1.20.1");
        for (boolean finish : new boolean[] { false, true }) {
            String action = finish ? "iaf-forged" : "iaf-firing";
            steps.add(new Step(action, () -> server(p ->
                    MythMachine.heat(Client.level(p), origin, Client.item(MythMachine.BLOOD), finish)),
                    () -> finish ? MythMachine.forged(mc.player.containerMenu, Client.item(MythMachine.INGOT))
                            : MythMachine.firing(mc.player.containerMenu, Client.item(MythMachine.BLOOD), legacy),
                    10, () -> capture(action, MythMachine.INLET)));
        }
        var before = new java.util.concurrent.atomic.AtomicInteger();
        steps.add(new Step("iaf-inlet-claim", () -> {
            before.set(mc.player.getInventory().countItem(Client.item(MythMachine.INGOT)));
            var screen = containerScreen();
            var slot = screen.getMenu().getSlot(2);
            HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                    (int) screenField(screen, "topPos") + slot.y + 8);
        }, () -> !mc.player.containerMenu.getSlot(2).hasItem() && mc.player.containerMenu.getCarried().isEmpty()
                && mc.player.getInventory().countItem(Client.item(MythMachine.INGOT)) == before.get() + 1, 8, () -> {}));
        steps.add(new Step("iaf-inlet-claimed", () -> server(p -> require(!p.containerMenu.getSlot(0).hasItem()
                        && !p.containerMenu.getSlot(1).hasItem() && !p.containerMenu.getSlot(2).hasItem()
                        && p.getInventory().countItem(Client.item(MythMachine.INGOT)) == before.get() + 1
                        && p.containerMenu.getCarried().isEmpty(), "Failed fire dragonsteel claim")),
                () -> pending.isDone(), 6, () -> {}));
    }

    private void silentWork(SilentWork work, String id) {
        String name = work.label;
        steps.add(new Step(name + "-prepare", () -> server(p -> work.seed(p, Client::item)),
                () -> work.ready(mc.player), 6, () -> {}));
        for (int i = 0; i < work.inputs(); i++) {
            int slot = i;
            steps.add(new Step(name + "-input-" + slot, () -> {
                Client.click(containerScreen(), playerSource(9 + slot));
                Client.click(containerScreen(), mc.player.containerMenu.getSlot(slot));
            }, () -> work.inserted(mc.player.containerMenu, slot), 4, () -> {}));
        }
        if (work == SilentWork.CHARGE) {
            steps.add(new Step(name + "-unformed", () -> server(p -> require(SilentWork.unformed(p.containerMenu),
                    "Unexpected daytime charge")), () -> pending.isDone() && SilentWork.unformed(mc.player.containerMenu),
                    10, () -> capture(name + "-unformed", id)));
            steps.add(new Step(name + "-build", () -> server(p ->
                    SilentWork.pillars(Client.level(p), origin, Client.block(SilentWork.CAP))),
                    () -> pending.isDone(), 4, () -> {}));
        }
        steps.add(new Step(name + "-work", () -> {}, () -> work.working(mc.player.containerMenu),
                3, () -> capture(name + "-work", id)));
        steps.add(new Step(name + "-done", () -> {}, () -> work.complete(mc.player, mc.player.containerMenu, false),
                7, () -> {
            capture(name + "-done", id);
            server(p -> require(work.complete(p, p.containerMenu, false), "Incorrect output from " + name));
        }));
        for (int i = 0; i < work.outputs(); i++) {
            int slot = work.inputs() + i;
            steps.add(new Step(name + "-take-" + slot, () -> {
                var owner = containerScreen();
                var cell = mc.player.containerMenu.getSlot(slot);
                HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + cell.x + 8,
                        (int) screenField(owner, "topPos") + cell.y + 8);
            }, () -> !mc.player.containerMenu.getSlot(slot).hasItem(), 6, () -> {}));
        }
        steps.add(new Step(name + "-collected", () -> {}, () -> work.complete(mc.player, mc.player.containerMenu, true),
                6, () -> server(p -> require(work.complete(p, p.containerMenu, true), "Failed to collect " + name))));
        if (work == SilentWork.CHARGE) steps.add(new Step(name + "-cleanup", () -> server(p ->
                SilentWork.pillars(Client.level(p), origin, Blocks.AIR)), () -> pending.isDone(), 4, () -> {}));
    }

    private void container(String name, String id) {
        if (name.equals("collector-advanced")) {
            collector(true);
            return;
        }
        if (org.siu.fixture.FlyMenu.mounted(name)) {
            steps.add(new Step(name + "-equip", () -> server(p ->
                    org.siu.fixture.FlyMenu.prepare(Client.level(p), origin, p, Client.item(id), name)),
                    () -> mc.player.getMainHandItem().is(Client.item(id))
                            && org.siu.fixture.FlyMenu.aimed(mc, origin, name), 6, () -> {}));
            steps.add(new Step(name + "-place", () -> org.siu.fixture.FlyMenu.place(mc, origin, name),
                    () -> org.siu.fixture.FlyMenu.placed(mc, origin, name)
                            && mc.player.getMainHandItem().isEmpty(), 6, () -> {}));
            steps.add(new Step(name + "-edit", () -> org.siu.fixture.FlyMenu.edit(mc, origin, name, plan.minecraft),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?>, 12, () -> capture(name, id)));
            close(name, true);
            return;
        }
        if (name.startsWith("ht-")) steps.add(new Step(name + "-style",
                () -> ArsenalFixture.chooseStyle(ArsenalFixture.MODERN.equals(name)), () -> true, 8, () -> {}));
        var structure = MekanismStructures.matches(name) ? new MekanismStructures() : null;
        var extreme = name.startsWith("er-") ? new ReactorFixture(name) : null;
        var factory = name.startsWith("ie-formed-") ? new EngineeringStructure() : null;
        boolean placeConnector = plan.minecraft.equals("26.1.2") && name.startsWith("transporter-");
        boolean powah = plan.scenario.equals("powah") && !name.equals(BOUNDARY);
        boolean reactor = name.equals(PowahFixture.REACTOR);
        if (name.startsWith("mek-") && plan.minecraft.equals("1.20.1")) steps.add(new Step(name + "-clear",
                () -> server(p -> MekanismStructures.clear(Client.level(p), origin)),
                () -> mc.level.isEmptyBlock(origin) && mc.level.getBlockEntity(origin) == null, 2, () -> {}));
        if (name.startsWith("dyson-")) steps.add(new Step(name + "-clear",
                () -> server(p -> Client.level(p).removeBlock(origin, false)),
                () -> mc.level.isEmptyBlock(origin) && mc.level.getBlockEntity(origin) == null, 5, () -> {}));
        if (TransportFixture.matches(name)) steps.add(new Step(name + "-clear",
                () -> server(p -> TransportFixture.clear(Client.level(p), origin)),
                () -> mc.level.isEmptyBlock(origin) && mc.level.getBlockEntity(origin) == null, 4, () -> {}));
        steps.add(new Step("fixture-" + name, () -> server(p -> {
            if (name.startsWith("de-")) {
                DraconicFixture.place(p, Client.level(p), origin, id, Client::block);
                return;
            }
            if (name.startsWith("fa-")) {
                ForbiddenFixture.place(p, Client.level(p), origin, id, plan.minecraft, Client::block);
                if (id.equals(ForbiddenFixture.WAND)) ForbiddenFixture.wand(Client.level(p), origin, p, Client::item);
                if (id.equals(ForbiddenFixture.SMELTER) && !plan.minecraft.equals("1.20.1"))
                    ForbiddenFixture.insert(Client.level(p), origin, plan.minecraft, 2);
                return;
            }
            if (name.equals("tf-uncraft")) UncraftingFixture.seed(p);
            if (name.equals("logic-table")) p.getInventory().setItem(9, new ItemStack(Client.item(LogicFixture.GATE)));
            if (plan.scenario.equals("fieldnet") || plan.scenario.equals("fieldchem")) {
                FieldNetworkFixture.place(p, Client.level(p), origin, name, plan.scenario.equals("fieldchem"),
                        Client.block(id), Client::block, Client::item);
                return;
            }
            if (name.equals("sfm-manager") || name.equals("sfm-tunnel") || name.equals("ap-inventory")) {
                AutomationFixture.place(p, Client.level(p), origin, name, Client.block(id), Client::item);
                return;
            }
            if (name.startsWith("evil-")) {
                EvilFixture.place(p, Client.level(p), origin, id, Client::block);
                return;
            }
            if (name.startsWith("idnet-")) {
                DynamicsFixture.place(p, Client.level(p), origin, name, Client.block(id), Client::item);
                return;
            }
            if (extreme != null) {
                extreme.build(p, Client.level(p), origin, id, Client::block);
                return;
            }
            if (id.startsWith("oritech:")) {
                OritechFixture.place(p, Client.level(p), origin, name, id, plan.minecraft, Client::block);
                return;
            }
            if (id.startsWith("stevescarts:")) {
                SteveCartFixture.place(p, Client.level(p), origin, Client.block(id));
                return;
            }
            if (name.startsWith("rail-formed-")) {
                RailFixture.form(p, Client.level(p), origin, id, Client::block);
                return;
            }
            if (name.startsWith("rail-")) {
                RailFixture.place(p, Client.level(p), origin, Client.block(id), id, Client.item(RailFixture.CROWBAR));
                return;
            }
            if (factory != null) {
                factory.form(p, Client.level(p), origin, id, Client.block(id));
                if (name.equals(EngineeringStructure.SHELF)) EngineeringStructure.giveCrate(p, Client.item(EngineeringStructure.CRATE));
                return;
            }
            if (structure != null) {
                structure.build(Client.level(p), origin, name, Client::block);
                return;
            }
            if (name.equals("ae2-radio")) {
                AeNetworkFixture.prepare(mc.getSingleplayerServer(), p, origin, Client::item, plan.minecraft);
                return;
            }
            if (id.equals(AeRequesterFixture.BLOCK)) {
                AeRequesterFixture.prepare(mc.getSingleplayerServer(), p, origin);
                return;
            }
            if (PneumaticTools.charging(name)) {
                PneumaticTools.prepare(p, Client.level(p), origin, name, plan.minecraft, Client::block, Client::item);
                return;
            }
            if (name.startsWith("pnc-")) {
                PneumaticFixture.place(p, Client.level(p), origin, id, Client::block);
                if (plan.scenario.equals("pncwork"))
                    PneumaticWork.prepare(p, Client.level(p), origin, name, plan.minecraft, Client::item);
                return;
            }
            if (name.equals(LogisticsFixture.NODE)) {
                LogisticsFixture.placeNode(p, Client.level(p), origin, Client.item(LogisticsFixture.WRENCH));
                return;
            }
            if (name.startsWith("tl-")) {
                TransferLabelFixture.place(p, Client.level(p), origin, name, Client.item(TransferLabelFixture.item(name)));
                return;
            }
            if (name.startsWith("rs-")) {
                RefinedFixture.prepare(p, Client.level(p), origin, id, Client::block);
                if (name.equals("rs-preview-grid")) RefinedFixture.attachCrafter(p, Client.level(p), origin, Client::block);
                if (plan.scenario.equals("refined") && name.equals("rs-crafting_grid")
                        || name.equals("rs-classic-crafting_grid"))
                    RefinedShortcuts.seed(p);
                if (plan.scenario.equals("steps") && name.equals("rs-crafting_grid"))
                    StepCrafterFixture.attach(p, Client.level(p), origin, Client.block("stepcrafter:step_crafter"));
                return;
            }
            if (name.equals("fb-double")) {
                org.siu.fixture.FramingFixture.doubleChest(Client.level(p), origin, Client.block(id));
                return;
            }
            if (name.startsWith("pipe-md-")) {
                PipeFixture.prepareIo(p, Client.level(p), origin, Client.block(id), Client.item(PipeFixture.attachment(name)), name);
                return;
            }
            if (name.startsWith("pipe-")) {
                p.getInventory().clearContent();
                p.inventoryMenu.broadcastFullState();
                PipeFixture.place(Client.level(p), origin, Client.block(id), Client.item("pipez:ultimate_upgrade"));
                return;
            }
            if (placeConnector) {
                TransportFixture.prepareConnector(p, Client.level(p), origin, name, Client.block("industrialforegoing:dissolution_chamber"),
                        Client.item(TransportFixture.connector(name)));
                return;
            }
            if (TransportFixture.matches(name)) {
                TransportFixture.place(p, Client.level(p), origin, name, Client.block(id),
                        Client.block("industrialforegoing:dissolution_chamber"));
                return;
            }
            if (name.equals("jewelry-station") || name.startsWith("apoth-") || name.startsWith("occult-") || name.startsWith("drawer-") || name.startsWith("dyson-") || name.startsWith("industrial-")
                    || name.startsWith("rf-") || name.startsWith("xy-") || name.equals("torch-lantern") || name.startsWith("meter-") || name.startsWith("pylon-")) {
                p.getInventory().clearContent();
                if (name.equals("xy-fabricator")) p.getInventory().setItem(9, new ItemStack(Items.IRON_INGOT, 4));
                p.inventoryMenu.broadcastFullState();
                var block = Client.block(id);
                var level = Client.level(p);
                var station = McJtyFixture.position(origin, name);
                if (name.startsWith("rf-")) McJtyFixture.place(p, level, station, block, name);
                else {
                    level.setBlock(station, block.defaultBlockState(), 3);
                    block.setPlacedBy(level, station, level.getBlockState(station), p, new ItemStack(block.asItem()));
                }
                if (name.startsWith("xy-")) {
                    var state = level.getBlockState(origin);
                    require(!state.isAir() && state.getBlock() == block && level.getBlockEntity(origin) != null,
                            "Expected XyCraft machine " + id + " with a block entity at " + origin + ", got " + state);
                }
                if (name.startsWith("drawer-")) DrawerFixture.seed(level, origin, p, id, Client.item(DrawerFixture.COPPER));
                if (name.equals(IndustrialFixture.CHAMBER))
                    IndustrialFixture.seed(p, Client::item, plan.minecraft);
                return;
            }
            if (name.startsWith("furniture-") && id.startsWith(WorkshopFixture.MOD)) {
                WorkshopFixture.storage(p, Client.level(p), origin, id, Client::block);
                return;
            }
            if (name.startsWith("workshop-")) {
                WorkshopFixture.place(p, Client.level(p), origin, id, Client::block);
                return;
            }
            if (name.startsWith("appliance-")) {
                ApplianceFixture.find(id).place(p, Client.level(p), origin, Client.block(id),
                    plan.minecraft.equals("1.20.1") && !ReferenceLoader.FABRIC);
                return;
            }
            if (name.equals(KitchenFixture.BOARD)) KitchenFixture.boardStock(p);
            if (name.startsWith("cookbook-")) KitchenFixture.ingredients(p);
            if (ConnectedKitchen.applies(name, plan.minecraft)) ConnectedKitchen.place(Client.level(p), origin, p, Client::block);
            if (name.startsWith("villager-")) {
                var inhabitant = name.equals(EasyVillagerFixture.BARTERER)
                        ? EasyVillagerFixture.PIGLIN : EasyVillagerFixture.VILLAGER;
                EasyVillagerFixture.place(Client.level(p), origin, p, Client.block(id), Client.item(inhabitant), name);
                return;
            }
            if (name.startsWith("gadget-")) {
                GadgetFixture.place(Client.level(p), origin, p, Client.block(id), name, Client::item);
                return;
            }
            if (name.startsWith("quarry-")) {
                QuarryFixture.place(Client.level(p), origin, p, Client.block(id), name, Client.item(QuarryFixture.SETTER));
                if (name.equals(QuarryFixture.MOVER)) QuarryFixture.prepareMover(p, Client.item(QuarryFixture.BASE), plan.minecraft);
                return;
            }
            if (name.startsWith("mystical-")) {
                MysticalFixture.place(Client.level(p), origin, p, Client.block(id), name, Client.item(MysticalFixture.PICK));
                return;
            }
            if (name.startsWith("farm-")) {
                FarmingFixture.place(Client.level(p), origin, p, Client.block(id), name);
                return;
            }
            if (name.startsWith("kitchen-")) {
                KitchenFixture.find(name).place(Client.level(p), origin, p, Client.block(id), Client::item);
                return;
            }
            if (name.startsWith("inherited-")) {
                InheritedMenus.forLabel(name).place(Client.level(p), origin, p, Client.block(id));
                return;
            }
            if (name.startsWith("station-")) {
                StationFixture.place(Client.level(p), origin, Client.block(id), name.equals("station-slab"));
                return;
            }
            if (name.startsWith("magica-")) {
                MagicaFixture.place(p, Client.level(p), origin, Client.block(id), id, plan.minecraft);
                return;
            }
            if (name.startsWith("loot-")) {
                LootrFixture.place(Client.level(p), origin, Client.block(id));
                return;
            }
            if (powah && PowahFixture.prepare(name, Client.level(p), origin, p, Client.block(id),
                    Client::item, Client::block, plan.minecraft)) return;
            if (name.startsWith("ht-")) Client.level(p).setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
            if (MythMachine.INLET.equals(id)) {
                MythMachine.assemble(Client.level(p), origin, Client::block);
                return;
            }
            place(p, id);
            if (OwnedDeviceFixture.storage(name))
                OwnedDeviceFixture.fitStorage(name, p, Client.level(p), origin, plan.minecraft, Client::item);
            if (ArsenalFixture.STORAGE.equals(name)) {
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Client.item(ArsenalFixture.KEY)));
                p.inventoryMenu.broadcastFullState();
            }
            if (name.equals("mr-router")) RouterFixture.prepare(p, Client::item);
            if (name.startsWith("mek-")) require(Client.level(p).getBlockState(origin).getBlock() == Client.block(id),
                    "Server failed to place " + id + ", got " + Client.level(p).getBlockState(origin));
            if (name.startsWith("spells-")) SpellbookFixture.seed(p, name, Client::item);
            if (name.startsWith("astral-")) AstralFixture.materials(p);
            if (name.equals("aura-crate")) AuraFixture.name(p, Client.level(p), origin);
            if (name.equals("ars-lectern")) ArsFixture.connect(p, Client.level(p), origin);
            if (id.equals(ArsFixture.JAR)) ArsFixture.jar(name).contain(p, Client.level(p), origin);
            if (name.equals("ars-nexus")) ArsFixture.seedNexus(p, Client.level(p), Client.item(ArsFixture.SCROLL));
            if (id.equals(AeFluxFixture.PROVIDER)) AeFluxFixture.prepare(p, Client::item);
            if (id.equals(AeFluxFixture.ACCESSOR)) {
                p.getInventory().setItem(12, ItemStack.EMPTY);
                p.inventoryMenu.broadcastFullState();
            }
            if (id.equals("sophisticatedstorage:decoration_table")) DecorationFixture.seed(p, decorationBarrel());
            if (name.equals(CABLE)) {
                var level = Client.level(p);
                var pos = origin.south();
                var cell = Client.block("powah:energy_cell_basic");
                level.setBlock(pos, cell.defaultBlockState(), 3);
                cell.setPlacedBy(level, pos, level.getBlockState(pos), p, new ItemStack(cell.asItem()));
            }
        }),
                () -> MythMachine.INLET.equals(id) ? MythMachine.assembled(mc.level, origin, Client::block)
                        : id.equals(WorkshopFixture.TABLE) ? WorkshopFixture.powered(mc.level, origin, Client.block(id))
                        : id.equals(FurnitureFixture.MAILBOX.block) ? mc.level.getBlockState(WorkshopFixture.mailbox(origin)).is(Client.block(id))
                        : placeConnector ? mc.player.getMainHandItem().is(Client.item(TransportFixture.connector(name)))
                                && mc.level.isEmptyBlock(origin) && !mc.level.isEmptyBlock(origin.east())
                        : reactor ? mc.player.getMainHandItem().getCount() == 36 && mc.level.isEmptyBlock(origin)
                        : name.startsWith("tl-") ? mc.player.getMainHandItem().getCount() == 2
                                && mc.level.getBlockState(TransferLabelFixture.position(origin, name)).getBlock() == Client.block(id)
                        : name.startsWith("rf-") ? McJtyFixture.ready(mc.level, McJtyFixture.position(origin, name), Client.block(id))
                        : mc.level.getBlockState(origin).getBlock() == Client.block(id), 8, () -> {}));
        if (name.startsWith("tl-")) {
            // Deliver the rotation before the interaction, otherwise the server can reopen the previous label.
            steps.add(new Step(name + "-aim", () -> HostedInput.aim(mc, TransferLabelFixture.hit(origin, name).getLocation()),
                    () -> true, 6, () -> {}));
            steps.add(new Step(name + "-mounted", () -> TransferLabelFixture.attach(mc, origin, name),
                    () -> mc.player.getMainHandItem().getCount() == 1 && Client.screen(mc) == null, 9, () -> {}));
        }
        if (extreme != null) steps.add(new Step(name + "-formed", () -> HostedInput.aim(mc, Vec3.atCenterOf(origin)),
                () -> mc.level.getBlockState(origin).getBlock() == Client.block(id) && ReactorFixture.formed(mc.level, origin),
                12, () -> server(p -> require(ReactorFixture.formed(Client.level(p), origin), "Unformed " + name))));
        if (name.startsWith("rail-formed-"))
            steps.add(new Step(name + "-formed", () -> HostedInput.aim(mc, Vec3.atCenterOf(origin)),
                    () -> mc.level.getBlockState(origin).is(Client.block(id)) && RailFixture.formed(mc.level, origin),
                    10, () -> server(p -> require(RailFixture.formed(Client.level(p), origin), "Unformed " + name))));
        if (name.startsWith("rail-")) steps.add(new Step(name + "-ready", () -> {},
                () -> RailFixture.ready(mc, origin, id, Client.block(id), Client.item(RailFixture.CROWBAR)), 8, () -> {}));
        if (factory != null) steps.add(new Step(name + "-formed", () -> HostedInput.aim(mc, Vec3.atCenterOf(origin)),
                () -> EngineeringStructure.formed(mc.level, origin, Client.block(id)), 9, () -> {}));
        if (name.equals(EngineeringStructure.SHELF)) {
            steps.add(new Step("ie-shelf-ready", () -> {},
                    () -> mc.player.getMainHandItem().is(Client.item(EngineeringStructure.CRATE)), 5, () -> {}));
            steps.add(new Step("ie-shelf-install", () -> EngineeringStructure.insertCrate(mc, origin),
                    () -> mc.player.getMainHandItem().isEmpty() && Client.screen(mc) == null, 8, () -> {}));
        }
        if (structure != null) steps.add(new Step(name + "-formed", () -> {},
                () -> MekanismStructures.formed(mc.level, origin), 15, () -> server(p ->
                        require(MekanismStructures.formed(Client.level(p), origin), "Unformed " + name))));
        if (name.startsWith("kitchen-")) {
            var fixture = KitchenFixture.find(name);
            if (fixture.upgrade() != null) {
                steps.add(new Step(name + "-equip", () -> {}, () -> mc.player.getMainHandItem().is(Client.item(fixture.upgrade())), 5, () -> {}));
                steps.add(new Step(name + "-upgrade", () -> fixture.install(mc, origin),
                        () -> mc.player.getMainHandItem().isEmpty() && Client.screen(mc) == null, 10, () -> {}));
            }
        }
        if (name.equals("fly-stock")) steps.add(new Step(name + "-keeper", () -> {},
                () -> org.siu.fixture.FlyMenu.ready(mc.level, origin), 10, () -> {}));
        if (DireFixture.needsStack(name)) steps.add(new Step(name + "-seed",
                () -> server(DireFixture::seed), () -> DireFixture.stairs(mc.player.getInventory().getItem(9), 3), 6, () -> {}));
        if (RfTool.hasCardEditor(name)) steps.add(new Step(name + "-seed", () -> server(p -> {
            p.getInventory().setItem(9, new ItemStack(Client.item(RfTool.SHAPE.item)));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getInventory().getItem(9).is(Client.item(RfTool.SHAPE.item)), 6, () -> {}));
        if (name.equals("rf-modular_storage")) steps.add(new Step("rf-modular-seed",
                () -> server(p -> RfStorage.seed(p, Client.item(RfStorage.MODULE))),
                () -> RfStorage.seeded(mc.player, Client.item(RfStorage.MODULE)), 6, () -> {}));
        if (name.equals("rf-machine_infuser")) steps.add(new Step("rf-infuser-seed",
                () -> server(p -> McJtyFixture.seedInfuser(p, Client.item(McJtyFixture.SHARD))),
                () -> mc.player.getInventory().getItem(9).getCount() == 9, 6, () -> {}));
        if (name.equals(LaserFixture.NODE)) steps.add(new Step(name + "-seed",
                () -> server(p -> LaserFixture.seed(p, Client.item(LaserFixture.CARD_ID), Client.item(LaserFixture.CLONER_ID))),
                () -> mc.player.getInventory().getItem(9).is(Client.item(LaserFixture.CARD_ID)), 6, () -> {}));
        if (name.equals("meter-monitor")) steps.add(new Step(name + "-formed",
                () -> MeterFixture.form(mc, origin), () -> MeterFixture.formed(mc, origin), 8, () -> {}));
        if (id.equals(EquipmentFixture.TANK)) {
            steps.add(new Step(name + "-bucket", () -> {}, () -> mc.player.getMainHandItem().is(Items.WATER_BUCKET), 6, () -> {}));
            steps.add(new Step(name + "-pour", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    HostedInput.hit(mc, origin)), () -> mc.player.getMainHandItem().is(Items.BUCKET)
                    && Client.screen(mc) == null, 8, () -> {}));
            steps.add(new Step(name + "-stow", () -> server(EquipmentFixture::stowBucket),
                    () -> pending.isDone() && mc.player.getMainHandItem().isEmpty()
                            && mc.player.getInventory().getItem(10).is(Items.BUCKET), 6, () -> {}));
        }
        if (name.startsWith("rs-")) steps.add(new Step(name + "-network", () -> {}, () -> true, 24, () -> {}));
        if (name.startsWith("rs-type-")) steps.add(new Step(name + "-seed", () -> server(p -> require(
                RefinedStorageGauge.seed(Client.level(p), origin, name), "Could not fill " + name)),
                () -> pending.isDone(), 5, () -> {}));
        if (name.startsWith("rs-chemical-")) steps.add(new Step(name + "-seed", () -> server(p -> require(
                RefinedChemical.seed(p, Client.level(p), origin, Client.item(RefinedChemical.TANK)),
                "Could not fill chemical storage for " + name)),
                () -> pending.isDone() && mc.player.getInventory().getItem(9).getCount() == 1, 5, () -> {}));
        if (placeConnector) {
            steps.add(new Step(name + "-crouch", () -> mc.options.keyShift.setDown(true),
                    () -> mc.player.isShiftKeyDown(), 6, () -> {}));
            steps.add(new Step(name + "-attach", () -> TransportFixture.attach(mc, origin),
                    () -> mc.player.getMainHandItem().isEmpty() && mc.level.getBlockState(origin).getBlock() == Client.block(id),
                    9, () -> mc.options.keyShift.setDown(false)));
            steps.add(new Step(name + "-stand", () -> {}, () -> !mc.player.isShiftKeyDown(), 6,
                    () -> server(p -> require(TransportFixture.ready(Client.level(p), origin, name)
                            && p.getMainHandItem().isEmpty(), "Unconfirmed connector " + name))));
        }
        if (TransportFixture.matches(name)) {
            steps.add(new Step(name + "-installed", () -> {}, () -> TransportFixture.ready(mc.level, origin, name), 5, () -> {}));
            steps.add(new Step(name + "-aim", () -> HostedInput.aim(mc, TransportFixture.hit(mc, origin, name).getLocation()),
                    () -> true, 7, () -> {}));
        }
        if (name.startsWith("pipe-md-")) {
            steps.add(new Step(name + "-equip", () -> {},
                    () -> mc.player.getMainHandItem().is(Client.item(PipeFixture.attachment(name))), 6, () -> {}));
            steps.add(new Step(name + "-attach", () -> PipeFixture.mount(mc, origin),
                    () -> mc.player.getMainHandItem().isEmpty() && Client.screen(mc) == null, 9, () -> {}));
        }
        if (name.startsWith("bbl-") || name.startsWith("drawer-") || name.startsWith("idnet-") || name.startsWith("xy-") || name.startsWith("pipe-")) steps.add(new Step(name + "-aim",
                () -> HostedInput.aim(mc, name.startsWith("pipe-") ? PipeFixture.hit(origin).getLocation()
                        : Vec3.atCenterOf(origin)), () -> true, 7, () -> {}));
        if (ArsenalFixture.STORAGE.equals(name)) {
            steps.add(new Step("ht-key", () -> {}, () -> mc.player.getMainHandItem().is(Client.item(ArsenalFixture.KEY)),
                    6, () -> {}));
            steps.add(new Step("ht-unlock", () -> ArsenalFixture.unlock(mc, origin), () -> ArsenalFixture.unlocked(mc, origin),
                    6, () -> server(p -> {
                        ArsenalFixture.supply(p, Client::item);
                        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                        p.inventoryMenu.broadcastFullState();
                    })));
            steps.add(new Step("ht-stow-key", () -> {}, () -> mc.player.getMainHandItem().isEmpty(), 6, () -> {}));
        }
        boolean crouch = id.equals(BiblioFixture.LABEL) || name.equals("shell-forge") || id.equals(ArsFixture.JAR) || name.equals("ars-nexus") || McJtyFixture.screen(name) || name.equals("rs-storage_monitor") || name.equals("rs-classic-storage_monitor")
                || DrawerFixture.controller(name) || name.equals(IndustrialFixture.UNIT);
        if (crouch) steps.add(new Step(name + "-sneak",
                () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), 6, () -> {}));
        if (reactor) steps.add(new Step("powah-reactor-assembled", () -> PowahFixture.placeReactor(mc, origin),
                () -> PowahFixture.built(mc.level, origin, mc.player), 8, () -> server(p ->
                        require(PowahFixture.built(Client.level(p), origin, p), "Incomplete server reactor"))));
        if (powah && name.equals("powah-player_transmitter")) {
            steps.add(new Step("powah-card-use", () -> PowahFixture.bind(mc), () -> true, 8, () -> {}));
            steps.add(new Step("powah-card-bound", () -> server(p -> PowahFixture.stowCard(p, Client.level(p))),
                    () -> pending.isDone() && mc.player.getMainHandItem().isEmpty()
                            && !mc.player.getInventory().getItem(9).isEmpty(), 6, () -> {}));
        }
        if (EasyVillagerFixture.trader(name)) {
            for (boolean job : new boolean[]{false, true}) {
                String action = name + (job ? "-composter" : "-villager");
                var item = Client.item(job ? "minecraft:composter" : EasyVillagerFixture.VILLAGER);
                steps.add(new Step(action + "-hold", () -> server(p -> EasyVillagerFixture.equip(p, item)),
                    () -> mc.player.getMainHandItem().is(item), 6, () -> {}));
                steps.add(new Step(action + "-use", () -> EasyVillagerFixture.install(mc, origin),
                    () -> mc.player.getMainHandItem().isEmpty() && EasyVillagerFixture.installed(mc.level, origin, job), 8,
                    () -> server(p -> require(p.containerMenu == p.inventoryMenu && p.getMainHandItem().isEmpty()
                        && EasyVillagerFixture.installed(Client.level(p), origin, job), action))));
            }
        }
        if (name.equals("fa-forge") && plan.minecraft.equals("1.21.1")) {
            // This release activates a newly built pattern on first use and
            // checks the previous state before opening the menu.
            steps.add(new Step(name + "-activate", () -> ForbiddenFixture.click(mc, origin),
                    () -> ForbiddenFixture.activated(mc, origin) && Client.screen(mc) == null, 8, () -> {}));
        }
        if (ForbiddenFixture.gated(name, plan.scenario.equals("fapreview"))) {
            boolean preview = plan.scenario.equals("fapreview");
            steps.add(new Step(name + "-unavailable", () -> ForbiddenFixture.click(mc, origin),
                    () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu
                            && Client.block(id).isEnabled(mc.player.connection.enabledFeatures()) == preview, 12,
                    () -> {
                        server(p -> require(ForbiddenFixture.denied(p, Client.level(p), origin, Client.block(id), preview),
                                "Unexpectedly active desk " + id));
                        gated.add(name);
                    }));
            return;
        }
        if (ProductiveFixture.inactive(name, plan.minecraft)) {
            steps.add(new Step("inactive-" + name,
                    () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, ProductiveFixture.hit(origin)),
                    () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 12,
                    () -> {
                        server(p -> require(ProductiveFixture.noMenu(p, Client.level(p), origin, name),
                                "Unexpected publisher route " + id));
                        gated.add(name);
                    }));
            return;
        }
        if (XyFixture.experimental(name)) {
            steps.add(new Step("feature-gate-" + name, () -> XyFixture.use(mc, HostedInput.hit(mc, origin), true),
                    () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu, 12,
                    () -> {
                        server(p -> require(p.containerMenu == p.inventoryMenu, "Gated block opened " + id));
                        gated.add(name);
                    }));
            return;
        }
        if (name.equals("ori-modifier")) {
            steps.add(new Step(name + "-synced", () -> {}, () -> mc.level.getBlockState(origin).getBlock() == Client.block(id)
                    && mc.level.getBlockEntity(origin) != null, 5, () -> {}));
            steps.add(new Step(name + "-enter", () -> server(p -> OritechFixture.enter(p, origin)),
                    () -> mc.player.blockPosition().equals(origin), 7, () -> {}));
        }
        steps.add(new Step("open-" + name, () -> {
            if (OritechFixture.controlOnly(name)) {
                OritechFixture.openControl(mc, name, origin);
                return;
            }
            if (reactor) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, PowahFixture.reactorHit(origin));
                return;
            }
            var station = name.equals("bc-fancy_armor_stand") ? origin.above()
                    : id.equals(FurnitureFixture.MAILBOX.block) ? WorkshopFixture.mailbox(origin)
                    : name.startsWith("tl-") ? TransferLabelFixture.position(origin, name) : McJtyFixture.position(origin, name);
            var hit = extreme != null ? extreme.hit(origin)
                    : name.equals(CABLE) ? mc.level.clip(new ClipContext(mc.player.getEyePosition(),
                    Vec3.atCenterOf(origin).add(0, 0, 0.25), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player))
                    : MythMachine.INLET.equals(id) ? HostedInput.hit(mc, origin)
                    : name.startsWith("tl-") ? TransferLabelFixture.hit(origin, name)
                    : name.equals("bc-fancy_armor_stand") ? BiblioFixture.stand(mc, station)
                    : name.startsWith("pipe-") ? PipeFixture.hit(origin)
                    : name.startsWith("bbl-") || name.startsWith("drawer-") || name.startsWith("idnet-")
                            || name.startsWith("xy-") || name.startsWith("station-")
                            || name.startsWith("inherited-") ? HostedInput.hit(mc, origin)
                    : name.startsWith("rail-") ? RailFixture.hit(mc, origin, id)
                    : TransportFixture.matches(name) ? TransportFixture.hit(mc, origin, name)
                    : name.equals(DecorationFixture.LIMITED) ? DecorationFixture.top(origin)
                    : name.equals(KitchenFixture.FRUIT_BASKET.label) ? KitchenFixture.basketHit(mc, origin)
                    : name.startsWith("rs-") ? RefinedFixture.blockHit(name, origin)
                    : new BlockHitResult(new Vec3(station.getX() + 0.5, station.getY() + 0.5, station.getZ()),
                            Direction.NORTH, station, false);
            require(hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(station), "Missed " + name);
            if (name.startsWith("xy-")) XyFixture.use(mc, hit, false);
            else mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        }, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && mc.player.containerMenu != mc.player.inventoryMenu && view.getMenu() == mc.player.containerMenu,
                name.equals("fly-stock") ? 18 : 12, () -> {
                    if (crouch) mc.options.keyShift.setDown(false);
                    if (name.startsWith("fastbench-")) FastBenchFixture.assertNativeButton(containerScreen(), false);
                    if (TransportFixture.matches(name)) require(TransportFixture.selected(mc.level, origin,
                            mc.player.containerMenu, name), "Wrong transport upgrade " + name);
                    if (name.startsWith("tl-")) require(TransferLabelFixture.opened(mc.player.containerMenu,
                            Client.item(TransferLabelFixture.item(name))), "Wrong label on west face " + name);
                    if (name.equals(ClassicPipeFixture.REQUEST)) require(ClassicPipeFixture.listed(mc.player.containerMenu, 24),
                            "Request pipe did not discover all 24 ingots");
                    if (!name.startsWith("rs-type-")) capture(name, id);
                }));
        // The centered opening pointer lands on the gauge in the original
        // screen. Record the entire rim first, then its explicit hover state.
        if (name.startsWith("rs-type-")) steps.add(new Step(name + "-unhovered",
                () -> Client.hover(mc, containerScreen(), 10, 42), () -> true, 5, () -> capture(name, id)));
        if (plan.scenario.equals("extcraft")) {
            if (name.equals("ec-basic_table")) cucumberHints(id);
            var sample = ExtendedCraftingCase.find(name);
            if (sample != null) extendedRecipe(sample, id);
        }
        if (name.startsWith("fa-")) new ForbiddenControls().run(name, id);
        if (MythMachine.INLET.equals(id)) dragonsteel();
        if (plan.scenario.equals("adastra")) {
            for (var machine : AstraMachine.values()) {
                if (!machine.owner.equals(name)) continue;
                steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 1, 7, () -> {}));
                steps.add(new Step(machine.state, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(machine.input)),
                    () -> machine.ready(mc.player.containerMenu), 12, () -> capture(machine.state, id)));
                steps.add(new Step(machine.state + "-sync", () -> server(p ->
                    require(machine.supplied(p.containerMenu, p, plan.minecraft), "Missing supply " + machine.state)),
                    () -> pending.isDone(), 5, () -> {}));
                if (machine == AstraMachine.NASA) {
                    steps.add(new Step("ada-crafted", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(14)),
                        () -> AstraMachine.consumed(mc.player.containerMenu), 10, () -> capture("ada-crafted", id)));
                    steps.add(new Step("ada-crafted-sync", () -> server(p ->
                        require(AstraMachine.crafted(p.containerMenu, p), "Missing crafted rocket")),
                        () -> pending.isDone(), 5, () -> {}));
                }
            }
            for (var action : org.siu.fixture.AstraAction.values()) {
                if (!action.owner.equals(name)) continue;
                steps.add(new Step(action.name, () -> Client.click(containerScreen(), action.x, action.y),
                    () -> true, 10, () -> capture(action.name, id)));
                steps.add(new Step(action.name + "-verify", () -> server(p ->
                    require(action.changed(p.containerMenu), "Missing machine change " + action.name)),
                    () -> pending.isDone(), 4, () -> {}));
            }
            for (var drawer : AstraDrawer.values()) {
                if (!drawer.owner.equals(name)) continue;
                steps.add(new Step(drawer.gear, () -> Client.click(containerScreen(), drawer.gearX, -17),
                    () -> AstraDrawer.selected(containerScreen(), 0), 9, () -> capture(drawer.gear, id)));
                // Upstream positions the inventory-free sensor controls on top of one
                // another. Desktop-only tests exercise its expanded seven-button drawer.
                if (drawer == AstraDrawer.COAL) {
                    steps.add(new Step("ada-select-energy", () -> Client.click(containerScreen(), 152, 55),
                        () -> AstraDrawer.selected(containerScreen(), 1), 7, () -> {}));
                    for (boolean edit : List.of(true, false)) {
                        String state = edit ? drawer.face : drawer.reset;
                        steps.add(new Step(state, () -> Client.click(containerScreen(), edit ? 88 : 16, drawer.top + (edit ? 19 : 9)),
                            () -> drawer.energy(mc.player.containerMenu, edit), 10, () -> capture(state, id)));
                        steps.add(new Step(state + "-confirm", () -> server(p ->
                            require(drawer.energy(p.containerMenu, edit), "Wrong side configuration " + state)),
                            () -> pending.isDone(), 5, () -> {}));
                    }
                }
                // The publisher's first close dismisses the active drawer, keeping the menu open.
                steps.add(new Step(drawer.gear + "-close", () -> containerScreen().onClose(),
                    () -> !AstraDrawer.active(containerScreen()) && mc.player.containerMenu != mc.player.inventoryMenu,
                    6, () -> {}));
            }
        }
        if (name.equals(CataclysmFixture.ANVIL)) {
            for (var move : CataclysmFixture.Move.values()) {
                steps.add(new Step(move.label(), () -> Client.click(containerScreen(),
                        move.playerCell ? playerSource(move.index) : mc.player.containerMenu.getSlot(move.index)),
                        () -> move.done(mc.player, mc.player.containerMenu, mc.player.containerMenu.getCarried()),
                        7, () -> { if (move.capture()) capture(move.label(), id); }));
            }
            steps.add(new Step("fusion-balance", () -> server(p ->
                    require(CataclysmFixture.paid(p, p.containerMenu), "Wrong fusion payment or output")),
                    () -> pending.isDone(), 5, () -> {}));
        }
        if (name.equals(Workbenches.SAW)) sawmill(id);
        if (name.equals(Workbenches.MASON)) {
            steps.add(new Step("mason-select", () -> Client.click(containerScreen(), playerSource(Workbenches.SOURCE)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && Workbenches.variants(mc.player.containerMenu).size() > 54,
                    9, () -> capture("mason-variants", id)));
        }
        if (name.startsWith("host-")) {
            var fixture = HostFixture.route(name);
            if (fixture == HostFixture.INFUSER) hostRecipeBook(HostRecipeBook.INFUSER, id);
            if (name.equals("host-supp-cannon")) steps.add(new Step("cannon-power",
                    () -> Client.click(containerScreen(), 23, 37), () -> true, 7, () -> capture("cannon-power", id)));
            if (name.equals(HostFixture.CABINET)) cabinet(id);
            if (fixture == HostFixture.RICE) {
                hostRecipeBook(HostRecipeBook.POT, id);
                if (!CreativeInput.classic(plan.minecraft)) hostRecipeBook(HostRecipeBook.SOUP, id);
            }
            if (name.equals("host-solder")) solderingRecipe(id);
            if (fixture != null) workstationProduct(fixture, id);
        }
        if (name.equals("st-engineering_station")) {
            stellarTab("st-engine_upgrade", id, 1, "engine_upgrade");
            stellarTab("st-station_plan", id, 2, "space_station_planner");
            steps.add(new Step("st-selected", () -> Client.click(containerScreen(), -36, 15),
                    () -> StellarTablet.selected(containerScreen()), 9, () -> capture("st-selected", id)));
            stellarTab("st-rocket_return", id, 0, "rocket_station");
        }
        if (name.equals("st-laboratory")) {
            stellarTab("st-vaccine", id, 1, "laboratory_vaccine");
            stellarTab("st-research_return", id, 0, "laboratory_research");
        }
        if (name.equals("de-generator")) {
            steps.add(new Step("de-generator-charge",
                    () -> server(p -> require(DraconicFixture.halfCharge(Client.level(p), origin), "Generator rejected energy")),
                    () -> DraconicFixture.halfCharge(mc.level, origin), 10, () -> capture("de-generator-charged", id)));
        }
        if (name.startsWith("loot-")) {
            steps.add(new Step(name + "-settle", () -> {}, () -> true, 25, () -> {
                new LootrFixture().remember(mc.player.containerMenu);
                require(LootrFixture.marked(mc.level, origin, mc.player.getUUID()), "Missing client open marker " + name);
                server(p -> {
                    var level = Client.level(p);
                    require(LootrFixture.ownedBy(p, p.containerMenu, plan.minecraft)
                                    && LootrFixture.openers(level, origin) == 1,
                            "Wrong active Lootr inventory or physical opener count " + name);
                    if (name.equals(LootrFixture.TRAPPED))
                        require(LootrFixture.powered(level, origin, true), "Missing Lootr trapped chest signal");
                });
            }));
        }
        if (name.startsWith("cookbook-")) cookbookControls(name, id);
        if (name.startsWith("villager-")) villagerControls(name, id);
        if (name.startsWith("gadget-")) gadgetControls(name, id);
        if (name.equals(LaserFixture.NODE)) laserNode(id);
        if (name.equals(ClassicPipeFixture.PROVIDER)) classicProvider(id);
        if (name.startsWith("tl-") && TransferLabelFixture.edits(name)) transferLabelControls(name, id);
        if (plan.scenario.equals("pncwork")) pneumaticPages(name, id);
        if (name.equals(ArsenalFixture.STORAGE)) {
            for (int i = 0; i <= ArsenalFixture.PARTS.length; i++) {
                int index = i;
                int first = index == ArsenalFixture.PARTS.length ? 1 : 0;
                int count = first == 1 ? 8 : index + 1;
                steps.add(new Step("ht-store-" + index, () -> {
                    var owner = containerScreen();
                    var slot = first == 1 ? mc.player.containerMenu.getSlot(0) : playerSource(9 + index);
                    HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                            (int) screenField(owner, "topPos") + slot.y + 8);
                }, () -> ArsenalFixture.stored(mc.player.containerMenu, count, first), 8, () -> {}));
                if (index >= 8) {
                    String state = first == 1 ? "ht-compact" : "ht-expanded";
                    steps.add(new Step(state, () -> server(p -> require(ArsenalFixture.stored(p.containerMenu, count, first)
                            && p.getInventory().countItem(Client.item("hephaestus_tools:pick_head")) == first,
                            "Wrong native part count")), () -> true, 9, () -> capture(state, id)));
                }
            }
        }
        if (name.equals("fish-stand")) {
            var journal = new FishingTournament();
            for (var action : FishingTournament.Action.values()) {
                steps.add(new Step(action.frame, () -> journal.click(Client.screen(mc), plan.minecraft, action),
                        () -> journal.displayed(Client.screen(mc), mc.player, action), 9, () -> {
                    capture(action.frame, id);
                    server(player -> require(journal.confirmed(player, action), "Tournament action failed " + action));
                }));
            }
        }
        if (name.equals("fish-box")) {
            steps.add(new Step("fish-equipped", () -> {
                var owner = containerScreen();
                var slot = playerSource(9);
                HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                        (int) screenField(owner, "topPos") + slot.y + 8);
            }, () -> mc.player.containerMenu.getSlot(0).getItem().is(Client.item("starcatcher:starcatcher_rod")),
                    8, () -> capture("fish-equipped", id)));
        }
        if (name.equals("fish-bin")) {
            var sound = new java.util.concurrent.atomic.AtomicBoolean();
            steps.add(new Step("fish-sound", () -> {
                sound.set(SellingFixture.sound(mc.player.containerMenu));
                Client.click(containerScreen(), 146, 41);
            }, () -> SellingFixture.sound(mc.player.containerMenu) != sound.get(),
                    10, () -> capture("fish-sound", id)));
            steps.add(new Step("fish-take", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 2, 8, () -> {}));
            steps.add(new Step("fish-stock", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> mc.player.containerMenu.getSlot(0).getItem().getCount() == 2
                            && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> capture("fish-stock", id)));
            steps.add(new Step("fish-credit", () -> Client.click(containerScreen(), 100, 12),
                    () -> SellingFixture.halfPaid(mc.player.containerMenu), 10, () -> capture("fish-credit", id)));
            steps.add(new Step("fish-sale", () -> Client.click(containerScreen(), 100, 12),
                    () -> SellingFixture.sold(mc.player.containerMenu), 10, () -> capture("fish-sale", id)));
            var pearl = Client.item(SellingFixture.PEARL);
            steps.add(new Step("fish-denomination", () -> Client.click(containerScreen(), 131, 41),
                    () -> SellingFixture.emerald(mc.player.containerMenu), 8, () -> {}));
            steps.add(new Step("fish-block-credit", () -> Client.click(containerScreen(), 131, 41),
                    () -> SellingFixture.credit(mc.player.containerMenu, false), 8, () -> capture("fish-block-credit", id)));
            steps.add(new Step("fish-restock", () -> server(p -> {
                require(SellingFixture.credit(p.containerMenu, false), "Block credit changed");
                SellingFixture.restock(p, pearl);
            }), () -> pending.isDone() && mc.player.getInventory().countItem(pearl) == 16, 6, () -> {}));
            steps.add(new Step("fish-instant", () -> Client.click(containerScreen(), 63, 12),
                    () -> SellingFixture.credit(mc.player.containerMenu, true), 6, () -> {}));
            steps.add(new Step("fish-take-stack", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 16, 6, () -> {}));
            steps.add(new Step("fish-block-sale", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> SellingFixture.blockPaid(mc.player.containerMenu, true, false), 10, () -> capture("fish-block-sale", id)));
            steps.add(new Step("fish-manual", () -> Client.click(containerScreen(), 63, 12),
                    () -> SellingFixture.blockPaid(mc.player.containerMenu, false, false), 6, () -> {}));
            steps.add(new Step("fish-best", () -> Client.click(containerScreen(), 131, 41),
                    () -> SellingFixture.blockPaid(mc.player.containerMenu, false, true), 6, () -> {}));
            steps.add(new Step("fish-lift", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(1)),
                    () -> mc.player.containerMenu.getCarried().is(Items.EMERALD_BLOCK), 6, () -> {}));
            steps.add(new Step("fish-collect", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> SellingFixture.collected(mc.player, mc.player.containerMenu, pearl), 8, () -> {}));
            steps.add(new Step("fish-collected", () -> server(p ->
                    require(SellingFixture.collected(p, p.containerMenu, pearl), "Wrong Selling Bin payout")),
                    () -> pending.isDone(), 6, () -> {}));
        }
        if (name.equals("ht-classic")) {
            for (var choice : ArsenalFixture.CHOICES) {
                steps.add(new Step(choice.name(), () -> Client.click(containerScreen(), choice.x(), choice.y()),
                        () -> choice.selected(mc.player.containerMenu), 8, () -> capture(choice.name(), id)));
                steps.add(new Step(choice.name() + "-server", () -> server(p ->
                        require(choice.selected(p.containerMenu), "Wrong server selection " + choice.name())),
                        () -> pending.isDone(), 5, () -> {}));
            }
        }
        if (name.startsWith("shell-")) {
            boolean forge = name.equals("shell-forge");
            steps.add(new Step(name + "-sample", () -> Client.click(containerScreen(),
                    mc.player.containerMenu.getSlot(forge ? 1 : 2)),
                    () -> !mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
            steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(0).hasItem(),
                    8, () -> capture(name + "-loaded", id)));
            if (forge) {
                steps.add(new Step(name + "-create", () -> Client.click(containerScreen(), 88, 63),
                        () -> !mc.player.containerMenu.getSlot(0).hasItem(), 10, () -> capture(name + "-result", id)));
            } else {
                steps.add(new Step(name + "-process", () -> {}, () -> mc.player.containerMenu.getSlot(1).getItem()
                        .is(Client.item(ShellFixture.sample(true))), 7, () -> capture(name + "-result", id)));
            }
            steps.add(new Step(name + "-verify", () -> {
                int shown = forge ? 0 : mc.player.containerMenu.getSlot(1).getItem().getCount();
                server(p -> require(ShellFixture.conserved(p.containerMenu, p, forge, shown),
                        "Shell sample was not conserved, displayed yield " + shown));
            }, () -> true, 5, () -> {}));
        }
        if (name.equals("sushi-roller")) {
            for (int choice = 1; choice <= 6; choice++) {
                int index = choice % 6;
                String frame = name + "-food-" + index;
                steps.add(new Step(frame, () -> Client.click(containerScreen(), -11, 19 + 20 * index),
                        () -> RollerFixture.selected(mc.player.containerMenu, index), 7, () -> capture(frame, id)));
                steps.add(new Step(frame + "-server", () -> server(p -> require(
                        RollerFixture.selected(p.containerMenu, index), "Roller did not select " + index)),
                        () -> true, 5, () -> {}));
            }
        }
        if (plan.scenario.equals("security") || plan.scenario.equals("securitydevices") || plan.scenario.equals("agritech")
                || plan.scenario.equals("equipment") || plan.scenario.equals("coven"))
            machineControls(name, id);
        if (plan.scenario.equals("agritech")) agritechCycle(name, id);
        if (name.equals(OwnedDeviceFixture.STORAGE)) scannerCrossing(name, id);
        if (name.equals("cov-oven")) witcheryOven(id);
        if (plan.scenario.equals("equipment")) equipmentControls(name, id);
        if (plan.scenario.equals("bumblezone")) bumbleMachine(name, id);
        var cycle = AetherFixture.Cycle.find(plan.scenario, id);
        if (cycle != null) aetherCycle(name, id, cycle);
        if (name.equals("aetherii-arkenium_forge")) arkeniumForge(id);
        if (StorageOpeners.personal(name)) personalOpeners(name, true);
        if (plan.scenario.equals("forcecraft")) forceMachine(name, id);
        if (name.equals("fc-infuser") && plan.minecraft.startsWith("26.")) forceGuide(id);
        if (name.startsWith("mgu-")) {
            if (name.equals(GrindingFixture.SAW)) {
                steps.add(new Step("mgu-upgrade-pick", () -> Client.click(containerScreen(), playerSource(9)),
                        () -> mc.player.containerMenu.getCarried().is(Client.item(GrindingFixture.BLADE)), 5, () -> {}));
                steps.add(new Step("mgu-upgrade", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                        () -> mc.player.containerMenu.getCarried().isEmpty()
                                && GrindingFixture.upgraded(mc.player.containerMenu, Client.item(GrindingFixture.BLADE)),
                        6, () -> server(p -> require(GrindingFixture.upgraded(p.containerMenu, Client.item(GrindingFixture.BLADE))
                                && p.containerMenu.getCarried().isEmpty() && p.getInventory().getItem(9).isEmpty(),
                                "Mob Masher upgrade did not transfer"))));
            }
            for (var control : GrindingFixture.controls(name)) {
                steps.add(new Step(name + "-" + control.name(), () -> Client.click(containerScreen(), control.x(), control.y()),
                        () -> control.changed(mc.player.containerMenu), 6, () -> server(p ->
                        require(control.changed(p.containerMenu), "Unsynced machine setting " + control.property()))));
            }
            steps.add(new Step(name + "-active", () -> {}, () -> true, 5, () -> capture(name + "-active", id)));
        }
        if (name.equals(ModularBeeFixture.FILTER)) {
            steps.add(new Step("mb-enable", () -> Client.click(containerScreen(), 137, 29),
                    () -> ModularBeeFixture.mode(mc.player.containerMenu, true, true), 6, () -> {}));
            steps.add(new Step("mb-mode", () -> Client.click(containerScreen(), 137, 57),
                    () -> ModularBeeFixture.mode(mc.player.containerMenu, true, false), 6, () -> {}));
            steps.add(new Step("mb-pick", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 3, 5, () -> {}));
            steps.add(new Step("mb-sample", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> ModularBeeFixture.sampled(mc.player.containerMenu)
                            && mc.player.containerMenu.getCarried().getCount() == 3, 6, () -> server(p ->
                            require(ModularBeeFixture.sampled(p.containerMenu)
                                    && p.containerMenu.getCarried().getCount() == 3, "ME filter consumed its sample"))));
            steps.add(new Step("mb-return", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> capture("mb-sample", id)));
            steps.add(new Step("mb-clear", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> !mc.player.containerMenu.getSlot(0).hasItem(), 6,
                    () -> server(p -> require(ModularBeeFixture.conserved(p, p.containerMenu,
                            p.containerMenu.getCarried()), "ME sample or mode changed after clearing"))));
        }
        if (name.equals(ProductiveFixture.EXPANSION)) {
            String simulator = ProductiveFixture.simulator(plan.minecraft);
            steps.add(new Step("pb-pick", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(simulator)), 5, () -> {}));
            steps.add(new Step("pb-install", () -> Client.click(containerScreen(),
                            ProductiveFixture.upgrade(mc.player.containerMenu)),
                    () -> ProductiveFixture.installed(mc.player.containerMenu, Client.item(simulator))
                            && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> capture("pb-simulated", id)));
            steps.add(new Step("pb-check", () -> server(p -> require(
                    ProductiveFixture.installed(p.containerMenu, Client.item(simulator)) && p.getInventory().getItem(9).isEmpty()
                            && p.containerMenu.getCarried().isEmpty(), "Simulator upgrade diverged")), () -> true, 5, () -> {}));
        }
        if (name.equals(ProductiveFixture.FOUNDRY)) {
            steps.add(new Step("pm-fill", () -> server(p -> ProductiveFixture.fill(Client.level(p), origin, plan.minecraft)),
                    () -> ProductiveFixture.fluids(mc.level, origin, false), 8, () -> capture("pm-tanks", id)));
            steps.add(new Step("pm-priority", () -> Client.click(containerScreen(), 29, 30),
                    () -> ProductiveFixture.fluids(mc.level, origin, true), 8, () -> capture("pm-priority", id)));
            steps.add(new Step("pm-check", () -> server(p -> require(
                    ProductiveFixture.fluids(Client.level(p), origin, true), "Foundry fluids diverged")), () -> true, 5, () -> {}));
        }
        if (name.startsWith("silent-")) {
            for (var work : SilentWork.values()) if (work.label.equals(name)) silentWork(work, id);
        }
        if (SilentFixture.MACHINES.contains(name)) {
            for (boolean enabled : new boolean[]{false, true}) {
                String action = name + (enabled ? "-restore" : "-off");
                steps.add(new Step(action, () -> Client.click(containerScreen(), SilentFixture.buttonX(name), 71),
                        () -> SilentFixture.working(mc.player.containerMenu) == enabled, 7, () -> {
                            if (!enabled) capture(action, id);
                        }));
                steps.add(new Step(action + "-server", () -> server(p -> require(
                        SilentFixture.working(p.containerMenu) == enabled, "Silent Gear work mode diverged")),
                        () -> true, 6, () -> {}));
            }
        }
        if (name.equals(PneumaticFixture.STATION)) pneumaticControls(name, id);
        if (name.equals(PneumaticFixture.CHEST)) {
            steps.add(new Step(name + "-seed", () -> server(p -> PneumaticFixture.loadChest(p.containerMenu)),
                    () -> PneumaticFixture.loadedChest(mc.player.containerMenu), 6, () -> {}));
            steps.add(new Step(name + "-item", () -> Client.hover(mc, containerScreen(), 16, 26),
                    () -> true, 8, () -> capture(name + "-item", id)));
            steps.add(new Step(name + "-leave", () -> Client.hover(mc, containerScreen(), 34, 26),
                    () -> true, 8, () -> capture(name + "-leave", id)));
        }
        if (PneumaticTools.charging(name)) {
            steps.add(new Step(name + "-editor", () -> Client.click(containerScreen(), 99, 31),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> editor
                            && editor.getMenu() == mc.player.containerMenu && editor.getMenu().slots.size() == 45,
                    12, () -> capture(name + "-editor", id)));
            steps.add(new Step(name + "-back", () -> Client.click(containerScreen(), 16, 13),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> station
                            && station.getMenu() == mc.player.containerMenu && station.getMenu().slots.size() == 46,
                    12, () -> {
                capture(name + "-back", id);
                server(p -> require(p.containerMenu.getSlot(0).getItem().is(Client.item(PneumaticTools.item(name))),
                        "Charging station lost its installed stack " + name));
            }));
        }
        if (name.equals(LogisticsFixture.NODE)) logisticsNode(name, id);
        if (name.equals(ClassicPipeFixture.REQUEST)) classicRequest(id);
        if (name.startsWith("dire-")) direControls(name, id);
        if (name.startsWith("quarry-")) quarryControls(name, id);
        if (name.startsWith("mystical-")) mysticalControls(name, id);
        if (name.startsWith("farm-")) farmControls(name, id);
        if (name.equals(KitchenFixture.BOARD)) cuttingBoardControls(name, id);
        if (name.startsWith("kitchen-")) kitchenControls(name, id);
        if (name.startsWith("neural-")) neuralControls(name, id);
        if (name.startsWith("inherited-")) inheritedActions(InheritedMenus.forLabel(name));
        if (name.startsWith("station-")) stationControls(name, id);
        if (name.startsWith("appliance-")) appliance(ApplianceFixture.find(id));
        if (name.startsWith("occult-")) occultism(OccultismFixture.find(id));
        if (name.equals("jewelry-station")) jewelcrafting(id);
        if (name.startsWith("spells-")) spellcraft(name, id);
        if (name.equals("magica-table")) {
            steps.add(new Step("magica-focus", () -> Client.click(containerScreen(), 90, 99),
                    () -> true, 5, () -> {}));
            steps.add(new Step("magica-type", () -> CreativeInput.type(containerScreen(), "Arcana",
                    plan.minecraft.equals("1.20.1")), () -> true, 8, () -> capture("magica-name", id)));
        }
        if (name.startsWith("astral-")) astralAltar(name, id);
        if (name.equals("aura-crate")) auraStock(id);
        if (name.equals("ars-lectern")) arsTerminal(id);
        if (id.equals(ArsFixture.JAR)) {
            var fixture = ArsFixture.jar(name);
            steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 3, 5, () -> {}));
            steps.add(new Step(name + "-insert", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(36)),
                    () -> fixture.stocked(mc.player.containerMenu), 8, () -> capture(name + "-loaded", id)));
            steps.add(new Step(name + "-owner", () -> server(p -> require(fixture.stocked(p.containerMenu)
                    && p.getInventory().getItem(9).isEmpty(), "Missing contained spirit inventory")),
                    () -> true, 5, () -> {}));
        }
        if (name.equals("ars-nexus")) {
            steps.add(new Step("ars-bound", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(ArsFixture.SCROLL)), 5, () -> {}));
            steps.add(new Step("ars-install", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(0).hasItem(),
                    8, () -> capture("ars-installed", id)));
            steps.add(new Step("ars-owner", () -> server(p -> require(ArsFixture.nexusLoaded(p, p.containerMenu,
                    Client.item(ArsFixture.SCROLL)), "Missing bound Warp Nexus scroll")), () -> true, 5, () -> {}));
        }
        if (name.startsWith("apoth-")) apotheosis(name, id);
        if (name.startsWith("drawer-")) drawerActions(name, id);
        if (name.equals("xy-fabricator")) {
            for (int mode : new int[]{1, 2, 0}) {
                String shot = "xy-mode-" + mode;
                steps.add(new Step(shot, () -> Client.click(containerScreen(), XyFixture.modeX(plan.minecraft),
                        XyFixture.modeY(plan.minecraft, mode)), () -> XyFixture.mode(mc.player.containerMenu) == mode,
                        6, () -> capture(shot, id)));
                steps.add(new Step(shot + "-server", () -> server(p -> require(XyFixture.mode(p.containerMenu) == mode,
                        "Fabricator server mode did not change")), () -> true, 4, () -> {}));
            }
            steps.add(new Step("xy-take", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 4, 4, () -> {}));
            // XyCraft resolves the pressed ghost from the most recent render's hovered slot.
            steps.add(new Step("xy-hover", () -> {
                var slot = XyFixture.recipe(mc.player.containerMenu);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> true, 5, () -> {}));
            steps.add(new Step("xy-template", () -> Client.click(containerScreen(), XyFixture.recipe(mc.player.containerMenu)),
                    () -> XyFixture.copied(mc.player.containerMenu) && mc.player.containerMenu.getCarried().getCount() == 4,
                    6, () -> {}));
            steps.add(new Step("xy-return", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(9).getItem().getCount() == 4,
                    6, () -> capture("xy-pattern", id)));
            steps.add(new Step("xy-server", () -> server(p -> require(XyFixture.copied(p.containerMenu)
                    && p.getInventory().getItem(9).getCount() == 4 && p.containerMenu.getCarried().isEmpty(),
                    "Fabricator pattern consumed items")), () -> true, 4, () -> {}));
        }
        if (name.equals("torch-lantern")) {
            boolean[] previous = new boolean[1];
            for (String step : List.of("torch-changed", "torch-restored")) {
                steps.add(new Step(step, () -> {
                    previous[0] = LanternFixture.lineOfSight(mc.player.containerMenu);
                    Client.click(containerScreen(), 88, 65);
                }, () -> previous[0] != LanternFixture.lineOfSight(mc.player.containerMenu), 6, () -> capture(step, id)));
                steps.add(new Step(step + "-server", () -> server(p -> require(
                        previous[0] != LanternFixture.lineOfSight(p.containerMenu), "Server lantern unchanged")),
                        () -> true, 4, () -> {}));
            }
        }
        if (name.equals("pipe-universal")) {
            for (int tab : new int[]{1, 0}) {
                steps.add(new Step("pipe-tab-" + tab, () -> Client.click(containerScreen(), -10, 16 + tab * 25),
                        () -> PipeFixture.tab(containerScreen()) == tab,
                        5, () -> capture("pipe-tab-" + tab, id)));
            }
            pipePage(id, "pipe-filter", "addFilterButton", "FilterScreen");
            pipePage(id, "pipe-return", "cancelButton", "ExtractScreen");
            pipePage(id, "pipe-edit", "addFilterButton", "FilterScreen");
            steps.add(new Step("pipe-type", () -> {
                var item = PipeFixture.itemField(containerScreen());
                Client.clickAbsolute(containerScreen(), item.getX() + 6, item.getY() + 6);
                CreativeInput.type(containerScreen(), PipeFixture.ITEM, PipeFixture.classic(plan.minecraft));
            }, () -> PipeFixture.ITEM.equals(PipeFixture.itemField(containerScreen()).getValue()), 6, () -> capture("pipe-typed", id)));
            pipePage(id, "pipe-saved", "submitButton", "ExtractScreen");
            steps.add(new Step("pipe-server", () -> server(p -> require(PipeFixture.saved(p.containerMenu, PipeFixture.ITEM),
                    "Incorrect server-side filter")), () -> true, 5, () -> {}));
            steps.add(new Step("pipe-quick-stock", () -> server(p ->
                    PipeFixture.quickStock(p, p.containerMenu, Client.item(PipeFixture.TOOL))),
                    () -> mc.player.getInventory().getItem(9).getCount() == 3, 5, () -> {}));
            steps.add(new Step("pipe-quick-hover", () -> {
                var screen = containerScreen();
                var slot = playerSource(9);
                pointer(mc, screen, (int) screenField(screen, "leftPos") + slot.x + 8,
                        (int) screenField(screen, "topPos") + slot.y + 8);
            }, () -> true, 5, () -> {}));
            steps.add(new Step("pipe-quick-copy", () -> {
                var screen = containerScreen();
                var slot = playerSource(9);
                HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                        (int) screenField(screen, "topPos") + slot.y + 8);
            }, () -> true, 12, () -> capture("pipe-quick", id)));
            steps.add(new Step("pipe-quick-check", () -> server(p -> require(PipeFixture.quickSaved(p, p.containerMenu),
                    "Wrong quick-filter stack or server state")), () -> PipeFixture.quickSaved(mc.player, mc.player.containerMenu),
                    5, () -> {}));
            pipeControls(id);
        }
        if (name.equals(IndustrialFixture.CHAMBER)) chamber(name, id);
        for (var control : IndustrialFixture.controls(name)) {
            var action = name + "-" + control.setting();
            steps.add(new Step(action, () -> Client.click(containerScreen(), control.x(), control.y()),
                    () -> true, 9, () -> capture(action, id)));
            steps.add(new Step(action + "-server", () -> server(p -> require(
                    control.applied(Client.level(p), origin, p.containerMenu, name, plan.minecraft),
                    "Wrong setting after " + action)), () -> true, 3, () -> {}));
        }
        if (TransportFixture.filter(name)) transportFilter(name, id);
        if (IndustrialFixture.help(name, plan.minecraft))
            steps.add(new Step(name + "-help", () -> Client.hover(mc, containerScreen(), 165, 11),
                    () -> true, 8, () -> capture(name + "-help", id)));
        if (name.equals("workshop-workbench")) workshopTable();
        if (name.equals("workshop-post_box")) workshopPost();
        if (name.startsWith("starlight-")) {
            var fixture = StarlightFixture.find(id);
            for (boolean held : new boolean[]{true, false}) {
                String action = name + (held ? "-pickup" : "-return");
                steps.add(new Step(action, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(fixture.cell)),
                    () -> mc.player.containerMenu.getCarried().getCount() == (held ? 7 : 0), 7, () -> {}));
                steps.add(new Step(action + "-server", () -> server(p -> {
                    fixture.check(p.containerMenu, p.containerMenu.getCarried(), held);
                    if (fixture == StarlightFixture.CRATE)
                        require(StorageOpeners.count(Client.level(p), origin) == 1, "Crate closed while in use");
                }), () -> true, 4, () -> {}));
            }
        }
        if (id.equals("transmog:transmogrification_table")) transmogTable(id);
        if (id.equals("ae2:sky_stone_chest")) {
            skyOpeners(true);
            chestInteraction(id);
        }
        if (name.startsWith("furniture-")) {
            var fixture = FurnitureFixture.forLabel(name);
            for (boolean held : new boolean[]{true, false}) {
                String action = name + (held ? "-pickup" : "-return");
                steps.add(new Step(action, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                        () -> mc.player.containerMenu.getCarried().getCount() == (held ? fixture.count() : 0), 7, () -> {}));
                steps.add(new Step(action + "-server", () -> server(p -> {
                    fixture.assertServer(p.containerMenu, p.containerMenu.getCarried(), held);
                    if (fixture.refurbished()) require(ApplianceFixture.openers(Client.level(p),
                            fixture == FurnitureFixture.MAILBOX ? WorkshopFixture.mailbox(origin) : origin) == 1, action);
                }), () -> true, 4, () -> {}));
            }
            if (fixture == FurnitureFixture.MAILBOX) {
                steps.add(new Step("workshop-pick-parcel", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> fixture.matches(mc.player.containerMenu.getCarried()), 7, () -> {}));
                steps.add(new Step("workshop-hold-parcel", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(36)),
                    () -> fixture.matches(mc.player.getMainHandItem()) && mc.player.containerMenu.getCarried().isEmpty(), 7, () -> {}));
            }
            if (id.startsWith("storagedelight:")) storageDelight(name, true);
        }
        if (name.equals("stash-chest")) new MobileReference().stashChest(id);
        if (id.equals("extendedae:vacuum_interface")) vacuumArea(id);
        if (id.equals("advanced_ae:reaction_chamber")) reactionChamber(id);
        if (id.equals("expandedae:giga_pattern_provider")) {
            for (var turn : GigaProviderFixture.TURNS) {
                steps.add(new Step(turn.label(), () -> turn.press(containerScreen(),
                        (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                        () -> turn.ready(containerScreen(), mc.player.containerMenu), 10, () -> capture(turn.label(), id)));
                steps.add(new Step(turn.label() + "-server", () -> server(p -> require(
                        turn.page(p.containerMenu), "Wrong Giga Pattern Provider page after " + turn.label())),
                        () -> true, 3, () -> {}));
            }
        }
        if (id.equals("sophisticatedstorage:tank")) tankInteraction("tank", id);
        if (name.equals("table-workbench")) {
            steps.add(new Step("table-seed", () -> server(p -> CraftingTweakFixture.seed(p.containerMenu)),
                    () -> mc.player.containerMenu.getSlot(1).getItem().getCount() == 7, 8, () -> capture("table-seed", id)));
            for (var action : CraftingTweakFixture.values()) {
                steps.add(new Step(action.label, () -> {
                    var first = mc.player.containerMenu.getSlot(1);
                    Client.click(containerScreen(), first.x - 11, first.y + action.row * 18 + 8);
                }, () -> action.matches(mc.player.containerMenu, mc.player), 8, () -> capture(action.label, id)));
                steps.add(new Step(action.label + "-server", () -> server(p -> require(
                        action.matches(p.containerMenu, p), "Wrong server grid after " + action.label)), () -> true, 3, () -> {}));
            }
        }
        if (id.equals("sophisticatedstorage:decoration_table")) decorationTable(id);
        if (name.equals(DecorationFixture.PLACED) || name.equals(DecorationFixture.LIMITED))
            new MobileReference().placedBarrel(name, id, name.equals(DecorationFixture.LIMITED));
        if (id.equals("sophisticatedstorage:netherite_tank")) new MobileReference().pump(id);
        if (name.equals(EnderIoFixture.SMELTER)) {
            boolean forge = plan.minecraft.equals("1.20.1");
            if (!forge) for (var setting : EnderIoFixture.settings()) {
                steps.add(new Step(setting.name, () -> {
                    var view = containerScreen();
                    if (plan.minecraft.equals("26.1.2")) {
                        setting.start(view.getMenu());
                        Client.click(view, EnderIoFixture.BUTTON_X, setting.y);
                        closeEnderPicker(view);
                    } else setting.wheel(view);
                },
                        () -> setting.changed(mc.player.containerMenu), 10, () -> capture(setting.name, id)));
                steps.add(new Step(setting.name + "-authority", () -> server(p ->
                        require(setting.stored(p.containerMenu), "Server mismatch for " + setting.name)),
                        () -> true, 3, () -> {}));
            }
            if (!forge) {
                var mode = EnderIoFixture.settings().get(0);
                var parent = new AbstractContainerScreen<?>[1];
                steps.add(new Step("eio-picker", () -> {
                    parent[0] = containerScreen();
                    Client.click(parent[0], EnderIoFixture.BUTTON_X, mode.y);
                }, () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("SelectionScreen"),
                        6, () -> {
                    var menu = parent[0].getMenu();
                    frames.put("eio-picker", new Frame(id, Client.screen(mc).getClass().getName(),
                            BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                            mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                    saveFrame("eio-picker");
                }));
                steps.add(new Step("eio-pick", () -> mode.pick(parent[0],
                        (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)),
                        () -> mode.changed(parent[0].getMenu()), 8, () -> Client.clickAbsolute(Client.screen(mc), 2, 2)));
                steps.add(new Step("eio-picked-server", () -> server(p ->
                        require(mode.stored(p.containerMenu), "Chooser did not set the server smelter")),
                        () -> Client.screen(mc) == parent[0], 4, () -> {}));
            }
            for (var label : List.of(EnderIoFixture.PANEL, EnderIoFixture.PANEL + "-closed")) {
                steps.add(new Step(label, () -> Client.click(containerScreen(), EnderIoFixture.BUTTON_X, forge ? 32 : EnderIoFixture.IO_Y),
                        () -> true, 10, () -> capture(label, id)));
            }
        }
        if (name.equals("energy-powered_furnace")) energyFurnace(id);
        if (name.startsWith("energy-")) {
            for (var target : EnergizedFixture.Reservoir.values())
                if (target.active(name, plan.minecraft)) energyTank(id, target);
        }
        if (name.startsWith("energy-") && name.endsWith("auto_crafter")) energyPattern(name, id);
        if (name.startsWith("energy-")) for (var control : EnergizedFixture.controls(name, plan.minecraft)) {
            steps.add(new Step(control.label, () -> {
                control.start(mc.player.containerMenu);
                Client.click(containerScreen(), control.x, control.y);
            }, () -> control.changed(mc.player.containerMenu), 10, () -> capture(control.label, id)));
            steps.add(new Step(control.label + "-authority", () -> server(p ->
                    require(control.matches(p.containerMenu), "Server mismatch for " + control.label)),
                    () -> true, 3, () -> {}));
        }
        if (Boolean.TRUE.equals(plan.energizedJei) && name.endsWith("auto_crafter")) energyTransfer(name, id);
        if (name.equals("ae2-radio")) radio(id);
        if (plan.scenario.equals("aeaddons") || plan.scenario.equals("aefabric") || plan.scenario.equals("aeemc")) {
            if (AeConnectorFixture.OWNER.equals(name)) connector(id);
            var panel = AePanelFixture.forMenu(name);
            if (panel != null) poweredPanel(panel, id);
        }
        if (id.equals(AeRequesterFixture.BLOCK)) requester();
        if (name.equals("ae2-arcane_assembler")) {
            for (boolean available : List.of(false, true)) {
                String label = available ? "ae2-arcane-available" : "ae2-arcane-primal";
                steps.add(new Step(label, () -> Client.hover(mc, containerScreen(), available ? 134 : 12,
                        available ? 41 : 31), () -> true, 8, () -> capture(label, id)));
            }
        }
        if (id.equals(AeFluxFixture.PROVIDER)) fluxUpgrade(id);
        if (id.equals(AeFluxFixture.ACCESSOR)) fluxSettings(id);
        for (var control : org.siu.fixture.FramingFixture.actions(name)) {
            steps.add(new Step(control.name(), () -> Client.click(containerScreen(), control.x(), control.y()),
                    () -> name.equals("tf-uncraft") || control.applied(mc.player.containerMenu), 8, () -> {
                        if (!name.equals("tf-uncraft")) capture(control.name(), id);
                    }));
            steps.add(new Step(control.name() + "-authority", () -> server(p -> require(
                    control.applied(p.containerMenu) && p.containerMenu.getCarried().isEmpty(),
                    "Unconfirmed " + control.name())), () -> true, 5, () -> {}));
        }
        if (name.equals("tf-uncraft")) uncraft(id);
        if (plan.scenario.equals("railvoid")) voidStorage(name, id);
        DungeonStorage dungeon = DungeonStorage.of(id);
        if (dungeon != null) {
            steps.add(new Step(name + "-pickup", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(dungeon.size - 1)),
                    () -> mc.player.containerMenu.getCarried().getCount() == 5
                            && !mc.player.containerMenu.getSlot(dungeon.size - 1).hasItem(), 6, () -> {}));
            steps.add(new Step(name + "-move", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && mc.player.containerMenu.getSlot(0).getItem().is(Items.DIAMOND)
                            && mc.player.containerMenu.getSlot(0).getItem().getCount() == 5, 18, () -> {}));
            dungeonOpeners(name, dungeon, true);
        }
        if (PipeFixture.EXTRACTOR.equals(name) || PipeFixture.FLUID.equals(name)) {
            boolean fluid = PipeFixture.FLUID.equals(name);
            String io = fluid ? "pipe-md-fluid" : "pipe-md";
            int amount = fluid ? 1 : 13;
            steps.add(new Step(io + "-upgrade", () -> {
                var owner = containerScreen();
                var slot = playerSource(9);
                HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                        (int) screenField(owner, "topPos") + slot.y + 8);
            }, () -> PipeFixture.upgraded(mc.player.containerMenu), 8, () -> {}));
            if (!fluid) {
                var route = PipeFixture.FlowButton.ROUTE;
                Object[] before = new Object[1];
                steps.add(new Step(io + "-locked", () -> {
                    require(!PipeFixture.advanced(mc.player.containerMenu), "Routing already enabled");
                    before[0] = route.value(mc.player.containerMenu);
                    Client.click(containerScreen(), route.x, route.y);
                }, () -> true, 6, () -> {}));
                steps.add(new Step(io + "-advanced", () -> {
                    var owner = containerScreen();
                    var slot = playerSource(11);
                    HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                            (int) screenField(owner, "topPos") + slot.y + 8);
                }, () -> PipeFixture.advanced(mc.player.containerMenu), 7, () ->
                        require(route.value(mc.player.containerMenu).equals(before[0]), "Locked routing changed")));
                steps.add(new Step(io + "-unlocked", () -> server(p -> require(
                        PipeFixture.advanced(p.containerMenu) && route.value(p.containerMenu).equals(before[0]),
                        "Server accepted a disabled control")), () -> true, 5, () -> {}));
            }
            for (var button : PipeFixture.FlowButton.values()) {
                if ((button == PipeFixture.FlowButton.FLUID_MATCH) != fluid) continue;
                Object[] before = new Object[1];
                steps.add(new Step(button.label(), () -> {
                    before[0] = button.value(mc.player.containerMenu);
                    Client.click(containerScreen(), button.x, button.y);
                }, () -> button.changed(mc.player.containerMenu, before[0]), 6, () -> {}));
                steps.add(new Step(button.label() + "-server", () -> {
                    var current = button.value(mc.player.containerMenu);
                    server(p -> require(current.equals(button.value(p.containerMenu)),
                            "Wrong server attachment setting " + button));
                }, () -> true, 4, () -> {}));
            }
            steps.add(new Step(io + "-carry", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().getCount() == amount, 5, () -> {}));
            Runnable sample = () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(40));
            steps.add(new Step(io + "-copy", sample,
                    () -> mc.player.containerMenu.getCarried().getCount() == amount
                            && PipeFixture.sampled(mc.player.containerMenu, fluid, true), 6, () -> {}));
            steps.add(new Step(io + "-sample", () -> Client.click(containerScreen(), playerSource(10)),
                    () -> mc.player.containerMenu.getCarried().isEmpty(), 6, () -> capture(io + "-sample", id)));
            flowTab(io, id, true);
            steps.add(new Step(io + "-signal", () -> Client.click(containerScreen(), 252, 34),
                    () -> PipeFixture.high(mc.player.containerMenu), 8, () -> capture(flowFrame(io, io + "-signal"), id)));
            flowTab(io, id, false);
            if (fluid && plan.minecraft.startsWith("26.")) {
                var owner = new AbstractContainerScreen<?>[1];
                steps.add(new Step(io + "-upgrades", () -> {
                    owner[0] = containerScreen();
                    Client.click(owner[0], -10, 90);
                }, () -> JeiLookup.selected(Client.screen(mc), PipeFixture.UPGRADES), 9,
                        () -> captureNativeMenu(flowFrame(io, io + "-upgrades"), id)));
                steps.add(new Step(io + "-return", () -> Client.screen(mc).onClose(),
                        () -> Client.screen(mc) == owner[0] && mc.player.containerMenu == owner[0].getMenu(),
                        8, () -> {}));
            }
            steps.add(new Step(io + "-authority", () -> server(p -> require(
                    PipeFixture.extracted(p, p.containerMenu, fluid, true), "Lost IO state or sample")),
                    () -> PipeFixture.extracted(mc.player, mc.player.containerMenu, fluid, true), 5, () -> {}));
            steps.add(new Step(io + "-clear", sample,
                    () -> PipeFixture.extracted(mc.player, mc.player.containerMenu, fluid, false), 6, () -> {}));
            steps.add(new Step(io + "-restore", () -> server(p -> require(
                    PipeFixture.extracted(p, p.containerMenu, fluid, false), "Did not clear sample or preserve stock")),
                    () -> true, 5, () -> {}));
            if (!fluid && !plan.minecraft.equals("1.20.1")) {
                steps.add(new Step("pipe-md-jei-applied", () -> nativePipeSample(52, 28),
                        () -> mc.player.containerMenu.getSlot(40).getItem().is(Items.CRAFTING_TABLE), 6,
                        () -> capture(flowFrame(io, "pipe-md-jei-applied"), id)));
                steps.add(new Step("pipe-md-jei-server", () -> server(p -> require(
                        p.containerMenu.getSlot(40).getItem().is(Items.CRAFTING_TABLE)
                                && p.getInventory().countItem(Items.CRAFTING_TABLE) == 0
                                && p.getInventory().countItem(Items.DIAMOND) == 13,
                        "Wrong JEI sample or physical stack")), () -> true, 5, () -> {}));
            } else {
                // Modern Dynamics 0.9.6 checks the cursor instead of the Shift-clicked slot.
                boolean legacyBucket = fluid && plan.minecraft.equals("1.21.1");
                steps.add(new Step(io + (legacyBucket ? "-hotbar" : "-refill"), () -> {
                    var owner = containerScreen();
                    var slot = playerSource(10);
                    HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                            (int) screenField(owner, "topPos") + slot.y + 8);
                }, () -> legacyBucket ? originalBucket(mc.player)
                        : PipeFixture.extracted(mc.player, mc.player.containerMenu, fluid, true),
                        8, () -> capture(flowFrame(io, io + (legacyBucket ? "-hotbar" : "-refilled")), id)));
                if (legacyBucket) {
                    steps.add(new Step(io + "-hotbar-server", () -> server(p -> require(originalBucket(p),
                            "Expected the intact bucket in hotbar 0 and an empty native well")), () -> true, 5, () -> {}));
                    steps.add(new Step(io + "-recover-bucket", () -> Client.click(containerScreen(), playerSource(0)),
                            () -> mc.player.containerMenu.getCarried().is(Items.WATER_BUCKET), 6, () -> {}));
                    steps.add(new Step(io + "-recover-click", sample, () -> PipeFixture.sampled(mc.player.containerMenu, true, true)
                            && mc.player.containerMenu.getCarried().is(Items.WATER_BUCKET), 6, () -> {}));
                    steps.add(new Step(io + "-recover-return", () -> Client.click(containerScreen(), playerSource(10)),
                            () -> PipeFixture.extracted(mc.player, mc.player.containerMenu, true, true),
                            8, () -> capture(io + "-refilled", id)));
                }
            }
        }
        if (RfTool.hasCardEditor(name)) {
            var edit = new RfTool.ShapeEdit();
            steps.add(new Step(name + "-pickup", () -> Client.click(containerScreen(), name.equals("rf-builder") ? 18 : 173, name.equals("rf-builder") ? 78 : 150),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(RfTool.SHAPE.item)), 6, () -> {}));
            steps.add(new Step(name + "-loaded", () -> Client.click(containerScreen(), RfTool.cardSlot(mc.player.containerMenu, name)),
                    () -> RfTool.cardSlot(mc.player.containerMenu, name).getItem().is(Client.item(RfTool.SHAPE.item)) && mc.player.containerMenu.getCarried().isEmpty(),
                    10, () -> capture(name + "-loaded", id)));
            steps.add(new Step(name + "-installed", () -> server(p -> require(
                    RfTool.cardSlot(p.containerMenu, name).getItem().is(Client.item(RfTool.SHAPE.item)) && p.getInventory().countItem(Client.item(RfTool.SHAPE.item)) == 0
                            && p.containerMenu.getCarried().isEmpty(), "Shape Card installation")), () -> true, 5, () -> {}));
            // The publisher closes only the server menu and opens a standalone
            // dialog. The client can still hold its previous container reference.
            java.util.function.Consumer<String> dialog = frame -> {
                frames.put(frame, new Frame(id, Client.screen(mc).getClass().getName(), "", 0,
                        mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame(frame);
            };
            steps.add(new Step(name + "-edit", () -> Client.click(containerScreen(), 89, name.equals("rf-builder") ? 18 : 14),
                    () -> RfTool.SHAPE.shown(Client.screen(mc)), 9, () -> dialog.accept(name + "-edit")));
            steps.add(new Step(name + "-toggle", () -> edit.toggle(Client.screen(mc),
                    (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)), () -> edit.changed(Client.screen(mc)),
                    8, () -> dialog.accept(name + "-toggle")));
            steps.add(new Step(name + "-return", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> && mc.player.containerMenu != mc.player.inventoryMenu
                            && edit.saved(RfTool.cardSlot(mc.player.containerMenu, name).getItem(), Client.item(RfTool.SHAPE.item)),
                    9, () -> capture(name + "-return", id)));
            steps.add(new Step(name + "-saved", () -> server(p -> require(p.containerMenu != p.inventoryMenu
                    && edit.saved(RfTool.cardSlot(p.containerMenu, name).getItem(), Client.item(RfTool.SHAPE.item)) && p.getInventory().countItem(Client.item(RfTool.SHAPE.item)) == 0
                    && p.containerMenu.getCarried().isEmpty(), "Shape Card persistence")), () -> true, 5, () -> {}));
        }
        if (name.equals("rf-machine_infuser")) {
            java.util.function.Supplier<net.minecraft.world.item.Item> shard = () -> Client.item(McJtyFixture.SHARD);
            steps.add(new Step("rf-infuser-pickup", () -> Client.click(containerScreen(), 18, 78),
                    () -> mc.player.containerMenu.getCarried().getCount() == 9, 6, () -> {}));
            steps.add(new Step("rf-infuser-split", () -> Client.click(containerScreen(), 72, 32,
                    com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT),
                    () -> mc.player.containerMenu.getCarried().getCount() == 8
                            && mc.player.containerMenu.getSlot(0).getItem().getCount() == 1, 6, () -> {}));
            steps.add(new Step("rf-infuser-split-server", () -> server(p -> require(
                    p.containerMenu.getSlot(0).getItem().is(shard.get()) && p.containerMenu.getSlot(0).getItem().getCount() == 1
                            && p.containerMenu.getCarried().getCount() == 8 && p.getInventory().countItem(shard.get()) == 0,
                    McJtyFixture.infuserState(p, p.containerMenu, shard.get()))), () -> true, 5, () -> {}));
            steps.add(new Step("rf-infuser-loaded", () -> Client.click(containerScreen(), 72, 32),
                    () -> McJtyFixture.shards(mc.player, mc.player.containerMenu, shard.get(), true),
                    8, () -> capture("rf-infuser-loaded", id)));
            steps.add(new Step("rf-infuser-check", () -> server(p -> require(
                    McJtyFixture.shards(p, p.containerMenu, shard.get(), true), "Failed to load shards")), () -> true, 5, () -> {}));
            close("rf-infuser-loaded", false);
            steps.add(new Step("rf-infuser-reopened", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    HostedInput.hit(mc, origin)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                    && McJtyFixture.shards(mc.player, mc.player.containerMenu, shard.get(), true),
                    8, () -> capture("rf-infuser-reopened", id)));
            steps.add(new Step("rf-infuser-saved", () -> server(p -> require(
                    McJtyFixture.shards(p, p.containerMenu, shard.get(), true), "Missing reopened shards")), () -> true, 5, () -> {}));
            steps.add(new Step("rf-infuser-move", () -> {
                var owner = containerScreen();
                HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + 72,
                        (int) screenField(owner, "topPos") + 32);
            }, () -> McJtyFixture.shards(mc.player, mc.player.containerMenu, shard.get(), false),
                    8, () -> capture("rf-infuser-returned", id)));
            steps.add(new Step("rf-infuser-conserved", () -> server(p -> require(
                    McJtyFixture.shards(p, p.containerMenu, shard.get(), false), "Shards lost in transfer")), () -> true, 5, () -> {}));
        }
        if (name.equals("rf-modular_storage")) {
            for (var step : RfStorage.steps(loaded.containsKey("jei"))) {
                steps.add(new Step(step.label, () -> {
                    if (step.playerSlot >= 0) Client.click(containerScreen(), step.source(mc.player.containerMenu));
                    else if (step == RfStorage.STAMP || step == RfStorage.CLEAR) {
                        var cell = step.ghost(mc.player.containerMenu);
                        Client.click(containerScreen(), cell.x + 8, cell.y + 8, step == RfStorage.CLEAR ? 1 : 0);
                    } else {
                        var point = step.target(mc.player.containerMenu);
                        Client.click(containerScreen(), point.x, point.y);
                        if (step == RfStorage.FILTER) McJtyFixture.typeReference(containerScreen(), RfStorage.QUERY);
                    }
                }, () -> step.matches(mc.player, mc.player.containerMenu, mc.level, origin, Client.item(RfStorage.MODULE),
                        mc.player.containerMenu.getCarried().getCount()), 10, () -> { if (step.capture) capture(step.label, id); }));
                if (step.verifyServer()) steps.add(new Step(step.label + "-authority", () -> server(p -> require(
                        step.matches(p, p.containerMenu, Client.level(p), origin, Client.item(RfStorage.MODULE),
                                p.containerMenu.getCarried().getCount()), step.label)), () -> true, 5, () -> {}));
            }
        }
        if (name.equals("rf-modular_storage") || name.equals("rf-storage_scanner")) rfTransfer(name, id);
        if (name.equals("rf-controller")) {
            for (var step : org.siu.fixture.XNetChannel.values()) {
                steps.add(new Step(step.frame, () -> {
                    var point = step.target(containerScreen());
                    Client.click(containerScreen(), point.x, point.y);
                    step.typeReference(containerScreen());
                }, () -> step.displayed(containerScreen()), 10, () -> capture(step.frame, id)));
                steps.add(new Step(step.frame + "-authority", () -> server(p -> require(
                        step.saved(Client.level(p), origin), step.frame)), () -> true, 5, () -> {}));
            }
        }
        if (name.equals("rf-timer")) {
            for (boolean pause : new boolean[]{true, false}) {
                String state = pause ? "rf-timer-paused" : "rf-timer-running";
                steps.add(new Step(state, () -> Client.click(containerScreen(), 11, 38),
                        () -> McJtyFixture.pauses(mc.level, origin, plan.minecraft) == pause, 8, () -> capture(state, id)));
                steps.add(new Step(state + "-authority", () -> server(p -> require(
                        McJtyFixture.pauses(Client.level(p), origin, plan.minecraft) == pause, state)),
                        () -> true, 4, () -> {}));
            }
        }
        if (name.equals(EvilFixture.INFUSER)) evilInfusion(id);
        if (name.startsWith("idnet-")) {
            for (var page : DynamicsFixture.pages(name)) machinePage(page.label(), id, page.x(), page.y(), page.target());
            if (name.equals("idnet-jobs")) {
                steps.add(new Step("idnet-queue", () -> server(p -> require(DynamicsFixture.queue(p, p.containerMenu),
                        "Job was not scheduled")), () -> true, 6, () -> {}));
                steps.add(new Step("idnet-listed", () -> {}, () -> DynamicsFixture.jobs(mc.player.containerMenu) == 1,
                        8, () -> capture("idnet-listed", id)));
                machinePage("idnet-detail", id, 14, 25, DynamicsFixture.JOB_DETAIL);
                steps.add(new Step("idnet-cancellable", () -> {},
                        () -> DynamicsFixture.cancel(containerScreen()) != null, 6, () -> {}));
                steps.add(new Step("idnet-cancel", () -> {
                    var owner = containerScreen();
                    var button = DynamicsFixture.cancel(owner);
                    Client.clickAbsolute(owner, button.getX() + button.getWidth() / 2,
                            button.getY() + button.getHeight() / 2);
                }, () -> mc.player.containerMenu != mc.player.inventoryMenu && DynamicsFixture.JOBS.equals(
                        String.valueOf(BuiltInRegistries.MENU.getKey(mc.player.containerMenu.getType())))
                        && DynamicsFixture.jobs(mc.player.containerMenu) == 0,
                        8, () -> capture("idnet-cancel", id)));
                steps.add(new Step("idnet-cancelled-server", () -> server(p -> require(
                        DynamicsFixture.cancelled(p.containerMenu, Client.level(p), origin), "Job or ingredient mismatch")),
                        () -> true, 4, () -> {}));
            }
            if (name.equals("idnet-request")) {
                steps.add(new Step("idnet-options", () -> Client.click(containerScreen(), 33, 11),
                        () -> DynamicsFixture.chestOption(mc.player.containerMenu) >= 0,
                        9, () -> capture("idnet-options", id)));
                steps.add(new Step("idnet-amount", () -> Client.click(containerScreen(),
                        39 + 18 * DynamicsFixture.chestOption(mc.player.containerMenu), 48),
                        () -> DynamicsFixture.AMOUNT.equals(String.valueOf(BuiltInRegistries.MENU.getKey(
                                mc.player.containerMenu.getType()))), 8, () -> capture("idnet-amount", id)));
                machinePage("idnet-plan", id, 106, 43, DynamicsFixture.PLAN);
                steps.add(new Step("idnet-valid", () -> {},
                        () -> DynamicsFixture.confirm(containerScreen()).active, 5, () -> {}));
                steps.add(new Step("idnet-start", () -> {
                    var owner = containerScreen();
                    var button = DynamicsFixture.confirm(owner);
                    Client.clickAbsolute(owner, button.getX() + button.getWidth() / 2,
                            button.getY() + button.getHeight() / 2);
                }, () -> mc.player.containerMenu != mc.player.inventoryMenu && DynamicsFixture.TERMINAL.equals(
                        String.valueOf(BuiltInRegistries.MENU.getKey(mc.player.containerMenu.getType()))),
                        8, () -> capture("idnet-start", id)));
                steps.add(new Step("idnet-delivered", () -> {}, () -> DynamicsFixture.selected(mc.player.containerMenu, 1),
                        9, () -> capture("idnet-delivered", id)));
                steps.add(new Step("idnet-delivered-server", () -> server(p -> require(
                        DynamicsFixture.delivered(p, Client.level(p), origin), "Missing network craft or unconsumed planks")),
                        () -> true, 4, () -> {}));
            }
            if (name.equals("idnet-stocked")) {
                steps.add(new Step("idnet-selected", () -> Client.click(containerScreen(), 33, 11),
                        () -> DynamicsFixture.selected(mc.player.containerMenu, 13), 9, () -> capture("idnet-selected", id)));
                steps.add(new Step("idnet-extracted", () -> {
                    var owner = containerScreen();
                    HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + 37,
                            (int) screenField(owner, "topPos") + 48);
                }, () -> mc.player.getInventory().countItem(Items.DIAMOND) == 13
                        && DynamicsFixture.selected(mc.player.containerMenu, 0), 9, () -> capture("idnet-extracted", id)));
                steps.add(new Step("idnet-extracted-server", () -> server(p ->
                        require(DynamicsFixture.extracted(p, Client.level(p), origin), "Missing server extraction")),
                        () -> true, 3, () -> {}));
                steps.add(new Step("idnet-crafting", () -> Client.click(containerScreen(), 57, 11),
                        () -> DynamicsFixture.crafting(mc.player.containerMenu), 9, () -> capture("idnet-crafting", id)));
                steps.add(new Step("idnet-crafting-server", () -> server(p ->
                        require(DynamicsFixture.crafting(p.containerMenu), "Server did not select crafting tab")),
                        () -> true, 4, () -> {}));
                for (var scale : DynamicsFixture.SCALES) {
                    steps.add(new Step(scale.label(), () -> Client.click(containerScreen(), 9, 119),
                            () -> scale.matches(containerScreen()), 8, () -> capture(scale.label(), id)));
                }
                cyclopsRecipe(id, CyclopsRecipe.TERMINAL);
                steps.add(new Step("idnet-result-server", () -> server(p ->
                        require(DynamicsFixture.crafted(p, p.containerMenu), "Storage terminal crafting mismatch")),
                        () -> true, 4, () -> {}));
            }
            if (name.equals("idnet-disk")) {
                steps.add(new Step("idnet-created", () -> Client.click(containerScreen(), 40, 226),
                        () -> DynamicsFixture.created(mc.player.containerMenu), 9, () -> capture("idnet-created", id)));
                steps.add(new Step("idnet-created-server", () -> server(p ->
                        require(DynamicsFixture.created(p.containerMenu), "Missing server file")), () -> true, 3, () -> {}));
                boolean classic = CreativeInput.classic(plan.minecraft);
                steps.add(new Step("idnet-select-file", () -> Client.click(containerScreen(), 40, 22),
                        () -> DynamicsFixture.selectedFile(mc.player.containerMenu, ""), 6, () -> {}));
                boolean extended = DynamicsFixture.hasFocusMode(plan.minecraft);
                Runnable typeScript = () -> {
                    Client.click(containerScreen(), 110, 42);
                    CreativeInput.type(containerScreen(), DynamicsFixture.NOTE, classic);
                };
                if (!extended) steps.add(new Step("idnet-typed-miss", typeScript,
                        () -> DynamicsFixture.missedEdit(containerScreen(), mc.player.containerMenu), 6, () -> {}));
                steps.add(new Step("idnet-edited", () -> {
                    if (extended) typeScript.run();
                    else DynamicsFixture.pasteScript(containerScreen(), plan.minecraft, DynamicsFixture.NOTE);
                }, () -> DynamicsFixture.selectedFile(mc.player.containerMenu, DynamicsFixture.NOTE),
                        6, () -> capture("idnet-edited", id)));
                close("idnet-edited", false, () -> {
                    if (extended) CreativeInput.type(containerScreen(), "!", classic);
                    else DynamicsFixture.pasteScript(containerScreen(), plan.minecraft, "!");
                    require(DynamicsFixture.selectedFile(mc.player.containerMenu, DynamicsFixture.SAVED), "Last edit missing");
                    containerScreen().onClose();
                });
                steps.add(new Step("idnet-open-disk", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                        HostedInput.hit(mc, origin)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                        && DynamicsFixture.created(mc.player.containerMenu), 9, () -> {}));
                steps.add(new Step("idnet-saved-server", () -> server(p ->
                        require(DynamicsFixture.disk(p.containerMenu, DynamicsFixture.SAVED), "Edit not saved on disk")),
                        () -> true, 3, () -> {}));
                steps.add(new Step("idnet-reopened", () -> Client.click(containerScreen(), 40, 22),
                        () -> DynamicsFixture.selectedFile(mc.player.containerMenu, DynamicsFixture.SAVED),
                        6, () -> capture("idnet-reopened", id)));
                java.util.function.Consumer<net.minecraft.client.gui.components.AbstractWidget> press = target ->
                        Client.clickAbsolute(containerScreen(), target.getX() + target.getWidth() / 2, target.getY() + 5);
                if (extended) {
                    Runnable toggle = () -> press.accept(DynamicsFixture.editorWidget(containerScreen(), true));
                    steps.add(new Step("idnet-expand", toggle,
                            () -> DynamicsFixture.inFocusMode(containerScreen()), 7, () -> {}));
                    steps.add(new Step("idnet-focus", () -> {
                        press.accept(DynamicsFixture.editorWidget(containerScreen(), false));
                        CreativeInput.type(containerScreen(), "x", classic);
                    }, () -> DynamicsFixture.selectedFile(mc.player.containerMenu, DynamicsFixture.SAVED + "x"),
                            7, () -> capture("idnet-focus", id)));
                    steps.add(new Step("idnet-find", () -> press.accept(DynamicsFixture.findButton(containerScreen())),
                            () -> DynamicsFixture.scriptSearch(containerScreen(), ""), 7, () -> {}));
                    steps.add(new Step("idnet-search", () -> CreativeInput.type(containerScreen(), "salt", classic),
                            () -> DynamicsFixture.scriptSearch(containerScreen(), "salt"),
                            7, () -> capture("idnet-search", id)));
                    steps.add(new Step("idnet-search-close", () -> press.accept(DynamicsFixture.closeFind(containerScreen())),
                            () -> DynamicsFixture.scriptSearch(containerScreen(), null), 7, () -> {}));
                    steps.add(new Step("idnet-restored", toggle,
                            () -> !DynamicsFixture.inFocusMode(containerScreen())
                                    && DynamicsFixture.selectedFile(mc.player.containerMenu, DynamicsFixture.SAVED + "x"),
                            7, () -> capture("idnet-restored", id)));
                    steps.add(new Step("idnet-rename", () -> Client.click(containerScreen(), 40, 22,
                            com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT),
                            () -> DynamicsFixture.scriptDialog(containerScreen()) != null, 7, () -> capture("idnet-rename", id)));
                    steps.add(new Step("idnet-renamed", () -> {
                        DynamicsFixture.typeFilename(containerScreen(), containerScreen(), classic);
                        press.accept(DynamicsFixture.dialogButton(containerScreen(), true));
                    }, () -> DynamicsFixture.scriptDialog(containerScreen()) == null
                            && DynamicsFixture.retainedScript(mc.player.containerMenu, true),
                            9, () -> capture("idnet-renamed", id)));
                }
                steps.add(new Step("idnet-delete", () -> Client.click(containerScreen(), 72, 22),
                        () -> DynamicsFixture.scriptDialog(containerScreen()) != null, 7, () -> capture("idnet-delete", id)));
                steps.add(new Step("idnet-keep", () -> press.accept(DynamicsFixture.dialogButton(containerScreen(), false)),
                        () -> DynamicsFixture.scriptDialog(containerScreen()) == null
                                && DynamicsFixture.retainedScript(mc.player.containerMenu, extended), 7, () ->
                        server(p -> require(DynamicsFixture.retainedScript(p.containerMenu, extended), "Script lost on disk"))));
            }
        }
        if (name.startsWith("bbl-")) fieldPages(name, id);
        if (name.equals(FieldNetworkFixture.DERIVER)) chargeDeriver(id);
        if (name.equals(FieldNetworkFixture.MATRIX)) matrixFilter(id);
        if (name.equals("rail-fluid_loader"))
            steps.add(new Step("rail-water", () -> server(p -> require(RailFixture.fill(p.containerMenu), "Empty server tank")),
                    () -> RailFixture.filled(mc.player.containerMenu), 8, () -> capture("rail-water", id)));
        if (name.equals("ori-pulverizer") || name.equals("ori-pulverizer_block")) {
            steps.add(new Step("ori-addons", () -> Client.click(containerScreen(), 210, 87),
                    () -> OritechFixture.addons(containerScreen()), 10, () -> capture("ori-addons", id)));
            steps.add(new Step("ori-dismiss", () -> Client.click(containerScreen(), -22, 4),
                    () -> !OritechFixture.addons(containerScreen()), 6, () -> {}));
        }
        if (name.equals("ori-portable_tank") || name.equals("ori-small_tank_block")) oritechBucket(id);
        if (name.equals("ori-equipment_charger") || name.equals("ori-charger_block")) oritechEquipment(id);
        if (name.equals("ori-energy_transmission_pole")) {
            steps.add(new Step("ori-history", () -> Client.click(containerScreen(), 141, 12),
                    () -> OritechFixture.history(containerScreen()), 10, () -> capture("ori-history", id)));
            steps.add(new Step("ori-history-return", () -> Client.escape(containerScreen()),
                    () -> !OritechFixture.history(containerScreen()), 6, () -> {}));
        }
        if (name.equals("ori-filter")) oritechFilter(id);
        if (name.equals("sc-cargo")) {
            steps.add(new Step("sc-grouped", () -> Client.click(containerScreen(), 153, 71),
                    () -> SteveCartFixture.grouped(mc.player.containerMenu), 8, () -> capture("sc-grouped", id)));
            steps.add(new Step("sc-grouped-server", () -> server(p -> require(
                    SteveCartFixture.grouped(p.containerMenu), "Unchanged cargo grouping")), () -> true, 5, () -> {}));
        }
        if (name.equals("rail-item_detector")) {
            steps.add(new Step("rail-filter", () -> Client.click(containerScreen(), 156, 26),
                    () -> RailFixture.filtered(mc.player.containerMenu), 8, () -> capture("rail-filter", id)));
            steps.add(new Step("rail-filter-server", () -> server(p -> require(
                    RailFixture.filtered(p.containerMenu), "Unchanged item detector")), () -> true, 5, () -> {}));
        }
        if (name.equals(EngineeringFixture.BATCHER)) itemBatcher(id);
        var ieToggle = EngineeringStructure.toggle(name);
        if (name.equals(EngineeringStructure.SHELF))
            steps.add(new Step("ie-shelf-front", () -> {}, () -> EngineeringStructure.activeCells(mc.player.containerMenu) == 27,
                    8, () -> server(p -> require(EngineeringStructure.activeCells(p.containerMenu) == 27, "Missing crate"))));
        if (ieToggle != null) {
            var before = new java.util.concurrent.atomic.AtomicBoolean();
            steps.add(new Step(ieToggle.frame(), () -> {
                before.set(ieToggle.read(mc.player.containerMenu));
                Client.click(containerScreen(), ieToggle.x() + ieToggle.width() / 2, ieToggle.y() + 8);
            }, () -> ieToggle.read(mc.player.containerMenu) != before.get()
                    && (!name.equals(EngineeringStructure.SHELF) || EngineeringStructure.activeCells(mc.player.containerMenu) == 0),
                    9, () -> capture(ieToggle.frame(), id)));
            steps.add(new Step(ieToggle.frame() + "-server", () -> server(p ->
                    require(ieToggle.read(p.containerMenu) != before.get(), "Unchanged " + ieToggle.field())),
                    () -> true, 5, () -> {}));
        }
        if (plan.scenario.equals("iejobs") && name.equals("ie-formed-assembler")) {
            steps.add(new Step("ie-jei-open", () -> NativeJei.show(new ItemStack(Items.IRON_BLOCK)),
                    () -> NativeJei.open(Client.screen(mc)), 12, () -> {}));
            steps.add(new Step("ie-jei", () -> NativeJei.hover(mc), () -> NativeJei.open(Client.screen(mc)), 8,
                    () -> captureMenuDialog("ie-jei", id)));
            steps.add(new Step("ie-jei-preview", () -> NativeJei.click(mc),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                            && EngineeringStructure.pattern(view.getMenu()), 12, () -> capture("ie-jei-preview", id)));
            steps.add(new Step("ie-jei-server", () -> server(p -> require(EngineeringStructure.pattern(p.containerMenu)
                    && p.getInventory().countItem(Items.IRON_INGOT) == 0, "Invalid assembler recipe")),
                    () -> true, 5, () -> {}));
        }
        if (name.equals("ie-crate") && plan.minecraft.equals("1.21.1")) {
            steps.add(new Step("ie-editor", () -> Client.click(containerScreen(), 24, 10),
                    () -> true, 4, () -> {}));
            steps.add(new Step("ie-rename", () -> EngineeringFixture.rename(containerScreen()),
                    () -> true, 10, () -> capture("ie-rename", id)));
            steps.add(new Step("ie-renamed", () -> server(p -> require(EngineeringFixture.renamed(p.containerMenu),
                    "Crate did not retain the new name")), () -> true, 4, () -> {}));
        }
        if (name.equals(EngineeringFixture.CIRCUIT)) steps.add(new Step("ie-charge", () -> server(p ->
                require(EngineeringFixture.charge(p, p.containerMenu, false), "Missing native IE listener")),
                () -> EngineeringFixture.charged(mc.player.containerMenu), 7, () -> capture("ie-charge", id)));
        if (name.equals("colony-cutter")) {
            steps.add(new Step("colony-family", () -> Client.click(containerScreen(),
                    ColonyFixture.FIRST_ICON, ColonyFixture.FAMILY_Y),
                    () -> ColonyFixture.selected(mc.player.containerMenu, false), 6, () -> {}));
            steps.add(new Step("colony-variant", () -> Client.click(containerScreen(),
                    ColonyFixture.SECOND_ICON, ColonyFixture.VARIANT_Y),
                    () -> ColonyFixture.selected(mc.player.containerMenu, true), 8, () -> capture("colony-variant", id)));
            steps.add(new Step("colony-selected", () -> server(p -> require(
                    ColonyFixture.selected(p.containerMenu, true), "Missing cutter selection")), () -> true, 5, () -> {}));
        }
        if (name.equals("pen-box")) controlBox(id);
        if (name.equals("logic-table")) logicGate(name, id, true);
        if (name.equals("sfm-manager")) managerPages(id);
        if (name.equals("ap-inventory")) cardReader(id);
        if (name.startsWith("id-")) dynamicsActions(name, id);
        if (name.equals("mr-router")) routerSettings(id);
        if (name.startsWith("mek-mm-wireless_")) moreMachine(name, id);
        if (name.startsWith("mek-formed-logic-")) {
            boolean fusion = name.endsWith("fusion");
            steps.add(new Step(name + "-select", () -> {
                Client.click(containerScreen(), 60, 65);
                if (fusion) Client.click(containerScreen(), MekanismStructures.coolingX(plan.minecraft), 24);
            }, () -> MekanismStructures.logicSelected(mc.level, origin, fusion), 8, () -> {
                capture(name + "-selected", id);
                server(p -> require(MekanismStructures.logicSelected(Client.level(p), origin, fusion), name));
            }));
        }
        if (name.startsWith("magnet-")) magnet(name, id, false);
        for (var page : MekanismStructures.pages(name)) {
            machinePage(page.label(), id, page.x(), page.y(), page.menu());
        }
        if (name.equals("mek-energized_smelter")) {
            steps.add(new Step("mek-smelter-panel", () -> Client.click(containerScreen(), 189, 19),
                    () -> {
                        var screen = containerScreen();
                        try {
                            var panels = (java.util.Collection<?>) screen.getClass().getMethod("getWindows").invoke(screen);
                            return panels.size() == 1 && panels.iterator().next().getClass().getSimpleName().equals("GuiUpgradeWindow");
                        } catch (ReflectiveOperationException e) {
                            throw new IllegalStateException("Cannot read Mekanism panels", e);
                        }
                    }, 8, () -> capture("mek-smelter-panel", id)));
        }
        if (name.equals("rs-grid") || name.equals("rs-classic-grid")) refinedGrid(id, null);
        if (name.equals("rs-preview-grid")) refinedPreview(id);
        if (name.equals("rs-pattern_grid")) refinedPatterns(id);
        if (name.equals("rs-flow_grid")) flowSnapshots(id);
        if (RefinedCrafterName.applies(name)) autocrafterName(name, id);
        if (plan.scenario.equals("refined") && (name.equals("rs-crafting_grid") || name.equals("rs-autocrafter_manager")))
            refinedShortcuts(name, id);
        if (plan.scenario.equals("refined") && name.equals("rs-crafting_grid")) refinedCloses(id);
        if (name.equals("rs-classic-crafting_grid") || name.equals("rs-classic-pattern_grid")
                || name.equals("rs-classic-crafter_manager")) classicKeys(name, id);
        if (name.equals("rs-network_energizer")) networkEnergizer(id);
        if (name.startsWith("rs-chemical-") || name.startsWith("rs-type-")) steps.add(new Step(name + "-gauge",
                () -> Client.hover(mc, containerScreen(), 88, 89), () -> true, 8, () -> {
                    require(name.startsWith("rs-type-") ? RefinedStorageGauge.forType(name).matches(mc.player.containerMenu)
                            : RefinedChemical.gauge(mc.player.containerMenu, name), "Wrong storage gauge " + name);
                    capture(name + "-gauge", id);
                }));
        if (name.equals("rs-detector") || name.startsWith("rs-chemical-") || RefinedFixture.advancedFilter(name))
            refinedFilter(name, id);
        if (name.equals("rs-step_crafter")) {
            stepName(id);
            stepEditor(id, StepCrafterFixture.Device.CRAFTER);
        }
        if (name.equals("rs-step_crafter_manager") || name.equals("rs-step_requester_manager")) {
            steps.add(new Step(name + "-group", () -> {}, () -> StepCrafterFixture.group(mc.player.containerMenu, true),
                    6, () -> capture(name + "-group", id)));
            steps.add(new Step(name + "-search", () -> {
                var box = StepCrafterFixture.searchField(containerScreen());
                Client.clickAbsolute(containerScreen(), box.getX() + 4, box.getY() + 4);
                StepCrafterFixture.search(containerScreen(), containerScreen(), plan.minecraft, false);
            }, () -> StepCrafterFixture.group(mc.player.containerMenu, false), 6, () -> capture(name + "-search", id)));
            steps.add(new Step(name + "-clear", () -> StepCrafterFixture.search(containerScreen(), containerScreen(), plan.minecraft, true),
                    () -> StepCrafterFixture.group(mc.player.containerMenu, true), 6, () -> {}));
        }
        if (name.equals("rs-step_requester")) stepEditor(id, StepCrafterFixture.Device.REQUESTER);
        if (plan.scenario.equals("steps") && name.equals("rs-crafting_grid")) stepPreview(id);
        if (name.equals("rs-step_crafting_monitor")) stepCancel(id);
        if (name.equals("rs-cable-elite_importer")) refinedTag(id);
        if (RefinedDisks.applies(name)) refinedDisks(id);
        if (name.equals("rs-classic-cable-elite_interface")) refinedAmount(id);
        String priorityProbe = RefinedFixture.priorityProbe(name);
        if (priorityProbe != null) refinedPriority(id, priorityProbe, name.startsWith("rs-classic-"));
        if (powah) for (var action : PowahFixture.actions(name)) powahInteraction(action, id);
        if (name.equals("cc-advanced")) {
            var alert = new ComputerMedia.UploadAlert();
            steps.add(new Step("cc-powered", () -> {}, () -> alert.powered(mc.player.containerMenu), 6, () -> {}));
            steps.add(new Step("cc-reject-file", () -> alert.drop(containerScreen(), mc.player.containerMenu),
                    () -> alert.shown(Client.screen(mc), mc.player.containerMenu), 7, () -> {
                var menu = mc.player.containerMenu;
                frames.put("cc-upload-warning", new Frame(id, Client.screen(mc).getClass().getName(),
                        BuiltInRegistries.MENU.getKey(menu.getType()).toString(), menu.slots.size(),
                        mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame("cc-upload-warning");
            }));
            steps.add(new Step("cc-dismiss-warning", () -> CreativeInput.tap(Client.screen(mc),
                    com.mojang.blaze3d.platform.InputConstants.KEY_ESCAPE, CreativeInput.classic(plan.minecraft)),
                    () -> alert.resumed(Client.screen(mc), mc.player.containerMenu), 6, () -> {}));
        }
        if (name.equals("cc-printer")) {
            boolean refoxed = !ReferenceLoader.FABRIC && (plan.scenario.equals("ccnext")
                || plan.scenario.equals("cc") && (plan.minecraft.equals("1.20.1") || plan.minecraft.equals("26.1.2")));
            int sheets = refoxed ? printerPaper(id) : 1;
            steps.add(new Step("cc-printer-begin", () -> server(p -> ComputerMedia.beginPage(Client.level(p), origin)),
                () -> ComputerMedia.startedPage(mc.player.containerMenu, sheets - 1), 8,
                () -> capture("cc-printer-printing", id)));
        }
        if (PipeFixture.extractor(name)) {
            var before = new java.util.concurrent.atomic.AtomicReference<PipeFixture.Modes>();
            close(name + "-dismiss", false, () -> {
                before.set(PipeFixture.modes(name, mc.player.containerMenu));
                containerScreen().onClose();
            });
            steps.add(new Step(name + "-retarget", () -> HostedInput.aim(mc, PipeFixture.hit(origin).getLocation()),
                    () -> mc.player.getMainHandItem().isEmpty(), 7, () -> {}));
            steps.add(new Step(name + "-reopen", () -> PipeFixture.use(mc, origin),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && view.getMenu() == mc.player.containerMenu && PipeFixture.restored(name, plan.minecraft,
                                    mc.player, mc.player.containerMenu, before.get()),
                    10, () -> capture(name.equals("pipe-universal") ? name + "-reopen" :
                            flowFrame(name.equals(PipeFixture.FLUID) ? "pipe-md-fluid" : "pipe-md", name + "-reopen"), id)));
            steps.add(new Step(name + "-persistence", () -> server(p -> require(PipeFixture.restored(name,
                    plan.minecraft, p, p.containerMenu, before.get()), "Lost configuration after opening the pipe again")),
                    () -> true, 5, () -> {}));
        }
        if (name.equals("if-netherite")) ironFactory(id);
        else if (HostFixture.gift(name)) packGift(name, id);
        else close(name, true);
        if (name.equals(LaserFixture.NODE)) steps.add(new Step("laser-holder-cleanup", () -> server(p -> {
            p.getInventory().setItem(12, ItemStack.EMPTY);
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getInventory().getItem(12).isEmpty(), 6, () -> {}));
        if (plan.scenario.equals("steps") && name.equals("rs-crafting_grid")) stepRestart();
        if (name.equals("ae2-sky_stone_chest")) skyOpeners(false);
        if (name.equals("sfm-tunnel")) factoryLabel();
        if (name.equals("void-control")) steps.add(new Step("void-control-release",
                () -> server(p -> RailFixture.releaseControl(Client.level(p), origin, false)),
                () -> pending.isDone(), 4, () -> {}));
        if (id.equals(RailFixture.VOID)) steps.add(new Step("void-chest-closed", () -> server(p -> require(
                StorageOpeners.count(Client.level(p), origin) == 0, "Void Chest remained open")),
                () -> pending.isDone() && StorageOpeners.lid(mc.level, origin, false), 5, () -> {}));
        if (dungeon != null) dungeonOpeners(name, dungeon, false);
        if (StorageOpeners.personal(name)) personalOpeners(name, false);
        if (id.startsWith("storagedelight:")) storageDelight(name, false);
        if (ConnectedKitchen.applies(name, plan.minecraft)) collectConnectedOven();
        if (name.equals(LootrFixture.TRAPPED)) steps.add(new Step(name + "-power-off", () -> server(p -> {
            var level = Client.level(p);
            require(LootrFixture.openers(level, origin) == 0 && LootrFixture.powered(level, origin, false),
                    "Lootr trapped chest remained open or powered");
        }), () -> pending.isDone(), 5, () -> {}));
        if (name.equals(HostFixture.CABINET)) steps.add(new Step("cabinet-verify", () -> server(p ->
                require(HostFixture.cabinet(Client.level(p), origin, false), "Cabinet did not close")),
                () -> pending.isDone(), 5, () -> {}));
        if (name.equals("host-supp-cannon")) steps.add(new Step("cannon-verify", () -> server(p ->
                require(HostFixture.cannonPower(Client.level(p), origin) == 3, "Cannon did not persist power level 3")),
                () -> pending.isDone(), 6, () -> {}));
        if (name.equals("table-workbench") && loaded.containsKey("ae2")) craftingTerminals();
        if (name.startsWith("appliance-")) steps.add(new Step(name + "-released",
            () -> server(p -> require(ApplianceFixture.release(Client.level(p), origin), "Still open " + id)),
            () -> true, 4, () -> {}));
        if (id.equals(FurnitureFixture.MAILBOX.block)) {
            steps.add(new Step("workshop-unpack", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                    () -> !FurnitureFixture.MAILBOX.matches(mc.player.getMainHandItem()), 8, () -> server(p ->
                    require(WorkshopFixture.unpacked(p, Client.level(p), origin), "Expected one parcel with seven emeralds"))));
        }
        if (id.equals(EquipmentFixture.CHEST)) dimensionalTablet();
        if (name.equals("magica-table")) steps.add(new Step("magica-saved",
                () -> server(p -> require(MagicaFixture.named(Client.level(p), origin, plan.minecraft),
                        "Inscription name not retained")), () -> true, 5, () -> {}));
        if (name.equals("aura-crate")) auraRemote();
        if (name.equals("ars-lectern")) arsRemote(id);
        if (name.equals("ars-nexus")) {
            steps.add(new Step("ars-reopen", () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                            HostedInput.hit(mc, origin)),
                    () -> OccultGuide.displayed(mc, Client.screen(mc), ArsFixture.DESTINATIONS), 8, () -> {
                        frames.put("ars-destination", new Frame(id, Client.screen(mc).getClass().getName(), "", 0,
                                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                        saveFrame("ars-destination");
                    }));
            steps.add(new Step("ars-return", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu
                            && mc.player.inventoryMenu.getCarried().isEmpty(), 6, () -> {}));
        }
        if (id.equals(NeuralFixture.LOOT) && !plan.minecraft.equals("1.20.1")) fabricationDirective();
        if (name.equals("ae2-radio") && StickFixture.available(plan.minecraft)) {
            steps.add(new Step("ae2-stick-equip", () -> server(p -> StickFixture.equip(p, plan.minecraft.equals("1.21.1"))),
                    () -> StickFixture.APPLIED.linked(mc.player.getMainHandItem(), origin), 6, () -> {}));
            stickOptions(StickFixture.APPLIED);
        }
        if (extreme != null) steps.add(new Step(name + "-dismantle",
                () -> server(p -> extreme.restore(Client.level(p))), () -> mc.level.isEmptyBlock(origin), 6, () -> {}));
        if (factory != null) steps.add(new Step(name + "-dismantle",
                () -> server(p -> factory.restore(Client.level(p), origin)), () -> mc.level.isEmptyBlock(origin), 5, () -> {}));
        if (structure != null) steps.add(new Step(name + "-dismantle",
                () -> server(p -> structure.restore(Client.level(p))), () -> true, 5, () -> {}));
        if (name.equals("rs-storage_monitor")) {
            String label = RefinedFixture.PREVIEW;
            steps.add(new Step(label + "-pattern", () -> server(p ->
                    RefinedFixture.preparePreview(p, Client.level(p), origin, Client::block)), () -> true, 24, () -> {}));
            steps.add(new Step(label + "-request", () -> server(p ->
                    RefinedFixture.requestPreview(p, Client.level(p), origin)),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && view.getMenu() == mc.player.containerMenu && RefinedFixture.previewReady(view.getMenu()),
                    12, () -> capture(label, id)));
            close(label, false);
        }
    }

    private void moreMachine(String name, String id) {
        boolean transmission = id.equals(MoreMachineFixture.STATION);
        if (transmission) machinePage("mek-mm-settings", id, 160, 86, MoreMachineFixture.CONFIG);
        for (var edit : MoreMachineFixture.edits(name)) {
            steps.add(new Step(edit.label(), () -> edit.apply(containerScreen(),
                    (x, y) -> Client.click(containerScreen(), x, y)), () -> edit.matches(mc.level, origin), 7, () -> {
                server(p -> require(edit.matches(Client.level(p), origin), edit.label()));
                if (edit.capture()) capture(edit.label(), id);
            }));
        }
        if (transmission) machinePage("mek-mm-return", id, 10, 11, MoreMachineFixture.STATION);
    }

    private void machinePage(String name, String source, int x, int y, String menu) {
        steps.add(new Step(name, () -> Client.click(containerScreen(), x, y),
                () -> mc.player.containerMenu != mc.player.inventoryMenu
                        && menu.equals(String.valueOf(BuiltInRegistries.MENU.getKey(mc.player.containerMenu.getType()))),
                6, () -> capture(name, source)));
    }

    private void fluxUpgrade(String id) {
        steps.add(new Step("ae2-flux-select-card", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Client.item(AeFluxFixture.CARD)), 4, () -> {}));
        steps.add(new Step("ae2-flux-upgraded", () -> Client.click(containerScreen(), AeFluxFixture.upgrade(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && AeFluxFixture.upgrade(mc.player.containerMenu).getItem().is(Client.item(AeFluxFixture.CARD)),
                8, () -> capture("ae2-flux-upgraded", id)));
        steps.add(new Step("ae2-flux-upgrade-server", () -> server(p -> require(
                AeFluxFixture.upgrade(p.containerMenu).getItem().is(Client.item(AeFluxFixture.CARD))
                        && p.getInventory().getItem(9).isEmpty(), "Missing server induction card")), () -> true, 3, () -> {}));
    }

    private void fluxSettings(String id) {
        for (boolean output : new boolean[]{false, true}) {
            String label = output ? "ae2-flux-output" : "ae2-flux-fast";
            steps.add(new Step(label, () -> Client.click(containerScreen(), 15, output ? 86 : 31),
                    () -> AeFluxFixture.configured(mc.player.containerMenu, output), 8, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    AeFluxFixture.stored(Client.level(p).getBlockEntity(origin), output), "Unchanged Flux Accessor " + label)),
                    () -> true, 3, () -> {}));
        }
    }

    private void enderDisk(AeFluxFixture.Disk disk) {
        boolean teams = plan.scenario.equals("enderdrives"), first = disk.name.equals("ender-item");
        steps.add(new Step(disk.name + "-seed", () -> server(p -> {
            if (teams && first) EnderTeam.join(p);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Client.item(disk.id)));
            p.inventoryMenu.broadcastFullState();
        }), () -> mc.player.getMainHandItem().is(Client.item(disk.id)), 6, () -> {}));
        Runnable open = () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        steps.add(new Step(disk.name, open, () -> disk.open(Client.screen(mc)), 8, () -> diskFrame(disk, "")));
        for (var setting : AeFluxFixture.DiskSetting.sequence(teams)) {
            String label = disk.name + setting.suffix;
            steps.add(new Step(label + "-edit", () -> setting.edit(Client.screen(mc),
                    (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y), plan.minecraft), () -> setting.reopened(Client.screen(mc)),
                    5, () -> diskFrame(disk, setting.suffix + "-edit")));
            steps.add(new Step(label + "-save", () -> Client.screen(mc).onClose(),
                    () -> Client.screen(mc) == null && setting.stored(mc.player.getMainHandItem()), 6, () -> {}));
            steps.add(new Step(label + "-server", () -> server(p -> require(teams
                    ? EnderTeam.stored(p, setting, first, plan.minecraft) : setting.stored(p.getMainHandItem()),
                    "Server lost " + label + " settings")), () -> true, 3, () -> {}));
            steps.add(new Step(label + "-reopen", open, () -> setting.reopened(Client.screen(mc)), 8,
                    () -> diskFrame(disk, setting.suffix + "-reopen")));
        }
        steps.add(new Step(disk.name + "-close", () -> Client.screen(mc).onClose(), () -> Client.screen(mc) == null, 6, () -> {}));
        if (teams && first) {
            var team = AeFluxFixture.DiskSetting.TEAM;
            steps.add(new Step("ender-transfer", () -> server(p -> EnderTeam.transfer(p, Client.level(p), plan.minecraft)),
                    () -> true, 3, () -> {}));
            steps.add(new Step("ender-item-handoff", open, () -> team.reopened(Client.screen(mc)), 8,
                    () -> diskFrame(disk, "-handoff")));
            steps.add(new Step("ender-handoff-save", () -> Client.screen(mc).onClose(), () -> Client.screen(mc) == null, 6, () -> {}));
            steps.add(new Step("ender-handoff-server", () -> server(p -> require(EnderTeam.stored(p, team, false, plan.minecraft),
                    "Server lost team disk settings after ownership transfer")), () -> true, 3, () -> {}));
        }
    }

    private void diskFrame(AeFluxFixture.Disk disk, String suffix) {
        String label = disk.name + suffix;
        require(mc.player.containerMenu == mc.player.inventoryMenu, "Frequency screen created a menu");
        frames.put(label, new Frame(disk.id, Client.screen(mc).getClass().getName(), "", 0,
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(label);
    }

    private void stickFrame(String label) {
        require(mc.player.containerMenu == mc.player.inventoryMenu, "Stick Options opened a container");
        frames.put(label, new Frame(StickFixture.ITEM, Client.screen(mc).getClass().getName(), "", 0,
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(label);
    }

    private void refinedStick() {
        steps.add(new Step("rs-stick-equip", () -> server(p -> RefinedFixture.prepareHeld(p, Client.level(p), origin,
                Client.item(StickFixture.ITEM), Client::block)), () -> mc.player.getMainHandItem().is(Client.item(StickFixture.ITEM)),
                24, () -> StickFixture.REFINED.inspect(mc, mc.player.getMainHandItem(), false)));
        boolean sneak = plan.minecraft.equals("1.21.1");
        if (sneak) steps.add(new Step("rs-stick-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), 6, () -> {}));
        steps.add(new Step("rs-stick-bind", () -> {
            try { StickFixture.bindController(mc, origin); }
            finally { if (sneak) mc.options.keyShift.setDown(false); }
        }, () -> StickFixture.REFINED.linked(mc.player.getMainHandItem(), origin), 6,
                () -> StickFixture.REFINED.inspect(mc, mc.player.getMainHandItem(), true)));
        steps.add(new Step("rs-stick-link", () -> server(p -> require(StickFixture.REFINED.linked(p.getMainHandItem(), origin),
                "Controller did not retain the linked stick")), () -> true, 4, () -> {}));
        stickOptions(StickFixture.REFINED);
        steps.add(new Step("rs-stick-supports", () -> server(p -> RefinedStickJob.prepare(p, Client.level(p), origin, Client::block)),
                () -> true, 20, () -> {}));
        steps.add(new Step("rs-stick-stock", () -> server(p -> RefinedStickJob.stock(p, Client.level(p), origin)),
                () -> true, 4, () -> {}));
        steps.add(new Step("rs-stick-preview", () -> RefinedStickJob.aim(mc, origin),
                () -> Client.screen(mc) == null && RefinedStickJob.preview(origin), 8, () -> worldFrame("rs-stick-preview")));
        for (boolean undo : List.of(false, true)) {
            var label = undo ? "rs-stick-undo" : "rs-stick-place";
            steps.add(new Step(label, () -> RefinedStickJob.use(mc, origin, undo),
                    () -> RefinedStickJob.changed(mc.player, mc.level, origin, undo), 8, () -> worldFrame(label)));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    RefinedStickJob.balanced(p, Client.level(p), origin, undo), "Unbalanced stick job at " + label)),
                    () -> true, 4, () -> {}));
        }
    }

    private void stickOptions(StickFixture network) {
        var shortcut = new StickFixture.Shortcut(plan.minecraft);
        steps.add(new Step(network.label + "-options", shortcut::open, () -> shortcut.ready(Client.screen(mc)),
                6, () -> stickFrame(network.label + "-options")));
        steps.add(new Step(network.label + "-horizontal", () -> StickFixture.change(Client.screen(mc),
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)),
                () -> StickFixture.horizontal(mc.player.getMainHandItem()), 7, () -> stickFrame(network.label + "-horizontal")));
        steps.add(new Step(network.label + "-close", () -> Client.screen(mc).onClose(), () -> Client.screen(mc) == null, 5, () -> {}));
        steps.add(new Step(network.label + "-server", () -> server(p -> require(network.linked(p.getMainHandItem(), origin)
                && StickFixture.horizontal(p.getMainHandItem()), "Stick lost its link or option")), () -> true, 3, () -> {}));
        steps.add(new Step(network.label + "-reopen", shortcut::open, () -> shortcut.ready(Client.screen(mc))
                && StickFixture.horizontal(mc.player.getMainHandItem()), 6, () -> stickFrame(network.label + "-reopen")));
        steps.add(new Step(network.label + "-end", () -> Client.screen(mc).onClose(), () -> Client.screen(mc) == null, 5, () -> {}));
    }

    private void connector(String id) {
        var link = new AeConnectorFixture(plan.minecraft, ReferenceLoader.FABRIC);
        steps.add(new Step("ae2-link-pair", () -> server(p -> link.connect(Client.level(p), origin)),
                () -> pending.isDone(), 5, () -> {}));
        for (var view : AeConnectorFixture.View.values()) {
            steps.add(new Step(view.label, () -> link.act(view, containerScreen(), containerScreen()),
                    () -> link.shown(view, containerScreen(), mc.player.containerMenu),
                    10, () -> capture(view.label, id)));
            steps.add(new Step(view.label + "-server", () -> server(p ->
                    require(link.serverLinked(Client.level(p), p.containerMenu), "Wireless peer lost " + view.label)),
                    () -> pending.isDone(), 5, () -> {}));
        }
        steps.add(new Step("ae2-link-unpair", () -> server(p -> link.removePeer(Client.level(p))),
                () -> pending.isDone() && link.offline(containerScreen(), mc.player.containerMenu), 10, () -> {}));
    }

    private void poweredPanel(AePanelFixture panel, String source) {
        String label = panel.label;
        steps.add(new Step(label + "-supply", () -> server(p ->
                panel.supply(Client.level(p), p, origin, plan.minecraft, Client::item)),
                () -> pending.isDone() && panel.supplied(mc.player), 8, () -> {}));
        steps.add(new Step(label + "-online", () -> {}, panel::online, 4, () -> {}));
        for (int i = 0; i < panel.count(); i++) {
            int index = i;
            String stage = label + "-sample-" + (index + 1);
            if (i == 18 && panel.hasSecondPage()) interfacePage(panel, 1);
            Runnable inventory = () -> Client.click(containerScreen(), playerSource(9 + index));
            steps.add(new Step(stage + "-pick", inventory,
                    () -> panel.held(mc.player.containerMenu.getCarried(), index), 5, () -> {}));
            steps.add(new Step(stage + "-place", () -> Client.click(containerScreen(),
                    panel.slot(mc.player.containerMenu, index)), () -> panel.inserted(mc.player.containerMenu, index)
                    && mc.player.containerMenu.getCarried().getCount() == (panel.ghost ? 1 : 0), 6, () -> {}));
            if (panel.ghost) steps.add(new Step(stage + "-return", inventory, () ->
                    mc.player.containerMenu.getCarried().isEmpty() && panel.inPack(mc.player, index), 5, () -> {}));
        }
        if (panel.hasSecondPage()) {
            checkPoweredPanel(panel, source, true, 1);
            interfacePage(panel, 0);
        }
        checkPoweredPanel(panel, source, true, 0);
        if (!panel.ghost) {
            for (int i = 0; i < panel.count(); i++) {
                int index = i;
                String stage = label + "-sample-" + (index + 1);
                steps.add(new Step(stage + "-remove", () -> Client.click(containerScreen(), panel.output(mc.player.containerMenu, index)),
                        () -> panel.result(mc.player.containerMenu.getCarried(), index), 6, () -> {}));
                steps.add(new Step(stage + "-replace", () -> Client.click(containerScreen(), playerSource(9 + index)),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && panel.result(mc.player.getInventory().getItem(9 + index), index), 5, () -> {}));
            }
            checkPoweredPanel(panel, source, false, 0);
        }
    }

    private void interfacePage(AePanelFixture panel, int page) {
        steps.add(new Step(panel.label + "-select-" + page,
                () -> ExtendedAeFixture.interfacePage(containerScreen(), page,
                        (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                () -> panel.onPage(mc.player.containerMenu, page), 6, () -> {}));
    }

    private void checkPoweredPanel(AePanelFixture panel, String source, boolean installed, int page) {
        String phase = panel.label + (page == 1 ? "-page-two" : installed ? "-loaded" : "-returned");
        steps.add(new Step(phase, () -> server(p -> require(panel.verify(Client.level(p), origin, p,
                p.containerMenu, p.containerMenu.getCarried(), installed, page), "Mismatched panel " + phase)),
                () -> pending.isDone(), 6, () -> capture(phase, source)));
    }

    private void radio(String source) {
        for (var card : AeNetworkFixture.CARDS) {
            Runnable inventorySlot = () -> Client.click(containerScreen(), playerSource(card.index()));
            steps.add(new Step("ae2-radio-pickup-" + card.item(), inventorySlot,
                    () -> mc.player.containerMenu.getCarried().is(Client.item(card.id())), 4, () -> {}));
            for (boolean install : new boolean[]{true, false}) {
                String label = card.label(install);
                steps.add(new Step(label, () -> Client.click(containerScreen(), AeNetworkFixture.booster(mc.player.containerMenu)),
                        () -> mc.player.containerMenu.getCarried().getCount() == (install ? 0 : 1)
                                && card.matches(mc.player.containerMenu, Client.item(card.id()), install),
                        8, () -> capture(label, source)));
                if (!install) steps.add(new Step(label + "-store", inventorySlot,
                        () -> mc.player.containerMenu.getCarried().isEmpty(), 4, () -> {}));
                steps.add(new Step(label + "-server", () -> server(p -> {
                    var stack = p.getInventory().getItem(card.index());
                    require(card.matches(p.containerMenu, Client.item(card.id()), install)
                            && (install ? stack.isEmpty() : stack.is(Client.item(card.id())) && stack.getCount() == 1),
                            "Server mismatch for " + label);
                }), () -> true, 3, () -> {}));
            }
        }
        var dimension = AeNetworkFixture.DIMENSION;
        steps.add(new Step("ae2-radio-retrieve", () -> Client.click(containerScreen(), playerSource(dimension.index())),
                () -> mc.player.containerMenu.getCarried().is(Client.item(dimension.id())), 4, () -> {}));
        steps.add(new Step("ae2-radio-equip", () -> Client.click(containerScreen(), AeNetworkFixture.booster(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && dimension.matches(mc.player.containerMenu, Client.item(dimension.id()), true), 6, () -> {}));
        if (!StickFixture.available(plan.minecraft)) return;
        Runnable inventory = () -> Client.click(containerScreen(), playerSource(StickFixture.SOURCE));
        steps.add(new Step("ae2-stick-pick", () -> {
            StickFixture.APPLIED.inspect(mc, playerSource(StickFixture.SOURCE).getItem(), false);
            inventory.run();
        }, () -> mc.player.containerMenu.getCarried().is(Client.item(StickFixture.ITEM)), 5, () -> {}));
        steps.add(new Step("ae2-stick-linked", () -> Client.click(containerScreen(), StickFixture.input(mc.player.containerMenu)),
                () -> StickFixture.APPLIED.linked(StickFixture.output(mc.player.containerMenu).getItem(), origin), 7,
                () -> capture("ae2-stick-linked", source)));
        steps.add(new Step("ae2-stick-take", () -> {
            var slot = StickFixture.output(mc.player.containerMenu);
            StickFixture.APPLIED.inspect(mc, slot.getItem(), true);
            Client.click(containerScreen(), slot);
        }, () -> StickFixture.APPLIED.linked(mc.player.containerMenu.getCarried(), origin), 6, () -> {}));
        steps.add(new Step("ae2-stick-store", inventory, () -> StickFixture.APPLIED.linked(playerSource(StickFixture.SOURCE).getItem(), origin)
                && mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
        steps.add(new Step("ae2-stick-authority", () -> server(p -> require(
                StickFixture.APPLIED.linked(p.getInventory().getItem(StickFixture.SOURCE), origin)
                && !StickFixture.input(p.containerMenu).hasItem() && !StickFixture.output(p.containerMenu).hasItem(),
                "Server did not return the linked stick")), () -> true, 3, () -> {}));
    }

    // 26.1.2 stops wheel dispatch in AbstractContainerScreen. Ender IO advances
    // on press, then opens its native chooser on top of the original menu.
    private void closeEnderPicker(AbstractContainerScreen<?> view) {
        var chooser = Client.screen(mc);
        require(chooser != null && chooser.getClass().getSimpleName().equals("SelectionScreen"),
                "Ender IO did not open its picker");
        Client.clickAbsolute(chooser, 2, 2);
        require(Client.screen(mc) == view, "Ender IO lost the parent on picker close");
    }

    private AbstractContainerScreen<?> priorityScreen(AbstractContainerMenu owner) {
        if (Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                && screen.getClass().getSimpleName().equals("PriorityScreen") && screen.getMenu().containerId == 0
                && mc.player.containerMenu == owner)
            return screen;
        throw new IllegalStateException("Missing local priority dialog or its network owner");
    }

    private void refinedPatterns(String id) {
        for (var mode : RefinedFixture.PATTERNS) {
            String label = "rs-pattern-" + mode;
            steps.add(new Step(label, () -> {
                var button = RefinedFixture.patternButton(containerScreen(), mode);
                Client.clickAbsolute(containerScreen(), button.getX() + 8, button.getY() + 8);
            }, () -> RefinedFixture.pattern(mc.player.containerMenu, mode), 8,
                    () -> capture(label, id)));
            if (mode.equals("processing") && plan.scenario.equals("rsaddons")) refinedAlternatives(id);
        }
        if (!plan.scenario.equals("rsaddons")) return;
        steps.add(new Step("rs-fluid-pattern-ready", () -> server(p ->
                RefinedFixture.prepareFluidPattern(p.containerMenu, Client.item(RefinedFixture.FLUID_PATTERN))),
                () -> RefinedFixture.fluidPatternReady(containerScreen()), 8, () -> {}));
        steps.add(new Step("rs-fluid-pattern-create", () -> {
            var button = RefinedFixture.encodePatternButton(containerScreen());
            Client.clickAbsolute(containerScreen(), button.getX() + 6, button.getY() + 6);
        }, () -> RefinedFixture.fluidPattern(mc.player.containerMenu, Client.item(RefinedFixture.FLUID_PATTERN), mc.level),
                8, () -> {}));
        steps.add(new Step("rs-fluid-pattern", () -> {
            var output = mc.player.containerMenu.getSlot(41);
            Client.hover(mc, containerScreen(), output.x + 8, output.y + 8);
        }, () -> true, 12, () -> capture("rs-fluid-pattern", id)));
    }

    private void refinedAlternatives(String id) {
        var parent = new AbstractContainerMenu[1];
        steps.add(new Step("rs-alternative-seed", () -> {
            parent[0] = mc.player.containerMenu;
            server(p -> RefinedAlternatives.prepareOriginal(p.containerMenu));
        }, () -> RefinedAlternatives.amount(parent[0]) == 1, 8, () -> {}));
        java.util.function.BiConsumer<Integer, Integer> click =
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y);
        for (var trial : RefinedAlternatives.values()) {
            var label = trial.label;
            steps.add(new Step(label + "-hover", () -> {
                var slot = parent[0].getSlot(RefinedAlternatives.INPUT);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> true, 5, () -> {}));
            steps.add(new Step(label + "-open", () -> Client.click(containerScreen(),
                    parent[0].getSlot(RefinedAlternatives.INPUT)), () -> RefinedAlternatives.opened(Client.screen(mc))
                            && mc.player.containerMenu == parent[0], 6, () -> {}));
            steps.add(new Step(label + "-edit", () -> trial.edit(Client.screen(mc), plan.minecraft, click),
                    () -> true, 5, () -> {}));
            steps.add(new Step(label, () -> trial.choose(Client.screen(mc), click), () -> true, 5, () -> {
                frames.put(label, new Frame(id, Client.screen(mc).getClass().getName(),
                        BuiltInRegistries.MENU.getKey(parent[0].getType()).toString(), parent[0].slots.size(),
                        mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
                saveFrame(label);
            }));
            steps.add(new Step(label + "-return", () -> trial.finish(Client.screen(mc), plan.minecraft, click),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == parent[0]
                            && trial.amountMatches(parent[0]) && trial.tagsMatch(parent[0]), 8, () -> {}));
            steps.add(new Step(label + "-server", () -> server(p -> {
                require(trial.amountMatches(p.containerMenu), "Wrong quantity for " + label);
                require(trial.tagsMatch(p.containerMenu), "Wrong tags for " + label);
                require(p.inventoryMenu.getCarried().isEmpty(), "Changed cursor for " + label);
            }), () -> true, 4, () -> {}));
        }
    }

    private void refinedPriority(String id, String probe, boolean classic) {
        var parent = new AbstractContainerMenu[1];
        steps.add(new Step(probe + "-open", () -> {
            parent[0] = containerScreen().getMenu();
            Client.click(containerScreen(), classic ? 149 : -11, classic ? 51 : 95);
        },
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("PriorityScreen"),
                5, () -> require(RefinedFixture.priority(mc.player.containerMenu, 0), "Unexpected initial priority")));
        steps.add(new Step(probe + "-edit", () -> Client.click(priorityScreen(parent[0]), 18, 28), () -> true, 5, () -> {
            var owner = mc.player.containerMenu;
            frames.put(probe + "-edit", new Frame(id, priorityScreen(parent[0]).getClass().getName(),
                    BuiltInRegistries.MENU.getKey(owner.getType()).toString(), owner.slots.size(),
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
            saveFrame(probe + "-edit");
        }));
        steps.add(new Step(probe + "-confirm", () -> Client.click(priorityScreen(parent[0]), classic ? 130 : 126, classic ? 40 : 51),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == parent[0] && parent[0] == mc.player.containerMenu
                        && RefinedFixture.priority(screen.getMenu(), 1),
                8, () -> {}));
        steps.add(new Step(probe + "-server", () -> server(p -> require(
                RefinedFixture.priority(p.containerMenu, 1), "Storage priorities were not updated together")),
                () -> true, 3, () -> {}));
    }

    private AbstractContainerScreen<?> tieredAmountScreen() {
        if (Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                && screen.getClass().getSimpleName().equals("TieredItemAmountScreen")
                && screen.getMenu().containerId == 0 && RefinedFixture.classicAmount(mc.player.containerMenu, 32))
            return screen;
        throw new IllegalStateException("Expected a local Cable Tiers amount dialog");
    }

    private void refinedDisks(String id) {
        var disks = new RefinedDisks(plan.minecraft, plan.blocks.values().stream().anyMatch(b -> b.startsWith("extradisks:")),
                Client::item);
        steps.add(new Step("rs-disk-stock", () -> server(disks::equip), () -> disks.ready(mc.player), 16, () -> {}));
        for (int index = 0; index < disks.size(); index++) {
            int i = index;
            steps.add(new Step("rs-disk-pick-" + i, () -> Client.click(containerScreen(), playerSource(9 + i)),
                    () -> disks.holding(mc.player.containerMenu.getCarried(), i), 5, () -> {}));
            steps.add(new Step("rs-disk-load-" + i, () -> Client.click(containerScreen(),
                    RefinedDisks.input(mc.player.containerMenu, mc.player.containerMenu.getCarried())),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && disks.moved(mc.player, mc.player.containerMenu, i, false), 6, () -> {}));
        }
        steps.add(new Step("rs-disk-output", () -> server(p -> require(disks.verify(p, p.containerMenu, false),
                "Tiered disk output did not match input")), () -> true, 5, () -> capture("rs-disk-output", id)));
        for (int index = 0; index < disks.size(); index++) {
            int i = index;
            steps.add(new Step("rs-disk-shift-" + i, () -> {
                var screen = containerScreen();
                var slot = disks.output(mc.player.containerMenu, i);
                HostedInput.shiftClick(screen, plan.minecraft, (int) screenField(screen, "leftPos") + slot.x + 8,
                        (int) screenField(screen, "topPos") + slot.y + 8);
            }, () -> mc.player.containerMenu.getCarried().isEmpty()
                    && disks.moved(mc.player, mc.player.containerMenu, i, true), 5, () -> {}));
        }
        steps.add(new Step("rs-disk-return", () -> server(p -> require(disks.verify(p, p.containerMenu, true),
                "Shift did not return each original disk")), () -> true, 5, () -> capture("rs-disk-return", id)));
    }

    private void refinedAmount(String id) {
        steps.add(new Step("rs-amount-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 32, 5, () -> {}));
        steps.add(new Step("rs-amount-seed", () -> Client.click(containerScreen(), RefinedFixture.classicFilter(mc.player.containerMenu)),
                () -> RefinedFixture.classicAmount(mc.player.containerMenu, 32)
                        && mc.player.containerMenu.getCarried().getCount() == 32, 8, () -> {}));
        steps.add(new Step("rs-amount-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        steps.add(new Step("rs-amount-open", () -> Client.click(containerScreen(), RefinedFixture.classicFilter(mc.player.containerMenu)),
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("TieredItemAmountScreen"),
                5, () -> {}));
        steps.add(new Step("rs-amount-edit", () -> Client.click(tieredAmountScreen(), 18, 28), () -> true, 5, () -> {
            var owner = mc.player.containerMenu;
            frames.put("rs-amount-edit", new Frame(id, tieredAmountScreen().getClass().getName(),
                    BuiltInRegistries.MENU.getKey(owner.getType()).toString(), owner.slots.size(),
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
            saveFrame("rs-amount-edit");
        }));
        steps.add(new Step("rs-amount-confirm", () -> Client.click(tieredAmountScreen(), 130, 40),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && RefinedFixture.classicAmount(screen.getMenu(), 33),
                8, () -> capture("rs-amount-confirm", id)));
        steps.add(new Step("rs-amount-server", () -> server(p -> require(RefinedFixture.classicAmount(p.containerMenu, 33)
                && p.getInventory().getItem(9).getCount() == 32 && p.containerMenu.getCarried().isEmpty(),
                "Cable Tiers amount was not committed")), () -> true, 3, () -> {}));
    }

    private void refinedTag(String id) {
        steps.add(new Step("rs-tag-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 32, 5, () -> {}));
        steps.add(new Step("rs-tag-seed-hover", this::hoverTagFilter, () -> true, 5, () -> {}));
        steps.add(new Step("rs-tag-seed", this::clickTagFilter,
                () -> RefinedFixture.filter(mc.player.containerMenu, RefinedFixture.cableFilter(mc.player.containerMenu), true)
                        && mc.player.containerMenu.getCarried().getCount() == 32, 8, () -> capture("rs-tag-seed", id)));
        steps.add(new Step("rs-tag-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        steps.add(new Step("rs-tag-open-hover", this::hoverTagFilter, () -> true, 5, () -> {}));
        steps.add(new Step("rs-tag-open", this::clickTagFilter,
                () -> Client.screen(mc) != null && Client.screen(mc).getClass().getSimpleName().equals("AdvancedFilterScreen"),
                6, () -> {}));
        steps.add(new Step("rs-tag-select", () -> clickTagControl(false),
                () -> RefinedFixture.tagSelected(Client.screen(mc)), 5, () -> {
            var owner = mc.player.containerMenu;
            frames.put("rs-tag-select", new Frame(id, Client.screen(mc).getClass().getName(),
                    BuiltInRegistries.MENU.getKey(owner.getType()).toString(), owner.slots.size(),
                    mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
            saveFrame("rs-tag-select");
        }));
        steps.add(new Step("rs-tag-confirm", () -> clickTagControl(true),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu, 8, () -> capture("rs-tag-confirm", id)));
        steps.add(new Step("rs-tag-server", () -> server(p -> require(RefinedFixture.tagged(p.containerMenu)
                && p.getInventory().getItem(9).getCount() == 32 && p.containerMenu.getCarried().isEmpty(),
                "Cable Tiers tag was not committed")), () -> true, 3, () -> {}));
    }

    private void hoverTagFilter() {
        // RS consults the last rendered hoveredSlot for ghost-filter clicks.
        var menu = mc.player.containerMenu;
        var slot = menu.getSlot(RefinedFixture.cableFilter(menu));
        Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
    }

    private void clickTagFilter() {
        var menu = mc.player.containerMenu;
        Client.click(containerScreen(), menu.getSlot(RefinedFixture.cableFilter(menu)));
    }

    private void clickTagControl(boolean confirm) {
        var dialog = Client.screen(mc);
        var widget = RefinedFixture.tagControl(dialog, confirm);
        Client.clickAbsolute(dialog, widget.getX() + 4, widget.getY() + 4);
    }

    private void refinedShortcuts(String label, String id) {
        boolean fabric = loaded.containsKey("fabricloader");
        steps.add(new Step(label + "-keys", () -> {}, () -> RefinedShortcuts.ready(fabric)
                && !RefinedShortcuts.focused(containerScreen()), 5, () -> {}));
        for (boolean focus : new boolean[]{true, false})
            steps.add(new Step(label + (focus ? "-focus" : "-unfocus"), RefinedShortcuts.FOCUS::press,
                    () -> RefinedShortcuts.focused(containerScreen()) == focus, 5, () -> {}));
        if (fabric || !label.equals("rs-crafting_grid")) return;
        for (var action : List.of(RefinedShortcuts.NETWORK, RefinedShortcuts.INVENTORY)) {
            boolean network = action == RefinedShortcuts.NETWORK;
            var name = network ? "rs-clear-network" : "rs-clear-inventory";
            if (!network) steps.add(new Step(name + "-hover", () -> Client.hover(mc, containerScreen(), 15, 27),
                    () -> true, 5, () -> {}));
            steps.add(new Step(name + "-pickup", () -> {
                if (network) Client.click(containerScreen(), playerSource(9));
                else Client.click(containerScreen(), 15, 27);
            }, () -> RefinedShortcuts.stack(mc.player.containerMenu.getCarried()), 5, () -> {}));
            steps.add(new Step(name + "-place", () -> Client.click(containerScreen(), RefinedGear.matrix(mc.player.containerMenu)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && RefinedShortcuts.stack(RefinedGear.matrix(mc.player.containerMenu).getItem())
                            && !RefinedShortcuts.focused(containerScreen()), 7, () -> {}));
            steps.add(new Step(name, action::press, () -> !RefinedGear.matrix(mc.player.containerMenu).hasItem()
                    && RefinedFixture.active(containerScreen(), network) && mc.player.getInventory().countItem(Items.STONE) == (network ? 0 : 4)
                    && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> capture(name, id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    action.verified(p, Client.level(p), origin, p.containerMenu), "Wrong matrix destination at " + name)),
                    () -> pending.isDone(), 4, () -> {}));
        }
    }

    private void classicKeys(String label, String id) {
        boolean pattern = label.equals("rs-classic-pattern_grid");
        boolean manager = label.equals("rs-classic-crafter_manager");
        if (!manager) steps.add(new Step(label + "-stock", () -> {}, () -> RefinedFixture.active(containerScreen(), pattern)
                && !RefinedShortcuts.focused(containerScreen())
                && (pattern ? mc.player.getInventory().countItem(Items.STONE) == 0
                : RefinedShortcuts.stack(mc.player.getInventory().getItem(9))), 6, () -> {}));
        for (boolean focus : new boolean[]{true, false})
            steps.add(new Step(label + (focus ? "-focus" : "-unfocus"), RefinedShortcuts.Classic::focus,
                    () -> RefinedShortcuts.focused(containerScreen()) == focus, 5, () -> {}));
        if (manager) return;
        if (pattern) steps.add(new Step(label + "-source", () -> Client.hover(mc, containerScreen(), 15, 27),
                () -> true, 5, () -> {}));
        steps.add(new Step(label + "-pickup", () -> {
            if (pattern) Client.click(containerScreen(), 15, 27);
            else Client.click(containerScreen(), playerSource(9));
        }, () -> RefinedShortcuts.stack(mc.player.containerMenu.getCarried())
                && RefinedFixture.active(containerScreen(), false), 5, () -> {}));
        steps.add(new Step(label + "-place", () -> Client.click(containerScreen(),
                RefinedShortcuts.Classic.slot(mc.player.containerMenu, pattern)),
                () -> RefinedShortcuts.Classic.matrix(mc.player.containerMenu, pattern, false)
                        && mc.player.containerMenu.getCarried().getCount() == (pattern ? 4 : 0), 6, () -> {}));
        if (pattern) steps.add(new Step(label + "-restore", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        for (boolean clear : new boolean[]{false, true}) {
            var name = label + (clear ? "-cleared" : "-loaded");
            if (clear) steps.add(new Step(name + "-hold", () -> RefinedShortcuts.Classic.clear(true),
                    () -> true, 7, () -> RefinedShortcuts.Classic.clear(false)));
            steps.add(new Step(name, () -> {}, () -> mc.player.containerMenu.getCarried().isEmpty()
                    && RefinedShortcuts.Classic.matrix(mc.player.containerMenu, pattern, clear)
                    && RefinedFixture.active(containerScreen(), clear && !pattern), 7, () -> capture(name, id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(RefinedShortcuts.Classic.verified(p,
                    origin, Client.level(p), p.containerMenu, pattern, clear), "Wrong matrix state at " + name)),
                    () -> pending.isDone(), 5, () -> {}));
        }
    }

    private void refinedCloses(String id) {
        for (var mode : RefinedShortcuts.Close.values()) {
            var name = mode.label;
            steps.add(new Step(name + "-config", mode::configure, () -> RefinedFixture.active(containerScreen(),
                    mode.fromNetwork()), 5, () -> {}));
            if (mode != RefinedShortcuts.Close.STORE_X) {
                if (mode.fromNetwork()) steps.add(new Step(name + "-hover", () -> Client.hover(mc, containerScreen(), 15, 27),
                        () -> true, 5, () -> {}));
                steps.add(new Step(name + "-pickup", () -> {
                    if (mode.fromNetwork()) Client.click(containerScreen(), 15, 27);
                    else Client.click(containerScreen(), playerSource(RefinedShortcuts.Close.inventorySource(mc.player)));
                }, () -> RefinedShortcuts.stack(mc.player.containerMenu.getCarried()), 5, () -> {}));
                steps.add(new Step(name + "-place", () -> Client.click(containerScreen(), RefinedGear.matrix(mc.player.containerMenu)),
                        () -> mc.player.containerMenu.getCarried().isEmpty()
                                && RefinedShortcuts.stack(RefinedGear.matrix(mc.player.containerMenu).getItem()), 7, () -> {}));
            }
            close(name, false, () -> {
                if (mode.escape()) Client.escape(containerScreen());
                else containerScreen().onClose();
            });
            steps.add(new Step(name + "-server", () -> server(p -> require(mode.retained(p, Client.level(p), origin),
                    "Wrong matrix destination at " + name)), () -> pending.isDone(), 5, () -> {}));
            steps.add(new Step(name, () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND,
                    RefinedFixture.blockHit("rs-crafting_grid", origin)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?>
                    && mode.reopened(containerScreen()), 8, () -> capture(name, id)));
        }
        steps.add(new Step("rs-close-reset", RefinedShortcuts.Close::restore, () -> true, 2, () -> {}));
    }

    private void autocrafterName(String label, String id) {
        var probe = new RefinedCrafterName();
        for (boolean save : new boolean[]{false, true}) {
            var name = label + (save ? "-saved" : "-cancel");
            steps.add(new Step(name + "-edit", () -> {
                var button = probe.edit(containerScreen());
                Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
            }, () -> probe.editing(containerScreen()), 5, () -> {}));
            steps.add(new Step(name + "-type", () -> probe.type(containerScreen(), containerScreen(), plan.minecraft, save),
                    () -> probe.editing(containerScreen()), 5, () -> {
                        if (!save) capture(label + "-draft", id);
                    }));
            steps.add(new Step(name, () -> probe.finish(containerScreen(), plan.minecraft, save),
                    () -> probe.displayed(containerScreen(), save), 8, () -> capture(name, id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    probe.authoritative(Client.level(p).getBlockEntity(origin), save) && p.containerMenu.getCarried().isEmpty(),
                    "Autocrafter name or cursor mismatch at " + name)), () -> pending.isDone(), 4, () -> {}));
        }
    }

    private void stepName(String id) {
        steps.add(new Step("rs-step-edit", () -> {
            var button = StepCrafterFixture.editButton(containerScreen());
            Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }, () -> StepCrafterFixture.editing(containerScreen()), 5, () -> capture("rs-step-edit", id)));
        steps.add(new Step("rs-step-name", () -> StepCrafterFixture.rename(containerScreen(), containerScreen(), plan.minecraft),
                () -> StepCrafterFixture.renamed(containerScreen()), 8, () -> capture("rs-step-name", id)));
        steps.add(new Step("rs-step-name-server", () -> server(p -> require(
                StepCrafterFixture.savedName(Client.level(p).getBlockEntity(origin)), "Step Crafter lost its name")),
                () -> true, 4, () -> {}));
    }

    private void captureMenuDialog(String name, String id) {
        var owner = mc.player.containerMenu;
        frames.put(name, new Frame(id, Client.screen(mc).getClass().getName(), BuiltInRegistries.MENU.getKey(owner.getType()).toString(),
                owner.slots.size(), mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void refinedCard(String label, String id) {
        var card = new RefinedCard();
        for (boolean changed : new boolean[] {true, false}) {
            String edit = label + (changed ? "-edited" : "-reset");
            String reopen = label + (changed ? "-saved" : "-restored");
            steps.add(new Step(edit, () -> card.edit(containerScreen(), !changed, button ->
                    Client.clickAbsolute(containerScreen(), button.getX() + 4, button.getY() + 4)),
                    () -> card.matches(containerScreen(), changed), 6, () -> capture(edit, id)));
            checkRefinedCard(edit, card, changed);
            close(edit, false);
            steps.add(new Step(reopen, () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                            && view.getMenu() == mc.player.containerMenu && card.matches(view, changed),
                    10, () -> capture(reopen, id)));
            checkRefinedCard(reopen, card, changed);
        }
    }

    private void checkRefinedCard(String name, RefinedCard card, boolean changed) {
        steps.add(new Step(name + "-server", () -> server(p -> require(card.stored(p.getMainHandItem(), changed)
                && p.containerMenu.getCarried().isEmpty() && p.inventoryMenu.getCarried().isEmpty(),
                "Unexpected card values after " + name)), () -> pending.isDone(), 4, () -> {}));
    }

    private void refinedPreview(String id) {
        steps.add(new Step("rs-preview-output", () -> {}, () -> RefinedFixture.active(containerScreen(), true), 8, () -> {}));
        steps.add(new Step("rs-preview-point", () -> Client.hover(mc, containerScreen(), 15, 27), () -> true, 6, () -> {}));
        var preview = new RefinedGridPreview(plan.minecraft, () -> Client.screen(mc));
        preview.add(
                (label, start, ready, verify, ticks) -> steps.add(new Step(label, start, ready, ticks, verify)),
                () -> mc.player.containerMenu, () -> Client.click(containerScreen(), 15, 27),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && RefinedFixture.active(view, true),
                label -> captureMenuDialog(label, id));
        steps.add(new Step("rs-preview-authority", () -> server(p -> require(p.containerMenu.getCarried().isEmpty()
                        && RefinedFixture.stored(Client.level(p), origin, 0), "Preview changed storage")), () -> true, 4, () -> {}));
        steps.add(new Step("rs-job-log", () -> server(p -> RefinedGridPreview.supply(p, Client.level(p), origin)),
                () -> RefinedGridPreview.slot(mc.player.containerMenu, false) >= 0, 6, () -> {}));
        var x = new int[1];
        steps.add(new Step("rs-job-point", () -> {
            x[0] = 15 + 18 * RefinedGridPreview.slot(mc.player.containerMenu, false);
            Client.hover(mc, containerScreen(), x[0], 27);
        }, () -> true, 6, () -> {}));
        steps.add(new Step("rs-job-ready", () -> preview.open(mc.player.containerMenu,
                () -> Client.click(containerScreen(), x[0], 27)), preview::ready, 8, () -> captureMenuDialog("rs-job-ready", id)));
        steps.add(new Step("rs-job-output", preview::start, () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && view.getMenu() == mc.player.containerMenu && RefinedGridPreview.slot(view.getMenu(), true) == 0,
                8, () -> capture("rs-job-output", id)));
        refinedJobState(false);
        preview.pins((label, start, ready, verify, ticks) -> steps.add(new Step(label, start, ready, ticks, verify)),
                this::containerScreen, () -> new double[]{(int) screenField(containerScreen(), "leftPos") + 15,
                        (int) screenField(containerScreen(), "topPos") + 27},
                over -> Client.hover(mc, containerScreen(), over ? 15 : 86, over ? 27 : 89),
                label -> capture(label, id));
        steps.add(new Step("rs-job-take-point", () -> Client.hover(mc, containerScreen(), 15, 27), () -> true, 6, () -> {}));
        steps.add(new Step("rs-job-take", () -> Client.click(containerScreen(), 15, 27),
                () -> mc.player.containerMenu.getCarried().is(Items.OAK_PLANKS)
                        && mc.player.containerMenu.getCarried().getCount() == 4, 5, () -> {}));
        // RS chooses a craftable resource from the last rendered hover. Move off
        // the now-empty craftable planks cell before placing the stack.
        steps.add(new Step("rs-job-store-point", () -> {
            var slot = playerSource(10);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }, () -> screenField(containerScreen(), "hoveredSlot") == playerSource(10), 5, () -> {}));
        steps.add(new Step("rs-job-delivered", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(10).is(Items.OAK_PLANKS),
                6, () -> capture("rs-job-delivered", id)));
        refinedJobState(true);
    }

    private void refinedJobState(boolean withdrawn) {
        String label = withdrawn ? "rs-job-delivered" : "rs-job-output";
        steps.add(new Step(label + "-server", () -> server(p -> require(
                RefinedGridPreview.delivered(p, Client.level(p), origin, withdrawn), "Grid item mismatch at " + label)),
                () -> pending.isDone(), 4, () -> {}));
    }

    private void stepPreview(String id) {
        steps.add(new Step("rs-step-output", () -> {}, () -> RefinedFixture.active(containerScreen(), true),
                6, () -> capture("rs-step-output", id)));
        stepOrder(id, "rs-step-batch", StepCrafterFixture.BATCH);
        steps.add(new Step("rs-step-log", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Items.OAK_LOG), 5, () -> {}));
        steps.add(new Step("rs-step-supply", () -> Client.hover(mc, containerScreen(), 15, 27), () -> true, 4, () -> {}));
        steps.add(new Step("rs-step-crafted", () -> Client.click(containerScreen(), 15, 27),
                () -> mc.player.containerMenu.getCarried().isEmpty() && StepCrafterFixture.completed(mc.player.containerMenu),
                12, () -> capture("rs-step-crafted", id)));
        steps.add(new Step("rs-step-crafted-server", () -> server(p -> require(
                StepCrafterFixture.delivered(p, Client.level(p), origin, false), "Step batch did not finish")),
                () -> true, 4, () -> {}));
        steps.add(new Step("rs-step-take", () -> Client.click(containerScreen(), 15, 27),
                () -> StepCrafterFixture.planks(mc.player.containerMenu.getCarried()), 5, () -> {}));
        steps.add(new Step("rs-step-store", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && StepCrafterFixture.planks(playerSource(9).getItem()),
                5, () -> capture("rs-step-delivered", id)));
        steps.add(new Step("rs-step-delivered-server", () -> server(p -> require(
                StepCrafterFixture.delivered(p, Client.level(p), origin, true), "Step output not in player inventory")),
                () -> true, 4, () -> {}));
        stepOrder(id, "rs-step", StepCrafterFixture.REQUEST);
    }

    private void stepOrder(String id, String prefix, int amount) {
        steps.add(new Step(prefix + "-point", () -> Client.hover(mc, containerScreen(), 15, 27), () -> true, 6, () -> {}));
        steps.add(new Step(prefix + "-request", () -> StepCrafterFixture.request(() -> Client.click(containerScreen(), 15, 27)),
                () -> StepCrafterFixture.preview(Client.screen(mc)), 5, () -> {}));
        steps.add(new Step(prefix + "-preview", () -> StepCrafterFixture.amount(Client.screen(mc), plan.minecraft, amount,
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)), () -> StepCrafterFixture.preview(Client.screen(mc)),
                5, () -> captureMenuDialog(prefix + "-preview", id)));
        steps.add(new Step(prefix + "-start", () -> StepCrafterFixture.start(Client.screen(mc),
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && view.getMenu() == mc.player.containerMenu && RefinedFixture.active(view, true), 12, () -> {}));
        steps.add(new Step(prefix + "-queued", () -> server(p -> require(StepCrafterFixture.queued(Client.level(p), origin, amount),
                "Step request did not reach the machine")), () -> true, 4, () -> {}));
    }

    private void stepRestart() {
        var save = new java.util.concurrent.atomic.AtomicReference<org.siu.fixture.WorldRestart>();
        steps.add(new Step("rs-step-before-restart", () -> {
            save.set(org.siu.fixture.WorldRestart.remember(mc));
            server(p -> require(StepCrafterFixture.restartState(p, Client.level(p), origin, "before"),
                    "Step request missing before disconnect"));
        }, () -> StepCrafterFixture.planks(mc.player.getInventory().getItem(9)), 5, () -> {}));
        steps.add(new Step("rs-step-disconnect", () -> save.get().disconnect(mc, plan.minecraft, "Step restart"),
                () -> mc.player == null && mc.level == null && mc.getSingleplayerServer() == null, 20, () -> {}));
        steps.add(new Step("rs-step-disk", () -> StepCrafterFixture.inspectSaved(save.get(), origin), () -> true, 0, () -> {}));
        steps.add(new Step("rs-step-load-save", () -> save.get().reopen(mc, plan.minecraft),
                () -> mc.player != null && mc.level != null && mc.getSingleplayerServer() != null, 40, () -> {}));
        steps.add(new Step("rs-step-rejoin", () -> Client.screen(mc, null),
                () -> Client.screen(mc) == null && !Client.overlay(mc) && mc.level.getBlockEntity(origin.south().west()) != null
                        && StepCrafterFixture.planks(mc.player.getInventory().getItem(9)), 15, () -> {}));
        steps.add(new Step("rs-step-restored-server", () -> server(p -> require(save.get().owner().equals(p.getUUID())
                && StepCrafterFixture.restartState(p, Client.level(p), origin, "after"),
                "Step request missing after reconnect")), () -> true, 5, () -> {}));
    }

    private void stepCancel(String id) {
        steps.add(new Step("rs-step-task", () -> {}, () -> StepCrafterFixture.monitor(mc.player.containerMenu, true),
                7, () -> capture("rs-step-task", id)));
        steps.add(new Step("rs-step-cancel", () -> {
            var button = StepCrafterFixture.cancel(containerScreen());
            Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
        }, () -> StepCrafterFixture.monitor(mc.player.containerMenu, false), 8, () -> capture("rs-step-cancel", id)));
        steps.add(new Step("rs-step-cancel-server", () -> server(p -> require(StepCrafterFixture.queued(Client.level(p), origin, 0),
                "Step task was not cancelled")), () -> true, 4, () -> {}));
    }

    private void stepEditor(String id, StepCrafterFixture.Device device) {
        var prefix = device.prefix;
        Runnable source = () -> Client.click(containerScreen(), playerSource(9));
        Runnable hover = () -> {
            var menu = mc.player.containerMenu;
            var filter = menu.getSlot(StepCrafterFixture.index(menu));
            Client.hover(mc, containerScreen(), filter.x + 8, filter.y + 8);
        };
        Runnable filter = () -> {
            var menu = mc.player.containerMenu;
            Client.click(containerScreen(), menu.getSlot(StepCrafterFixture.index(menu)));
        };
        steps.add(new Step(prefix + "-pick", source, () -> mc.player.containerMenu.getCarried().getCount() == device.count, 5, () -> {}));
        steps.add(new Step(prefix + "-hover", hover, () -> true, 5, () -> {}));
        steps.add(new Step(prefix + "-filter", filter, () -> StepCrafterFixture.template(mc.player.containerMenu, device)
                && mc.player.containerMenu.getCarried().getCount() == device.remaining(), 6, () -> capture(prefix + "-filter", id)));
        if (device == StepCrafterFixture.Device.REQUESTER)
            steps.add(new Step(prefix + "-return", source, () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        steps.add(new Step(prefix + "-focus", hover, () -> true, 5, () -> {}));
        steps.add(new Step(prefix + "-open", () -> device.open(filter), () -> StepCrafterFixture.editor(Client.screen(mc)), 6, () -> {}));
        steps.add(new Step(prefix + "-editor", () -> StepCrafterFixture.edit(Client.screen(mc), plan.minecraft, device,
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)), () -> StepCrafterFixture.editor(Client.screen(mc)),
                5, () -> captureMenuDialog(prefix + "-editor", id)));
        steps.add(new Step(prefix + "-confirm", () -> StepCrafterFixture.confirm(Client.screen(mc),
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)), () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                && view.getMenu() == mc.player.containerMenu && StepCrafterFixture.configured(view.getMenu(), device),
                8, () -> capture(prefix + "-confirm", id)));
        steps.add(new Step(prefix + "-tooltip", hover, () -> StepCrafterFixture.configured(mc.player.containerMenu, device),
                8, () -> capture(prefix + "-tooltip", id)));
        steps.add(new Step(prefix + "-server", () -> server(p -> require(StepCrafterFixture.stored(p, p.containerMenu, device),
                "Step editor changed the carried stock or thresholds")), () -> true, 4, () -> {}));
    }

    private void refinedFilter(String label, String id) {
        boolean chemical = label.startsWith("rs-chemical-");
        int index = RefinedFixture.filterIndex(label);
        for (boolean set : new boolean[] {true, false}) {
            String name = label + (set ? "-filter" : "-clear");
            int count = set ? (chemical ? 1 : 32) : 0;
            steps.add(new Step(name + "-cursor", () -> Client.click(containerScreen(), playerSource(9)),
                    () -> mc.player.containerMenu.getCarried().getCount() == count, 5, () -> {}));
            // AbstractBaseScreen routes resource clicks by the last rendered hoveredSlot.
            steps.add(new Step(name + "-hover", () -> {
                var slot = mc.player.containerMenu.getSlot(index);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> true, 5, () -> {
                if (chemical && !set) capture(label + "-hydrogen", id);
            }));
            steps.add(new Step(name, () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(index)),
                    () -> (chemical ? RefinedChemical.filter(mc.player.containerMenu, set)
                            : RefinedFixture.filter(mc.player.containerMenu, label, set))
                            && mc.player.containerMenu.getCarried().getCount() == count, 8, () -> capture(name, id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    chemical ? RefinedChemical.valid(p, Client.level(p), origin, p.containerMenu, p.containerMenu.getCarried(), set)
                            : RefinedFixture.filter(p.containerMenu, label, set)
                            && RefinedFixture.filterCustody(p, p.containerMenu.getCarried(), set), "Filter mismatch at " + name)),
                    () -> pending.isDone(), 3, () -> {}));
        }
    }

    private void refinedGrid(String id, RefinedGear.Power power) {
        String label = power == null ? "rs-grid" : power.label();
        boolean active = power == null || !power.empty();
        steps.add(new Step(label + (active ? "-active" : "-inactive"), () -> {},
                () -> RefinedFixture.active(containerScreen(), false, active),
                6, () -> {}));
        steps.add(new Step(label + "-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 32, 5, () -> {}));
        for (boolean deposit : new boolean[] {true, false}) {
            if (!deposit && !active) break;
            String name = label + (deposit ? "-deposit" : "-extract");
            int cursor = active && deposit ? 0 : 32;
            steps.add(new Step(name + "-hover", () -> Client.hover(mc, containerScreen(), 15, 27),
                    () -> true, 5, () -> {}));
            steps.add(new Step(name, () -> Client.click(containerScreen(), 15, 27),
                    () -> mc.player.containerMenu.getCarried().getCount() == cursor
                            && RefinedFixture.active(containerScreen(), active && deposit, active),
                    8, () -> capture(name, id)));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    (power == null ? RefinedFixture.stored(Client.level(p), origin, deposit ? 32 : 0)
                            : power.transferred(p, Client.level(p), deposit) && p.getMainHandItem().isEmpty())
                            && p.containerMenu.getCarried().getCount() == cursor
                            && p.getInventory().getItem(9).isEmpty(), "Network mismatch at " + name)),
                    () -> true, 3, () -> {}));
            if (deposit && (plan.scenario.equals("refined") || plan.scenario.equals("rsclassic"))) gridGestures(id);
        }
        steps.add(new Step(label + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(9).getCount() == 32,
                5, () -> {}));
        if (plan.scenario.equals("refined")) gridLoad(id);
    }

    private void flowSnapshots(String id) {
        steps.add(new Step("rs-flow-stock", () -> server(p -> RefinedAnalytics.stock(p, Client.level(p), origin, true)),
                () -> pending.isDone(), 24, () -> {}));
        for (var action : RefinedAnalytics.values()) {
            steps.add(new Step(action.label + "-hover", () -> {
                var view = containerScreen();
                var target = action.target(view);
                pointer(mc, view, target[0], target[1]);
            }, () -> true, 5, () -> {}));
            steps.add(new Step(action.label + "-input", () -> {
                var target = action.target(containerScreen());
                action.input(containerScreen(), plan.minecraft, target[0], target[1]);
            }, () -> action.ready(containerScreen()) && mc.player.containerMenu.getCarried().isEmpty(), 8, () -> {}));
            steps.add(new Step(action.label, () -> Client.hover(mc, containerScreen(), 60, 7),
                    () -> action.ready(containerScreen()), 5, () -> capture(action.label, id)));
        }
        steps.add(new Step("rs-flow-server", () -> server(p -> RefinedAnalytics.stock(p, Client.level(p), origin, false)),
                () -> pending.isDone(), 5, () -> {}));
    }

    private void networkEnergizer(String id) {
        steps.add(new Step("rs-energy-ready", () -> {},
                () -> RefinedAnalytics.energy(containerScreen(), "IGNORE", plan.minecraft), 5, () -> {}));
        for (boolean active : List.of(false, true)) {
            String name = active ? "rs-energy-low" : "rs-energy-high";
            steps.add(new Step(name + "-switch", () -> {
                var button = RefinedAnalytics.control(containerScreen(), "RedstoneModeSideButtonWidget");
                Client.clickAbsolute(containerScreen(), button.getX() + button.getWidth() / 2, button.getY() + button.getHeight() / 2);
            }, () -> RefinedAnalytics.energy(containerScreen(), active ? "LOW" : "HIGH", plan.minecraft), 8, () -> {}));
            steps.add(new Step(name, () -> Client.hover(mc, containerScreen(), 88, 53),
                    () -> true, 10, () -> {
                        capture(name, id);
                        server(p -> require(RefinedAnalytics.serverEnergy(Client.level(p), origin, p.containerMenu,
                                        active ? "LOW" : "HIGH", plan.minecraft),
                                "Network Energizer state mismatch at " + name));
                    }));
        }
    }

    private void gridLoad(String id) {
        var burst = new RefinedBurst();
        int[] point = new int[2];
        steps.add(new Step("rs-grid-load-hover", () -> {
            var owner = containerScreen();
            point[0] = (int) screenField(owner, "leftPos") + 15;
            point[1] = (int) screenField(owner, "topPos") + 27;
            pointer(mc, owner, point[0], point[1]);
        }, () -> true, 5, () -> {}));
        for (var action : RefinedBurst.Action.values()) {
            var label = action.label();
            steps.add(new Step(label, () -> {
                if (action.storage()) server(p -> burst.update(action, p, Client.level(p), origin));
                else burst.input(action, containerScreen(), plan.minecraft, point[0], point[1]);
            }, () -> (!action.storage() || pending.isDone())
                    && burst.client(action, containerScreen(), mc.player.containerMenu.getCarried()),
                    12, () -> capture(label, id)));
            steps.add(new Step(label + "-authority", () -> server(p -> require(
                    burst.server(action, p, Client.level(p), origin, p.containerMenu.getCarried()),
                    "Loaded grid mismatch at " + label)), () -> pending.isDone(), 3, () -> {}));
        }
    }

    private void gridGestures(String id) {
        for (var gesture : RefinedGrid.actions(plan.minecraft)) {
            String frame = gesture.frame(plan.minecraft);
            int[] point = new int[2];
            steps.add(new Step(frame + "-hover", () -> {
                var owner = containerScreen();
                point[0] = (int) screenField(owner, "leftPos") + (gesture.playerSlot() ? playerSource(9).x + 8 : gesture.x());
                point[1] = (int) screenField(owner, "topPos") + (gesture.playerSlot() ? playerSource(9).y + 8 : gesture.y());
                pointer(mc, owner, point[0], point[1]);
            }, () -> true, 5, () -> {}));
            steps.add(new Step(frame, () -> gesture.perform(containerScreen(), plan.minecraft, point[0], point[1]),
                    () -> gesture.client(containerScreen(), mc.player.containerMenu.getCarried(), mc.player.getInventory().getItem(9)),
                    8, () -> capture(frame, id)));
            steps.add(new Step(frame + "-authority", () -> server(p -> require(
                    gesture.server(p, Client.level(p), origin, p.containerMenu.getCarried()),
                    "Incorrect grid, cursor or inventory after " + frame)), () -> pending.isDone(), 3, () -> {}));
        }
    }

    private void powahInteraction(PowahFixture.Action action, String id) {
        if (action == PowahFixture.Action.EXTEND) {
            long[] capacity = {0};
            steps.add(new Step(action.label + "-prepare", () -> server(p ->
                    capacity[0] = PowahFixture.extension(p, p.containerMenu)), () -> pending.isDone(), 4, () -> {}));
            steps.add(new Step(action.label, () -> {
                var owner = containerScreen();
                var slot = playerSource(9);
                HostedInput.shiftClick(owner, plan.minecraft, (int) screenField(owner, "leftPos") + slot.x + 8,
                        (int) screenField(owner, "topPos") + slot.y + 8);
            }, () -> mc.player.getInventory().getItem(9).isEmpty() && action.applied(mc.player.containerMenu),
                    12, () -> capture(action.label, id)));
            steps.add(new Step(action.label + "-authority", () -> server(p -> require(
                    action.validTransfer(p, Client.level(p), p.containerMenu, p.containerMenu.getCarried())
                            && PowahFixture.capacity(p.containerMenu) == capacity[0], "Wrong capacity after Shift-click")),
                    () -> pending.isDone(), 3, () -> {}));
            return;
        }
        if (plan.minecraft.equals("1.20.1") && action.bucket()) {
            steps.add(new Step(action.label + "-initial", () -> require(action.ready(mc.player.containerMenu),
                    "Generator already running before bucket use"), () -> true, 1, () -> {}));
            close(action.label + "-empty", false);
            steps.add(new Step(action.label + "-equip", () -> server(p -> PowahFixture.moveBucket(p, true)),
                    () -> mc.player.getMainHandItem().is(Client.item(action.item)), 5, () -> {}));
            steps.add(new Step(action.label + "-fill", () -> PowahFixture.useGenerator(mc, origin),
                    () -> mc.player.getMainHandItem().is(Items.BUCKET), 8, () -> {}));
            steps.add(new Step(action.label + "-store", () -> server(p -> PowahFixture.moveBucket(p, false)),
                    () -> mc.player.getMainHandItem().isEmpty() && mc.player.getInventory().getItem(9).is(Items.BUCKET),
                    5, () -> {}));
            steps.add(new Step(action.label, () -> PowahFixture.useGenerator(mc, origin),
                    () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                            && action.applied(view.getMenu()) && view.getMenu().getCarried().isEmpty(),
                    12, () -> capture(action.label, id)));
            steps.add(new Step(action.label + "-authority", () -> server(p -> require(action.applied(p.containerMenu)
                    && p.getInventory().getItem(9).is(Items.BUCKET) && p.containerMenu.getCarried().isEmpty(),
                    "Generator bucket mismatch for " + action.label)), () -> true, 3, () -> {}));
            return;
        }
        if (action.item != null) {
            steps.add(new Step(action.label + "-pickup", () -> {
                Slot source = containerScreen().getMenu().slots.stream()
                        .filter(s -> s.getItem().is(Client.item(action.item))).findFirst().orElseThrow();
                Client.click(containerScreen(), source);
            }, () -> mc.player.containerMenu.getCarried().is(Client.item(action.item)), 5, () -> {}));
        }
        steps.add(new Step(action.label, () -> {
            require(action.ready(mc.player.containerMenu), "Unexpected state before " + action.label);
            Client.click(containerScreen(), action.x, action.y);
        }, () -> action.applied(mc.player.containerMenu)
                && (action.bucket() ? mc.player.containerMenu.getCarried().is(Items.BUCKET)
                                     : mc.player.containerMenu.getCarried().isEmpty()), 12, () -> capture(action.label, id)));
        steps.add(new Step(action.label + "-authority", () -> server(p ->
                require(action == PowahFixture.Action.CARD
                        ? action.validTransfer(p, Client.level(p), p.containerMenu, p.containerMenu.getCarried())
                        : action.applied(p.containerMenu) && (action.bucket() ? p.containerMenu.getCarried().is(Items.BUCKET)
                        : p.containerMenu.getCarried().isEmpty()), "Server mismatch for " + action.label)),
                () -> true, 3, () -> {}));
        if (!action.bucket()) return;
        String phase = action.drainLabel();
        steps.add(new Step(action.label + "-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> {}));
        steps.add(new Step(phase + "-pickup", () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().is(action.filledBucket()), 5, () -> {}));
        steps.add(new Step(phase + "-fill", () -> Client.click(containerScreen(), action.x, action.y),
                () -> mc.player.containerMenu.getCarried().is(Items.BUCKET) && action.enoughToDrain(mc.player.containerMenu),
                8, () -> {}));
        steps.add(new Step(phase + "-extract", () -> Client.click(containerScreen(), action.x, action.y,
                com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT),
                () -> mc.player.containerMenu.getCarried().is(action.filledBucket()), 6, () -> {}));
        steps.add(new Step(phase, () -> Client.click(containerScreen(), playerSource(10)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(10).is(action.filledBucket()),
                6, () -> capture(phase, id)));
        steps.add(new Step(phase + "-authority", () -> server(p ->
                require(action.drained(p, p.containerMenu, p.containerMenu.getCarried()), "Server mismatch for " + phase)),
                () -> pending.isDone(), 3, () -> {}));
    }

    // Match InWorldGameplayHarness.hudPointerAt, including Minecraft versions without GLFW.
    static Object screenField(AbstractContainerScreen<?> screen, String name) {
        // The observer runs in named mappings. Fabric lacks Forge's container getters.
        try {
            var field = AbstractContainerScreen.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(screen);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect native " + name, failure);
        }
    }

    static void pointer(Minecraft mc, net.minecraft.client.gui.screens.Screen screen, int x, int y) {
        var window = mc.getWindow();
        try {
            var mouse = mc.mouseHandler;
            var px = mouse.getClass().getDeclaredField("xpos");
            var py = mouse.getClass().getDeclaredField("ypos");
            px.setAccessible(true);
            py.setAccessible(true);
            px.setDouble(mouse, (double) x * window.getScreenWidth() / window.getGuiScaledWidth());
            py.setDouble(mouse, (double) y * window.getScreenHeight() / window.getGuiScaledHeight());
            screen.mouseMoved(x, y);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot move the native cursor", failure);
        }
    }

    private void omniFluid(String id) {
        steps.add(new Step("ae2-omni-hold", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().is(Items.WATER_BUCKET), 8, () -> {}));
        for (var action : WirelessTerminalFixture.OmniFluid.values()) {
            steps.add(new Step(action.label, () -> {
                var cell = action.target(mc.player.containerMenu.slots);
                if (action == WirelessTerminalFixture.OmniFluid.DEPOSIT)
                    Client.click(containerScreen(), cell.x + 8, cell.y + 8, com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT);
                else Client.click(containerScreen(), cell);
            }, () -> action.applied(mc.player.containerMenu.slots, mc.player.containerMenu.getCarried()),
                    10, () -> capture(action.label, id)));
            steps.add(new Step(action.label + "-authority", () -> server(p -> require(
                    action.stored(p, p.containerMenu.getCarried()), "Wrong cell or cursor after " + action.label)), () -> true, 3, () -> {}));
        }
        steps.add(new Step("ae2-omni-stow", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(9).is(Items.WATER_BUCKET),
                8, () -> {}));
    }

    private void wornTerminal() {
        String id = UniversalTerminalFixture.ITEM;
        steps.add(new Step("ae2-worn-equip", () -> server(p -> UniversalTerminalFixture.equip(
                mc.getSingleplayerServer(), p, origin, plan.minecraft, Client::item)),
                () -> UniversalTerminalFixture.worn(mc.player), 10, () -> {}));
        // WTLib 26.2.0-beta only searches vanilla inventory. Prove the native miss first,
        // then use the exact same stack in hand for original artwork and transaction captures.
        boolean inventoryOnly = plan.minecraft.equals("26.2");
        if (inventoryOnly) {
            steps.add(new Step("ae2-worn-native-miss", () -> UniversalTerminalFixture.hotkey(plan.minecraft),
                    () -> true, 20, () -> require(mc.player.containerMenu == mc.player.inventoryMenu
                            && UniversalTerminalFixture.worn(mc.player), "Native WTLib now opens from Curios")));
            steps.add(new Step("ae2-worn-native-hand", () -> server(p -> {
                require(p.containerMenu == p.inventoryMenu && UniversalTerminalFixture.worn(p),
                        "Original hotkey found an equipped terminal");
                UniversalTerminalFixture.exchange(p);
            }), () -> mc.player.getMainHandItem().is(Client.item(id)), 6, () -> {}));
        }
        steps.add(new Step("ae2-worn-open", () -> UniversalTerminalFixture.hotkey(plan.minecraft),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu
                        && UniversalTerminalFixture.Switch.CRAFT.ready(view, inventoryOnly
                                ? mc.player.getMainHandItem() : UniversalTerminalFixture.equipped(mc.player)),
                10, () -> capture("ae2-worn-open", id)));
        wirelessStock(id);
        terminalActions("ae2-worn", id);
        boolean legacy = plan.minecraft.equals("1.20.1");
        steps.add(new Step("ae2-worn-unplug", () -> server(p -> AeNetworkFixture.breakRadio(mc.getSingleplayerServer(), origin)),
                () -> legacy ? mc.player.containerMenu == mc.player.inventoryMenu
                        : mc.player.containerMenu != mc.player.inventoryMenu && AeNetworkFixture.offline(mc.player.containerMenu),
                10, () -> {}));
        if (legacy) {
            steps.add(new Step("ae2-worn-released", () -> server(p -> require(
                    p.containerMenu == p.inventoryMenu && p.containerMenu.getCarried().isEmpty()
                            && UniversalTerminalFixture.worn(p) && AeNetworkFixture.retainedStock(mc.getSingleplayerServer(), origin),
                    "Disconnected equipped terminal retained its menu or lost stock")), () -> true, 5, () -> {}));
        } else {
            steps.add(new Step("ae2-worn-offline", () -> Client.click(containerScreen(),
                    WirelessTerminalFixture.firstCell(mc.player.containerMenu.slots)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && AeNetworkFixture.offline(mc.player.containerMenu),
                    5, () -> {
                        capture("ae2-worn-offline", id);
                        server(p -> require(AeNetworkFixture.offline(p.containerMenu) && p.containerMenu.getCarried().isEmpty()
                                && (inventoryOnly ? p.getMainHandItem().is(Client.item(id)) : UniversalTerminalFixture.worn(p))
                                && AeNetworkFixture.retainedStock(mc.getSingleplayerServer(), origin),
                                "Disconnected equipped terminal moved items"));
                    }));
            close("ae2-worn-offline", false);
        }
        if (!inventoryOnly) steps.add(new Step("ae2-worn-unequip", () -> server(UniversalTerminalFixture::exchange),
                () -> mc.player.getMainHandItem().is(Client.item(id)), 6, () -> {}));
    }

    private void remoteTerminal() {
        String id = AeCardFixture.ITEM;
        steps.add(new Step("ae2-radio-nether", () -> server(p -> AeNetworkFixture.travel(
                mc.getSingleplayerServer(), p, origin, Client.item(id))),
                () -> mc.level != null && mc.level.dimension().equals(net.minecraft.world.level.Level.NETHER)
                        && mc.player != null && mc.player.getMainHandItem().is(Client.item(id))
                        && Client.screen(mc) == null && !Client.overlay(mc), 20, () -> {}));
        steps.add(new Step("ae2-radio-open", () -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                        && view.getMenu() == mc.player.containerMenu && mc.player.containerMenu != mc.player.inventoryMenu,
                8, () -> {}));
        wirelessStock(id);
        boolean legacy = plan.minecraft.equals("1.20.1");
        steps.add(new Step("ae2-radio-disconnect", () -> server(p ->
                AeNetworkFixture.breakRadio(mc.getSingleplayerServer(), origin)),
                () -> legacy ? Client.screen(mc) == null && mc.player.containerMenu == mc.player.inventoryMenu
                        : mc.player.containerMenu != mc.player.inventoryMenu && AeNetworkFixture.offline(mc.player.containerMenu),
                10, () -> {}));
        if (!legacy) {
            steps.add(new Step("ae2-radio-offline", () -> Client.click(containerScreen(),
                    WirelessTerminalFixture.firstCell(mc.player.containerMenu.slots)),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && AeNetworkFixture.offline(mc.player.containerMenu),
                    5, () -> {
                        capture("ae2-radio-offline", id);
                        server(p -> require(AeNetworkFixture.offline(p.containerMenu) && p.containerMenu.getCarried().isEmpty()
                                && AeNetworkFixture.retainedStock(mc.getSingleplayerServer(), origin),
                                "Disconnected terminal allowed a withdrawal"));
                    }));
            close("ae2-radio-offline", false);
        }
        steps.add(new Step("ae2-radio-return", () -> server(p -> require(
                AeNetworkFixture.returnHome(mc.getSingleplayerServer(), p, origin, Client.item(id)),
                "Unbalanced inventory or terminal still active after removing the access point")),
                () -> mc.level != null && mc.level.dimension().equals(net.minecraft.world.level.Level.OVERWORLD)
                        && mc.player != null && mc.player.getMainHandItem().is(Client.item(id))
                        && Client.screen(mc) == null && !Client.overlay(mc), 18, () -> {}));
    }

    private void wirelessStock(String id) {
        boolean portable = id.equals(WirelessTerminalFixture.OMNI);
        String prefix = portable ? "ae2-omni-" : "ae2-wt-";
        steps.add(new Step(prefix + "stock", () -> {}, () -> WirelessTerminalFixture.transferState(
                WirelessTerminalFixture.firstCell(mc.player.containerMenu.slots), mc.player.containerMenu.getCarried(), false),
                5, () -> {}));
        for (boolean withdrawn : List.of(true, false)) {
            String label = prefix + (withdrawn ? "withdraw" : "deposit");
            steps.add(new Step(label, () -> Client.click(containerScreen(),
                    WirelessTerminalFixture.firstCell(mc.player.containerMenu.slots)),
                    () -> WirelessTerminalFixture.transferState(WirelessTerminalFixture.firstCell(mc.player.containerMenu.slots),
                            mc.player.containerMenu.getCarried(), withdrawn), 10, () -> capture(label, id)));
            steps.add(new Step(label + "-authority", () -> server(p -> {
                var held = p.containerMenu.getCarried();
                require(withdrawn ? held.is(Items.IRON_INGOT) && held.getCount() == WirelessTerminalFixture.STOCK
                        : held.isEmpty(), "Wrong server cursor after " + label);
                int expected = withdrawn ? 0 : WirelessTerminalFixture.STOCK;
                require(portable ? WirelessTerminalFixture.portableStock(p.getMainHandItem(), expected)
                        : WirelessTerminalFixture.serverStock(mc.getSingleplayerServer(), origin, expected),
                        "Wrong cell balance after " + label);
            }), () -> true, 3, () -> {}));
        }
    }

    private void energySelect(String name, int index) {
        steps.add(new Step(name + "-select-" + index, () -> Client.click(containerScreen(), 102, 22),
                () -> EnergizedFixture.Crafter.selected(mc.player.containerMenu, index)
                        && mc.player.containerMenu.getCarried().isEmpty(), 6, () -> {}));
    }

    private void rfTransfer(String owner, String id) {
        if (!loaded.containsKey("jei")) return;
        String name = owner + "-jei";
        steps.add(new Step(name + "-open", () -> NativeJei.show(new ItemStack(Items.IRON_BLOCK)),
                () -> NativeJei.open(Client.screen(mc)), 12, () -> {}));
        steps.add(new Step(name, () -> NativeJei.hover(mc), () -> NativeJei.open(Client.screen(mc)), 8,
                () -> captureMenuDialog(name, id)));
        steps.add(new Step(name + "-preview", () -> NativeJei.click(mc),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view && view.getMenu() == mc.player.containerMenu
                        && RfStorage.ironPattern(view.getMenu()), 12, () -> capture(name + "-preview", id)));
        steps.add(new Step(name + "-server", () -> server(p -> require(RfStorage.ironPattern(p.containerMenu)
                && p.getInventory().countItem(Items.IRON_INGOT) == 0 && p.getInventory().countItem(Items.IRON_BLOCK) == 0
                && p.containerMenu.getCarried().isEmpty(), "Invalid RFTools Storage pattern in " + owner)),
                () -> true, 5, () -> {}));
        steps.add(new Step(name + "-clear", () -> {
            var output = RfStorage.output(mc.player.containerMenu);
            Client.click(containerScreen(), output.x + 8, output.y + 8, 1);
        }, () -> RfStorage.cleared(mc.player, mc.player.containerMenu), 10, () -> capture(name + "-cleared", id)));
        steps.add(new Step(name + "-clear-server", () -> server(p -> require(RfStorage.cleared(p, p.containerMenu),
                "RFTools right-click failed to clear pattern in " + owner)), () -> true, 5, () -> {}));
    }

    private void energyTransfer(String machine, String id) {
        int patterns = EnergizedFixture.Crafter.patterns(machine);
        if (patterns > 1) energySelect(machine, 1);
        String name = machine + "-jei";
        steps.add(new Step(name + "-open", () -> NativeJei.show(new ItemStack(Items.EMERALD_BLOCK)),
                () -> NativeJei.open(Client.screen(mc)), 12, () -> {}));
        steps.add(new Step(name, () -> NativeJei.hover(mc), () -> NativeJei.open(Client.screen(mc)),
                8, () -> captureMenuDialog(name, id)));
        steps.add(new Step(name + "-preview", () -> NativeJei.click(mc),
                () -> Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                        && screen.getMenu() == mc.player.containerMenu && EnergizedFixture.Crafter.emeraldPattern(screen.getMenu()),
                12, () -> capture(name + "-preview", id)));
        steps.add(new Step(name + "-server", () -> server(p -> require(EnergizedFixture.Crafter.transferred(p.containerMenu, patterns)
                && EnergizedFixture.Crafter.log(p.getInventory().getItem(9)) && p.containerMenu.getCarried().isEmpty(),
                "JEI changed the wrong pattern or inventory")), () -> true, 6, () -> {}));
        for (int i = 2; i <= patterns; i++) energySelect(machine, i % patterns);
    }

    private void energyPattern(String name, String id) {
        var pattern = new EnergizedFixture.Crafter();
        Slot[] source = new Slot[1];
        steps.add(new Step(name + "-log", () -> server(p -> {
            p.getInventory().setItem(9, new ItemStack(Items.OAK_LOG));
            p.containerMenu.broadcastFullState();
        }), () -> EnergizedFixture.Crafter.log(mc.player.getInventory().getItem(9)), 6, () -> {}));
        steps.add(new Step(name + "-log-pickup", () -> {
            source[0] = mc.player.containerMenu.slots.stream()
                    .filter(s -> s.container == mc.player.getInventory() && s.getContainerSlot() == 9).findFirst().orElseThrow();
            Client.click(containerScreen(), source[0]);
        }, () -> EnergizedFixture.Crafter.log(mc.player.containerMenu.getCarried()), 6, () -> {}));
        for (boolean cycle : List.of(false, true)) {
            String step = name + (cycle ? "-cycle" : "-pattern");
            if (cycle) steps.add(new Step(name + "-log-return", () -> Client.click(containerScreen(), source[0]),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && EnergizedFixture.Crafter.log(source[0].getItem()),
                    6, () -> {}));
            steps.add(new Step(step, () -> {
                if (cycle) Client.click(containerScreen(), 132, 22);
                else Client.click(containerScreen(), EnergizedFixture.Crafter.input(mc.player.containerMenu));
            }, () -> pattern.matches(mc.player.containerMenu, cycle)
                    && (cycle ? mc.player.containerMenu.getCarried().isEmpty()
                            : EnergizedFixture.Crafter.log(mc.player.containerMenu.getCarried())),
                    10, () -> capture(step, id)));
            steps.add(new Step(step + "-server", () -> server(p -> require(pattern.matches(p.containerMenu, cycle)
                    && EnergizedFixture.Crafter.log(cycle ? p.getInventory().getItem(9) : p.containerMenu.getCarried())
                    && (!cycle || p.containerMenu.getCarried().isEmpty()), "Server mismatch for " + step)),
                    () -> true, 3, () -> {}));
        }
    }

    private void energyLectern() {
        var book = Client.item(EnergizedFixture.BOOK);
        steps.add(new Step("energy-lectern-place", () -> server(p -> Client.level(p).setBlockAndUpdate(origin,
                net.minecraft.world.level.block.Blocks.LECTERN.defaultBlockState())),
                () -> EnergizedFixture.lectern(mc.level, origin, false), 8, () -> {}));
        Runnable use = () -> mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, HostedInput.hit(mc, origin));
        steps.add(new Step("energy-lectern-install", use, () -> mc.player.getMainHandItem().isEmpty()
                && EnergizedFixture.lectern(mc.level, origin, true), 8, () -> {}));
        steps.add(new Step("energy-lectern-open", use, () -> EnergizedFixture.page(Client.screen(mc), 0)
                && mc.player.containerMenu == mc.player.inventoryMenu, 10,
                () -> captureStandalone("energy-book-lectern", "minecraft:lectern")));
        steps.add(new Step("energy-lectern-turn", () -> EnergizedFixture.turn(Client.screen(mc), true,
                (x, y) -> Client.clickAbsolute(Client.screen(mc), x, y)),
                () -> EnergizedFixture.page(Client.screen(mc), 1), 14,
                () -> captureStandalone("energy-book-lectern-next", "minecraft:lectern")));
        steps.add(new Step("energy-lectern-take", () -> EnergizedFixture.takeBook(Client.screen(mc), plan.minecraft),
                () -> Client.screen(mc) == null && mc.player.getInventory().countItem(book) == 1
                        && EnergizedFixture.lectern(mc.level, origin, false), 8, () -> {}));
        steps.add(new Step("energy-lectern-verify", () -> server(p -> require(
                EnergizedFixture.taken(p, Client.level(p), origin, book), "Lectern failed to return exactly one guide")),
                () -> pending.isDone(), 5, () -> {}));
    }

    private void energyFurnace(String id) {
        steps.add(new Step("energy-furnace-charge", () -> server(p -> {
            EnergizedFixture.charge(p, p.containerMenu);
            p.containerMenu.broadcastFullState();
        }), () -> playerSource(9).getItem().is(Items.COBBLESTONE), 6, () -> {}));
        steps.add(new Step("energy-furnace-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().getCount() == 2, 6, () -> {}));
        steps.add(new Step("energy-furnace-start", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(36)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && EnergizedFixture.smelting(mc.player.containerMenu),
                5, () -> capture("energy-control-smelt", id)));
        steps.add(new Step("energy-furnace-result", () -> {}, () -> EnergizedFixture.smelted(mc.player.containerMenu),
                5, () -> capture("energy-control-stone", id)));
        steps.add(new Step("energy-furnace-paid", () -> server(p -> require(
                EnergizedFixture.consumed(p, p.containerMenu), "Wrong smelting cost or result")),
                () -> pending.isDone(), 4, () -> {}));
        steps.add(new Step("energy-furnace-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(37)),
                () -> mc.player.containerMenu.getCarried().getCount() == 2, 6, () -> {}));
        steps.add(new Step("energy-furnace-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && playerSource(9).getItem().is(Items.STONE), 6, () -> {}));
        steps.add(new Step("energy-furnace-verify", () -> server(p -> require(EnergizedFixture.collected(p, p.containerMenu)
                && p.containerMenu.getCarried().isEmpty(), "Smelted output or cursor mismatch")), () -> pending.isDone(), 4, () -> {}));
    }

    private void energyTank(String id, EnergizedFixture.Reservoir target) {
        var meters = target.meters;
        String prefix = target.prefix;
        steps.add(new Step(prefix + "-bucket", () -> server(p -> {
            require(target.initiallyEmpty(p.containerMenu), "Expected empty tank");
            p.getInventory().setItem(9, new ItemStack(target.bucket));
            p.containerMenu.broadcastFullState();
        }), () -> playerSource(9).getItem().is(target.bucket), 6, () -> {}));
        steps.add(new Step(prefix + "-bucket-pickup", () -> Client.click(containerScreen(), playerSource(9)),
                () -> target.fullBucket(mc.player.containerMenu.getCarried()), 6, () -> {}));
        Step returnBucket = new Step(prefix + "-bucket-return", () -> Client.click(containerScreen(), playerSource(9)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && target.fullBucket(playerSource(9).getItem()),
                6, () -> {});
        boolean creative = target == EnergizedFixture.Reservoir.CREATIVE;
        for (var meter : meters) for (boolean fill : List.of(true, false)) {
            if (creative && !fill) steps.add(returnBucket);
            String label = target.label(meter, fill);
            steps.add(new Step(label, () -> Client.click(containerScreen(), meter.originalX(), meter.originalY(),
                    fill || creative ? com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT
                                     : com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT),
                    () -> target.matches(mc.player.containerMenu, meter, fill, mc.player.containerMenu.getCarried()),
                    10, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    target.matches(p.containerMenu, meter, fill, p.containerMenu.getCarried())
                    && (!creative || fill || target.fullBucket(p.getInventory().getItem(9))), "Server mismatch for " + label)),
                    () -> true, 3, () -> {}));
        }
        if (!creative) steps.add(returnBucket);
    }

    private void reactionChamber(String id) {
        steps.add(new Step("reaction-seed", () -> server(p -> {
            require(ReactionChamberFixture.serverAmount(p.containerMenu, 0), "Expected two empty reaction tanks");
            p.getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
            p.containerMenu.broadcastFullState();
        }), () -> mc.player.containerMenu.slots.stream().anyMatch(s -> s.getItem().is(Items.WATER_BUCKET)), 6, () -> {}));
        steps.add(new Step("reaction-pickup", () -> {
            waterSlot = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Items.WATER_BUCKET))
                    .findFirst().orElseThrow();
            Client.click(containerScreen(), waterSlot);
        }, () -> mc.player.containerMenu.getCarried().is(Items.WATER_BUCKET), 6, () -> {}));
        for (boolean fill : List.of(true, false)) {
            String label = "ae2-reaction-" + (fill ? "filled" : "drained");
            int expected = fill ? 1000 : 0;
            var bucket = fill ? Items.BUCKET : Items.WATER_BUCKET;
            steps.add(new Step(label, () -> {
                var view = containerScreen();
                require(ReactionChamberFixture.hasGauges(view), "Missing reaction gauge");
                var gauge = ReactionChamberFixture.input(view);
                Client.clickAbsolute(view, gauge.getX() + gauge.getWidth() / 2, gauge.getY() + gauge.getHeight() / 2);
            }, () -> mc.player.containerMenu.getCarried().is(bucket)
                    && ReactionChamberFixture.clientAmount(containerScreen(), expected), 10, () -> capture(label, id)));
            steps.add(new Step(label + "-authority", () -> server(p -> {
                var carried = p.containerMenu.getCarried();
                require(carried.is(bucket) && carried.getCount() == 1
                        && ReactionChamberFixture.serverAmount(p.containerMenu, expected), "Server mismatch for " + label);
            }), () -> true, 3, () -> {}));
        }
        steps.add(new Step("reaction-return", () -> Client.click(containerScreen(), waterSlot),
                () -> mc.player.containerMenu.getCarried().isEmpty() && waterSlot.getItem().is(Items.WATER_BUCKET),
                6, () -> {
                    waterSlot = null;
                    server(p -> require(p.containerMenu.getCarried().isEmpty()
                            && p.getInventory().getItem(9).is(Items.WATER_BUCKET)
                            && p.getInventory().getItem(9).getCount() == 1, "Missing returned water bucket"));
                }));
    }

    private void oritechEquipment(String id) {
        Slot[] source = new Slot[1];
        steps.add(new Step("ori-helmet", () -> {
            source[0] = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Items.IRON_HELMET))
                    .findFirst().orElseThrow();
            Client.click(containerScreen(), source[0]);
        }, () -> mc.player.containerMenu.getCarried().is(Items.IRON_HELMET), 6, () -> {}));
        for (boolean equip : List.of(true, false)) {
            if (!equip && ReferenceLoader.FABRIC && plan.minecraft.equals("1.21.1")) {
                oritechFabricRemoval();
                return;
            }
            String name = equip ? "ori-equipped" : "ori-removed";
            steps.add(new Step(name, () -> Client.click(containerScreen(), OritechFixture.helmet(mc.player.containerMenu)),
                    () -> mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.IRON_HELMET) == equip
                            && mc.player.containerMenu.getCarried().isEmpty() == equip, 8,
                    () -> { if (equip) capture(name, id); }));
            steps.add(new Step(name + "-server", () -> server(p -> require(
                    p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.IRON_HELMET) == equip
                            && p.containerMenu.getCarried().isEmpty() == equip, "Equipment mismatch " + name)),
                    () -> true, 3, () -> {}));
        }
        steps.add(new Step("ori-helmet-return", () -> Client.click(containerScreen(), source[0]),
                () -> mc.player.containerMenu.getCarried().isEmpty() && source[0].getItem().is(Items.IRON_HELMET), 6, () -> {}));
    }

    private void oritechFabricRemoval() {
        // Vanilla 1.21.1 marks the negative-X rail as outside, chooses
        // THROW, then restores the real slot ID. First use hotbar 8 to
        // prove the safe native path, then reproduce that mouse action.
        steps.add(new Step("ori-rail-hover", () -> {
            var cell = OritechFixture.helmet(mc.player.containerMenu);
            Client.hover(mc, containerScreen(), cell.x + 8, cell.y + 8);
        }, () -> mc.player.getInventory().getItem(7).isEmpty(), 6, () -> {}));
        for (boolean equip : List.of(false, true)) {
            String swap = equip ? "ori-rail-equip" : "ori-rail-withdraw";
            steps.add(new Step(swap, () -> {
                try {
                    CreativeInput.key(containerScreen(), 56, true);
                } catch (ReflectiveOperationException error) {
                    throw new IllegalStateException("Cannot press hotbar 8", error);
                }
            }, () -> mc.player.containerMenu.getCarried().isEmpty()
                    && OritechFixture.helmet(mc.player.containerMenu).getItem().is(Items.IRON_HELMET) == equip
                    && mc.player.getInventory().getItem(7).is(Items.IRON_HELMET) != equip, 6,
                    () -> server(p -> require(p.containerMenu.getCarried().isEmpty()
                            && p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.IRON_HELMET) == equip
                            && p.getInventory().getItem(7).is(Items.IRON_HELMET) != equip, swap))));
        }
        steps.add(new Step("ori-native-rail-drop", () ->
                Client.click(containerScreen(), OritechFixture.helmet(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().isEmpty()
                        && mc.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty(), 4,
                () -> server(p -> {
                    var drops = Client.level(p).getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                            p.getBoundingBox().inflate(8), item -> item.getItem().is(Items.IRON_HELMET));
                    require(p.containerMenu.getCarried().isEmpty() && p.getInventory().countItem(Items.IRON_HELMET) == 0
                            && p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).isEmpty()
                            && drops.size() == 1 && drops.get(0).getItem().getCount() == 1,
                            "Expected exactly one dropped helmet from the original Fabric equipment rail");
                })));
    }

    private void oritechFilter(String id) {
        Slot[] source = new Slot[1];
        steps.add(new Step("ori-iron", () -> {
            source[0] = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Items.IRON_INGOT))
                    .findFirst().orElseThrow();
            Client.click(containerScreen(), source[0]);
        }, () -> mc.player.containerMenu.getCarried().getCount() == 3, 6, () -> {}));
        steps.add(new Step("ori-physical", () -> Client.click(containerScreen(), 14, 27),
                () -> mc.player.containerMenu.getCarried().getCount() == 3 &&
                        OritechFixture.sample(mc.player.containerMenu, Items.IRON_INGOT), 8, () -> capture("ori-physical", id)));
        steps.add(new Step("ori-physical-server", () -> server(p -> require(
                OritechFixture.sample(p.containerMenu, Items.IRON_INGOT) && p.containerMenu.getCarried().getCount() == 3,
                "Filter consumed sample")), () -> true, 3, () -> {}));
        steps.add(new Step("ori-put-away", () -> Client.click(containerScreen(), source[0]),
                () -> mc.player.containerMenu.getCarried().isEmpty() && source[0].getItem().getCount() == 3, 6, () -> {}));
        steps.add(new Step("ori-clear", () -> Client.click(containerScreen(), 14, 27),
                () -> OritechFixture.sample(mc.player.containerMenu, Items.AIR), 8,
                () -> server(p -> require(OritechFixture.sample(p.containerMenu, Items.AIR)
                        && p.getInventory().getItem(9).getCount() == 3, "Filter did not clear cleanly"))));
    }

    private void oritechBucket(String id) {
        steps.add(new Step("ori-pick", () -> {
            waterSlot = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Items.WATER_BUCKET))
                    .findFirst().orElseThrow();
            Client.click(containerScreen(), waterSlot);
        }, () -> OritechFixture.tank(mc.player.containerMenu, mc.player.containerMenu.getCarried(), false), 6, () -> {}));
        for (boolean fill : List.of(true, false)) {
            String label = fill ? "ori-filled" : "ori-drained";
            steps.add(new Step(label, () -> Client.click(containerScreen(), 80, 51, fill ? 0 : 1),
                    () -> OritechFixture.tank(mc.player.containerMenu, mc.player.containerMenu.getCarried(), fill),
                    10, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p -> require(
                    OritechFixture.tank(p.containerMenu, p.containerMenu.getCarried(), fill), "Tank mismatch " + label)),
                    () -> true, 3, () -> {}));
        }
        steps.add(new Step("ori-return", () -> Client.click(containerScreen(), waterSlot),
                () -> mc.player.containerMenu.getCarried().isEmpty() && waterSlot.getItem().is(Items.WATER_BUCKET),
                6, () -> waterSlot = null));
    }

    private void tankInteraction(String prefix, String id) {
        steps.add(new Step("tank-pickup", () -> {
            var menu = mc.player.containerMenu;
            require(tankAmount(menu) == 0, "Expected empty tank");
            waterSlot = menu.slots.stream().filter(s -> s.getItem().is(Items.WATER_BUCKET)).findFirst().orElseThrow();
            Client.click(containerScreen(), waterSlot);
        }, () -> tankReady(mc.player.containerMenu, false), 6, () -> {}));
        for (boolean fill : List.of(true, false)) {
            String label = prefix + (fill ? "-filled" : "-drained");
            // The upstream gauge occupies [7,25) by [17,107) relative to the GUI.
            steps.add(new Step(label, () -> {
                Client.hover(mc, containerScreen(), 0, 0);
                Client.click(containerScreen(), 16, 62);
            }, () -> tankReady(mc.player.containerMenu, fill), 8, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p ->
                    require(tankReady(p.containerMenu, fill), "Server mismatch for " + label)), () -> true, 3, () -> {}));
            if (fill) {
                steps.add(new Step("tank-park-bucket", () -> Client.click(containerScreen(), waterSlot),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && waterSlot.getItem().is(Items.BUCKET),
                        6, () -> {}));
                steps.add(new Step(prefix + "-fluid-tooltip", () -> Client.hover(mc, containerScreen(), 16, 62),
                        () -> true, 8, () -> capture(prefix + "-fluid-tooltip", id)));
                steps.add(new Step("tank-retrieve-bucket", () -> Client.click(containerScreen(), waterSlot),
                        () -> tankReady(mc.player.containerMenu, true), 6, () -> {}));
            }
        }
        for (boolean fill : List.of(true, false)) {
            String label = prefix + "-bucket-" + (fill ? "emptied" : "filled");
            int x = fill ? 40 : 61;
            steps.add(new Step(label, () -> Client.click(containerScreen(), x, 66),
                    () -> StorageTankFixture.processed(mc.player.containerMenu, fill), 10, () -> capture(label, id)));
            steps.add(new Step(label + "-server", () -> server(p ->
                    require(p.getInventory().getItem(9).isEmpty() && StorageTankFixture.processed(p.containerMenu, fill),
                            "Server mismatch for " + label)), () -> true, 3, () -> {}));
            steps.add(new Step(label + "-take", () -> Client.click(containerScreen(), x, 98),
                    () -> tankReady(mc.player.containerMenu, fill), 6, () -> {}));
        }
        steps.add(new Step("tank-return", () -> Client.click(containerScreen(), waterSlot),
                () -> mc.player.containerMenu.getCarried().isEmpty() && waterSlot.getItem().is(Items.WATER_BUCKET),
                6, () -> {
                    waterSlot = null;
                    server(p -> require(p.containerMenu.getCarried().isEmpty() && tankAmount(p.containerMenu) == 0
                            && StorageTankFixture.conserved(p, plan.scenario.startsWith("atm")),
                            "Water bucket not conserved"));
                }));
    }

    private static boolean tankReady(AbstractContainerMenu menu, boolean filled) {
        var stack = menu.getCarried();
        return stack.getCount() == 1 && stack.is(filled ? Items.BUCKET : Items.WATER_BUCKET)
                && tankAmount(menu) == (filled ? 1000 : 0);
    }

    private static int tankAmount(AbstractContainerMenu menu) {
        try {
            var fluid = menu.getClass().getMethod("getFluid").invoke(menu);
            return (Integer) fluid.getClass().getMethod("getAmount").invoke(fluid);
        } catch (ReflectiveOperationException failure) {
            throw new IllegalStateException("Cannot inspect storage tank", failure);
        }
    }

    /** In Motion reference uses the publisher's entity interaction, not a synthetic menu provider. */
    private final class MobileReference {
        private static final String CART = "sophisticatedstorageinmotion:storage_minecart";
        private static final String DONKEY = "minecraft:donkey";
        private static final String LLAMA = "minecraft:llama";
        private static final String PUMP = "sophisticatedstorage:advanced_pump_upgrade";
        private final boolean mounted = plan.scenario.startsWith("mounted");
        private int vehicleId;
        private String mountedBlock;
        private BlockPos bearing;

        private void schedule() {
            if (plan.scenario.equals("mountedpack")) {
                barrel("mounted-backpack", "backpack", "MountedBackpack");
                return;
            }
            String prefix = mounted ? "mounted-" : "moving-";
            String menu = mounted ? "Mounted" : "Moving";
            boolean hasTank = !plan.minecraft.equals("1.21.11");
            if (hasTank) {
                String tank = prefix + "tank";
                vehicle(tank, "tank", mounted ? "MountedTankContainerMenu" : "MovingTankEntityContainerMenu");
                tankInteraction(tank, mounted ? "sophisticatedstorage:tank" : CART);
                remove(tank);
            }
            barrel(prefix + "barrel", "barrel", menu + "Storage");
            barrel(prefix + "limited", "limited_barrel_2", menu + "LimitedBarrel");
            if (mounted) return;
            if (hasTank) horse("horse-tank", "tank", "MovingTankEntityContainerMenu");
            horse("horse-barrel", "barrel", "MovingStorageContainerMenu");
            horse("horse-limited", "limited_barrel_2", "MovingLimitedBarrelContainerMenu");
            if (plan.minecraft.startsWith("26.")) horse("llama-barrel", "barrel", "MovingStorageContainerMenu");
        }

        private void vehicle(String name, String storage, String menuName) {
            var kind = MovingStorageFixture.Vehicle.forProbe(name);
            boolean riding = kind != MovingStorageFixture.Vehicle.CART;
            String item = MountedStorageFixture.blockId(storage);
            if (mounted) {
                steps.add(new Step("assemble-" + name, () -> {
                            bearing = MountedStorageFixture.bearing(origin, storage);
                            server(p -> MountedStorageFixture.assemble(Client.level(p), p, bearing, storage, Client::block, Client::item));
                        }, () -> MountedStorageFixture.rotating(mc, bearing) != null, 10, () -> {
                            vehicleId = MountedStorageFixture.rotating(mc, bearing).getId();
                            mountedBlock = item;
                        }));
                steps.add(new Step("interact-" + name, () -> MountedStorageFixture.interact(mc, vehicleId, plan.minecraft),
                        () -> showing(menuName), 12, () -> capture(name, item)));
                return;
            }
            steps.add(new Step("spawn-" + name, () -> server(p -> vehicleId = MovingStorageFixture.spawn(
                    Client.level(p), p, origin, Client.item(item), kind, plan.minecraft, Client::item)),
                    () -> MovingStorageFixture.ready(mc.level.getEntity(vehicleId), Client.item(item))
                            && (!riding || mc.player.getVehicle() == mc.level.getEntity(vehicleId)), 10, () -> {}));
            steps.add(new Step("interact-" + name, () -> {
                if (riding) mc.player.sendOpenInventory();
                else Client.interact(mc, mc.level.getEntity(vehicleId));
            }, () -> showing(menuName), 12, () -> capture(name, !riding ? CART :
                    kind == MovingStorageFixture.Vehicle.LLAMA ? LLAMA : DONKEY)));
        }

        private void horse(String name, String item, String menuName) {
            vehicle(name, item, menuName);
            var kind = MovingStorageFixture.Vehicle.forProbe(name);
            boolean llama = kind == MovingStorageFixture.Vehicle.LLAMA;
            if (!llama && plan.minecraft.startsWith("26.") && plan.scenario.equals("mobile")) {
                saddleInWorld(name, menuName);
            } else {
                steps.add(new Step(name + "-pickup", () -> {
                    var source = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(kind.equipment(Client::item)))
                            .findFirst().orElseThrow();
                    Client.click(containerScreen(), source);
                }, () -> mc.player.containerMenu.getCarried().is(kind.equipment(Client::item)), 5, () -> {}));
                steps.add(new Step(name + (llama ? "-carpet" : "-saddle"), () -> Client.click(containerScreen(),
                        MovingStorageFixture.equipmentSlot(mc.player.containerMenu)),
                        () -> mc.player.containerMenu.getCarried().isEmpty()
                                && MovingStorageFixture.equipmentSlot(mc.player.containerMenu).getItem().is(kind.equipment(Client::item)),
                        8, () -> capture(name + (llama ? "-carpeted" : "-saddled"), llama ? LLAMA : DONKEY)));
            }
            steps.add(new Step(name + "-verify", () -> server(p ->
                    require(MovingStorageFixture.equipmentSlot(p.containerMenu).getItem().is(kind.equipment(Client::item))
                            && p.containerMenu.getCarried().isEmpty() && p.getInventory().getItem(10).isEmpty()
                            && p.getMainHandItem().isEmpty(), "Missing server equipment for " + name)), () -> true, 3, () -> {}));
            close(name, false);
            remove(name);
        }

        // On the published 26.x jars, slot.mayPlace casts the slot to the horse and crashes.
        // Keep that exact click in mobileslot. Here, use the same saddle on the animal and ride again.
        private void saddleInWorld(String name, String menuName) {
            close(name + "-before-saddle", false);
            steps.add(new Step(name + "-dismount", () -> server(p -> {
                var saddle = p.getInventory().getItem(10);
                require(saddle.is(Items.SADDLE) && saddle.getCount() == 1 && p.getMainHandItem().isEmpty(),
                        "Unexpected saddle stock at " + name);
                p.stopRiding();
                p.getInventory().setItem(10, ItemStack.EMPTY);
                p.setItemInHand(InteractionHand.MAIN_HAND, saddle);
                p.inventoryMenu.broadcastChanges();
            }), () -> mc.player.getVehicle() == null && mc.player.getMainHandItem().is(Items.SADDLE)
                    && mc.player.getInventory().getItem(10).isEmpty(), 8, () -> {}));
            steps.add(new Step(name + "-world-saddle", () -> Client.interact(mc, mc.level.getEntity(vehicleId)),
                    () -> mc.player.getVehicle() == null && mc.player.getMainHandItem().isEmpty()
                            && Boolean.TRUE.equals(read(mc.level.getEntity(vehicleId), "isSaddled")), 8, () -> {}));
            steps.add(new Step(name + "-remount", () -> Client.interact(mc, mc.level.getEntity(vehicleId)),
                    () -> mc.player.getVehicle() != null && mc.player.getVehicle().getId() == vehicleId, 8, () -> {}));
            steps.add(new Step(name + "-reopen", () -> mc.player.sendOpenInventory(),
                    () -> showing(menuName) && MovingStorageFixture.equipmentSlot(mc.player.containerMenu).getItem().is(Items.SADDLE),
                    8, () -> capture(name + "-saddled", DONKEY)));
        }

        private boolean showing(String name) {
            return Client.screen(mc) instanceof AbstractContainerScreen<?> screen
                    && screen.getMenu() == mc.player.containerMenu && screen.getMenu().getClass().getSimpleName().equals(name);
        }

        private void remove(String name) {
            steps.add(new Step("remove-" + name, () -> server(p -> {
                if (mounted) MountedStorageFixture.disassemble(Client.level(p), bearing);
                else Client.level(p).getEntity(vehicleId).discard();
            }),
                () -> mc.level.getEntity(vehicleId) == null && Client.screen(mc) == null
                        && mc.player.containerMenu == mc.player.inventoryMenu, 8,
                () -> server(p -> {
                    require(p.containerMenu == p.inventoryMenu, "Server retained removed " + name);
                    if (mounted) {
                        require(Client.level(p).getBlockState(bearing.above()).getBlock() == Client.block(mountedBlock),
                                "Create did not restore " + name);
                        if (!name.equals("mounted-tank")) require(MountedStorageFixture.contentsRestored(Client.level(p), bearing),
                                "Disassembled barrel lost its contents at " + name);
                    }
                })));
        }

        private void barrel(String name, String item, String menu) {
            if (item.equals("backpack")) {
                steps.add(new Step(name + "-upgrade-inputs",
                        () -> server(p -> MountedStorageFixture.seedBackpack(p, Client::item)),
                        () -> mc.player.getInventory().getItem(13).is(Client.item(MountedStorageFixture.CHILD)), 6, () -> {}));
            }
            steps.add(new Step(name + "-seed", () -> server(MovingStorageFixture::seedBarrel),
                    () -> MovingStorageFixture.sample(mc.player.getInventory().getItem(11)), 6, () -> {}));
            vehicle(name, item, menu + "ContainerMenu");
            String source = mounted ? MountedStorageFixture.blockId(item) : CART;
            barrelContents(name, source, menu);
            if (item.equals("backpack")) nestedBackpack(name, source);
            remove(name);
        }

        private void placedBarrel(String name, String source, boolean limited) {
            barrelContents(name, source, limited ? "LimitedBarrel" : "Storage");
            steps.add(new Step(name + "-take", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> MovingStorageFixture.sample(mc.player.containerMenu.getCarried()), 6, () -> {}));
            steps.add(new Step(name + "-store", () -> Client.click(containerScreen(), playerSource(11)),
                    () -> mc.player.containerMenu.getCarried().isEmpty()
                            && MovingStorageFixture.sample(mc.player.getInventory().getItem(11)), 6, () -> server(p ->
                            require(p.containerMenu.getSlot(0).getItem().isEmpty() && p.containerMenu.getCarried().isEmpty()
                                    && MovingStorageFixture.sample(p.getInventory().getItem(11)), "Lost barrel stack at " + name))));
            for (var control : DecorationFixture.BarrelControl.available(limited)) {
                String step = name + "-" + control.component;
                if (control == DecorationFixture.BarrelControl.MODE) barrelSearch(name, source);
                if (control.transfer()) steps.add(new Step(step + "-seed",
                        () -> server(p -> control.seedDestination(p.containerMenu, p)),
                        () -> control.seeded(mc.player.containerMenu, mc.player), 6, () -> {}));
                steps.add(new Step(step, () -> {
                    Object button = storageField(control.button());
                    clickWidget(button, (int) read(button, "getWidth") / 2, (int) read(button, "getHeight") / 2);
                }, () -> control.matches(mc.player.containerMenu, mc.player, decorationBarrel(), limited), 8, () -> {
                    if (control.capture(limited)) capture(name + "-transferred", source);
                }));
                steps.add(new Step(step + "-server", () -> server(p ->
                        require(control.matches(p.containerMenu, p, decorationBarrel(), limited), "Native transfer failed at " + step)),
                        () -> true, 3, () -> {}));
            }
        }

        private void barrelSearch(String name, String source) {
            steps.add(new Step(name + "-magnifier", () -> clickWidget(storageField("searchBox"), 4, 4),
                    () -> containerScreen().getFocused() == storageField("searchBox") && barrelSearchFocused(), 7, () -> {}));
            steps.add(new Step(name + "-search", () -> CreativeInput.type(containerScreen(), "dirt",
                    CreativeInput.classic(plan.minecraft)), () -> "dirt".equals(read(storageField("searchBox"), "getValue"))
                    && (int) storageField("visibleSlotsCount") == 1
                    && mc.player.containerMenu.getSlot(0).x < 0 && mc.player.containerMenu.getSlot(1).x >= 0,
                    8, () -> capture(name + "-search", source)));
            steps.add(new Step(name + "-clear", () -> {
                Object box = storageField("searchBox");
                Client.click(containerScreen(), (int) read(box, "getX") - (int) screenField(containerScreen(), "leftPos") + 4,
                        (int) read(box, "getY") - (int) screenField(containerScreen(), "topPos") + 4,
                        com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT);
            }, () -> "".equals(read(storageField("searchBox"), "getValue"))
                    && (int) storageField("visibleSlotsCount") == 27, 6, () -> {}));
            steps.add(new Step(name + "-unfocus", () -> {
                // The older Fabric ports have no Escape handler for an active search.
                if (loaded.containsKey("fabricloader")) Client.click(containerScreen(), mc.player.containerMenu.getSlot(2));
                else Client.escape(containerScreen());
            }, () -> showing("StorageContainerMenu") && !barrelSearchFocused()
                    && (loaded.containsKey("fabricloader") || containerScreen().getFocused() != storageField("searchBox")),
                    8, () -> {}));
        }

        private boolean barrelSearchFocused() {
            // Fabric StorageScreenBase unfocuses the widget but leaves the parent pointing at the last clicked child.
            return ((net.minecraft.client.gui.components.events.GuiEventListener) storageField("searchBox")).isFocused();
        }

        private void barrelContents(String name, String source, String menu) {
            steps.add(new Step(name + "-pickup", () -> {
                var slot = mc.player.containerMenu.slots.stream().filter(s -> MovingStorageFixture.sample(s.getItem()))
                        .findFirst().orElseThrow();
                Client.click(containerScreen(), slot);
            }, () -> MovingStorageFixture.sample(mc.player.containerMenu.getCarried()), 6, () -> {}));
            steps.add(new Step(name + "-load", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                    () -> MovingStorageFixture.loaded(mc.player.containerMenu), 8, () -> capture(name + "-loaded", source)));
            steps.add(new Step(name + "-settings", () -> clickTab("StorageSettingsTab"),
                () -> showing(menu + "SettingsContainerMenu"), 12, () -> capture(name + "-settings", source)));
            steps.add(new Step(name + "-escape", () -> Client.escape(containerScreen()),
                () -> showing(menu + "ContainerMenu") && MovingStorageFixture.loaded(mc.player.containerMenu),
                    12, () -> capture(name + "-returned", source)));
            steps.add(new Step(name + "-authority", () -> server(p -> require(MovingStorageFixture.loaded(p.containerMenu)
                    && p.getInventory().getItem(11).isEmpty(), "Barrel stack was not transferred at " + name)),
                    () -> true, 3, () -> {}));
        }

        private boolean hovering(int index) {
            if (loaded.containsKey("fabricloader"))
                return screenField(containerScreen(), "hoveredSlot") == mc.player.containerMenu.getSlot(index);
            return read(containerScreen(), plan.minecraft.equals("26.3") ? "getHoveredSlot" : "getSlotUnderMouse")
                    == mc.player.containerMenu.getSlot(index);
        }

        private void stashDeposit(Slot slot) {
            Client.click(containerScreen(), slot.x + 8, slot.y + 8,
                    com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT);
        }

        private void hoverStashTarget() {
            var slot = mc.player.inventoryMenu.getSlot(9);
            Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
        }

        private void stash() {
            String item = "sophisticatedbackpacks:backpack";
            var pack = plan.scenario.startsWith("atm") ? new MountedStorageFixture.PackStash() : null;
            steps.add(new Step("stash-seed", () -> server(p -> {
                if (pack == null) MountedStorageFixture.seedStash(p, Client.item(item));
                else pack.seed(p, Client.item(item));
            }),
                    () -> mc.player.getInventory().getItem(12).is(Items.DIRT), 6, () -> {}));
            steps.add(new Step("stash-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                    () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {}));
            for (int index : new int[]{10, 11}) {
                String label = index == 10 ? "stash-space" : "stash-match";
                steps.add(new Step(label + "-pickup", () -> Client.click(containerScreen(), mc.player.inventoryMenu.getSlot(index)),
                        () -> mc.player.inventoryMenu.getCarried().is(Items.STONE), 8, () -> {}));
                if (index == 10) stashMarker(label, item);
                String hover = index == 10 ? "stash-hint" : "stash-preview";
                steps.add(new Step(hover, this::hoverStashTarget, () -> hovering(9), 14, () -> capture(hover, item)));
                if (index == 11) stashMarker(label, item);
                steps.add(new Step(label + "-deposit", () -> stashDeposit(mc.player.inventoryMenu.getSlot(9)),
                        () -> mc.player.inventoryMenu.getCarried().isEmpty() && mc.player.inventoryMenu.getSlot(9).getItem().is(Client.item(item)), 8, () -> {}));
            }
            steps.add(new Step("stash-reverse", () -> Client.click(containerScreen(), mc.player.inventoryMenu.getSlot(9)),
                    () -> mc.player.inventoryMenu.getCarried().is(Client.item(item)), 8, () -> capture("stash-reverse", item)));
            steps.add(new Step("stash-reverse-deposit", () -> stashDeposit(mc.player.inventoryMenu.getSlot(12)),
                    () -> mc.player.inventoryMenu.getCarried().is(Client.item(item)) && !mc.player.inventoryMenu.getSlot(12).hasItem(), 8, () -> {}));
            steps.add(new Step("stash-reverse-return", () -> Client.click(containerScreen(), mc.player.inventoryMenu.getSlot(9)),
                    () -> mc.player.inventoryMenu.getCarried().isEmpty() && mc.player.inventoryMenu.getSlot(9).getItem().is(Client.item(item)), 8, () -> {}));
            stashContents("stash", item, 7);
            if (pack != null) {
                steps.add(new Step("stash-pack-restore", () -> server(pack::restore),
                        () -> pending.isDone() && pack.restored(mc.player), 8, () -> {}));
            }
        }

        private void stashMarker(String name, String item) {
            steps.add(new Step(name, () -> {
                var slot = mc.player.inventoryMenu.getSlot(10);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> hovering(10), 6, () -> capture(name, item)));
        }

        private void stashContents(String label, String item, int dirt) {
            steps.add(new Step(label + "-target", this::hoverStashTarget, () -> hovering(9), 6, () -> {}));
            steps.add(new Step(label + "-contents", () -> MountedStorageFixture.openBackpackNative(
                    containerScreen(), plan.minecraft, false, loaded.containsKey("fabricloader")),
                    () -> showing("BackpackContainer") && MountedStorageFixture.stashedContents(mc.player.containerMenu, dirt),
                    10, () -> capture(label + "-contents", item)));
            steps.add(new Step(label + "-server-contents", () -> server(p -> {
                require(MountedStorageFixture.stashedContents(p.containerMenu, dirt), "Unexpected backpack contents after stashing");
                if (plan.scenario.startsWith("atm")) {
                    require(p.containerMenu.slots.stream().anyMatch(slot -> slot.getItem().is(Client.item(item)) && !slot.mayPickup(p)),
                            "Stash source remained accessible");
                }
            }), () -> true, 4, () -> {}));
            close(label + "-contents", false);
        }

        private void stashChest(String id) {
            steps.add(new Step("stash-chest-pickup", () -> tankInput(9),
                    () -> mc.player.containerMenu.getCarried().is(Client.item("sophisticatedbackpacks:backpack"))
                            && mc.player.containerMenu.getSlot(0).getItem().getCount() == 32, 8, () -> capture("stash-chest-marker", id)));
            steps.add(new Step("stash-chest-deposit", () -> stashDeposit(mc.player.containerMenu.getSlot(0)),
                    () -> !mc.player.containerMenu.getSlot(0).hasItem()
                    && mc.player.containerMenu.getCarried().is(Client.item("sophisticatedbackpacks:backpack")), 8, () -> {}));
            steps.add(new Step("stash-chest-return", () -> tankInput(9),
                    () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.inventoryMenu.getSlot(9).hasItem(), 8, () -> {}));
            steps.add(new Step("stash-chest-server", () -> server(p -> require(!p.containerMenu.getSlot(0).hasItem(),
                    "Chest contents did not move into the backpack")), () -> true, 4, () -> {}));
        }

        private void stashReopen() {
            steps.add(new Step("stash-reopen", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                    () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {}));
            stashContents("stash-chest", "sophisticatedbackpacks:backpack", 39);
        }

        private void portableBackpack() {
            String item = "sophisticatedbackpacks:backpack";
            String tank = "sophisticatedbackpacks:tank_upgrade";
            steps.add(new Step("backpack-seed", () -> server(p -> {
                p.getInventory().setItem(9, new ItemStack(Client.item(item)));
                p.getInventory().setItem(10, new ItemStack(Client.item(tank)));
                p.getInventory().setItem(11, new ItemStack(Items.WATER_BUCKET));
                MountedStorageFixture.seedBackpack(p, Client::item);
            }), () -> mc.player.getInventory().getItem(13).is(Client.item(MountedStorageFixture.CHILD)), 6, () -> {}));
            steps.add(new Step("backpack-inventory", () -> Client.screen(mc, new InventoryScreen(mc.player)),
                    () -> Client.screen(mc) instanceof InventoryScreen, 10, () -> {}));
            steps.add(new Step("backpack-target", () -> {
                var slot = mc.player.inventoryMenu.getSlot(9);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> hovering(9), 6, () -> capture("backpack-target", item)));
            steps.add(new Step("backpack", () -> MountedStorageFixture.openBackpackNative(containerScreen(), plan.minecraft, false, loaded.containsKey("fabricloader")),
                    () -> showing("BackpackContainer"), 10, () -> capture("backpack", item)));
            steps.add(new Step("backpack-tank-pickup", () -> tankInput(10),
                    () -> mc.player.containerMenu.getCarried().is(Client.item(tank)), 6, () -> {}));
            for (boolean install : new boolean[]{true, false}) {
                String label = install ? "backpack-tank-installed" : "backpack-tank-removed";
                int columns = install ? 2 : 0;
                steps.add(new Step(label, () -> Client.click(containerScreen(), MountedStorageFixture.firstUpgrade(mc.player.containerMenu)),
                        () -> mc.player.containerMenu.getCarried().isEmpty() == install
                                && (int) read(mc.player.containerMenu, "getColumnsTaken") == columns
                                && (int) read(mc.player.containerMenu, "getNumberOfStorageInventorySlots") == (9 - columns) * 3,
                        10, () -> capture(label, item)));
                steps.add(new Step(label + "-server", () -> server(p ->
                        require((int) read(p.containerMenu, "getColumnsTaken") == columns
                                && MountedStorageFixture.firstUpgrade(p.containerMenu).hasItem() == install,
                                "Backpack tank did not update on server")), () -> true, 3, () -> {}));
                if (install) backpackWater(item);
            }
            steps.add(new Step("backpack-tank-return", () -> tankInput(10), () -> mc.player.containerMenu.getCarried().isEmpty()
                    && mc.player.getInventory().getItem(10).is(Client.item(tank)), 8, () -> {}));
            nestedBackpack("backpack", item);
            close("backpack", false);
        }

        private void tankInput(int index) {
            var slot = mc.player.containerMenu.slots.stream()
                    .filter(s -> s.container == mc.player.getInventory() && s.getContainerSlot() == index)
                    .findFirst().orElseThrow();
            Client.click(containerScreen(), slot);
        }

        private void backpackWater(String source) {
            boolean fabric = loaded.containsKey("fabricloader");
            steps.add(new Step("backpack-water-pickup", () -> tankInput(11),
                    () -> mc.player.containerMenu.getCarried().is(Items.WATER_BUCKET), 6, () -> {}));
            for (boolean fill : new boolean[] {true, false}) {
                String label = fill ? "backpack-tank-filled" : "backpack-tank-drained";
                var bucket = fill ? Items.BUCKET : Items.WATER_BUCKET;
                steps.add(new Step(label, () -> {
                    var controls = (java.util.Map<?, ?>) storageField(fabric ? "inventoryParts" : "inventoryControls");
                    require(controls.size() == 1, "Expected one backpack tank gauge");
                    var gauge = controls.values().iterator().next();
                    try {
                        var pos = gauge.getClass().getDeclaredField("pos");
                        pos.setAccessible(true);
                        var position = pos.get(gauge);
                        Client.hover(mc, containerScreen(), 0, 0);
                        Client.click(containerScreen(), (int) read(position, "x") + 18, (int) read(position, "y") + 12);
                    } catch (ReflectiveOperationException failure) {
                        throw new IllegalStateException("Cannot locate native backpack tank", failure);
                    }
                }, () -> mc.player.containerMenu.getCarried().is(bucket)
                        && MountedStorageFixture.backpackWater(mc.player.containerMenu, fabric, fill),
                        10, () -> capture(label, source)));
                steps.add(new Step(label + "-server", () -> server(p ->
                        require(MountedStorageFixture.backpackWater(p.containerMenu, fabric, fill)
                                && p.containerMenu.getCarried().is(bucket) && p.containerMenu.getCarried().getCount() == 1,
                                "Unexpected native backpack tank state")), () -> true, 3, () -> {}));
            }
            steps.add(new Step("backpack-water-return", () -> tankInput(11), () -> mc.player.containerMenu.getCarried().isEmpty()
                    && mc.player.getInventory().getItem(11).is(Items.WATER_BUCKET), 8, () -> {}));
        }

        private void nestedBackpack(String name, String source) {
            for (String input : List.of(MountedStorageFixture.INCEPTION, MountedStorageFixture.CHILD)) {
                boolean upgrade = input.equals(MountedStorageFixture.INCEPTION);
                String action = name + (upgrade ? "-inception" : "-nested");
                steps.add(new Step(action + "-pickup", () -> {
                    var item = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Client.item(input)))
                            .findFirst().orElseThrow();
                    Client.click(containerScreen(), item);
                }, () -> mc.player.containerMenu.getCarried().is(Client.item(input)), 6, () -> {}));
                steps.add(new Step(action, () -> Client.click(containerScreen(), upgrade
                        ? MountedStorageFixture.firstUpgrade(mc.player.containerMenu) : mc.player.containerMenu.getSlot(1)),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && (upgrade
                                ? MountedStorageFixture.firstUpgrade(mc.player.containerMenu) : mc.player.containerMenu.getSlot(1))
                                .getItem().is(Client.item(input)), 8, () -> capture(action, source)));
                if (!mounted && upgrade) toggle(action, 0, action + "-disabled", source);
            }
            steps.add(new Step(name + "-hover-child", () -> {
                var slot = mc.player.containerMenu.getSlot(1);
                Client.hover(mc, containerScreen(), slot.x + 8, slot.y + 8);
            }, () -> hovering(1), 6, () -> {}));
            String container = mounted ? "MountedBackpackContainerMenu" : "BackpackContainer";
            steps.add(new Step(name + "-child", () -> MountedStorageFixture.openBackpackNative(containerScreen(), plan.minecraft, mounted, loaded.containsKey("fabricloader")),
                    () -> showing(container) && !MountedStorageFixture.firstLevel(mc.player.containerMenu),
                    10, () -> capture(name + "-child", source)));
            // Backpacks 3.26.30 still tests GLFW Escape on SDL. Its B binding also requests the parent.
            steps.add(new Step(name + "-parent", () -> {
                if (plan.minecraft.equals("26.3")) {
                    CreativeInput.tap(containerScreen(), com.mojang.blaze3d.platform.InputConstants.KEY_B, false);
                } else Client.escape(containerScreen());
            }, () -> showing(container) && MountedStorageFixture.firstLevel(mc.player.containerMenu)
                            && (!mounted || MovingStorageFixture.loaded(mc.player.containerMenu)), 10, () -> capture(name + "-parent", source)));
            steps.add(new Step(name + "-nested-authority", () -> server(p ->
                    require(MountedStorageFixture.firstUpgrade(p.containerMenu).getItem().is(Client.item(MountedStorageFixture.INCEPTION))
                            && p.containerMenu.getSlot(1).getItem().is(Client.item(MountedStorageFixture.CHILD))
                            && p.getInventory().getItem(12).isEmpty() && p.getInventory().getItem(13).isEmpty(),
                            "Backpack contents changed while inspecting its child")), () -> true, 3, () -> {}));
        }

        private void pump(String id) {
            steps.add(new Step("pump-pickup", () -> {
                var slot = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Client.item(PUMP)))
                        .findFirst().orElseThrow();
                Client.click(containerScreen(), slot);
            }, () -> mc.player.containerMenu.getCarried().is(Client.item(PUMP)), 6, () -> {}));
            steps.add(new Step("pump-install", () -> Client.click(containerScreen(), pumpSlot(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && pumpSlot(mc.player.containerMenu).getItem().is(Client.item(PUMP)),
                10, () -> server(p -> require(pumpSlot(p.containerMenu).getItem().is(Client.item(PUMP)), "Missing server pump"))));
            toggle("pump", 4, "tank-pump-disabled", id);
            steps.add(new Step("pump-tab", () -> clickTab("PumpUpgradeTab"),
                () -> ((java.util.Optional<?>) read(storageField("settingsTabControl"), "getOpenTab")).isPresent(),
                10, () -> capture("tank-advanced-pump", id)));
            if (!plan.scenario.equals("tanks")) return;
            for (var setting : StorageTankFixture.PumpSetting.values()) {
                String label = "tank-pump-" + setting.name().toLowerCase(java.util.Locale.ROOT);
                boolean[] before = new boolean[1];
                steps.add(new Step(label, () -> {
                    before[0] = setting.enabled(mc.player.containerMenu);
                    clickWidget(pumpTab(), setting.centerX(), 33);
                }, () -> setting.enabled(mc.player.containerMenu) != before[0], 8, () -> {}));
                steps.add(new Step(label + "-server", () -> server(p ->
                        require(setting.enabled(p.containerMenu) != before[0], "Server mismatch for " + label)),
                        () -> true, 3, () -> {}));
            }
            steps.add(new Step("tank-filter-pickup", () -> {
                waterSlot = mc.player.containerMenu.slots.stream().filter(s -> s.getItem().is(Items.WATER_BUCKET))
                        .findFirst().orElseThrow();
                Client.click(containerScreen(), waterSlot);
            }, () -> tankReady(mc.player.containerMenu, false), 6, () -> {}));
            for (boolean set : List.of(true, false)) {
                String label = set ? "tank-filter-water" : "tank-filter-clear";
                steps.add(new Step(label, () -> clickWidget(pumpTab(), 12, 53),
                        () -> StorageTankFixture.waterFilter(mc.player.containerMenu, set)
                                && (set ? tankReady(mc.player.containerMenu, false) : mc.player.containerMenu.getCarried().isEmpty()),
                        10, () -> { if (set) capture(label, id); }));
                steps.add(new Step(label + "-server", () -> server(p ->
                        require(StorageTankFixture.waterFilter(p.containerMenu, set)
                                && tankAmount(p.containerMenu) == 0
                                && (set ? tankReady(p.containerMenu, false) && p.getInventory().getItem(9).isEmpty()
                                        : p.containerMenu.getCarried().isEmpty() && p.getInventory().getItem(9).is(Items.WATER_BUCKET)),
                                "Server mismatch for " + label)), () -> true, 3, () -> {}));
                if (set) steps.add(new Step("tank-filter-return", () -> Client.click(containerScreen(), waterSlot),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && waterSlot.getItem().is(Items.WATER_BUCKET),
                        6, () -> waterSlot = null));
            }
        }

        private Object pumpTab() {
            return ((java.util.Optional<?>) read(storageField("settingsTabControl"), "getOpenTab")).orElseThrow();
        }

        private void toggle(String label, int row, String frame, String id) {
            for (boolean enabled : List.of(false, true)) {
                steps.add(new Step(label + "-switch-" + enabled, () -> {
                    var buttons = (java.util.Set<?>) storageField("upgradeSwitches");
                    require(buttons.size() == 1, "Expected one native upgrade switch");
                    clickWidget(buttons.iterator().next(), 3, 6);
                }, () -> enabled(mc.player.containerMenu, row) == enabled, 8, () -> {
                    if (!enabled) capture(frame, id);
                }));
                steps.add(new Step(label + "-server-" + enabled, () -> server(p ->
                        require(enabled(p.containerMenu, row) == enabled, "Server switch mismatch at " + label)), () -> true, 3, () -> {}));
            }
        }

        private Slot pumpSlot(AbstractContainerMenu menu) {
            try {
                return (Slot) ((List<?>) menu.getClass().getField("upgradeSlots").get(menu)).get(4);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot locate fifth upgrade slot", e);
            }
        }

        private boolean enabled(AbstractContainerMenu menu, int row) {
            try {
                return (boolean) menu.getClass().getMethod("getUpgradeEnabled", int.class).invoke(menu, row);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot inspect upgrade switch", e);
            }
        }

        private Object storageField(String field) {
            try {
                var member = Class.forName("net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase").getDeclaredField(field);
                member.setAccessible(true);
                return member.get(containerScreen());
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot inspect native " + field, e);
            }
        }

        private Object read(Object target, String name) {
            try {
                var method = target.getClass().getMethod(name);
                method.setAccessible(true);
                return method.invoke(target);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Cannot read native " + name, e);
            }
        }

        private void clickTab(String name) {
            var tabs = (List<?>) read(storageField("settingsTabControl"), "children");
            Object tab = tabs.stream().filter(t -> t.getClass().getName().contains(name)).findFirst().orElseThrow();
            clickWidget(tab, 8, 8);
        }

        private void clickWidget(Object widget, int dx, int dy) {
            Client.clickAbsolute(containerScreen(), (int) read(widget, "getX") + dx, (int) read(widget, "getY") + dy);
        }
    }

    private void vacuumArea(String id) {
        steps.add(new Step("ae2-work-area", () -> {
            require(ExtendedAeFixture.offset(mc.player.containerMenu, 0), "Vacuum fixture was not centered");
            ExtendedAeFixture.openArea(containerScreen(), (x, y) -> Client.clickAbsolute(containerScreen(), x, y));
        }, () -> ExtendedAeFixture.editing(containerScreen()), 10, () -> capture("ae2-work-area", id)));
        steps.add(new Step("ae2-work-offset", () -> ExtendedAeFixture.incrementX(containerScreen(),
                (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                () -> ExtendedAeFixture.offset(mc.player.containerMenu, 1), 8, () -> capture("ae2-work-offset", id)));
        steps.add(new Step("ae2-work-authority", () -> server(p -> require(
                ExtendedAeFixture.offset(Client.level(p).getBlockEntity(origin), 1), "Server vacuum offset did not change")),
                () -> true, 3, () -> {}));
        steps.add(new Step("ae2-work-return", () -> ExtendedAeFixture.back(containerScreen(),
                (x, y) -> Client.clickAbsolute(containerScreen(), x, y)),
                () -> containerScreen().getClass().getSimpleName().equals("GuiVacuumInterface")
                        && ExtendedAeFixture.offset(mc.player.containerMenu, 1), 10, () -> capture("ae2-work-return", id)));
    }

    private void skyOpeners(boolean open) {
        String stage = "ae2-sky-" + (open ? "open" : "closed");
        steps.add(new Step(stage + "-lid", () -> {}, () -> StorageOpeners.lid(mc.level, origin, open), 20, () -> {}));
        steps.add(new Step(stage + "-count", () -> server(p -> require(
                StorageOpeners.count(Client.level(p), origin) == (open ? 1 : 0),
                "Unexpected Sky Stone Chest opener count at " + stage)), () -> pending.isDone(), 4, () -> {}));
    }

    private void chestInteraction(String id) {
        steps.add(new Step("ae2-native-slot-pickup", () -> {
            var slot = mc.player.containerMenu.getSlot(0);
            require(slot.getItem().is(Items.DIRT) && slot.getItem().getCount() == 32, "Sky chest not seeded");
            Client.click(containerScreen(), slot);
        }, () -> mc.player.containerMenu.getCarried().getCount() == 32, 8,
                () -> capture("ae2-sky-chest-pickup", id)));
        steps.add(new Step("ae2-server-cursor", () -> server(p -> {
            var carried = p.containerMenu.getCarried();
            require(carried.is(Items.DIRT) && carried.getCount() == 32, "Server cursor mismatch");
        }), () -> true, 3, () -> {}));
        steps.add(new Step("ae2-store-in-player", () -> {
            var slot = mc.player.containerMenu.slots.stream()
                    .filter(s -> s.container == mc.player.getInventory() && s.getContainerSlot() == 9)
                    .findFirst().orElseThrow();
            Client.click(containerScreen(), slot);
        }, () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.getInventory().getItem(9).getCount() == 32,
                8, () -> server(p -> {
                    var stored = p.getInventory().getItem(9);
                    require(stored.is(Items.DIRT) && stored.getCount() == 32 && p.containerMenu.getCarried().isEmpty(),
                            "Server inventory mismatch");
                })));
    }

    private void craftingTerminals() {
        for (boolean enabled : new boolean[]{false, true}) {
            if (enabled) steps.add(new Step("ae2-load-providers", () -> CraftingTerminalFixture.providers(plan.minecraft, true),
                    () -> true, 3, () -> {}));
            for (var terminal : CraftingTerminalFixture.values()) {
                String label = terminal.label + (enabled ? "-enabled" : "");
                steps.add(new Step(label + "-prepare", () -> server(p ->
                        terminal.prepare(mc.getSingleplayerServer(), p, origin, plan.minecraft, Client::item)),
                        () -> terminal.ready(mc, origin, Client.item(terminal.id)), 20, () -> {}));
                steps.add(new Step(label + "-open", () -> terminal.open(mc, origin),
                        () -> Client.screen(mc) instanceof AbstractContainerScreen<?> view
                                && view.getMenu() == mc.player.containerMenu, 15, () -> {
                            terminal.grid(mc.player.containerMenu);
                            capture(label, terminal.id);
                        }));
                if (enabled) {
                    steps.add(new Step(label + "-seed", () -> server(p ->
                            CraftingTweakFixture.seed(p.containerMenu, terminal.grid(p.containerMenu))),
                            () -> CraftingTweakFixture.seeded(mc.player.containerMenu, mc.player, terminal.grid(mc.player.containerMenu)),
                            8, () -> {}));
                    for (var action : CraftingTweakFixture.values()) {
                        String name = label + "-" + action.name().toLowerCase(java.util.Locale.ROOT);
                        steps.add(new Step(name, () -> {
                            var menu = mc.player.containerMenu;
                            var first = menu.getSlot(terminal.grid(menu));
                            int x = first.x - 11, y = first.y + 8 + action.row * 18;
                            var view = containerScreen();
                            int left = (int) screenField(view, "leftPos"), top = (int) screenField(view, "topPos");
                            require(view.children().stream().anyMatch(child ->
                                    child.getClass().getName().startsWith("net.blay09.mods.craftingtweaks.")
                                            && child.isMouseOver(left + x, top + y)), "No native button at " + name);
                            Client.hover(mc, view, x, y);
                            Client.click(view, x, y);
                        }, () -> terminal.original(plan.minecraft, action, mc.player.containerMenu, mc.player),
                                8, () -> capture(name, terminal.id)));
                        steps.add(new Step(name + "-server", () -> server(p -> require(
                                terminal.original(plan.minecraft, action, p.containerMenu, p),
                                "Wrong server grid after " + name)), () -> true, 3, () -> {}));
                    }
                }
                close(label, false);
            }
        }
        steps.add(new Step("ae2-restore-providers", () -> CraftingTerminalFixture.providers(plan.minecraft, false),
                () -> true, 3, () -> {}));
    }

    private void close(String name, boolean block) {
        close(name, block, () -> containerScreen().onClose());
    }

    private void close(String name, boolean block, Runnable action) {
        // Client close is optimistic. Observe the integrated server processing
        // the close packet before counting stable ticks or accepting the result.
        var acknowledged = new java.util.concurrent.atomic.AtomicBoolean();
        steps.add(new Step("close-" + name, action, () -> {
                    if (Client.screen(mc) != null || mc.player.containerMenu != mc.player.inventoryMenu) return false;
                    if (acknowledged.get()) return true;
                    server(p -> acknowledged.set(p.containerMenu == p.inventoryMenu));
                    return false;
                }, 5, () -> {
                    if (block) closed.add(name);
                    server(p -> require(p.containerMenu == p.inventoryMenu, "Server did not close " + name));
                }));
    }

    private void createWorld() {
        ReferenceLoader.mods((id, version) -> {
            require(!id.startsWith("salts_inventory") && !id.equals("salts_gameplay_qa"), "Unexpected SIU mod " + id);
            loaded.put(id, version);
        });
        // Several routes choose controls while building the step list.
        // The loader inventory must be available before those decisions.
        schedule();
        mc.options.pauseOnLostFocus = false;
        mc.options.renderDistance().set(2);
        mc.options.simulationDistance().set(5);
        mc.getWindow().setWindowed(1280, 900);
        mc.options.guiScale().set(2);
        mc.getTutorial().setStep(TutorialSteps.NONE);
        Client.createWorld(mc);
    }

    private void platform(ServerPlayer player) {
        var level = Client.level(player);
        if (plan.scenario.equals("reactors")) ReactorFixture.elevate(player, level);
        if (plan.scenario.equals("rftools") && plan.minecraft.startsWith("26.") && loaded.containsKey("neoforge")) {
            // The original NeoForge projectors can lose chunk updates on
            // placement. Exercise each tier in its own naturally tracked
            // column, still requiring every later placement and removal.
            var start = player.blockPosition();
            int cornerX = Math.floorDiv(start.getX() + 8, 16) * 16;
            int cornerZ = Math.floorDiv(start.getZ() + 8, 16) * 16;
            player.teleportTo(cornerX - 0.5, start.getY(), cornerZ + 0.5);
        }
        // The station's original two barrels flank it to the west and east.
        origin = plan.scenario.equals("stations") ? player.blockPosition().south(2) : player.blockPosition().east(2);
        for (int x = -1; x < 9; x++) for (int z = -2; z < 3; z++) {
            level.setBlock(origin.offset(x, -1, z), Blocks.STONE.defaultBlockState(), 3);
            for (int y = 0; y < 5; y++) level.setBlock(origin.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        player.getInventory().clearContent();
        player.inventoryMenu.setCarried(ItemStack.EMPTY);
        var server = mc.getSingleplayerServer();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        for (String command : List.of("gamerule doDaylightCycle false", "time set noon", "weather clear"))
            server.getCommands().performPrefixedCommand(source, command);
    }

    // The loader constructs the plan before modded item registration. Resolve only during play.
    private static net.minecraft.world.item.Item decorationBarrel() {
        var barrel = Client.item(DecorationFixture.BARREL);
        require(barrel != null && barrel != Items.AIR, "Missing " + DecorationFixture.BARREL);
        return barrel;
    }

    private void decorationTable(String source) {
        steps.add(new Step("decoration-pickup-barrel", () -> Client.click(containerScreen(), mc.player.containerMenu.slots.stream()
                .filter(s -> s.getItem().is(decorationBarrel())).findFirst().orElseThrow()),
                () -> mc.player.containerMenu.getCarried().is(decorationBarrel()), 5, () -> {
                    var input = DecorationFixture.storage(mc.player.containerMenu);
                    Client.hover(mc, containerScreen(), input.x + 8, input.y + 8);
                }));
        steps.add(new Step("decoration-hover-input", () -> {}, () -> true, 4, () -> {}));
        steps.add(new Step("decoration-barrel", () -> {
            Client.click(containerScreen(), DecorationFixture.storage(mc.player.containerMenu));
            Client.hover(mc, containerScreen(), 0, 0);
        }, () -> true, 10, () -> capture("decoration-barrel", source)));
        steps.add(new Step("decoration-input-check", () -> {
            var menu = mc.player.containerMenu;
            var input = DecorationFixture.storage(menu).getItem();
            require(menu.getCarried().isEmpty() && input.is(decorationBarrel()) && DecorationFixture.inherited(menu),
                    "Native barrel input=" + input + " cursor=" + menu.getCarried() + " inherited=" + DecorationFixture.inherited(menu));
            server(p -> require(DecorationFixture.storage(p.containerMenu).getItem().is(decorationBarrel())
                    && p.containerMenu.getCarried().isEmpty() && DecorationFixture.inherited(p.containerMenu),
                    "Native barrel input did not reach the server"));
        }, () -> true, 3, () -> {}));
        Runnable openPicker = () -> {
            var menu = mc.player.containerMenu;
            Client.click(containerScreen(), menu.getSlot(8).x + 8, menu.getSlot(1).y + 8);
        };
        steps.add(new Step("decoration-picker", openPicker, () -> DecorationFixture.pickerOpen(containerScreen()), 5,
                () -> capture("decoration-picker", source)));
        // In the original 26.3 Storage 1.5.147.2288, Escape closes the whole table (GLFW 256 vs SDL 41).
        // Exercise its red Cancel button. The SIU probe must dismiss the picker with the real Escape key.
        boolean cancelButton = plan.minecraft.equals("26.3");
        steps.add(new Step(cancelButton ? "decoration-picker-cancel" : "decoration-picker-escape", () -> {
            if (cancelButton) Client.click(containerScreen(), 149, 145);
            else Client.escape(containerScreen());
        }, () -> !DecorationFixture.pickerOpen(containerScreen()) && DecorationFixture.color(mc.player.containerMenu) == -1
                && DecorationFixture.storage(mc.player.containerMenu).getItem().is(decorationBarrel()), 4, () -> {}));
        steps.add(new Step("decoration-open-tint", openPicker, () -> DecorationFixture.pickerOpen(containerScreen()), 4, () -> {}));
        // The 114 × 84 picker is centered on the original 250 × 226 screen.
        steps.add(new Step("decoration-tint", () -> {
            Client.click(containerScreen(), 92, 95);
            Client.click(containerScreen(), 101, 145);
        }, () -> !DecorationFixture.pickerOpen(containerScreen()) && DecorationFixture.color(mc.player.containerMenu) != -1,
                5, () -> capture("decoration-tint", source)));
        steps.add(new Step("decoration-server-tint", () -> {
            int color = DecorationFixture.color(mc.player.containerMenu);
            server(p -> require(color != -1 && DecorationFixture.color(p.containerMenu) == color, "Native tint mismatch"));
        }, () -> true, 3, () -> {}));
        steps.add(new Step("decoration-reopen-picker", openPicker, () -> DecorationFixture.pickerOpen(containerScreen()), 5, () -> {}));
        steps.add(new Step("decoration-clear", () -> Client.click(containerScreen(), 125, 145),
                () -> !DecorationFixture.pickerOpen(containerScreen()) && DecorationFixture.color(mc.player.containerMenu) == -1,
                5, () -> {}));
        Runnable toggleInheritance = () -> {
            var first = mc.player.containerMenu.getSlot(0);
            Client.click(containerScreen(), first.x + 8, first.y + 23);
        };
        steps.add(new Step("decoration-toggle", toggleInheritance, () -> !DecorationFixture.inherited(mc.player.containerMenu),
                8, () -> capture("decoration-toggle", source)));
        steps.add(new Step("decoration-server-toggle", () -> server(p ->
                require(!DecorationFixture.inherited(p.containerMenu) && DecorationFixture.color(p.containerMenu) == -1,
                        "Native inheritance or tint clear didn't reach server")),
                () -> true, 3, () -> {}));
        steps.add(new Step("decoration-restore", toggleInheritance, () -> DecorationFixture.inherited(mc.player.containerMenu),
                6, () -> server(p -> require(DecorationFixture.inherited(p.containerMenu), "Native trim link was not restored"))));
        steps.add(new Step("decoration-pickup-material", () -> Client.click(containerScreen(), mc.player.containerMenu.slots.stream()
                .filter(s -> s.getItem().is(Items.COBBLESTONE)).findFirst().orElseThrow()),
                () -> mc.player.containerMenu.getCarried().getCount() == DecorationFixture.MATERIAL_COUNT, 5, () -> {}));
        steps.add(new Step("decoration-preview", () -> Client.click(containerScreen(), mc.player.containerMenu.getSlot(0)),
                () -> mc.player.containerMenu.getCarried().isEmpty() && DecorationFixture.result(mc.player.containerMenu).getItem().is(decorationBarrel()),
                8, () -> capture("decoration-preview", source)));
        steps.add(new Step("decoration-output", () -> Client.click(containerScreen(), DecorationFixture.result(mc.player.containerMenu)),
                () -> mc.player.containerMenu.getCarried().is(decorationBarrel()) && DecorationFixture.consumed(mc.player.containerMenu),
                8, () -> capture("decoration-output", source)));
        steps.add(new Step("decoration-store", () -> Client.click(containerScreen(), mc.player.containerMenu.slots.stream()
                .filter(s -> s.container == mc.player.getInventory() && s.getContainerSlot() == 9).findFirst().orElseThrow()),
                () -> mc.player.containerMenu.getCarried().isEmpty(), 5, () -> server(p ->
                    require(DecorationFixture.consumed(p.containerMenu) && p.getInventory().getItem(9).is(decorationBarrel())
                            && p.getInventory().getItem(10).isEmpty(), "Native barrel or material accounting mismatch"))));
    }

    private void place(ServerPlayer player, String id) {
        if (id.startsWith("computercraft:")) {
            var mode = id.equals("computercraft:computer_command") ? net.minecraft.world.level.GameType.CREATIVE
                    : net.minecraft.world.level.GameType.SURVIVAL;
            player.setGameMode(mode);
        }
        var block = Client.block(id);
        require(block != null && block != Blocks.AIR, "Missing block " + id);
        var level = Client.level(player);
        if (id.startsWith("botanypots:")) HostFixture.preparePot(player, level, origin);
        if (plan.scenario.equals("cataclysm")) CataclysmFixture.stock(player);
        if (plan.scenario.equals("workbenches")) {
            Workbenches.place(player, level, origin, block, id);
            return;
        }
        if (plan.scenario.equals("pantry") || id.equals(plan.blocks.get(HostFixture.RICE.label))
                || id.equals(plan.blocks.get(HostFixture.PRESENT))) {
            HostFixture.preparePantry(player, level, origin, id);
            level.setBlockAndUpdate(origin, block.defaultBlockState());
            return;
        }
        // A cloche and the two turrets each own the block above the base.
        // Dismantle that stack before constructing its replacement.
        if (plan.scenario.equals("engineering")) level.setBlockAndUpdate(origin, Blocks.AIR.defaultBlockState());
        if (id.equals("immersiveengineering:item_batcher")) EngineeringFixture.supply(player);
        if (plan.scenario.equals("productive"))
            ProductiveFixture.prepare(player, level, origin, id, Client::block, Client::item, plan.minecraft);
        if (id.startsWith("agritechevolved:") || plan.scenario.equals("equipment") || plan.scenario.equals("coven")) {
            MachineTransfer.placeStation(player, level, origin, id, block, Client::item);
            return;
        }
        if (id.startsWith("bibliocraft:")) {
            BiblioFixture.place(player, level, origin, id, block, Client::item);
            return;
        }
        if (id.startsWith("securitycraft:")) {
            OwnedDeviceFixture.place(player, level, origin, id, block, plan.minecraft, Client::item);
            return;
        }
        if (id.startsWith("classicpipes:")) {
            ClassicPipeFixture.place(player, level, origin, id, Client::block);
            return;
        }
        var initial = block.defaultBlockState();
        if (id.equals("playershells:shell_forge")) initial = initial.setValue(
                    net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF,
                    net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER);
        // The outgoing copper furnace otherwise drops its ore into the player's hotbar.
        if (plan.scenario.equals("furnaces") && level.getBlockEntity(origin) instanceof Container previous)
            previous.clearContent();
        if (plan.scenario.equals("bumblezone")) BumblezoneFixture.prepare(player, level, origin, id);
        level.setBlock(origin, initial, 3);
        block.setPlacedBy(level, origin, level.getBlockState(origin), player, new ItemStack(block.asItem()));
        if (plan.scenario.equals("bumblezone")) return;
        if (VitaeFixture.SEAL.equals(id)) {
            VitaeFixture.seal(player, level, origin, Client.item(VitaeFixture.KEY));
            return;
        }
        if (plan.scenario.equals("create") || plan.scenario.equals("fly")) org.siu.fixture.FlyMenu.keeper(level, origin, player, id, Client::block);
        if (plan.scenario.equals("miaddons") || plan.scenario.equals("create") || plan.scenario.equals("fly")) return;
        if (id.equals("tempad:metronome")) {
            TempadFixture.power(player, level.getBlockEntity(origin));
            return;
        }
        if (plan.scenario.equals("fishing")) {
            if (id.equals("selling_bin:selling_bin")) {
                player.getInventory().setItem(9, new ItemStack(Client.item(SellingFixture.PEARL), 2));
                player.inventoryMenu.broadcastFullState();
            }
            if (id.equals("starcatcher:tackle_box")) {
                player.getInventory().setItem(9, new ItemStack(Client.item("starcatcher:starcatcher_rod")));
                player.inventoryMenu.broadcastFullState();
            }
            return;
        }
        if (plan.scenario.equals("vitae")) {
            VitaeFixture.prepare(player, id);
            return;
        }
        if (plan.scenario.equals("forcecraft")) {
            ForceCraftFixture.prepare(player, id, plan.minecraft, Client::item);
            return;
        }
        if (plan.scenario.equals("mgu")) {
            GrindingFixture.prepare(player, id, Client::item);
            return;
        }
        if (plan.scenario.equals("modbees")) {
            ModularBeeFixture.structure(player, level, origin, id, Client::block);
            return;
        }
        if (plan.scenario.equals("productive")) {
            ProductiveFixture.structure(level, origin, id, Client::block);
            return;
        }
        var entity = level.getBlockEntity(origin);
        if (DungeonStorage.of(id) != null) {
            DungeonStorage.of(id).stock(level, origin);
            return;
        }
        if (id.startsWith("playershells:")) {
            boolean forge = id.equals("playershells:shell_forge");
            ShellFixture.supply(player, entity, new ItemStack(Client.item(ShellFixture.sample(forge))), forge, plan.minecraft);
        }
        if (entity instanceof Container container) {
            container.clearContent();
            // These machines are loaded through their input slots after opening.
            if (plan.scenario.equals("railvoid")) return;
            if (plan.scenario.equals("hosted") || plan.scenario.equals("atm10")) {
                for (var target : HostFixture.values()) if (id.equals(plan.blocks.get(target.label))) return;
            }
            var aetherCycle = AetherFixture.Cycle.find(plan.scenario, id);
            if (aetherCycle != null) {
                aetherCycle.seed(player, Client::item);
            } else if (plan.scenario.equals("adastra")) {
                AstraMachine.supply(id, container, player, Client::item);
            } else if (id.startsWith("iceandfire:")) {
                MythMachine.supply(id, container, Client::item);
            } else if (id.startsWith("ironfurnaces:")) {
                if (id.equals("ironfurnaces:copper_furnace")) container.setItem(0, new ItemStack(Items.RAW_IRON));
            } else if (id.startsWith("eternal_starlight:")) {
                StarlightFixture.find(id).seed(container);
            } else if (id.equals("computercraft:printer")) {
                container.setItem(0, new ItemStack(Client.item("minecraft:black_dye")));
                container.setItem(1, new ItemStack(Items.PAPER));
            } else if (id.equals("computercraft:disk_drive")) {
                container.setItem(0, new ItemStack(Client.item("minecraft:music_disc_13")));
            // A populated Nexus dispenses its stored item before opening any menu.
            } else if (!id.equals(ArsFixture.NEXUS) && !id.equals("disenchanting_table:disenchanting_table")
                    && !id.startsWith("stellaris:") && !SilentWork.needsEmptyInput(id)
                    && !id.startsWith("aether_ii:") && !id.startsWith("energizedpower:") && !id.startsWith("computercraft:computer_") && !id.startsWith("computercraft:turtle_")
                    && container.getContainerSize() > 0) {
                container.setItem(0, FurnitureFixture.sample(id));
            }
        }
        if (id.equals("ae2:sky_stone_chest")) {
            try {
                var storage = entity.getClass().getMethod("getInternalInventory").invoke(entity);
                storage.getClass().getMethod("setItemDirect", int.class, ItemStack.class)
                        .invoke(storage, 0, new ItemStack(Items.DIRT, 32));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot seed native Sky Stone Chest", failure);
            }
        }
    }

    private void server(Consumer<ServerPlayer> action) {
        var integrated = mc.getSingleplayerServer();
        pending = CompletableFuture.runAsync(() -> action.accept(integrated.getPlayerList().getPlayers().get(0)),
                integrated);
    }

    private AbstractContainerScreen<?> containerScreen() {
        if (Client.screen(mc) instanceof AbstractContainerScreen<?> screen && screen.getMenu() == mc.player.containerMenu)
            return screen;
        throw new IllegalStateException("Unexpected native screen " + Client.screen(mc));
    }

    private void capture(String name, String block) {
        var screen = containerScreen();
        var menu = screen.getMenu();
        if (name.equals(CABLE)) {
            try {
                require(menu.getClass().getMethod("getSide").invoke(menu) == Direction.SOUTH,
                        "Expected the connected south arm, not the default north side");
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Missing Powah cable side", failure);
            }
        }
        String key = menu == mc.player.inventoryMenu ? "minecraft:inventory"
                : screen instanceof CreativeModeInventoryScreen ? "minecraft:creative"
                : screen.getClass().getName().equals(CrashUtilitiesFixture.VIEWER) ? ""
                : name.equals(CataclysmFixture.PET) && CataclysmFixture.companion(menu) ? ""
                : plan.scenario.equals("fly") && name.startsWith("fly-") ? org.siu.fixture.FlyMenu.key(menu)
                : BuiltInRegistries.MENU.getKey(menu.getType()).toString();
        frames.put(name, new Frame(block, screen.getClass().getName(), key, menu.slots.size(),
                mc.getWindow().getGuiScale(), System.currentTimeMillis() - started));
        saveFrame(name);
    }

    private void saveFrame(String name) {
        var saved = new CompletableFuture<Void>();
        pending = saved;
        Client.capture(mc, image -> {
            try (image) {
                image.writeToFile(output.resolve("screenshots").resolve(name + ".png"));
                saved.complete(null);
            } catch (Exception failure) {
                saved.completeExceptionally(failure);
            }
        });
    }

    void tick() {
        if (finished || ++ticks < 15) return;
        mc = Minecraft.getInstance();
        try {
            Client.clearToasts(mc);
            if (step == null && mc.player == null && Client.overlay(mc)) return;
            if (!pending.isDone()) {
                checkDeadline();
                return;
            }
            pending.join();
            if (step == null) {
                step = steps.pollFirst();
                if (step == null) {
                    finish("passed");
                    return;
                }
                // Full-pack JEI registration blocks the first world ticks and resource reload.
                boolean loading = switch (step.name) {
                    case "world-create-and-connect" -> true;
                    case "world-fixture", "dismiss-loading-screen", "pack-inventory", "pack-recipes-ready", "resource-pack-reload" ->
                            plan.scenario.startsWith("atm");
                    default -> false;
                };
                deadline = System.currentTimeMillis() + (loading ? 300000 : 45000);
                settled = 0;
                System.out.println("ATM_REFERENCE_STEP " + step.name);
                step.start.run();
                if (!pending.isDone()) return;
                pending.join();
            }
            if (!step.ready.getAsBoolean()) {
                // JEI can block rendering for over a minute. A completed operation must
                // still get its settling ticks when that synchronous work returns.
                checkDeadline();
                settled = 0;
            } else if (settled++ >= step.ticks) {
                step.finish.run();
                step = null;
            }
        } catch (Throwable failure) {
            failure.printStackTrace();
            finish("failed");
        }
    }

    private void checkDeadline() {
        if (System.currentTimeMillis() > deadline)
            throw new IllegalStateException("Timed out at " + (step == null ? "async completion" : step.name)
                    + ", screen " + Client.screen(mc)
                    + (mc.player == null ? "" : ", hand " + mc.player.getMainHandItem()
                            + ", sneaking " + mc.player.isShiftKeyDown() + ", menu " + mc.player.containerMenu)
                    + (origin == null || mc.level == null ? "" : ", block " + mc.level.getBlockState(origin))
                    + (step == null ? "" : McJtyFixture.describe(mc.level, origin, step.name)));
    }

    private void finish(String status) {
        finished = true;
        try {
            var report = Map.of("plan", plan, "status", status, "loadedMods", loaded, "frames", frames,
                    "closedBlocks", closed, "gatedBlocks", gated, "elapsedMs", System.currentTimeMillis() - started,
                    "ccCodeSource", List.of("cc", "ccnext", "atm10").contains(plan.scenario) && loaded.containsKey("computercraft")
                            ? ComputerMedia.codeSource() : "",
                    "lastStep", step == null ? "async completion" : step.name);
            Files.writeString(output.resolve("results.json"), gson.toJson(report));
        } catch (IOException failure) {
            throw new IllegalStateException("Unable to record native observations", failure);
        } finally {
            mc.stop();
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }
}
