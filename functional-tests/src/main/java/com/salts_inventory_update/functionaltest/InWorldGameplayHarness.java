package com.salts_inventory_update.functionaltest;

import com.google.gson.GsonBuilder;
import com.salts_inventory_update.SaltsInventoryUpdate;
import com.salts_inventory_update.VersionInfo;
import com.salts_inventory_update.client.InventoryDesktopScreen;
import com.salts_inventory_update.client.DesktopContainerClient;
import com.salts_inventory_update.client.DesktopContainerSession;
import com.salts_inventory_update.client.SaltsInventoryConfig;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.network.DesktopPackets;
import com.salts_inventory_update.platform.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.*;
import org.siu.fixture.MountedStorageFixture;
import org.siu.fixture.DecorationFixture;
import org.siu.fixture.CreativeSectionsFixture;
import org.siu.fixture.CreativeCategoriesFixture;
import org.siu.fixture.StarlightFixture;
import org.siu.fixture.MahouFixture;
import org.siu.fixture.ApplianceFixture;
import org.siu.fixture.WorkshopFixture;
import org.siu.fixture.OccultismFixture;
import org.siu.fixture.OccultNetwork;
import org.siu.fixture.FireproofBoat;
import org.siu.fixture.OccultGuide;
import org.siu.fixture.SpiritFixture;
import org.siu.fixture.SatchelFixture;
import org.siu.fixture.TransmogFixture;
import org.siu.fixture.RelicsFixture;
import org.siu.fixture.CreativeInput;
import org.siu.fixture.LightsFixture;
import org.siu.fixture.WitcheryFixture;
import org.siu.fixture.FastBenchFixture;
import org.siu.fixture.StationFixture;
import org.siu.fixture.LootrFixture;
import org.siu.fixture.ScanFixture;
import org.siu.fixture.MovingStorageFixture;
import org.siu.fixture.MekanismStructures;
import org.siu.fixture.MekanismDevices;
import org.siu.fixture.MagnetFixture;
import org.siu.fixture.PowahFixture;
import org.siu.fixture.RefinedFixture;
import org.siu.fixture.KitchenFixture;
import org.siu.fixture.NeuralFixture;
import org.siu.fixture.RefinedGear;
import org.siu.fixture.StepCrafterFixture;
import org.siu.fixture.DankFixture;
import org.siu.fixture.HostedInput;
import org.siu.fixture.MeterFixture;
import org.siu.fixture.DrawerFixture;
import org.siu.fixture.EnergizedFixture;
import org.siu.fixture.EnderIoFixture;
import org.siu.fixture.FurnitureFixture;
import org.siu.fixture.EnderIoFixture.Bundle;
import org.siu.fixture.CraftingTweakFixture;
import org.siu.fixture.ExtendedAeFixture;
import org.siu.fixture.WirelessTerminalFixture;
import org.siu.fixture.UniversalTerminalFixture;
import org.siu.fixture.AeCardFixture;
import org.siu.fixture.WirelessTerminalFixture.PatternAmount;
import org.siu.fixture.AeCraftingTreeFixture;
import org.siu.fixture.GigaProviderFixture;
import org.siu.fixture.AePartFixture;
import org.siu.fixture.AeNetworkFixture;
import org.siu.fixture.AeRequesterFixture;
import org.siu.fixture.AeRequesterFixture.RequestState;
import org.siu.fixture.StickFixture;
import org.siu.fixture.AeFluxFixture;
import org.siu.fixture.AeKeyFixture;
import org.siu.fixture.AeArcaneFixture;
import org.siu.fixture.AePatternNameFixture;
import org.siu.fixture.AeArmorFixture;
import org.siu.fixture.ReactionChamberFixture;

/** Opt-in in-world QA. Uses disposable worlds, real menu capture, GUI callbacks,
 * authenticated packets, authoritative server assertions and game framebuffer captures.
 * This class and all test instrumentation are excluded from production artifacts.
 */
public final class InWorldGameplayHarness {
    private record Step(String name, Runnable start, BooleanSupplier ready, Runnable verify, int settleTicks) { }
    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static final List<Map<String,Object>> RESULTS = Collections.synchronizedList(new ArrayList<>());
    private static Step active;
    private static boolean initialized;
    private static volatile boolean finished, worldConnected, clientReady;
    private static volatile long lastClientTick;
    private static long startedAt, stepStarted;
    private static int elapsedTicks, settle;
    private static Path output;
    private static Minecraft mc;
    private static CompletableFuture<?> task;
    private static BlockPos origin, networkStoragePos;
    private static Object activeWindow;
    private static DesktopContainerSession activeSession;
    private static int clicks;
    private static int beforeX, beforeY, beforeWidth, beforeHeight;
    private static int beforeExtra;
    private static Runnable clearQaToasts=()->{};
    private static com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess tooltipProbeOriginal;
    private static final java.util.concurrent.atomic.AtomicInteger TOOLTIP_PROBE_DRAWS=new java.util.concurrent.atomic.AtomicInteger();
    private static final java.util.concurrent.atomic.AtomicInteger PENDING_CAPTURES=new java.util.concurrent.atomic.AtomicInteger();
    private static final Map<String,Consumer<Path>> CAPTURE_CHECKS=new java.util.concurrent.ConcurrentHashMap<>();
    private static final String SCENARIO = Optional.ofNullable(System.getenv("SIU_QA_SCENARIO")).orElse("core");
    private static final boolean AE_FABRIC = SCENARIO.equals("aefabric");
    private static final boolean AE_ADDONS = AE_FABRIC || SCENARIO.equals("aeaddons") || SCENARIO.equals("aeflux")
            || SCENARIO.equals("aekeys") || SCENARIO.equals("aearcane");
    private static final boolean TOMS_PICKUP_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_TOMS_PICKUP_ONLY"));
    private static final boolean MOUSE_TWEAKS_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_MOUSE_TWEAKS_ONLY"));
    private static final boolean MT_ABSENT = "true".equalsIgnoreCase(System.getenv("SIU_QA_MOUSE_TWEAKS_ABSENT"));
    private static final boolean MANUAL_MOUSE_TWEAKS = "true".equalsIgnoreCase(System.getenv("SIU_QA_MANUAL_MOUSE_TWEAKS"));
    private static final boolean HUD_MOVEMENT_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_HUD_MOVEMENT_ONLY"));
    private static final boolean HUD_VISIBILITY_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_HUD_VISIBILITY_ONLY"));
    private static final boolean RAISED_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_RAISED_ONLY"));
    private static final boolean SPATIAL_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_ONLY"));
    private static final boolean SPATIAL_REPORT = "true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_REPORT"));
    private static final boolean WINDOW_WALLS_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_WINDOW_WALLS_ONLY"));
    private static final boolean INVENTORY_SORT_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_INVENTORY_SORT_ONLY"));
    private static final boolean DESKTOP_LOAD = Boolean.parseBoolean(System.getenv("SIU_QA_DESKTOP_LOAD"));
    private static final boolean DESKTOP_LIFECYCLE = Boolean.parseBoolean(System.getenv("SIU_QA_DESKTOP_LIFECYCLE"));
    private static final boolean FULL_CORE = "true".equalsIgnoreCase(System.getenv("SIU_QA_FULL_CORE"));
    private static final String ACCESSORY = Optional.ofNullable(System.getenv("SIU_QA_ACCESSORY")).orElse("");
    private static final boolean WINDOW_CONTROLS_ONLY = INVENTORY_SORT_ONLY || WINDOW_WALLS_ONLY || SPATIAL_ONLY || HUD_MOVEMENT_ONLY || HUD_VISIBILITY_ONLY || RAISED_ONLY || MOUSE_TWEAKS_ONLY || "true".equalsIgnoreCase(System.getenv("SIU_QA_WINDOW_CONTROLS_ONLY"));
    private static final boolean KEYBINDS_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_KEYBINDS_ONLY"));
    private static final boolean BROWSER_SEARCH_ONLY = "true".equalsIgnoreCase(System.getenv("SIU_QA_BROWSER_SEARCH_ONLY"));

    private InWorldGameplayHarness() { }
    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;
        output = Path.of(Optional.ofNullable(System.getenv("SIU_QA_OUTPUT")).orElse("gameplay-qa")).toAbsolutePath();
        try { Files.createDirectories(output.resolve("screenshots")); } catch (Exception e) { throw new IllegalStateException(e); }
        startedAt = System.currentTimeMillis();
        com.salts_inventory_update.api.integration.DesktopDiagnostics.listen(event -> {
            if(event.level()==com.salts_inventory_update.api.integration.DesktopDiagnostics.Level.ERROR)
                record("api-error-"+event.operation(),"FAIL",event.owner()+": "+event.message());
        });
        add("world-create-and-connect", InWorldGameplayHarness::createWorld,
            () -> mc.player != null && mc.level != null && mc.getSingleplayerServer() != null,
            () -> {worldConnected=true;check("integrated-server-connected", mc.player != null);}, 40);
        add("desktop-handshake", () -> setNativeScreen(null), DesktopContainerClient::canUseServerSessions,
            () -> check("authenticated-desktop-ready", DesktopContainerClient.canUseServerSessions()), 15);
        if (SCENARIO.equals("ae2-atlas")) {
            System.setProperty("ae2.desktop.qa.variants", "true");
            System.setProperty("ae2.desktop.qa.populated", "true");
            // The rectangular-toolbar reference atlas has 90 views. Expanded
            // historical visual probes add other views and use a separate run.
            System.setProperty("ae2.desktop.qa.visualFixes", "false");
            System.setProperty("ae2.desktop.qa.quit", "false");
        } else {
        add("world-fixture", () -> server(() -> {
            var p = player(); origin = p.blockPosition().offset(2, 0, 0);
            var level = serverLevel(p);
            Object stone = field(ClassFor("net.minecraft.world.level.block.Blocks"), "STONE");
            Object air = field(ClassFor("net.minecraft.world.level.block.Blocks"), "AIR");
            for (int x=-1; x<9; x++) for (int z=-2; z<3; z++) {
                level.setBlock(origin.offset(x,-1,z), (net.minecraft.world.level.block.state.BlockState)call(stone,"defaultBlockState"),3);
                for(int y=0;y<5;y++) level.setBlock(origin.offset(x,y,z),(net.minecraft.world.level.block.state.BlockState)call(air,"defaultBlockState"),3);
            }
            p.getInventory().clearContent(); p.inventoryMenu.setCarried(ItemStack.EMPTY);
            command("gamerule doDaylightCycle false"); command("time set noon"); command("weather clear");
            return null;
        }), InWorldGameplayHarness::taskDone, () -> check("disposable-fixture-ready", origin != null), 10);
        if (DESKTOP_LOAD) new DesktopLoad().schedule();
        else if (DESKTOP_LIFECYCLE) new DesktopLifecycle().schedule();
        else if (!WINDOW_CONTROLS_ONLY && !Boolean.parseBoolean(System.getenv("SIU_QA_INTEGRATION_ONLY"))) {
        addLocalWindows();
        addExpansion();
        addContainer("chest", "minecraft:chest", 0);
        addChestInteractions();
        for (String block : List.of("trapped_chest","barrel","ender_chest","shulker_box","hopper","dispenser","dropper",
            "furnace","blast_furnace","smoker","brewing_stand","crafting_table","enchanting_table","anvil","grindstone",
            "loom","smithing_table","stonecutter","cartography_table","beacon","crafter")) {
            if (block.equals("crafter") && VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) continue;
            addContainer(block, "minecraft:"+block, 0);
        }
        for(String mount:List.of("horse","donkey","llama","camel"))addMount(mount);
        }
        if (!DESKTOP_LOAD && !DESKTOP_LIFECYCLE && !WINDOW_CONTROLS_ONLY) addIntegrations();
        if (!DESKTOP_LOAD && !DESKTOP_LIFECYCLE && !TOMS_PICKUP_ONLY && !WINDOW_CONTROLS_ONLY) {
        add("resource-pack-reload", () -> {
            closeWindows(); task=(CompletableFuture<?>)call(mc,"reloadResourcePacks");
        }, () -> taskDone() && overlay()==null,
            () -> check("desktop-ready-after-resource-reload",DesktopContainerClient.canUseServerSessions()), 15);
        add("inventory-after-resource-reload", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
            () -> windowKind("INVENTORY")!=null, () -> capture("inventory-after-resource-reload"), 10);
        add("final-state-and-save", () -> { closeWindows(); server(() -> { player().inventoryMenu.setCarried(ItemStack.EMPTY); return null; }); },
            InWorldGameplayHarness::taskDone, () -> capture("final-world"), 10);
        }
        }
        if ("true".equalsIgnoreCase(System.getenv("SIU_QA_CHEST_CLOSE_ONLY"))) {
            // Keep only world creation, handshake and the disposable block fixture.
            while (STEPS.size() > 3) STEPS.removeLast();
            addChestCloseRegression();
        }
        if (WINDOW_CONTROLS_ONLY) {
            while (STEPS.size() > 3) STEPS.removeLast();
            if ("true".equalsIgnoreCase(System.getenv("SIU_QA_NATIVE_VIEW"))) addNativeViewRegression();
            else if (INVENTORY_SORT_ONLY) addInventorySortRegression();
            else if (WINDOW_WALLS_ONLY) {
                addWindowWallsRegression();
                if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_WITH_REGRESSION"))&&wallsSpatial()) addSpatialRegression();
            }
            else if (SPATIAL_ONLY) {
                if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_COMPLETE"))) {
                    addSpatialTransitions();
                    addWindowWallsRegression();
                    addSpatialRegression();
                }
                else if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_TRANSITIONS"))) {
                    addSpatialTransitions();
                    if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_WITH_REGRESSION")))addSpatialRegression();
                }
                else if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_HOTBAR_PROBE"))) addSpatialHotbarProbe();
                else if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_FINDINGS"))) addSpatialFindingsRegression();
                else addSpatialRegression();
            }
            else if (HUD_MOVEMENT_ONLY || HUD_VISIBILITY_ONLY) addHudVisibilityRegression();
            else if (RAISED_ONLY) addRaisedHudRegression();
            else if (MANUAL_MOUSE_TWEAKS) addManualMouseTweaksFixture();
            else if (MOUSE_TWEAKS_ONLY) addMouseTweaksRegression();
            else if (KEYBINDS_ONLY) addKeybindsRegression();
            else addWindowControlsRegression();
        }
        if ("true".equalsIgnoreCase(System.getenv("SIU_QA_MT_WHEEL_ONLY"))) {
            var allowed=java.util.Set.of("world-create-and-connect","desktop-handshake","world-fixture","mt-configure","fixture-mt-chest","open-mt-chest","mt-api-detection","mt-seed-native","mt-lmb-collect","mt-seed-shift-lmb","mt-shift-lmb","mt-seed-wheel","mt-wheel-push","mt-wheel-pull","mt-wheel-fractional","mt-wheel-disabled","mt-final-cleanup");
            STEPS.removeIf(step -> !allowed.contains(step.name()));
        }
        if (BROWSER_SEARCH_ONLY) {
            while (STEPS.size() > 3) STEPS.removeLast();
            addAncientRemnantsSearchRegression();
        }
        if(SPATIAL_ONLY && "true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_CONTROLS_ONLY"))) {
            var setup=Set.of("world-create-and-connect","desktop-handshake","world-fixture","spatial-configure","fixture-spatial-chest","open-spatial-chest","spatial-inventory-window","spatial-third-person-panel","spatial-hidden-selection","spatial-close");
            STEPS.removeIf(s->!setup.contains(s.name())&&!s.name().startsWith("spatial-movement-")&&!s.name().startsWith("spatial-gameplay-")&&!s.name().startsWith("spatial-rebound-")&&!s.name().startsWith("spatial-hold-"));
        }
        if(SPATIAL_REPORT && "true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_SCALE_ONLY"))) {
            var allowed=Set.of("world-create-and-connect","desktop-handshake","world-fixture","spatial-configure","fixture-spatial-chest","open-spatial-chest","spatial-inventory-window","spatial-third-person-panel","spatial-report-gui-scale-three","spatial-report-gui-scale-two","spatial-close");
            STEPS.removeIf(s->!allowed.contains(s.name()));
        }
        if (!ACCESSORY.isEmpty()) {
            while (STEPS.size() > 3) STEPS.removeLast();
            if (ACCESSORY.equals("curios")) addCuriosRegression();
            else if (ACCESSORY.equals("trinkets")) addTrinketsRegression();
            else throw new IllegalArgumentException("Unknown native accessory fixture");
        }
        if (FULL_CORE) {
            if (!SCENARIO.equals("core") || WINDOW_CONTROLS_ONLY)
                throw new IllegalStateException("Complete Core QA requires the unrestricted standalone Core scenario");
            // Execute the existing feature regressions after the complete native-menu suite.
            // Each group restores its own fixture; no tests are selected out of the full run.
            addChestCloseRegression();
            addWindowControlsRegression();
            addKeybindsRegression();
            addInventorySortRegression();
            addHudVisibilityRegression();
            addWindowWallsRegression();
        }
        com.salts_inventory_update.api.client.desktop.DesktopClientApi.onClientStarted(client->clientReady=true);
        ClientTickEvents.END_CLIENT_TICK.register(InWorldGameplayHarness::tick);
        Thread watchdog=new Thread(()->{
            int samples = 0;
            long previous = 0;
            while(!finished){
                try{Thread.sleep(1000L);}catch(InterruptedException e){return;}
                long tick = lastClientTick;
                long now = System.nanoTime();
                if (tick != 0 && samples < 4 && now - tick > 90_000_000_000L
                        && (previous == 0 || now - previous > 45_000_000_000L)) {
                    previous = now;
                    captureStall(++samples, (now - tick) / 1_000_000_000L);
                }
                if(mc!=null&&worldConnected&&mc.player==null&&!finished)mc.execute(()->{
                    if(!finished&&mc.player==null){record("unexpected-disconnect","FAIL","Client disconnected during gameplay QA");finish();}
                });
            }
        },"SIU gameplay QA disconnect watchdog");watchdog.setDaemon(true);watchdog.start();
        SaltsInventoryUpdate.LOGGER.info("SIU_GAMEPLAY_START scenario={} mc={} output={}",SCENARIO,VersionInfo.MINECRAFT_VERSION,output);
    }

    private static DesktopWindowHandle accessoryCharacter() {
        return DesktopClientApi.currentWorkspace().orElseThrow().windows().stream()
            .filter(w -> w.kind()==DesktopWorkspaceWindow.Kind.CHARACTER).findFirst().orElseThrow().handle();
    }
    private static void accessoryOpen() {
        InventoryDesktopScreen.openOrToggleInventory(mc);
        InventoryDesktopScreen.openOrToggleCharacter(mc);
        accessoryCharacter().moveTo(20,200);
        DesktopClientApi.currentWorkspace().orElseThrow().windows().stream()
            .filter(w -> w.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY)
            .forEach(w -> w.handle().moveTo(330,250));
    }
    private static void accessoryPlayerClick(int slot,int button) {
        var p=slotPoint(0,slot,windowKind("INVENTORY"));
        spatialMove(p[0]*mc.getWindow().getGuiScale(),p[1]*mc.getWindow().getGuiScale(),0,0);
        mouse("mouseClicked",p[0],p[1],button,0,0);mouse("mouseReleased",p[0],p[1],button,0,0);
    }
    private static void accessorySeed() {
        player().getInventory().clearContent();player().inventoryMenu.setCarried(ItemStack.EMPTY);
        player().getInventory().setItem(9,new ItemStack(Items.DIAMOND,4));
        player().getInventory().setItem(10,new ItemStack(Items.IRON_INGOT,3));
        player().inventoryMenu.broadcastFullState();mtSync();
    }
    private static Object curiosInventory(Object p) {
        Object maybe=call(ClassFor("top.theillusivec4.curios.api.CuriosApi"),"getCuriosInventory",p);
        if(!(maybe instanceof Optional<?>))maybe=call(maybe,"resolve");
        return ((Optional<?>)maybe).orElseThrow();
    }
    private static Object curiosGroup(Object p) {
        return ((Optional<?>)call(curiosInventory(p),"getStacksHandler","ring")).orElseThrow();
    }
    private static DesktopContainerSession curiosSession() {
        return sessions().stream().filter(s -> s.menu().getClass().getSimpleName().equals("CuriosDesktopMenu")).findFirst().orElse(null);
    }
    private static void curiosActivate() {
        activeSession=curiosSession();activeWindow=windowSession(activeSession.sessionId());
    }
    private static int curiosFirstSlot() {
        Object slot=((List<?>)call(currentSession().menu(),"displayedSlots")).get(0);
        return (slot instanceof Slot nativeSlot ? nativeSlot : (Slot)field(slot,"nativeSlot")).index;
    }
    private static void curiosCapacity(int count) {
        Object group=curiosGroup(player());
        String modifierClass="net.minecraft.world.entity.ai.attributes.AttributeModifier";
        Object id,modifier;
        if(VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) {
            id=UUID.fromString("f773e7bb-a3e6-4e6d-b1b1-ac19cfc3bd52");
            modifier=construct(ClassFor(modifierClass),id,"Salts disposable capacity QA",(double)count-8,
                enumValue(modifierClass+"$Operation","ADDITION"));
        } else {
            Class<?> identifier;
            try{identifier=ClassFor("net.minecraft.resources.Identifier");}
            catch(IllegalStateException legacy){identifier=ClassFor("net.minecraft.resources.ResourceLocation");}
            id=call(identifier,"fromNamespaceAndPath","salts_gameplay_qa","capacity");
            modifier=construct(ClassFor(modifierClass),id,(double)count-8,enumValue(modifierClass+"$Operation","ADD_VALUE"));
        }
        call(group,"removeModifier",id);
        if(count!=8)call(group,"addPermanentModifier",modifier);
        call(group,"update");
    }
    private static Object curiosContext() {
        return call(screen(),"apiContext",windowSession(currentSession().sessionId()),null,Integer.MIN_VALUE,Integer.MIN_VALUE);
    }
    private static Object curiosRightmostCell() {
        Object w=windowSession(currentSession().sessionId()),definition=field(w,"apiDefinition"),context=curiosContext();
        return ((List<?>)call(definition,"cells",context)).stream()
            .filter(cell -> (Boolean)call(call(cell,"slot"),"canToggleRender"))
            .max(Comparator.comparingInt(cell -> ((Number)call(cell,"x")).intValue())).orElseThrow();
    }
    private static void curiosToggleRightmost() {
        Object cell=curiosRightmostCell();
        Object nativeSlot=call(cell,"slot");
        double x=((Number)call(cell,"x")).intValue()+19,y=((Number)call(cell,"y")).intValue()+2;
        Object w=windowSession(currentSession().sessionId());
        record("curios-toggle-dispatch","INFO","group="+field(nativeSlot,"group")+", index="+field(nativeSlot,"accessoryIndex")
            +", visibleBefore="+call(nativeSlot,"getRenderStatus")+", transportReady="+DesktopClientApi.canDispatchOptimisticMutationNow()
            +", windowHit="+(call(screen(),"windowAt",x,y)==w)+", hostScrollbar="+call(screen(),"storageScrollbarContains",w,x,y)
            +", titleControl="+call(screen(),"titleBarControlAt",w,x,y));
        clickAt(x,y);
    }
    private static boolean curiosRightmostVisible() {
        return (Boolean)call(call(curiosRightmostCell(),"slot"),"getRenderStatus");
    }
    private static void curiosVisibilityChecks(String label) {
        add(label+"-geometry",()->{},()->true,()->{
            Object w=windowSession(currentSession().sessionId()),cell=curiosRightmostCell();
            int right=((Number)call(cell,"x")).intValue()+20;
            Object layout=call(field(w,"apiDefinition"),"layout",curiosContext());
            int columns=((Number)call(layout,"columns")).intValue();
            check(label+"-native-toggle-present",(Boolean)call(call(cell,"slot"),"canToggleRender"));
            check(label+"-rightmost-column",((Number)call(cell,"x")).intValue()==number(w,"x")+8+(columns-1)*18);
            int clip=number(w,"x")+6+((Number)call(layout,"viewportWidth",number(w,"width"))).intValue();
            check(label+"-all-eight-pixels-inside-clip",right<=clip);
            capture(label+"-before");
        },4);
        add(label+"-last-pixel-click",InWorldGameplayHarness::curiosToggleRightmost,
            ()->!curiosRightmostVisible(),()->{check(label+"-no-item-pickup",carried()==0);capture(label+"-off");},8);
        add(label+"-restore",InWorldGameplayHarness::curiosToggleRightmost,
            InWorldGameplayHarness::curiosRightmostVisible,()->{},8);
    }
    private static void addCuriosRegression() {
        add("curios-native-fixture",()->{
            closeWindows();SaltsInventoryConfig.update(c -> {c.allowResizing=true;c.returnHotbarToInventory=false;c.persistentWindows=false;});
            server(()->{accessorySeed();check("curios-native-types",((Map<?,?>)call(curiosInventory(player()),"getCurios")).size()==11);return null;});
        },InWorldGameplayHarness::taskDone,()->{},8);
        add("curios-open-character",InWorldGameplayHarness::accessoryOpen,()->windowKind("CHARACTER")!=null,()->{},8);
        add("curios-open-native-panel",()->dispatchMovementKey("KEY_G","PRESS"),
            ()->curiosSession()!=null,()->{curiosActivate();capture("curios-equipment-all-types");},12);
        add("curios-shortcut-repeat",()->dispatchMovementKey("KEY_G","REPEAT"),()->true,()->{
            check("curios-shortcut-repeat-does-not-close",curiosSession()!=null);dispatchMovementKey("KEY_G","RELEASE");
        },8);
        add("curios-joined-layout",()->{},()->true,()->{
            var owner=accessoryCharacter().state();Object panel=windowSession(currentSession().sessionId());
            check("curios-equal-width",number(panel,"width")==owner.width());
            check("curios-four-pixel-gap",number(panel,"y")+number(panel,"height")+4==owner.y());
            check("curios-cosmetics-present",(Boolean)call(currentSession().menu(),"hasCosmetics"));
            check("curios-all-native-types-displayed",((List<?>)call(currentSession().menu(),"displayedSlots")).size()==35);
        },4);
        curiosVisibilityChecks("curios-rightmost-toggle");
        add("curios-player-pickup",()->accessoryPlayerClick(9,left()),()->carried()==4,()->{},5);
        add("curios-native-equipment-place",()->clickSlot(curiosFirstSlot(),left()),()->carried()==0,()->{
            check("curios-native-slot-received",currentSession().menu().getSlot(curiosFirstSlot()).getItem().is(Items.DIAMOND));capture("curios-equipment-item");
        },6);
        add("curios-native-equipment-pickup",()->clickSlot(curiosFirstSlot(),left()),()->carried()==4,()->{},5);
        add("curios-player-return",()->accessoryPlayerClick(9,left()),()->carried()==0,()->{},5);
        add("curios-cosmetic-tab",()->{
            Object w=windowSession(currentSession().sessionId());clickAt(number(w,"x")+number(w,"width")-22,number(w,"y")-12);
        },()->(Boolean)field(currentSession().menu(),"cosmetics"),()->capture("curios-cosmetics"),8);
        add("curios-cosmetic-pickup",()->accessoryPlayerClick(9,left()),()->carried()==4,()->{},4);
        add("curios-cosmetic-place",()->clickSlot(curiosFirstSlot(),left()),()->carried()==0,()->capture("curios-cosmetic-item"),6);
        add("curios-cosmetic-take",()->clickSlot(curiosFirstSlot(),left()),()->carried()==4,()->{},5);
        add("curios-cosmetic-return",()->accessoryPlayerClick(9,left()),()->carried()==0,()->{},5);
        add("curios-return-equipment-tab",()->{
            Object w=windowSession(currentSession().sessionId());clickAt(number(w,"x")+number(w,"width")-22,number(w,"y")-12);
        },()->!(Boolean)field(currentSession().menu(),"cosmetics"),()->{},8);
        add("curios-native-grow",()->server(()->{curiosCapacity(100);return null;}),
            ()->taskDone() && curiosSession()!=null && curiosSession().menu().slots.size()==254,()->{curiosActivate();capture("curios-overflow");},12);
        add("curios-small-viewport",()->{
            mc.options.guiScale().set(3);resizeHudGui();
        },()->true,()->capture("curios-overflow-small-viewport"),12);
        curiosVisibilityChecks("curios-scrolling-rightmost-toggle");
        add("curios-scroll-bottom",()->{
            Object w=windowSession(currentSession().sessionId());
            scroll((double)number(w,"x")+20,(double)number(w,"y")+20,-200D);
        },()->true,()->{
            Object state=call(curiosContext(),"state");
            check("curios-scroll-offset-positive",number(state,"scrollRow")>0);capture("curios-overflow-scrolled");
        },6);
        add("curios-joined-four-walls",()->{
            if(accessoryCharacter().state().locked()) accessoryCharacter().request(DesktopWindowAction.UNLOCK);
            check("curios-left-move-accepted",accessoryCharacter().moveTo(-999,-999));
        },()->true,()->{
            Object w=windowSession(currentSession().sessionId());
            check("curios-top-tab-on-screen",number(w,"y")>=23);
            check("curios-left-on-screen",number(w,"x")>=0);
        },6);
        add("curios-joined-bottom-right",()->{
            check("curios-right-move-accepted",accessoryCharacter().moveTo(99999,99999));
        },()->{
            var owner=accessoryCharacter().state();
            return owner.x()+owner.width()==screen().width&&owner.y()+owner.height()==screen().height;
        },()->{
            var owner=accessoryCharacter().state();
            check("curios-reaches-right-wall",owner.x()+owner.width()==screen().width);
            check("curios-reaches-bottom-wall",owner.y()+owner.height()==screen().height);
            check("curios-right-on-screen",owner.x()+owner.width()<=screen().width);
            check("curios-bottom-on-screen",owner.y()+owner.height()<=screen().height);capture("curios-joined-bottom-right");
        },6);
        add("curios-native-shrink",()->server(()->{
            var obsolete=serverMenu();
            Object removed=((List<?>)call(obsolete,"displayedSlots")).stream()
                .max(Comparator.comparingInt(slot->number(slot,"accessoryIndex"))).orElseThrow();
            Slot removedSlot=removed instanceof Slot nativeSlot?nativeSlot:(Slot)field(removed,"nativeSlot");
            check("curios-stale-click-fixture-index",number(removed,"accessoryIndex")==99);
            var reserved=player().getInventory().removeItemNoUpdate(9);
            check("curios-stale-click-fixture-stack",reserved.is(Items.DIAMOND)&&reserved.getCount()==4);
            player().inventoryMenu.setCarried(reserved.copy());obsolete.setCarried(reserved.copy());
            curiosCapacity(8);
            try {
                // The action was queued before capacity changed; process it before
                // the public lifecycle tick replaces this obsolete menu instance.
                Class<?> packet=ClassFor("com.salts_inventory_update.network.DesktopPackets$DesktopClickPayload");
                Class<?> dispatcher=ClassFor("com.salts_inventory_update.server.DesktopContainerSessions");
                Object payload;
                if(packet.getRecordComponents().length==6) {
                    payload=construct(packet,0,activeSession.sessionId(),removedSlot.index,0,"PICKUP",reserved.copy());
                } else {
                    Object sessions=call(dispatcher,"sessions",player());
                    Object session=((Map<?,?>)field(sessions,"sessions")).get(activeSession.sessionId());
                    long nonce=((Number)field(sessions,"connectionNonce")).longValue();
                    long playerToken=((Number)field(sessions,"playerSessionToken")).longValue();
                    long token=((Number)field(session,"sessionToken")).longValue();
                    long mutation=((Number)call(sessions,"nextMutationId")).longValue();
                    // A rejected authorization would never exercise the native menu guard.
                    if(call(dispatcher,"authorizeMenu",player(),sessions,nonce,activeSession.sessionId(),token,
                        obsolete.getStateId(),0L,"queued-click-qa")==null) {
                        throw new IllegalStateException("Queued-click fixture was not authorized");
                    }
                    payload=construct(packet,nonce,mutation,playerToken,activeSession.sessionId(),token,
                        obsolete.getStateId(),0,removedSlot.index,0,"PICKUP",reserved.copy());
                }
                call(dispatcher,"click",player(),payload);
                check("curios-late-click-rejected-safely",true);
            } catch(RuntimeException failure) {
                Throwable cause=failure;
                while(cause.getCause()!=null)cause=cause.getCause();
                record("curios-late-click-rejected-safely","FAIL",cause.toString());
                SaltsInventoryUpdate.LOGGER.error("Curios queued-click regression failed",failure);
            }
            check("curios-late-click-cursor-preserved",ItemStack.matches(reserved,player().inventoryMenu.getCarried()));
            // Restore only the disposable fixture after recording the actual outcome.
            player().getInventory().setItem(9,reserved);
            player().inventoryMenu.setCarried(ItemStack.EMPTY);obsolete.setCarried(ItemStack.EMPTY);
            return null;
        }),
            ()->taskDone() && curiosSession()!=null && curiosSession().menu().slots.size()==70,()->{curiosActivate();capture("curios-shrunk");},10);
        add("curios-close-owner",()->accessoryCharacter().close(),()->curiosSession()==null,()->check("curios-owner-closes-panel",curiosSession()==null),8);
        add("curios-final-conservation",()->server(()->{
            check("curios-diamond-conservation",player().getInventory().getItem(9).getCount()==4);
            check("curios-other-stack-preserved",player().getInventory().getItem(10).getCount()==3);
            check("curios-cursor-empty",player().inventoryMenu.getCarried().isEmpty());return null;
        }),InWorldGameplayHarness::taskDone,InWorldGameplayHarness::closeWindows,5);
    }
    private static void addTrinketsRegression() {
        add("trinkets-native-seed",()->{
            closeWindows();SaltsInventoryConfig.update(c->{c.returnHotbarToInventory=false;c.persistentWindows=false;});
            server(()->{call(ClassFor("com.salts_inventory_update.qa.trinkets.TrinketsQa"),"seed",player());mtSync();return null;});
        },InWorldGameplayHarness::taskDone,()->{},10);
        add("trinkets-open-character",InWorldGameplayHarness::accessoryOpen,()->windowKind("CHARACTER")!=null,()->capture("trinkets-character"),12);
        add("trinkets-offhand-always-present",()->{},()->true,()->{
            var p=slotPoint(0,45,windowKind("CHARACTER"));check("trinkets-real-offhand-hit",p.length==2);
            check("trinkets-native-slots-appended",mc.player.inventoryMenu.slots.size()>48);
        },4);
        add("trinkets-offhand-item-seed",()->server(()->{player().inventoryMenu.getSlot(45).set(new ItemStack(Items.IRON_INGOT,4));player().inventoryMenu.broadcastFullState();mtSync();return null;}),
            ()->taskDone() && mc.player.inventoryMenu.getSlot(45).getItem().getCount()==4,()->{},6);
        add("trinkets-offhand-pickup",()->{var p=slotPoint(0,45,windowKind("CHARACTER"));clickAt(p[0],p[1]);},()->carried()==4,()->{},5);
        add("trinkets-offhand-return",()->{var p=slotPoint(0,45,windowKind("CHARACTER"));clickAt(p[0],p[1]);},()->carried()==0,()->capture("trinkets-real-offhand"),5);
        add("trinkets-open-offhand-group",InWorldGameplayHarness::trinketsHoverOffhand,
            ()->field(ClassFor("dev.emi.trinkets.TrinketsClient"),"activeGroup")!=null,()->capture("trinkets-offhand-group"),12);
        add("trinkets-equip-pickup",()->accessoryPlayerClick(9,left()),()->carried()==2,()->{},4);
        add("trinkets-hover-with-cursor",InWorldGameplayHarness::trinketsHoverOffhand,()->true,()->{},10);
        add("trinkets-native-equip",()->trinketsClickRing(0,right()),()->carried()==1,
            ()->capture("trinkets-native-ring-equipped"),8);
        add("trinkets-return-remainder",()->accessoryPlayerClick(9,left()),()->carried()==0,()->{},5);
        add("trinkets-invalid-pickup",()->accessoryPlayerClick(11,left()),()->carried()==4,()->{},4);
        add("trinkets-invalid-hover",InWorldGameplayHarness::trinketsHoverOffhand,()->true,()->{},8);
        add("trinkets-invalid-expand-ring",()->{
            var p=slotPoint(0,trinketsRing(0),windowKind("CHARACTER"));
            spatialMove(p[0]*mc.getWindow().getGuiScale(),p[1]*mc.getWindow().getGuiScale(),0,0);
        },()->field(ClassFor("dev.emi.trinkets.TrinketsClient"),"activeType")!=null,()->capture("trinkets-ring-popup"),10);
        add("trinkets-invalid-rejected",()->trinketsClickRing(1,left()),()->true,()->{
            check("trinkets-native-validation",carried()==4 && mc.player.inventoryMenu.getSlot(trinketsRing(1)).getItem().isEmpty());
        },10);
        add("trinkets-invalid-return",()->accessoryPlayerClick(11,left()),()->carried()==0,()->{},5);
        add("trinkets-unequip-hover",InWorldGameplayHarness::trinketsHoverOffhand,()->true,()->{},8);
        add("trinkets-native-unequip",()->trinketsClickRing(0,left()),()->carried()==1,()->{},6);
        add("trinkets-unequip-return",()->accessoryPlayerClick(9,left()),()->carried()==0,()->{},5);
        add("trinkets-lock-pickup",()->accessoryPlayerClick(12,left()),()->carried()==1,()->{},4);
        add("trinkets-lock-hover",InWorldGameplayHarness::trinketsHoverOffhand,()->true,()->{},8);
        add("trinkets-lock-equip",()->trinketsClickRing(0,left()),()->carried()==0,()->{},105);
        add("trinkets-lock-try-pickup",()->trinketsClickRing(0,left()),()->true,()->{
            check("trinkets-unequip-restriction",carried()==0 && mc.player.inventoryMenu.getSlot(trinketsRing(0)).getItem().is(Items.GOLD_INGOT));
            capture("trinkets-native-locked-ring");
        },10);
        add("trinkets-native-rebuild",()->server(()->{
            for(int i=0;i<3;i++)call(player().inventoryMenu,"trinkets$updateTrinketSlots",true);
            com.salts_inventory_update.inventory.InventoryExpansion.syncToClient(player());player().inventoryMenu.broadcastFullState();mtSync();
            call(ClassFor("com.salts_inventory_update.qa.trinkets.TrinketsQa"),"report",player());return null;
        }),InWorldGameplayHarness::taskDone,()->check("trinkets-client-expanded-tail-retained",mc.player.inventoryMenu.slots.size()>=50),10);
        add("trinkets-native-grow",()->server(()->{
            mc.getSingleplayerServer().getCommands().performPrefixedCommand(player().createCommandSourceStack(),"trinketsqa grow");
            return null;
        }),()->taskDone() && mc.player.inventoryMenu.slots.stream().anyMatch(s ->
            trinketsSlotKey(s).equals("trinkets:equipment/hand/ring/3")),
            ()->capture("trinkets-native-capacity-grown"),12);
        add("trinkets-native-final-state",()->server(()->{
            call(ClassFor("com.salts_inventory_update.qa.trinkets.TrinketsQa"),"report",player());
            check("trinkets-diamond-conservation",player().getInventory().getItem(9).getCount()==2);
            check("trinkets-invalid-stack-preserved",player().getInventory().getItem(11).getCount()==4);
            check("trinkets-real-offhand-preserved",player().inventoryMenu.getSlot(45).getItem().getCount()==4);
            check("trinkets-cursor-empty",player().inventoryMenu.getCarried().isEmpty());
            try{
                String events=Files.readString(Path.of(System.getProperty("salts.trinkets.qa"),"events.log"));
                check("trinkets-native-equip-callback",events.contains("EQUIP "));
                check("trinkets-native-unequip-callback",events.contains("UNEQUIP "));
                check("trinkets-native-tick-callback",events.contains("NATIVE_TICK "));
            }catch(java.io.IOException failure){throw new IllegalStateException(failure);}
            return null;
        }),InWorldGameplayHarness::taskDone,()->{},8);
        add("trinkets-close-reopen",InWorldGameplayHarness::closeWindows,
            ()->nativeScreen()==null && (screen()==null || !screen().hasWindows()),()->{},5);
        add("trinkets-reopen",InWorldGameplayHarness::accessoryOpen,()->windowKind("CHARACTER")!=null,()->capture("trinkets-reopened"),10);
        add("trinkets-cleanup",InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->{},5);
    }
    private static int trinketsRing(int index) {
        String key="trinkets:equipment/offhand/ring/"+index;
        for(Slot slot:mc.player.inventoryMenu.slots)
            if(key.equals(trinketsSlotKey(slot)))return slot.index;
        throw new IllegalStateException("Missing native slot "+key);
    }
    private static String trinketsSlotKey(Slot slot) {
        return call(ClassFor("com.salts_inventory_update.api.desktop.DesktopPlayerMenuApi"),"slotKey",slot).toString();
    }
    private static void trinketsHoverOffhand() {
        var p=slotPoint(0,45,windowKind("CHARACTER"));
        spatialMove(p[0]*mc.getWindow().getGuiScale(),p[1]*mc.getWindow().getGuiScale(),0,0);
        call(screen(),"mouseMoved",p[0],p[1]);
    }
    private static void trinketsClickRing(int index,int button) {
        var p=slotPoint(0,trinketsRing(index),windowKind("CHARACTER"));
        spatialMove(p[0]*mc.getWindow().getGuiScale(),p[1]*mc.getWindow().getGuiScale(),0,0);
        mouse("mouseClicked",p[0],p[1],button,0,0);mouse("mouseReleased",p[0],p[1],button,0,0);
    }

    private static void addInventorySortRegression() {
        addContainer("chest", "minecraft:chest", 0);
        add("inner-sort-seed-chest", () -> server(() -> {
            var menu = serverMenu();
            for (int i = 0; i < 27; i++) menu.getSlot(i).set(ItemStack.EMPTY);
            var items = List.of(Items.DIRT, Items.IRON_INGOT, Items.DIAMOND, Items.IRON_INGOT, Items.GRAVEL,
                Items.OAK_PLANKS, Items.BONE, Items.APPLE, Items.IRON_INGOT, Items.DIAMOND_SWORD);
            int[] counts = {32,40,6,40,16,12,4,3,5,1};
            for (int i = 0; i < items.size(); i++) menu.getSlot(i).set(new ItemStack(items.get(i), counts[i]));
            var name = net.minecraft.network.chat.Component.literal("Keepsake");
            if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) call(menu.getSlot(8).getItem(), "setHoverName", name);
            else call(menu.getSlot(8).getItem(),"set",field(ClassFor("net.minecraft.core.component.DataComponents"),"CUSTOM_NAME"), name);
            menu.getSlot(9).getItem().setDamageValue(31);
            Object sharpness=field(ClassFor("net.minecraft.world.item.enchantment.Enchantments"),"SHARPNESS");
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) {
                boolean legacyRegistry=VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
                Object enchantments=call(call(player(),"registryAccess"),legacyRegistry?"registryOrThrow":"lookupOrThrow",
                    field(ClassFor("net.minecraft.core.registries.Registries"),"ENCHANTMENT"));
                sharpness=call(enchantments,legacyRegistry?"getHolderOrThrow":"getOrThrow",sharpness);
            }
            call(menu.getSlot(9).getItem(),"enchant",sharpness,3);
            menu.broadcastChanges(); return null;
        }), () -> taskDone() && activeSession.menu().getSlot(0).getItem().is(Items.DIRT),
            () -> capture("inner-sort-chest-before"), 8);
        add("inner-sort-chest-click", () -> {
            Object w = windowSession(activeSession.sessionId());
            checkSortButtonNeighbours(w);
            clickControl("SORT_INVENTORY");
        }, () -> activeSession.menu().getSlot(0).getItem().is(Items.DIAMOND), () -> {
            capture("inner-sort-chest-after");
            var actual = server(() -> {
                var m = serverMenu();
                check("inner-sort-chest-total", m.slots.subList(0,27).stream().map(Slot::getItem).mapToInt(ItemStack::getCount).sum() == 159);
                check("inner-sort-gems-first", m.getSlot(0).getItem().is(Items.DIAMOND));
                check("inner-sort-merged-ingots", m.getSlot(1).getItem().getCount() == 64 && m.getSlot(2).getItem().getCount() == 16);
                check("inner-sort-name-preserved", "Keepsake".equals(m.getSlot(3).getItem().getHoverName().getString()));
                check("inner-sort-damage-preserved", m.getSlot(4).getItem().is(Items.DIAMOND_SWORD) && m.getSlot(4).getItem().getDamageValue() == 31);
                if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) {
                    Map<?,?> enchantments=(Map<?,?>)call(ClassFor("net.minecraft.world.item.enchantment.EnchantmentHelper"),"getEnchantments",m.getSlot(4).getItem());
                    check("inner-sort-enchantment-preserved",enchantments.values().stream().anyMatch(level -> ((Number)level).intValue()==3));
                } else {
                    Object enchantmentData=call(m.getSlot(4).getItem(),"getEnchantments");
                    check("inner-sort-enchantment-preserved", ((Collection<?>)call(enchantmentData,"keySet")).stream()
                        .anyMatch(e -> ((Number)call(enchantmentData,"getLevel",e)).intValue()==3));
                }
                check("inner-sort-supplies-before-building", m.getSlot(5).getItem().is(Items.APPLE) && m.getSlot(7).getItem().is(Items.OAK_PLANKS));
                check("inner-sort-terrain-last", m.getSlot(8).getItem().is(Items.DIRT) && m.getSlot(9).getItem().is(Items.GRAVEL));
                return m.slots.subList(0,27).stream().map(s -> s.getItem().copy()).toList();
            });
            addFirst("inner-sort-server-confirm", () -> {}, actual::isDone, () -> {
                List<ItemStack> before = actual.join();
                clickControl("SORT_INVENTORY");
                addFirst("inner-sort-idempotent", () -> server(() -> {
                    for (int i = 0; i < before.size(); i++) check("inner-sort-repeat-slot-"+i, ItemStack.matches(before.get(i), serverMenu().getSlot(i).getItem()));
                    return null;
                }), InWorldGameplayHarness::taskDone, () -> {}, 6);
            }, 8);
        }, 10);
        add("inner-sort-compact-controls", () -> {
            Object w = windowSession(activeSession.sessionId()); beforeWidth=number(w,"width");
            double x=number(w,"x")+beforeWidth-2,y=number(w,"y")+number(w,"height")-2;
            mouse("mouseClicked",x,y,left(),0,0);mouse("mouseDragged",x-90,y,left(),-90,0);mouse("mouseReleased",x-90,y,left(),0,0);
        }, () -> true, () -> {
            Object w = windowSession(activeSession.sessionId());
            var rects=(List<?>)call(call(screen(),"titleBarLayout",w),"controls");
            check("inner-sort-compact-more",rects.stream().anyMatch(r -> call(r,"control").toString().equals("ELLIPSIS")));
            checkSortButtonNeighbours(w); capture("inner-sort-compact-popup");
        }, 5);
        add("inner-sort-compact-seed", () -> server(() -> {
            var menu=serverMenu();var first=menu.getSlot(0).getItem().copy();
            menu.getSlot(0).set(menu.getSlot(9).getItem().copy());menu.getSlot(9).set(first);
            menu.broadcastFullState();mtSync();return null;
        }), () -> taskDone() && activeSession.menu().getSlot(0).getItem().is(Items.GRAVEL), () -> {}, 5);
        add("inner-sort-compact-click", () -> clickControl("SORT_INVENTORY"),
            () -> activeSession.menu().getSlot(0).getItem().is(Items.DIAMOND), () -> {
                check("inner-sort-compact-reorders",activeSession.menu().getSlot(0).getItem().getCount()==6);
                // Overflow actions retain the management menu, just like its pin/focus controls.
                check("inner-sort-compact-menu-remains-usable",field(screen(),"popupWindow")==windowSession(activeSession.sessionId()));
                clickControl("ELLIPSIS");
                check("inner-sort-compact-menu-dismisses",field(screen(),"popupWindow")==null);
            }, 5);
        add("inner-sort-restore-width", () -> {
            Object w=windowSession(activeSession.sessionId()); int delta=beforeWidth-number(w,"width");
            double x=number(w,"x")+number(w,"width")-2,y=number(w,"y")+number(w,"height")-2;
            mouse("mouseClicked",x,y,left(),0,0);mouse("mouseDragged",x+delta,y,left(),delta,0);mouse("mouseReleased",x+delta,y,left(),0,0);
        }, () -> true, () -> {}, 5);
        add("inner-sort-player-seed", () -> server(() -> {
            var p = player(); p.getInventory().clearContent();
            p.getInventory().setItem(0,new ItemStack(Items.DIAMOND_SWORD)); p.getInventory().setItem(8,new ItemStack(Items.APPLE,3));
            p.getInventory().setItem(9,new ItemStack(Items.DIRT,13)); p.getInventory().setItem(10,new ItemStack(Items.IRON_INGOT,40));
            p.getInventory().setItem(11,new ItemStack(Items.DIAMOND,4)); p.getInventory().setItem(12,new ItemStack(Items.IRON_INGOT,40));
            p.inventoryMenu.getSlot(5).set(new ItemStack(Items.DIAMOND_HELMET));
            p.inventoryMenu.getSlot(45).set(new ItemStack(Items.TORCH,9));
            p.inventoryMenu.broadcastFullState(); mtSync(); return null;
        }), InWorldGameplayHarness::taskDone, () -> {}, 8);
        add("inner-sort-player-open", () -> {if(windowKind("INVENTORY")==null)InventoryDesktopScreen.openOrToggleInventory(mc);},
            () -> windowKind("INVENTORY") != null && mc.player.getInventory().getItem(9).is(Items.DIRT), () -> capture("inner-sort-player-before"), 8);
        add("inner-sort-player-click", () -> {
            Object w = windowKind("INVENTORY"); checkSortButtonNeighbours(w); clickWindowControl(w,"SORT_INVENTORY");
        }, () -> mc.player.getInventory().getItem(9).is(Items.DIAMOND), () -> {
            capture("inner-sort-player-after");
            server(() -> {
                var p = player(); check("inner-sort-player-gems-first",p.getInventory().getItem(9).is(Items.DIAMOND));
                check("inner-sort-player-merge",p.getInventory().getItem(10).getCount()==64 && p.getInventory().getItem(11).getCount()==16);
                check("inner-sort-hotbar-untouched",p.getInventory().getItem(0).is(Items.DIAMOND_SWORD) && p.getInventory().getItem(8).getCount()==3);
                check("inner-sort-equipment-untouched",p.inventoryMenu.getSlot(5).getItem().is(Items.DIAMOND_HELMET) && p.inventoryMenu.getSlot(45).getItem().getCount()==9);
                check("inner-sort-other-window-untouched",serverMenu().getSlot(0).getItem().getCount()==6);
                return null;
            });
        }, 10);
        add("inner-sort-player-server-confirm", () -> {}, InWorldGameplayHarness::taskDone, () -> {}, 3);
        add("outer-sort-still-transfers", () -> clickWindowControl(windowKind("INVENTORY"),"SORT_WINDOWS"),
            () -> mc.player.getInventory().getItem(9).isEmpty(), () -> server(() -> {
                check("outer-sort-still-works",serverMenu().slots.subList(0,27).stream().map(Slot::getItem)
                    .filter(s -> s.is(Items.DIAMOND)).mapToInt(ItemStack::getCount).sum()==10);
                check("outer-sort-hotbar-preserved",player().getInventory().getItem(0).is(Items.DIAMOND_SWORD)); return null;
            }), 10);
        add("outer-sort-server-confirm", () -> {}, InWorldGameplayHarness::taskDone, () -> {}, 3);
        addContainer("inner-sort-furnace","minecraft:furnace",0);
        STEPS.removeLast(); // Inspect this processor before the helper closes it.
        add("inner-sort-processors-excluded", () -> {}, () -> true, () -> {
            Object w = windowSession(activeSession.sessionId());
            check("inner-sort-no-furnace-button", !Boolean.TRUE.equals(call(screen(),"canSortInventoryWindow",w)));
            capture("inner-sort-furnace-outer-only");
        }, 5);
        add("inner-sort-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 5);
    }

    private static void checkSortButtonNeighbours(Object window) {
        List<?> controls = (List<?>)call(call(screen(),"titleBarLayout",window),"controls");
        List<String> names = controls.stream().map(c -> call(c,"control").toString()).toList();
        if (!names.contains("SORT_INVENTORY")) {
            if (field(screen(),"popupWindow") != window) clickWindowControl(window,"ELLIPSIS");
            check("inner-sort-popup-is-open",field(screen(),"popupWindow") == window);
            controls = (List<?>)call(screen(),"popupControlRects",window,call(screen(),"popupRect",window));
            names = controls.stream().map(c -> call(c,"control").toString()).toList();
        }
        check("inner-sort-button-next-to-outer",names.indexOf("SORT_INVENTORY") == names.indexOf("SORT_WINDOWS")+1 && names.contains("SORT_WINDOWS"));
        Object kind = enumValue("com.salts_inventory_update.client.WindowControl","SORT_INVENTORY");
        check("inner-sort-old-minimize-texture",((Number)call(screen(),"controlTextureColumn",window,kind)).intValue()==1);
    }

    private static Object spatialConfig() { return field(ClassFor("org.tastytrash.spatialGUI.SpatialGUI"), "config"); }
    private record SpatialAction(long at, Runnable action) { }
    private static final List<SpatialAction> spatialActions=new ArrayList<>();
    private static void spatialLater(long delay,Runnable action) {spatialActions.add(new SpatialAction(System.currentTimeMillis()+delay,action));}
    private static void spatialAlt() {dispatchMovementKey("KEY_LALT","PRESS");dispatchMovementKey("KEY_LALT","RELEASE");}
    private static final int SPATIAL_CLOSE_DURATION_MS = 900;
    private enum SpatialTrace { TRANSITION, CLOSE, INTERRUPT_OPEN, CLOSE_HELD }
    private static void spatialCloseCase(String label, Runnable action) {
        spatialCloseCase(label, action, SpatialTrace.CLOSE);
    }
    private static void spatialCloseCase(String label, Runnable action, SpatialTrace trace) {
        // Spatial GUI stops submitting quads once the close completes. First person ignores the
        // camera duration and reverses the open scale/fade only as far as opening progressed.
        // Exercise the same long native transition in each projection, with no previous capture
        // still encoding on the game thread when the observation starts.
        Map<String, Object> previous = new LinkedHashMap<>();
        add(label + "-prepare", () -> {}, () -> PENDING_CAPTURES.get() == 0, () -> {
            for (String name : List.of("transitionDurationMs", "openAnimationDurationMs", "fadeDurationMs")) {
                previous.put(name, field(spatialConfig(), name));
                spatialSet(name, SPATIAL_CLOSE_DURATION_MS);
            }
        }, 0);
        spatialTransitionCase(label, action, trace);
        add(label + "-restore", () -> previous.forEach(InWorldGameplayHarness::spatialSet),
            () -> PENDING_CAPTURES.get() == 0, () -> {}, 0);
    }
    private static void spatialTransitionCase(String label,Runnable start) {
        spatialTransitionCase(label, start, SpatialTrace.TRANSITION);
    }
    private static void spatialTransitionCase(String label, Runnable start, SpatialTrace trace) {
        boolean heldClose = trace == SpatialTrace.CLOSE_HELD;
        Class<?> probe = ClassFor("com.salts_inventory_update.functionaltest.SpatialTransitionProbe");
        if (heldClose) {
            // Keep one continuous trace across movement and close. Closing partway through
            // movement legitimately preserves the last camera offset as the starting pose.
            add(label + "-enter-movement", () -> {
                call(probe, "begin");
                spatialAlt();
            }, () -> (Boolean) call(probe, "movementAtEye"),
                () -> check(label + "-movement-active", screen().isCameraControlActive()), 0);
        }
        add(label,()->{
            if (!heldClose) call(probe, "begin");
            start.run();
            spatialLater(180,()->capture(label+"-during"));
        },()->true,()->{
            @SuppressWarnings("unchecked") var samples=(List<double[]>)call(probe, "finish");
            double maxJump=0,maxRate=0;int discontinuities=0,closingFrames=0;
            for(int i=0;i<samples.size();i++){
                var s=samples.get(i);if(s[1]==2)closingFrames++;
                for(int k=4;k<s.length;k++)if(!Double.isFinite(s[k]))throw new IllegalStateException("Non-finite projected panel");
                if(i==0)continue;var previous=samples.get(i-1);double delta=0;
                for(int k=4;k<s.length;k++)delta=Math.max(delta,Math.abs(s[k]-previous[k]));
                double seconds=Math.max(.001,s[0]-previous[0]);maxJump=Math.max(maxJump,delta);maxRate=Math.max(maxRate,delta/seconds);
                if(delta>Math.max(.06,seconds*8))discontinuities++;
            }
            try{Files.writeString(output.resolve(label+"-frames.json"),new GsonBuilder().setPrettyPrinting().create().toJson(samples));}catch(Exception failure){throw new IllegalStateException(failure);}
            record(label+"-measurement","INFO","frames="+samples.size()+", closing="+closingFrames+", largest corner step="+maxJump+", max NDC/sec="+maxRate+", discontinuities="+discontinuities);
            check(label+"-rendered",samples.size()>5);
            if (trace != SpatialTrace.TRANSITION) {
                check(label+"-observed-closing",closingFrames>0);
                if (trace == SpatialTrace.INTERRUPT_OPEN) {
                    check(label+"-observed-opening",!samples.isEmpty() && samples.get(0)[1]!=2);
                }
            }
            check(label+"-continuous",discontinuities==0);
            if(label.endsWith("alt-enter")||label.equals("transitions-hold-down")){
                var point=spatialMapped(mc.getWindow().getScreenWidth()*.05,mc.getWindow().getScreenHeight()*.5);
                check(label+"-normal-screen-alignment",Math.abs(point[0]-mc.getWindow().getGuiScaledWidth()*.05)<2&&Math.abs(point[1]-mc.getWindow().getGuiScaledHeight()*.5)<2);
            }
            if (heldClose) check(label + "-camera-stays-at-eye", closingFrames > 0
                && samples.stream().filter(s -> s[1] == 2).allMatch(s -> s[2] < .05));
            capture(label+"-settled");
        },24);
    }
    private static void addSpatialTransitions() {
        add("transitions-configure",()->{
            closeWindows();SaltsInventoryConfig.update(c->{c.hasSeenInstructionsWindow=true;c.persistentWindows=false;c.returnHotbarToInventory=true;c.toggleMovementControl=true;});
            setMovementBinding("KEY_LALT");spatialSet("enabled",true);spatialSet("transitionDurationMs",350);
            spatialSet("enableCloseAnimation",true);spatialSet("enableScaleAnimation",true);spatialSet("enableFadeAnimation",true);
            spatialSet("disableThirdPersonParallax",true);spatialSet("disableFirstPersonParallax",true);
            spatialSet("overrideFov",true);spatialSet("targetFov",85);spatialSet("useCrosshairForFirstPerson",false);
        },()->true,()->{},3);
        for(String presentation:List.of("third","first","curved")) {
            add("transitions-"+presentation+"-configure",()->{
                spatialSet("firstPersonModeInventory",!presentation.equals("third"));spatialSet("firstPersonModeContainers",!presentation.equals("third"));
                spatialSet("curvedScreenEnabled",presentation.equals("curved"));
            },()->true,()->{},3);
            spatialTransitionCase("transitions-"+presentation+"-open",()->InventoryDesktopScreen.openOrToggleInventory(mc));
            spatialTransitionCase("transitions-"+presentation+"-alt-enter",InWorldGameplayHarness::spatialAlt);
            spatialTransitionCase("transitions-"+presentation+"-alt-release",()->{
                mc.player.setYRot(mc.player.getYRot()+38);spatialAlt();
            });
            spatialTransitionCase("transitions-"+presentation+"-reverse-alt",()->{
                spatialAlt();spatialLater(100,()->{spatialAlt();spatialLater(100,()->{spatialAlt();spatialLater(100,InWorldGameplayHarness::spatialAlt);});});
            });
            spatialCloseCase("transitions-"+presentation+"-close",InWorldGameplayHarness::closeWindows);
            spatialCloseCase("transitions-"+presentation+"-interrupt-open",()->{
                InventoryDesktopScreen.openOrToggleInventory(mc);
                spatialLater(310, InWorldGameplayHarness::closeWindows);
            }, SpatialTrace.INTERRUPT_OPEN);
            spatialTransitionCase("transitions-"+presentation+"-reopen-during-close",()->{
                InventoryDesktopScreen.openOrToggleInventory(mc);spatialLater(180,()->{
                    closeWindows();spatialLater(100,()->InventoryDesktopScreen.openOrToggleInventory(mc));
                });
            }, SpatialTrace.CLOSE);
            spatialCloseCase("transitions-"+presentation+"-close-held", InWorldGameplayHarness::closeWindows,
                SpatialTrace.CLOSE_HELD);
        }
        add("transitions-hold-configure",()->{
            SaltsInventoryConfig.update(c->{c.toggleMovementControl=false;c.returnHotbarToInventory=false;});
            spatialSet("firstPersonModeInventory",false);spatialSet("curvedScreenEnabled",false);
        },()->true,()->{},3);
        spatialTransitionCase("transitions-detached-open",()->InventoryDesktopScreen.openOrToggleInventory(mc));
        spatialTransitionCase("transitions-hold-down",()->spatialHeldInputKey=nativeInputAction("KEY_LALT"));
        spatialTransitionCase("transitions-hold-release",()->spatialHeldInputKey=-1);
        spatialCloseCase("transitions-close-last-window",()->screen().workspaceAccess().windows().get(0).handle().close());
        add("transitions-persistent-configure",()->SaltsInventoryConfig.update(c->{c.persistentWindows=true;c.returnHotbarToInventory=true;}),()->true,()->{},3);
        spatialTransitionCase("transitions-persistent-open",()->InventoryDesktopScreen.openOrToggleInventory(mc));
        spatialCloseCase("transitions-persistent-hide",()->InventoryDesktopScreen.openOrToggleInventory(mc));
        spatialTransitionCase("transitions-persistent-restore",()->InventoryDesktopScreen.openOrToggleInventory(mc));
        spatialCloseCase("transitions-persistent-cleanup",InWorldGameplayHarness::closeWindows);
        add("transitions-container-configure",()->{spatialSet("firstPersonModeContainers",false);spatialSet("curvedScreenEnabled",false);},()->true,()->{},3);
        addContainer("transitions-chest","minecraft:chest",0);STEPS.removeLast();
        spatialTransitionCase("transitions-container-add-inventory",()->InventoryDesktopScreen.openOrToggleInventory(mc));
        add("transitions-render-hit-agreement",()->{var p=slotPoint(0);spatialClick(p[0],p[1]);},()->carried()==32,()->assertContainer("transitions-server-pickup",0,0,32),3);
        add("transitions-render-hit-place",()->{var p=slotPoint(1);spatialClick(p[0],p[1]);},()->carried()==0&&currentSession().menu().getSlot(1).getItem().getCount()==32,()->assertContainer("transitions-server-place",1,32,0),3);
        spatialCloseCase("transitions-container-close-all",InWorldGameplayHarness::closeWindows);
    }
    private static Object spatialRenderer() { return call(ClassFor("org.tastytrash.spatialGUI.client.SpatialGUIClient"), "renderer"); }
    private static boolean spatialActive() { return (Boolean)call(ClassFor("com.salts_inventory_update.spatial.SpatialGuiIntegration"), "active"); }
    private static void spatialSet(String name, Object value) {
        try { spatialConfig().getClass().getField(name).set(spatialConfig(),value); }
        catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    private static Object spatialCamera() {
        try{return call(mc.gameRenderer,"mainCamera");}catch(IllegalArgumentException legacy){return call(mc.gameRenderer,"getMainCamera");}
    }
    private static net.minecraft.world.phys.Vec3 spatialCameraPosition() {
        try{return (net.minecraft.world.phys.Vec3)call(spatialCamera(),"position");}
        catch(IllegalArgumentException legacy){return (net.minecraft.world.phys.Vec3)call(spatialCamera(),"getPosition");}
    }
    private static void spatialMove(double x,double y,double dx,double dy) {
        try{call(mc.mouseHandler,"onMove",nativeWindowHandle(),x,y,dx,dy);}
        catch(IllegalArgumentException legacy){
            boolean relative=screen()!=null&&screen().isCameraControlActive();
            double previousX=((Number)field(mc.mouseHandler,"xpos")).doubleValue();
            call(mc.mouseHandler,"onMove",nativeWindowHandle(),relative?((Number)field(mc.mouseHandler,"xpos")).doubleValue()+dx:x,
                relative?((Number)field(mc.mouseHandler,"ypos")).doubleValue()+dy:y);
            if(relative&&dx!=0)record("spatial-legacy-relative-input","INFO","xBefore="+previousX+", xAfter="+field(mc.mouseHandler,"xpos")+", requestedDx="+dx+", yaw="+mc.player.getYRot()+", handoff="+field(mc.mouseHandler,"salts_inventory_update$desktopHandoffFrames"));
        }
    }
    private static double[] spatialMapped(double x,double y) {
        Object r=spatialRenderer(), inventory=call(r,"getInventoryRenderer"), quad=call(inventory,"getQuadBasis"), curve=call(inventory,"getCylinderBasis");
        Object point=curve==null
            ? call(ClassFor("org.tastytrash.spatialGUI.util.RenderUtil"),"getInventoryMousePositionRay",x,y,quad,call(call(r,"getTargetManager"),"getInventoryTarget"))
            : call(ClassFor("org.tastytrash.spatialGUI.util.RenderUtil"),"getInventoryMousePositionRayCurved",x,y,curve);
        if(point==null)return new double[]{-10000,-10000};
        double scale=((Number)call(spatialConfig(),"getEffectiveGuiScale")).doubleValue();
        double canvas=1;
        try {canvas=((Number)call(call(ClassFor("com.salts_inventory_update.spatial.SpatialDesktopCanvas"),"get"),"scale")).doubleValue();}catch(RuntimeException oldArtifact){}
        return new double[]{((Number)field(point,"x")).doubleValue()/scale/canvas,((Number)field(point,"y")).doubleValue()/scale/canvas};
    }
    private static double spatialProjectionError(double[] point,double x,double y) {
        // Published upstream mapping clamps misses to a texture edge. Those plateaus are not
        // inverse-projection seeds: a solver can otherwise optimize y while stuck at x=0.
        double width=mc.getWindow().getGuiScaledWidth(),height=mc.getWindow().getGuiScaledHeight();
        if(point[0]<=0||point[1]<=0||point[0]>=width||point[1]>=height)return Double.POSITIVE_INFINITY;
        return Math.hypot(point[0]-x,point[1]-y);
    }
    /** Invert the published plane/curve projection, then dispatch ordinary native mouse callbacks. */
    private static void spatialPoint(double targetX,double targetY) {
        double width=mc.getWindow().getScreenWidth(),height=mc.getWindow().getScreenHeight();
        double bx=width/2,by=height/2,best=Double.MAX_VALUE;
        for(int iy=0;iy<=20;iy++)for(int ix=0;ix<=24;ix++) {
            double x=width*ix/24,y=height*iy/20;var p=spatialMapped(x,y);double error=spatialProjectionError(p,targetX,targetY);
            if(error<best){best=error;bx=x;by=y;}
        }
        for(double delta=width/24;delta>.05;delta/=2) {
            boolean improved;
            do {improved=false;
                for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++) {
                    double x=bx+dx*delta,y=by+dy*delta;if(x<0||y<0||x>width||y>height)continue;var p=spatialMapped(x,y);double error=spatialProjectionError(p,targetX,targetY);
                    if(error<best-.0001){best=error;bx=x;by=y;improved=true;}
                }
            }while(improved);
        }
        if(best>2)throw new IllegalStateException("Projected target outside panel: "+targetX+","+targetY+" error="+best);
        spatialMove(bx,by,0,0);
    }
    private static void spatialClick(double x,double y) {
        spatialPoint(x,y);
        spatialMouseButton(left(),"PRESS");spatialMouseButton(left(),"RELEASE");
    }
    private static void spatialMouseButton(int button,String action) {
        try{call(mc.mouseHandler,"onPress",nativeWindowHandle(),button,nativeInputAction(action),0);}
        catch(IllegalArgumentException modern){call(mc.mouseHandler,"onButton",nativeWindowHandle(),construct(ClassFor("net.minecraft.client.input.MouseButtonInfo"),button,0),nativeInputAction(action));}
    }
    private static net.minecraft.world.phys.Vec3 spatialWorldTarget;
    private static BlockPos spatialWorldBlock, spatialWall;
    private static double spatialYawBefore;
    private static boolean spatialNativeLookApplied;
    public static int spatialHeldInputKey=-1;
    private static boolean spatialManualHoldConfigured,spatialManualHoldSeen,spatialManualHoldReleased;
    private static void spatialObserveManualHold() {
        if(!SPATIAL_ONLY||!Files.exists(output.resolve("hold-mode.request"))||screen()==null)return;
        if(!spatialManualHoldConfigured){
            setMovementBinding("KEY_LALT");SaltsInventoryConfig.update(c->c.toggleMovementControl=false);spatialManualHoldConfigured=true;
        }
        if(screen().isCameraControlActive()&&!spatialManualHoldSeen){
            spatialManualHoldSeen=true;check("spatial-physical-hold-activates",true);capture("spatial-physical-hold-active");
        }
        if(spatialManualHoldSeen&&!screen().isCameraControlActive()&&!spatialManualHoldReleased){
            spatialManualHoldReleased=true;check("spatial-physical-hold-release-restores-desktop",true);capture("spatial-physical-hold-released");
            try{Files.writeString(output.resolve("hold-mode-passed.json"),"{\"activated\":true,\"released\":true}");}catch(Exception e){throw new IllegalStateException(e);}
        }
    }
    private static void spatialAimAt(net.minecraft.world.phys.Vec3 target) {
        Object camera=spatialCamera();
        var direction=target.subtract((net.minecraft.world.phys.Vec3)spatialCameraPosition()).normalize();
        double width=mc.getWindow().getScreenWidth(),height=mc.getWindow().getScreenHeight();
        double bx=width/2,by=height/2,best=Double.MAX_VALUE;
        for(double delta=width/2;delta>.03;delta/=2) {
            boolean improved;
            do {improved=false;
                for(int dy=-1;dy<=1;dy++)for(int dx=-1;dx<=1;dx++) {
                    double x=bx+dx*delta,y=by+dy*delta;
                    if(x<0||x>width||y<0||y>height)continue;
                    float[] ray=(float[])call(ClassFor("org.tastytrash.spatialGUI.util.RenderUtil"),"buildCameraRayDirection",x,y);
                    if(ray==null)continue;
                    double error=Math.pow(ray[0]-direction.x,2)+Math.pow(ray[1]-direction.y,2)+Math.pow(ray[2]-direction.z,2);
                    if(error<best-1e-12){best=error;bx=x;by=y;improved=true;}
                }
            }while(improved);
        }
        check("spatial-world-ray-on-monitor",best<.00001);spatialMove(bx,by,0,0);
    }
    private static Object spatialPick() {return call(ClassFor("com.salts_inventory_update.spatial.SpatialGuiIntegration"),"pickWorld");}
    private static void spatialWorldClick() {dispatchMovementMouse("PRESS");dispatchMovementMouse("RELEASE");}
    private static void addSpatialWorldRegression() {
        add("spatial-world-fixture",()->{
            mc.player.setYRot(0);mc.player.setXRot(0);
            spatialSet("useCrosshairForFirstPerson",false);spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);spatialSet("disableThirdPersonParallax",true);
            for(var w:screen().workspaceAccess().windows())w.handle().moveTo(8,8);
            server(()->{
                var p=player();spatialWorldBlock=p.blockPosition().offset(1,0,2);
                serverLevel().setBlock(spatialWorldBlock,(net.minecraft.world.level.block.state.BlockState)call(registryValue("BLOCK","minecraft:barrel"),"defaultBlockState"),3);
                spatialWorldTarget=new net.minecraft.world.phys.Vec3(spatialWorldBlock.getX()+.5,spatialWorldBlock.getY()+.5,spatialWorldBlock.getZ()+.5);return null;
            });
        },InWorldGameplayHarness::taskDone,()->{},20);
        add("spatial-world-physical-target",()->spatialAimAt(spatialWorldTarget),()->true,()->{
            spatialAimAt(spatialWorldTarget);
            Object hit=spatialPick();
            record("spatial-world-target-diagnostic","INFO","hit="+call(hit,"getType")+" at="+call(hit,"getLocation")+" target="+spatialWorldBlock);
            check("spatial-world-target-correct-block",hit instanceof net.minecraft.world.phys.BlockHitResult b&&b.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&b.getBlockPos().equals(spatialWorldBlock));
            var camera=(net.minecraft.world.phys.Vec3)spatialCameraPosition();
            var eye=mc.player.getEyePosition();
            for(int x=mc.player.blockPosition().getX()-1;x<=spatialWorldBlock.getX()+1&&spatialWall==null;x++)
                for(int y=mc.player.blockPosition().getY();y<=mc.player.blockPosition().getY()+2&&spatialWall==null;y++)
                    for(int z=mc.player.blockPosition().getZ();z<=spatialWorldBlock.getZ()&&spatialWall==null;z++) {
                        BlockPos pos=new BlockPos(x,y,z);if(pos.equals(spatialWorldBlock)||pos.equals(mc.player.blockPosition())||pos.equals(mc.player.blockPosition().above()))continue;
                        var box=new net.minecraft.world.phys.AABB(x,y,z,x+1,y+1,z+1);
                        var location=((net.minecraft.world.phys.HitResult)hit).getLocation();
                        if(box.clip(eye,location).isPresent()&&box.clip(camera,location).isEmpty())spatialWall=pos;
                    }
            check("spatial-camera-can-see-around-player-obstruction",spatialWall!=null);
        },3);
        add("spatial-world-block-player-sight",()->server(()->{
            serverLevel().setBlock(spatialWall,(net.minecraft.world.level.block.state.BlockState)call(registryValue("BLOCK","minecraft:stone"),"defaultBlockState"),3);return null;
        }),InWorldGameplayHarness::taskDone,()->{
            spatialAimAt(spatialWorldTarget);Object hit=spatialPick();
            check("spatial-world-obstruction-respected",!(hit instanceof net.minecraft.world.phys.BlockHitResult b&&b.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK&&b.getBlockPos().equals(spatialWorldBlock)));
            spatialWorldClick();
        },8);
        add("spatial-world-blocked-no-menu",()->{},()->true,()->check("spatial-world-obstructed-menu-stays-closed",sessions().size()==1),8);
        add("spatial-world-clear-sight",()->server(()->{
            serverLevel().setBlock(spatialWall,(net.minecraft.world.level.block.state.BlockState)call(registryValue("BLOCK","minecraft:air"),"defaultBlockState"),3);return null;
        }),InWorldGameplayHarness::taskDone,()->{spatialAimAt(spatialWorldTarget);spatialWorldClick();},8);
        add("spatial-world-native-open",()->{},()->sessions().size()==2,()->{
            check("spatial-world-container-opens-in-existing-panel",call(spatialRenderer(),"getHookedScreen")==screen());capture("spatial-world-opened-barrel");
            spatialAimAt(spatialWorldTarget.add(0,0,12));
            Object hit=spatialPick();
            check("spatial-world-distant-point-not-interactable",hit instanceof net.minecraft.world.phys.BlockHitResult b&&b.getType()==net.minecraft.world.phys.HitResult.Type.MISS);
        },8);
    }
    private static void addSpatialRegression() {
        boolean absent="true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_ABSENT"));
        add("spatial-configure",()->{
            closeWindows();SaltsInventoryConfig.update(c->{c.hasSeenInstructionsWindow=true;c.expandableInventory=false;c.persistentWindows=false;c.returnHotbarToInventory=true;c.toggleMovementControl=true;c.enableWindowSnapping=false;});
            setMovementBinding("KEY_LALT");
            if(!absent){spatialSet("enabled",true);spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);spatialSet("useCrosshairForFirstPerson",false);}
        },()->true,()->check("spatial-mod-presence",(loadedMods().containsKey("spatial-gui")||loadedMods().containsKey("spatial_gui"))!=absent),3);
        addContainer("spatial-chest","minecraft:chest",0);STEPS.removeLast();
        add("spatial-inventory-window",()->InventoryDesktopScreen.openOrToggleInventory(mc),()->windowKind("INVENTORY")!=null,()->{
            for(var w:screen().workspaceAccess().windows())w.handle().moveTo(w.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY?240:8,30);
            check("spatial-two-windows-one-desktop",screen().workspaceAccess().windows().size()==2);
        },12);
        if(absent){
            add("spatial-absent-normal-input",()->clickSlot(0,left()),()->carried()==32,()->{assertContainer("absent-server-pickup",0,0,32);capture("spatial-absent-normal-desktop");},5);
            add("spatial-absent-return",InWorldGameplayHarness::storeInPlayer,()->carried()==0,()->{},4);
            add("spatial-absent-cleanup",InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->{},5);return;
        }
        add("spatial-third-person-panel",()->{},InWorldGameplayHarness::spatialActive,()->{
            check("spatial-captures-existing-desktop",call(spatialRenderer(),"getHookedScreen")==screen());
            check("spatial-third-person-mode",!(Boolean)call(ClassFor("org.tastytrash.spatialGUI.client.SpatialGUIClient"),"getEffectiveFirstPersonMode"));
            capture("spatial-third-person-desktop");
        },20);
        add("spatial-native-projected-pickup",()->{var p=slotPoint(0);spatialClick(p[0],p[1]);},()->carried()==32,()->{
            assertContainer("spatial-server-pickup",0,0,32);capture("spatial-carried-item");
        },5);
        add("spatial-native-projected-place",()->{var p=slotPoint(1);spatialClick(p[0],p[1]);},()->carried()==0&&currentSession().menu().getSlot(1).getItem().getCount()==32,()->{
            assertContainer("spatial-server-place",1,32,0);
        },5);
        add("spatial-hidden-selection",()->{
            spatialMove(0,0,0,0);beforeExtra=hudSelected(mc.player.getInventory());
            dispatchMovementKey("KEY_2","PRESS");dispatchMovementKey("KEY_2","RELEASE");
            call(mc.mouseHandler,"onScroll",nativeWindowHandle(),0D,-1D);
        },()->true,()->check("spatial-hidden-hotbar-selection-locked",hudSelected(mc.player.getInventory())==beforeExtra),4);
        add("spatial-movement-enter",()->{dispatchMovementKey("KEY_LALT","PRESS");dispatchMovementKey("KEY_LALT","RELEASE");},()->screen().isCameraControlActive(),()->{
            check("spatial-movement-restores-hud",!com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            check("spatial-movement-normal-perspective",call(mc.options,"getCameraType")==call(mc.options,"salts$perspective"));
            check("spatial-movement-keeps-windows",screen().workspaceAccess().windows().size()==2);
            check("spatial-movement-cursor-grabbed",(Boolean)field(mc.mouseHandler,"mouseGrabbed"));
            capture("spatial-movement-gameplay-camera");
            check("spatial-gameplay-camera-at-player-eye",((net.minecraft.world.phys.Vec3)spatialCameraPosition()).distanceTo(mc.player.getEyePosition())<.01);
            spatialYawBefore=mc.player.getYRot();spatialMove(640,450,0,0);spatialMove(640,450,240,0);
            try{call(mc.mouseHandler,"turnPlayer");}catch(IllegalArgumentException newer){call(mc.mouseHandler,"turnPlayer",.016D);}
            spatialNativeLookApplied=Math.abs(mc.player.getYRot()-spatialYawBefore)>1;
            record("spatial-native-mouse-diagnostic","INFO","active="+call(mc,"isWindowActive")+", grabbed="+field(mc.mouseHandler,"mouseGrabbed")+", dx="+field(mc.mouseHandler,"accumulatedDX")+", ignoreFirst="+field(mc.mouseHandler,"ignoreFirstMove")+", yawBefore="+spatialYawBefore+", yawAfter="+mc.player.getYRot());
            dispatchMovementKey("KEY_2","PRESS");dispatchMovementKey("KEY_2","RELEASE");
            check("spatial-gameplay-number-selects-held-slot",hudSelected(mc.player.getInventory())==1);
            call(mc.mouseHandler,"onScroll",nativeWindowHandle(),0D,-1D);
            check("spatial-gameplay-wheel-selects-held-slot",hudSelected(mc.player.getInventory())==2);
        },20);
        add("spatial-gameplay-mouse-turn",()->{},()->true,()->{
            record("spatial-native-mouse-settled","INFO","yaw="+mc.player.getYRot()+", before="+spatialYawBefore);
            check("spatial-gameplay-mouse-turns-player",spatialNativeLookApplied&&Math.abs(mc.player.getYRot()-spatialYawBefore)>1);
        },5);
        add("spatial-movement-exit",()->{dispatchMovementKey("KEY_LALT","PRESS");dispatchMovementKey("KEY_LALT","RELEASE");},()->!screen().isCameraControlActive(),()->{
            check("spatial-movement-hides-hud-again",com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            check("spatial-movement-keeps-session",sessions().size()==1);capture("spatial-movement-desktop-restored");
        },20);
        add("spatial-rebound-ignores-alt",()->{setMovementBinding("KEY_P");dispatchMovementKey("KEY_LALT","PRESS");dispatchMovementKey("KEY_LALT","RELEASE");},()->true,
            ()->check("spatial-old-binding-inactive",!screen().isCameraControlActive()),4);
        add("spatial-rebound-p-enters",()->{dispatchMovementKey("KEY_P","PRESS");dispatchMovementKey("KEY_P","RELEASE");},()->screen().isCameraControlActive(),
            ()->check("spatial-rebound-gameplay-camera",call(mc.options,"getCameraType")==call(mc.options,"salts$perspective")),8);
        add("spatial-rebound-p-exits",()->{dispatchMovementKey("KEY_P","PRESS");dispatchMovementKey("KEY_P","RELEASE");},()->!screen().isCameraControlActive(),
            ()->{setMovementBinding("KEY_LALT");SaltsInventoryConfig.update(c->c.toggleMovementControl=false);},8);
        add("spatial-hold-unheld",()->{},()->true,()->check("spatial-hold-mode-unheld-no-latch",!screen().isCameraControlActive()),4);
        add("spatial-hold-poll-down",()->spatialHeldInputKey=nativeInputAction("KEY_LALT"),()->screen().isCameraControlActive(),()->{
            check("spatial-held-alt-normal-gameplay-camera",call(mc.options,"getCameraType")==call(mc.options,"salts$perspective"));
            check("spatial-held-alt-restores-hud",!com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
        },8);
        add("spatial-hold-poll-up",()->spatialHeldInputKey=-1,()->!screen().isCameraControlActive(),()->check("spatial-held-alt-release-returns-desktop",spatialActive()),8);
        add("spatial-hold-poll-remapped",()->{setMovementBinding("KEY_P");spatialHeldInputKey=nativeInputAction("KEY_P");},()->screen().isCameraControlActive(),()->check("spatial-held-remapped-key-works",true),8);
        add("spatial-hold-poll-remapped-up",()->spatialHeldInputKey=-1,()->!screen().isCameraControlActive(),()->setMovementBinding("KEY_LALT"),8);
        add("spatial-disabled",()->spatialSet("enabled",false),()->!spatialActive(),()->{
            check("spatial-disabled-desktop-retained",screen().hasWindows());capture("spatial-disabled-normal-desktop");
        },15);
        add("spatial-reenabled",()->spatialSet("enabled",true),InWorldGameplayHarness::spatialActive,()->capture("spatial-reenabled"),15);
        add("spatial-first-person-mouse",()->{spatialSet("firstPersonModeInventory",true);spatialSet("firstPersonModeContainers",true);},
            ()->(Boolean)call(ClassFor("org.tastytrash.spatialGUI.client.SpatialGUIClient"),"getEffectiveFirstPersonMode"),()->capture("spatial-first-person-mouse"),20);
        add("spatial-first-person-curved",()->spatialSet("curvedScreenEnabled",true),()->call(call(spatialRenderer(),"getInventoryRenderer"),"getCylinderBasis")!=null,()->{
            var p=slotPoint(1);spatialClick(p[0],p[1]);capture("spatial-first-person-curved");
        },15);
        add("spatial-curved-return",()->{},()->carried()==32,()->{var p=slotPoint(1);spatialClick(p[0],p[1]);},5);
        add("spatial-first-person-crosshair",()->spatialSet("useCrosshairForFirstPerson",true),()->(Boolean)call(ClassFor("org.tastytrash.spatialGUI.render.SpatialGUIRenderer"),"isCrosshairModeActive"),()->{
            check("spatial-crosshair-visible",!com.salts_inventory_update.client.WindowedInventoryClient.shouldHideCrosshair());capture("spatial-first-person-crosshair");
        },15);
        addSpatialWorldRegression();
        add("spatial-detached-hotbar",()->{SaltsInventoryConfig.update(c->c.returnHotbarToInventory=false);screen().refreshInventoryWindowLayout(true);},()->true,()->{
            check("spatial-detached-hotbar-option-preserved",!screen().usesInventoryWindowHotbar());capture("spatial-detached-hotbar-on-panel");
        },15);
        add("spatial-outside-drop-seed",()->server(()->{
            player().inventoryMenu.setCarried(new ItemStack(Items.DIRT,2));mtSync();return null;
        }),()->taskDone()&&carried()==2,()->{},5);
        add("spatial-outside-drop-one",()->{
            spatialMove(0,0,0,0);
            check("spatial-outside-panel-detected",(Boolean)call(ClassFor("com.salts_inventory_update.spatial.SpatialGuiIntegration"),"outsidePanel"));
            check("spatial-no-clamped-edge-slot",call(screen(),"slotAt",0D,0D)==null);
            spatialWorldClick();
        },()->carried()==1,()->{
            var state=server(()->player().inventoryMenu.getCarried().getCount());
            addFirst("spatial-outside-drop-authoritative",()->{},state::isDone,()->check("spatial-outside-drop-only-one",state.join()==1),3);
            check("spatial-outside-drop-does-not-open-world-menu",sessions().size()==2);
        },5);
        add("spatial-outside-drop-rest",()->{
            spatialMove(0,0,0,0);
            spatialMouseButton(left(),"PRESS");spatialMouseButton(left(),"RELEASE");
        },()->carried()==0,()->{},5);
        if(SPATIAL_REPORT) addSpatialVisualEdges();
        if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_MANUAL")))
            add("spatial-manual-review",()->{spatialSet("useCrosshairForFirstPerson",false);spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);setMovementBinding("KEY_LALT");SaltsInventoryConfig.update(c->c.toggleMovementControl=true);},()->Files.exists(output.resolve("continue")),()->{},10);
        add("spatial-close",InWorldGameplayHarness::closeWindows,()->sessions().isEmpty()&&nativeScreen()==null,()->{
            check("spatial-closed-no-mouse-grab-owner",!screen().isCameraControlActive());capture("spatial-closed-gameplay");
        },20);
    }

    private static boolean findingsHudOnScreen;
    private static Map<UUID,DesktopWindowBounds> wallsBefore;
    private static final List<Double> wallsTransitionSamples=new ArrayList<>();
    private static final List<Double> wallsCameraSamples=new ArrayList<>();
    private static boolean wallsObserveTransition;
    private static DesktopWindowHandle wallsApiHandle;
    private static int wallsApiResizes;
    private static int wallsApiResizeViewport;
    private static void wallsApiFixture() {
        Class<?> api=ClassFor("com.salts_inventory_update.api.client.desktop.DesktopClientApi");
        Class<?> idType=Arrays.stream(api.getMethods()).filter(m->m.getName().equals("registerView")).findFirst().orElseThrow().getParameterTypes()[0];
        Object id;
        try{id=call(idType,"parse","salts_inventory_update:qa_walls");}
        catch(IllegalArgumentException legacy){id=construct(idType,"salts_inventory_update","qa_walls");}
        Class<?> definition=ClassFor("com.salts_inventory_update.api.client.desktop.DesktopWindowDefinition");
        Object instance=Proxy.newProxyInstance(definition.getClassLoader(),new Class<?>[]{definition},(proxy,method,args)->{
            if(method.getName().equals("minSize"))return DesktopWindowSize.of(100,80);
            if(method.getName().equals("defaultSize"))return DesktopWindowSize.of(200,120);
            if(method.getName().equals("resizePolicy"))return DesktopResizePolicy.FREE;
            if(method.getName().equals("resized")){wallsApiResizes++;wallsApiResizeViewport=((Number)call(call(args[0],"environment"),"viewportWidth")).intValue();return null;}
            if(method.getName().equals("toString"))return "WindowWallsPublicApiFixture";
            if(method.isDefault())return InvocationHandler.invokeDefault(proxy,method,args);
            throw new IllegalStateException(method.toString());
        });
        call(api,"registerView",id,Object.class,instance);
        wallsApiHandle=(DesktopWindowHandle)((Optional<?>)call(api,"openView",id,"qa",new Object(),net.minecraft.network.chat.Component.literal("API viewport QA"))).orElseThrow();
        check("walls-api-resize-accepted",wallsApiHandle.resizeTo(mc.getWindow().getGuiScaledWidth()-20,mc.getWindow().getGuiScaledHeight()-20));
        wallsApiResizes=0;
    }

    private static boolean wallsSpatial() {return SPATIAL_ONLY&&!"true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_ABSENT"));}
    private static void wallsCheck(String label) {
        int width=mc.getWindow().getGuiScaledWidth(),height=mc.getWindow().getGuiScaledHeight();
        for(var window:screen().workspaceAccess().windows()) {
            var b=screen().workspaceAccess().presentationBounds(window.handle().instanceId());
            record(label+"-geometry","INFO",window.kind()+" "+b+" viewport="+width+"x"+height);
            check(label+"-"+window.kind(),b.x()>=0&&b.y()>=0&&b.x()+b.width()<=width&&b.y()+b.height()<=height);
        }
        if(wallsSpatial()) {
            var canvas=call(ClassFor("com.salts_inventory_update.spatial.SpatialDesktopCanvas"),"get");
            check(label+"-fixed-canvas",((Number)call(canvas,"width")).doubleValue()==width&&((Number)call(canvas,"height")).doubleValue()==height&&((Number)call(canvas,"scale")).doubleValue()==1);
        }
    }
    private static Map<UUID,DesktopWindowBounds> wallsGeometry() {
        Map<UUID,DesktopWindowBounds> result=new LinkedHashMap<>();
        for(var w:screen().workspaceAccess().windows()) {
            var s=w.handle().state();result.put(w.handle().instanceId(),new DesktopWindowBounds(s.x(),s.y(),s.width(),s.height()));
        }
        return result;
    }
    private static void wallsDrag(int dx,int dy) {
        var s=screen().workspaceAccess().windows().stream().filter(w->w.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY).findFirst().orElseThrow().handle().state();
        double x=s.x()+12,y=s.y()+6;
        mouse("mouseClicked",x,y,left(),0,0);
        mouse("mouseDragged",x+dx,y+dy,left(),dx,dy);
        mouse("mouseReleased",x+dx,y+dy,left(),0,0);
    }
    private static void addWindowWallsRegression() {
        add("walls-configure",()->{
            closeWindows();SaltsInventoryConfig.update(c->{c.hasSeenInstructionsWindow=true;c.returnHotbarToInventory=true;c.persistentWindows=false;c.enableWindowSnapping=false;c.toggleMovementControl=false;});
            if(wallsSpatial()){spatialSet("enabled",true);spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);spatialSet("transitionDurationMs",350);}
            InventoryDesktopScreen.openOrToggleInventory(mc);
        },()->windowKind("INVENTORY")!=null&&(!wallsSpatial()||spatialActive()),()->wallsCheck("walls-open"),25);
        int[][] edges={{-10000,0},{0,-10000},{10000,0},{0,10000}};
        for(int i=0;i<edges.length;i++) {
            final int side=i;
            add("walls-drag-"+side,()->wallsDrag(edges[side][0],edges[side][1]),()->true,()->{
                wallsCheck("walls-drag-"+side);
                var b=wallsGeometry().values().iterator().next();
                check("walls-touch-"+side,switch(side){case 0->b.x()==0;case 1->b.y()==0;case 2->b.x()+b.width()==mc.getWindow().getGuiScaledWidth();default->b.y()+b.height()==mc.getWindow().getGuiScaledHeight();});
            },3);
        }
        add("walls-repeated-drag",()->{for(int i=0;i<12;i++)wallsDrag(10000,10000);},()->true,()->{wallsCheck("walls-repeated");capture("walls-bottom-right");},5);
        add("walls-resize",()->{
            var w=screen().workspaceAccess().windows().get(0);w.handle().moveTo(30,30);w.handle().resizeTo(10000,10000);
        },()->true,()->{wallsCheck("walls-resize");capture("walls-resize");},5);
        add("walls-api-fixture",InWorldGameplayHarness::wallsApiFixture,()->wallsApiHandle!=null&&wallsApiHandle.isOpen(),()->wallsCheck("walls-api-open"),4);
        add("walls-scale-three",()->{mc.options.guiScale().set(3);resizeHudGui();},()->true,()->{wallsCheck("walls-scale-three");check("walls-api-viewport-resize-notified",wallsApiResizes>0);check("walls-api-resize-current-environment",wallsApiResizeViewport==mc.getWindow().getGuiScaledWidth());capture("walls-scale-three");},8);
        add("walls-scale-two",()->{mc.options.guiScale().set(2);resizeHudGui();},()->true,()->{wallsCheck("walls-scale-two");wallsApiHandle.close();},8);
        if(wallsSpatial()) {
            add("walls-prepare-hold",()->{
                var w=screen().workspaceAccess().windows().get(0);w.handle().resizeTo(178,110);wallsDrag(-10000,0);
                wallsBefore=wallsGeometry();setMovementBinding("KEY_LALT");
                wallsTransitionSamples.clear();wallsCameraSamples.clear();wallsObserveTransition=true;spatialHeldInputKey=nativeInputAction("KEY_LALT");
            },()->screen().isCameraControlActive(),()->{},1);
            add("walls-hold-settled",()->{},()->((Number)call(ClassFor("com.salts_inventory_update.spatial.SpatialMovementTransition"),"blend")).doubleValue()>.999,()->{
                check("walls-hold-animated",wallsTransitionSamples.stream().anyMatch(v->v>.05&&v<.95));
                check("walls-camera-travels-to-eye",wallsCameraSamples.stream().filter(v->v>.1).distinct().count()>3&&wallsCameraSamples.get(wallsCameraSamples.size()-1)<.03);
                check("walls-hold-geometry",wallsBefore.equals(wallsGeometry()));wallsCheck("walls-hold");
                var aligned=spatialMapped(mc.getWindow().getScreenWidth()*.05,mc.getWindow().getScreenHeight()*.5);
                check("walls-normal-panel-pixel-alignment",Math.abs(aligned[0]-mc.getWindow().getGuiScaledWidth()*.05)<2&&Math.abs(aligned[1]-mc.getWindow().getGuiScaledHeight()*.5)<2);
                spatialYawBefore=mc.player.getYRot();spatialMove(640,450,0,0);spatialMove(640,450,170,35);
                capture("walls-hold-normal");
            },12);
            add("walls-hold-native-look",()->spatialMove(640,450,90,-20),()->true,()->{
                check("walls-held-mouse-turns-player",Math.abs(mc.player.getYRot()-spatialYawBefore)>1);
                check("walls-held-camera-at-eye",((net.minecraft.world.phys.Vec3)spatialCameraPosition()).distanceTo(mc.player.getEyePosition())<.03);
                check("walls-held-geometry-stable",wallsBefore.equals(wallsGeometry()));
                record("walls-hold-animation-samples","INFO",wallsTransitionSamples.toString());
                record("walls-hold-camera-samples","INFO",wallsCameraSamples.toString());
                wallsTransitionSamples.clear();wallsCameraSamples.clear();spatialHeldInputKey=-1;
            },8);
            add("walls-hold-return",()->{},()->!screen().isCameraControlActive()&&((Number)call(ClassFor("com.salts_inventory_update.spatial.SpatialMovementTransition"),"blend")).doubleValue()<.001,()->{
                check("walls-return-animated",wallsTransitionSamples.stream().anyMatch(v->v>.05&&v<.95));
                check("walls-camera-travels-from-eye",wallsCameraSamples.stream().filter(v->v>.1).distinct().count()>3&&wallsCameraSamples.get(wallsCameraSamples.size()-1)>.5);
                check("walls-return-geometry",wallsBefore.equals(wallsGeometry()));wallsCheck("walls-return");capture("walls-return-spatial");
                wallsObserveTransition=false;
            },12);
            if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_MANUAL"))&&!"true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_WITH_REGRESSION")))
                add("walls-manual",()->SaltsInventoryConfig.update(c->c.toggleMovementControl=true),()->Files.exists(output.resolve("continue")),()->{},10);
        }
        add("walls-cleanup",InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->{},5);
    }
    private static void addSpatialHotbarProbe() {
        add("findings-hud-config",()->{closeWindows();SaltsInventoryConfig.update(c->{c.hasSeenInstructionsWindow=true;c.expandableInventory=false;c.returnHotbarToInventory=false;c.toggleMovementControl=true;});spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);},()->true,()->{},3);
        addContainer("findings-hud-chest","minecraft:chest",0);STEPS.removeLast();
        spatialFinding("hud-probe-baseline",()->{InventoryDesktopScreen.openOrToggleInventory(mc);for(var w:screen().workspaceAccess().windows())w.handle().moveTo(w.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY?260:30,110);spatialMove(640,450,0,0);});
        add("findings-hud-pickup",()->{var p=slotPoint(0);spatialClick(p[0],p[1]);},()->carried()==32,()->{},8);
        spatialFinding("hud-probe-hover",()->{var p=hudPoint(2);spatialPoint(p[0],p[1]);});
        add("findings-hud-place",()->{
            var p=hudPoint(2);spatialPoint(p[0],p[1]);var util=ClassFor("org.tastytrash.spatialGUI.util.MouseHandlerUtil");
            double x=((Number)call(util,"getSourceX")).doubleValue(),y=((Number)call(util,"getSourceY")).doubleValue();
            findingsHudOnScreen=x>=0&&y>=0&&x<mc.getWindow().getScreenWidth()&&y<mc.getWindow().getScreenHeight();
            record("finding-hud-target-reachable",findingsHudOnScreen?"PASS":"INFO","physical target="+x+","+y+"; monitor="+mc.getWindow().getScreenWidth()+","+mc.getWindow().getScreenHeight());
            if(findingsHudOnScreen)spatialClick(p[0],p[1]);
        },()->!findingsHudOnScreen||carried()==0,()->{
            capture("finding-hud-probe-result");
            if(findingsHudOnScreen){var state=server(()->player().getInventory().getItem(2).getCount());addFirst("findings-hud-server",()->{},state::isDone,()->check("finding-hud-server-stack32",state.join()==32),3);}
        },15);
        add("findings-hud-close",InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->{},10);
    }
    private static void spatialFinding(String name,Runnable action) {
        add("finding-"+name,action,InWorldGameplayHarness::spatialActive,()->{
            capture("finding-"+name);
            var info=new LinkedHashMap<String,Object>();
            info.put("frame",List.of(mc.getWindow().getScreenWidth(),mc.getWindow().getScreenHeight()));
            info.put("gui",List.of(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight()));
            info.put("windows",screen().workspaceAccess().windows().stream().map(w->w.handle().state()).toList());
            Object camera=spatialCamera();
            info.put("camera",List.of(call(camera,"yRot"),call(camera,"xRot")));
            info.put("carried",carried());info.put("movement",screen().isCameraControlActive());
            try {
                var fit=field(ClassFor("com.salts_inventory_update.spatial.SpatialPanelPresentation"),"lastFit");
                var bounds=call(fit,"bounds");var available=call(fit,"available");
                info.put("fitBounds",bounds);info.put("fitAvailable",available);
                double epsilon=.003;
                check("fit-contained-"+name,((Number)call(bounds,"left")).doubleValue()>=((Number)call(available,"left")).doubleValue()-epsilon
                    &&((Number)call(bounds,"right")).doubleValue()<=((Number)call(available,"right")).doubleValue()+epsilon
                    &&((Number)call(bounds,"bottom")).doubleValue()>=((Number)call(available,"bottom")).doubleValue()-epsilon
                    &&((Number)call(bounds,"top")).doubleValue()<=((Number)call(available,"top")).doubleValue()+epsilon);
                var canvas=call(ClassFor("com.salts_inventory_update.spatial.SpatialDesktopCanvas"),"get");info.put("canvas",canvas);
            } catch(RuntimeException oldArtifact) {if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_FIXES")))throw oldArtifact;}
            var config=new LinkedHashMap<String,Object>();
            for(String key:List.of("firstPersonModeInventory","firstPersonModeContainers","curvedScreenEnabled","useCrosshairForFirstPerson","disableFirstPersonParallax","disableThirdPersonParallax","firstPersonScreenScale","screenScale","hideHud","hideHotbar")) {
                try{config.put(key,field(spatialConfig(),key));}catch(IllegalArgumentException missing){}
            }
            info.put("spatial",config);
            try{Files.writeString(output.resolve("finding-"+name+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(info));}catch(Exception e){throw new IllegalStateException(e);}
        },30);
    }
    private static void spatialArrange(int x,int y) {
        var w=screen().workspaceAccess().windows().stream().filter(v->v.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY).findFirst().orElseThrow();w.handle().moveTo(x,y);
    }
    private static void addSpatialFindingsRegression() {
        add("findings-configure",()->{
            closeWindows();SaltsInventoryConfig.update(c->{c.hasSeenInstructionsWindow=true;c.expandableInventory=false;c.persistentWindows=false;c.returnHotbarToInventory=false;c.toggleMovementControl=true;c.enableWindowSnapping=false;});
            setMovementBinding("KEY_LALT");spatialSet("enabled",true);spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);spatialSet("useCrosshairForFirstPerson",false);
        },()->true,()->{},3);
        addContainer("findings-chest","minecraft:chest",0);STEPS.removeLast();
        spatialFinding("baseline",()->{InventoryDesktopScreen.openOrToggleInventory(mc);for(var w:screen().workspaceAccess().windows())w.handle().moveTo(w.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY?260:30,110);spatialMove(640,450,0,0);});
        spatialFinding("left-mid",()->{screen().workspaceAccess().windows().stream().filter(w->w.kind()==DesktopWorkspaceWindow.Kind.OTHER).findFirst().orElseThrow().handle().moveTo(0,210);});
        spatialFinding("left-bottom",()->{screen().workspaceAccess().windows().stream().filter(w->w.kind()==DesktopWorkspaceWindow.Kind.OTHER).findFirst().orElseThrow().handle().moveTo(0,290);});
        spatialFinding("right-mid",()->{var w=screen().workspaceAccess().windows().stream().filter(v->v.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY).findFirst().orElseThrow();spatialArrange(mc.getWindow().getGuiScaledWidth()-w.handle().state().width(),110);});
        spatialFinding("bottom-right",()->{var s=screen().workspaceAccess().windows().stream().filter(v->v.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY).findFirst().orElseThrow().handle().state();spatialArrange(mc.getWindow().getGuiScaledWidth()-s.width(),mc.getWindow().getGuiScaledHeight()-s.height());});
        spatialFinding("large-window",()->{var w=screen().workspaceAccess().windows().stream().filter(v->v.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY).findFirst().orElseThrow();w.handle().resizeTo(370,280);w.handle().moveTo(200,100);});
        spatialFinding("carry-layout",()->{var w=screen().workspaceAccess().windows().stream().filter(v->v.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY).findFirst().orElseThrow();w.handle().resizeTo(230,170);w.handle().moveTo(280,110);screen().workspaceAccess().windows().stream().filter(v->v.kind()==DesktopWorkspaceWindow.Kind.OTHER).findFirst().orElseThrow().handle().moveTo(30,130);});
        add("findings-pickup",()->{var p=slotPoint(0);spatialClick(p[0],p[1]);},()->carried()==32,()->check("finding-real-server-menu-pickup",true),8);
        spatialFinding("carry-interior",()->spatialPoint(200,210));
        spatialFinding("carry-title",()->spatialPoint(75,115));
        spatialFinding("carry-panel-left",()->spatialPoint(1,210));
        spatialFinding("carry-outside",()->spatialMove(0,0,0,0));
        add("findings-return-stack",()->{var p=slotPoint(0);spatialClick(p[0],p[1]);},()->carried()==0,()->assertContainer("finding-stack-returned",0,32,0),8);
        spatialFinding("hotbar-scale-three",()->{mc.options.guiScale().set(3);resizeHudGui();});
        spatialFinding("hotbar-scale-two",()->{mc.options.guiScale().set(2);resizeHudGui();});
        spatialFinding("first-mouse-center",()->{spatialSet("firstPersonModeInventory",true);spatialSet("firstPersonModeContainers",true);spatialMove(640,450,0,0);});
        spatialFinding("first-mouse-corner",()->spatialMove(0,0,0,0));
        spatialFinding("first-no-parallax",()->spatialSet("disableFirstPersonParallax",true));
        spatialFinding("first-curved",()->{spatialSet("curvedScreenEnabled",true);spatialMove(640,450,0,0);});
        spatialFinding("first-crosshair",()->spatialSet("useCrosshairForFirstPerson",true));
        spatialFinding("third-no-parallax",()->{spatialSet("curvedScreenEnabled",false);spatialSet("useCrosshairForFirstPerson",false);spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);spatialSet("disableThirdPersonParallax",true);});
        spatialFinding("wide-frame",()->{call(mc.getWindow(),"setWindowed",1280,720);resizeHudGui();});
        spatialFinding("tall-frame",()->{call(mc.getWindow(),"setWindowed",1000,900);resizeHudGui();});
        spatialFinding("restored-frame",()->{call(mc.getWindow(),"setWindowed",1280,900);resizeHudGui();});
        spatialFinding("gameplay-camera",()->{dispatchMovementKey("KEY_LALT","PRESS");dispatchMovementKey("KEY_LALT","RELEASE");});
        spatialFinding("desktop-return",()->{dispatchMovementKey("KEY_LALT","PRESS");dispatchMovementKey("KEY_LALT","RELEASE");});
        if("true".equalsIgnoreCase(System.getenv("SIU_QA_SPATIAL_MANUAL"))) add("spatial-manual-review",()->{},()->Files.exists(output.resolve("continue")),()->{},10);
        add("findings-close",InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->capture("finding-closed"),15);
    }

    /** Extra visual evidence only; production JARs and normal focused profiles are unchanged. */
    private static void addSpatialVisualEdges() {
        add("spatial-report-overlap",()->{
            spatialSet("useCrosshairForFirstPerson",false);spatialSet("curvedScreenEnabled",false);
            spatialSet("firstPersonModeInventory",false);spatialSet("firstPersonModeContainers",false);
            SaltsInventoryConfig.update(c->c.returnHotbarToInventory=true);screen().refreshInventoryWindowLayout(true);
            int i=0;for(var w:screen().workspaceAccess().windows())w.handle().moveTo(18+90*i,35+24*i++);
        },InWorldGameplayHarness::spatialActive,()->check("report-three-windows-one-panel",screen().workspaceAccess().windows().size()==3),25);
        add("spatial-report-front-window",()->{
            var first=screen().workspaceAccess().windows().get(0);check("report-window-focus-request",first.handle().focus());
        },()->true,()->{},12);
        add("spatial-report-resized-window",()->{
            var w=screen().workspaceAccess().windows().stream().filter(v->v.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY).findFirst().orElseThrow();
            var s=w.handle().state();check("report-resize-request",w.handle().resizeTo(s.width()+50,s.height()+25));w.handle().moveTo(260,75);
        },()->true,()->{},20);
        add("spatial-report-panel-edge",()->{
            var w=screen().workspaceAccess().windows().get(0);var s=w.handle().state();
            w.handle().moveTo(mc.getWindow().getGuiScaledWidth()-s.width(),mc.getWindow().getGuiScaledHeight()-s.height());spatialMove(0,0,0,0);
        },()->true,()->check("report-outside-edge-no-slot",call(screen(),"slotAt",0D,0D)==null),15);
        add("spatial-report-explicit-exclusion",()->spatialSet("disabledScreens",new ArrayList<>(List.of(screen().getClass().getName()))),()->!spatialActive(),()->check("report-exclusion-keeps-windows",screen().workspaceAccess().windows().size()==3),25);
        add("spatial-report-exclusion-restored",()->spatialSet("disabledScreens",new ArrayList<String>()),InWorldGameplayHarness::spatialActive,()->{},25);
        add("spatial-report-containers-disabled",()->spatialSet("containers",false),()->!spatialActive(),()->{},25);
        add("spatial-report-containers-restored",()->spatialSet("containers",true),InWorldGameplayHarness::spatialActive,()->{},25);
        add("spatial-report-perspective-exclusion",()->spatialSet("disableFirstPerson",true),()->!spatialActive(),()->{},25);
        add("spatial-report-perspective-restored",()->spatialSet("disableFirstPerson",false),InWorldGameplayHarness::spatialActive,()->{},25);
        add("spatial-report-single-player-window",()->{closeWindows();InventoryDesktopScreen.openOrToggleInventory(mc);},()->sessions().isEmpty()&&screen().workspaceAccess().windows().size()==1&&spatialActive(),()->{},25);
        add("spatial-report-inventory-disabled",()->spatialSet("inventory",false),()->!spatialActive(),()->{},25);
        add("spatial-report-inventory-restored",()->spatialSet("inventory",true),InWorldGameplayHarness::spatialActive,()->{},25);
        add("spatial-report-autodetect-first",()->spatialSet("autoDetectCameraMode",true),()->(Boolean)call(ClassFor("org.tastytrash.spatialGUI.client.SpatialGUIClient"),"getEffectiveFirstPersonMode"),()->{},25);
        add("spatial-report-autodetect-third",()->call(mc.options,"setCameraType",enumValue("net.minecraft.client.CameraType","THIRD_PERSON_BACK")),()->!(Boolean)call(ClassFor("org.tastytrash.spatialGUI.client.SpatialGUIClient"),"getEffectiveFirstPersonMode"),()->{},25);
        add("spatial-report-third-exclusion",()->spatialSet("disableThirdPerson",true),()->!spatialActive(),()->{},25);
        add("spatial-report-third-restored",()->{spatialSet("disableThirdPerson",false);spatialSet("autoDetectCameraMode",false);call(mc.options,"setCameraType",enumValue("net.minecraft.client.CameraType","FIRST_PERSON"));},InWorldGameplayHarness::spatialActive,()->{},25);
        add("spatial-report-gui-scale-three",()->{mc.options.guiScale().set(3);resizeHudGui();},InWorldGameplayHarness::spatialActive,()->check("report-rescale-retains-inventory",windowKind("INVENTORY")!=null),25);
        add("spatial-report-gui-scale-two",()->{mc.options.guiScale().set(2);resizeHudGui();},InWorldGameplayHarness::spatialActive,()->{},25);
        add("spatial-report-hide-hud",()->{SaltsInventoryConfig.update(c->c.returnHotbarToInventory=false);screen().refreshInventoryWindowLayout(true);spatialSet("hideHud",true);},()->true,()->check("report-spatial-hide-hud-respected",(Boolean)call(ClassFor("org.tastytrash.spatialGUI.client.SpatialGUIClient"),"shouldHideHud")),25);
        add("spatial-report-hide-hotbar",()->{spatialSet("hideHud",false);spatialSet("hideHotbar",true);},()->true,()->check("report-spatial-hide-hotbar-respected",(Boolean)call(ClassFor("org.tastytrash.spatialGUI.client.SpatialGUIClient"),"shouldHideHotbar")),25);
        add("spatial-report-hud-restored",()->{spatialSet("hideHotbar",false);SaltsInventoryConfig.update(c->c.returnHotbarToInventory=true);screen().refreshInventoryWindowLayout(true);},()->true,()->{},25);
        addContainer("report-manual-chest","minecraft:chest",0);STEPS.removeLast();
        add("spatial-report-manual-layout",()->{InventoryDesktopScreen.openOrToggleInventory(mc);for(var w:screen().workspaceAccess().windows())w.handle().moveTo(w.kind()==DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY?240:8,35);},InWorldGameplayHarness::spatialActive,()->{},25);
    }

    private static boolean syntheticShift;
    private static com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTab searchItemTab;
    private static int searchCodexVariants;
    private static ItemStack searchItem(com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry entry) {
        Object value=entry.ingredient();
        if(value instanceof ItemStack stack)return stack;
        try {Object nested=call(value,"getValue");return nested instanceof ItemStack stack?stack:ItemStack.EMPTY;}
        catch(RuntimeException ignored){return ItemStack.EMPTY;}
    }
    private static void addAncientRemnantsSearchRegression() {
        add("ancient-search-configure", () -> SaltsInventoryConfig.update(c -> c.hasSeenInstructionsWindow=true),
            () -> true, () -> {
                check("ancient-remnants-loaded",com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("ancient_remnants"));
                check("compatibility-loaded",com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("salts_inventory_compat"));
            }, 2);
        add("ancient-search-open", () -> { closeWindows(); InventoryDesktopScreen.openOrToggleJei(mc); },
            () -> windowKind("JEI") != null, () -> {
                var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
                String expected=SCENARIO.equals("browser-rei")?"roughlyenoughitems":SCENARIO.substring("browser-".length());
                check("search-provider-available",access.isAvailable());
                check("search-provider-selected",expected.equals(access.source().id()));
                var tabs=access.tabs();
                searchItemTab=tabs.stream().filter(t->t.uid().toLowerCase(Locale.ROOT).contains("item") && t.kind()==com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind.INGREDIENTS).findFirst().orElseThrow();
                Object w=windowKind("JEI");
                try { var selected=w.getClass().getDeclaredField("jeiSelectedTabUid"); selected.setAccessible(true); selected.set(w,searchItemTab.uid()); } catch(ReflectiveOperationException e) { throw new IllegalStateException(e); }
                call(screen(),"setJeiSearchText",w,"");
                var entries=access.filteredEntries(searchItemTab);
                check("search-baseline-populated",!entries.isEmpty());
                var codices=entries.stream().filter(e->{var stack=searchItem(e);return stack!=null&&!stack.isEmpty()&&stack.getItem()==registryValue("ITEM","ancient_remnants:monolith_codex");}).toList();
                check("search-baseline-codex-present",!codices.isEmpty());
                searchCodexVariants=codices.size();
                for(var codex:codices)check("codex-world-tooltip",!access.tooltip(codex).isEmpty());
                record("codex-variants","PASS",Integer.toString(codices.size()));
                capture("ancient-search-before");
            }, 15);
        // The pinned JEI builds use $ for tooltips and # for tags; REI uses # for tooltips.
        String tooltipQuery=SCENARIO.equals("browser-jei")?"$r":"#r";
        String codexTooltipQuery=SCENARIO.equals("browser-jei")?"$pages":"#codex";
        for(String query:List.of("r",tooltipQuery,"monolith",codexTooltipQuery,"@ancient_remnants","crafting table","salts_no_matching_item_921")) {
            String name="ancient-query-"+query.replaceAll("[^a-zA-Z0-9]","-");
            add(name, () -> call(screen(),"setJeiSearchText",windowKind("JEI"),query),
                () -> true, () -> {
                    var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
                    var entries=access.filteredEntries(searchItemTab);
                    if(query.startsWith("salts_no_"))check("search-no-results",entries.isEmpty());
                    else check("search-results-"+query,!entries.isEmpty());
                    if(query.equals("monolith")||query.equals(codexTooltipQuery)||query.equals("@ancient_remnants"))
                        check("search-keeps-codex-"+query,entries.stream().filter(e->{var s=searchItem(e);return s!=null&&!s.isEmpty()&&s.getItem()==registryValue("ITEM","ancient_remnants:monolith_codex");}).count()==searchCodexVariants);
                    capture(name);
                }, 12);
        }
        add("ancient-search-clear",()->call(screen(),"setJeiSearchText",windowKind("JEI"),""),()->true,()->{
            var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            check("search-clear-restores-entries",!access.filteredEntries(searchItemTab).isEmpty());capture("ancient-search-cleared");
            closeWindows();
        }, 10);
    }
    public static boolean syntheticShiftHeld() {return syntheticShift;}
    private static int simulatedHeldKey = -1;
    public static boolean syntheticKeyHeld(int key) { return key >= 0 && key == simulatedHeldKey; }
    /** Setup and read-only server observation only. All subsequent gestures come from Computer Use. */
    private static void addManualMouseTweaksFixture() {
        add("manual-configure", () -> SaltsInventoryConfig.update(c -> {
            c.hasSeenInstructionsWindow=true;c.expandableInventory=false;c.openUnlocked=true;
            c.allowResizing=true;c.enableWindowSnapping=false;
        }), () -> true, () -> {}, 2);
        add("manual-blocks-and-items", () -> server(() -> {
            var level=serverLevel();
            for(int i=0;i<4;i++) {
                String block=i==1?"minecraft:barrel":i==3?"minecraft:crafting_table":"minecraft:chest";
                BlockPos pos=origin.offset((i%2)*2,0,(i/2)*2);
                Object value=registryValue("BLOCK",block);
                level.setBlock(pos,(net.minecraft.world.level.block.state.BlockState)call(value,"defaultBlockState"),3);
                if(level.getBlockEntity(pos) instanceof Container c) {
                    c.clearContent();c.setItem(0,new ItemStack(Items.STONE,i==0?32:20));
                    c.setItem(1,new ItemStack(Items.STONE,16));c.setItem(2,new ItemStack(Items.DIRT,10));
                    c.setItem(3,new ItemStack(Items.STONE,4));
                }
            }
            var inventory=player().getInventory();inventory.clearContent();
            inventory.setItem(9,new ItemStack(Items.STONE,24));inventory.setItem(10,new ItemStack(Items.STONE,8));
            inventory.setItem(11,new ItemStack(Items.DIRT,12));inventory.setItem(12,new ItemStack(Items.OAK_PLANKS,16));
            inventory.setItem(13,new ItemStack(Items.IRON_INGOT,3));
            player().inventoryMenu.setCarried(ItemStack.EMPTY);mtSync();return null;
        }), InWorldGameplayHarness::taskDone, () -> {}, 8);
        for(int index=0;index<4;index++) {
            final int i=index;
            if(i==2)add("manual-register-api",InWorldGameplayHarness::mtRegisterWindow,()->true,()->{},2);
            add("manual-open-"+i, () -> server(() -> {
                var level=serverLevel();BlockPos pos=origin.offset((i%2)*2,0,(i/2)*2);
                player().openMenu((net.minecraft.world.MenuProvider)call(level.getBlockState(pos),"getMenuProvider",level,pos));
                if(i==3 && "true".equalsIgnoreCase(System.getenv("SIU_QA_MANUAL_CRAFTING_READY"))) {
                    player().getInventory().clearContent();
                    player().getInventory().setItem(9,new ItemStack(Items.STONE,20));
                    player().getInventory().setItem(10,new ItemStack(Items.DIRT,12));
                    player().getInventory().setItem(11,new ItemStack(Items.OAK_PLANKS,12));
                    player().getInventory().setItem(12,new ItemStack(Items.IRON_INGOT,3));
                    Object owner=call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"),"sessions",player());
                    AbstractContainerMenu crafting=((Map<?,?>)field(owner,"sessions")).values().stream()
                        .map(session->(AbstractContainerMenu)field(session,"menu"))
                        .filter(menu->menu instanceof net.minecraft.world.inventory.CraftingMenu).findFirst().orElseThrow();
                    for(int slot:List.of(1,2,4,5))crafting.getSlot(slot).set(new ItemStack(Items.OAK_PLANKS,1));
                    crafting.broadcastFullState();mtSync();
                }
                return null;
            }), () -> taskDone() && sessions().size()>=i+1, () -> {},8);
        }
        add("manual-layout",()->{
            InventoryDesktopScreen.openOrToggleInventory(mc);
            int[][] locations={{8,8},{328,8},{328,205},{8,205}};
            for(int i=0;i<4;i++) {
                Object w=windowSession(sessions().get(i).sessionId());
                try {for(String axis:List.of("x","y")) {var f=w.getClass().getDeclaredField(axis);f.setAccessible(true);f.setInt(w,locations[i][axis.equals("x")?0:1]);}}
                catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
            }
        },()->windowKind("INVENTORY")!=null,()->{
            try{Files.writeString(output.resolve("manual-ready.json"),new GsonBuilder().setPrettyPrinting().create().toJson(Map.of("minecraft",VersionInfo.MINECRAFT_VERSION,"mods",loadedMods(),"core",SaltsInventoryUpdate.class.getProtectionDomain().getCodeSource().getLocation().toString())));}
            catch(Exception e){throw new IllegalStateException(e);}
        },5);
    }
    private static List<String> manualContents(Container container) {
        List<String> items=new ArrayList<>();
        for(int i=0;i<container.getContainerSize();i++) {
            ItemStack stack=container.getItem(i);
            if(!stack.isEmpty())items.add(i+":"+stack.getItem()+"="+stack.getCount());
        }
        return items;
    }
    private static void manualMouseTweaksObserve() {
        if(elapsedTicks%20!=0)return;
        mc.getSingleplayerServer().execute(()->{
            try {
                Map<String,Object> snapshot=new LinkedHashMap<>();
                snapshot.put("time",System.currentTimeMillis());snapshot.put("player",manualContents(player().getInventory()));
                snapshot.put("cursor",player().inventoryMenu.getCarried().toString());
                for(int i=0;i<3;i++)if(serverLevel().getBlockEntity(origin.offset((i%2)*2,0,(i/2)*2)) instanceof Container c)snapshot.put("container"+i,manualContents(c));
                Files.writeString(output.resolve("manual-state.json"),new GsonBuilder().setPrettyPrinting().create().toJson(snapshot));
            }catch(Exception e){SaltsInventoryUpdate.LOGGER.error("Manual inventory observation failed",e);}
        });
    }
    private static com.salts_inventory_update.api.integration.DesktopSubscription raisedQaRegistration;
    private static String raisedOriginalConfig;
    private static final boolean RAISED_ABSENT = "true".equalsIgnoreCase(System.getenv("SIU_QA_RAISED_ABSENT"));

    private static void resizeHudGui() {
        try { call(mc, "resizeGui"); } catch (IllegalArgumentException legacy) { call(mc, "resizeDisplay"); }
    }
    private static DesktopHudLayout hudLayout() { return (DesktopHudLayout) call(screen(), "detachedHudLayout"); }
    private static DesktopHudSlot hudSlot(int index) {
        return hudLayout().slots().stream().filter(slot -> index == 9
            ? slot.kind() == DesktopHudSlot.Kind.OFFHAND
            : slot.kind() == DesktopHudSlot.Kind.HOTBAR && slot.index() == index).findFirst().orElseThrow();
    }
    private static double[] hudPoint(int index) {
        var slot = hudSlot(index); return new double[] {slot.transform().screenX(8), slot.transform().screenY(8)};
    }
    private static void clickHud(int index) { var point = hudPoint(index); clickAt(point[0], point[1]); }
    private static void raisedConfig(int x, int y, boolean groups) {
        if (RAISED_ABSENT) return;
        try {
            Path path = ((java.io.File) field(ClassFor("dev.yurisuika.raised.config.Config"), "file")).toPath();
            if (raisedOriginalConfig == null) raisedOriginalConfig = Files.readString(path);
            String configured = groups ? "{\"Default\":{\"offset\":{\"x\":0,\"y\":2},\"layers\":{\"minecraft:hotbar\":{\"position\":\"BOTTOM\"}}},\"Additional\":{\"offset\":{\"x\":" + x + ",\"y\":" + y + "},\"layers\":{\"minecraft:hotbar\":{\"position\":\"BOTTOM_LEFT\"}}}}" : "{}";
            Files.writeString(path, "{\"groups\":" + configured + ",\"settings\":{\"selectionIndicator\":\"AUTO\"}}");
            call(ClassFor("dev.yurisuika.raised.config.Config"), "load");
        } catch (Exception failure) { throw new IllegalStateException(failure); }
    }
    private static void verifyHud(String label, int dx, int dy) {
        var window = mc.getWindow();
        for (int index = 0; index < 10; index++) {
            var geometry = hudSlot(index);
            int baseX = window.getGuiScaledWidth() / 2 - 88 + (index == 9 ? -29 : index * 20);
            int baseY = window.getGuiScaledHeight() - 19;
            check(label + "-geometry-" + index, geometry.transform().x() == baseX + dx && geometry.transform().y() == baseY + dy);
            var point = hudPoint(index);
            Object hit = call(screen(), "detachedHudSlotAt", point[0], point[1]);
            check(label + "-hit-" + index, hit != null && ((Slot) call(hit, "slot")).getContainerSlot() == (index == 9 ? 40 : index));
            check(label + "-world-ownership-" + index, (Boolean) call(screen(), "isPointOverInteractiveUi", point[0], point[1]));
            Object proxy = call(screen(), "mouseTweaksSlotAt", point[0], point[1]);
            check(label + "-mouse-tweaks-target-" + index, proxy instanceof Slot target
                && target.x == geometry.transform().pixelX(0) && target.y == geometry.transform().pixelY(0));
        }
    }
    private static void addHudVisibilityRegression() {
        add("hud-visibility-configure", () -> {
            closeWindows();
            SaltsInventoryConfig.update(config -> {
                config.persistentWindows = false; config.hasSeenInstructionsWindow = true;
                config.returnHotbarToInventory = false;
            });
            mc.options.guiScale().set(2); resizeHudGui();
            server(() -> {
                command("gamemode survival"); command("gamerule naturalRegeneration false");
                command("item replace entity @p armor.chest with minecraft:iron_chestplate");
                command("experience set @p 7 levels"); command("experience add @p 3 points");
                player().setHealth(14.0F); player().getFoodData().setFoodLevel(14);
                return null;
            });
        }, InWorldGameplayHarness::taskDone, () -> {}, 10);
        add("hud-open-option-off", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
            () -> windowKind("INVENTORY") != null, () -> {
                for (var window : screen().workspaceAccess().windows()) window.handle().moveTo(8, 8);
            }, 3);
        add("hud-visible-option-off", () -> {}, () -> true, () -> {
            check("hud-option-off-visible", !com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            capture("hud-option-off");
        }, 8);
        add("hud-hidden-option-on", () -> {
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = true);
            screen().refreshInventoryWindowLayout(false);
        },
            () -> true, () -> {
                check("hud-option-on-hidden", com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
                capture("hud-option-on");
            }, 8);
        add("hud-visible-toggle-back", () -> {
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = false);
            screen().refreshInventoryWindowLayout(true);
        },
            () -> true, () -> {
                check("hud-toggle-back-visible", !com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
                capture("hud-toggle-back");
            }, 8);
        add("hud-closed-option-on", () -> {
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = true); closeWindows();
        }, () -> sessions().isEmpty() && !(nativeScreen() instanceof InventoryDesktopScreen), () -> {
            check("hud-closed-visible", !com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            capture("hud-closed");
        }, 8);
        add("hud-reopen-option-on", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
            () -> windowKind("INVENTORY") != null, () -> {
                check("hud-reopen-hidden", com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
                capture("hud-reopen");
            }, 8);
        if (HUD_MOVEMENT_ONLY || FULL_CORE) addHudMovementRegression();
        add("hud-visibility-cleanup", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 3);
    }

    private static void addHudMovementRegression() {
        add("hud-movement-seed", () -> {
            SaltsInventoryConfig.update(config -> config.toggleMovementControl = true);
            setMovementBinding("KEY_LALT");
            com.salts_inventory_update.client.WindowedInventoryClient.resetMovementControl();
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = false);
            call(screen(),"selectHotbarSlot",0);
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = true);
            server(() -> {
                for (int i = 0; i < 9; i++) player().getInventory().setItem(i, new ItemStack(Items.DIRT, i + 1));
                player().getInventory().setItem(9, new ItemStack(Items.SAND, 3));
                player().inventoryMenu.broadcastFullState();
                mtSync();
                return null;
            });
        }, () -> taskDone() && mc.player.getInventory().getItem(9).is(Items.SAND), () -> {
            check("hud-initial-selected-slot", hudSelected(mc.player.getInventory()) == 0);
        }, 5);
        add("hud-hidden-selection-blocked", () -> {
            hudPointerOutside();
            call(mc.mouseHandler, "onScroll", nativeWindowHandle(), 0D, -1D);
            check("hud-hidden-wheel-forward-blocked", hudSelected(mc.player.getInventory()) == 0);
            call(mc.mouseHandler, "onScroll", nativeWindowHandle(), 0D, 1D);
            check("hud-hidden-wheel-backward-blocked", hudSelected(mc.player.getInventory()) == 0);
            for (int i = 1; i <= 9; i++) {
                dispatchMovementKey("KEY_" + i, "PRESS"); dispatchMovementKey("KEY_" + i, "RELEASE");
                check("hud-hidden-number-" + i + "-blocked", hudSelected(mc.player.getInventory()) == 0);
            }
        }, () -> true, () -> {
            check("hud-hidden-wheel-blocked", hudSelected(mc.player.getInventory()) == 0);
            hudServerSelected("hidden-selection", 0);
            dispatchMovementKey("KEY_LALT", "PRESS"); dispatchMovementKey("KEY_LALT", "RELEASE");
        }, 5);
        add("hud-movement-toggle-visible", () -> {}, () -> screen().isCameraControlActive(), () -> {
            check("hud-toggle-shows-native-hud", !com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            capture("hud-movement-active");
            call(mc.mouseHandler, "onScroll", nativeWindowHandle(), 0D, -1D);
            check("hud-movement-wheel-selects", hudSelected(mc.player.getInventory()) == 1);
            // Put the grabbed cursor over a real inventory slot: this must select, rather than swap.
            var point = slotPoint(0, 9, windowKind("INVENTORY")); hudPointerAt(point[0], point[1]);
            check("hud-grabbed-cursor-over-slot", call(screen(), "hoveredSlotForKeyboardInput") != null);
            dispatchMovementKey("KEY_3", "PRESS"); dispatchMovementKey("KEY_3", "RELEASE");
            check("hud-movement-number-selects", hudSelected(mc.player.getInventory()) == 2);
        }, 5);
        add("hud-movement-authoritative", () -> {}, () -> true, () -> {
            hudServerSelected("movement-selection", 2);
            check("hud-movement-keeps-window-slot", mc.player.getInventory().getItem(9).is(Items.SAND));
            check("hud-movement-keeps-hotbar-stack", mc.player.getInventory().getItem(2).is(Items.DIRT));
            dispatchMovementKey("KEY_LALT", "PRESS"); dispatchMovementKey("KEY_LALT", "RELEASE");
        }, 5);
        add("hud-movement-release-locks", () -> {}, () -> !screen().isCameraControlActive(), () -> {
            check("hud-toggle-off-hides-native-hud", com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            hudPointerOutside();
            call(mc.mouseHandler, "onScroll", nativeWindowHandle(), 0D, -1D);
            dispatchMovementKey("KEY_9", "PRESS"); dispatchMovementKey("KEY_9", "RELEASE");
            check("hud-return-keeps-new-selection", hudSelected(mc.player.getInventory()) == 2);
            capture("hud-movement-inactive");
            setMovementBinding("KEY_P");
            dispatchMovementKey("KEY_LALT", "PRESS"); dispatchMovementKey("KEY_LALT", "RELEASE");
        }, 5);
        add("hud-movement-old-binding-ignored", () -> {}, () -> true, () -> {
            check("hud-old-alt-keeps-hidden", !screen().isCameraControlActive()
                && com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            dispatchMovementKey("KEY_P", "PRESS"); dispatchMovementKey("KEY_P", "RELEASE");
        }, 4);
        add("hud-movement-rebound-visible", () -> {}, () -> screen().isCameraControlActive(), () -> {
            check("hud-rebound-p-shows-hud", !com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
            hudPointerOutside();
            dispatchMovementKey("KEY_7", "PRESS"); dispatchMovementKey("KEY_7", "RELEASE");
            check("hud-rebound-number-selects", hudSelected(mc.player.getInventory()) == 6);
            capture("hud-movement-rebound");
        }, 4);
        add("hud-movement-mode-change", () -> SaltsInventoryConfig.update(config -> config.toggleMovementControl = false),
            () -> !screen().isCameraControlActive(), () -> {
                check("hud-hold-mode-without-held-key-hides", com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
                hudPointerOutside();
                dispatchMovementKey("KEY_1", "PRESS"); dispatchMovementKey("KEY_1", "RELEASE");
                check("hud-mode-change-locks-selection", hudSelected(mc.player.getInventory()) == 6);
                hudServerSelected("mode-change-selection", 6);
            }, 4);
        add("hud-movement-option-off", () -> {
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = false);
            screen().refreshInventoryWindowLayout(true);
        }, () -> true, () -> {
            hudPointerOutside();
            call(mc.mouseHandler, "onScroll", nativeWindowHandle(), 0D, -1D);
            check("hud-option-off-wheel-selects", hudSelected(mc.player.getInventory()) == 7);
            dispatchMovementKey("KEY_9", "PRESS"); dispatchMovementKey("KEY_9", "RELEASE");
            check("hud-option-off-number-selects", hudSelected(mc.player.getInventory()) == 8);
            hudServerSelected("option-off-selection", 8);
        }, 4);
        add("hud-movement-close-reset", () -> {
            SaltsInventoryConfig.update(config -> { config.returnHotbarToInventory = true; config.toggleMovementControl = true; });
            dispatchMovementKey("KEY_P", "PRESS"); dispatchMovementKey("KEY_P", "RELEASE");
        }, () -> screen().isCameraControlActive(), InWorldGameplayHarness::closeWindows, 3);
        add("hud-movement-reopen-reset", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
            () -> windowKind("INVENTORY") != null && !screen().isCameraControlActive(), () -> {
                check("hud-reopen-toggle-cleared", com.salts_inventory_update.client.WindowedInventoryClient.shouldHideHotbar());
                hudPointerOutside();
                dispatchMovementKey("KEY_1", "PRESS"); dispatchMovementKey("KEY_1", "RELEASE");
                check("hud-reopen-selection-stays-locked", hudSelected(mc.player.getInventory()) == 8);
                capture("hud-movement-reopen");
                setMovementBinding("KEY_LALT");
                SaltsInventoryConfig.update(config -> config.toggleMovementControl = false);
            }, 4);
    }

    private static int hudSelected(Object inventory) {
        try { return ((Number) call(inventory, "getSelectedSlot")).intValue(); }
        catch (IllegalArgumentException legacy) { return ((Number) field(inventory, "selected")).intValue(); }
    }

    private static void hudServerSelected(String label, int expected) {
        // Native carried-item packets and integrated-server execute tasks use
        // independent queues. Settling after a one-shot read cannot refresh an
        // early value. Observe delivery without repeating input or changing it.
        class SelectionObservation {
            CompletableFuture<Integer> pending;
            long started, sampledAt;
            int last = Integer.MIN_VALUE, samples;
            boolean matched, expired;

            void sample() {
                sampledAt = System.nanoTime();
                samples++;
                pending = server(() -> hudSelected(player().getInventory()));
            }

            void start() {
                started = System.nanoTime();
                sample();
            }

            boolean ready() {
                if (matched || expired) return true;
                long now = System.nanoTime();
                if (now - started >= 1_000_000_000L) {
                    expired = true;
                    return true;
                }
                if (!pending.isDone()) return false;
                last = pending.join(); // Propagate a failed authoritative read.
                if (last == expected) {
                    matched = true;
                    return true;
                }
                if (now - sampledAt >= 50_000_000L) sample();
                return false;
            }

            void verify() {
                record("hud-server-" + label + "-observation", "INFO",
                    "expected=" + expected + ", observed=" + last + ", samples=" + samples + ", expired=" + expired);
                check("hud-server-" + label, matched && last == expected);
            }
        }
        SelectionObservation observation = new SelectionObservation();
        addFirst("hud-server-" + label, observation::start, observation::ready, observation::verify, 3);
    }

    private static void hudPointerOutside() {
        hudPointerAt(mc.getWindow().getGuiScaledWidth() - 4, 4);
    }

    private static void hudPointerAt(double x, double y) {
        Object window = mc.getWindow();
        try {
            Field px = mc.mouseHandler.getClass().getDeclaredField("xpos"), py = mc.mouseHandler.getClass().getDeclaredField("ypos");
            px.setAccessible(true); py.setAccessible(true);
            px.setDouble(mc.mouseHandler, x * ((Number) call(window, "getScreenWidth")).doubleValue() / mc.getWindow().getGuiScaledWidth());
            py.setDouble(mc.mouseHandler, y * ((Number) call(window, "getScreenHeight")).doubleValue() / mc.getWindow().getGuiScaledHeight());
        } catch (ReflectiveOperationException failure) { throw new IllegalStateException(failure); }
    }

    private static void addRaisedHudRegression() {
        add("raised-configure", () -> {
            closeWindows();
            SaltsInventoryConfig.update(config -> {
                config.persistentWindows = false; config.hasSeenInstructionsWindow = true;
                config.returnHotbarToInventory = false; config.expandableInventory = false;
            });
            server(() -> { command("gamemode survival"); return null; });
        }, InWorldGameplayHarness::taskDone, () -> {
            check("raised-presence", com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("raised") != RAISED_ABSENT);
        }, 5);
        addContainer("raised-chest", "minecraft:chest", 0); STEPS.removeLast();
        add("raised-player-window", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
            () -> windowKind("INVENTORY") != null, () -> {
                for (var window : screen().workspaceAccess().windows()) {
                    window.handle().moveTo(window.kind() == DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY ? 230 : 8, 8);
                }
                raisedConfig(0, 0, true);
            }, 3);
        add("raised-default", () -> {}, () -> true, () -> {
            verifyHud("default", 0, RAISED_ABSENT ? 0 : -2); capture("raised-default");
        }, 3);
        add("raised-live-groups", () -> raisedConfig(100, 40, true), () -> true, () -> {
            verifyHud("live", RAISED_ABSENT ? 0 : 100, RAISED_ABSENT ? 0 : -42);
            if (!RAISED_ABSENT) {
                double oldX = mc.getWindow().getGuiScaledWidth() / 2 - 80, oldY = mc.getWindow().getGuiScaledHeight() - 11;
                check("old-hud-location-inactive", call(screen(), "detachedHudSlotAt", oldX, oldY) == null);
            }
            capture("raised-live-groups");
        }, 3);
        add("raised-gui-scale", () -> {
            mc.options.guiScale().set(3); resizeHudGui();
        }, () -> mc.getWindow().getGuiScale() == 3, () -> {
            verifyHud("gui-scale", RAISED_ABSENT ? 0 : 100, RAISED_ABSENT ? 0 : -42);
            capture("raised-gui-scale-3");
        }, 3);
        add("raised-gui-scale-restore", () -> {
            mc.options.guiScale().set(2); resizeHudGui();
        }, () -> mc.getWindow().getGuiScale() == 2, () -> {}, 3);
        add("raised-seed", () -> server(() -> {
            player().getInventory().clearContent();
            player().getInventory().setItem(0, new ItemStack(Items.DIRT, 12));
            player().getInventory().setItem(40, new ItemStack(Items.IRON_INGOT, 3));
            ((Container) serverLevel().getBlockEntity(origin)).clearContent();
            return null;
        }), () -> taskDone() && mc.player.getInventory().getItem(0).getCount() == 12, () -> {}, 4);
        add("raised-hotbar-pickup", () -> clickHud(0), () -> carried() == 12,
            () -> check("hotbar-pickup-real-cursor", mc.player.getInventory().getItem(0).isEmpty()), 3);
        add("raised-window-place", () -> clickSlot(0, left()), () -> carried() == 0 && currentSession().menu().getSlot(0).getItem().getCount() == 12,
            () -> { assertContainer("hud-to-window-server", 0, 12, 0); capture("raised-hotbar-to-window"); }, 3);
        add("raised-offhand-pickup", () -> clickHud(9), () -> carried() == 3, () -> {}, 3);
        add("raised-offhand-return", () -> clickHud(9), () -> carried() == 0,
            () -> check("offhand-return", mc.player.getInventory().getItem(40).getCount() == 3), 3);
        add("raised-drag-pickup", () -> clickSlot(0, left()), () -> carried() == 12, () -> {}, 3);
        add("raised-drag-between-hotbar-slots", () -> {
            var a = hudPoint(6); var b = hudPoint(7);
            mouse("mouseClicked", a[0], a[1], left(), 0, 0);
            mouse("mouseDragged", b[0], b[1], left(), b[0] - a[0], b[1] - a[1]);
            mouse("mouseReleased", b[0], b[1], left(), 0, 0);
        }, () -> carried() == 0 && mc.player.getInventory().getItem(6).getCount() == 6
            && mc.player.getInventory().getItem(7).getCount() == 6, () -> {
                var counts = server(() -> List.of(player().getInventory().getItem(6).getCount(), player().getInventory().getItem(7).getCount()));
                addFirst("raised-drag-server", () -> {}, counts::isDone,
                    () -> check("raised-drag-conservation", counts.join().equals(List.of(6, 6))), 3);
                capture("raised-drag-distribution");
            }, 3);
        add("raised-wheel-seed", () -> server(() -> {
            player().getInventory().setItem(0, new ItemStack(Items.DIRT, 4));
            ((Container)serverLevel().getBlockEntity(origin)).setItem(0, new ItemStack(Items.DIRT, 12));
            return null;
        }), () -> taskDone() && mc.player.getInventory().getItem(0).getCount() == 4, () -> {}, 3);
        add("raised-wheel", () -> {
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("mousetweaks")) {
                var point = hudPoint(0); scroll(point[0], point[1], 2);
            }
        }, () -> !com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("mousetweaks")
            || mc.player.getInventory().getItem(0).getCount() == 6, () -> {
                if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("mousetweaks")) {
                    var counts = server(() -> List.of(player().getInventory().getItem(0).getCount(), ((Container)serverLevel().getBlockEntity(origin)).getItem(0).getCount(), player().inventoryMenu.getCarried().getCount()));
                    addFirst("raised-wheel-server", () -> {}, counts::isDone,
                        () -> check("raised-wheel-conservation", counts.join().equals(List.of(6, 10, 0))), 3);
                } else record("raised-wheel", "SKIP", "Mouse Tweaks absent from this focused fixture");
            }, 3);
        add("raised-custom-layout", () -> raisedQaRegistration = DesktopHudApi.register("qa:layout", 100,
            (context, layout) -> layout.mapSlots(slot -> slot.kind() == DesktopHudSlot.Kind.HOTBAR && slot.index() == 0
                ? slot.withTransform(new DesktopTransform(context.viewportWidth() - 50, 60, 1.5))
                : slot)), () -> true, () -> {
            var point = hudPoint(0);
            Object hit = call(screen(), "slotAt", point[0], point[1]);
            check("custom-scale-input", hit != null && ((Slot)call(hit, "slot")).getContainerSlot() == 0);
            capture("raised-custom-layout");
        }, 3);
        add("raised-hidden-slot", () -> {
            raisedQaRegistration.close();
            raisedQaRegistration = DesktopHudApi.register("qa:layout", 100,
                (context, layout) -> layout.mapSlots(slot -> slot.kind() == DesktopHudSlot.Kind.OFFHAND ? slot.withVisibility(false) : slot));
        }, () -> true, () -> {
            var point = hudPoint(9);
            check("hidden-slot-no-input", call(screen(), "detachedHudSlotAt", point[0], point[1]) == null);
        }, 3);
        add("raised-window-hosted", () -> {
            raisedQaRegistration.close(); raisedQaRegistration = null;
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = true);
        }, () -> (Boolean)call(screen(), "usesInventoryWindowHotbar"), () -> {
            var point = hudPoint(0);
            check("window-hosted-no-detached-target", call(screen(), "detachedHudSlotAt", point[0], point[1]) == null);
            capture("raised-window-hosted");
        }, 3);
        add("raised-live-zero", () -> {
            SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = false);
            raisedConfig(0, 0, false);
        }, () -> true, () -> verifyHud("zero", 0, 0), 3);
        add("raised-cleanup", () -> {
            if (raisedOriginalConfig != null) {
                try { Files.writeString(((java.io.File)field(ClassFor("dev.yurisuika.raised.config.Config"), "file")).toPath(), raisedOriginalConfig); }
                catch(Exception failure) { throw new IllegalStateException(failure); }
                call(ClassFor("dev.yurisuika.raised.config.Config"), "load");
            }
            closeWindows();
        }, () -> sessions().isEmpty(), () -> check("hud-cleanup-no-session", sessions().isEmpty()), 3);
    }

    private static void addMouseTweaksRegression() {
        add("mt-configure", () -> SaltsInventoryConfig.update(c -> {
            c.hasSeenInstructionsWindow=true;c.expandableInventory=false;c.openUnlocked=true;
        }), () -> true, () -> {
            check("mouse-tweaks-installed-as-requested", com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("mousetweaks") != MT_ABSENT);
            check("compatibility-absent", !com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("salts_inventory_compat"));
        }, 2);
        addContainer("mt-chest", "minecraft:chest", 0); STEPS.removeLast();
        add("mt-api-detection", () -> {}, () -> true, () -> {
            boolean adapted;
            try { adapted=ClassFor("yalter.mousetweaks.api.IMTModGuiContainer3Ex").isInstance(screen()); }
            catch (Throwable absent) { adapted=false; }
            check("optional-screen-adapter", adapted != MT_ABSENT);
        }, 2);
        if (!MT_ABSENT) add("mt-first-event-paused", () -> {
            mtSetScreenField("cameraControl",true);
            try {mtEvent("mouseClicked",0,left());mtEvent("mouseReleased",0,left());}
            finally {mtSetScreenField("cameraControl",false);}
        }, () -> true, () -> check("camera-mode-input-resumes", !(Boolean)call(screen(),"mouseTweaksDisabled")),3);
        mtSeed("native", 32,16,0,0);
        if (MT_ABSENT) {
            add("standalone-normal-pickup", () -> clickSlot(0,left()), () -> carried()==32,
                () -> mtAuthoritative("standalone-normal-pickup",0,16,0,32), 5);
            add("standalone-normal-return", () -> clickSlot(0,left()), () -> carried()==0,
                () -> mtAuthoritative("standalone-normal-return",32,16,0,0), 5);
            add("standalone-shift-transfer", () -> {
                syntheticShift=true;
                try {clickSlot(0,left());} finally {syntheticShift=false;}
            }, () -> currentSession().menu().getSlot(0).getItem().isEmpty() && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                () -> {
                    mtAuthoritative("standalone-shift-transfer",0,16,32,0);
                    var hotbar=server(() -> java.util.stream.IntStream.range(0,9).map(i -> player().getInventory().getItem(i).getCount()).sum());
                    addFirst("standalone-core-hotbar-target",()->{},hotbar::isDone,()->check("standalone-shift-keeps-core-hotbar-destination",hotbar.join()==32),3);
                },5);
            add("standalone-cleanup", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 3);
            return;
        }
        add("mt-lmb-collect", () -> {
            mtEvent("mouseClicked",0,left()); mtEvent("mouseDragged",1,left()); mtEvent("mouseReleased",1,left());
        }, () -> carried()==48 && currentSession().menu().getSlot(1).getItem().isEmpty(),
            () -> { mtAuthoritative("native-lmb-collect",0,0,0,48);capture("native-lmb-collect"); }, 5);
        mtSeed("shift-lmb",32,16,0,0);
        add("mt-shift-lmb", () -> {
            record("shift-client-states","INFO","player="+mc.player.inventoryMenu.getStateId()+" chest="+currentSession().menu().getStateId());
            server(() -> {record("shift-server-states","INFO","player="+player().inventoryMenu.getStateId()+" chest="+serverMenu().getStateId());return null;});
            syntheticShift=true;
            try {mtEvent("mouseClicked",0,left());mtEvent("mouseDragged",1,left());mtEvent("mouseReleased",1,left());}
            finally {syntheticShift=false;}
        }, () -> currentSession().menu().getSlot(0).getItem().isEmpty() && currentSession().menu().getSlot(1).getItem().isEmpty(),
            () -> mtAuthoritative("native-shift-lmb",0,0,48,0),5);
        mtSeed("rmb",0,0,0,12);
        add("mt-rmb-revisit", () -> {
            mtEvent("mouseClicked",0,right());mtEvent("mouseDragged",1,right());mtEvent("mouseDragged",0,right());mtEvent("mouseReleased",0,right());
        }, () -> carried()==9 && currentSession().menu().getSlot(0).getItem().getCount()==2,
            () -> mtAuthoritative("native-rmb-revisit",2,1,0,9), 5);
        mtSeed("rmb-last-item",0,5,0,1);
        add("mt-rmb-last-item", () -> {
            mtEvent("mouseClicked",0,right());mtEvent("mouseDragged",1,right());mtEvent("mouseReleased",1,right());
        }, () -> true, () -> mtAuthoritative("rmb-stops-on-empty-cursor",1,5,0,0),6);
        mtSeed("rmb-disabled",0,0,0,12);
        add("mt-rmb-disabled", () -> {
            mtConfig("rmbTweak",false);
            mtEvent("mouseClicked",0,right());mtEvent("mouseDragged",1,right());mtEvent("mouseReleased",1,right());
        }, () -> carried()==10, () -> {mtAuthoritative("native-rmb-disabled",1,1,0,10);mtConfig("rmbTweak",true);},5);
        mtSeed("lmb-disabled",32,16,0,0);
        add("mt-lmb-disabled", () -> {
            mtConfig("lmbTweakWithItem",false);
            mtEvent("mouseClicked",0,left());mtEvent("mouseDragged",1,left());mtEvent("mouseReleased",1,left());
        }, () -> carried()==32, () -> {mtAuthoritative("native-lmb-disabled",0,16,0,32);mtConfig("lmbTweakWithItem",true);},5);
        mtSeed("wheel",32,0,0,0);
        add("mt-popup-blocks-transfer", () -> {
            mtSetScreenField("popupWindow",activeWindow);
            var p=slotPoint(0);scroll(p[0],p[1],-3);
        }, () -> true, () -> {
            mtSetScreenField("popupWindow",null);mtAuthoritative("popup-keeps-inventory",32,0,0,0);
        },5);
        add("mt-wheel-push", () -> { var p=slotPoint(0);
            call(screen(),"mouseTweaksSlotAt",p[0],p[1]);
            var slots=(List<Slot>)call(screen(),"mouseTweaksSlots");
            Slot emptyPlayer=slots.stream().filter(slot -> slot.container==mc.player.getInventory() && slot.getItem().isEmpty()).findFirst().orElseThrow();
            Slot raw=((Slot)call(field(emptyPlayer,"hit"),"slot"));
            record("wheel-settings","INFO","scaling="+field(field(ClassFor("yalter.mousetweaks.Main"),"config"),"scrollItemScaling")+" slots="+slots.size()+" emptyRawCapacity="+raw.getMaxStackSize(ItemStack.EMPTY)+" adapterCapacity="+emptyPlayer.getMaxStackSize(ItemStack.EMPTY));
            scroll(p[0],p[1],-3);
            record("wheel-local-state","INFO","cursor="+carried()+" pending="+call(DesktopContainerClient.class,"hasPendingSlotMutations"));
        },
            () -> currentSession().menu().getSlot(0).getItem().getCount()==29 && carried()==0,
            () -> mtAuthoritative("native-wheel-push-closed-player",29,0,3,0), 5);
        add("mt-wheel-pull", () -> { var p=slotPoint(0);scroll(p[0],p[1],2); },
            () -> currentSession().menu().getSlot(0).getItem().getCount()==31 && carried()==0,
            () -> mtAuthoritative("native-wheel-pull",31,0,1,0), 5);
        add("mt-wheel-fractional", () -> { var p=slotPoint(0);scroll(p[0],p[1],-.4);scroll(p[0],p[1],-.6); },
            () -> currentSession().menu().getSlot(0).getItem().getCount()==30 && carried()==0,
            () -> mtAuthoritative("native-wheel-fractional",30,0,2,0), 5);
        add("mt-wheel-disabled", () -> {
            try { field(ClassFor("yalter.mousetweaks.Main"),"config").getClass().getField("wheelTweak").setBoolean(field(ClassFor("yalter.mousetweaks.Main"),"config"),false); }
            catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
            var p=slotPoint(0);scroll(p[0],p[1],-2);
        }, () -> true, () -> {
            mtAuthoritative("upstream-wheel-config-respected",30,0,2,0);
            try { field(ClassFor("yalter.mousetweaks.Main"),"config").getClass().getField("wheelTweak").setBoolean(field(ClassFor("yalter.mousetweaks.Main"),"config"),true); }
            catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        }, 5);
        add("mt-close-native", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {},3);
        add("mt-register-api-window", InWorldGameplayHarness::mtRegisterWindow, () -> true, () -> {},3);
        addContainer("mt-api-chest", "minecraft:chest",0);STEPS.removeLast();
        mtSeed("api",32,16,0,0);
        add("mt-api-geometry", () -> {}, () -> true, () -> {
            var p=slotPoint(0); Object proxy=call(screen(),"mouseTweaksSlotAt",p[0],p[1]);
            check("api-window-custom-layout", field(activeWindow,"apiDefinition")!=null && proxy instanceof Slot && ((Slot)proxy).x==(int)p[0]-8);
            check("api-window-slots-enumerated", ((List<?>)call(screen(),"mouseTweaksSlots")).size()>=27);
            capture("api-custom-layout");
        },4);
        add("mt-api-lmb", () -> {
            mtEvent("mouseClicked",0,left());mtEvent("mouseDragged",1,left());mtEvent("mouseReleased",1,left());
        }, () -> carried()==48, () -> mtAuthoritative("api-lmb-collect",0,0,0,48),5);
        mtSeed("api-wheel",32,0,0,0);
        add("mt-api-wheel", () -> {var p=slotPoint(0);scroll(p[0],p[1],-2);},
            () -> currentSession().menu().getSlot(0).getItem().getCount()==30 && carried()==0,
            () -> {mtAuthoritative("api-wheel",30,0,2,0);capture("api-wheel-transfer");},5);
        mtSeed("api-virtual",0,0,0,12);
        add("mt-api-virtual-ignore", () -> {
            var p=slotPoint(2);Object slot=call(screen(),"mouseTweaksSlotAt",p[0],p[1]);
            check("api-virtual-slot-ignored",(Boolean)call(screen(),"mouseTweaksIgnored",slot));
            mtEvent("mouseClicked",0,right());mtEvent("mouseDragged",1,right());mtEvent("mouseDragged",2,right());mtEvent("mouseReleased",2,right());
        }, () -> carried()==10, () -> mtAuthoritative("api-virtual-excluded",1,1,0,10),5);
        add("mt-close-api", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {},3);
        addContainer("mt-crafting", "minecraft:crafting_table",0);STEPS.removeLast();
        add("mt-craft-seed", () -> server(() -> {
            player().getInventory().clearContent();player().inventoryMenu.setCarried(ItemStack.EMPTY);
            player().getInventory().setItem(9,new ItemStack(Items.STONE,20));
            var menu=serverMenu();for(int i:List.of(1,2,4,5))menu.getSlot(i).set(new ItemStack(Items.OAK_PLANKS,1));
            menu.broadcastFullState();mtSync();return null;
        }), () -> taskDone() && currentSession().menu().getSlot(0).getItem().is(Items.CRAFTING_TABLE), () -> {},5);
        add("mt-craft-wheel", () -> {
            var p=slotPoint(0); Object proxy=call(screen(),"mouseTweaksSlotAt",p[0],p[1]);
            record("mt-craft-diagnostics","INFO","proxy="+proxy+" ignored="+(proxy==null?"null":call(screen(),"mouseTweaksIgnored",proxy))+" output="+(proxy==null?"null":call(screen(),"mouseTweaksCraftingOutput",proxy))+" slots="+((List<?>)call(screen(),"mouseTweaksSlots")).size()+" disabled="+call(screen(),"mouseTweaksDisabled"));
            scroll(p[0],p[1],-3);
            record("mt-craft-after-scroll","INFO","result="+currentSession().menu().getSlot(0).getItem()+" pending="+call(DesktopContainerClient.class,"hasPendingSlotMutations"));
        },
            () -> true,
            () -> {
                var actual=server(() -> {
                    var menu=serverMenu();return List.of(1,2,4,5).stream().allMatch(i -> menu.getSlot(i).getItem().isEmpty())
                        && mtCount(player().getInventory(),Items.CRAFTING_TABLE)==1
                        && mtCount(player().getInventory(),Items.STONE)==20 && player().inventoryMenu.getCarried().isEmpty();
                });
                addFirst("mt-craft-authoritative",()->{},actual::isDone,()->check("craft-output-consumed-once",actual.join()),3);
                capture("native-crafting-wheel");
            },6);
        if(VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) add("mt-batch-authorization", () -> server(() -> {
            Object sessions=call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"),"sessions",player());
            long token=((Number)field(sessions,"playerMenuToken")).longValue();
            int state=player().inventoryMenu.getStateId();
            Class<?> ref=ClassFor("com.salts_inventory_update.network.DesktopPackets$DesktopSlotReference");
            Class<?> action=ClassFor("com.salts_inventory_update.network.DesktopPackets$DesktopClickAction");
            Object valid=construct(action,construct(ref,0,token,state,9),0,false);
            Object invalid=construct(action,construct(ref,0,token^12345L,state,10),0,false);
            Object sequence=construct(ClassFor("com.salts_inventory_update.network.DesktopPackets$DesktopClickSequencePayload"),((Number)field(sessions,"lastClickSequence")).longValue()+1,List.of(valid,invalid));
            call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"),"clickSequence",player(),sequence);
            return player().inventoryMenu.getCarried().isEmpty() && mtCount(player().getInventory(),Items.CRAFTING_TABLE)==1;
        }), InWorldGameplayHarness::taskDone, () -> check("batch-invalid-source-rejected-before-first-click",(Boolean)task.join()),5);
        add("mt-final-cleanup", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {},3);
    }
    private static void mtSetScreenField(String name,Object value) {
        try {var field=screen().getClass().getDeclaredField(name);field.setAccessible(true);field.set(screen(),value);}
        catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
    }
    private static void mtSync() {
        // Fixture writes happen outside Core's packet handlers; flush the final player revision too.
        Object sessions=call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"),"sessions",player());
        call(sessions,"broadcastAll",player());
        call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"),"syncPlayerMenu",player());
        call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"),"syncCarried",player(),sessions);
    }
    private static void mtConfig(String name,boolean enabled) {
        try {Object config=field(ClassFor("yalter.mousetweaks.Main"),"config");config.getClass().getField(name).setBoolean(config,enabled);}
        catch(ReflectiveOperationException error){throw new IllegalStateException(error);}
    }
    private static int mtCount(Container c,net.minecraft.world.item.Item item) {
        int n=0;for(int i=0;i<c.getContainerSize();i++)if(c.getItem(i).is(item))n+=c.getItem(i).getCount();return n;
    }
    private static void mtSeed(String name,int a,int b,int storage,int cursor) {
        add("mt-seed-"+name, () -> server(() -> {
            var menu=serverMenu();for(int i=0;i<27;i++)menu.getSlot(i).set(ItemStack.EMPTY);
            player().getInventory().clearContent();
            menu.getSlot(0).set(new ItemStack(Items.STONE,a));menu.getSlot(1).set(new ItemStack(Items.STONE,b));
            if(storage>0)player().getInventory().setItem(9,new ItemStack(Items.STONE,storage));
            player().inventoryMenu.setCarried(cursor==0?ItemStack.EMPTY:new ItemStack(Items.STONE,cursor));
            menu.setCarried(player().inventoryMenu.getCarried());menu.broadcastFullState();mtSync();return null;
        }), () -> taskDone() && carried()==cursor && currentSession().menu().getSlot(0).getItem().getCount()==a
            && currentSession().menu().getSlot(1).getItem().getCount()==b && DesktopContainerClient.canDispatchOptimisticMutationNow(), () -> {},6);
    }
    private static void mtAuthoritative(String name,int a,int b,int storage,int cursor) {
        var actual=server(() -> List.of(serverMenu().getSlot(0).getItem().getCount(),serverMenu().getSlot(1).getItem().getCount(),
            mtCount(player().getInventory(),Items.STONE),player().inventoryMenu.getCarried().getCount()));
        addFirst(name+"-server",()->{},actual::isDone,()->record(name+"-server-conservation",actual.join().equals(List.of(a,b,storage,cursor))?"PASS":"FAIL","actual="+actual.join()+" expected="+List.of(a,b,storage,cursor)),3);
    }
    private static void mtEvent(String event,int slot,int nativeButton) {
        var p=slotPoint(slot);call(screen(),"mouseMoved",p[0],p[1]);
        Object mtButton=enumValue("yalter.mousetweaks.MouseButton",nativeButton==right()?"RIGHT":"LEFT");
        String method=switch(event){case "mouseClicked"->"onMouseClicked";case "mouseReleased"->"onMouseReleased";default->"onMouseDrag";};
        if(!(Boolean)call(ClassFor("yalter.mousetweaks.Main"),method,screen(),p[0],p[1],mtButton))mouse(event,p[0],p[1],nativeButton,1,0);
    }
    private static void mtRegisterWindow() {
        Class<?> definition=ClassFor("com.salts_inventory_update.api.client.desktop.DesktopWindowDefinition");
        Object instance=Proxy.newProxyInstance(definition.getClassLoader(),new Class<?>[]{definition},(proxy,method,args)->{
            if(method.getName().equals("slotAt")) {
                Object context=args[0];double x=(Double)args[1],y=(Double)args[2];
                for(int i=0;i<27;i++) {
                    Object hit=call(context,"menuSlotHit",i,((Number)call(context,"contentX")).intValue()+12+i%9*18,
                        ((Number)call(context,"contentY")).intValue()+14+i/9*18,x,y);
                    if(hit!=null)return hit;
                }return null;
            }
            if(method.getName().equals("render")) {
                Object c=args[0];for(int i=0;i<27;i++)call(c,"slot",i,((Number)call(c,"contentX")).intValue()+12+i%9*18,((Number)call(c,"contentY")).intValue()+14+i/9*18);
                return null;
            }
            if(method.getName().equals("defaultSize") || method.getName().equals("minSize"))return call(ClassFor("com.salts_inventory_update.api.client.desktop.DesktopWindowSize"),"of",200,115);
            if(method.getName().equals("title"))return net.minecraft.network.chat.Component.literal("API Mouse Tweaks QA");
            if(method.isDefault())return InvocationHandler.invokeDefault(proxy,method,args);
            if(method.getName().equals("toString"))return "MouseTweaksPublicApiFixture";
            throw new IllegalStateException(method.toString());
        });
        Object menuType=field(ClassFor("net.minecraft.world.inventory.MenuType"),"GENERIC_9x3");
        call(ClassFor("com.salts_inventory_update.api.client.desktop.DesktopClientApi"),"replaceWindow",menuType,instance);
        Class<?> access=ClassFor("com.salts_inventory_update.api.desktop.DesktopMenuBindings$SlotAccess");
        Object bindings=Proxy.newProxyInstance(access.getClassLoader(),new Class<?>[]{access},(proxy,method,args)->{
            if(method.getName().equals("size"))return ((AbstractContainerMenu)args[0]).slots.size();
            if(method.getName().equals("isVirtualSlot"))return ((AbstractContainerMenu)args[0]).getSlot(2)==args[1];
            if(method.isDefault())return InvocationHandler.invokeDefault(proxy,method,args);
            if(method.getName().equals("toString"))return "MouseTweaksVirtualFixture";
            throw new IllegalStateException(method.toString());
        });
        call(ClassFor("com.salts_inventory_update.api.desktop.DesktopMenuBindings"),"register",menuType,bindings,false);
    }

    private static void addWindowControlsRegression() {
        add("window-controls-configure", () -> {
            closeWindows();
            SaltsInventoryConfig.update(config -> {
                config.persistentWindows = false;
                config.hasSeenInstructionsWindow = true;
                config.toggleMovementControl = false;
            });
        }, () -> true, () -> {}, 2);
        for (String kind : List.of("character", "crafting_table", "furnace")) {
            for (int attempt = 0; attempt < 2; attempt++) {
                String label = kind + (attempt == 0 ? "-first" : "-reopened");
                if (kind.equals("character")) {
                    add(label + "-open", () -> { closeWindows(); InventoryDesktopScreen.openOrToggleCharacter(mc); },
                        () -> windowKind("CHARACTER") != null, () -> activeWindow = windowKind("CHARACTER"), 4);
                } else {
                    String fixture = "recipe-" + kind;
                    addContainer(fixture, "minecraft:" + kind, 0);
                    // Retain only native opening, without crafting/smelting probes or auto-close.
                    if (!STEPS.removeLast().name().equals("close-" + fixture))
                        throw new IllegalStateException("Expected container fixture close step");
                }
                add(label + "-recipe-click", () -> {
                    if (!kind.equals("character")) activeWindow = windowSession(currentSession().sessionId());
                    check(label + "-book-initially-not-displayed", call(screen(), "visibleRecipeBook", activeWindow) == null);
                    Object rect = call(screen(), "recipeBookButtonRect", activeWindow);
                    clickAt(((Number) call(rect, "x")).doubleValue() + 6, ((Number) call(rect, "y")).doubleValue() + 6);
                }, () -> true, () -> {
                    check(label + "-first-click-opens-book", call(screen(), "visibleRecipeBook", activeWindow) != null);
                    Object rect = call(screen(), "recipeBookButtonRect", activeWindow);
                    double x = ((Number) call(rect, "x")).doubleValue() + 6;
                    double y = ((Number) call(rect, "y")).doubleValue() + 6;
                    clickAt(x, y);
                    check(label + "-second-click-closes-book", call(screen(), "visibleRecipeBook", activeWindow) == null);
                    clickAt(x, y);
                    check(label + "-third-click-opens-book", call(screen(), "visibleRecipeBook", activeWindow) != null);
                    if (label.endsWith("reopened")) capture(label + "-recipe-book");
                }, 3);
                // Close while the native player's recipe-book preference is still open.
                add(label + "-close-open-book", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 3);
            }
        }
        add("movement-controls-native-menu", () -> {
            String pkg = VersionInfo.MINECRAFT_VERSION.equals("1.20.1") ? "controls" : "options.controls";
            setNativeScreen(construct(ClassFor("net.minecraft.client.gui.screens." + pkg + ".ControlsScreen"), null, mc.options));
        }, () -> nativeScreen() != null, () -> {
            Object mode = findWidget(nativeScreen(), "Window Movement: Hold");
            check("controls-hold-default", mode != null);
            capture("minecraft-controls-hold");
            pressUiButton(mode);
            check("controls-saves-toggle", SaltsInventoryConfig.get().toggleMovementControl);
            SaltsInventoryConfig.reload();
            check("controls-toggle-survives-reload", SaltsInventoryConfig.get().toggleMovementControl);
        }, 4);
        add("movement-controls-mod-settings", () -> setNativeScreen(
            com.salts_inventory_update.client.WindowedInventoryClient.createConfigScreen(null)), () -> true, () -> {
            Object mode = configControl("movement_control_mode");
            check("config-reflects-controls-toggle", call(call(mode, "getMessage"), "getString").equals("Toggle"));
            capture("mod-settings-toggle");
            pressUiButton(mode);
            check("config-saves-hold", !SaltsInventoryConfig.get().toggleMovementControl);
            pressUiButton(configControl("movement_control_key"));
            check("config-opens-native-keybinds", nativeScreen().getClass().getSimpleName().equals("KeyBindsScreen"));
        }, 4);
        add("movement-controls-menu-sync", () -> {
            String pkg = VersionInfo.MINECRAFT_VERSION.equals("1.20.1") ? "controls" : "options.controls";
            setNativeScreen(construct(ClassFor("net.minecraft.client.gui.screens." + pkg + ".ControlsScreen"), null, mc.options));
        }, () -> true, () -> {
            check("controls-reflects-config-hold", findWidget(nativeScreen(), "Window Movement: Hold") != null);
            check("controls-removes-extra-key-button", findWidget(nativeScreen(), "Window Movement Key") == null);
            pressUiButton(findWidget(nativeScreen(), net.minecraft.network.chat.Component.translatable("controls.keybinds").getString()));
            check("controls-opens-native-keybinds", nativeScreen().getClass().getSimpleName().equals("KeyBindsScreen"));
        }, 3);
        add("movement-toggle-workspace", () -> {
            setNativeScreen(null);
            SaltsInventoryConfig.update(config -> config.toggleMovementControl = true);
            // A registered but inactive companion must leave regular window controls available.
            com.salts_inventory_update.api.client.desktop.DesktopClientApi.setWorkspaceHost(
                new com.salts_inventory_update.api.client.desktop.DesktopWorkspaceHost() {
                    public boolean enabled() { return false; }
                    public void opened(com.salts_inventory_update.api.client.desktop.DesktopWorkspace workspace) { }
                });
            InventoryDesktopScreen.openOrToggleCharacter(mc);
        }, () -> nativeScreen() instanceof InventoryDesktopScreen, () -> {
            check("movement-binding-default-alt", call(com.salts_inventory_update.client.WindowedInventoryClient.mouseFocusKey(), "isDefault").equals(true));
            dispatchMovementKey("KEY_LALT", "PRESS");
            dispatchMovementKey("KEY_LALT", "RELEASE");
        }, 3);
        add("movement-toggle-latches", () -> {}, () -> true, () -> {
            check("short-alt-tap-latches", screen().isCameraControlActive());
            dispatchMovementKey("KEY_LALT", "REPEAT");
        }, 3);
        add("movement-repeat-ignored", () -> {}, () -> true, () -> {
            check("repeat-does-not-toggle-off", screen().isCameraControlActive());
            dispatchMovementKey("KEY_LALT", "PRESS");
            dispatchMovementKey("KEY_LALT", "RELEASE");
        }, 3);
        add("movement-second-press", () -> {}, () -> true, () -> {
            check("second-tap-restores-cursor", !screen().isCameraControlActive());
            setMovementBinding("KEY_P");
            dispatchMovementKey("KEY_LALT", "PRESS");
            dispatchMovementKey("KEY_LALT", "RELEASE");
        }, 3);
        add("movement-old-key-ignored", () -> {}, () -> true, () -> {
            check("alt-ignored-after-rebind", !screen().isCameraControlActive());
            dispatchMovementKey("KEY_P", "PRESS");
            dispatchMovementKey("KEY_P", "RELEASE");
        }, 3);
        add("movement-rebound-key", () -> {}, () -> true, () -> {
            check("rebound-key-latches", screen().isCameraControlActive());
            capture("rebound-movement-control-active");
            closeWindows();
        }, 3);
        add("movement-close-resets", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> nativeScreen() instanceof InventoryDesktopScreen,
            () -> check("closed-workspace-does-not-retain-toggle", !screen().isCameraControlActive()), 4);
        add("movement-mouse-binding", () -> {
            Object binding = com.salts_inventory_update.client.WindowedInventoryClient.mouseFocusKey();
            call(binding, "setKey", call(enumValue("com.mojang.blaze3d.platform.InputConstants$Type", "MOUSE"), "getOrCreate", right()));
            call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
            dispatchMovementMouse("PRESS"); dispatchMovementMouse("RELEASE");
        }, () -> true, () -> check("mouse-binding-latches", screen().isCameraControlActive()), 4);
        add("movement-menu-clears-toggle", () -> setNativeScreen(
                com.salts_inventory_update.client.WindowedInventoryClient.createConfigScreen(null)),
            () -> true, () -> {}, 3);
        add("movement-menu-return", () -> {
            setNativeScreen(screen());
        }, () -> nativeScreen() instanceof InventoryDesktopScreen,
            () -> check("menu-return-resets-toggle", !screen().isCameraControlActive()), 4);
        add("movement-controls-cleanup", () -> {
            closeWindows();
            com.salts_inventory_update.api.client.desktop.DesktopClientApi.setWorkspaceHost(null);
            Object binding = com.salts_inventory_update.client.WindowedInventoryClient.mouseFocusKey();
            call(binding, "setKey", call(binding, "getDefaultKey"));
            call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
            SaltsInventoryConfig.update(config -> config.toggleMovementControl = false);
        }, () -> true, () -> {}, 2);
    }

    private static void addKeybindsRegression() {
        add("keybinds-configure", () -> {
            closeWindows();
            SaltsInventoryConfig.update(config -> {
                config.persistentWindows = false;
                config.toggleMovementControl = false;
                config.eHoldCloseAllSeconds = 0.5D;
                config.hasSeenInstructionsWindow = true;
            });
            String pkg = VersionInfo.MINECRAFT_VERSION.equals("1.20.1") ? "controls" : "options.controls";
            setNativeScreen(construct(ClassFor("net.minecraft.client.gui.screens." + pkg + ".ControlsScreen"), null, mc.options));
        }, () -> nativeScreen() != null, () -> {
            check("controls-keeps-mode-selector", findWidget(nativeScreen(), "Window Movement: Hold") != null);
            check("controls-no-extra-key-button", findWidget(nativeScreen(), "Window Movement Key") == null);
            capture("controls-mode-selector-only");
            pressUiButton(findWidget(nativeScreen(), "Window Movement: Hold"));
            check("controls-selector-still-saves-mode", SaltsInventoryConfig.get().toggleMovementControl);
            pressUiButton(findWidget(nativeScreen(), net.minecraft.network.chat.Component.translatable("controls.keybinds").getString()));
        }, 4);
        add("native-keybinds-section", () -> {}, () -> nativeScreen().getClass().getSimpleName().equals("KeyBindsScreen"), () -> {
            Object category = call(com.salts_inventory_update.client.WindowedInventoryClient.mouseFocusKey(), "getCategory");
            for (Object binding : List.of(
                com.salts_inventory_update.client.WindowedInventoryClient.characterWindowKey(),
                com.salts_inventory_update.client.WindowedInventoryClient.jeiWindowKey(),
                com.salts_inventory_update.client.WindowedInventoryClient.mouseFocusKey())) {
                check("mod-binding-category-" + call(binding, "getName"), category.equals(call(binding, "getCategory")));
                check("native-binding-registered-" + call(binding, "getName"),
                    Arrays.asList((Object[]) field(mc.options, "keyMappings")).contains(binding));
            }
            check("vanilla-inventory-keeps-its-own-category", !category.equals(call(mc.options.keyInventory, "getCategory")));
            Object list = field(nativeScreen(), "keyBindsList");
            Object section = null;
            for (Object entry : (List<?>) call(list, "children")) {
                if (!entry.getClass().getSimpleName().equals("CategoryEntry")) continue;
                Object label;
                try { label = field(entry, "name"); }
                catch (IllegalArgumentException modern) { label = call(field(entry, "categoryName"), "getMessage"); }
                if (call(label, "getString").equals("Salt's Inventory Update")) { section = entry; break; }
            }
            check("native-keybinds-salt-section-present", section != null);
            call(list, "setScrollAmount", 100000D);
        }, 4);
        add("native-keybinds-section-capture", () -> {}, () -> true,
            () -> capture("salts-inventory-keybinds-section"), 4);
        add("rebind-vanilla-inventory-keyboard", () -> {
            setNativeScreen(null);
            int key = ((Number) field(ClassFor("com.mojang.blaze3d.platform.InputConstants"), "KEY_I")).intValue();
            String type = VersionInfo.MINECRAFT_VERSION.equals("26.3") ? "KEYBOARD" : "KEYSYM";
            call(mc.options.keyInventory, "setKey", call(enumValue("com.mojang.blaze3d.platform.InputConstants$Type", type), "getOrCreate", key));
            call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
            InventoryDesktopScreen.openOrToggleCharacter(mc);
        }, () -> nativeScreen() instanceof InventoryDesktopScreen, () -> {
            check("inventory-binding-reads-rebound-key", com.salts_inventory_update.client.WindowedInventoryClient.inventoryKeyName().equals("I"));
            checkInventoryHoldHelpBinding();
            dispatchMovementKey("KEY_E", "PRESS");
        }, 3);
        add("old-inventory-key-no-longer-closes", () -> {}, () -> true, () -> {
            check("old-e-does-not-close", nativeScreen() instanceof InventoryDesktopScreen && screen().hasWindows());
            dispatchMovementKey("KEY_E", "RELEASE");
            dispatchMovementKey("KEY_I", "PRESS");
        }, 5);
        add("rebound-inventory-key-hold", () -> {}, () -> nativeScreen() == null, () -> {
            check("rebound-i-hold-closes-all", !screen().hasWindows());
            dispatchMovementKey("KEY_I", "RELEASE");
        }, 2);
        add("rebound-key-release-stays-closed", () -> {}, () -> true,
            () -> check("rebound-i-release-does-not-reopen", nativeScreen() == null), 2);
        add("rebind-vanilla-inventory-mouse", () -> {
            call(mc.options.keyInventory, "setKey", call(enumValue("com.mojang.blaze3d.platform.InputConstants$Type", "MOUSE"), "getOrCreate", right()));
            call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
            InventoryDesktopScreen.openOrToggleCharacter(mc);
        }, () -> nativeScreen() instanceof InventoryDesktopScreen, () -> {
            checkInventoryHoldHelpBinding();
            dispatchMovementMouse("PRESS");
        }, 3);
        add("rebound-inventory-mouse-hold", () -> {}, () -> nativeScreen() == null, () -> {
            check("rebound-mouse-hold-closes-all", !screen().hasWindows());
            dispatchMovementMouse("RELEASE");
        }, 2);
        add("rebound-mouse-release-stays-closed", () -> {}, () -> true,
            () -> check("rebound-mouse-release-does-not-reopen", nativeScreen() == null), 2);
        add("rebound-inventory-mouse-tap", () -> {
            dispatchMovementMouse("PRESS"); dispatchMovementMouse("RELEASE");
        }, () -> nativeScreen() instanceof InventoryDesktopScreen,
            () -> check("rebound-mouse-tap-opens-inventory", windowKind("INVENTORY") != null), 3);
        add("keybinds-cleanup", () -> {
            closeWindows();
            call(mc.options.keyInventory, "setKey", call(mc.options.keyInventory, "getDefaultKey"));
            call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
            SaltsInventoryConfig.update(config -> config.toggleMovementControl = false);
        }, () -> true, () -> {}, 2);
    }

    private static void checkInventoryHoldHelpBinding() {
        var window = windowKind("INSTRUCTIONS");
        int width = window == null ? number(InventoryDesktopScreen.class, "INSTRUCTIONS_WINDOW_WIDTH") : number(window, "width");
        Object layout = call(screen(), "instructionsLayout", width);
        check("help-reuses-layout", layout == call(screen(), "instructionsLayout", width));
        var bodies = (List<?>) call(layout, "bodies");
        var labels = new ArrayList<String>();
        boolean bounded = true;
        for (var body : bodies) {
            int bottom = 0;
            for (var row : (List<?>) call(body, "rows")) {
                bounded &= number(row, "y") >= bottom;
                bottom = number(row, "y") + number(row, "height");
                if (body == bodies.get(1)) {
                    for (var binding : (List<?>) call(row, "bindings")) labels.add((String) call(binding, "label"));
                }
            }
            bounded &= bottom == number(body, "height");
        }
        check("help-scroll-matches-measured-rows", bounded);
        if (SCENARIO.startsWith("browser-")) {
            check("help-includes-installed-browser", labels.size() == 6
                && labels.get(2).equals(com.salts_inventory_update.client.WindowedInventoryClient.jeiWindowKey().getTranslatedKeyMessage().getString()));
        } else if (SCENARIO.equals("core")) {
            check("help-omits-absent-browser", labels.size() == 5);
        }
        String inventory = com.salts_inventory_update.client.WindowedInventoryClient.inventoryKeyName();
        check("help-reflects-inventory-binding", labels.contains(inventory) && labels.contains("Hold " + inventory));
        check("help-reflects-other-controls", labels.contains(com.salts_inventory_update.client.WindowedInventoryClient.mouseFocusKeyName())
            && labels.contains(com.salts_inventory_update.client.WindowedInventoryClient.characterWindowKey().getTranslatedKeyMessage().getString()));
    }

    private static Object configControl(String id) {
        for (Object row : (List<?>) field(nativeScreen(), "rows"))
            if (field(row, "id").equals(id)) return field(row, "control");
        throw new IllegalArgumentException("Missing config control: " + id);
    }

    private static void pressUiButton(Object button) {
        try { call(button, "onPress"); }
        catch (IllegalArgumentException modern) {
            int space = ((Number) field(ClassFor("com.mojang.blaze3d.platform.InputConstants"), "KEY_SPACE")).intValue();
            call(button, "onPress", construct(ClassFor("net.minecraft.client.input.KeyEvent"), space, 0, 0));
        }
    }

    private static Object findWidget(Object root, String text) {
        try { if (call(call(root, "getMessage"), "getString").equals(text)) return root; }
        catch (IllegalArgumentException noMessage) { }
        try {
            for (Object child : (List<?>) call(root, "children")) {
                Object found = findWidget(child, text);
                if (found != null) return found;
            }
        } catch (IllegalArgumentException noChildren) { }
        return null;
    }

    private static void setMovementBinding(String name) {
        int code = ((Number) field(ClassFor("com.mojang.blaze3d.platform.InputConstants"), name)).intValue();
        String type = VersionInfo.MINECRAFT_VERSION.equals("26.3") ? "KEYBOARD" : "KEYSYM";
        call(com.salts_inventory_update.client.WindowedInventoryClient.mouseFocusKey(), "setKey",
            call(enumValue("com.mojang.blaze3d.platform.InputConstants$Type", type), "getOrCreate", code));
        call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
    }

    private static long nativeWindowHandle() {
        Object window = call(mc, "getWindow");
        try { return ((Number) call(window, "handle")).longValue(); }
        catch (IllegalArgumentException legacy) { return ((Number) call(window, "getWindow")).longValue(); }
    }

    private static int nativeInputAction(String name) {
        try { return ((Number) field(ClassFor("com.mojang.blaze3d.platform.InputConstants"), name)).intValue(); }
        catch (IllegalArgumentException legacy) { return name.equals("PRESS") ? 1 : name.equals("REPEAT") ? 2 : 0; }
    }

    private static List<Object> nativeSavedWindows;
    private static List<List<Integer>> nativeSavedGeometry;
    private static long nativePlayerSyncStarted, nativePlayerSyncSequence;
    private static boolean nativeWorkspaceRetained() {
        var windows=(List<?>)field(screen(),"windows");
        return windows.size()==nativeSavedWindows.size()&&windows.containsAll(nativeSavedWindows);
    }
    private static void addNativeViewRegression() {
        Class<?> view=ClassFor("com.salts_inventory_update.client.NativeContainerView");
        Class<?> tab=ClassFor("com.salts_inventory_update.client.DesktopTopTab");
        Class<?> hold=ClassFor("com.salts_inventory_update.client.InventoryKeyHoldController");
        add("native-view-configure",()->SaltsInventoryConfig.update(c->{
            c.hasSeenInstructionsWindow=true;c.persistentWindows=true;c.eHoldCloseAllSeconds=4.0;c.showTopDropdown=true;
        }),()->true,()->{},2);
        addContainer("chest","minecraft:chest",0);
        add("native-view-workspace",()->{
            InventoryDesktopScreen.openOrToggleInventory(mc);
            InventoryDesktopScreen.openOrToggleCharacter(mc);
        },()->windowKind("INVENTORY")!=null&&windowKind("CHARACTER")!=null,()->{
            nativeSavedWindows=new ArrayList<>((List<?>)field(screen(),"windows"));
            nativeSavedGeometry=nativeSavedWindows.stream().map(w->List.of(number(w,"x"),number(w,"y"),number(w,"width"),number(w,"height"))).toList();
            check("native-view-workspace-has-other-windows",nativeSavedWindows.size()>=3);
            capture("native-view-desktop-before");
        },6);
        add("native-view-dropdown-hidden",()->{
            SaltsInventoryConfig.update(c->c.showTopDropdown=false);
            SaltsInventoryConfig.reload();
        },()->true,()->{
            check("native-view-dropdown-setting-persists",!SaltsInventoryConfig.get().showTopDropdown);
            check("native-view-hidden-tab-unavailable",!(Boolean)call(tab,"available",mc));
            check("native-view-hidden-tab-does-not-capture-top-edge",!(Boolean)call(tab,"covers",mc,
                ((Number)call(mc.getWindow(),"getGuiScaledWidth")).doubleValue()/2,0D));
        },2);
        add("native-view-hidden-tab-hold-exception",()->dispatchMovementKey("KEY_E","PRESS"),()->true,()->{
            check("native-view-hidden-tab-shows-while-inventory-held",(Boolean)call(tab,"available",mc));
            call(hold,"reset");
            dispatchMovementKey("KEY_E","RELEASE");
        },2);
        add("native-view-maximize-affordance",()->setNativeViewShift(true),
            ()->true,()->{
                Object close=enumValue("com.salts_inventory_update.client.WindowControl","CLOSE");
                Object window=windowSession(activeSession.sessionId());
                check("native-view-shift-held",(Boolean)call(screen(),"isShiftHeld"));
                check("native-view-maximize-sprite-selected",((Number)call(screen(),"controlTextureColumn",window,close)).intValue()==12);
                check("native-view-maximize-tooltip",((net.minecraft.network.chat.Component)call(screen(),"managementControlLabel",window,close)).getString().equals("Maximize"));
                capture("native-view-maximize-button");
            },2);
        add("native-view-maximize",()->{
            setNativeViewShift(true);
            try {clickControl("CLOSE");}
            finally {setNativeViewShift(false);}
        },
            ()->(Boolean)call(view,"isActive",mc),()->{
                check("native-view-original-chest-screen",nativeScreen().getClass().getSimpleName().equals("ContainerScreen"));
                check("native-view-exact-live-menu",call(nativeScreen(),"getMenu")==currentSession().menu());
                check("native-view-player-inventory-visible",currentSession().menu().slots.size()>=63);
                check("native-view-saved-workspace-not-disposed",nativeWorkspaceRetained());
                capture("native-view-original-container");
            },6);
        add("native-view-pickup",()->nativeViewClick(0,"PICKUP"),
            ()->carried()==32&&currentSession().menu().getSlot(0).getItem().isEmpty(),()->
                check("native-view-authenticated-pickup",carried()==32),4);
        add("native-view-return-stack",()->nativeViewClick(0,"PICKUP"),
            ()->carried()==0&&currentSession().menu().getSlot(0).getItem().getCount()==32,()->{},4);
        add("native-view-inventory-press",()->{
            dispatchMovementKey("KEY_E","PRESS");
            try {var f=hold.getDeclaredField("holdStartedMs");f.setAccessible(true);f.setLong(null,System.currentTimeMillis()-1500);}
            catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
        },
            ()->(Boolean)call(hold,"isHolding"),()->{
                check("native-view-hold-does-not-restore-early",(Boolean)call(view,"isActive",mc));
                float progress=((Number)call(hold,"holdProgress")).floatValue();
                check("native-view-hold-progress-visible",progress>0&&progress<1);
                capture("native-view-hold-close-all-tab");
            },2);
        add("native-view-inventory-tap-return",()->dispatchMovementKey("KEY_E","RELEASE"),
            ()->nativeScreen()==screen(),()->{
                check("native-view-original-window-identities",nativeWorkspaceRetained());
                check("native-view-exact-window-geometry",nativeSavedGeometry.equals(nativeSavedWindows.stream().map(w->List.of(number(w,"x"),number(w,"y"),number(w,"width"),number(w,"height"))).toList()));
                check("native-view-cursor-retained",carried()==0);
                capture("native-view-restored-desktop");
            },3);
        add("native-view-maximize-again",()->call(screen(),"maximize",windowSession(activeSession.sessionId())),
            ()->(Boolean)call(view,"isActive",mc),()->{},3);
        add("native-view-return-tab-reveal",()->pointAtTopDropdown(1),
            ()->(Boolean)call(view,"isActive",mc)&&topDropdownRevealed(tab),()->{
            check("native-view-return-tab-available-when-disabled",(Boolean)call(tab,"available",mc));
            check("native-view-return-tab-hit",(Boolean)call(tab,"covers",mc,mc.getWindow().getGuiScaledWidth()/2D,16D));
            capture("native-view-return-tab");
        },3);
        add("native-view-return-tab",()->pointAtTopDropdown(1),()->topDropdownRevealed(tab),()->{
            pointAtTopDropdown(16);
            spatialMouseButton(left(),"PRESS");
            check("native-view-return-tab-press-consumed",((Set<?>)field(tab,"capturedButtons")).contains(left()));
            spatialMouseButton(left(),"RELEASE");
            check("native-view-return-tab-release-consumed",nativeScreen()==screen());
            check("native-view-tab-restores-workspace",nativeWorkspaceRetained());
        },3);
        add("native-view-shift-transfer",()->{
            call(screen(),"maximize",windowSession(activeSession.sessionId()));
            nativeViewClick(0,"QUICK_MOVE");
        },()->currentSession().menu().getSlot(0).getItem().isEmpty()&&!DesktopContainerClient.hasPendingSlotMutations(),()->{
            check("native-view-quick-move-reaches-player",mc.player.getInventory().countItem(Items.DIRT)==32);
            call(view,"restore",mc);
        },4);
        add("native-view-live-cursor-seed",()->{
            int playerSlot=-1;for(int i=0;i<currentSession().menu().slots.size();i++)
                if(currentSession().menu().getSlot(i).getItem().is(Items.DIRT)){playerSlot=i;break;}
            check("native-view-player-slot-found",playerSlot>=0);
            call(screen(),"maximize",windowSession(activeSession.sessionId()));
            nativeViewClick(playerSlot,"PICKUP");
        },()->carried()==32,()->{call(view,"restore",mc);check("native-view-return-preserves-held-stack",carried()==32);},3);
        add("native-view-live-cursor-place",()->{
            call(screen(),"maximize",windowSession(activeSession.sessionId()));
            nativeViewClick(0,"PICKUP");
        },()->carried()==0,()->{},4);
        add("native-view-held-inventory-close-all",()->{
            dispatchMovementKey("KEY_E","PRESS");
            try {var f=hold.getDeclaredField("holdStartedMs");f.setAccessible(true);f.setLong(null,System.currentTimeMillis()-5000);}
            catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
            call(hold,"tick",mc);
            dispatchMovementKey("KEY_E","RELEASE");
        },()->sessions().isEmpty()&&nativeScreen()==null,()->{
            check("native-view-hold-closed-preserved-windows",((List<?>)field(screen(),"windows")).isEmpty());
            check("native-view-no-return-on-hold-release",!(Boolean)call(view,"isActive",mc));
            check("native-view-no-leftover-held-key",!(Boolean)call(hold,"isHolding"));
            check("native-view-tab-restarts-tucked",((Number)call(field(tab,"STATE"),"y")).intValue()==-29);
        },4);
        addContainer("native-crafting","minecraft:crafting_table",3);
        add("native-view-crafting-input-seed",()->server(()->{
            serverMenu().getSlot(1).set(new ItemStack(Items.OAK_PLANKS,8));
            serverMenu().broadcastChanges();
            return null;
        }),()->taskDone()&&currentSession().menu().getSlot(1).getItem().getCount()==8,()->{},3);
        add("native-view-crafting-original",()->call(screen(),"maximize",windowSession(activeSession.sessionId())),
            ()->(Boolean)call(view,"isActive",mc),()->{
                check("native-view-original-crafting-screen",nativeScreen().getClass().getSimpleName().equals("CraftingScreen"));
                capture("native-view-original-crafting");
            },3);
        add("native-view-escape-keeps-crafting",()->{
            int escape=((Number)field(ClassFor("com.mojang.blaze3d.platform.InputConstants"),"KEY_ESCAPE")).intValue();
            if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1") || VersionInfo.MINECRAFT_VERSION.equals("1.21.1"))
                call(nativeScreen(),"keyPressed",escape,0,0);
            else call(nativeScreen(),"keyPressed",construct(ClassFor("net.minecraft.client.input.KeyEvent"),escape,0,0));
        },
            ()->nativeScreen()==screen(),()->{
                check("native-view-crafting-input-not-cleared",currentSession().menu().getSlot(1).getItem().getCount()==8);
                server(()->{check("native-view-server-crafting-input-not-cleared",serverMenu().getSlot(1).getItem().getCount()==8);return null;});
            },5);
        add("native-view-rebound-inventory",()->{
            call(screen(),"maximize",windowSession(activeSession.sessionId()));
            call(mc.options.keyInventory,"setKey",call(ClassFor("com.mojang.blaze3d.platform.InputConstants"),"getKey","key.keyboard.i"));
            call(ClassFor("net.minecraft.client.KeyMapping"),"resetMapping");
            dispatchMovementKey("KEY_E","PRESS");dispatchMovementKey("KEY_E","RELEASE");
            check("native-view-old-inventory-binding-does-not-return",(Boolean)call(view,"isActive",mc));
            dispatchMovementKey("KEY_I","PRESS");dispatchMovementKey("KEY_I","RELEASE");
            call(mc.options.keyInventory,"setKey",call(mc.options.keyInventory,"getDefaultKey"));
            call(ClassFor("net.minecraft.client.KeyMapping"),"resetMapping");
        },()->nativeScreen()==screen(),()->check("native-view-rebound-key-returns",!(Boolean)call(view,"isActive",mc)),3);
        add("native-view-player-inventory",()->{
            if(windowKind("INVENTORY")==null)InventoryDesktopScreen.openOrToggleInventory(mc);
            call(screen(),"maximize",windowKind("INVENTORY"));
        },()->(Boolean)call(view,"isActive",mc),()->{
            check("native-view-original-player-screen",nativeScreen().getClass().getSimpleName().equals("InventoryScreen"));
            check("native-view-player-menu-identity",call(nativeScreen(),"getMenu")==mc.player.inventoryMenu);
        },3);
        add("native-view-player-inventory-heartbeat",()->{
            nativePlayerSyncStarted=System.currentTimeMillis();
            nativePlayerSyncSequence=((Number)field(DesktopContainerClient.class,"modeSequence")).longValue();
            try {
                boolean legacy=VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
                var counter=DesktopContainerClient.class.getDeclaredField(legacy?"modeRefreshTicks":"modeResendTicks");counter.setAccessible(true);
                counter.setInt(null,((Number)field(DesktopContainerClient.class,legacy?"MODE_REFRESH_INTERVAL_TICKS":"MODE_RESEND_INTERVAL_TICKS")).intValue()-1);
            } catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}
            DesktopContainerClient.tick(mc);
        },()->(Boolean)call(view,"isActive",mc)&&System.currentTimeMillis()-nativePlayerSyncStarted>=6000L
                &&((Number)field(DesktopContainerClient.class,"modeSequence")).longValue()>=nativePlayerSyncSequence+2,()->{
            check("native-view-player-inventory-survives-periodic-packets",(Boolean)call(view,"isActive",mc));
            check("native-view-player-inventory-still-live",call(nativeScreen(),"getMenu")==mc.player.inventoryMenu);
            capture("native-view-player-inventory-heartbeat");
            call(view,"restore",mc);
            check("native-view-player-inventory-returns-after-heartbeat",nativeScreen()==screen());
        },3);
        if("true".equalsIgnoreCase(System.getenv("SIU_QA_NATIVE_VIEW_PLAYER_ONLY"))) {
            add("native-view-player-inventory-cleanup",()->call(tab,"closeAll",mc),
                ()->sessions().isEmpty()&&nativeScreen()==null,()->check("native-view-player-inventory-clean-close",carried()==0),3);
        }
        add("native-view-mouse-inventory-binding",()->{
            call(screen(),"maximize",windowSession(activeSession.sessionId()));
            call(mc.options.keyInventory,"setKey",call(ClassFor("com.mojang.blaze3d.platform.InputConstants"),"getKey","key.mouse.right"));
            call(ClassFor("net.minecraft.client.KeyMapping"),"resetMapping");
            try {dispatchMovementMouse("PRESS");dispatchMovementMouse("RELEASE");}
            finally {
                call(mc.options.keyInventory,"setKey",call(mc.options.keyInventory,"getDefaultKey"));
                call(ClassFor("net.minecraft.client.KeyMapping"),"resetMapping");
            }
        },()->nativeScreen()==screen(),()->check("native-view-mouse-binding-returns",!(Boolean)call(view,"isActive",mc)),3);
        add("native-view-native-close-and-final-cleanup",()->{
            call(screen(),"maximize",windowSession(activeSession.sessionId()));
            call(mc.player,"closeContainer");
            check("native-view-native-close-returns",nativeScreen()==screen());
            Object state=field(tab,"STATE");
            int width=((Number)call(mc.getWindow(),"getGuiScaledWidth")).intValue();
            long now=System.currentTimeMillis();
            for(int i=0;i<6;i++)call(state,"update",now+i*40L,width,width/2D,0D,true);
            double rawX=((Number)call(mc.getWindow(),"getScreenWidth")).doubleValue()/2;
            double rawY=16*((Number)call(mc.getWindow(),"getScreenHeight")).doubleValue()/((Number)call(mc.getWindow(),"getGuiScaledHeight")).intValue();
            spatialMove(rawX,rawY,0D,0D);
            SaltsInventoryConfig.update(c->c.showTopDropdown=true);
            check("native-view-desktop-close-all-press",(Boolean)call(tab,"mouseButton",mc,left(),nativeInputAction("PRESS")));
            check("native-view-desktop-close-all-release",(Boolean)call(tab,"mouseButton",mc,left(),nativeInputAction("RELEASE")));
        },()->sessions().isEmpty()&&nativeScreen()==null,()->check("native-view-clean-shutdown",carried()==0),5);
        addContainer("native-anvil","minecraft:anvil",4);
        add("native-view-anvil-input",()->server(()->{
            serverMenu().getSlot(0).set(new ItemStack(Items.IRON_SWORD));
            player().giveExperienceLevels(20);
            serverMenu().broadcastChanges();return null;
        }),()->taskDone()&&currentSession().menu().getSlot(0).getItem().is(Items.IRON_SWORD),()->{},3);
        add("native-view-original-anvil",()->call(screen(),"maximize",windowSession(activeSession.sessionId())),
            ()->(Boolean)call(view,"isActive",mc),()->{
                check("native-view-original-anvil-screen",nativeScreen().getClass().getSimpleName().equals("AnvilScreen"));
                check("native-view-anvil-input-retained",currentSession().menu().getSlot(0).getItem().is(Items.IRON_SWORD));
            },4);
        add("native-view-anvil-rename",()->{
            Object edit=((List<?>)call(nativeScreen(),"children")).stream().filter(child->child instanceof net.minecraft.client.gui.components.EditBox).findFirst().orElseThrow();
            call(edit,"setValue","SIU native view");
        },()->!currentSession().menu().getSlot(2).getItem().isEmpty()
                &&currentSession().menu().getSlot(2).getItem().getHoverName().getString().equals("SIU native view"),()->{
            check("native-view-native-rename-packet-routed",currentSession().menu().getSlot(2).getItem().getHoverName().getString().equals("SIU native view"));
            capture("native-view-original-anvil");
            call(view,"restore",mc);
        },3);
        add("native-view-anvil-final-close",()->call(tab,"closeAll",mc),()->sessions().isEmpty()&&nativeScreen()==null,
            ()->check("native-view-anvil-clean-close",carried()==0),4);
        if("true".equalsIgnoreCase(System.getenv("SIU_QA_NATIVE_VIEW_PLAYER_ONLY"))) {
            var names=Set.of("world-create-and-connect","desktop-handshake","world-fixture","native-view-configure",
                "native-view-player-inventory","native-view-player-inventory-heartbeat","native-view-player-inventory-cleanup");
            STEPS.removeIf(step->!names.contains(step.name()));
        }
    }

    private static void pointAtTopDropdown(double guiY) {
        var window=mc.getWindow();
        double rawX=window.getScreenWidth()/2D;
        double rawY=guiY*window.getScreenHeight()/window.getGuiScaledHeight();
        spatialMove(rawX,rawY,0D,0D);
    }

    private static boolean topDropdownRevealed(Class<?> tab) {
        // A queued cursor move from releaseMouse can arrive after setScreen.
        // Keep hovering within the tucked tab until its actual animation opens.
        pointAtTopDropdown(1);
        return (Boolean)call(tab,"covers",mc,mc.getWindow().getGuiScaledWidth()/2D,31D);
    }

    private static void setNativeViewShift(boolean down) {
        syntheticShift=down; // QA-only InputConstants fixture on GLFW releases.
        if (VersionInfo.MINECRAFT_VERSION.equals("26.3"))
            call(ClassFor("org.lwjgl.sdl.SDLKeyboard"),"SDL_SetModState",(short)(down?1:0));
    }

    private static void nativeViewClick(int slot, String action) {
        boolean modern=VersionInfo.MINECRAFT_VERSION.startsWith("26.");
        call(mc.gameMode,modern?"handleContainerInput":"handleInventoryMouseClick",
            currentSession().menu().containerId,slot,0,
            enumValue("net.minecraft.world.inventory."+(modern?"ContainerInput":"ClickType"),action),mc.player);
    }

    private static void dispatchMovementKey(String name, String action) {
        int key = ((Number) field(ClassFor("com.mojang.blaze3d.platform.InputConstants"), name)).intValue();
        Object keyboard = field(mc, "keyboardHandler");
        try { call(keyboard, "keyPress", nativeWindowHandle(), key, 0, nativeInputAction(action), 0); }
        catch (IllegalArgumentException modern) {
            call(keyboard, "keyPress", nativeWindowHandle(), nativeInputAction(action),
                construct(ClassFor("net.minecraft.client.input.KeyEvent"), key, 0, 0));
        }
    }

    private static void dispatchMovementMouse(String action) {
        try { call(mc.mouseHandler, "onPress", nativeWindowHandle(), right(), nativeInputAction(action), 0); }
        catch (IllegalArgumentException modern) {
            call(mc.mouseHandler, "onButton", nativeWindowHandle(),
                construct(ClassFor("net.minecraft.client.input.MouseButtonInfo"), right(), 0), nativeInputAction(action));
        }
    }

    private static void addChestCloseRegression() {
        add("removed-window-api", () -> {}, () -> true, () -> {
            for (String type : List.of("DesktopWindowContext", "DesktopWindowDefinition", "DesktopWindowState", "DesktopWindowOptions")) {
                Class<?> api = ClassFor("com.salts_inventory_update.api.client.desktop." + type);
                check("removed-api-" + type, Arrays.stream(api.getMethods()).noneMatch(method ->
                    List.of("minimized", "minimizable", "ghosted", "unghosted", "ghostable").contains(method.getName())));
            }
            for (String removed : List.of("enableGhostPins", "minimizableWindows", "ghostWindowOpacity")) {
                check("removed-setting-" + removed, Arrays.stream(SaltsInventoryConfig.ConfigFile.class.getFields())
                    .noneMatch(option -> option.getName().equals(removed)));
            }
        }, 1);
        add("removed-window-settings-screen", () -> setNativeScreen(
                com.salts_inventory_update.client.WindowedInventoryClient.createConfigScreen(null)),
            () -> nativeScreen() instanceof com.salts_inventory_update.client.SaltsInventoryConfigScreen, () -> {
                List<String> ids = ((List<?>) field(nativeScreen(), "rows")).stream()
                    .map(row -> field(row, "id").toString()).toList();
                check("config-keeps-persistent-windows", ids.contains("persistent_windows"));
                check("config-removes-obsolete-controls", Collections.disjoint(ids,
                    List.of("enable_ghost_pins", "minimizable_windows", "ghost_window_opacity")));
                capture("window-settings-without-retired-features");
            }, 5);
        add("removed-window-settings-close", () -> setNativeScreen(null), () -> nativeScreen() == null, () -> {}, 2);
        add("native-opener-balanced-lifecycle", () -> server(InWorldGameplayHarness::nativeOpenerLifecycle),
            InWorldGameplayHarness::taskDone, () -> {
                List<Integer> counts = (List<Integer>) task.join();
                record("native-opener-hide-restore-final-close-balanced", counts.equals(List.of(1, 1, 2, 2, 2, 3, 3, 32))
                    ? "PASS" : "FAIL", counts.toString());
            }, 2);
        for (boolean persistent : List.of(false, true)) {
            for (String gesture : List.of("hold-e", "hold-escape", "tap-escape")) {
                String label = "chest-" + (persistent ? "persistent" : "ordinary") + "-" + gesture;
                add(label + "-configure", () -> {
                    closeWindows();
                    call(ClassFor("com.salts_inventory_update.client.InventoryKeyHoldController"), "reset");
                    SaltsInventoryConfig.update(config -> {
                        config.persistentWindows = persistent;
                        config.eHoldCloseAllSeconds = 0.5D;
                        config.hasSeenInstructionsWindow = true;
                    });
                    server(() -> {
                        command("tp @a " + (origin.getX() + 0.5D) + " " + origin.getY()
                            + " " + (origin.getZ() + 3.5D) + " 180 20");
                        return null;
                    });
                }, InWorldGameplayHarness::taskDone, () -> {}, 5);
                addContainer("chest", "minecraft:chest", 0);
                add(label + "-open-state", () -> server(InWorldGameplayHarness::chestCloseSnapshot),
                    InWorldGameplayHarness::taskDone, () -> {
                        List<Integer> snapshot = (List<Integer>) task.join();
                        record(label + "-native-openers-before", snapshot.get(0) > 0 ? "PASS" : "FAIL", snapshot.toString());
                        record(label + "-native-lid-before", chestLidOpenness() > 0.9F ? "PASS" : "FAIL", "openness=" + chestLidOpenness());
                        capture(label + "-open");
                    }, 20);
                long[] pressedAt = new long[1];
                String key = gesture.equals("hold-e") ? "KEY_E" : "KEY_ESCAPE";
                add(label + "-gesture", () -> {
                    pressedAt[0] = System.currentTimeMillis();
                    dispatchChestCloseKey(key, "PRESS");
                }, () -> System.currentTimeMillis() - pressedAt[0] >= (gesture.startsWith("hold") ? 900L : 80L),
                    () -> {
                        if (gesture.startsWith("hold")) {
                            check(label + "-closed-before-key-release", nativeScreen() == null);
                        }
                        dispatchChestCloseKey(key, "RELEASE");
                    }, 0);
                // Let the native opener recheck, block event and lid animation settle.
                add(label + "-animation-settle", () -> {}, () -> true, () -> {}, 45);
                add(label + "-closed-state", () -> server(InWorldGameplayHarness::chestCloseSnapshot),
                    InWorldGameplayHarness::taskDone, () -> {
                        List<Integer> snapshot = (List<Integer>) task.join();
                        float openness = chestLidOpenness();
                        check(label + "-desktop-dismissed", nativeScreen() == null);
                        record(label + "-native-openers-zero", snapshot.get(0) == 0 ? "PASS" : "FAIL", snapshot.toString());
                        record(label + "-native-lid-closed", openness <= 0.01F ? "PASS" : "FAIL", "openness=" + openness);
                        check(label + "-contents-preserved", snapshot.get(1) == 32);
                        capture(label + "-after-close");
                    }, 2);
                // Only a tap of Escape suspends persistent windows. Both long holds invoke Close All.
                if (persistent && gesture.equals("tap-escape")) {
                    add(label + "-restore", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                        () -> nativeScreen() instanceof InventoryDesktopScreen && !sessions().isEmpty(), () -> {
                            check(label + "-window-restored", windowKind("CONTAINER") != null
                                || sessions().stream().anyMatch(session -> windowSession(session.sessionId()) != null));
                            capture(label + "-restored");
                        }, 20);
                    add(label + "-restored-native-state", () -> server(InWorldGameplayHarness::chestCloseSnapshot),
                        InWorldGameplayHarness::taskDone, () -> {
                            List<Integer> snapshot = (List<Integer>) task.join();
                            record(label + "-restored-native-viewer", snapshot.get(0) == 1 ? "PASS" : "FAIL", snapshot.toString());
                            record(label + "-restored-native-lid", chestLidOpenness() > 0.9F ? "PASS" : "FAIL", "openness=" + chestLidOpenness());
                            check(label + "-restored-contents-preserved", snapshot.get(1) == 32);
                        }, 5);
                } else if (persistent) {
                    add(label + "-reopen", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                        () -> nativeScreen() instanceof InventoryDesktopScreen, () -> {
                            check(label + "-no-restored-session", sessions().isEmpty());
                            check(label + "-no-restored-window", windowKind("CONTAINER") == null);
                            capture(label + "-reopened");
                        }, 20);
                    add(label + "-permanent-native-state", () -> server(InWorldGameplayHarness::chestCloseSnapshot),
                        InWorldGameplayHarness::taskDone, () -> {
                            List<Integer> snapshot = (List<Integer>) task.join();
                            check(label + "-no-restored-viewer", snapshot.get(0) == 0);
                            check(label + "-lid-stays-closed", chestLidOpenness() <= 0.01F);
                            check(label + "-reopened-contents-preserved", snapshot.get(1) == 32);
                        }, 5);
                }
                add(label + "-cleanup", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 15);
            }
        }
    }

    private static List<Integer> nativeOpenerLifecycle() {
        var backing = new net.minecraft.world.SimpleContainer(27);
        backing.setItem(0, new ItemStack(Items.DIRT, 32));
        var opened = new java.util.concurrent.atomic.AtomicInteger();
        var closed = new java.util.concurrent.atomic.AtomicInteger();
        Container container = (Container) Proxy.newProxyInstance(Container.class.getClassLoader(), new Class<?>[]{Container.class},
            (proxy, method, args) -> {
                if (method.getName().equals("startOpen")) { opened.incrementAndGet(); return null; }
                if (method.getName().equals("stopOpen")) { closed.incrementAndGet(); return null; }
                return method.invoke(backing, args);
            });
        Object type = field(ClassFor("net.minecraft.world.inventory.MenuType"), "GENERIC_9x3");
        Object menu = construct(ClassFor("net.minecraft.world.inventory.ChestMenu"), type, 50001, player().getInventory(), container, 3);
        int initiallyOpened = opened.get();
        call(menu, "salts_inventory_update$setOpenerVisible", player(), false);
        call(menu, "salts_inventory_update$setOpenerVisible", player(), false);
        int hiddenClosed = closed.get();
        call(menu, "salts_inventory_update$setOpenerVisible", player(), true);
        call(menu, "salts_inventory_update$setOpenerVisible", player(), true);
        int restoredOpened = opened.get();
        call(menu, "salts_inventory_update$setOpenerVisible", player(), false);
        call(menu, "removed", player());
        int hiddenFinalClosed = closed.get();
        call(menu, "salts_inventory_update$setOpenerVisible", player(), true);
        int disposedOpened = opened.get();
        Object visible = construct(ClassFor("net.minecraft.world.inventory.ChestMenu"), type, 50002, player().getInventory(), container, 3);
        call(visible, "removed", player());
        call(visible, "removed", player());
        return List.of(initiallyOpened, hiddenClosed, restoredOpened, hiddenFinalClosed, disposedOpened,
            opened.get(), closed.get(), backing.getItem(0).getCount());
    }

    private static List<Integer> chestCloseSnapshot() {
        Object chest = serverLevel().getBlockEntity(origin);
        int openers = ((Number) call(field(chest, "openersCounter"), "getOpenerCount")).intValue();
        return List.of(openers, ((Container) chest).getItem(0).getCount());
    }

    private static float chestLidOpenness() {
        Object chest = mc.level.getBlockEntity(origin);
        return ((Number) call(chest, "getOpenNess", 0.0F)).floatValue();
    }

    private static void dispatchChestCloseKey(String name, String actionName) {
        Class<?> input = ClassFor("com.mojang.blaze3d.platform.InputConstants");
        int key = ((Number) field(input, name)).intValue();
        int action;
        try { action = ((Number) field(input, actionName)).intValue(); }
        catch (IllegalArgumentException legacy) { action = actionName.equals("PRESS") ? 1 : 0; }
        Class<?> controller = ClassFor("com.salts_inventory_update.client.InventoryKeyHoldController");
        Method handler = Arrays.stream(controller.getMethods())
            .filter(method -> method.getName().equals("handleInventoryKeyAction")).findFirst().orElseThrow();
        Object event = construct(handler.getParameterTypes()[2], key, 0, 0);
        boolean handled = (Boolean) call(controller, "handleInventoryKeyAction", mc, action, event);
        // Same fallback as KeyboardHandler when the hold controller declines a key.
        if (!handled && nativeScreen() instanceof InventoryDesktopScreen) {
            String method = actionName.equals("PRESS") ? "keyPressed" : "keyReleased";
            try { call(screen(), method, key, 0, 0); }
            catch (IllegalArgumentException modern) { call(screen(), method, event); }
        }
    }

    private static void selectCreativeCategory(String id) {
        var window = windowKind("CREATIVE");
        var target = registryValue("CREATIVE_MODE_TAB", id);
        int page = number(window, "creativeTabPage");
        int destination = (int) call(call(screen(), "creativeTabLayout"), "pageFor", target, page);
        while (page != destination) {
            int direction = Integer.signum(destination - page);
            var rect = call(screen(), "creativeTabPageButtonRect", window, call(screen(), "titleBarLayout", window), direction);
            clickAt(number(rect, "x") + 4, number(rect, "y") + 4);
            page += direction;
            if (number(window, "creativeTabPage") != page) throw new IllegalStateException("Creative page did not change");
        }
        for (var placement : (List<?>) call(screen(), "creativeTabsForPage", window)) {
            if (call(placement, "tab") != target) continue;
            var rect = call(screen(), "creativeTabRect", window, placement);
            clickAt(number(rect, "x") + 10, number(rect, "y") + 10);
            return;
        }
        throw new IllegalStateException("Missing creative tab " + id);
    }

    private static void addCreativeTabCheck(String type) {
        String id = "creative-tab-" + type.toLowerCase(Locale.ROOT);
        add(id, () -> {
            var window = windowKind("CREATIVE");
            var page = (List<?>) call(screen(), "creativeTabsForPage", window);
            check(id + "-layout-stable", page == call(screen(), "creativeTabsForPage", window));
            for (var placement : page) {
                var tab = call(placement, "tab");
                if (!Boolean.TRUE.equals(call(screen(), "isCreative" + type + "Tab", tab))) continue;
                var rect = call(screen(), "creativeTabRect", window, placement);
                double x = number(rect, "x") + number(rect, "width") / 2.0;
                double y = number(rect, "y") + number(rect, "height") / 2.0;
                var hit = call(screen(), "creativeTabAt", window, x, y);
                check(id + "-matches-hit", hit != null && call(hit, "tab") == tab);
                clickAt(x, y);
                return;
            }
            throw new IllegalStateException("Missing creative tab " + type);
        }, () -> Boolean.TRUE.equals(call(screen(), "isCreative" + type + "Tab",
                call(screen(), "selectedCreativeTab", windowKind("CREATIVE")))),
            () -> capture(id), 5);
    }

    private static void addInstructionsChecks() {
        add("instructions-ui", () -> InventoryDesktopScreen.openInstructions(mc), () -> windowKind("INSTRUCTIONS")!=null,
            () -> capture("instructions"), 10);
        add("instructions-controls", () -> {
            Object rect = call(screen(), "instructionsNextButtonRect", windowKind("INSTRUCTIONS"));
            clickAt(number(rect, "x") + 6, number(rect, "y") + 6);
        }, () -> number(windowKind("INSTRUCTIONS"), "instructionsPage") == 1, () -> {
            checkInventoryHoldHelpBinding();
            capture("instructions-controls");
        }, 5);
        add("instructions-scroll", () -> {
            var window = windowKind("INSTRUCTIONS");
            var layout = call(screen(), "instructionsLayout", number(window, "width"));
            var bodies = (List<?>) call(layout, "bodies");
            int longest = 0;
            for (int i = 1; i < bodies.size(); i++) {
                if (number(bodies.get(i), "height") > number(bodies.get(longest), "height")) longest = i;
            }
            for (int i = 0; i < bodies.size() && number(window, "instructionsPage") != longest; i++) {
                boolean forward = number(window, "instructionsPage") < longest;
                var rect = call(screen(), forward ? "instructionsNextButtonRect" : "instructionsPreviousButtonRect", window);
                clickAt(number(rect, "x") + 6, number(rect, "y") + 6);
            }
            check("help-longest-page-selected", number(window, "instructionsPage") == longest);
            for (int i = 0; i <= number(layout, "maximumHeight") / 24; i++) {
                call(screen(), "scrollInstructionsWindow", window, -1.0);
            }
            int bottom = number(window, "instructionsScroll");
            call(screen(), "scrollInstructionsWindow", window, 0.0);
            check("help-horizontal-scroll-keeps-position", bottom == number(window, "instructionsScroll"));
            int top = (int) call(window, "contentY") + number(InventoryDesktopScreen.class, "INSTRUCTIONS_INNER_PADDING") + 22;
            int end = number(call(screen(), "instructionsPreviousButtonRect", window), "y")
                - number(ClassFor("com.salts_inventory_update.client.InstructionsBody"), "SECTION_GAP");
            check("help-reaches-final-line", bottom == Math.max(0, number(layout, "maximumHeight") - Math.max(1, end - top)));
        }, () -> true, () -> capture("instructions-last-line"), 4);
    }

    /** One real connection and one un-reseeded chest across all transfers and world changes. */
    private static final class DesktopLifecycle {
        private static final int CYCLES = 32;
        private static final int ON_CURSOR = -1;
        private static final int LATENCY_MS = 150;
        private final Set<Long> lifetimes = new HashSet<>();
        private final OutboundDelay delay = new OutboundDelay();
        private Object connection, previousPlayer, previousLayout;
        private String initialLanguage, initialApple;
        private int page, startTick, serverTick;
        private long startedNanos, closedNanos;
        private final long[] frameSamples = new long[CYCLES];

        void schedule() {
            if (!SCENARIO.equals("core") || FULL_CORE || WINDOW_CONTROLS_ONLY || !"26.3".equals(VersionInfo.MINECRAFT_VERSION))
                throw new IllegalArgumentException("Desktop lifecycle requires the standalone 26.3 Core profile");
            add("lifecycle-configure", () -> {
                connection = mc.getConnection();
                SaltsInventoryConfig.update(c -> {
                    c.hasSeenInstructionsWindow = true;
                    c.persistentWindows = false;
                    c.expandableInventory = false;
                    c.returnHotbarToInventory = true;
                });
            }, () -> true, () -> {}, 2);
            addContainer("chest", "minecraft:chest", 0);
            addInstructionsChecks();
            add("lifecycle-language-baseline", () -> {
                initialLanguage = mc.getLanguageManager().getSelected();
                initialApple = apple();
                page = number(windowKind("INSTRUCTIONS"), "instructionsPage");
            }, () -> true, () -> {}, 1);
            reload(false);
            resize(3);
            resize(2);
            reload(true);
            closeAndVerify("lifecycle-reload", 0);

            add("lifecycle-begin-repeated-use", () -> {
                startedNanos = System.nanoTime();
                startTick = elapsedTicks;
                serverTick = mc.getSingleplayerServer().getTickCount();
                task = delay.install();
            }, InWorldGameplayHarness::taskDone, () -> {}, 1);
            // Use a stable sequence of distinct visible destinations. Never restore stock
            // between cycles, so every subsequent pickup depends on the previous result.
            var order = new SplittableRandom(424242L);
            int from = 0;
            for (int i = 0; i < CYCLES; i++) {
                int to = (from + 1 + order.nextInt(8)) % 9;
                String name = "lifecycle-transfer-" + i;
                open(name, from);
                pickup(name, from);
                place(name, to);
                closeAndVerify(name, to);
                from = to;
            }
            int lastSlot = from;
            add("lifecycle-drain-latency", () -> task = delay.remove(), InWorldGameplayHarness::taskDone, () -> {
                check("lifecycle-delayed-native-writes", delay.delivered >= 2 * CYCLES);
                check("lifecycle-distinct-openings", lifetimes.size() == CYCLES);
                Arrays.sort(frameSamples);
                record("lifecycle-repeated-use-cost", "INFO", "cycles=" + CYCLES
                    + ",outboundDelayMs=" + LATENCY_MS + ",delayedWrites=" + delay.delivered
                    + ",elapsedMs=" + (System.nanoTime() - startedNanos) / 1_000_000
                    + ",clientTicks=" + (elapsedTicks - startTick)
                    + ",serverTicks=" + (mc.getSingleplayerServer().getTickCount() - serverTick)
                    + ",frameTimeNsSampleMedian=" + frameSamples[CYCLES / 2]
                    + ",frameTimeNsSampleMax=" + frameSamples[CYCLES - 1]);
            }, 1);

            interruptedDrag(lastSlot);
            open("lifecycle-before-travel", lastSlot);
            travel(true);
            travel(false);
            verifyClosed("lifecycle-travel-return", lastSlot);
            open("lifecycle-after-travel", lastSlot);
            deathAndRespawn();
            verifyClosed("lifecycle-respawn-return", lastSlot);
            open("lifecycle-after-respawn", lastSlot);
            pickup("lifecycle-after-respawn", lastSlot);
            place("lifecycle-after-respawn", 9);
            closeAndVerify("lifecycle-after-respawn", 9);
            add("desktop-lifecycle-verified", () -> {}, () -> PENDING_CAPTURES.get() == 0, () -> {
                check("lifecycle-no-pending-mutations", !DesktopContainerClient.hasPendingSlotMutations());
                check("lifecycle-all-openings-replaced", lifetimes.size() == CYCLES + 5);
                check("lifecycle-stable-connection", connection == mc.getConnection() && DesktopContainerClient.canUseServerSessions());
            }, 2);
        }

        private String apple() {
            return net.minecraft.network.chat.Component.translatable("item.minecraft.apple").getString();
        }

        private Object guide() {
            return call(screen(), "instructionsLayout", number(windowKind("INSTRUCTIONS"), "width"));
        }

        private void reload(boolean restore) {
            String name = restore ? "lifecycle-restore-language" : "lifecycle-change-language";
            add(name, () -> {
                previousLayout = guide();
                mc.getLanguageManager().setSelected(restore ? initialLanguage : "de_de".equals(initialLanguage) ? "en_us" : "de_de");
                task = (CompletableFuture<?>) call(mc, "reloadResourcePacks");
            }, () -> taskDone() && overlay() == null, () -> {
                check(name + "-live-translation", initialApple.equals(apple()) == restore);
                check(name + "-page-retained", number(windowKind("INSTRUCTIONS"), "instructionsPage") == page);
                Object current = guide();
                Object previous = call(previousLayout, "metrics"), next = call(current, "metrics");
                check(name + "-layout-refreshed", current != previousLayout
                    && ((Number)call(next, "resourceRevision")).longValue() > ((Number)call(previous, "resourceRevision")).longValue()
                    && call(next, "language") == net.minecraft.locale.Language.getInstance());
                check(name + "-chest-retained", currentSession() == activeSession && stockAt(0));
                checkInventoryHoldHelpBinding();
                capture(name);
            }, 8);
        }

        private void resize(int scale) {
            String name = "lifecycle-resize-" + scale;
            add(name, () -> {
                mc.options.guiScale().set(scale);
                resizeHudGui();
            }, () -> mc.getWindow().getGuiScale() == scale, () -> {
                check(name + "-page-retained", number(windowKind("INSTRUCTIONS"), "instructionsPage") == page);
                checkInventoryHoldHelpBinding();
                capture(name);
            }, 8);
        }

        private boolean stockAt(int slot) {
            ItemStack item = currentSession().menu().getSlot(slot).getItem();
            return item.is(Items.DIRT) && item.getCount() == 32;
        }

        private void open(String name, int slot) {
            add(name + "-open", () -> server(() -> {
                var level = serverLevel();
                Object provider = call(level.getBlockState(origin), "getMenuProvider", level, origin);
                player().openMenu((net.minecraft.world.MenuProvider) provider);
                return null;
            }), () -> taskDone() && sessions().size() == 1 && nativeScreen() == screen(), () -> {
                activeSession = sessions().get(0);
                check(name + "-fresh-lifetime", lifetimes.add((Long)call(activeSession, "sessionToken")));
                check(name + "-original-stock", slot == ON_CURSOR ? carried() == 32 : stockAt(slot) && carried() == 0);
                check(name + "-clean-state", field(screen(), "dragDistribution") == null);
            }, 5);
        }

        private void pickup(String name, int slot) {
            add(name + "-pickup", () -> clickSlot(slot, left()),
                () -> carried() == 32 && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                () -> check(name + "-withdrawal", currentSession().menu().getSlot(slot).getItem().isEmpty()), 1);
        }

        private void place(String name, int slot) {
            add(name + "-deposit", () -> clickSlot(slot, left()),
                () -> carried() == 0 && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                () -> check(name + "-deposit-confirmed", stockAt(slot)), 1);
        }

        private void closeAndVerify(String name, int slot) {
            add(name + "-close", () -> {
                if (lifetimes.size() > 0 && lifetimes.size() <= CYCLES)
                    frameSamples[lifetimes.size() - 1] = ((Number)call(mc, "getFrameTimeNs")).longValue();
                closedNanos = System.nanoTime();
                closeWindows();
            }, () -> sessions().isEmpty() && nativeScreen() == null
                && System.nanoTime() - closedNanos >= (LATENCY_MS + 200L) * 1_000_000, () -> {}, 2);
            verifyClosed(name, slot);
        }

        private void verifyClosed(String name, int slot) {
            add(name + "-server", () -> server(() -> {
                var state = call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"), "sessions", player());
                check(name + "-no-server-sessions", ((Map<?, ?>)field(state, "sessions")).isEmpty());
                check(name + "-no-viewer", chestCloseSnapshot().get(0) == 0);
                var chest = (Container) serverLevel().getBlockEntity(origin);
                boolean intact = true;
                for (int i = 0; i < chest.getContainerSize(); i++) {
                    ItemStack stack = chest.getItem(i);
                    intact &= i == slot ? stack.is(Items.DIRT) && stack.getCount() == 32 : stack.isEmpty();
                }
                ItemStack cursor = player().inventoryMenu.getCarried();
                boolean correctCursor = slot == ON_CURSOR ? cursor.is(Items.DIRT) && cursor.getCount() == 32 : cursor.isEmpty();
                check(name + "-exact-server-stock", intact && correctCursor && player().getInventory().isEmpty());
                return null;
            }), InWorldGameplayHarness::taskDone, () -> {}, 0);
        }

        private void interruptedDrag(int slot) {
            String name = "lifecycle-interrupt-drag";
            open(name, slot);
            pickup(name, slot);
            add(name + "-preview", () -> {
                var first = slotPoint(10);
                var next = slotPoint(11);
                mouse("mouseClicked", first[0], first[1], left(), 0, 0);
                mouse("mouseDragged", next[0], next[1], left(), next[0] - first[0], next[1] - first[1]);
            }, () -> field(screen(), "dragDistribution") != null, () -> capture(name), 4);
            add(name + "-close", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && carried() == 32, () -> {
                    check(name + "-cleared", field(screen(), "dragDistribution") == null);
                    capture(name + "-cursor");
                }, 6);
            verifyClosed(name, ON_CURSOR);
            open(name + "-reopen", ON_CURSOR);
            place(name, slot);
            closeAndVerify(name + "-restored", slot);
        }

        private String home() {
            return (origin.getX() - 0.5) + " " + origin.getY() + " " + (origin.getZ() + 0.5);
        }

        private void travel(boolean leave) {
            String name = leave ? "lifecycle-travel-nether" : "lifecycle-travel-overworld";
            // Stay on the Nether roof, away from portals and damage during the return.
            add(name, () -> server(() -> {
                command("execute in minecraft:" + (leave ? "the_nether run tp @a 8.5 128 8.5" : "overworld run tp @a " + home()));
                return null;
            }), () -> taskDone() && mc.player != null && mc.level != null
                && mc.level.dimension().equals(leave ? net.minecraft.world.level.Level.NETHER : net.minecraft.world.level.Level.OVERWORLD)
                && overlay() == null && DesktopContainerClient.canUseServerSessions(), () -> {
                    check(name + "-authenticated", connection == mc.getConnection());
                    check(name + "-no-stale-windows", sessions().isEmpty() && windowKind("CONTAINER") == null
                        && carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations());
                    capture(name);
                }, 20);
        }

        private void deathAndRespawn() {
            add("lifecycle-death", () -> {
                previousPlayer = mc.player;
                server(() -> { command("kill @a"); return null; });
            }, () -> taskDone() && mc.player != null && mc.player.isDeadOrDying()
                && nativeScreen() instanceof net.minecraft.client.gui.screens.DeathScreen,
                () -> capture("lifecycle-death-screen"), 25);
            add("lifecycle-respawn", () -> {
                var death = (net.minecraft.client.gui.screens.DeathScreen) nativeScreen();
                String respawn = net.minecraft.network.chat.Component.translatable("deathScreen.respawn").getString();
                var button = death.children().stream()
                    .filter(net.minecraft.client.gui.components.Button.class::isInstance)
                    .map(net.minecraft.client.gui.components.Button.class::cast)
                    .filter(b -> b.getMessage().getString().equals(respawn)).findFirst().orElseThrow();
                var info = construct(ClassFor("net.minecraft.client.input.MouseButtonInfo"), left(), 0);
                var event = construct(ClassFor("net.minecraft.client.input.MouseButtonEvent"),
                    button.getX() + 5.0D, button.getY() + 5.0D, info);
                check("lifecycle-native-respawn-click", (Boolean)call(death, "mouseClicked", event, false));
            }, () -> mc.player != null && mc.player != previousPlayer && mc.player.isAlive()
                && nativeScreen() == null && DesktopContainerClient.canUseServerSessions(), () -> {
                    check("lifecycle-respawn-authenticated", connection == mc.getConnection());
                    check("lifecycle-respawn-cleared", sessions().isEmpty() && carried() == 0
                        && !DesktopContainerClient.hasPendingSlotMutations());
                }, 12);
            add("lifecycle-return-home", () -> server(() -> { command("tp @a " + home()); return null; }),
                InWorldGameplayHarness::taskDone, () -> {}, 10);
        }

        /** Delay real local outbound writes in FIFO order without blocking the client or server thread. */
        private static final class OutboundDelay extends io.netty.channel.ChannelOutboundHandlerAdapter {
            private final Deque<Runnable> writes = new ArrayDeque<>();
            private io.netty.channel.Channel channel;
            private int delivered;

            CompletableFuture<Void> install() {
                channel = (io.netty.channel.Channel)field(call(mc.getConnection(), "getConnection"), "channel");
                return CompletableFuture.runAsync(() ->
                    channel.pipeline().addBefore("packet_handler", "siu_lifecycle_delay", this), channel.eventLoop());
            }

            @Override public void write(io.netty.channel.ChannelHandlerContext ctx, Object message,
                                        io.netty.channel.ChannelPromise promise) {
                writes.addLast(() -> ctx.writeAndFlush(message, promise));
                ctx.executor().schedule(() -> {
                    if (!writes.isEmpty()) {
                        writes.removeFirst().run();
                        delivered++;
                    }
                }, LATENCY_MS, java.util.concurrent.TimeUnit.MILLISECONDS);
            }

            CompletableFuture<Void> remove() {
                return CompletableFuture.runAsync(() -> channel.pipeline().remove(this), channel.eventLoop());
            }

            @Override public void handlerRemoved(io.netty.channel.ChannelHandlerContext ctx) {
                // Finish queued vanilla movement and keepalive traffic before later writes.
                while (!writes.isEmpty()) writes.removeFirst().run();
            }
        }
    }

    /** Exercise the same six physical barrels throughout. Only the initial fixture
     * can write stock directly. Every exchange and sort uses actual desktop clicks. */
    private static final class DesktopLoad {
        private static final int BARRELS = 6;
        private static final long RUN_NANOS = java.time.Duration.ofSeconds(210).toNanos();
        private final List<DesktopContainerSession> opened = new ArrayList<>();
        private final List<DesktopWindowHandle> handles = new ArrayList<>();
        private final Map<Integer, Long> tokens = new HashMap<>();
        private final List<Long> frameNs = new ArrayList<>(), averageTickNs = new ArrayList<>();
        private int cycles, clientTick, serverTick;
        private long start, discardEpoch, initialHeap, peakHeap;

        private static BlockPos pos(int i) { return origin.offset(i % 3, 0, i / 3); }
        private static Container barrel(int i) { return (Container)serverLevel().getBlockEntity(pos(i)); }
        private static int diamonds(int i) { return 3 + i; }
        private static long heap() {
            Runtime runtime = Runtime.getRuntime();
            return runtime.totalMemory() - runtime.freeMemory();
        }

        void schedule() {
            if (!SCENARIO.equals("core") || FULL_CORE || WINDOW_CONTROLS_ONLY || DESKTOP_LIFECYCLE
                || !"26.3".equals(VersionInfo.MINECRAFT_VERSION))
                throw new IllegalArgumentException("Desktop load requires the standalone 26.3 Core profile");
            add("desktop-load-seed", () -> {
                SaltsInventoryConfig.update(c -> {
                    c.hasSeenInstructionsWindow = true;
                    c.persistentWindows = false;
                    c.expandableInventory = false;
                    c.returnHotbarToInventory = true;
                });
                server(() -> {
                    for (int i = 0; i < BARRELS; i++) {
                        serverLevel().setBlock(pos(i), net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState(), 3);
                        Container storage = barrel(i);
                        storage.setItem(0, new ItemStack(Items.DIAMOND, diamonds(i)));
                        for (int slot = 1; slot < 27; slot++) storage.setItem(slot, new ItemStack(Items.DIRT, 64));
                    }
                    return null;
                });
            }, InWorldGameplayHarness::taskDone, () -> {}, 5);
            for (int i = 0; i < BARRELS; i++) open(i);
            add("desktop-load-populated", () -> server(() -> auditServer(true)), InWorldGameplayHarness::taskDone, () -> {
                discardEpoch = DesktopContainerClient.slotMutationDiscardEpoch();
                auditClient();
                capture("desktop-load-populated");
                start = System.nanoTime();
                clientTick = elapsedTicks;
                serverTick = mc.getSingleplayerServer().getTickCount();
                peakHeap = initialHeap = heap();
                cycle();
            }, 5);
        }

        private void open(int i) {
            add("desktop-load-open-" + i, () -> server(() -> {
                var level = serverLevel();
                var provider = call(level.getBlockState(pos(i)), "getMenuProvider", level, pos(i));
                player().openMenu((net.minecraft.world.MenuProvider)provider);
                return null;
            }), () -> taskDone() && sessions().size() == i + 1 && nativeScreen() == screen(), () -> {
                var session = sessions().get(i);
                var window = windowSession(session.sessionId());
                var id = (UUID)field(window, "apiInstanceId");
                var handle = DesktopClientApi.currentWorkspace().orElseThrow().windows().stream()
                    .map(DesktopWorkspaceWindow::handle).filter(h -> id.equals(h.instanceId())).findFirst().orElseThrow();
                if (!handle.moveTo(12 + i % 3 * 205, 20 + i / 3 * 145))
                    throw new IllegalStateException("Cannot arrange barrel " + i);
                opened.add(session);
                handles.add(handle);
                tokens.put(session.sessionId(), (Long)call(session, "sessionToken"));
            }, 5);
        }

        private void click(int i, int slot) {
            var handle = handles.get(i);
            if (!handle.focus()) throw new IllegalStateException("Cannot focus barrel " + i);
            var hit = DesktopClientApi.currentWorkspace().orElseThrow().visibleSlots(handle.instanceId()).stream()
                .filter(h -> h.menuSlotId() == slot).findFirst().orElseThrow();
            clickAt(hit.x() + 8, hit.y() + 8);
        }

        private void cycle() {
            int i = cycles % BARRELS, other = 1 + (cycles / BARRELS) % 8;
            String name = "desktop-load-" + cycles;
            var session = opened.get(i);
            Slot first = session.menu().getSlot(0), target = session.menu().getSlot(other);
            add(name + "-pick", () -> click(i, 0),
                () -> carried() == diamonds(i) && !first.hasItem() && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                () -> {}, 2);
            add(name + "-exchange", () -> click(i, other),
                () -> carried() == 64 && target.getItem().is(Items.DIAMOND) && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                () -> {}, 2);
            add(name + "-deposit", () -> click(i, 0),
                () -> carried() == 0 && first.getItem().is(Items.DIRT) && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                () -> {}, 2);
            add(name + "-sort", () -> clickWindowControl(windowSession(session.sessionId()), "SORT_INVENTORY"),
                () -> first.getItem().is(Items.DIAMOND) && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                this::auditClient, 2);
            add(name + "-authoritative", () -> server(() -> auditServer(true)), InWorldGameplayHarness::taskDone, () -> {
                frameNs.add(((Number)call(mc, "getFrameTimeNs")).longValue());
                averageTickNs.add((Long)task.join());
                peakHeap = Math.max(peakHeap, heap());
                cycles++;
                long elapsed = System.nanoTime() - start;
                if (elapsed < RUN_NANOS || cycles % BARRELS != 0) cycle();
                else close(elapsed);
            }, 1);
        }

        private static void verifyStack(int i, int slot, ItemStack stack, String side) {
            boolean matches = slot == 0 ? stack.is(Items.DIAMOND) && stack.getCount() == diamonds(i)
                : stack.is(Items.DIRT) && stack.getCount() == 64;
            if (!matches) throw new IllegalStateException(side + " barrel " + i + " slot " + slot + " held " + stack);
        }

        private void auditClient() {
            if (sessions().size() != BARRELS || !sessions().containsAll(opened) || nativeScreen() != screen()
                || carried() != 0 || DesktopContainerClient.hasPendingSlotMutations()
                || DesktopContainerClient.slotMutationDiscardEpoch() != discardEpoch)
                throw new IllegalStateException("Desktop lifetime, cursor or mutation queue changed unexpectedly");
            for (int i = 0; i < BARRELS; i++) {
                if (!handles.get(i).isOpen()) throw new IllegalStateException("Lost barrel window " + i);
                var menu = opened.get(i).menu();
                for (int slot = 0; slot < 27; slot++) verifyStack(i, slot, menu.getSlot(slot).getItem(), "client");
            }
        }

        private long auditServer(boolean open) {
            Object state = call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"), "sessions", player());
            var live = (Map<?, ?>)field(state, "sessions");
            if (live.size() != (open ? BARRELS : 0) || !player().inventoryMenu.getCarried().isEmpty()
                || !player().getInventory().isEmpty()) throw new IllegalStateException("Unexpected server sessions or player stock");
            if (open) tokens.forEach((id, token) -> {
                if (!live.containsKey(id) || !token.equals(field(live.get(id), "sessionToken")))
                    throw new IllegalStateException("Lost original session " + id);
            });
            for (int i = 0; i < BARRELS; i++) {
                var storage = barrel(i);
                int viewers = ((Number)call(field(storage, "openersCounter"), "getOpenerCount")).intValue();
                if (viewers != (open ? 1 : 0)) throw new IllegalStateException("Barrel " + i + " viewers=" + viewers);
                for (int slot = 0; slot < 27; slot++) verifyStack(i, slot, storage.getItem(slot), "server");
            }
            return ((Number)call(mc.getSingleplayerServer(), "getAverageTickTimeNanos")).longValue();
        }

        private void close(long elapsed) {
            Collections.sort(frameNs);
            Collections.sort(averageTickNs);
            int median = cycles / 2, p95 = (cycles * 95 - 1) / 100;
            record("desktop-load-cost", "INFO", "barrels=" + BARRELS + ",sorts=" + cycles
                + ",elapsedMs=" + elapsed / 1_000_000 + ",clientTicks=" + (elapsedTicks - clientTick)
                + ",serverTicks=" + (mc.getSingleplayerServer().getTickCount() - serverTick)
                + ",frameNsPerSortSampleMedian=" + frameNs.get(median) + ",frameNsPerSortSampleP95=" + frameNs.get(p95)
                + ",serverAverageTickNsSampleMedian=" + averageTickNs.get(median)
                + ",serverAverageTickNsSampleP95=" + averageTickNs.get(p95)
                + ",initialHeapBytes=" + initialHeap + ",peakSampleHeapBytes=" + peakHeap + ",endHeapBytes=" + heap());
            capture("desktop-load-final-sort");
            add("desktop-load-close", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && nativeScreen() == null && !DesktopContainerClient.hasPendingSlotMutations(),
                () -> {}, 100);
            add("desktop-load-verified", () -> server(() -> auditServer(false)),
                () -> taskDone() && PENDING_CAPTURES.get() == 0, () -> {
                    check("desktop-load-all-disposed", handles.stream().noneMatch(DesktopWindowHandle::isOpen)
                        && sessions().isEmpty() && nativeScreen() == null && carried() == 0
                        && mc.player.inventoryMenu.getCarried().isEmpty() && !DesktopContainerClient.hasPendingSlotMutations());
                    record("desktop-load-idle", "INFO", "idleTicks=100,postCloseHeapBytes=" + heap());
                }, 2);
        }
    }

    private static void addLocalWindows() {
        add("inventory-ui", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> screen()!=null,
            () -> { check("inventory-window-present", windowKind("INVENTORY")!=null); capture("inventory"); }, 10);
        add("character-ui", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER")!=null,
            () -> capture("character"), 10);
        add("creative-mode", () -> { closeWindows(); server(() -> {command("gamemode creative @a");return null;}); },
            () -> taskDone() && infiniteItems(), () -> {}, 5);
        add("creative-ui", () -> InventoryDesktopScreen.openOrToggleCreative(mc), () -> windowKind("CREATIVE")!=null,
            () -> capture("creative"), 10);
        addCreativeTabCheck("Search");
        addCreativeTabCheck("Inventory");
        addInstructionsChecks();
        add("configuration-ui", () -> {
            closeWindows(); setNativeScreen(com.salts_inventory_update.client.WindowedInventoryClient.createConfigScreen(null));
        }, () -> nativeScreen()!=null, () -> capture("configuration"), 10);
        add("configuration-close", () -> setNativeScreen(null), () -> true, () -> {}, 2);
        add("survival-mode", () -> server(() -> {command("gamemode survival @a");return null;}),
            () -> taskDone() && !infiniteItems(), () -> {}, 5);
    }

    private static void addContainer(String label, String blockId, int offset) {
        addContainer(label, blockId, offset, null);
    }

    private static void addContainer(String label, String blockId, int offset, String expectedMenu) {
        var structure = MekanismStructures.matches(label) ? new MekanismStructures() : null;
        boolean connectedCable = label.equals("powah-energy_cable");
        boolean powah = SCENARIO.equals("powah");
        boolean reactor = label.equals(PowahFixture.REACTOR);
        java.util.function.Supplier<BlockPos> position = () -> label.equals("sophisticated-netherite-tank")
                ? origin.south() : origin.offset(offset, 0, 0);
        add("fixture-"+label, () -> {
            closeWindows();
            server(() -> {
                var p=player(); BlockPos pos=position.get();
                Object block=registryValue("BLOCK",blockId);
                if (block==null) throw new IllegalStateException("Missing fixture block "+blockId);
                var level=serverLevel(p);
                if (structure != null) {
                    structure.build(level, pos, label, id -> (net.minecraft.world.level.block.Block) registryValue("BLOCK", id));
                    return null;
                }
                if (label.equals("ae2-radio")) {
                    AeNetworkFixture.prepare(mc.getSingleplayerServer(), p, pos,
                            id -> (net.minecraft.world.item.Item) registryValue("ITEM", id), VersionInfo.MINECRAFT_VERSION);
                    return null;
                }
                if (label.equals("ae2-flux-provider")) AeFluxFixture.prepare(p, AeNetworkProbe::item);
                if (blockId.equals(AeRequesterFixture.BLOCK)) {
                    AeRequesterFixture.prepare(mc.getSingleplayerServer(), p, pos);
                    return null;
                }
                if (label.startsWith("rs-")) {
                    RefinedFixture.prepare(p, level, pos, blockId, id -> (net.minecraft.world.level.block.Block)
                            registryValue("BLOCK", id));
                    if (SCENARIO.equals("steps") && label.equals("rs-crafting_grid"))
                        StepCrafterFixture.attach(p, level, pos, (net.minecraft.world.level.block.Block)
                                registryValue("BLOCK", "stepcrafter:step_crafter"));
                    return null;
                }
                if (label.startsWith("apoth-") || label.startsWith("occult-") || label.startsWith("drawer-") || label.startsWith("industrial-")
                        || label.startsWith("meter-") || label.startsWith("pylon-")) {
                    p.getInventory().clearContent();
                    p.inventoryMenu.broadcastFullState();
                    var tile = (net.minecraft.world.level.block.Block) block;
                    level.setBlock(pos, tile.defaultBlockState(), 3);
                    tile.setPlacedBy(level, pos, level.getBlockState(pos), p, new ItemStack(tile.asItem()));
                    if (label.startsWith("drawer-")) DrawerFixture.seed(level, pos, p, blockId,
                            (net.minecraft.world.item.Item) registryValue("ITEM", DrawerFixture.COPPER));
                    return null;
                }
                if (label.startsWith("workshop-")) {
                    WorkshopFixture.place(p, level, pos, blockId, WorkshopProbe::block);
                    return null;
                }
                if (label.startsWith("appliance-")) {
                    ApplianceFixture.find(blockId).place(p, level, pos, (net.minecraft.world.level.block.Block) block);
                    return null;
                }
                if (label.startsWith("cookbook-")) KitchenFixture.ingredients(p);
                if (label.startsWith("kitchen-")) {
                    KitchenFixture.find(label).place(level, pos, p, (net.minecraft.world.level.block.Block) block,
                            id -> (net.minecraft.world.item.Item) registryValue("ITEM", id));
                    return null;
                }
                if (label.startsWith("station-")) {
                    StationFixture.place(level, pos, (net.minecraft.world.level.block.Block) block, label.equals("station-slab"));
                    return null;
                }
                if (label.startsWith("loot-")) {
                    LootrFixture.place(level, pos, (net.minecraft.world.level.block.Block) block);
                    return null;
                }
                if (powah && PowahFixture.prepare(label, level, pos, p, (net.minecraft.world.level.block.Block) block,
                        id -> (net.minecraft.world.item.Item) registryValue("ITEM", id),
                        id -> (net.minecraft.world.level.block.Block) registryValue("BLOCK", id))) return null;
                level.setBlock(pos,(net.minecraft.world.level.block.state.BlockState)call(block,"defaultBlockState"),3);
                // Preserve native placement initialization (including third-party ownership checks).
                call(block,"setPlacedBy",level,pos,level.getBlockState(pos),p,new ItemStack((net.minecraft.world.item.Item)call(block,"asItem")));
                if (label.equals("mek-qio-linked")) prepareQio(pos);
                if (connectedCable) {
                    var cell = (net.minecraft.world.level.block.Block) registryValue("BLOCK", "powah:energy_cell_basic");
                    var south = pos.south();
                    level.setBlock(south, cell.defaultBlockState(), 3);
                    cell.setPlacedBy(level, south, level.getBlockState(south), p, new ItemStack(cell.asItem()));
                }
                if(label.equals("toms-inventory_cable_connector")){
                    Object direction=call(level.getBlockState(pos),"getValue",field(ClassFor("com.tom.storagemod.block.InventoryCableConnectorBlock"),"FACING"));
                    BlockPos beaconPos=(BlockPos)call(pos,"relative",direction);
                    Object iron=registryValue("BLOCK","minecraft:iron_block"),beacon=registryValue("BLOCK","minecraft:beacon");
                    for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)level.setBlock(beaconPos.offset(x,-1,z),(net.minecraft.world.level.block.state.BlockState)call(iron,"defaultBlockState"),3);
                    level.setBlock(beaconPos,(net.minecraft.world.level.block.state.BlockState)call(beacon,"defaultBlockState"),3);
                }
                Object entity=level.getBlockEntity(pos);
                if(entity instanceof Container container) {
                    container.clearContent();
                    if (label.startsWith("starlight-")) {
                        StarlightFixture.find(blockId).seed(container);
                    } else if (label.equals("cc-printer")) {
                        container.setItem(0, ComputerCraftProbe.stack("black_dye"));
                        container.setItem(1, ComputerCraftProbe.stack("paper"));
                    } else if (label.equals("cc-disk")) {
                        container.setItem(0, ComputerCraftProbe.stack("music_disc_13"));
                    } else if (!blockId.startsWith("aether_ii:") && !blockId.startsWith("enderio:") && !blockId.startsWith("energizedpower:") && container.getContainerSize() > 0) container.setItem(0, FurnitureFixture.sample(blockId));
                }
                if (label.equals("ae2-sky_stone_chest")) {
                    call(call(entity,"getInternalInventory"),"setItemDirect",0,new ItemStack(Items.DIRT,32));
                }
                return null;
            });
        }, () -> taskDone() && (!blockId.equals(WorkshopFixture.TABLE) || WorkshopFixture.powered(mc.level, position.get(), WorkshopProbe.block(blockId)))
                && (!reactor || mc.player.getMainHandItem().getCount() == 36 && mc.level.isEmptyBlock(origin))
                && (!SCENARIO.equals("tanks") || mc.level.getBlockState(position.get()).getBlock() == registryValue("BLOCK", blockId)
                        && mc.level.getBlockEntity(position.get()) != null && mc.player.getMainHandItem().isEmpty()),
                () -> {}, label.equals("toms-inventory_cable_connector")?100:8);
        if (structure != null) add(label + "-build", () -> {},
                () -> mc.level.getBlockState(position.get()).getBlock() == registryValue("BLOCK", blockId)
                        && MekanismStructures.formed(mc.level, position.get()), () -> {
                    var formed = server(() -> MekanismStructures.formed(serverLevel(), position.get()));
                    addFirst(label + "-verify", () -> {}, formed::isDone, () -> check(label + "-formed", formed.join()), 3);
                }, 15);
        if (label.startsWith("kitchen-")) {
            var fixture = KitchenFixture.find(label);
            if (fixture.upgrade() != null) {
                add(label + "-equip", () -> {}, () -> mc.player.getMainHandItem().is(
                        (net.minecraft.world.item.Item) registryValue("ITEM", fixture.upgrade())), () -> {}, 5);
                add(label + "-upgrade", () -> fixture.install(mc, position.get()),
                        () -> mc.player.getMainHandItem().isEmpty() && sessions().isEmpty() && nativeScreen() == null, () -> {}, 10);
            }
        }
        if (label.startsWith("rs-")) add(label + "-network", () -> {},
                () -> mc.level.getBlockState(position.get()).getBlock() == registryValue("BLOCK", blockId), () -> {}, 24);
        if (label.startsWith("drawer-")) add(label + "-aim", () -> DrawerFixture.aim(mc, position.get()),
                () -> mc.level.getBlockState(position.get()).getBlock() == registryValue("BLOCK", blockId), () -> {}, 7);
        if (label.equals("rs-storage_monitor") || label.equals("rs-classic-storage_monitor") || DrawerFixture.controller(label)) add(label + "-sneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), () -> {}, 6);
        if (reactor) {
            add("powah-reactor-assembled", () -> PowahFixture.placeReactor(mc, origin),
                    () -> PowahFixture.built(mc.level, origin, mc.player), () -> {}, 8);
            add("powah-reactor-structure", () -> server(() -> PowahFixture.built(serverLevel(), origin, player())),
                    InWorldGameplayHarness::taskDone, () -> check("powah-reactor-consumed", Boolean.TRUE.equals(task.join())), 3);
        }
        if (label.equals("meter-monitor")) add(label + "-formed",
                () -> MeterFixture.form(mc, position.get()), () -> MeterFixture.formed(mc, position.get()), () -> {}, 8);
        add("open-"+label, () -> {
            if (isStagedClient()) {
                if (reactor) {
                    mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, PowahFixture.reactorHit(origin));
                    return;
                }
                // Go through the ordinary client use packet. Opening a provider directly
                // bypasses mod-specific opening data, checks and side selection.
                BlockPos pos = position.get();
                // A thin cable has no surface at the block boundary. Aim at the connected
                // arm so the opening packet has to preserve a non-default direction.
                var hit = connectedCable ? mc.level.clip(new net.minecraft.world.level.ClipContext(
                        mc.player.getEyePosition(), net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0, 0.25),
                        net.minecraft.world.level.ClipContext.Block.OUTLINE,
                        net.minecraft.world.level.ClipContext.Fluid.NONE, mc.player))
                        : label.startsWith("drawer-") ? DrawerFixture.hit(mc, pos)
                        : label.startsWith("rs-") ? RefinedFixture.blockHit(label, pos)
                        : new net.minecraft.world.phys.BlockHitResult(
                                new net.minecraft.world.phys.Vec3(pos.getX()+0.5, pos.getY()+0.5, pos.getZ()),
                                net.minecraft.core.Direction.NORTH, pos, false);
                if (connectedCable) check(label+"-arm-hit", hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                        && hit.getBlockPos().equals(pos));
                mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
                return;
            }
            server(() -> {
            var p=player(); var level=serverLevel(p); BlockPos pos=position.get();
            Object entity=level.getBlockEntity(pos);
                Object provider=call(level.getBlockState(pos),"getMenuProvider",level,pos);
                if(provider==null && entity instanceof net.minecraft.world.MenuProvider) provider=entity;
                // Sophisticated chests build a different provider during real block use, including opening data.
                if(provider!=null && !label.startsWith("sophisticated-")) p.openMenu((net.minecraft.world.MenuProvider)provider);
                else {
                    Object vec=construct(ClassFor("net.minecraft.world.phys.Vec3"),pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5);
                    Object hit=construct(ClassFor("net.minecraft.world.phys.BlockHitResult"),vec,enumValue("net.minecraft.core.Direction","UP"),pos,false);
                    try{call(level.getBlockState(pos),"useWithoutItem",level,p,hit);}
                    catch(IllegalArgumentException legacy){call(level.getBlockState(pos),"use",level,p,enumValue("net.minecraft.world.InteractionHand","MAIN_HAND"),hit);}
                }
                return null;
            });
        }, () -> taskDone() && !sessions().isEmpty(), () -> {
            activeSession = label.equals("ae2-flux-provider") ? sessions().stream()
                    .filter(s -> s.menu().getClass().getName().equals("appeng.menu.implementations.PatternProviderMenu"))
                    .findFirst().orElseThrow() : sessions().get(sessions().size()-1);
            activeWindow=windowSession(activeSession.sessionId());
            check(label+"-captured-session",activeWindow!=null && currentSession().menu()!=null);
            if (label.startsWith("mek-") || label.startsWith("magnet-") || label.equals("carving-auto")) {
                check(label + "-menu-type", currentSession().menu().getType()
                        == registryValue("MENU", Objects.requireNonNull(expectedMenu, label)));
                var definition = field(activeWindow, "apiDefinition");
                check(label + "-api-definition", definition != null);
                check(label + "-layout", definition != null && "".equals(field(definition, "layoutError"))
                        && Boolean.FALSE.equals(field(definition, "failed"))
                        && call(definition, "layout") instanceof com.salts_inventory_update.api.client.desktop.DesktopNativeLayout plan
                        && plan.regions().stream().anyMatch(region -> region.id().equals("machine")));
            }
            if (label.startsWith("apoth-") || label.startsWith("drawer-") || label.startsWith("industrial-")) {
                check(label + "-menu-type", currentSession().menu().getType() == registryValue("MENU", expectedMenu));
                check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
            }
            if (label.startsWith("meter-"))
                check(label + "-menu-type", currentSession().menu().getType() == registryValue("MENU", blockId));
            if (label.startsWith("pylon-")) {
                var menu = currentSession().menu();
                check(label + "-menu-type", menu.getType() == registryValue("MENU", blockId));
                check(label + "-tray", menu.slots.size() == 45 && menu.slots.stream().allMatch(slot ->
                        com.salts_inventory_update.api.desktop.DesktopMenuBindings.isPlayerInventorySlot(
                                menu, slot, mc.player.getInventory()) == (slot.index >= 9)));
            }
            if (label.startsWith("kitchen-") || label.startsWith("cookbook-")) {
                check(label + "-menu-type", currentSession().menu().getType() == registryValue("MENU", expectedMenu));
                check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
            }
            if (label.startsWith("neural-")) {
                check(label + "-menu-type", currentSession().menu().getType() == registryValue("MENU", blockId));
                check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
            }
            if (label.startsWith("eio-")) check(label + "-menu-type",
                    currentSession().menu().getType() == registryValue("MENU", "enderio:" + label.substring(4)));
            if (label.startsWith("energy-")) check(label + "-menu-type",
                    currentSession().menu().getType() == registryValue("MENU", "energizedpower:" + label.substring(7)));
            if (label.startsWith("rs-")) {
                check(label + "-menu-type", currentSession().menu().getType() == registryValue("MENU", RefinedFixture.menu(label)));
                check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
            }
            if (connectedCable) check(label+"-south-arm",
                    call(currentSession().menu(), "getSide") == net.minecraft.core.Direction.SOUTH);
            check(label+"-window-size-positive",((Number)field(activeWindow,"width")).intValue()>0 && ((Number)field(activeWindow,"height")).intValue()>0);
            if(label.startsWith("toms-")||label.startsWith("sophisticated-")||label.startsWith("ae2-")||label.startsWith("powah-")||label.startsWith("cc-")||label.startsWith("aetherii-")||label.startsWith("energy-")||label.startsWith("eio-"))check(label+"-api-definition",field(activeWindow,"apiDefinition")!=null);
            if(label.equals("toms-level_emitter")||label.equals("toms-inventory_cable_connector")) {
                Object context=call(screen(),"apiContext",activeWindow,null,0,0);
                int rightExtent=label.equals("toms-level_emitter")?164:166,bottomExtent=label.equals("toms-level_emitter")?62:148;
                check(label+"-controls-inside-frame",((Number)call(context,"contentX")).doubleValue()+rightExtent<=number(activeWindow,"x")+number(activeWindow,"width")-4
                    && ((Number)call(context,"contentY")).doubleValue()+bottomExtent<=number(activeWindow,"y")+number(activeWindow,"height")-4);
                if(label.equals("toms-level_emitter"))registerEmitterPixelChecks(context,label);
            }
            // Flow draws only a dark backdrop while waiting on its first snapshot.
            if (!label.equals("rs-flow_grid")) capture(label);
        }, label.equals("toms-inventory_cable_connector")?100:12);
        if (label.equals("crafting_table") || label.equals("aetherii-skyroot_crafting_table")) addCrafting();
        if (label.equals("furnace") || label.equals("aetherii-holystone_furnace")) addSmelting();
        if (label.equals("aetherii-arkenium_forge")) AetherIIProbe.rename();
        if (label.equals("aetherii-artisans_bench")) AetherIIProbe.cutStone();
        if(label.equals("sophisticated-tank")) addTankInteractions();
        if(label.equals("stash-chest")) MovingStorageProbe.stashChest();
        if (label.equals("table-workbench")) {
            add("table-seed", () -> server(() -> {
                CraftingTweakFixture.seed(serverMenu());
                return null;
            }), () -> taskDone() && currentSession().menu().getSlot(1).getItem().getCount() == 7,
                    () -> capture("table-seed"), 8);
            for (var action : CraftingTweakFixture.values()) {
                add(action.label, () -> {
                    int x = number(activeWindow, "x") - 10;
                    int y = number(activeWindow, "y") + number(activeWindow, "height") - 51;
                    clickAt(x, y + action.row * 18);
                }, () -> action.matches(currentSession().menu(), mc.player), () -> capture(action.label), 8);
                add(action.label + "-authority", () -> server(() -> action.matches(serverMenu(), player())),
                        InWorldGameplayHarness::taskDone,
                        () -> check(action.label + "-server", Boolean.TRUE.equals(task.join()) && carried() == 0), 4);
            }
            addCraftStack();
        }
        if(label.equals("sophisticated-decoration")) addDecorationTable();
        if(label.equals("sophisticated-netherite-tank")) addTankPumpInteractions();
        if (label.equals("ae2-reaction-action")) AdvancedAeProbe.transfer();
        if (blockId.equals(AeRequesterFixture.BLOCK)) AdvancedAeProbe.requesterTemplate();
        if (label.equals("ae2-radio")) {
            AeNetworkProbe.radio();
            if (StickFixture.available(VersionInfo.MINECRAFT_VERSION)) AeNetworkProbe.linkStick();
        }
        if (label.equals("ae2-arcane_assembler")) {
            for (boolean available : List.of(false, true)) {
                String hover = available ? "ae2-arcane-available" : "ae2-arcane-primal";
                add(hover, () -> {
                    var content = AdvancedAeProbe.content();
                    int x = (int) call(content, "getGuiLeft") + (available ? 134 : 12);
                    int y = (int) call(content, "getGuiTop") + (available ? 41 : 31);
                    hudPointerAt(x, y);
                    call(screen(), "mouseMoved", (double) x, (double) y);
                }, () -> currentSession().menu().getType() == registryValue("MENU", blockId),
                        () -> capture(hover), 8);
            }
        }
        if (label.equals("ae2-flux-provider")) AeFluxProbe.provider();
        if (label.equals("ae2-giga_pattern_provider")) AdvancedAeProbe.gigaPages();
        if (label.equals("ae2-vacuum_interface")) AdvancedAeProbe.workArea();
        if (label.equals("ae2-quantum_crafter")) AdvancedAeProbe.rejectTankAction();
        if (AE_ADDONS) AdvancedAeProbe.checkHeader(label);
        if (label.equals(EnderIoFixture.SMELTER)) addEnderSmelter();
        if (label.equals("energy-fluid_tank_small")) addEnergyTank(false);
        if (label.equals("energy-advanced_fluid_pump")) addEnergyTank(true);
        if (label.startsWith("energy-")) for (var control : EnergizedFixture.controls(label)) {
            add(control.label, () -> {
                control.start(currentSession().menu());
                int x = number(activeWindow, "x"), y = number(activeWindow, "y");
                int body = (number(activeWindow, "width") - 176) / 2;
                if (control.x < 0) clickAt(x + control.x, y + control.y);
                else clickAt(x + body + control.x, y + control.y + (control.y >= 83 ? 5 : 4));
            }, () -> control.changed(currentSession().menu()), () -> capture(control.label), 10);
            add(control.label + "-authority", () -> server(() -> control.matches(serverMenu())),
                    InWorldGameplayHarness::taskDone, () -> check(control.label + "-server", Boolean.TRUE.equals(task.join())), 3);
        }
        if (label.equals("rs-storage_monitor") || label.equals("rs-classic-storage_monitor") || DrawerFixture.controller(label)) add(label + "-release", () -> mc.options.keyShift.setDown(false),
                () -> !mc.player.isShiftKeyDown(), () -> {}, 5);
        if (label.equals("rs-grid") || label.equals("rs-classic-grid")) addRefinedGrid();
        if (label.equals("rs-flow_grid")) add("rs-flow-initial-snapshot", () -> {},
                () -> Boolean.TRUE.equals(field(field(field(activeWindow, "apiState"), "screen"), "initialSnapshotReceived")),
                () -> capture(label), 5);
        if (label.equals("rs-detector")) addRefinedDetector();
        if (label.equals("rs-step_crafter")) {
            addStepName();
            addStepEditor(StepCrafterFixture.Device.CRAFTER);
        }
        if (label.equals("rs-step_crafter_manager") || label.equals("rs-step_requester_manager")) {
            java.util.function.Supplier<Object> owner = () -> field(field(activeWindow, "apiState"), "screen");
            add(label + "-group", () -> {}, () -> StepCrafterFixture.group(activeSession.menu(), true),
                    () -> capture(label + "-group"), 6);
            add(label + "-search", () -> {
                var box = StepCrafterFixture.searchField(owner.get());
                clickProjected(new DesktopWindowBounds(box.getX() - number(owner.get(), "leftPos"),
                        box.getY() - number(owner.get(), "topPos"), box.getWidth(), box.getHeight()), -1);
                StepCrafterFixture.search(owner.get(), screen(), VersionInfo.MINECRAFT_VERSION, false);
            }, () -> StepCrafterFixture.group(activeSession.menu(), false), () -> capture(label + "-search"), 6);
            add(label + "-clear", () -> StepCrafterFixture.search(owner.get(), screen(), VersionInfo.MINECRAFT_VERSION, true),
                    () -> StepCrafterFixture.group(activeSession.menu(), true), () -> {}, 6);
        }
        if (label.equals("rs-step_requester")) addStepEditor(StepCrafterFixture.Device.REQUESTER);
        if (SCENARIO.equals("steps") && label.equals("rs-crafting_grid")) addStepPreview();
        if (label.equals("rs-step_crafting_monitor")) addStepCancel();
        if (label.equals("rs-cable-elite_importer")) addRefinedTag();
        if (label.startsWith("cookbook-")) addCookbookControls(label);
        if (label.startsWith("kitchen-")) addKitchenControls(KitchenFixture.find(label));
        if (label.startsWith("neural-")) addNeuralControls(label, blockId);
        if (label.equals("meter-meter")) meterActions();
        if (label.startsWith("pylon-")) pylonActions(label);
        if (label.equals("carving-auto")) autoCarvingActions();
        if (label.equals("rs-interdimensional")) addRefinedTransmitter();
        if (label.startsWith("rs-chemical-")) add(label + "-gauge", () -> {
            double x = number(activeWindow, "x") + number(activeWindow, "width") / 2.0;
            double y = number(activeWindow, "y") + 107;
            hudPointerAt(x, y);
            call(screen(), "mouseMoved", x, y);
        }, () -> true, () -> capture(label + "-gauge"), 8);
        if (label.equals("rs-classic-cable-elite_interface")) addRefinedAmount();
        if (label.equals("rs-1k_storage_block") || label.equals("rs-classic-1k_storage_block"))
            addRefinedPriority(label.startsWith("rs-classic-"));
        if (label.startsWith("magnet-")) magnetActions(label, false);
        if (label.equals("magnet-advanced")) magnetFilter(label);
        if (label.equals("mek-energized_smelter")) mekanismSmelter();
        if (label.equals("mek-electrolytic_separator")) mekanismSeparator();
        if (label.equals("mek-qio_dashboard")) mekanismSort();
        if (label.equals("mek-qio-linked")) qioTransfers();
        if (label.startsWith("mek-formed-logic-")) {
            boolean fusion = label.endsWith("fusion");
            add(label + "-select", () -> {
                machineClick(60, 65);
                if (fusion) machineClick(31, 24);
            }, () -> MekanismStructures.logicSelected(mc.level, position.get(), fusion),
                    () -> capture(label + "-selected"), 8);
            add(label + "-server", () -> server(() -> MekanismStructures.logicSelected(serverLevel(), position.get(), fusion)),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 4);
        }
        for (var page : MekanismStructures.pages(label)) {
            machinePage(page.label(), () -> {
                if (page.x() < 0) machineTab(-26, page.y() - 13);
                else machineClick(page.x(), page.y());
            }, page.menu());
        }
        if (label.equals("rs-pattern_grid")) addRefinedPatterns();
        if (powah) for (var action : PowahFixture.actions(label)) addPowahInteraction(action);
        if(label.startsWith("cc-")) ComputerCraftProbe.media(label);
        if(label.equals("ftb-machine")) FtbProbe.machineOnly();
        if (label.startsWith("occult-")) occultism(OccultismFixture.find(blockId));
        if (label.startsWith("drawer-")) addDrawerActions(label, blockId);
        if (label.startsWith("workshop-")) WorkshopProbe.controls(label, blockId.equals(WorkshopFixture.TABLE));
        if (label.startsWith("appliance-")) ApplianceProbe.controls(ApplianceFixture.find(blockId));
        if (label.startsWith("starlight-")) starlightChecks(StarlightFixture.find(blockId));
        if(label.equals("toms-storage_terminal") || TOMS_PICKUP_ONLY && label.equals("toms-crafting_terminal"))
            addTerminalInteractions(TOMS_PICKUP_ONLY ? label : "terminal");
        if(VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) {
            if (label.equals("toms-inventory_cable_connector")) {
                add("legacy-link-privacy-edge", () -> {
                    Object win = windowSession(activeSession.sessionId());
                    Object state = field(win, "apiState");
                    Object context = call(screen(), "apiContext", win, null, 0, 0);
                    boolean before = (Boolean) field(state, "publicChannel");
                    double x = ((Number) call(context, "contentX")).doubleValue() + 157;
                    double y = ((Number) call(context, "contentY")).doubleValue();
                    clickAt(x, y + 14);
                    check("legacy-link-first-privacy-row", (Boolean) field(state, "publicChannel") != before);
                    clickAt(x, y + 15);
                    check("legacy-link-second-privacy-row", (Boolean) field(state, "publicChannel") == before);
                }, () -> true, () -> {}, 3);
            }
            if(label.equals("toms-inventory_cable_connector_filtered"))addTomLegacyConnectorControls();
            if(label.equals("toms-level_emitter"))addTomLegacyEmitterControls();
        }
        if (label.startsWith("furniture-")) {
            var fixture = java.util.Arrays.stream(FurnitureFixture.values())
                    .filter(f -> f.label.equals(label)).findFirst().orElseThrow();
            add(label + "-menu", () -> {}, () -> fixture.matches(currentSession().menu().getSlot(0).getItem()),
                    () -> check(label + "-route", currentSession().menu().getType() == registryValue("MENU", fixture.menu)), 6);
            for (boolean held : new boolean[] {true, false}) {
                String action = label + (held ? "-pickup" : "-return");
                add(action, () -> clickSlot(0, left()), () -> carried() == (held ? 32 : 0)
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 7);
                add(action + "-server", () -> server(() -> {
                    fixture.assertServer(serverMenu(), player().inventoryMenu.getCarried(), held);
                    return true;
                }), InWorldGameplayHarness::taskDone, () -> check(action + "-balance", Boolean.TRUE.equals(task.join())), 4);
            }
        }
        if(label.equals("ae2-sky_stone_chest")) {
            add("ae2-native-slot-pickup",()->clickSlot(0,left()),()->carried()==32,()->{
                var actual=server(()->player().inventoryMenu.getCarried().getCount());
                addFirst("ae2-shared-cursor-authoritative",()->{},actual::isDone,
                        ()->check("ae2-cursor-conserved",actual.join().equals(32)),3);
                capture("ae2-sky-chest-pickup");
            },8);
            add("ae2-store-in-player",InWorldGameplayHarness::storeInPlayer,()->carried()==0,()->{},8);
        }
        if(!label.equals("chest") && !(label.startsWith("native-") && "true".equalsIgnoreCase(System.getenv("SIU_QA_NATIVE_VIEW")) )) add("close-"+label, InWorldGameplayHarness::closeWindows,
            () -> sessions().isEmpty(), () -> check(label+"-session-closed",sessions().isEmpty()), 5);
        if (structure != null) add(label + "-dismantle", () -> server(() -> {
            structure.restore(serverLevel());
            return null;
        }), InWorldGameplayHarness::taskDone, () -> {}, 5);
    }

    private static void addExpansion() {
        add("expansion-fund",()->{closeWindows();server(()->{player().giveExperienceLevels(20);return null;});},
            ()->taskDone()&&mc.player.experienceLevel>=20,()->{},8);
        add("expansion-open",()->InventoryDesktopScreen.openOrToggleInventory(mc),()->windowKind("INVENTORY")!=null,()->{},8);
        add("expansion-purchase-click",()->{
            beforeExtra=extraSlots(mc.player);Object w=windowKind("INVENTORY");Object rect=call(screen(),"increaseInventoryButtonRect",w);
            if(rect==null){scroll((double)number(w,"x")+35,(double)number(w,"y")+50,-4D);rect=call(screen(),"increaseInventoryButtonRect",w);}
            if(rect==null)throw new IllegalStateException("Purchase control not visible");
            clickAt(((Number)call(rect,"x")).doubleValue()+8,((Number)call(rect,"y")).doubleValue()+8);
        },()->extraSlots(mc.player)==beforeExtra+1,()->{
            var actual=server(()->List.of(extraSlots(player()),player().experienceLevel));
            addFirst("expansion-server-purchase",()->{},actual::isDone,()->{
                List<Integer> value=(List<Integer>)actual.join();check("expansion-authoritative-count",value.get(0)==beforeExtra+1);
                check("expansion-xp-cost",value.get(1)==20-(beforeExtra+1));capture("expanded-inventory");
            },3);
        },8);
        add("expansion-close-and-reopen",()->{closeWindows();InventoryDesktopScreen.openOrToggleInventory(mc);},
            ()->windowKind("INVENTORY")!=null,()->check("expansion-preserved-reopen",extraSlots(mc.player)==beforeExtra+1),5);
        add("expansion-extra-slot-seed",()->server(()->{
            Object inventory=call(player(),"salts_inventory_update$getExtraInventory");call(inventory,"setItem",beforeExtra,new ItemStack(Items.DIAMOND,16));
            call(ClassFor("com.salts_inventory_update.inventory.InventoryExpansion"),"syncToClient",player());return null;
        }),()->taskDone()&&mc.player.inventoryMenu.getSlot(46+beforeExtra).getItem().getCount()==16,()->{},8);
        add("expansion-extra-slot-pickup",()->{
            Object w=windowKind("INVENTORY");scroll((double)number(w,"x")+35,(double)number(w,"y")+50,-4D);
            var point=slotPoint(0,46+beforeExtra,w);clickAt(point[0],point[1]);
        },()->carried()==16,()->{
            var actual=server(()->player().inventoryMenu.getSlot(46+beforeExtra).getItem().isEmpty()&&player().inventoryMenu.getCarried().getCount()==16);
            addFirst("expansion-extra-authoritative",()->{},actual::isDone,()->check("extra-slot-server-pickup",(Boolean)actual.join()),3);
        },8);
        add("expansion-extra-slot-return",()->{var point=slotPoint(0,46+beforeExtra,windowKind("INVENTORY"));clickAt(point[0],point[1]);},
            ()->carried()==0,()->capture("expanded-slot-interaction"),8);
        add("expansion-close",InWorldGameplayHarness::closeWindows,()->true,()->{},3);
    }
    private static int extraSlots(Object p){return ((Number)call(p,"salts_inventory_update$getExtraSlotCount")).intValue();}
    private static AbstractContainerMenu serverMenu(){
        Object ps=call(ClassFor("com.salts_inventory_update.server.DesktopContainerSessions"),"sessions",player());
        Object session=((Map<?,?>)field(ps,"sessions")).get(activeSession.sessionId());
        return (AbstractContainerMenu)field(session,"menu");
    }
    private static void addCraftStack() {
        // A complete stack takes sixteen operations. An extra log must stay in the grid.
        add("table-stack-seed", () -> server(() -> {
            var menu = serverMenu();
            menu.getSlot(1).set(new ItemStack(Items.OAK_LOG, 17));
            menu.getSlot(9).set(new ItemStack(Items.BRICK));
            menu.broadcastFullState();
            return null;
        }), () -> taskDone() && currentSession().menu().getSlot(9).getItem().is(Items.BRICK), () -> {}, 6);
        add("table-held-brick", () -> clickSlot(9, left()),
                () -> carried() == 1 && currentSession().menu().getSlot(0).getItem().is(Items.OAK_PLANKS),
                () -> {}, 8);
        add("table-incompatible", () -> clickSlot(0, right()), () -> true, () -> {}, 10);
        checkCraftStack("table-incompatible", Items.BRICK, 1, 17);
        add("table-store-brick", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
        add("table-craft-stack", () -> clickSlot(0, right()),
                () -> carried() == 64 && currentSession().menu().getSlot(1).getItem().getCount() == 1,
                () -> capture("table-craft-stack"), 10);
        checkCraftStack("table-craft-stack", Items.OAK_PLANKS, 64, 1);
        add("table-full", () -> clickSlot(0, right()), () -> true, () -> {}, 10);
        checkCraftStack("table-full", Items.OAK_PLANKS, 64, 1);
        add("table-store-stack", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
    }

    private static void checkCraftStack(String label, net.minecraft.world.item.Item item, int count, int logs) {
        add(label + "-authority", () -> server(() -> {
            var cursor = player().inventoryMenu.getCarried();
            var menu = serverMenu();
            var input = menu.getSlot(1).getItem();
            return cursor.is(item) && cursor.getCount() == count && menu.getCarried().isEmpty()
                    && input.is(Items.OAK_LOG) && input.getCount() == logs
                    && menu.getSlot(0).getItem().is(Items.OAK_PLANKS);
        }), InWorldGameplayHarness::taskDone,
                () -> check(label + "-server", Boolean.TRUE.equals(task.join()) && carried() == count), 4);
    }

    private static void addCrafting(){
        add("crafting-seed",()->server(()->{
            var menu=serverMenu();for(int i:List.of(1,2,4,5))menu.getSlot(i).set(new ItemStack(Items.OAK_PLANKS,1));
            menu.broadcastFullState();return null;
        }),()->taskDone()&&currentSession().menu().getSlot(0).getItem().is(Items.CRAFTING_TABLE),()->capture("crafting-output"),8);
        add("crafting-take-result",()->clickSlot(0,left()),()->carried()==1,()->{
            var actual=server(()->{
                var menu=serverMenu();return player().inventoryMenu.getCarried().is(Items.CRAFTING_TABLE)
                    &&List.of(1,2,4,5).stream().allMatch(i->menu.getSlot(i).getItem().isEmpty());
            });
            addFirst("crafting-authoritative",()->{},actual::isDone,()->check("crafting-consumes-four-planks",(Boolean)actual.join()),3);
        },8);
        add("crafting-store-result",InWorldGameplayHarness::storeInPlayer,()->carried()==0,()->{},5);
    }
    private static void addSmelting(){
        add("furnace-seed",()->server(()->{
            Container c=(Container)serverLevel().getBlockEntity(origin);c.setItem(0,new ItemStack(Items.IRON_ORE,1));c.setItem(1,new ItemStack(Items.COAL,1));c.setChanged();return null;
        }),InWorldGameplayHarness::taskDone,()->{},5);
        add("furnace-completes-recipe",()->{},()->currentSession().menu().getSlot(2).getItem().is(Items.IRON_INGOT),
            ()->capture("furnace-output"),8);
        add("furnace-take-result",()->clickSlot(2,left()),()->carried()==1,()->{
            var actual=server(()->player().inventoryMenu.getCarried().is(Items.IRON_INGOT));
            addFirst("furnace-authoritative",()->{},actual::isDone,()->check("furnace-server-result",(Boolean)actual.join()),3);
        },6);
        add("furnace-store-result",InWorldGameplayHarness::storeInPlayer,()->carried()==0,()->{},5);
    }
    private static boolean isStagedClient() {
        // The hosted initializer already validates each scenario and stages its game directory.
        // A second scenario list here can silently omit the actual in-world exercise.
        return Boolean.parseBoolean(System.getenv("SIU_QA_STAGED_CLIENT"));
    }

    private static final class ComputerCraftProbe {
        static void schedule() {
            add("cc-survival", () -> server(() -> {
                command("gamemode survival @a");
                return null;
            }), () -> taskDone() && !infiniteItems(), () -> {}, 5);
            addContainer("cc-printer", "computercraft:printer", 0);
            addContainer("cc-disk", "computercraft:disk_drive", 0);
            terminal("cc-computer", "computer_normal", "ComputerScreen");
            terminal("cc-turtle", "turtle_advanced", "TurtleScreen");
        }

        static ItemStack stack(String name) {
            return new ItemStack((net.minecraft.world.item.Item) registryValue("ITEM", "minecraft:" + name));
        }

        static void media(String label) {
            boolean printer = label.equals("cc-printer");
            int slot = printer ? 1 : 0;
            add(label + "-pickup", () -> {
                var menu = activeSession.menu();
                if (printer) {
                    check("cc-printer-ink", menu.getSlot(0).getItem().is(stack("black_dye").getItem()));
                    check("cc-printer-paper", menu.getSlot(1).getItem().is(stack("paper").getItem()));
                } else {
                    check("cc-disk-media", menu.getSlot(0).getItem().is(stack("music_disc_13").getItem()));
                }
                clickSlot(slot, left());
            }, () -> carried() == 1 && !activeSession.menu().getSlot(slot).hasItem(), () -> {}, 5);
            if (printer) add("cc-printer-output", () -> clickSlot(7, left()), () -> true,
                    () -> check("cc-printer-reject-output", carried() == 1 && !activeSession.menu().getSlot(7).hasItem()), 8);
            add(label + "-return-item", () -> clickSlot(slot, left()),
                    () -> carried() == 0 && activeSession.menu().getSlot(slot).hasItem(), () -> {}, 5);
            add(label + "-verify", () -> server(() -> {
                var inventory = (Container)serverLevel(player()).getBlockEntity(origin);
                var item = inventory.getItem(slot);
                return item.getCount() == 1 && item.is(stack(printer ? "paper" : "music_disc_13").getItem())
                        && (!printer || inventory.getItem(7).isEmpty());
            }), InWorldGameplayHarness::taskDone, () -> check(label + "-restored", Boolean.TRUE.equals(task.join())), 3);
        }

        // CC updates only the computer in player.containerMenu. A typed token
        // echoed by the shell proves the client/server path in both directions.
        static void terminal(String label, String blockId, String screenClass) {
            add(label + "-place", () -> {
                closeWindows();
                server(() -> {
                    var p = player();
                    var level = serverLevel(p);
                    var block = (net.minecraft.world.level.block.Block) registryValue("BLOCK", "computercraft:" + blockId);
                    level.setBlock(origin, block.defaultBlockState(), 3);
                    block.setPlacedBy(level, origin, level.getBlockState(origin), p, new ItemStack(block.asItem()));
                    return null;
                });
            }, () -> taskDone() && mc.level.getBlockState(origin).getBlock() == registryValue("BLOCK", "computercraft:" + blockId),
                    () -> {}, 8);
            add(label + "-boot", () -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(origin),
                            net.minecraft.core.Direction.NORTH, origin, false)),
                () -> nativeScreen() != null && nativeScreen().getClass().getSimpleName().equals(screenClass)
                        && sessions().isEmpty() && terminalContains(">"), () -> {}, 6);
            add(label + "-type", () -> {
                for (char ch : "siuqa42".toCharArray()) call(nativeScreen(), "charTyped", ch, 0);
            }, () -> terminalContains("siuqa42"), () -> {
                check(label + "-echo", sessions().isEmpty() && (boolean)call(mc.player.containerMenu, "isOn"));
                capture(label);
            }, 6);
            if (blockId.startsWith("turtle")) {
                add("cc-turtle-slots", () -> server(() -> {
                    player().containerMenu.getSlot(0).set(new ItemStack(stack("paper").getItem(), 3));
                    player().containerMenu.broadcastChanges();
                    return null;
                }), () -> taskDone() && mc.player.containerMenu.getSlot(0).getItem().getCount() == 3, () -> {}, 6);
                add("cc-turtle-take", () -> click(0),
                        () -> mc.player.containerMenu.getCarried().getCount() == 3, () -> {}, 4);
                add("cc-turtle-put", () -> click(15),
                        () -> mc.player.containerMenu.getCarried().isEmpty() && mc.player.containerMenu.getSlot(15).hasItem(),
                        () -> {}, 6);
                add("cc-turtle-server", () -> server(() -> {
                    var menu = player().containerMenu;
                    return menu.slots.size() == 54 && !menu.getSlot(0).hasItem() && menu.getCarried().isEmpty()
                            && menu.getSlot(15).getItem().getCount() == 3 && menu.getSlot(15).getItem().is(stack("paper").getItem());
                }), InWorldGameplayHarness::taskDone, () -> check("cc-turtle-storage", Boolean.TRUE.equals(task.join())), 3);
            }
            add(label + "-dismiss", () -> call(nativeScreen(), "onClose"),
                    () -> nativeScreen() == null && mc.player.containerMenu == mc.player.inventoryMenu,
                    () -> check(label + "-return", sessions().isEmpty()), 6);
        }

        static boolean terminalContains(String text) {
            var terminal = call(mc.player.containerMenu, "getTerminal");
            int height = (int)call(terminal, "getHeight");
            for (int y = 0; y < height; y++)
                if (call(terminal, "getLine", y).toString().contains(text)) return true;
            return false;
        }

        static void click(int slotId) {
            var menuSlot = mc.player.containerMenu.getSlot(slotId);
            var screen = nativeScreen();
            double x = (int)call(screen, "getGuiLeft") + menuSlot.x + 8;
            double y = (int)call(screen, "getGuiTop") + menuSlot.y + 8;
            call(screen, "mouseMoved", x, y);
            call(screen, "mouseClicked", x, y, 0);
            call(screen, "mouseReleased", x, y, 0);
        }
    }

    private static final class AeNetworkProbe {
        private static net.minecraft.world.item.Item item(String id) {
            return (net.minecraft.world.item.Item) registryValue("ITEM", id);
        }

        static void radio() {
            addTankInventory("ae2-radio");
            for (var card : AeNetworkFixture.CARDS) {
                Runnable inventorySlot = () -> {
                    var point = slotPoint(0, card.index(), windowKind("INVENTORY"));
                    clickAt(point[0], point[1]);
                };
                add("ae2-radio-pickup-" + card.item(), inventorySlot, () -> carried() == 1
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 4);
                for (boolean install : new boolean[]{true, false}) {
                    String label = card.label(install);
                    add(label, () -> clickSlot(AeNetworkFixture.booster(currentSession().menu()).index, left()),
                            () -> carried() == (install ? 0 : 1) && !DesktopContainerClient.hasPendingSlotMutations()
                                    && card.matches(currentSession().menu(), item(card.id()), install),
                            () -> capture(label), 8);
                    if (!install) add(label + "-store", inventorySlot, () -> carried() == 0
                            && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 4);
                    add(label + "-server", () -> server(() -> {
                        var stack = player().getInventory().getItem(card.index());
                        return card.matches(serverMenu(), item(card.id()), install)
                                && (install ? stack.isEmpty() : stack.is(item(card.id())) && stack.getCount() == 1);
                    }), InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
                }
            }
        }

        static void linkStick() {
            Runnable inventory = () -> {
                var point = slotPoint(0, StickFixture.SOURCE, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            };
            add("ae2-stick-pick", () -> {
                StickFixture.APPLIED.inspect(mc, mc.player.getInventory().getItem(StickFixture.SOURCE), false);
                inventory.run();
            }, () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
            add("ae2-stick-linked", () -> clickSlot(StickFixture.input(currentSession().menu()).index, left()),
                    () -> !DesktopContainerClient.hasPendingSlotMutations() && carried() == 0
                            && StickFixture.APPLIED.linked(StickFixture.output(currentSession().menu()).getItem(), origin),
                    () -> capture("ae2-stick-linked"), 7);
            add("ae2-stick-take", () -> {
                var slot = StickFixture.output(currentSession().menu());
                StickFixture.APPLIED.inspect(mc, slot.getItem(), true);
                check("ae2-stick-tooltip", slot.getItem().is(item(StickFixture.ITEM)));
                clickSlot(slot.index, left());
            }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && StickFixture.APPLIED.linked((ItemStack) field(screen(), "sharedCarried"), origin), () -> {}, 6);
            add("ae2-stick-store", inventory, () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && carried() == 0 && StickFixture.APPLIED.linked(mc.player.getInventory().getItem(StickFixture.SOURCE), origin),
                    () -> {}, 6);
            add("ae2-stick-server", () -> server(() -> StickFixture.APPLIED.linked(player().getInventory().getItem(StickFixture.SOURCE), origin)
                    && !StickFixture.input(serverMenu()).hasItem() && !StickFixture.output(serverMenu()).hasItem()),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-stick-authority", Boolean.TRUE.equals(task.join())), 4);
        }

        static void stickOptions() {
            boolean fuzzy = VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
            add("ae2-stick-equip", () -> server(() -> {
                StickFixture.equip(player(), fuzzy);
                return true;
            }), () -> taskDone() && StickFixture.APPLIED.linked(mc.player.getMainHandItem(), origin), () -> {
                if (fuzzy) check("ae2-stick-fuzzy-search", Boolean.TRUE.equals(task.join()));
            }, 6);
            addStickOptions(StickFixture.APPLIED);
        }

        private static void nativeClick(int x, int y) {
            var view = nativeScreen();
            double px = (int) call(view, "getGuiLeft") + x;
            double py = (int) call(view, "getGuiTop") + y;
            mouseOn(view, "mouseClicked", px, py, left(), 0, 0);
            mouseOn(view, "mouseReleased", px, py, left(), 0, 0);
        }

        static void instrument(String name, String id) {
            add(name + "-seed", () -> server(() -> {
                player().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(item(id)));
                player().inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && mc.player.getMainHandItem().is(item(id)), () -> {}, 6);
            add(name, () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                    () -> AeNetworkFixture.nativeScreen(nativeScreen(), name), () -> {
                        check(name + "-native", sessions().isEmpty() && mc.player.containerMenu != mc.player.inventoryMenu);
                        capture(name);
                    }, 10);
            if (id.equals(AeNetworkFixture.ANALYSER) && !VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) {
                add("ae2-color", () -> nativeClick(207, 26), () -> AeNetworkFixture.nativeScreen(nativeScreen(), "ae2-color"),
                        () -> capture("ae2-color"), 5);
                add("ae2-color-return", () -> nativeClick(84, 75),
                        () -> AeNetworkFixture.nativeScreen(nativeScreen(), "ae2-color-return"), () -> capture("ae2-color-return"), 5);
            }
            add(name + "-close", () -> call(nativeScreen(), "onClose"),
                    () -> nativeScreen() == null && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 6);
            add(name + "-server", () -> server(() -> player().containerMenu == player().inventoryMenu),
                    InWorldGameplayHarness::taskDone, () -> check(name + "-closed", Boolean.TRUE.equals(task.join())), 3);
        }
    }

    private static final class AeFluxProbe {
        static void schedule() {
            AdvancedAeProbe.survival();
            addContainer("ae2-flux-provider", AeFluxFixture.PROVIDER, 0);
            add("ae2-flux-after-provider", () -> server(() -> {
                player().getInventory().setItem(12, ItemStack.EMPTY);
                player().inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(12).isEmpty(),
                    () -> check("ae2-flux-toolbox-closed", sessions().isEmpty() && nativeScreen() == null), 5);
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) settings();
            addItemIntegration("ae2-fe-cell", AeFluxFixture.PORTABLE);
            for (var disk : AeFluxFixture.disks()) frequency(disk);
        }

        static void provider() {
            add("ae2-flux-companion", () -> {}, () -> sessions().stream().anyMatch(s ->
                    s.menu().getClass().getName().equals("appeng.menu.me.networktool.NetworkToolMenu")),
                    () -> check("ae2-flux-toolbox", sessions().size() == 2), 7);
            addTankInventory("ae2-flux");
            add("ae2-flux-select-card", () -> {
                var point = slotPoint(0, 9, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
            add("ae2-flux-upgraded", () -> clickSlot(AeFluxFixture.upgrade(currentSession().menu()).index, left()),
                    () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                            && AeFluxFixture.upgrade(currentSession().menu()).getItem().is(AeNetworkProbe.item(AeFluxFixture.CARD)),
                    () -> capture("ae2-flux-upgraded"), 7);
            add("ae2-flux-upgrade-server", () -> server(() -> AeFluxFixture.upgrade(serverMenu()).getItem()
                    .is(AeNetworkProbe.item(AeFluxFixture.CARD)) && player().getInventory().getItem(9).isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-flux-upgrade-authority", Boolean.TRUE.equals(task.join())), 3);
        }

        private static void settings() {
            add("ae2-flux-place", () -> server(() -> {
                var block = (net.minecraft.world.level.block.Block) registryValue("BLOCK", AeFluxFixture.ACCESSOR);
                var level = serverLevel();
                level.setBlock(origin, block.defaultBlockState(), 3);
                block.setPlacedBy(level, origin, level.getBlockState(origin), player(), new ItemStack(block.asItem()));
                return null;
            }), () -> taskDone() && mc.level.getBlockState(origin).getBlock() == registryValue("BLOCK", AeFluxFixture.ACCESSOR),
                    () -> {}, 8);
            add("ae2-flux-accessor", () -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(origin),
                            net.minecraft.core.Direction.NORTH, origin, false)),
                    () -> nativeScreen() != null && nativeScreen().getClass().getName().equals(AeFluxFixture.ACCESSOR_SCREEN)
                            && sessions().isEmpty(), () -> capture("ae2-flux-accessor"), 8);
            for (boolean output : new boolean[]{false, true}) {
                String label = output ? "ae2-flux-output" : "ae2-flux-fast";
                add(label, () -> AeNetworkProbe.nativeClick(15, output ? 86 : 31),
                        () -> AeFluxFixture.configured(mc.player.containerMenu, output), () -> capture(label), 8);
                add(label + "-server", () -> server(() -> AeFluxFixture.stored(serverLevel().getBlockEntity(origin), output)),
                        InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
            }
            add("ae2-flux-close", () -> call(nativeScreen(), "onClose"),
                    () -> nativeScreen() == null && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 6);
        }

        private static void frequency(AeFluxFixture.Disk disk) {
            add(disk.name + "-seed", () -> server(() -> {
                player().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(AeNetworkProbe.item(disk.id)));
                player().inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && mc.player.getMainHandItem().is(AeNetworkProbe.item(disk.id)), () -> {}, 6);
            Runnable open = () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            add(disk.name, open, () -> disk.open(nativeScreen()) && sessions().isEmpty(), () -> capture(disk.name), 8);
            for (var setting : AeFluxFixture.DiskSetting.values()) {
                String label = disk.name + setting.suffix;
                add(label + "-edit", () -> setting.edit(nativeScreen(), (x, y) -> {
                    mouseOn(nativeScreen(), "mouseClicked", x, y, left(), 0, 0);
                    mouseOn(nativeScreen(), "mouseReleased", x, y, left(), 0, 0);
                }, VersionInfo.MINECRAFT_VERSION), () -> setting.reopened(nativeScreen()), () -> capture(label + "-edit"), 5);
                add(label + "-save", () -> call(nativeScreen(), "onClose"),
                        () -> nativeScreen() == null && setting.stored(mc.player.getMainHandItem()), () -> {}, 6);
                add(label + "-server", () -> server(() -> setting.stored(player().getMainHandItem())),
                        InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
                add(label + "-reopen", open, () -> setting.reopened(nativeScreen()), () -> capture(label + "-reopen"), 8);
            }
            add(disk.name + "-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 6);
        }
    }

    private static final class AdvancedAeProbe {
        static net.minecraft.client.gui.screens.Screen content() {
            return (net.minecraft.client.gui.screens.Screen) field(field(activeWindow, "apiState"), "content");
        }

        static void patternPages(String item) {
            for (int page : ExtendedAeFixture.pages(VersionInfo.MINECRAFT_VERSION)) {
                String label = "ae2-pattern-page-" + page;
                add(label, () -> ExtendedAeFixture.changePage(content(), item, (x, y) -> clickAt(x, y)),
                        () -> ExtendedAeFixture.page(currentSession().menu()) == page, () -> capture(label), 8);
                add(label + "-server", () -> server(() -> ExtendedAeFixture.page(serverMenu()) == page),
                        InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
            }
        }

        private static void flowPointer(int localX, int localY, int button) {
            double x = (int) call(content(), "getGuiLeft") + localX;
            double y = (int) call(content(), "getGuiTop") + localY;
            hudPointerAt(x, y);
            call(screen(), "mouseMoved", x, y);
            if (button >= 0) {
                mouse("mouseClicked", x, y, button, 0, 0);
                mouse("mouseReleased", x, y, button, 0, 0);
            }
        }

        static void flowHistory() {
            add("ae2-flow-stock", () -> server(() -> {
                AePartFixture.insertFlow(mc.getSingleplayerServer(), origin, Items.COPPER_INGOT);
                return null;
            }), () -> taskDone() && AePartFixture.flowListed(content(), Items.COPPER_INGOT), () -> {}, 4);
            add("ae2-flow-list", () -> flowPointer(30, 31, -1), () -> AePartFixture.flowListed(content(), Items.COPPER_INGOT),
                    () -> capture("ae2-flow-list"), 5);
            add("ae2-flow-details", () -> flowPointer(30, 31, left()), () -> AePartFixture.flowDetailed(content()), () -> {
                check("ae2-flow-history", sessions().size() == 1 && AePartFixture.flowDetailed(content()));
                var controls = (List<?>) field(field(activeWindow, "apiState"), "managerControls");
                int bannerEnd = (int) call(content(), "getGuiLeft") + 190;
                check("ae2-flow-banner", !controls.isEmpty() && controls.stream().map(DesktopControlState.class::cast)
                        .map(DesktopControlState::bounds).allMatch(rect -> rect.x() >= bannerEnd));
                capture("ae2-flow-details");
            }, 6);
            add("ae2-flow-estimates", () -> flowPointer(176, 162, -1), () -> AePartFixture.flowDetailed(content()),
                    () -> capture("ae2-flow-estimates"), 5);
            add("ae2-flow-return", () -> {
                flowPointer(30, 31, 3);
                server(() -> {
                    AePartFixture.insertFlow(mc.getSingleplayerServer(), origin, Items.IRON_INGOT);
                    return null;
                });
            }, () -> taskDone() && AePartFixture.flowListed(content(), Items.IRON_INGOT),
                    () -> capture("ae2-flow-return"), 5);
            add("ae2-flow-forward", () -> flowPointer(30, 31, 4), () -> AePartFixture.flowDetailed(content()),
                    () -> capture("ae2-flow-forward"), 5);
            add("ae2-flow-resume-list", () -> flowPointer(30, 31, 3), () -> AePartFixture.flowListVisible(content()),
                    () -> check("ae2-flow-one-session", sessions().size() == 1), 5);
        }

        static void wirelessActions(String source, String item) {
            if (item.equals(AeRequesterFixture.TERMINAL)) {
                requesterNumbers("ae2-request-enter", true, RequestState.SUBMITTED, RequestState.EDITED);
                requesterToggle("ae2-request-terminal-active", RequestState.EDITED, RequestState.ACTIVE);
            }
            if (item.equals(AeRequesterFixture.WIRELESS))
                requesterToggle("ae2-request-wireless-disabled", RequestState.ACTIVE, RequestState.EDITED);
            if (item.equals(AeCardFixture.ITEM)) {
                for (var action : AeCardFixture.steps(source)) {
                    add(action.label, () -> action.press(content(), (x, y) -> clickAt(x, y)),
                            () -> showingContent() && action.ready(content()), () -> {
                        check(action.label + "-single-session", sessions().size() == 1);
                        if (action == AeCardFixture.Step.PICK_AMOUNT) {
                            Object body = call(content(), "desktopContentBounds");
                            int bottom = (int) call(body, "getY") + (int) call(body, "getHeight");
                            var buttons = content().children().stream().filter(
                                    net.minecraft.client.gui.components.AbstractWidget.class::isInstance)
                                    .map(net.minecraft.client.gui.components.AbstractWidget.class::cast)
                                    .filter(button -> button.getClass().getSimpleName().equals("AmountButton")).toList();
                            check("ae2-card-picker-footer", buttons.size() == 6 && buttons.stream()
                                    .allMatch(button -> button.getY() + button.getHeight() <= bottom - 4));
                        }
                        capture(action.label);
                    }, 12);
                    boolean legacy = VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
                    for (var edit : AeCardFixture.edits(action, legacy)) {
                        add(edit.label, () -> {
                            double x = (int) call(content(), "getGuiLeft") + edit.x(legacy);
                            double y = (int) call(content(), "getGuiTop") + edit.y(legacy);
                            check(edit.label + "-hit", call(screen(), "windowAt", x, y) == activeWindow);
                            hudPointerAt(x, y);
                            call(screen(), "mouseMoved", x, y);
                            mouse("mouseClicked", x, y, edit.button, 0, 0);
                            mouse("mouseReleased", x, y, edit.button, 0, 0);
                        }, () -> edit.visible(content()), () -> {
                            check(edit.label + "-single-session", sessions().size() == 1 && carried() == 0);
                            capture(edit.label);
                        }, 8);
                        add(edit.label + "-server", () -> server(() -> edit.stored(serverMenu())),
                                InWorldGameplayHarness::taskDone,
                                () -> check(edit.label + "-authority", Boolean.TRUE.equals(task.join())), 3);
                    }
                }
                return;
            }
            if (item.equals(UniversalTerminalFixture.ITEM)) {
                // WTLib and ExtendedAE register the same access hotkey. Check
                // both adjacent buttons while both cards are actually installed.
                for (var mode : UniversalTerminalFixture.Switch.installed(VersionInfo.MINECRAFT_VERSION.equals("26.1.2"))) {
                    boolean panel = VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
                    if (panel) add(mode.label + "-panel",
                            () -> UniversalTerminalFixture.openPanel(content(), (x, y) -> clickAt(x, y)),
                            () -> UniversalTerminalFixture.panelVisible(content()), () -> capture(mode.label + "-panel"), 5);
                    add(mode.label, () -> mode.select(content(), (x, y) -> {
                        boolean modern = VersionInfo.MINECRAFT_VERSION.startsWith("26.");
                        if (modern) check(mode.label + "-panel-fit", UniversalTerminalFixture.panelFits(content()));
                        if (panel || modern) check(mode.label + "-panel-hit",
                                call(screen(), "windowAt", x.doubleValue(), y.doubleValue()) == activeWindow);
                        clickAt(x, y);
                    }),
                            () -> showingContent() && mode.ready(content(), mc.player.getMainHandItem()), () -> {
                        check(mode.label + "-single-session", sessions().size() == 1);
                        capture(mode.label);
                    }, 12);
                    add(mode.label + "-server", () -> server(() ->
                                    player().getMainHandItem().getItem() == registryValue("ITEM", item)
                                    && mode.selected(player().getMainHandItem())),
                            InWorldGameplayHarness::taskDone,
                            () -> check(mode.label + "-authority", Boolean.TRUE.equals(task.join())), 3);
                }
                return;
            }
            if (VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                    && (item.equals(WirelessTerminalFixture.CRAFTING) || item.equals(WirelessTerminalFixture.ENCODING))) {
                String label = item.equals(WirelessTerminalFixture.CRAFTING) ? "ae2-jei-craft" : "ae2-jei-pattern";
                add(label + "-initial-focus", () -> {}, () -> true, () ->
                        check(label + "-first-target", field(screen(), "lastFocusedJeiTransferTargetWindow") == activeWindow
                                && Boolean.TRUE.equals(call(screen(), "isJeiTransferTargetCandidateWindow", activeWindow))), 1);
            }
            if (item.equals(WirelessTerminalFixture.CRAFTING) || item.equals(WirelessTerminalFixture.OMNI))
                wirelessStock(item.equals(WirelessTerminalFixture.OMNI));
            for (var action : WirelessTerminalFixture.actions(item, AE_FABRIC)) {
                add(action.label(), () -> action.press(content(), (x, y) -> clickAt(x, y)),
                        () -> showingContent() && action.ready(content(), currentSession().menu()),
                        () -> capture(action.label()), 12);
                if (action.extendedCrafting())
                    add(action.label() + "-server", () -> server(() -> action.selected(serverMenu())),
                            InWorldGameplayHarness::taskDone,
                            () -> check(action.label() + "-authority", Boolean.TRUE.equals(task.join())), 3);
                if (action.expandedProcessing(SCENARIO.equals("aeaddons") && VersionInfo.MINECRAFT_VERSION.equals("1.20.1"))) patternAmounts();
            }
            if (AE_FABRIC || !WirelessTerminalFixture.hasCraftingTree(VersionInfo.MINECRAFT_VERSION)) return;
            if (item.equals(WirelessTerminalFixture.CRAFTING)) {
                if (VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) jeiTransfer(true);
                craftingTree();
            } else if (item.equals(WirelessTerminalFixture.ENCODING) && VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) {
                jeiTransfer(false);
            }
        }

        static void gigaPages() {
            for (var turn : GigaProviderFixture.TURNS) {
                add(turn.label(), () -> turn.press(content(), (x, y) -> clickAt(x, y)),
                        () -> turn.ready(content(), currentSession().menu()), () -> {
                    int x = (int) call(content(), "getGuiLeft"), y = (int) call(content(), "getGuiTop");
                    var slots = GigaProviderFixture.slots(currentSession().menu());
                    boolean all = true;
                    for (int i = turn.to() * 72; i < (turn.to() + 1) * 72; i++) {
                        var slot = slots[i];
                        all &= call(content(), "desktopSlotAt", x + slot.x + 8d, y + slot.y + 8d) == slot;
                    }
                    check(turn.label() + "-hit-grid", all);
                    capture(turn.label());
                }, 10);
                add(turn.label() + "-server", () -> server(() -> turn.page(serverMenu())),
                        InWorldGameplayHarness::taskDone, () -> check(turn.label() + "-authority", Boolean.TRUE.equals(task.join())), 3);
            }
        }

        static net.minecraft.client.gui.components.AbstractWidget widget(String name) {
            var controls = (Map<?, ?>) field(field(content(), "widgets"), "widgets");
            return (net.minecraft.client.gui.components.AbstractWidget) controls.get(name);
        }

        static boolean ironGrid(AbstractContainerMenu menu, boolean crafting, boolean filled) {
            var grid = (net.minecraft.world.inventory.Slot[]) (crafting ? field(menu, "craftingSlots")
                    : call(menu, "getCraftingGridSlots"));
            return grid.length == 9 && Arrays.stream(grid).allMatch(slot -> filled
                    ? slot.getItem().is(Items.IRON_INGOT) && slot.getItem().getCount() == 1 : !slot.hasItem());
        }

        static void jeiTransfer(boolean crafting) {
            String label = crafting ? "ae2-jei-craft" : "ae2-jei-pattern";
            int[] position = new int[2];
            add(label + "-open", () -> {
                InventoryDesktopScreen.openOrToggleJei(mc);
                position[0] = number(activeWindow, "x");
                position[1] = number(activeWindow, "y");
                var access = com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
                access.setFilterText("");
                Object window = windowKind("JEI");
                call(screen(), "enterJeiRecipeView", window, access.entryForItemStack(new ItemStack(Items.IRON_BLOCK)),
                        com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode.RECIPES);
            }, () -> windowKind("JEI") != null && ironGrid(currentSession().menu(), crafting, false), () -> {}, 10);
            var point = new double[2];
            add(label + "-hover", () -> {
                Object window = windowKind("JEI");
                var target = call(screen(), "visibleWindowBounds", activeWindow);
                var browser = call(screen(), "visibleWindowBounds", window);
                boolean clear = Boolean.FALSE.equals(call(target, "intersectsWithGap", browser, 0));
                record(label + "-tab-clearance", clear ? "PASS" : "FAIL", "terminal=" + target + ", browser=" + browser
                        + ", default=" + field(activeWindow, "allowRecipePlacement") + "/" + field(window, "allowRecipePlacement")
                        + ", pin=" + field(activeWindow, "pinMode") + "/" + field(window, "pinMode")
                        + ", remembered=" + (field(screen(), "lastFocusedJeiTransferTargetWindow") == activeWindow)
                        + ", windows=" + ((List<?>) field(screen(), "windows")).size());
                check(label + "-stable", position[0] == number(activeWindow, "x") && position[1] == number(activeWindow, "y"));
                // Raise the terminal. The + button must still belong to the browser.
                clickAt(position[0] + 25, position[1] + 5);
                Object category = call(screen(), "selectedRecipeBrowserCategory", window);
                var access = com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
                for (Object placement : (List<?>) call(screen(), "visibleJeiRecipePlacements", window, category)) {
                    var recipe = (com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe) call(placement, "recipe");
                    var plan = access.recipeTransferPlan(recipe, currentSession().menu());
                    if (plan == null || plan.nativeAction() == null || !plan.nativeAction().enabled()) continue;
                    var rect = call(screen(), "jeiRecipeTransferButtonRect", placement, plan);
                    double x = ((Number) call(rect, "x")).doubleValue() + ((Number) call(rect, "width")).doubleValue() / 2;
                    double y = ((Number) call(rect, "y")).doubleValue() + ((Number) call(rect, "height")).doubleValue() / 2;
                    Object hit = call(screen(), "jeiRecipeTransferButtonAt", window, x, y);
                    if (hit == null || !Boolean.TRUE.equals(call(call(hit, "availability"), "craftable"))) continue;
                    check(label + "-target", call(call(hit, "target"), "menu") == currentSession().menu());
                    check(label + "-browser-hit", call(screen(), "windowAt", x, y) == window);
                    check(label + "-tooltip", !plan.nativeAction().tooltip().get().isEmpty());
                    point[0] = x;
                    point[1] = y;
                    hudPointerAt(x, y);
                    call(screen(), "mouseMoved", x, y);
                    return;
                }
                throw new IllegalStateException("No AE2 JEI transfer button for nine iron ingots on " + currentSession().menu());
            }, () -> ironGrid(currentSession().menu(), crafting, false), () -> capture(label + "-hover"), 9);
            add(label, () -> clickAt(point[0], point[1]), () -> ironGrid(currentSession().menu(), crafting, true),
                    () -> capture(label), 12);
            // Crafting withdraws nine real items. Encoding copies the same recipe
            // to ghost slots without removing anything from network storage.
            jeiAuthority(label, crafting, true);
            add(label + "-close", () -> InventoryDesktopScreen.openOrToggleJei(mc),
                    () -> windowKind("JEI") == null, () -> {}, 4);
            if (crafting) {
                add("ae2-jei-clear", () -> {
                    var clear = widget("clearCraftingGrid");
                    clickAt(clear.getX() + 4, clear.getY() + 4);
                }, () -> ironGrid(currentSession().menu(), true, false) && wirelessState(false), () -> {}, 10);
                jeiAuthority("ae2-jei-clear", true, false);
            }
        }

        static void jeiAuthority(String label, boolean crafting, boolean filled) {
            int stock = WirelessTerminalFixture.STOCK - (crafting && filled ? 9 : 0);
            add(label + "-server", () -> server(() -> ironGrid(serverMenu(), crafting, filled)
                            && player().inventoryMenu.getCarried().isEmpty()
                            && WirelessTerminalFixture.serverStock(mc.getSingleplayerServer(), origin, stock)),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
        }

        static boolean showingContent() {
            // Some buttons replace the server menu. Local subviews keep the same session.
            if (sessions().isEmpty()) return false;
            activeSession = sessions().get(sessions().size() - 1);
            activeWindow = windowSession(activeSession.sessionId());
            return activeWindow != null && field(activeWindow, "apiState") != null && content() != null;
        }

        static void craftingTree() {
            var tree = new AeCraftingTreeFixture();
            add("ae2-tree-pattern", () -> server(() -> {
                AeCraftingTreeFixture.prepare(mc.getSingleplayerServer(), origin, VersionInfo.MINECRAFT_VERSION);
                return null;
            }), () -> taskDone() && AeCraftingTreeFixture.recipe((List<?>) call(content(), "desktopSlots")) != null, () -> {}, 6);
            add(AeCraftingTreeFixture.AMOUNT, () -> {
                var cell = AeCraftingTreeFixture.recipe((List<?>) call(content(), "desktopSlots"));
                clickAt((int) call(content(), "getGuiLeft") + cell.x + 8, (int) call(content(), "getGuiTop") + cell.y + 8);
            }, () -> showingContent() && content().getClass().getSimpleName().equals("CraftAmountScreen"),
                    () -> capture(AeCraftingTreeFixture.AMOUNT), 10);
            for (var action : AeCraftingTreeFixture.ACTIONS) {
                add(action.label(), () -> action.press(content(), (x, y) -> clickAt(x, y)),
                        () -> showingContent() && tree.ready(action, content(), currentSession().menu()),
                        () -> {
                            if (action.screen().equals("SettingScreen"))
                                check("ae2-tree-settings-tab", call(widget("back"), "getStyle").toString().equals("BOX"));
                            capture(action.label());
                        }, 12);
            }
            add("ae2-tree-stock", () -> server(() -> WirelessTerminalFixture.serverStock(mc.getSingleplayerServer(),
                            origin, WirelessTerminalFixture.STOCK) && serverMenu().getClass().getSimpleName().equals("CraftConfirmMenu")),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-tree-authority", Boolean.TRUE.equals(task.join())), 3);
        }

        static void patternAmounts() {
            add("ae2-expanded-inputs", () -> server(() -> {
                PatternAmount.seed(serverMenu());
                return null;
            }), () -> taskDone() && PatternAmount.initial(currentSession().menu()), () -> {}, 5);
            for (var amount : PatternAmount.values()) {
                add(amount.label, () -> amount.press(content(), (x, y) -> clickAt(x, y)),
                        () -> amount.matches(currentSession().menu()), () -> capture(amount.label), 8);
                add(amount.label + "-server", () -> server(() -> amount.matches(serverMenu())),
                        InWorldGameplayHarness::taskDone, () -> check(amount.label + "-authority", Boolean.TRUE.equals(task.join())), 3);
            }
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) return;
            add("ae2-expanded-name", () -> AePatternNameFixture.open(currentSession().menu(), slot -> {
                int x = (int) call(content(), "getGuiLeft") + slot.x + 8;
                int y = (int) call(content(), "getGuiTop") + slot.y + 8;
                if (call(content(), "desktopSlotAt", (double) x, (double) y) != slot)
                    throw new IllegalStateException("Processing input center does not hit its own slot");
                if (!Boolean.TRUE.equals(call(currentSession().menu(), "canModifyAmountForSlot", slot)))
                    throw new IllegalStateException("AE2 rejected the editable processing input");
                mouse("mouseClicked", x, y, 2, 0, 0);
                mouse("mouseReleased", x, y, 2, 0, 0);
                if (!AePatternNameFixture.editing(content()))
                    throw new IllegalStateException("Ctrl + pick-block left " + content().getClass().getName()
                            + " active at " + x + "," + y + " over slot " + slot.index);
            }), () -> showingContent() && AePatternNameFixture.editing(content()), () -> capture("ae2-expanded-name"), 8);
            add("ae2-expanded-edit", () -> AePatternNameFixture.edit(content()),
                    () -> true, () -> capture("ae2-expanded-edit"), 6);
            add("ae2-expanded-rename", () -> AePatternNameFixture.confirm(content(), (x, y) -> clickAt(x, y)),
                    () -> showingContent() && !AePatternNameFixture.editing(content())
                            && AePatternNameFixture.renamed(currentSession().menu()), () -> capture("ae2-expanded-rename"), 8);
            add("ae2-expanded-rename-server", () -> server(() -> AePatternNameFixture.renamed(serverMenu())),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-expanded-rename-authority", Boolean.TRUE.equals(task.join())), 3);
        }

        static void voidMode() {
            add("ae2-void-matter", () -> ExtendedAeFixture.selectMatterBalls(content(), (x, y) -> clickAt(x, y)),
                    () -> ExtendedAeFixture.matterBalls(currentSession().menu()), () -> capture("ae2-void-matter"), 8);
            add("ae2-void-server", () -> server(() -> ExtendedAeFixture.matterBalls(serverMenu())),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-void-authority", Boolean.TRUE.equals(task.join())), 3);
        }

        static net.minecraft.world.inventory.Slot wirelessCell() {
            return WirelessTerminalFixture.firstCell((List<?>) call(content(), "desktopSlots"));
        }

        static boolean wirelessState(boolean withdrawn) {
            return !DesktopContainerClient.hasPendingSlotMutations()
                    && WirelessTerminalFixture.transferState(wirelessCell(), (ItemStack) field(screen(), "sharedCarried"), withdrawn);
        }

        private static void aeSlotClick(Slot slot) {
            clickAt((int) call(content(), "getGuiLeft") + slot.x + 8,
                    (int) call(content(), "getGuiTop") + slot.y + 8);
        }

        static void requester() {
            addContainer("ae2-requester", AeRequesterFixture.BLOCK, 0);
            addItemIntegration("ae2-part-requester_terminal", AeRequesterFixture.TERMINAL);
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1"))
                addItemIntegration("ae2-wireless_requester_terminal", AeRequesterFixture.WIRELESS);
            add("ae2-request-reset", () -> server(() -> {
                AeRequesterFixture.remove(mc.getSingleplayerServer(), origin);
                return null;
            }), InWorldGameplayHarness::taskDone, () -> {}, 5);
        }

        static void requesterAuthority(String label, RequestState expected) {
            add(label + "-server", () -> server(() -> expected.stored(mc.getSingleplayerServer(), player(), origin,
                    VersionInfo.MINECRAFT_VERSION)), InWorldGameplayHarness::taskDone,
                    () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 4);
        }

        static void requesterToggle(String label, RequestState before, RequestState after) {
            add(label + "-row", () -> {}, () -> before.shown(content()), () -> {}, 6);
            add(label, () -> AeRequesterFixture.toggle(content(), InWorldGameplayHarness::clickAt),
                    () -> after.shown(content()), () -> capture(label), 8);
            requesterAuthority(label, after);
        }

        static void requesterNumbers(String label, boolean terminal, RequestState before, RequestState after) {
            add(label + "-row", () -> {}, () -> before.shown(content()), () -> {}, 6);
            add(label, () -> AeRequesterFixture.edit(content(), screen(), InWorldGameplayHarness::clickAt,
                    VersionInfo.MINECRAFT_VERSION, terminal), () -> after.shown(content()), () -> capture(label), 8);
            requesterAuthority(label, after);
        }

        static void requesterTemplate() {
            addTankInventory("ae2-request");
            requesterToggle("ae2-request-disabled", RequestState.EMPTY, RequestState.DISABLED);
            Runnable source = () -> {
                var point = slotPoint(0, AeRequesterFixture.SOURCE, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            };
            add("ae2-request-pick", source, () -> carried() == 3 && !DesktopContainerClient.hasPendingSlotMutations(),
                    () -> {}, 6);
            add("ae2-request-template", () -> aeSlotClick(AeRequesterFixture.ghost(
                    (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) content(), true)),
                    () -> RequestState.TEMPLATE.shown(content()) && carried() == 3,
                    () -> capture("ae2-request-template"), 8);
            add("ae2-request-return", source, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(),
                    () -> {}, 5);
            requesterAuthority("ae2-request-template", RequestState.TEMPLATE);
            requesterNumbers("ae2-request-submit", false, RequestState.TEMPLATE, RequestState.SUBMITTED);
        }

        static void arcaneActions(String id) {
            if (id.equals(AeArcaneFixture.TERMINAL)) {
                addTankInventory("ae2-arcane-recipe");
                Runnable inventory = () -> {
                    var point = slotPoint(0, AeArcaneFixture.PLAYER_SLOT, windowKind("INVENTORY"));
                    clickAt(point[0], point[1]);
                };
                add("ae2-arcane-pick", inventory, () -> carried() == 1
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
                add("ae2-arcane-recipe", () -> aeSlotClick(AeArcaneFixture.grid(currentSession().menu())),
                        () -> AeArcaneFixture.craftable(currentSession().menu()) && carried() == 0,
                        () -> capture("ae2-arcane-recipe"), 8);
                add("ae2-arcane-result", () -> aeSlotClick(AeArcaneFixture.result(currentSession().menu())),
                        () -> AeArcaneFixture.planks((ItemStack) field(screen(), "sharedCarried")),
                        () -> capture("ae2-arcane-result"), 8);
                add("ae2-arcane-deposit", inventory, () -> carried() == 0
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
                add("ae2-arcane-server", () -> server(() -> AeArcaneFixture.crafted(player(), serverMenu())),
                        InWorldGameplayHarness::taskDone, () -> check("ae2-arcane-craft-authority", Boolean.TRUE.equals(task.join())), 4);
            }
            if (id.equals(AeArcaneFixture.INSCRIBER) || id.equals(AeArcaneFixture.EMITTER)) {
                var edit = new AeArcaneFixture.Edit(id);
                add(edit.label, () -> edit.press((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
                        content(), InWorldGameplayHarness::clickAt), () -> edit.changed(currentSession().menu()),
                        () -> capture(edit.label), 8);
                add(edit.label + "-server", () -> server(() -> edit.changed(serverMenu())), InWorldGameplayHarness::taskDone,
                        () -> check(edit.label + "-authority", Boolean.TRUE.equals(task.join())), 4);
            }
        }

        static void keyCatalog(String label, String item) {
            add(label + "-stock", () -> {}, () -> AeKeyFixture.listed(wirelessCell(), item),
                    () -> {
                        check(label + "-key", sessions().size() == 1 && carried() == 0);
                        if (item.equals(AeKeyFixture.SOURCE)) {
                            var title = (net.minecraft.network.chat.Component) call(content(), "desktopManagementTitle");
                            var cell = new ItemStack(AeNetworkProbe.item(item));
                            check(label + "-title", title.getString().equals(cell.getHoverName().getString()));
                            String key = net.minecraft.locale.Language.getInstance().has("ars_nouveau.category.source")
                                    ? "ars_nouveau.category.source" : "ars_nouveau.section.source";
                            String name = net.minecraft.network.chat.Component.translatable(key).getString();
                            check(label + "-localized", !name.equals(key) && AeKeyFixture.sourceName().equals(name));
                        }
                    }, 8);
            add(label + "-hover", () -> {
                var cell = wirelessCell();
                double x = (int) call(content(), "getGuiLeft") + cell.x + 8;
                double y = (int) call(content(), "getGuiTop") + cell.y + 8;
                hudPointerAt(x, y);
                call(screen(), "mouseMoved", x, y);
            }, () -> AeKeyFixture.listed(wirelessCell(), item), () -> capture(label + "-hover"), 8);
            add(label + "-server", () -> server(() -> AeKeyFixture.stored(mc.getSingleplayerServer(), player(), origin, item)),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
        }

        static void wirelessStock(boolean portable) {
            String prefix = portable ? "ae2-omni-" : "ae2-wt-";
            add(prefix + "stock", () -> {}, () -> wirelessState(false), () -> {}, 5);
            for (boolean withdrawn : List.of(true, false)) {
                String label = prefix + (withdrawn ? "withdraw" : "deposit");
                add(label, () -> {
                    var cell = wirelessCell();
                    clickAt((int) call(content(), "getGuiLeft") + cell.x + 8, (int) call(content(), "getGuiTop") + cell.y + 8);
                }, () -> wirelessState(withdrawn), () -> capture(label), 10);
                add(label + "-authority", () -> server(() -> {
                    var held = player().inventoryMenu.getCarried();
                    int expected = withdrawn ? 0 : WirelessTerminalFixture.STOCK;
                    return (withdrawn ? held.is(Items.IRON_INGOT) && held.getCount() == WirelessTerminalFixture.STOCK
                            : held.isEmpty()) && (portable ? WirelessTerminalFixture.portableStock(player().getMainHandItem(), expected)
                            : WirelessTerminalFixture.serverStock(mc.getSingleplayerServer(), origin, expected));
                }), InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
            }
        }

        static void workArea() {
            add("ae2-work-area", () -> {
                check("ae2-work-centered", ExtendedAeFixture.offset(currentSession().menu(), 0));
                ExtendedAeFixture.openArea(content(), (x, y) -> clickAt(x, y));
            }, () -> ExtendedAeFixture.editing(content()), () -> capture("ae2-work-area"), 10);
            checkHeader("ae2-work-area");
            add("ae2-work-offset", () -> ExtendedAeFixture.incrementX(content(), (x, y) -> clickAt(x, y)),
                    () -> ExtendedAeFixture.offset(currentSession().menu(), 1), () -> capture("ae2-work-offset"), 8);
            add("ae2-work-authority", () -> server(() -> ExtendedAeFixture.offset(serverMenu(), 1)
                    && ExtendedAeFixture.offset(serverLevel(player()).getBlockEntity(origin), 1)),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-work-authority", Boolean.TRUE.equals(task.join())), 3);
            add("ae2-work-return", () -> ExtendedAeFixture.back(content(), (x, y) -> clickAt(x, y)),
                    () -> content().getClass().getSimpleName().equals("GuiVacuumInterface")
                            && ExtendedAeFixture.offset(currentSession().menu(), 1), () -> capture("ae2-work-return"), 10);
        }

        static void checkHeader(String label) {
            switch (label) {
                case "ae2-arcane_assembler", "ae2-wireless_arcane_terminal", "ae2-wireless_essentia_terminal",
                     "ae2-essentia", "ae2-part-arcane_terminal", "ae2-part-arcane_inscriber",
                     "ae2-part-essentia_import_bus", "ae2-part-essentia_export_bus", "ae2-part-essentia_storage_bus",
                     "ae2-part-essentia_level_emitter", "ae2-part-essentia_terminal",
                     "ae2-adv_pattern_provider", "ae2-small_adv_pattern_provider", "ae2-ex_interface",
                     "ae2-exp_pattern_provider", "ae2-mega_pattern_provider", "ae2-giga_pattern_provider", "ae2-portable_cell_workbench",
                     "ae2-work-area", "ae2-adv_pattern_encoder", "ae2-wireless_quantum_crafter_terminal",
                     "ae2-void_cell", "ae2-quantum_armor_config", "ae2-quantum_armor_style_config",
                     "ae2-part-precise_storage_bus", "ae2-part-threshold_level_emitter",
                     "ae2-part-active_formation_plane", "ae2-part-smart_annihilation_plane",
                     "ae2-part-ex_pattern_access_part", "ae2-wireless_ex_pat",
                     "ae2-part-flow_terminal", "ae2-part-flow_monitor", "ae2-part-flow_level_emitter",
                     "ae2-oversize_interface", "ae2-ex_pattern_provider", "ae2-ex_molecular_assembler",
                     "ae2-wireless_connect" -> add(label + "-header", () -> {}, () -> true, () -> {
                    Object state = field(activeWindow, "apiState");
                    Object content = field(state, "content");
                    var title = (net.minecraft.network.chat.Component) call(content, "desktopManagementTitle");
                    int expected = mc.font.width(title);
                    check(label + "-full-title", expected > 0 && number(content, "desktopRenderedTitleWidth") == expected);
                    if (label.startsWith("ae2-part-essentia_") && !label.endsWith("_level_emitter")) {
                        String key = "gui.ae2.DesktopWindow." + label.substring("ae2-part-".length());
                        check(label + "-essentia-name", net.minecraft.locale.Language.getInstance().has(key)
                                && title.getString().equals(net.minecraft.network.chat.Component.translatable(key).getString()));
                    }
                    var controls = (List<?>) field(state, "managerControls");
                    Object origin = call(content, "desktopManagementTitlePosition");
                    int bottom = (int) call(content, "getGuiTop") + (int) call(origin, "getY") + 9;
                    int right = (int) call(content, "getGuiLeft") + (int) call(origin, "getX") + expected;
                    check(label + "-title-clearance", !controls.isEmpty() && controls.stream()
                            .map(DesktopControlState.class::cast).map(DesktopControlState::bounds)
                            .allMatch(rect -> rect.y() >= bottom || rect.x() >= right));
                    if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1") && (label.equals("ae2-wireless_ex_pat")
                            || label.equals("ae2-part-ex_pattern_access_part"))) {
                        // The original 1.20.1 skin draws two filter icons left of the search widgets.
                        int x = (int) call(content, "getGuiLeft") + 21;
                        int y = (int) call(content, "getGuiTop") + 25;
                        check(label + "-filter-clearance", !controls.isEmpty() && controls.stream()
                                .map(DesktopControlState.class::cast).map(DesktopControlState::bounds)
                                .allMatch(rect -> rect.x() + rect.width() <= x || rect.x() >= x + 76
                                        || rect.y() + rect.height() <= y || rect.y() >= y + 25));
                    }
                    if (label.equals("ae2-wireless_quantum_crafter_terminal")) {
                        var search = (net.minecraft.client.gui.components.EditBox) field(content, "searchField");
                        int listY = (int) call(content, "getGuiTop") + 17;
                        int rows = number(content, "visibleRows");
                        check(label + "-search", search.visible && search.getWidth() > 120
                                && search.getY() >= bottom && search.getY() + search.getHeight() <= listY);
                        check(label + "-rows", rows == 4 && listY + rows * 18 + 4
                                <= number(activeWindow, "y") + number(activeWindow, "height"));
                    }
                }, 3);
            }
        }

        static void schedule() {
            add("ae2-reaction-seed", () -> server(() -> {
                command("gamemode survival @a");
                player().getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && !infiniteItems() && mc.player.inventoryMenu.getSlot(9).getItem().is(Items.WATER_BUCKET),
                    () -> check("ae2-reaction-survival", !infiniteItems() && mc.player.getMainHandItem().isEmpty()), 8);
            addContainer("ae2-reaction-action", "advanced_ae:reaction_chamber", 0);
            requester();
            boolean legacy = VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
            if (legacy) {
                addItemIntegration("ae2-adv_pattern_encoder", "advanced_ae:adv_pattern_encoder");
                addItemIntegration("ae2-pattern_modifier", "expatternprovider:pattern_modifier");
            } else {
                for (String tool : List.of("config_modifier", "pattern_modifier", "void_cell"))
                    addItemIntegration("ae2-" + tool, "extendedae:" + tool);
                addItemIntegration("ae2-adv_pattern_encoder", "advanced_ae:adv_pattern_encoder");
                if (VersionInfo.MINECRAFT_VERSION.equals("1.21.1"))
                    addItemIntegration("ae2-portable_cell_workbench", "megacells:portable_cell_workbench");
            }
            terminalsAndParts();
            armor();
        }

        static void terminalsAndParts() {
            for (String item : WirelessTerminalFixture.items(VersionInfo.MINECRAFT_VERSION, AE_FABRIC)) {
                addItemIntegration("ae2-" + item.substring(item.indexOf(':') + 1), item);
            }
            if (AeCardFixture.hasPicker(VersionInfo.MINECRAFT_VERSION, AE_FABRIC))
                addItemIntegration(AeCardFixture.PICKER, AeCardFixture.ITEM);
            if (WirelessTerminalFixture.portableOnly(VersionInfo.MINECRAFT_VERSION)) return;
            for (String item : AePartFixture.items(VersionInfo.MINECRAFT_VERSION, AE_FABRIC))
                addItemIntegration("ae2-part-" + item.substring(item.indexOf(':') + 1), item);
        }

        static void survival() {
            add("ae2-survival", () -> server(() -> {
                command("gamemode survival @a");
                return null;
            }), () -> taskDone() && !infiniteItems(), () -> {}, 8);
        }

        static void fabric() {
            survival();
            for (String name : List.of("caner", "ex_drive", "ex_inscriber", "ex_interface", "ex_io_port",
                    "ex_molecular_assembler", "ex_pattern_provider", "ingredient_buffer", "wireless_connect"))
                addContainer("ae2-" + name, "extendedae:" + name, 0);
            for (String name : List.of("mega_interface", "mega_pattern_provider"))
                addContainer("ae2-" + name, "megacells:" + name, 0);
            requester();
            addItemIntegration("ae2-pattern_modifier", "extendedae:pattern_modifier");
            terminalsAndParts();
        }

        static void armor() {
            var helmet = (net.minecraft.world.item.Item) registryValue("ITEM", AeArmorFixture.HELMET);
            var head = net.minecraft.world.entity.EquipmentSlot.HEAD;
            add("ae2-equip-helmet", () -> server(() -> {
                AeArmorFixture.equip(player(), helmet);
                return null;
            }), () -> taskDone() && mc.player.getItemBySlot(head).is(helmet), () -> {}, 8);
            for (String menu : List.of(AeArmorFixture.CONFIG, AeArmorFixture.STYLE, AeArmorFixture.WORKBENCH)) {
                String label = "ae2-" + menu;
                add("open-" + label, () -> {
                    if (menu.equals(AeArmorFixture.STYLE))
                        AeArmorFixture.palette(content(), (x, y) -> clickAt(x, y));
                    else AeArmorFixture.open(menu);
                }, () -> {
                    if (sessions().isEmpty()) return false;
                    activeSession = sessions().get(sessions().size() - 1);
                    activeWindow = windowSession(activeSession.sessionId());
                    return activeWindow != null && currentSession().menu().getType() == registryValue("MENU", "advanced_ae:" + menu);
                }, () -> {
                    check(label + "-captured-session", activeWindow != null && currentSession().menu() != null);
                    check(label + "-item-menu", mc.player.getItemBySlot(head).is(helmet)
                            && currentSession().menu().getType() == registryValue("MENU", "advanced_ae:" + menu));
                    if (!menu.equals(AeArmorFixture.WORKBENCH)) {
                        var slots = currentSession().menu().slots.stream().filter(slot -> {
                            Object semantic = call(currentSession().menu(), "getSlotSemantic", slot);
                            return semantic != null && "AAE_ARMOR".equals(call(semantic, "id"));
                        }).toList();
                        check(label + "-armor-selectors", slots.size() == 4
                                && slots.stream().anyMatch(s -> s.getItem().is(helmet))
                                && slots.stream().allMatch(s -> (boolean) call(content(), "desktopSlotVisible", s)
                                        && !s.mayPickup(mc.player) && !s.mayPlace(new ItemStack(helmet))));
                    }
                    check(label + "-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
                    check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
                    capture(label);
                }, 16);
                checkHeader(label);
                if (menu.equals(AeArmorFixture.CONFIG)) {
                    for (boolean enabled : List.of(false, true)) {
                        String action = enabled ? "ae2-armor-enabled" : "ae2-armor-disabled";
                        add(action, () -> AeArmorFixture.toggle(content(), (x, y) -> clickAt(x, y)),
                                () -> AeArmorFixture.selected(content()) == enabled, () -> capture(action), 10);
                        add(action + "-server", () -> server(() -> AeArmorFixture.enabled(player()) == enabled),
                                InWorldGameplayHarness::taskDone, () -> check(action + "-authority", Boolean.TRUE.equals(task.join())), 3);
                    }
                    continue;
                }
                if (menu.equals(AeArmorFixture.STYLE)) armorColor();
                add("close-" + label, InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {
                    check(label + "-session-closed", sessions().isEmpty());
                    if (menu.equals(AeArmorFixture.STYLE))
                        check("ae2-" + AeArmorFixture.CONFIG + "-session-closed", sessions().isEmpty());
                }, 5);
            }
        }

        static void armorColor() {
            int[] tint = new int[2];
            add("ae2-armor-preview", () -> {
                tint[0] = AeArmorFixture.helmetColor(mc.player);
                AeArmorFixture.previewGreen((x, y) -> clickAt(
                        (int) call(content(), "getGuiLeft") + x, (int) call(content(), "getGuiTop") + y));
            }, () -> AeArmorFixture.changedToGreen(content(), tint[0]), () -> {
                tint[1] = AeArmorFixture.pickerColor(content());
                capture("ae2-armor-preview");
            }, 6);
            add("ae2-armor-scope", () -> server(() -> {
                var menu = serverMenu();
                int helmet = menu.slots.stream().filter(s -> {
                    Object semantic = call(menu, "getSlotSemantic", s);
                    return s.hasItem() && semantic != null && "AAE_ARMOR".equals(call(semantic, "id"));
                }).findFirst().orElseThrow().index;
                var type = ClassFor("net.pedroksl.advanced_ae.network.packet.quantumarmor.QuantumArmorStylePacket");
                String adapter = VersionInfo.MINECRAFT_VERSION.equals("1.20.1") ? "nativeview" : "menu";
                var handler = ClassFor("com.salts_inventory_update.compat.ae2." + adapter + ".AdvancedAePackets");
                java.util.function.Predicate<List<Integer>> accepts = slots ->
                        (boolean) call(handler, "accepts", menu, construct(type, slots, tint[1]));
                return AeArmorFixture.helmetColor(player()) == tint[0] && accepts.test(List.of(helmet))
                        && !accepts.test(List.of(-1)) && !accepts.test(List.of(menu.slots.size()))
                        && !accepts.test(List.of(helmet, helmet)) && !accepts.test(List.of());
            }), InWorldGameplayHarness::taskDone, () -> check("ae2-armor-tint-scope", Boolean.TRUE.equals(task.join())), 3);
            add("ae2-armor-tint", () -> AeArmorFixture.confirm(content(), (x, y) -> clickAt(x, y)),
                    () -> AeArmorFixture.helmetColor(mc.player) == tint[1], () -> capture("ae2-armor-tint"), 10);
            add("ae2-armor-tint-server", () -> server(() -> AeArmorFixture.helmetColor(player()) == tint[1]
                            && AeArmorFixture.enabled(player())),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-armor-tint-authority", Boolean.TRUE.equals(task.join())), 3);
        }

        static boolean accepts(int index, int button) {
            String path = VersionInfo.MINECRAFT_VERSION.equals("26.1.2") ? "core.network" : "network";
            var type = ClassFor("net.pedroksl.ae2addonlib." + path + ".serverPacket.FluidTankItemUsePacket");
            String adapter = VersionInfo.MINECRAFT_VERSION.equals("1.20.1") ? "nativeview" : "menu";
            return (boolean) call(ClassFor("com.salts_inventory_update.compat.ae2." + adapter + ".AdvancedAePackets"),
                    "accepts", serverMenu(), construct(type, index, button));
        }

        static void rejectTankAction() {
            add("ae2-reaction-other-menu", () -> server(() -> !accepts(1, 0)),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-reaction-reject-other-menu", Boolean.TRUE.equals(task.join())), 3);
        }

        static void transfer() {
            add("ae2-reaction-bounds", () -> server(() -> accepts(1, 0) && accepts(0, 1)
                    && !accepts(-1, 0) && !accepts(2, 0) && !accepts(1, 2)), InWorldGameplayHarness::taskDone,
                    () -> check("ae2-reaction-index-and-button", Boolean.TRUE.equals(task.join())), 3);
            addTankInventory("ae2-reaction");
            add("ae2-reaction-pickup", () -> {
                var point = slotPoint(0, 9, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations() && tankCursor((ItemStack) field(screen(), "sharedCarried"), false),
                    () -> {}, 6);
            for (boolean fill : new boolean[] { true, false }) {
                String action = "ae2-reaction-" + (fill ? "filled" : "drained");
                int expected = fill ? 1000 : 0;
                add(action, () -> {
                    var gauge = ReactionChamberFixture.input(content());
                    check(action + "-gauges", ReactionChamberFixture.hasGauges(content()));
                    int x = gauge.getX() + gauge.getWidth() / 2;
                    int y = gauge.getY() + gauge.getHeight() / 2;
                    check(action + "-target", x > number(activeWindow, "x") && y > number(activeWindow, "y")
                            && x < number(activeWindow, "x") + number(activeWindow, "width")
                            && y < number(activeWindow, "y") + number(activeWindow, "height"));
                    clickAt(x, y);
                }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                        && ReactionChamberFixture.clientAmount(content(), expected)
                        && tankCursor((ItemStack) field(screen(), "sharedCarried"), fill), () -> capture(action), 10);
                add(action + "-server", () -> server(() -> {
                    return ReactionChamberFixture.serverAmount(serverMenu(), expected)
                            && tankCursor(player().inventoryMenu.getCarried(), fill);
                }), InWorldGameplayHarness::taskDone, () -> check(action + "-authority", Boolean.TRUE.equals(task.join())), 3);
            }
            add("ae2-reaction-return", InWorldGameplayHarness::storeInPlayer,
                    () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                            && mc.player.inventoryMenu.getSlot(9).getItem().is(Items.WATER_BUCKET),
                    () -> {}, 6);
        }
    }

    private static final class AetherIIProbe {
        private int x, y;

        static void cutStone() {
            add("aetherii-bench-input", () -> server(() -> {
                var menu = serverMenu();
                menu.getSlot(0).set(new ItemStack(Items.STONE, 3));
                menu.broadcastFullState();
                return null;
            }), () -> taskDone() && currentSession().menu().getSlot(0).getItem().getCount() == 3,
                    () -> capture("aetherii-bench-choices"), 10);
            // Native input center (28,41), first recipe center (60,23).
            add("aetherii-bench-recipe", () -> {
                var input = slotPoint(0);
                clickAt(input[0] + 32, input[1] - 18);
            }, () -> !currentSession().menu().getSlot(1).getItem().isEmpty(),
                    () -> capture("aetherii-bench-result"), 10);
            add("aetherii-bench-take", () -> clickSlot(1, left()), () -> carried() > 0,
                    () -> {}, 10);
            add("aetherii-bench-authority", () -> server(() -> {
                var input = serverMenu().getSlot(0).getItem();
                var output = player().inventoryMenu.getCarried();
                return input.is(Items.STONE) && input.getCount() == 2 && !output.isEmpty()
                        && ItemStack.matches(output, serverMenu().getSlot(1).getItem());
            }), InWorldGameplayHarness::taskDone,
                    () -> check("aetherii-bench-crafted", Boolean.TRUE.equals(task.join())), 5);
            add("aetherii-bench-store", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
        }

        static void rename() {
            add("aetherii-forge-input", () -> server(() -> {
                var menu = serverMenu();
                menu.getSlot(0).set(new ItemStack(Items.IRON_SWORD));
                menu.broadcastFullState();
                return null;
            }), () -> taskDone() && currentSession().menu().getSlot(0).getItem().is(Items.IRON_SWORD), () -> {}, 10);
            // The primary socket is at (37,73) in native space. Resolve it from
            // actual desktop hit testing so title padding and dragging are covered.
            add("aetherii-forge-type", () -> {
                var input = slotPoint(0);
                clickAt(input[0] + 93, input[1] - 45);
                for (char ch : "42".toCharArray()) {
                    var type = ClassFor("net.minecraft.client.input.CharacterEvent");
                    Object event = VersionInfo.MINECRAFT_VERSION.equals("1.21.11")
                            ? construct(type, (int)ch, 0) : construct(type, (int)ch);
                    check("aetherii-forge-char-" + ch, Boolean.TRUE.equals(call(screen(), "charTyped", event)));
                }
            }, () -> true, () -> capture("aetherii-forge-name"), 7);
            add("aetherii-forge-apply", () -> {
                var input = slotPoint(0);
                clickAt(input[0] + 103, input[1]);
            }, () -> currentSession().menu().getSlot(0).getItem().getHoverName().getString().contains("42"),
                () -> capture("aetherii-forge-applied"), 12);
            add("aetherii-forge-authority", () -> server(() -> {
                var stack = serverMenu().getSlot(0).getItem();
                return stack.is(Items.IRON_SWORD) && stack.getCount() == 1
                        && stack.getHoverName().getString().contains("42");
            }), InWorldGameplayHarness::taskDone, () -> check("aetherii-forge-renamed", Boolean.TRUE.equals(task.join())), 5);
        }

        private static Object button() {
            var inventory = windowKind("INVENTORY");
            for (Object attachment : (List<?>)field(inventory, "builtinAttachments")) {
                if (attachment.getClass().getSuperclass().getSimpleName().equals("AetherIIGuidebook"))
                    return Objects.requireNonNull(field(attachment, "button"));
            }
            throw new IllegalStateException("No inventory Guidebook");
        }

        private static int coord(String method) { return (int)call(button(), method); }

        void schedule() {
            add("aetherii-inventory-open", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> {
                    check("aetherii-native-widget", button().getClass().getSimpleName().equals("GuidebookButton")
                            && coord("getWidth") == 100 && coord("getHeight") == 22);
                    x = coord("getX");
                    y = coord("getY");
                    capture("aetherii-inventory");
                }, 15);
            add("aetherii-drag", () -> {
                var window = windowKind("INVENTORY");
                if ((boolean)field(window, "locked")) clickWindowControl(window, "LOCK");
                moveQaWindow(window, 87, 93);
            }, () -> true, () -> {
                var window = windowKind("INVENTORY");
                check("aetherii-button-drag", (x != coord("getX") || y != coord("getY"))
                        && coord("getX") == number(window, "x") + (number(window, "width") - 100) / 2
                        && coord("getY") == number(window, "y") + number(window, "height") + 2);
            }, 8);
            add("aetherii-open", () -> clickAt(coord("getX") + 50, coord("getY") + 11),
                () -> nativeScreen() != null && nativeScreen().getClass().getSimpleName().equals("GuidebookEquipmentScreen")
                        && mc.player.containerMenu != mc.player.inventoryMenu, () -> {
                    check("aetherii-guidebook-real-menu", sessions().isEmpty()
                            && mc.player.containerMenu.getType() == registryValue("MENU", "aether_ii:guidebook"));
                    capture("aetherii-guidebook");
                }, 12);
            add("aetherii-server", () -> server(() -> player().containerMenu != player().inventoryMenu
                    && player().containerMenu.getType() == registryValue("MENU", "aether_ii:guidebook")),
                InWorldGameplayHarness::taskDone, () -> check("aetherii-guidebook-server", Boolean.TRUE.equals(task.join())), 4);
            add("aetherii-dismiss", () -> call(nativeScreen(), "onClose"),
                    () -> mc.player.containerMenu == mc.player.inventoryMenu && (nativeScreen() == null || screen() != null),
                    () -> check("aetherii-guidebook-close", sessions().isEmpty()), 8);
            for (String block : List.of("skyroot_crafting_table", "holystone_furnace", "holystone_smoker",
                    "amber_hourglass", "altar", "artisans_bench", "arkenium_forge", "alkahest_purifier"))
                addContainer("aetherii-" + block, "aether_ii:" + block, 0);
        }
    }

    private static final class PortableStations {
        private static final String PREFIX = "crafting_on_a_stick:";

        private static net.minecraft.world.item.Item item(String path) {
            return Objects.requireNonNull((net.minecraft.world.item.Item) registryValue("ITEM", PREFIX + path));
        }

        static void schedule() {
            for (var path : List.of("crafting_table", "loom", "grindstone", "cartography_table", "stonecutter",
                    "smithing_table", "anvil", "chipped_anvil", "damaged_anvil")) {
                String type = switch (path) {
                    case "crafting_table" -> "crafting";
                    case "smithing_table" -> "smithing";
                    case "chipped_anvil", "damaged_anvil" -> "anvil";
                    default -> path;
                };
                String name = "stick-" + path;
                add(name + "-seed", () -> {
                    closeWindows();
                    server(() -> {
                        var p = player();
                        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(item(path)));
                        p.inventoryMenu.broadcastFullState();
                        return null;
                    });
                }, () -> taskDone() && mc.player.getMainHandItem().is(item(path)), () -> {}, 8);
                add(name + "-use", () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                        () -> sessions().size() == 1, () -> {
                            activeSession = sessions().get(0);
                            activeWindow = windowSession(activeSession.sessionId());
                            check(name + "-captured-session", activeWindow != null);
                            check(name + "-item-menu", activeSession.menu().getType() == registryValue("MENU", "minecraft:" + type)
                                    && mc.player.getMainHandItem().is(item(path)));
                            check(name + "-source-protected",
                                    com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player));
                            check(name + "-window-size-positive", number(activeWindow, "width") > 0
                                    && number(activeWindow, "height") > 0);
                            capture(name);
                        }, 12);
                if (path.equals("crafting_table")) addCrafting();
                add(name + "-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                        () -> check(name + "-session-closed", mc.player.getMainHandItem().is(item(path)) && carried() == 0), 6);
            }
            duplicateCraftingSticks();
            // The wheel needs at least two different choices. Drive the registered
            // binding, including the release handled inside the publisher's own screen.
            add("stick-wheel-seed", () -> server(() -> {
                var p = player();
                p.getInventory().clearContent();
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(item("crafting_table")));
                p.getInventory().setItem(9, new ItemStack(item("loom")));
                p.inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && mc.player.getMainHandItem().is(item("crafting_table"))
                    && mc.player.getInventory().getItem(9).is(item("loom")) && nativeScreen() == null, () -> {}, 8);
            add("stick-wheel-open", () -> dispatchMovementKey("KEY_V", "PRESS"),
                    () -> nativeScreen() != null && nativeScreen().getClass().getSimpleName().equalsIgnoreCase("CoasWheelScreen"),
                    () -> capture("stick-wheel"), 10);
            add("stick-wheel-choose", () -> dispatchMovementKey("KEY_V", "RELEASE"), () -> sessions().size() == 1, () -> {
                activeSession = sessions().get(0);
                activeWindow = windowSession(activeSession.sessionId());
                check("stick-wheel-real-menu", activeWindow != null && activeSession.menu().getType()
                        == registryValue("MENU", "minecraft:crafting") && mc.player.containerMenu == mc.player.inventoryMenu);
                capture("stick-wheel-crafting");
            }, 10);
            add("stick-wheel-protection", () -> server(() ->
                    com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())),
                    InWorldGameplayHarness::taskDone, () -> check("stick-wheel-source-locked", Boolean.TRUE.equals(task.join())), 4);
            add("stick-wheel-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                    () -> check("stick-wheel-closed", carried() == 0 && mc.player.getMainHandItem().is(item("crafting_table"))
                            && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player)), 7);
        }

        private static void duplicateCraftingSticks() {
            var off = net.minecraft.world.InteractionHand.OFF_HAND;
            add("stick-duplicates", () -> server(() -> {
                var p = player();
                p.getInventory().clearContent();
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(item("crafting_table")));
                p.setItemInHand(off, new ItemStack(item("crafting_table")));
                p.inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && mc.player.getMainHandItem().is(item("crafting_table"))
                    && mc.player.getItemInHand(off).is(item("crafting_table")), () -> {}, 8);
            add("stick-offhand", () -> mc.gameMode.useItem(mc.player, off), () -> sessions().size() == 1, () -> {
                activeSession = sessions().get(0);
                activeWindow = windowSession(activeSession.sessionId());
                check("stick-lock-only-used-copy",
                        com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(mc.player)
                        && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player));
            }, 10);
            add("stick-grid", () -> server(() -> {
                var menu = serverMenu();
                menu.getSlot(5).set(new ItemStack(Items.COBBLESTONE, 7));
                menu.broadcastFullState();
                return null;
            }), () -> taskDone() && currentSession().menu().getSlot(5).getItem().getCount() == 7,
                    () -> capture("stick-offhand-grid"), 8);
            add("stick-save", InWorldGameplayHarness::closeWindows,
                    () -> sessions().isEmpty() && !ItemStack.matches(mc.player.getMainHandItem(), mc.player.getItemInHand(off)),
                    () -> check("stick-untouched-twin", ItemStack.matches(mc.player.getMainHandItem(),
                            new ItemStack(item("crafting_table")))), 8);
            add("stick-restore", () -> mc.gameMode.useItem(mc.player, off), () -> sessions().size() == 1, () -> {
                activeSession = sessions().get(0);
                activeWindow = windowSession(activeSession.sessionId());
            }, 10);
            add("stick-reopened-content", () -> server(() -> {
                ItemStack stack = serverMenu().getSlot(5).getItem();
                return stack.is(Items.COBBLESTONE) && stack.getCount() == 7
                        && com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(player());
            }), () -> taskDone() && currentSession().menu().getSlot(5).getItem().getCount() == 7,
                    () -> check("stick-exact-grid-restored", Boolean.TRUE.equals(task.join())), 8);
            add("stick-release", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                    () -> check("stick-offhand-released",
                            !com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(mc.player)), 6);
        }
    }

    private static void addStagedClientInteractions() {
        if (SCENARIO.equals("tweaks")) {
            addContainer("table-workbench", "minecraft:crafting_table", 0);
            return;
        }
        if (SCENARIO.equals("mekanism") || SCENARIO.equals("mekdevices") || SCENARIO.equals("energized")
                || SCENARIO.equals("enderio") || SCENARIO.equals("endfilter") || SCENARIO.equals("industrial")) {
            for (String entry : Objects.requireNonNull(System.getenv("SIU_QA_STATIONS")).split(",")) {
                var pair = entry.split("=", 3);
                if (SCENARIO.equals("mekanism")) addContainer(pair[0], pair[1], 0, pair[2]);
                else if (SCENARIO.equals("industrial")) addContainer(pair[0], pair[1], 0, DrawerFixture.ADDON);
                else if (SCENARIO.equals("endfilter") || SCENARIO.equals("mekdevices")) addItemIntegration(pair[0], pair[1]);
                else addContainer(pair[0], pair[1], 0);
            }
            if (SCENARIO.equals("mekdevices")) {
                addModuleTweaker();
                addRobit();
            }
            if (SCENARIO.equals("mekanism")) addContainer("mek-qio-linked", "mekanism:qio_dashboard", 1, "mekanism:qio_dashboard");
            if (SCENARIO.equals("endfilter")) enderCoordinates();
            if (SCENARIO.equals("enderio") && !VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) enderBundle();
            if (!SCENARIO.equals("energized")) return;
            for (var cart : EnergizedFixture.Cart.values()) addBatteryCart(cart);
            addItemIntegration("energy-inventory_charger", "energizedpower:inventory_charger");
            addItemIntegration("energy-inventory_teleporter", EnergizedFixture.TELEPORTER);
            return;
        }
        if (SCENARIO.equals("sticks")) {
            PortableStations.schedule();
            return;
        }
        if (SCENARIO.equals("aetherii")) {
            new AetherIIProbe().schedule();
            return;
        }
        if (SCENARIO.equals("cc")) {
            ComputerCraftProbe.schedule();
            return;
        }
        if (SCENARIO.equals("aearcane")) {
            AdvancedAeProbe.survival();
            addContainer("ae2-arcane_assembler", "appliedthaumaturge:arcane_assembler", 0);
            addItemIntegration("ae2-wireless_arcane_terminal", AeKeyFixture.ARCANE_WT);
            addItemIntegration("ae2-wireless_essentia_terminal", AeKeyFixture.ESSENTIA_WT);
            addItemIntegration("ae2-essentia", AeKeyFixture.ESSENTIA);
            for (var part : List.of("arcane_terminal", "arcane_inscriber", "essentia_import_bus", "essentia_export_bus",
                    "essentia_storage_bus", "essentia_level_emitter", "essentia_terminal"))
                addItemIntegration("ae2-part-" + part, "appliedthaumaturge:" + part);
            return;
        }
        if (SCENARIO.equals("aekeys")) {
            AdvancedAeProbe.survival();
            String version = VersionInfo.MINECRAFT_VERSION;
            if (!version.equals("26.1.2")) {
                addItemIntegration("ae2-chemical", version.equals("1.20.1") ? AeKeyFixture.GAS : AeKeyFixture.CHEMICAL);
                addItemIntegration("ae2-source", AeKeyFixture.SOURCE);
            }
            if (!version.equals("1.20.1")) addItemIntegration("ae2-souls", AeKeyFixture.SOULS);
            return;
        }
        if (SCENARIO.equals("aeflux")) {
            AeFluxProbe.schedule();
            return;
        }
        if (SCENARIO.equals("aenet")) {
            AdvancedAeProbe.survival();
            addContainer("ae2-radio", AeNetworkFixture.RADIO, 0);
            if (StickFixture.available(VersionInfo.MINECRAFT_VERSION)) AeNetworkProbe.stickOptions();
            if (!WirelessTerminalFixture.portableOnly(VersionInfo.MINECRAFT_VERSION)) {
                AeNetworkProbe.instrument("ae2-analyser", AeNetworkFixture.ANALYSER);
                if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1"))
                    AeNetworkProbe.instrument("ae2-profiler", AeNetworkFixture.PROFILER);
            }
            return;
        }
        if (AE_FABRIC) {
            AdvancedAeProbe.fabric();
            return;
        }
        if (SCENARIO.equals("aeaddons")) {
            if (WirelessTerminalFixture.portableOnly(VersionInfo.MINECRAFT_VERSION)) {
                AdvancedAeProbe.survival();
                AdvancedAeProbe.terminalsAndParts();
                return;
            }
            for (String name : List.of("reaction_chamber", "adv_pattern_provider", "small_adv_pattern_provider", "quantum_crafter"))
                addContainer("ae2-" + name, "advanced_ae:" + name, 0);
            boolean forge = VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
            String extended = forge ? "expatternprovider:" : "extendedae:";
            if (!forge) {
                addContainer("ae2-vacuum_interface", "extendedae:vacuum_interface", 0);
                addContainer("ae2-crystal_assembler", "extendedae:crystal_assembler", 0);
            }
            for (String name : List.of("circuit_cutter", "caner", "ex_drive",
                    "ex_interface", "ex_io_port", "ex_molecular_assembler", "ex_pattern_provider",
                    "ingredient_buffer", "oversize_interface", "wireless_connect", "wireless_hub"))
                addContainer("ae2-" + name, extended + name, 0);
            if (forge || VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) {
                addContainer("ae2-ex_inscriber", extended + "ex_inscriber", 0);
                for (String name : List.of("mega_interface", "mega_pattern_provider"))
                    addContainer("ae2-" + name, "megacells:" + name, 0);
                for (String name : List.of("exp_io_port", "exp_pattern_provider"))
                    addContainer("ae2-" + name, "expandedae:" + name, 0);
                if (forge) addContainer("ae2-giga_pattern_provider", "expandedae:giga_pattern_provider", 0);
            } else {
                addContainer("ae2-pulverizer", "extendedae:pulverizer", 0);
            }
            AdvancedAeProbe.schedule();
            return;
        }
        if (SCENARIO.equals("ftb")) {
            new FtbProbe().schedule();
            return;
        }
        if (SCENARIO.equals("esm")) {
            new MufflerProbe().schedule();
            return;
        }
        if (SCENARIO.equals("cosmetic")) {
            new CosmeticArmorProbe().schedule();
            return;
        }
        if (SCENARIO.equals("trashslot")) {
            new TrashSlotProbe().schedule();
            return;
        }
        if (SCENARIO.equals("essentials")) {
            new EssentialsProbe().schedule();
            return;
        }
        if (SCENARIO.equals("stations")) {
            StationProbe.schedule(false);
            StationProbe.schedule(true);
            return;
        }
        if (SCENARIO.equals("fastbench")) {
            FastBenchProbe.schedule();
            return;
        }
        if (SCENARIO.equals("lootr")) {
            for (String kind : List.of("chest", "barrel")) new LootrProbe(kind).schedule();
            return;
        }
        if (SCENARIO.equals("meter")) {
            addContainer("meter-meter", "energymeter:meter", 0, "energymeter:meter");
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1"))
                addContainer("meter-monitor", "energymeter:monitor", 0, "energymeter:monitor");
            return;
        }
        if (SCENARIO.equals("pylons")) {
            for (var kind : List.of("harvester", "infusion", "interdiction", "expulsion", "protection")) {
                if (kind.equals("protection") && VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) continue;
                String id = "pylons:" + kind + "_pylon";
                addContainer("pylon-" + kind, id, 0, id);
            }
            return;
        }
        if (SCENARIO.equals("tabfocus")) {
            addPackCreativeSearch();
            return;
        }
        if (SCENARIO.equals("witchery")) {
            WitcheryProbe.schedule();
            return;
        }
        if (SCENARIO.equals("lights")) {
            new LightsProbe().schedule();
            return;
        }
        if (SCENARIO.equals("scans")) {
            ScansProbe.schedule();
            return;
        }
        if (SCENARIO.equals("relics")) {
            new RelicsProbe().schedule();
            return;
        }
        if (SCENARIO.equals("transmog")) {
            TransmogProbe.schedule();
            return;
        }
        if (SCENARIO.equals("tooltips")) {
            TooltipsProbe.schedule();
            return;
        }
        if (SCENARIO.equals("patchouli")) {
            new PatchouliProbe().schedule();
            return;
        }
        if (SCENARIO.equals("overlays")) {
            OverlayProbe.schedule();
            return;
        }
        if (SCENARIO.equals("fuel")) {
            FuelProbe.schedule();
            return;
        }
        if (SCENARIO.equals("reborn") || SCENARIO.equals("teamchisel")) {
            boolean team = SCENARIO.equals("teamchisel");
            addItemIntegration("carving-tool", team ? "chisel:chisel_iron" : "chisel:chisel");
            if (team) addContainer("carving-auto", "chisel:auto_chisel", 0, "chisel:auto_chisel");
            return;
        }
        if (SCENARIO.equals("chisel")) {
            addItemIntegration("chisel", "rechiseled:chisel");
            return;
        }
        if (SCENARIO.equals("magnets") || SCENARIO.equals("corelib")) {
            addContainer("magnet-basic", "simplemagnets:basic_demagnetization_coil", 0, "simplemagnets:demagnetization_coil_container");
            addContainer("magnet-advanced", "simplemagnets:advanced_demagnetization_coil", 0, "simplemagnets:filtered_demagnetization_coil_container");
            addItemIntegration("magnet-held", MagnetFixture.ITEM);
            if (SCENARIO.equals("corelib")) addItemIntegration("chisel", "rechiseled:chisel");
            return;
        }
        if (SCENARIO.equals("boats")) {
            boats();
            return;
        }
        if (SCENARIO.equals("spirits")) {
            for (var fixture : SpiritFixture.values()) occultSpirit(fixture);
            for (var book : OccultGuide.values())
                if (book.present(VersionInfo.MINECRAFT_VERSION)) occultGuide(book);
            return;
        }
        if (SCENARIO.equals("occnet")) {
            for (var fixture : OccultNetwork.values()) occultStorage(fixture);
            return;
        }
        if (SCENARIO.equals("satchels")) {
            for (var fixture : SatchelFixture.values())
                if (fixture.present(VersionInfo.MINECRAFT_VERSION)) SatchelProbe.schedule(fixture);
            return;
        }
        if (SCENARIO.equals("apotheosis")) {
            apotheosis();
            return;
        }
        if (SCENARIO.equals("occultism")) {
            for (var fixture : OccultismFixture.values()) addContainer(fixture.label, fixture.block, 0);
            return;
        }
        if (SCENARIO.equals("workshop")) {
            WorkshopProbe.schedule();
            return;
        }
        if (SCENARIO.equals("appliances")) {
            for (var fixture : ApplianceFixture.values()) {
                addContainer(fixture.label, fixture.block, 0);
                add(fixture.label + "-closed", () -> server(() -> ApplianceFixture.openers(serverLevel(), origin)),
                    InWorldGameplayHarness::taskDone, () -> check(fixture.label + "-released", task.join().equals(0)), 8);
            }
            return;
        }
        if (SCENARIO.equals("mahou")) {
            MahouProbe.schedule();
            return;
        }
        if (SCENARIO.equals("starlight")) {
            for (var fixture : StarlightFixture.values()) {
                addContainer(fixture.label, fixture.block, 0);
                if (fixture == StarlightFixture.CRATE) {
                    add("crate-closed", () -> server(() -> StarlightFixture.openers(serverLevel(), origin)),
                        InWorldGameplayHarness::taskDone, () -> check("starlight-crate-released", task.join().equals(0)), 8);
                }
            }
            return;
        }
        if (SCENARIO.equals("categories")) {
            new CategoriesProbe().schedule();
            return;
        }
        if (SCENARIO.equals("sections")) {
            new SectionsProbe().schedule();
            return;
        }
        if (SCENARIO.equals("refoxed")) {
            new RefoxedProbe().schedule();
            return;
        }
        if (SCENARIO.equals("toolbelt") || SCENARIO.equals("beltslot")) {
            new ToolBeltProbe(SCENARIO.equals("beltslot")).schedule();
            return;
        }
        if (SCENARIO.equals("darkmode")) {
            new DarkModeProbe().schedule();
            return;
        }
        if (SCENARIO.equals("attributes")) {
            new AttributeProbe().schedule();
            return;
        }
        if (SCENARIO.equals("advancements")) {
            new AdvancementProbe().schedule();
            return;
        }
        if (SCENARIO.equals("backpack")) {
            new MovingStorageProbe().portableBackpack();
            return;
        }
        if (SCENARIO.equals("stash")) {
            new MovingStorageProbe().stash();
            return;
        }
        if (SCENARIO.equals("wornpack")) {
            new MovingStorageProbe().wornBackpack();
            return;
        }
        if (SCENARIO.equals("decoration")) {
            add("decoration-seed", () -> server(() -> {
                command("gamemode survival @a");
                DecorationFixture.seed(player(), decorationBarrel());
                return null;
            }), () -> taskDone() && !infiniteItems() && mc.player.getInventory().getItem(9).is(decorationBarrel()),
                    () -> check("decoration-survival", !infiniteItems()), 6);
            addContainer("sophisticated-decoration", "sophisticatedstorage:decoration_table", 0);
            return;
        }
        if (SCENARIO.equals("tanks") || SCENARIO.startsWith("mounted") || SCENARIO.equals("mobile")) {
            add("tank-seed", () -> server(() -> {
                command("gamemode survival @a");
                player().getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && !infiniteItems() && mc.player.inventoryMenu.getSlot(9).getItem().is(Items.WATER_BUCKET),
                () -> check("tank-survival", !infiniteItems() && mc.player.getMainHandItem().isEmpty()), 8);
            if (SCENARIO.startsWith("mounted") || SCENARIO.equals("mobile")) {
                new MovingStorageProbe().schedule();
                return;
            }
            addContainer("sophisticated-tank", "sophisticatedstorage:tank", 0);
            add("tank-pump-seed", () -> server(() -> {
                var pump = (net.minecraft.world.item.Item) registryValue("ITEM", "sophisticatedstorage:advanced_pump_upgrade");
                player().getInventory().setItem(10, new ItemStack(pump));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && !mc.player.inventoryMenu.getSlot(10).getItem().isEmpty(), () -> {}, 6);
            addContainer("sophisticated-netherite-tank", "sophisticatedstorage:netherite_tank", 0);
            if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1") || VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                    || VersionInfo.MINECRAFT_VERSION.equals("26.1.2")) {
                new MovingStorageProbe().schedule();
            }
            return;
        }
        if (SCENARIO.equals("waystones")) {
            new WaystonesProbe().schedule();
            return;
        }
        if (SCENARIO.equals("drawers")) {
            for (String name : DrawerFixture.blocks(VersionInfo.MINECRAFT_VERSION))
                addContainer("drawer-" + name, "functionalstorage:" + name, 0,
                        name.equals("armory_cabinet") ? DrawerFixture.ARMORY : DrawerFixture.ADDON);
            return;
        }
        if (SCENARIO.equals("dank")) {
            for (int tier = 1; tier <= 7; tier++) addDank("dank-" + tier, "dankstorage:dank_" + tier);
            return;
        }
        if (SCENARIO.equals("steps")) {
            for (String name : List.of("step_crafter", "step_requester", "step_crafter_manager", "step_requester_manager")) {
                addContainer("rs-" + name, "stepcrafter:" + name, 0);
            }
            addContainer("rs-grid", "refinedstorage:grid", 0);
            addContainer("rs-crafting_grid", "refinedstorage:crafting_grid", 0);
            addContainer("rs-step_crafting_monitor", "stepcrafter:step_crafting_monitor", 0);
            return;
        }
        if (SCENARIO.equals("cookbook")) {
            addContainer("cookbook-table", "cookingforblockheads:cooking_table", 0, "cookingforblockheads:cooking_table");
            for (var book : List.of("recipe_book", "crafting_book", "no_filter_edition"))
                addItemIntegration("cookbook-" + book, "cookingforblockheads:" + book);
            return;
        }
        if (SCENARIO.equals("kitchen")) {
            for (var fixture : KitchenFixture.values()) if (fixture.supported(VersionInfo.MINECRAFT_VERSION))
                addContainer(fixture.label, fixture.block, 0, fixture.menu);
            return;
        }
        if (SCENARIO.equals("neural")) {
            addContainer("neural-sim_chamber", NeuralFixture.SIM, 0);
            addContainer("neural-loot_fabricator", NeuralFixture.LOOT, 0);
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) addFabricationDirective();
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1"))
                addContainer("neural-data_center", NeuralFixture.CENTER, 0);
            addItemIntegration("neural-deep_learner", NeuralFixture.LEARNER);
            addLearnerHands();
            if (!VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) addWornLearner();
            return;
        }
        if (SCENARIO.equals("rsgear")) {
            if (VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) {
                for (var size : List.of("64b", "creative", "65536b", "infinite")) {
                    String mod = size.equals("64b") || size.equals("creative") ? "refinedstorage_mekanism_integration" : "extradisks";
                    addContainer("rs-chemical-" + size, mod + ":" + size + "_chemical_storage_block", 0);
                }
            }
            addRefinedItem("rs-worn-portable_grid_item", "refinedstorage:creative_portable_grid");
            addRefinedItem("rs-worn-wireless_grid", "refinedstorage:creative_wireless_grid");
            if (VersionInfo.MINECRAFT_VERSION.equals("26.1.2"))
                addRefinedItem("rs-worn-wireless_autocrafting_monitor", "refinedstorage:creative_wireless_autocrafting_monitor");
            return;
        }
        if (SCENARIO.equals("rstiers") && VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) {
            addContainer("rs-classic-transmitter", RefinedFixture.menu("rs-classic-transmitter"), 0);
            for (var tier : List.of("elite", "ultra", "mega")) {
                for (var part : List.of("importer", "exporter", "constructor", "destructor", "interface",
                        "disk_manipulator", "requester")) {
                    var name = tier + "_" + part;
                    addContainer("rs-classic-cable-" + name, "cabletiers:" + name, 0);
                }
            }
            for (var block : List.of("advanced_importer", "advanced_exporter", "block_256k", "block_16384k_fluid",
                    "iron_crafter", "gold_crafter", "diamond_crafter", "netherite_crafter"))
                addContainer("rs-classic-extra-" + block, "extrastorage:" + block, 0);
            for (var block : List.of("256k_storage_block", "16384k_fluid_storage_block",
                    "infinite_storage_block", "infinite_fluid_storage_block"))
                addContainer("rs-classic-disks-" + block, "extradisks:" + block, 0);
            addRefinedItem("rs-classic-wireless_universal_grid", "universalgrid:creative_wireless_universal_grid");
            addRefinedItem("rs-classic-insert_upgrade", "rsinsertexportupgrade:insert_upgrade");
            addRefinedItem("rs-classic-export_upgrade", "rsinsertexportupgrade:export_upgrade");
            return;
        }
        if (SCENARIO.equals("rstiers")) {
            addContainer("rs-interdimensional", RefinedFixture.menu("rs-interdimensional"), 0);
            for (var tier : List.of("elite", "ultra", "mega", "creative")) {
                for (var part : List.of("importer", "exporter", "constructor", "destructor", "interface",
                        "disk_interface", "autocrafter")) {
                    var name = tier + "_" + part;
                    addContainer("rs-cable-" + name, "cabletiers:" + name, 0);
                }
            }
            if (!"fabric".equals(System.getenv("SIU_FUNCTIONAL_TEST_LOADER"))) {
                for (var block : List.of("advanced_importer", "advanced_exporter", "block_256k", "block_16384b_fluid",
                        "iron_crafter", "gold_crafter", "diamond_crafter", "netherite_crafter"))
                    addContainer("rs-extra-" + block, "extrastorage:" + block, 0);
                for (var block : List.of("256k_item_storage_block", "16384b_fluid_storage_block"))
                    addContainer("rs-disks-" + block, "extradisks:" + block, 0);
            }
            addRefinedItem("rs-wireless_universal_grid", "universalgrid:creative_wireless_universal_grid");
            return;
        }
        if (SCENARIO.equals("rsaddons")) {
            if (!"fabric".equals(System.getenv("SIU_FUNCTIONAL_TEST_LOADER")))
                addContainer("rs-network_energizer", "refinedtypes:network_energizer", 0);
            addContainer("rs-pattern_grid", "refinedstorage:pattern_grid", 0);
            for (var block : List.of("flow_grid", "flow_monitor", "flow_detector"))
                addContainer("rs-" + block, "refinedflowanalytics:" + block, 0);
            addRefinedItem("rs-wireless_crafting_grid", "refinedstorage_quartz_arsenal:creative_wireless_crafting_grid");
            return;
        }
        if (SCENARIO.equals("rsclassic")) {
            for (String block : List.of(
                    "grid", "crafting_grid", "pattern_grid", "fluid_grid", "portable_grid", "disk_drive", "disk_manipulator",
                    "1k_storage_block", "64k_fluid_storage_block", "interface", "fluid_interface", "detector",
                    "wireless_transmitter", "network_transmitter", "crafter", "crafter_manager", "crafting_monitor",
                    "security_manager", "relay", "importer", "exporter", "external_storage", "constructor", "destructor",
                    "storage_monitor", "controller"))
                addContainer("rs-classic-" + block, "refinedstorage:" + block, 0);
            addRefinedItem("rs-classic-filter", "refinedstorage:filter");
            addRefinedItem("rs-classic-portable_grid_item", "refinedstorage:creative_portable_grid");
            for (String kind : List.of("wireless_grid", "wireless_fluid_grid", "wireless_crafting_monitor"))
                addRefinedItem("rs-classic-" + kind, "refinedstorage:creative_" + kind);
            return;
        }
        if (SCENARIO.equals("rsroutes")) {
            for (String block : List.of("importer", "exporter", "external_storage", "constructor", "destructor",
                    "storage_monitor")) {
                addContainer("rs-" + block, "refinedstorage:" + block, 0);
            }
            addRefinedPreview();
            for (String item : List.of("security_card", "fallback_security_card", "regulator_upgrade"))
                addRefinedItem("rs-" + item, "refinedstorage:" + item);
            addRefinedItem("rs-portable_grid_item", "refinedstorage:creative_portable_grid");
            addRefinedItem("rs-wireless_grid", "refinedstorage:creative_wireless_grid");
            addRefinedItem("rs-wireless_autocrafting_monitor", "refinedstorage:creative_wireless_autocrafting_monitor");
            if (com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("refinedsticks"))
                addRefinedStick();
            return;
        }
        if (SCENARIO.equals("refined")) {
            for (String block : List.of("grid", "crafting_grid", "pattern_grid", "portable_grid", "disk_drive",
                    "disk_interface", "1k_storage_block", "64b_fluid_storage_block", "interface", "detector",
                    "wireless_transmitter", "network_transmitter", "autocrafter", "autocrafter_manager",
                    "autocrafting_monitor", "security_manager", "relay", "controller")) {
                addContainer("rs-" + block, "refinedstorage:" + block, 0);
            }
            return;
        }
        if (SCENARIO.equals("powah")) {
            for (String block : List.of("energy_cell", "energy_discharger", "ender_cell", "energy_hopper",
                    "furnator", "magmator", "player_transmitter", "solar_panel", "thermo_generator")) {
                addContainer("powah-" + block, "powah:" + block + "_basic", 0);
            }
            addContainer("powah-ender_gate", "powah:ender_gate_basic", 0);
            addContainer("powah-energy_cable", "powah:energy_cable_starter", 0);
            addContainer("powah-reactor", "powah:reactor_basic", 0);
            return;
        }
        add("pack-menus", () -> org.siu.fixture.PackMenus.record(output), () -> true, () -> {}, 1);
        add("pack-inventory", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> capture("pack-inventory"), 20);
        add("pack-character", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> {
                    check("pack-character-inventory", windowKind("INVENTORY") != null);
                    capture("pack-character");
                }, 12);
        add("pack-jei", () -> InventoryDesktopScreen.openOrToggleJei(mc), () -> windowKind("JEI") != null
                && !"".equals(field(windowKind("JEI"), "jeiSelectedTabUid")), () -> {
            var access = com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            check("pack-jei-provider", access.isAvailable() && "jei".equals(access.source().id()));
            String items = access.entryForItemStack(new ItemStack(Items.CRAFTING_TABLE)).typeUid();
            searchItemTab = access.tabs().stream().filter(t -> t.uid().equals(items)).findFirst().orElseThrow();
            check("pack-jei-default-tab", items.equals(field(windowKind("JEI"), "jeiSelectedTabUid")));
            capture("pack-jei");
        }, 12);
        add("pack-jei-filter", () -> call(screen(), "setJeiSearchText", windowKind("JEI"), "crafting table"),
                () -> searchItemTab.uid().equals(field(windowKind("JEI"), "jeiSelectedTabUid"))
                        && ((List<?>) call(screen(), "jeiVisibleEntries", windowKind("JEI"))).stream().anyMatch(entry -> {
                            var stack = searchItem((com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry) entry);
                            return stack != null && stack.is(Items.CRAFTING_TABLE);
                        }), () -> capture("pack-jei-filter"), 15);
        add("pack-jei-restore", () -> call(screen(), "setJeiSearchText", windowKind("JEI"), ""),
                () -> windowKind("CHARACTER") != null && windowKind("INVENTORY") != null, () -> {}, 6);
        add("pack-close", InWorldGameplayHarness::closeWindows, () -> windowKind("INVENTORY") == null, () -> {}, 5);
        addPackCreativeSearch();
        addContainer("ae2-sky_stone_chest", "ae2:sky_stone_chest", 0);
        addContainer("ae2-drive", "ae2:drive", 0);
        addContainer("sophisticated-barrel", "sophisticatedstorage:barrel", 0);
        addContainer("powah-furnator", "powah:furnator_basic", 0);
        if (SCENARIO.equals("atm10")) {
            addItemIntegration("pack-chipped", "rechiseled:chisel");
            addItemIntegration("pack-create", "rechiseled:chisel");
        }
        for (var furniture : FurnitureFixture.values()) {
            if (SCENARIO.equals("atm10") || furniture == FurnitureFixture.MACAW)
                addContainer(furniture.label, furniture.block, 0);
        }
    }

    private static void addPackCreativeSearch() {
        add("pack-mode-creative", () -> server(() -> { command("gamemode creative @a"); return null; }),
            () -> taskDone() && infiniteItems(), () -> {}, 8);
        add("pack-creative", () -> InventoryDesktopScreen.openOrToggleCreative(mc),
            () -> windowKind("CREATIVE") != null, () -> {
                if (SCENARIO.equals("atm11")) {
                    var tab = (net.minecraft.world.item.CreativeModeTab) registryValue("CREATIVE_MODE_TAB", "theurgy:theurgy");
                    // The last item follows both duplicates in Theurgy's generator. Check it to catch early returns.
                    for (String path : List.of("list_filter", "attribute_filter", "the_hermetica")) {
                        var item = (net.minecraft.world.item.Item) registryValue("ITEM", "theurgy:" + path);
                        check("pack-theurgy-" + path, tab != null && item != null && tab.getDisplayItems().stream()
                            .filter(stack -> stack.is(item)).count() == 1);
                    }
                }
                capture("pack-creative");
            }, 16);
        boolean ordinarySearch = SCENARIO.equals("tabfocus");
        if (!ordinarySearch) add("pack-creative-bottom-tab", () -> {
            var window = windowKind("CREATIVE");
            var page = (List<?>) call(screen(), "creativeTabsForPage", window);
            String control = SCENARIO.equals("atm10") ? "DarkModeButton" : "AetherIIGuidebook";
            var type = ClassFor("com.salts_inventory_update.compat.nativewindows." + control);
            Object panel = ((List<?>) field(window, "builtinAttachments")).stream().filter(type::isInstance).findFirst().orElseThrow();
            var region = (DesktopWindowRegion) ((List<?>) field(panel, "area")).get(0);
            int top = number(window, "y") + region.y();
            boolean clear = top + region.height() <= mc.getWindow().getGuiScaledHeight();
            Object center = null;
            for (var placement : page) {
                var rect = call(screen(), "creativeTabRect", window, placement);
                if ((boolean) call(rect, "topRow")) continue;
                clear &= number(rect, "y") + number(rect, "height") <= top;
                if (number(rect, "column") == 3) center = rect;
            }
            check("pack-creative-clear-tabs", clear && center != null);
            clickAt(number(center, "x") + number(center, "width") / 2, number(center, "y") + number(center, "height") / 2);
        }, () -> true, () -> {
            var window = windowKind("CREATIVE");
            var selected = call(screen(), "selectedCreativeTab", window);
            var page = (List<?>) call(screen(), "creativeTabsForPage", window);
            check("pack-creative-bottom-hit", page.stream().anyMatch(placement -> {
                var rect = call(screen(), "creativeTabRect", window, placement);
                return !(boolean) call(rect, "topRow") && number(rect, "column") == 3 && call(placement, "tab") == selected;
            }));
        }, 6);
        addCreativeTabCheck("Search");
        boolean star = ordinarySearch && VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
        String query = star ? "atm star" : "crafting table";
        add("pack-creative-type", () -> {
            if (ordinarySearch) {
                check("creative-auto-focus", field(screen(), "editingCreativeSearchWindow") == windowKind("CREATIVE"));
            } else {
                check("pack-creative-manual-focus", field(screen(), "editingCreativeSearchWindow") == null);
                var rect = call(screen(), "creativeSearchRect", windowKind("CREATIVE"));
                clickAt(number(rect, "x") + 5, number(rect, "y") + 4);
            }
            CreativeInput.type(screen(), query, VersionInfo.MINECRAFT_VERSION.startsWith("1."));
        }, () -> query.equals(field(windowKind("CREATIVE"), "creativeSearch")), () -> {
            Object owner = windowKind("CREATIVE");
            check("pack-creative-result", field(screen(), "editingCreativeSearchWindow") == owner
                && ((Collection<?>) call(screen(), "creativeVisibleItems", owner)).stream()
                    .anyMatch(item -> ((ItemStack) item).is(star
                            ? (net.minecraft.world.item.Item) registryValue("ITEM", "allthetweaks:atm_star")
                            : Items.CRAFTING_TABLE)));
            capture("pack-creative-filter");
        }, 12);
        add("pack-creative-secondary", () -> {
            Object rect = call(screen(), "creativeSearchRect", windowKind("CREATIVE"));
            double x = number(rect, "x") + 5, y = number(rect, "y") + 4;
            mouse("mouseClicked", x, y, right(), 0, 0);
            mouse("mouseReleased", x, y, right(), 0, 0);
        }, () -> true, () -> {
            Object owner = windowKind("CREATIVE");
            // The XyCraft focus mixin ships only with the ATM10 build.
            String expected = SCENARIO.equals("atm10") ? "" : query;
            check("pack-creative-right-click", expected.equals(field(owner, "creativeSearch"))
                && field(screen(), "editingCreativeSearchWindow") == owner && carried() == 0);
        }, 6);
        add("pack-mode-survival", () -> {
            closeWindows();
            server(() -> { command("gamemode survival @a"); return null; });
        }, () -> taskDone() && !infiniteItems() && nativeScreen() == null, () -> {}, 8);
    }

    private static void addEnergyTank(boolean pump) {
        var meters = EnergizedFixture.Meter.forMachine(pump);
        String prefix = pump ? "energy-pump" : "energy";
        add(prefix + "-water", () -> server(() -> {
            if (!meters.get(0).matches(serverMenu(), 0)) throw new IllegalStateException("Expected empty tank");
            player().getInventory().setItem(9, new ItemStack(Items.WATER_BUCKET));
            player().inventoryMenu.broadcastFullState();
            return null;
        }), () -> taskDone() && mc.player.inventoryMenu.getSlot(9).getItem().is(Items.WATER_BUCKET), () -> {}, 6);
        addTankInventory(prefix);
        add(prefix + "-water-pickup", () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                && tankCursor((ItemStack) field(screen(), "sharedCarried"), false), () -> {}, 6);
        for (var meter : meters) for (boolean fill : List.of(true, false)) {
            String label = meter.label(fill);
            int amount = fill ? 1000 : 0;
            add(label, () -> {
                int x = number(activeWindow, "x") + meter.desktopX(number(activeWindow, "width"));
                int y = number(activeWindow, "y") + 47;
                mouse("mouseClicked", x, y, fill ? left() : right(), 0, 0);
                mouse("mouseReleased", x, y, fill ? left() : right(), 0, 0);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations() && meter.matches(currentSession().menu(), amount)
                    && tankCursor((ItemStack) field(screen(), "sharedCarried"), fill), () -> capture(label), 10);
            add(label + "-authority", () -> server(() -> meter.matches(serverMenu(), amount)
                    && tankCursor(player().inventoryMenu.getCarried(), fill)),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 3);
        }
        add(prefix + "-water-return", InWorldGameplayHarness::storeInPlayer, () -> !DesktopContainerClient.hasPendingSlotMutations()
                && carried() == 0 && tankCursor(mc.player.inventoryMenu.getSlot(9).getItem(), false), () -> {}, 6);
    }

    private static void addStickOptions(StickFixture network) {
        var shortcut = new StickFixture.Shortcut(VersionInfo.MINECRAFT_VERSION);
        add(network.label + "-options", shortcut::open, () -> shortcut.ready(nativeScreen()), () -> {
            check(network.label + "-native", sessions().isEmpty() && mc.player.containerMenu == mc.player.inventoryMenu);
            capture(network.label + "-options");
        }, 6);
        add(network.label + "-horizontal", () -> StickFixture.change(nativeScreen(), (x, y) -> {
            mouseOn(nativeScreen(), "mouseClicked", x, y, left(), 0, 0);
            mouseOn(nativeScreen(), "mouseReleased", x, y, left(), 0, 0);
        }), () -> StickFixture.horizontal(mc.player.getMainHandItem()), () -> capture(network.label + "-horizontal"), 7);
        add(network.label + "-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
        add(network.label + "-verify", () -> server(() -> network.linked(player().getMainHandItem(), origin)
                && StickFixture.horizontal(player().getMainHandItem())), InWorldGameplayHarness::taskDone,
                () -> check(network.label + "-persisted", Boolean.TRUE.equals(task.join())), 4);
        add(network.label + "-reopen", shortcut::open, () -> shortcut.ready(nativeScreen())
                && StickFixture.horizontal(mc.player.getMainHandItem()), () -> capture(network.label + "-reopen"), 6);
        add(network.label + "-end", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
    }

    private static void addRefinedStick() {
        var item = (net.minecraft.world.item.Item) registryValue("ITEM", StickFixture.ITEM);
        add("rs-stick-equip", () -> server(() -> {
            RefinedFixture.prepareHeld(player(), serverLevel(player()), origin, item,
                    key -> (net.minecraft.world.level.block.Block) registryValue("BLOCK", key));
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().is(item),
                () -> StickFixture.REFINED.inspect(mc, mc.player.getMainHandItem(), false), 24);
        boolean sneak = VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
        if (sneak) add("rs-stick-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), () -> {}, 6);
        add("rs-stick-bind", () -> {
            try { StickFixture.bindController(mc, origin); }
            finally { if (sneak) mc.options.keyShift.setDown(false); }
        }, () -> StickFixture.REFINED.linked(mc.player.getMainHandItem(), origin), () -> {
            StickFixture.REFINED.inspect(mc, mc.player.getMainHandItem(), true);
            check("rs-stick-tooltip", mc.player.getMainHandItem().is(item));
        }, 6);
        add("rs-stick-link", () -> server(() -> StickFixture.REFINED.linked(player().getMainHandItem(), origin)),
                InWorldGameplayHarness::taskDone, () -> check("rs-stick-authority", Boolean.TRUE.equals(task.join())), 4);
        addStickOptions(StickFixture.REFINED);
    }

    private static boolean gearLocked(net.minecraft.world.entity.player.Player player, int slot) {
        return (boolean) call(ClassFor("com.salts_inventory_update.compat.curios.CurioItemSources"),
                "locked", player, RefinedGear.GROUP, slot);
    }

    private static void addDrawerActions(String label, String id) {
        String version = VersionInfo.MINECRAFT_VERSION;
        if (id.equals(DrawerFixture.OAK)) {
            if (!version.equals("1.20.1")) {
                add(label + "-priority", () -> {
                    clickProjected(new DesktopWindowBounds(115, 30, 50, 16), -1);
                    CreativeInput.type(screen(), "47", version.startsWith("1."));
                }, () -> true, () -> capture(label + "-priority"), 10);
                add(label + "-priority-authority", () -> server(() -> DrawerFixture.priority(serverLevel(player()), origin)),
                        InWorldGameplayHarness::taskDone, () -> check(label + "-priority-server", Boolean.TRUE.equals(task.join())), 4);
            }
            add(label + "-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {}, 5);
            add(label + "-pickup", () -> {
                var point = slotPoint(0, 9, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> carried() == 1, () -> {}, 6);
            add(label + "-upgraded", () -> clickProjected(new DesktopWindowBounds(9, 69, 18, 18),
                    DrawerFixture.upgrade(activeSession.menu()).index),
                    () -> carried() == 0 && DrawerFixture.upgrade(activeSession.menu()).getItem()
                            .is((net.minecraft.world.item.Item) registryValue("ITEM", DrawerFixture.COPPER)),
                    () -> capture(label + "-upgraded"), 8);
            add(label + "-upgrade-authority", () -> server(() -> DrawerFixture.upgrade(serverMenu()).getItem()
                            .is((net.minecraft.world.item.Item) registryValue("ITEM", DrawerFixture.COPPER))
                            && player().getInventory().getItem(9).isEmpty() && player().inventoryMenu.getCarried().isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-upgrade-server", Boolean.TRUE.equals(task.join())), 4);
        }
        if (!id.equals(DrawerFixture.ARMORY)) return;
        add(label + "-filter", () -> {
            clickProjected(new DesktopWindowBounds(96, 4, 72, 12), -1);
            CreativeInput.type(screen(), "sword", version.startsWith("1."));
        }, () -> DrawerFixture.filtered(activeSession.menu(), 0), () -> capture(label + "-filter"), 9);
        add(label + "-scrolled", () -> clickProjected(new DesktopWindowBounds(164, 87, 1, 1), -1),
                () -> DrawerFixture.filtered(activeSession.menu(), 1), () -> capture(label + "-scrolled"), 9);
        add(label + "-view-authority", () -> server(() -> DrawerFixture.filtered(serverMenu(), 1)),
                InWorldGameplayHarness::taskDone, () -> check(label + "-view-server", Boolean.TRUE.equals(task.join())), 4);
        var first = new DesktopWindowBounds(7, 18, 18, 18);
        add(label + "-pickup", () -> clickProjected(first, 0),
                () -> ((ItemStack) field(screen(), "sharedCarried")).is(Items.DIAMOND_SWORD), () -> {}, 7);
        add(label + "-pickup-authority", () -> server(() -> player().inventoryMenu.getCarried().is(Items.DIAMOND_SWORD)),
                InWorldGameplayHarness::taskDone, () -> check(label + "-pickup-server", Boolean.TRUE.equals(task.join())), 4);
        add(label + "-return", () -> clickProjected(first, 0),
                () -> carried() == 0 && DrawerFixture.filtered(activeSession.menu(), 1), () -> {}, 7);
    }

    private static void addDank(String label, String id) {
        add(label + "-fixture", () -> server(() -> {
            var p = player();
            p.getInventory().clearContent();
            if (id.equals(DankFixture.ITEM)) DankFixture.seed(p);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                    new ItemStack((net.minecraft.world.item.Item) registryValue("ITEM", id)));
            p.inventoryMenu.broadcastFullState();
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().is((net.minecraft.world.item.Item) registryValue("ITEM", id)),
                () -> {}, 8);
        add(label + "-open", () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                () -> sessions().size() == 1 && windowSession(sessions().get(0).sessionId()) != null, () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check(label + "-captured-session", activeSession.menu() != null && carried() == 0);
            String menuId = VersionInfo.MINECRAFT_VERSION.equals("1.20.1")
                    ? id.replace("dankstorage:dank_", "dankstorage:portable_dank_") : id;
            check(label + "-menu-type", activeSession.menu().getType() == registryValue("MENU", menuId));
            check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
            check(label + "-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
            capture(label);
        }, 15);
        add(label + "-lock", () -> server(() ->
                com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())),
                InWorldGameplayHarness::taskDone, () -> check(label + "-locked", Boolean.TRUE.equals(task.join())), 4);
        if (id.equals(DankFixture.ITEM)) addDankControls();
        add(label + "-session-closed", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 5);
        add(label + "-release", () -> server(() -> player().getMainHandItem().is((net.minecraft.world.item.Item) registryValue("ITEM", id))
                && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())
                && player().inventoryMenu.getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                () -> check(label + "-released", Boolean.TRUE.equals(task.join())), 4);
        if (id.equals(DankFixture.ITEM)) addDankDock();
    }

    private static void addDankControls() {
        add("dank-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {}, 5);
        // Opening the player inventory focuses it. Select the bag as the transfer
        // destination before shift-clicking, or SIU correctly targets the hotbar.
        add("dank-focus", () -> {
            var bag = screen().workspaceAccess().windows().stream().map(DesktopWorkspaceWindow::handle)
                    .filter(handle -> handle.state().instanceId().equals(field(activeWindow, "apiInstanceId")))
                    .findFirst().orElseThrow();
            if (!bag.request(DesktopWindowAction.FOCUS))
                throw new IllegalStateException("Cannot focus the Dank Storage window");
        }, () -> call(screen(), "focusedWindow") == activeWindow, () -> {}, 3);
        for (int source : List.of(9, 10)) {
            add("dank-transfer-" + source, () -> {
                if (call(screen(), "focusedWindow") != activeWindow)
                    throw new IllegalStateException("Wrong Dank transfer target");
                var point = slotPoint(0, source, windowKind("INVENTORY"));
                HostedInput.shiftClick(screen(), VersionInfo.MINECRAFT_VERSION, point[0], point[1]);
            }, () -> DankFixture.contains(activeSession.menu(), source == 9 ? 64 : 97) && carried() == 0,
                    () -> {}, 7);
        }
        add("dank-player-point", () -> {
            var p = slotPoint(0, 9, windowKind("INVENTORY"));
            hudPointerAt(p[0], p[1]);
        }, () -> true, () -> {}, 4);
        add("dank-foreign-key", () -> DankFixture.lock(screen(), VersionInfo.MINECRAFT_VERSION),
                () -> true, () -> check("dank-player-not-locked", !DankFixture.locked(activeSession.menu())), 6);
        var slot = new DesktopWindowBounds(7, 17, 18, 18);
        add("dank-point", () -> {
            var p = projectedPoint(slot, 0);
            hudPointerAt(p[0], p[1]);
        }, () -> true, () -> capture("dank-count"), 7);
        add("dank-ghost", () -> DankFixture.lock(screen(), VersionInfo.MINECRAFT_VERSION),
                () -> DankFixture.locked(activeSession.menu()), () -> capture("dank-ghost"), 8);
        String version = VersionInfo.MINECRAFT_VERSION;
        var lock = new DesktopWindowBounds(DankFixture.frequencyButtonX(version), 4, 12, 12);
        boolean[] locked = new boolean[1];
        add("dank-frequency-toggle", () -> {
            locked[0] = DankFixture.privateFrequency(activeSession.menu(), version);
            clickProjected(lock, -1);
        }, () -> DankFixture.privateFrequency(activeSession.menu(), version) != locked[0],
                () -> capture("dank-frequency-toggle"), 6);
        add("dank-frequency-restore", () -> clickProjected(lock, -1),
                () -> DankFixture.privateFrequency(activeSession.menu(), version) == locked[0], () -> {}, 6);
        add("dank-frequency-type", () -> {
            clickProjected(new DesktopWindowBounds(92, 38, 56, 8), -1);
            CreativeInput.type(screen(), "99", version.startsWith("1."));
        }, () -> DankFixture.unavailableFrequency(activeSession.menu(), version),
                () -> capture("dank-frequency-unavailable"), 7);
        add("dank-frequency-save", () -> clickProjected(new DesktopWindowBounds(157, 36, 10, 10), -1),
                () -> DankFixture.contains(activeSession.menu(), 97), () -> {}, 6);
        add("dank-frequency-authority", () -> server(() -> DankFixture.persisted(player(), serverMenu())
                        && DankFixture.privateFrequency(serverMenu(), version) == locked[0]
                        && DankFixture.unavailableFrequency(serverMenu(), version)),
                InWorldGameplayHarness::taskDone, () -> check("dank-frequency-server", Boolean.TRUE.equals(task.join())), 5);
        if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) {
            add("dank-sort", () -> clickProjected(new DesktopWindowBounds(143, 4, 26, 12), -1), () -> true, () -> {}, 7);
            add("dank-authority", () -> server(() -> DankFixture.persisted(player(), serverMenu())),
                    InWorldGameplayHarness::taskDone, () -> check("dank-server", Boolean.TRUE.equals(task.join())), 5);
            return;
        }
        var config = new DesktopWindowBounds(157, 4, 12, 12);
        var sort = new DesktopWindowBounds(-89, 24, 90, 16);
        var auto = new DesktopWindowBounds(-89, 44, 90, 16);
        Object[] before = new Object[2];
        add("dank-config", () -> {
            before[0] = DankFixture.sorting(activeSession.menu());
            before[1] = DankFixture.auto(activeSession.menu());
            clickProjected(config, -1);
        }, () -> !((DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout")).placements(auto).isEmpty(),
                () -> capture("dank-config"), 6);
        add("dank-sort", () -> clickProjected(sort, -1),
                () -> !before[0].equals(DankFixture.sorting(activeSession.menu())), () -> {}, 7);
        add("dank-auto", () -> clickProjected(auto, -1),
                () -> !before[1].equals(DankFixture.auto(activeSession.menu())), () -> capture("dank-auto"), 7);
        add("dank-hide", () -> clickProjected(config, -1),
                () -> ((DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout")).placements(sort).isEmpty(),
                () -> {}, 5);
        add("dank-authority", () -> server(() -> DankFixture.persisted(player(), serverMenu())
                        && !before[0].equals(DankFixture.sorting(serverMenu())) && !before[1].equals(DankFixture.auto(serverMenu()))),
                InWorldGameplayHarness::taskDone, () -> check("dank-server", Boolean.TRUE.equals(task.join())), 5);
    }

    private static void addDankDock() {
        add("dank-place", () -> server(() -> {
            var dock = (net.minecraft.world.level.block.Block) registryValue("BLOCK", DankFixture.DOCK);
            serverLevel(player()).setBlockAndUpdate(origin, dock.defaultBlockState());
            return null;
        }), () -> taskDone() && mc.level.getBlockState(origin).getBlock() == registryValue("BLOCK", DankFixture.DOCK),
                () -> {}, 7);
        add("dank-insert", () -> DankFixture.useDock(mc, origin),
                () -> mc.player.getMainHandItem().isEmpty() && sessions().isEmpty(), () -> {}, 8);
        add("dank-reopen", () -> DankFixture.useDock(mc, origin),
                () -> sessions().size() == 1 && windowSession(sessions().get(0).sessionId()) != null,
                () -> {
                    activeSession = sessions().get(0);
                    activeWindow = windowSession(activeSession.sessionId());
                    check("dank-dock-type", activeSession.menu().getType() == registryValue("MENU", DankFixture.ITEM));
                }, 13);
        add("dank-dock-contents", () -> {},
                () -> DankFixture.contains(activeSession.menu(), 97) && DankFixture.locked(activeSession.menu()),
                () -> capture("dank-dock"), 4);
        add("dank-dock-authority", () -> server(() -> DankFixture.persisted(player(), serverMenu())
                        && player().getMainHandItem().isEmpty()
                        && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())),
                InWorldGameplayHarness::taskDone, () -> check("dank-dock-server", Boolean.TRUE.equals(task.join())), 5);
        add("dank-dock-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {}, 5);
        boolean modern = !VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
        if (modern) addDankDockAuto(false);
        var slot = new DesktopWindowBounds(7, 17, 18, 18);
        for (int target : List.of(9, 10)) {
            add("dank-extract-" + target, () -> clickProjected(slot, 0),
                    () -> DankFixture.returned((ItemStack) field(screen(), "sharedCarried"), target), () -> {}, 5);
            add("dank-return-" + target, () -> {
                var p = slotPoint(0, target, windowKind("INVENTORY"));
                clickAt(p[0], p[1]);
            }, () -> carried() == 0 && DankFixture.returned(mc.player.getInventory().getItem(target), target)
                    && DankFixture.contains(activeSession.menu(), target == 9 ? 33 : 0), () -> {}, 5);
        }
        add("dank-empty-filter", () -> {
            var p = projectedPoint(slot, 0);
            hudPointerAt(p[0], p[1]);
        }, () -> DankFixture.locked(activeSession.menu()), () -> capture("dank-empty-filter"), 6);
        add("dank-unlock", () -> DankFixture.lock(screen(), VersionInfo.MINECRAFT_VERSION),
                () -> !DankFixture.locked(activeSession.menu()), () -> capture("dank-cleared"), 8);
        add("dank-clear-authority", () -> server(() -> DankFixture.cleared(player(), serverMenu())),
                InWorldGameplayHarness::taskDone, () -> check("dank-cleared-server", Boolean.TRUE.equals(task.join())), 5);
        if (modern) {
            // The native sort rebuilds reservations from occupied stacks only.
            // Emptying a reserved slot while Auto Sort is on clears its lock.
            addDankDockAuto(true);
            Runnable playerSlot = () -> {
                var p = slotPoint(0, 10, windowKind("INVENTORY"));
                clickAt(p[0], p[1]);
            };
            add("dank-repick", playerSlot, () -> DankFixture.returned((ItemStack) field(screen(), "sharedCarried"), 10), () -> {}, 5);
            add("dank-refill", () -> clickProjected(slot, 0),
                    () -> carried() == 0 && DankFixture.contains(activeSession.menu(), 33), () -> {}, 5);
            add("dank-repoint", () -> {
                var p = projectedPoint(slot, 0);
                hudPointerAt(p[0], p[1]);
            }, () -> true, () -> {}, 5);
            add("dank-relock", () -> DankFixture.lock(screen(), VersionInfo.MINECRAFT_VERSION),
                    () -> DankFixture.locked(activeSession.menu()), () -> {}, 7);
            add("dank-redrain", () -> clickProjected(slot, 0),
                    () -> DankFixture.returned((ItemStack) field(screen(), "sharedCarried"), 10), () -> {}, 5);
            add("dank-auto-clear", playerSlot, () -> carried() == 0 && DankFixture.contains(activeSession.menu(), 0)
                    && !DankFixture.locked(activeSession.menu()), () -> capture("dank-auto-clear"), 7);
            add("dank-auto-authority", () -> server(() -> DankFixture.auto(serverMenu()) && DankFixture.cleared(player(), serverMenu())),
                    InWorldGameplayHarness::taskDone, () -> check("dank-auto-server", Boolean.TRUE.equals(task.join())), 5);
        }
        add("dank-dock-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 5);
    }

    private static void addDankDockAuto(boolean enabled) {
        var config = new DesktopWindowBounds(157, 4, 12, 12);
        var auto = new DesktopWindowBounds(-89, 44, 90, 16);
        String label = "dank-dock-auto-" + enabled;
        add(label + "-open", () -> clickProjected(config, -1),
                () -> !((DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout")).placements(auto).isEmpty(),
                () -> {}, 5);
        add(label, () -> {
            if (DankFixture.auto(activeSession.menu()) != enabled) clickProjected(auto, -1);
        }, () -> DankFixture.auto(activeSession.menu()) == enabled, () -> {}, 6);
        add(label + "-hide", () -> clickProjected(config, -1),
                () -> ((DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout")).placements(auto).isEmpty(),
                () -> {}, 5);
    }

    private static void addRefinedItem(String label, String id) {
        boolean equipped = label.startsWith("rs-worn-");
        add(label + "-fixture", () -> server(() -> {
            RefinedFixture.prepareHeld(player(), serverLevel(player()), origin,
                    (net.minecraft.world.item.Item) registryValue("ITEM", id),
                    name -> (net.minecraft.world.level.block.Block) registryValue("BLOCK", name));
            if (label.equals(RefinedFixture.CRAFTING)) {
                for (var upgrade : RefinedFixture.UPGRADES)
                    player().getInventory().setItem(upgrade.source(), new ItemStack(
                            (net.minecraft.world.item.Item) registryValue("ITEM", upgrade.id())));
                player().getInventory().setItem(15, new ItemStack(Items.IRON_INGOT, 9));
                player().inventoryMenu.broadcastChanges();
            }
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().is((net.minecraft.world.item.Item) registryValue("ITEM", id)),
                () -> {}, 24);
        if (RefinedFixture.wireless(label)) {
            add(label + "-sneak", () -> mc.options.keyShift.setDown(true),
                    () -> mc.player.isShiftKeyDown(), () -> {}, 5);
            add(label + "-bound", () -> RefinedFixture.bind(mc, origin),
                    () -> RefinedFixture.bound(mc.player.getMainHandItem()), () -> mc.options.keyShift.setDown(false), 6);
            add(label + "-release", () -> {}, () -> !mc.player.isShiftKeyDown(), () -> {}, 5);
        }
        if (equipped) add(label + "-equipped", () -> server(() -> {
            RefinedGear.exchange(player());
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().isEmpty()
                && RefinedGear.equipped(mc.player).is((net.minecraft.world.item.Item) registryValue("ITEM", id)), () -> {}, 8);
        add("open-" + label, () -> {
            if (equipped) RefinedGear.open(label);
            else mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
        },
                () -> sessions().size() == 1 && windowSession(sessions().get(0).sessionId()) != null, () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check(label + "-captured-session", activeSession.menu() != null && carried() == 0);
            check(label + "-menu-type", activeSession.menu().getType() == registryValue("MENU", RefinedFixture.menu(label)));
            check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
            check(label + "-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
            capture(label);
        }, 12);
        if (equipped) add(label + "-lock", () -> server(() -> gearLocked(player(), RefinedGear.INDEX)
                && !gearLocked(player(), 0) && player().getMainHandItem().isEmpty()
                && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())),
                InWorldGameplayHarness::taskDone, () -> check(label + "-locked", Boolean.TRUE.equals(task.join())
                        && (label.endsWith("_monitor") || gearLocked(mc.player, RefinedGear.INDEX))
                        && !gearLocked(mc.player, 0)), 4);
        if (label.startsWith("rs-classic-")) add(label + "-lock", () -> server(() ->
                com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())),
                InWorldGameplayHarness::taskDone, () -> check(label + "-locked", Boolean.TRUE.equals(task.join())), 3);
        if (RefinedFixture.classicUpgrade(label)) {
            // The publisher ignores releases during the first 20 renders.
            add(label + "-ready", () -> {}, () -> carried() == 0, () -> {}, 25);
            add(label + "-select", () -> {
                var slot = RefinedFixture.classicSelector(activeSession.menu());
                var context = call(screen(), "apiContext", activeWindow, null, 0, 0);
                // ClassicLayout removes the image's four-pixel border.
                clickAt(((Number) call(context, "contentX")).intValue() + slot.x + 4,
                        ((Number) call(context, "contentY")).intValue() + slot.y + 4);
            }, () -> RefinedFixture.classicSelected(mc.player.getMainHandItem()) && carried() == 0,
                    () -> capture(label + "-selected"), 8);
            add(label + "-authority", () -> server(() -> RefinedFixture.classicSelected(player().getMainHandItem())
                    && com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())
                    && serverMenu().getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                    () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 4);
        }
        if (label.equals(RefinedFixture.CRAFTING)) {
            for (var upgrade : RefinedFixture.UPGRADES) addRefinedUpgrade(upgrade);
            addRefinedRecipe("crafting", Items.IRON_BLOCK, "crafting");
            addRefinedSourceGuard();
        }
        add(label + "-session-closed", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 5);
        if (equipped) add(label + "-unequip", () -> server(() -> {
            if (gearLocked(player(), RefinedGear.INDEX)) return false;
            RefinedGear.exchange(player());
            return true;
        }), () -> taskDone() && !gearLocked(mc.player, RefinedGear.INDEX)
                && mc.player.getMainHandItem().is((net.minecraft.world.item.Item) registryValue("ITEM", id)),
                () -> check(label + "-released", Boolean.TRUE.equals(task.join()) && RefinedGear.equipped(mc.player).isEmpty()), 8);
        add(label + "-retention", () -> server(() -> {
            var hand = player().getMainHandItem();
            return hand.is((net.minecraft.world.item.Item) registryValue("ITEM", id))
                    && (!RefinedFixture.wireless(label) || RefinedFixture.bound(hand))
                    && (!RefinedFixture.classicUpgrade(label) || RefinedFixture.classicSelected(hand))
                    && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())
                    && player().containerMenu == player().inventoryMenu && player().inventoryMenu.getCarried().isEmpty();
        }), InWorldGameplayHarness::taskDone, () -> check(label + "-retained", Boolean.TRUE.equals(task.join())), 3);
    }

    private static boolean refinedMenu(String id) {
        return sessions().size() == 1 && sessions().get(0).menu().getType() == registryValue("MENU", id)
                && windowSession(sessions().get(0).sessionId()) != null;
    }

    private static void adoptRefinedMenu() {
        if (activeSession.sourceKey().isEmpty() || !activeSession.sourceKey().equals(sessions().get(0).sourceKey()))
            throw new IllegalStateException("Lost the wireless grid source while changing menus");
        activeSession = sessions().get(0);
        activeWindow = windowSession(activeSession.sessionId());
    }

    private static void addRefinedPreview() {
        String label = RefinedFixture.PREVIEW;
        add(label + "-pattern", () -> server(() -> {
            RefinedFixture.preparePreview(player(), serverLevel(player()), origin,
                    id -> (net.minecraft.world.level.block.Block) registryValue("BLOCK", id));
            return null;
        }), InWorldGameplayHarness::taskDone, () -> {}, 24);
        add(label + "-request", () -> server(() -> {
            RefinedFixture.requestPreview(player(), serverLevel(player()), origin);
            return null;
        }), () -> taskDone() && nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> owner
                && owner.getMenu() == mc.player.containerMenu && RefinedFixture.previewReady(owner.getMenu()), () -> {
            check(label + "-native", sessions().isEmpty()
                    && mc.player.containerMenu.getType() == registryValue("MENU", RefinedFixture.PREVIEW_MENU)
                    && nativeScreen().getClass().getSimpleName().equals("AutocraftingPreviewScreen"));
            capture(label);
        }, 12);
        add(label + "-close", () -> ((net.minecraft.client.gui.screens.Screen) nativeScreen()).onClose(),
                () -> nativeScreen() == null && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 5);
        add(label + "-authority", () -> server(() -> player().containerMenu == player().inventoryMenu
                        && player().inventoryMenu.getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                () -> check(label + "-server", sessions().isEmpty() && Boolean.TRUE.equals(task.join())), 3);
    }

    private static void addRefinedUpgrade(RefinedFixture.Upgrade upgrade) {
        String action = upgrade.action();
        add(action + "-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null, () -> {}, 5);
        add(action + "-pickup", () -> {
            focusRefinedInventory();
            var point = slotPoint(0, upgrade.source(), windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
        add(action + "-install", () -> {
            var point = slotPoint(upgrade.socket(currentSession().menu()).index);
            clickAt(point[0], point[1]);
        }, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                && upgrade.socket(currentSession().menu()).getItem().is(
                        (net.minecraft.world.item.Item) registryValue("ITEM", upgrade.id())),
                () -> capture(action + "-installed"), 10);
        add(action + "-open", () -> clickRefinedUpgradeButton(upgrade, false), () -> refinedMenu(upgrade.id()), () -> {
            adoptRefinedMenu();
            check(action + "-owned", field(activeWindow, "apiDefinition") != null && carried() == 0);
            check(action + "-editor-lock", com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player));
            capture(upgrade.label() + "-upgrade");
        }, 10);
        add(action + "-select", () -> {
            if (upgrade.magnet()) {
                clickRefinedUpgradeButton(upgrade, true);
                return;
            }
            Object context = call(screen(), "apiContext", activeWindow, null, 0, 0);
            // First main row, first selector. Its native origin is (23,81)
            // and the upgrade editor trims the standard (19,4) margin.
            clickAt(((Number) call(context, "contentX")).intValue() + 12, ((Number) call(context, "contentY")).intValue() + 85);
        }, () -> upgrade.selected(field(field(activeWindow, "apiState"), "screen")) && carried() == 0,
                () -> capture(upgrade.label() + "-selected"), 8);
        add(action + "-return", () -> {
            Object context = call(screen(), "apiContext", activeWindow, null, 0, 0);
            int center = upgrade.magnet() ? ((Number) call(context, "contentWidth")).intValue() - 34 : 34;
            clickAt(((Number) call(context, "contentX")).intValue() + center, ((Number) call(context, "contentY")).intValue() + 6);
        }, () -> refinedMenu(RefinedFixture.menu(RefinedFixture.CRAFTING)), InWorldGameplayHarness::adoptRefinedMenu, 10);
        add(action + "-authority", () -> server(() -> upgrade.stored(serverMenu(),
                (net.minecraft.world.item.Item) registryValue("ITEM", upgrade.id()))
                && com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())
                && player().getInventory().getItem(upgrade.source()).isEmpty() && player().inventoryMenu.getCarried().isEmpty()),
                InWorldGameplayHarness::taskDone, () -> check(action + "-server", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void clickRefinedUpgradeButton(RefinedFixture.Upgrade upgrade, boolean magnetTarget) {
        var owner = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
                field(field(activeWindow, "apiState"), "screen");
        var button = magnetTarget ? RefinedFixture.magnetTarget(owner) : upgrade.button(owner);
        var layout = (com.salts_inventory_update.api.client.desktop.DesktopNativeLayout)
                call(field(activeWindow, "apiDefinition"), "layout");
        var region = layout.placements(new com.salts_inventory_update.api.client.desktop.DesktopWindowBounds(
                button.getX() - number(owner, "leftPos"), button.getY() - number(owner, "topPos"), 18, 18)).get(0);
        if (!region.exterior()) throw new IllegalStateException("Wireless action should be outside the grid");
        double x = number(activeWindow, "x") + region.bounds().x() + 9;
        double y = number(activeWindow, "y") + region.bounds().y() + 9;
        check(upgrade.action() + (magnetTarget ? "-toggle-hit" : "-editor-hit"), button.active
                && Boolean.TRUE.equals(call(screen(), "apiExternalRegionContains", activeWindow, x, y))
                && call(screen(), "windowAt", x, y) == activeWindow);
        clickAt(x, y);
    }

    private static void clickPriorityDialog(int x, int y) {
        clickAmountDialog("PriorityScreen", x, y);
    }

    private static void clickAmountDialog(String type, int x, int y) {
        var dialog = nativeScreen();
        if (dialog == null || !dialog.getClass().getSimpleName().equals(type))
            throw new IllegalStateException("Missing native dialog " + type);
        double px = number(dialog, "leftPos") + x;
        double py = number(dialog, "topPos") + y;
        mouseOn(dialog, "mouseClicked", px, py, left(), 0, 0);
        mouseOn(dialog, "mouseReleased", px, py, left(), 0, 0);
    }

    private static void addRefinedSourceGuard() {
        add("rs-jei-source-guard", () -> server(() -> {
            var p = player();
            var source = p.getMainHandItem();
            var inventory = p.getInventory();
            if (source.isEmpty() || !inventory.getItem(16).isEmpty()
                    || !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(p)) return false;
            var before = source.copy();
            var resource = call(ClassFor("com.refinedmods.refinedstorage.common.support.resource.ItemResource"),
                    "ofItemStack", source);
            var slots = (List<?>) call(serverMenu(), "getCraftingMatrixSlots");
            var matrix = ((net.minecraft.world.inventory.Slot) slots.get(0)).container;
            var extracted = new boolean[2];
            inventory.setItem(16, before.copy());
            // Exercise RS's actual fallback twice without putting a wireless grid inside itself.
            com.salts_inventory_update.api.server.desktop.DesktopSessions.withSessionTransition(p, activeSession.sessionId(), () -> {
                extracted[0] = (boolean) call(matrix, "extractSingleItemFromPlayerInventory", p, resource);
                extracted[1] = (boolean) call(matrix, "extractSingleItemFromPlayerInventory", p, resource);
            });
            return extracted[0] && !extracted[1] && inventory.getItem(16).isEmpty()
                    && p.getMainHandItem() == source && ItemStack.matches(before, source)
                    && com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(p)
                    && refinedIngredients(serverMenu(), "crafting", true);
        }), InWorldGameplayHarness::taskDone,
                () -> check("rs-jei-source-protected", Boolean.TRUE.equals(task.join()) && carried() == 0), 4);
    }

    private static void addCookbookControls(String label) {
        add(label + "-list", () -> {}, () -> KitchenFixture.recipe(currentSession().menu(), label) >= 0, () -> {}, 7);
        add(label + "-select", () -> clickSlot(KitchenFixture.recipe(currentSession().menu(), label), left()),
                () -> KitchenFixture.selected(currentSession().menu(), label), () -> capture(label + "-selected"), 10);
        if (!KitchenFixture.crafts(label)) return;
        add(label + "-craft", () -> {
            var point = slotPoint(KitchenFixture.recipe(currentSession().menu(), label));
            HostedInput.shiftClick(screen(), VersionInfo.MINECRAFT_VERSION, point[0], point[1]);
        }, () -> VersionInfo.MINECRAFT_VERSION.startsWith("1.")
                ? KitchenFixture.cursorBread((ItemStack) field(screen(), "sharedCarried"))
                : KitchenFixture.crafted(mc.player) && carried() == 0, () -> {}, 12);
        // The older kitchen returns a batch to the cursor. 26.x deposits it directly.
        if (VersionInfo.MINECRAFT_VERSION.startsWith("1.")) {
            add(label + "-cursor", () -> server(() -> KitchenFixture.cursorBread(player().inventoryMenu.getCarried())),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-server-cursor", Boolean.TRUE.equals(task.join())), 4);
            add(label + "-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {}, 8);
            add(label + "-deposit", () -> {
                var point = slotPoint(0, 9, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> KitchenFixture.crafted(mc.player) && carried() == 0, () -> {}, 8);
        }
        add(label + "-delivered", () -> {}, () -> KitchenFixture.crafted(mc.player) && carried() == 0,
                () -> capture(label + "-crafted"), 6);
        add(label + "-verify", () -> server(() -> KitchenFixture.crafted(player())), InWorldGameplayHarness::taskDone,
                () -> check(label + "-server-bread", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void addKitchenControls(KitchenFixture fixture) {
        String label = fixture.label;
        add(label + "-populate", () -> server(() -> {
            fixture.seed(serverMenu());
            return fixture.loaded(serverMenu());
        }), () -> taskDone() && Boolean.TRUE.equals(task.join()) && fixture.loaded(currentSession().menu()),
                () -> capture(label + "-loaded"), 12);
        if (fixture == KitchenFixture.ELECTRIC_OVEN) add(label + "-energy", () -> {
            var point = projectedPoint(new DesktopWindowBounds(173, 22, 18, 70), -1);
            hudPointerAt(point[0], point[1]);
            call(screen(), "mouseMoved", point[0], point[1]);
        }, () -> true, () -> capture(label + "-energy"), 10);
        add(label + "-pickup", () -> clickSlot(fixture.slot, left()), () -> carried() == 3, () -> {}, 6);
        add(label + "-return", () -> clickSlot(fixture.slot, left()), () -> carried() == 0
                && fixture.loaded(currentSession().menu()), () -> {}, 6);
        add(label + "-transfer", () -> {
            var point = slotPoint(fixture.slot);
            HostedInput.shiftClick(screen(), VersionInfo.MINECRAFT_VERSION, point[0], point[1]);
        }, () -> carried() == 0 && !currentSession().menu().getSlot(fixture.slot).hasItem(), () -> {}, 6);
        add(label + "-verify", () -> server(() -> fixture.transferred(serverMenu(), player())),
                InWorldGameplayHarness::taskDone, () -> check(label + "-server-transfer", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void addFabricationDirective() {
        var item = (net.minecraft.world.item.Item) registryValue("ITEM", NeuralFixture.DIRECTIVE);
        add("directive-seed", () -> server(() -> {
            NeuralFixture.prepareDirective(player(), serverLevel(), origin, item);
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().is(item)
                && mc.level.getBlockState(origin.south()).is(mc.level.getBlockState(origin).getBlock()), () -> {}, 8);
        add("directive-copy", () -> NeuralFixture.useDirective(mc, origin),
                () -> NeuralFixture.copied(mc.player.getMainHandItem(), item),
                () -> check("directive-copy-item", sessions().isEmpty() && nativeScreen() == null), 8);
        add("directive-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        add("directive-paste", () -> NeuralFixture.useDirective(mc, origin.south()), () -> true,
                () -> mc.options.keyShift.setDown(false), 8);
        add("directive-authority", () -> server(() -> {
            NeuralFixture.storeDirective(player(), serverLevel(), origin);
            return true;
        }), () -> taskDone() && !mc.player.isShiftKeyDown() && NeuralFixture.copied(mc.player.getInventory().getItem(9), item),
                () -> check("directive-paste-server", Boolean.TRUE.equals(task.join()) && sessions().isEmpty()), 8);
        add("directive-open", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> {}, 8);
        add("directive-tooltip", () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            hudPointerAt(point[0], point[1]);
            call(screen(), "mouseMoved", point[0], point[1]);
        }, () -> true, () -> capture("directive-tooltip"), 10);
        add("directive-close", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 5);
    }

    private static void addLearnerHands() {
        var id = NeuralFixture.LEARNER;
        var item = (net.minecraft.world.item.Item) registryValue("ITEM", id);
        var off = net.minecraft.world.InteractionHand.OFF_HAND;
        add("learner-held-hud", () -> {}, () -> nativeScreen() == null && sessions().isEmpty()
                && NeuralFixture.copied(mc.player.getMainHandItem(), item), () -> capture("learner-held-hud"), 15);
        add("learner-swap", () -> server(() -> {
            NeuralFixture.swapHands(player());
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().isEmpty()
                && NeuralFixture.copied(mc.player.getItemInHand(off), item), () -> capture("learner-offhand-hud"), 15);
        add("learner-offhand-open", () -> mc.gameMode.useItem(mc.player, off), () -> sessions().size() == 1
                && windowSession(sessions().get(0).sessionId()) != null
                && NeuralFixture.loaded(sessions().get(0).menu(), id), () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check("learner-offhand-client", activeSession.menu().getType() == registryValue("MENU", id)
                    && com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(mc.player)
                    && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player));
            learnerPreview("neural-deep_learner-offhand");
            capture("neural-deep_learner-offhand");
        }, 22);
        add("learner-offhand-owner", () -> server(() -> NeuralFixture.loaded(serverMenu(), id)
                && com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(player())
                && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())),
                InWorldGameplayHarness::taskDone, () -> check("learner-offhand-server", Boolean.TRUE.equals(task.join())), 5);
        add("learner-offhand-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 6);
        add("learner-unswap", () -> server(() -> {
            if (com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(player())) return false;
            NeuralFixture.swapHands(player());
            return true;
        }), () -> taskDone() && mc.player.getItemInHand(off).isEmpty() && NeuralFixture.copied(mc.player.getMainHandItem(), item),
                () -> check("learner-offhand-released", Boolean.TRUE.equals(task.join())
                        && !com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(mc.player)), 8);
    }

    private static void learnerPreview(String label) {
        var source = field(field(activeWindow, "apiState"), "screen");
        check(label + "-preview", number(source, "numModels") == 2 && number(source, "selectedModel") == 0
                && Boolean.FALSE.equals(field(source, "emptyText")));
    }

    private static void addWornLearner() {
        var gear = NeuralFixture.GEAR;
        var id = NeuralFixture.LEARNER;
        var item = (net.minecraft.world.item.Item) registryValue("ITEM", id);
        String label = "neural-deep_learner-worn";
        add(label + "-equip", () -> server(() -> {
            gear.exchange(player());
            return null;
        }), () -> taskDone() && nativeScreen() == null && mc.player.getMainHandItem().isEmpty()
                && gear.equipped(mc.player).is(item), () -> {}, 8);
        add("learner-worn-hud", () -> {}, () -> nativeScreen() == null && sessions().isEmpty()
                && NeuralFixture.copied(gear.equipped(mc.player), item), () -> capture("learner-worn-hud"), 15);
        add(label + "-open", NeuralFixture::openWorn,
                () -> sessions().size() == 1 && windowSession(sessions().get(0).sessionId()) != null
                        && NeuralFixture.loaded(sessions().get(0).menu(), id), () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check(label + "-preserved", activeSession.menu().getType() == registryValue("MENU", id)
                    && field(activeWindow, "apiDefinition") != null && carried() == 0);
            learnerPreview(label);
            capture(label);
        }, 22);
        add(label + "-lock", () -> server(() -> neuralLocked(player()) && NeuralFixture.loaded(serverMenu(), id)),
                InWorldGameplayHarness::taskDone, () -> check(label + "-locked",
                        Boolean.TRUE.equals(task.join()) && neuralLocked(mc.player)), 4);
        add(label + "-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 5);
        add(label + "-return", () -> server(() -> {
            if (neuralLocked(player())) return false;
            gear.exchange(player());
            return true;
        }), () -> taskDone() && mc.player.getMainHandItem().is(item) && gear.equipped(mc.player).isEmpty(),
                () -> check(label + "-released", Boolean.TRUE.equals(task.join()) && !neuralLocked(mc.player)), 8);
    }

    private static boolean neuralLocked(net.minecraft.world.entity.player.Player player) {
        var gear = NeuralFixture.GEAR;
        return (boolean) call(ClassFor("com.salts_inventory_update.compat.curios.CurioItemSources"),
                "locked", player, gear.group(), gear.index());
    }

    private static void addNeuralControls(String label, String id) {
        add(label + "-populate", () -> server(() -> {
            NeuralFixture.load(serverMenu(), id, name -> (net.minecraft.world.item.Item) registryValue("ITEM", name));
            return NeuralFixture.loaded(serverMenu(), id);
        }), () -> taskDone() && Boolean.TRUE.equals(task.join()) && NeuralFixture.loaded(currentSession().menu(), id),
                () -> {
                    check(label + "-state", carried() == 0 && sessions().size() == 1);
                    if (id.equals(NeuralFixture.LEARNER)) learnerPreview(label);
                    capture(label + "-loaded");
                }, 32);
        if (id.equals(NeuralFixture.SIM)) add(label + "-energy", () -> {
            var point = projectedPoint(new DesktopWindowBounds(211, 48, 7, 87), -1);
            hudPointerAt(point[0], point[1]);
            call(screen(), "mouseMoved", point[0], point[1]);
        }, () -> true, () -> capture(label + "-energy"), 10);
        for (var action : NeuralFixture.actions(id, VersionInfo.MINECRAFT_VERSION.equals("1.20.1"))) {
            String key = action.frame(label);
            add(key, () -> {
                if (action == NeuralFixture.Action.ESC) {
                    call(nativeScreen(), "onClose");
                } else if (nativeScreen() != null && nativeScreen().getClass().getSimpleName().equals("DataCenterFabConfigScreen")) {
                    clickAmountDialog("DataCenterFabConfigScreen", action.x, action.y);
                } else {
                    var point = projectedPoint(new DesktopWindowBounds(action.x - 1, action.y - 1, 2, 2), action.opens() ? 0 : -1);
                    var view = screen();
                    int button = action.opens() ? right() : left();
                    mouseOn(view, "mouseClicked", point[0], point[1], button, 0, 0);
                    mouseOn(view, "mouseReleased", point[0], point[1], button, 0, 0);
                }
            }, () -> sessions().size() == 1 && action.ready(id, currentSession().menu(),
                        field(field(activeWindow, "apiState"), "screen"), nativeScreen())
                        && (!action.returns() || nativeScreen() instanceof InventoryDesktopScreen),
                    () -> {
                        if (action == NeuralFixture.Action.BEZOAR) {
                            var owner = id.equals(NeuralFixture.CENTER) ? nativeScreen() : field(field(activeWindow, "apiState"), "screen");
                            check(key + "-last-page", !NeuralFixture.forwardArrow(owner));
                        }
                        check(key + "-owner", carried() == 0 && sessions().size() == 1);
                        capture(key);
                    }, 8);
            if (action.changesMenu()) {
                add(key + "-authority", () -> server(() -> action.accepted(id, serverMenu())),
                        InWorldGameplayHarness::taskDone, () -> check(key + "-server", Boolean.TRUE.equals(task.join())), 3);
            }
        }
    }

    private static void addRefinedTransmitter() {
        // With no redstone, Ignore starts active, High stops the transmitter
        // and Low restarts it. Both transitions require the server's reply.
        add("rs-transmitter-initial", () -> {}, () -> (boolean) field(currentSession().menu(), "active"), () -> {}, 6);
        for (boolean active : List.of(false, true)) {
            String label = active ? "rs-transmitter-low" : "rs-transmitter-high";
            add(label, () -> clickAt(number(activeWindow, "x") - 9, number(activeWindow, "y") + 29),
                    () -> (boolean) field(currentSession().menu(), "active") == active,
                    () -> capture(label), 12);
            add(label + "-authority", () -> server(() -> {
                var owner = serverMenu();
                return (boolean) field(owner, "active") == active
                        && (boolean) call(field(owner, "interdimensionalWirelessTransmitter"), "isActive") == active;
            }), InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 3);
        }
    }

    private static void addRefinedPatterns() {
        add("rs-pattern-grid-mode", () -> server(() -> RefinedFixture.pattern(serverMenu(), "crafting")),
                InWorldGameplayHarness::taskDone, () -> check("rs-pattern-grid-authority", Boolean.TRUE.equals(task.join())
                        && RefinedFixture.pattern(currentSession().menu(), "crafting")), 3);
        for (var mode : RefinedFixture.PATTERNS) {
            String name = "rs-pattern-" + mode;
            add(name, () -> {
                var owner = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
                        field(field(activeWindow, "apiState"), "screen");
                var button = RefinedFixture.patternButton(owner, mode);
                Object context = call(screen(), "apiContext", activeWindow, null, 0, 0);
                clickAt(((Number) call(context, "contentX")).intValue() + button.getX() - number(owner, "leftPos") + 4,
                        ((Number) call(context, "contentY")).intValue() + button.getY() - number(owner, "topPos") + 4);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && RefinedFixture.pattern(currentSession().menu(), mode), () -> capture(name), 8);
            add(name + "-authority", () -> server(() -> RefinedFixture.pattern(serverMenu(), mode)
                            && player().inventoryMenu.getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                    () -> check(name + "-server", Boolean.TRUE.equals(task.join()) && carried() == 0), 3);
        }
        if (SCENARIO.equals("rsaddons")) {
            addRefinedRecipe("processing", Items.GLASS, "smelting");
            addRefinedRecipe("stonecutter", Items.STONE_SLAB, "stonecutting");
            addRefinedRecipe("smithing", Items.NETHERITE_PICKAXE, "smithing");
            addRefinedRecipe("pattern", Items.IRON_BLOCK, "crafting");
            addRefinedFluidPattern();
        }
    }

    private static void addRefinedFluidPattern() {
        java.util.function.Supplier<net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>> owner =
                () -> (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
                        field(field(activeWindow, "apiState"), "screen");
        java.util.function.Supplier<net.minecraft.world.item.Item> blank =
                () -> (net.minecraft.world.item.Item) registryValue("ITEM", RefinedFixture.FLUID_PATTERN);
        add("rs-fluid-pattern-ready", () -> server(() -> {
            RefinedFixture.prepareFluidPattern(serverMenu(), blank.get());
            return true;
        }), () -> taskDone() && Boolean.TRUE.equals(task.join()) && RefinedFixture.fluidPatternReady(owner.get()), () -> {}, 8);
        add("rs-fluid-pattern-create", () -> {
            var button = RefinedFixture.encodePatternButton(owner.get());
            var context = call(screen(), "apiContext", activeWindow, null, 0, 0);
            clickAt(((Number) call(context, "contentX")).intValue() + button.getX() - number(owner.get(), "leftPos") + 2,
                    ((Number) call(context, "contentY")).intValue() + button.getY() - number(owner.get(), "topPos") + 2);
        }, () -> RefinedFixture.fluidPattern(currentSession().menu(), blank.get(), mc.level), () -> {}, 8);
        add("rs-fluid-pattern", () -> {
            var point = slotPoint(41);
            hudPointerAt(point[0], point[1]);
            call(screen(), "mouseMoved", point[0], point[1]);
        }, () -> true, () -> capture("rs-fluid-pattern"), 12);
        add("rs-fluid-pattern-authority", () -> server(() -> RefinedFixture.fluidPattern(serverMenu(), blank.get(), serverLevel())
                        && player().inventoryMenu.getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                () -> check("rs-fluid-pattern-server", Boolean.TRUE.equals(task.join()) && carried() == 0), 4);
    }

    private static boolean refinedIngredients(AbstractContainerMenu menu, String mode, boolean filled) {
        if (mode.equals("processing")) {
            var input = menu.getSlot(52);
            var output = menu.slots.stream().skip(52)
                    .filter(slot -> slot.getClass().getSimpleName().equals("ProcessingMatrixResourceSlot")
                            && !(boolean) field(slot, "input")).findFirst().orElseThrow();
            var from = call(input, "getResource");
            var to = call(output, "getResource");
            if (!filled) return from == null && to == null;
            return RefinedFixture.pattern(menu, mode) && from != null && to != null
                    && (call(from, "item") == Items.SAND || call(from, "item") == Items.RED_SAND)
                    && call(to, "item") == Items.GLASS && (long) call(input, "getAmount") == 1
                    && (long) call(output, "getAmount") == 1;
        }
        if (mode.equals("stonecutter")) {
            var input = menu.getSlot(menu.slots.size() - 1).getItem();
            if (!filled) return input.isEmpty();
            var block = field(menu, "patternGrid");
            return RefinedFixture.pattern(menu, mode) && input.is(Items.STONE)
                    && (int) call(block == null ? menu : block, "getStonecutterSelectedRecipe") >= 0;
        }
        if (mode.equals("smithing")) {
            if (!filled) return menu.slots.subList(36, 40).stream().noneMatch(net.minecraft.world.inventory.Slot::hasItem);
            return RefinedFixture.pattern(menu, mode)
                    && menu.getSlot(36).getItem().is(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE)
                    && menu.getSlot(37).getItem().is(Items.DIAMOND_PICKAXE)
                    && menu.getSlot(38).getItem().is(Items.NETHERITE_INGOT)
                    && menu.getSlot(39).getItem().is(Items.NETHERITE_PICKAXE);
        }
        boolean pattern = mode.equals("pattern");
        if (pattern && filled && !RefinedFixture.pattern(menu, "crafting")) return false;
        List<?> inputs = pattern ? menu.slots.subList(42, 51) : (List<?>) call(menu, "getCraftingMatrixSlots");
        if (inputs.size() != 9) return false;
        for (var input : inputs) {
            var stack = ((net.minecraft.world.inventory.Slot) input).getItem();
            if (filled ? !stack.is(Items.IRON_INGOT) || stack.getCount() != 1 : !stack.isEmpty()) return false;
        }
        return true;
    }

    private static void addRefinedRecipe(String mode, net.minecraft.world.item.Item result, String type) {
        boolean pattern = !mode.equals("crafting");
        String label = "rs-jei-" + mode;
        var point = new double[2];
        add(label + "-open", () -> {
            if (windowKind("JEI") == null) InventoryDesktopScreen.openOrToggleJei(mc);
            var access = com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            access.setFilterText("");
            var browser = windowKind("JEI");
            call(screen(), "enterJeiRecipeView", browser, access.entryForItemStack(new ItemStack(result)),
                    com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode.RECIPES);
            var categories = (List<?>) field(browser, "jeiRecipeCategories");
            var category = categories.stream().filter(c -> ("minecraft:" + type).equals(call(c, "uid")))
                    .findFirst().orElseThrow(() -> new IllegalStateException("Missing JEI category " + type + " in " + categories));
            call(screen(), "selectRecipeBrowserCategory", browser, category);
        }, () -> windowKind("JEI") != null && !DesktopContainerClient.hasPendingSlotMutations()
                && refinedIngredients(currentSession().menu(), mode, false)
                && mc.player.getInventory().countItem(Items.IRON_INGOT) == (pattern ? 0 : 9), () -> {}, 10);
        add(label + "-hover", () -> {
            var window = windowKind("JEI");
            var terminal = call(screen(), "visibleWindowBounds", activeWindow);
            var browser = call(screen(), "visibleWindowBounds", window);
            record(label + "-clearance", Boolean.FALSE.equals(call(terminal, "intersectsWithGap", browser, 0))
                    ? "PASS" : "FAIL", "terminal=" + terminal + ", browser=" + browser
                    + ", default=" + field(activeWindow, "allowRecipePlacement") + "/" + field(window, "allowRecipePlacement")
                    + ", remembered=" + (field(screen(), "lastFocusedJeiTransferTargetWindow") == activeWindow)
                    + ", windows=" + ((List<?>) field(screen(), "windows")).size());
            var category = call(screen(), "selectedRecipeBrowserCategory", window);
            var access = com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            for (var placement : (List<?>) call(screen(), "visibleJeiRecipePlacements", window, category)) {
                var recipe = (com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe) call(placement, "recipe");
                var plan = access.recipeTransferPlan(recipe, currentSession().menu());
                if (plan == null || plan.nativeAction() == null || !plan.nativeAction().enabled()) continue;
                var rect = call(screen(), "jeiRecipeTransferButtonRect", placement, plan);
                double x = number(rect, "x") + number(rect, "width") / 2.0;
                double y = number(rect, "y") + number(rect, "height") / 2.0;
                var hit = call(screen(), "jeiRecipeTransferButtonAt", window, x, y);
                if (hit == null || !(boolean) call(call(hit, "availability"), "craftable")) continue;
                check(label + "-target", call(call(hit, "target"), "menu") == currentSession().menu()
                        && call(screen(), "windowAt", x, y) == window && !plan.nativeAction().tooltip().get().isEmpty());
                point[0] = x;
                point[1] = y;
                hudPointerAt(x, y);
                call(screen(), "mouseMoved", x, y);
                return;
            }
            throw new IllegalStateException("No Refined Storage JEI transfer button on " + currentSession().menu());
        }, () -> refinedIngredients(currentSession().menu(), mode, false), () -> capture(label + "-hover"), 8);
        add(label + "-transfer", () -> clickAt(point[0], point[1]), () -> !DesktopContainerClient.hasPendingSlotMutations()
                && refinedIngredients(currentSession().menu(), mode, true), () -> {}, 12);
        add(label + "-close", () -> InventoryDesktopScreen.openOrToggleJei(mc),
                () -> windowKind("JEI") == null, () -> capture(label), 6);
        add(label + "-authority", () -> server(() -> refinedIngredients(serverMenu(), mode, true)
                        && player().getInventory().countItem(Items.IRON_INGOT) == 0 && player().inventoryMenu.getCarried().isEmpty()
                        && (pattern || com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player()))),
                InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())
                        && mc.player.getInventory().countItem(Items.IRON_INGOT) == 0 && carried() == 0), 4);
    }

    private static void addRefinedPriority(boolean classic) {
        add("rs-priority-open", () -> {
            if (classic) {
                Object context = call(screen(), "apiContext", activeWindow, null, 0, 0);
                clickAt(((Number) call(context, "contentX")).intValue() + 145,
                        ((Number) call(context, "contentY")).intValue() + 47);
            } else {
                clickAt(number(activeWindow, "x") - 9, number(activeWindow, "y") + 113);
            }
        },
                () -> nativeScreen() != null && nativeScreen().getClass().getSimpleName().equals("PriorityScreen"),
                () -> check("rs-priority-owned", mc.player.containerMenu == activeSession.menu()
                        && RefinedFixture.priority(activeSession.menu(), 0)), 5);
        add("rs-priority-edit", () -> clickPriorityDialog(18, 28), () -> true,
                () -> capture("rs-priority-edit"), 5);
        add("rs-priority-confirm", () -> clickPriorityDialog(classic ? 130 : 126, classic ? 40 : 51),
                () -> nativeScreen() == screen() && sessions().size() == 1
                        && sessions().get(0).menu() == activeSession.menu()
                        && (classic ? storedPriority(activeSession.menu(), 1) : RefinedFixture.priority(activeSession.menu(), 1))
                        && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 8);
        add("rs-priority-authority", () -> server(() -> RefinedFixture.priority(serverMenu(), 1)
                && player().inventoryMenu.getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                () -> check("rs-priority-edit-server", Boolean.TRUE.equals(task.join())), 3);
        if (!classic) return;
        // The attached 1k store is the same menu type but has the default priority.
        add("rs-priority-second", () -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(origin.south(2)),
                        net.minecraft.core.Direction.WEST, origin.south(2), false)),
                () -> sessions().size() == 2 && sessions().stream().anyMatch(other -> other.menu() != activeSession.menu()
                        && other.menu().getType() == activeSession.menu().getType() && storedPriority(other.menu(), 0)),
                () -> {
                    check("rs-priority-isolated", storedPriority(activeSession.menu(), 1)
                            && RefinedFixture.priority(activeSession.menu(), 0)
                            && call(ClassFor("com.salts_inventory_update.api.client.desktop.DesktopClientApi"),
                                    "currentNativeMenu") == null);
                    capture("rs-priority-isolated");
                }, 8);
    }

    private static boolean storedPriority(AbstractContainerMenu menu, int expected) {
        Object key = field(ClassFor("com.refinedmods.refinedstorage.blockentity.StorageBlockEntity"), "PRIORITY");
        return Integer.valueOf(expected).equals(call(menu, "siu$classicParameter", key));
    }

    private static void focusRefinedInventory() {
        // A tall grid may be in front of the inventory. Raise its existing window like the focus action.
        var inventory = screen().workspaceAccess().windows().stream()
                .filter(window -> window.kind() == DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY)
                .findFirst().orElseThrow();
        if (!inventory.handle().request(DesktopWindowAction.FOCUS))
            throw new IllegalStateException("Inventory focus unavailable while using Refined Storage");
    }

    private static void addRefinedAmount() {
        add("rs-amount-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {}, 5);
        add("rs-amount-pickup", InWorldGameplayHarness::clickTagSource,
                () -> carried() == 32 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        add("rs-amount-seed", InWorldGameplayHarness::clickAmountFilter,
                () -> carried() == 32 && RefinedFixture.classicAmount(activeSession.menu(), 32)
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 8);
        add("rs-amount-return", InWorldGameplayHarness::clickTagSource,
                () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        add("rs-amount-open", InWorldGameplayHarness::clickAmountFilter,
                () -> nativeScreen() != null && nativeScreen().getClass().getSimpleName().equals("TieredItemAmountScreen"),
                () -> check("rs-amount-owned", mc.player.containerMenu == activeSession.menu()), 5);
        add("rs-amount-edit", () -> clickAmountDialog("TieredItemAmountScreen", 18, 28),
                () -> true, () -> capture("rs-amount-edit"), 5);
        add("rs-amount-confirm", () -> clickAmountDialog("TieredItemAmountScreen", 130, 40),
                () -> nativeScreen() == screen() && sessions().size() == 1 && sessions().get(0).menu() == activeSession.menu()
                        && mc.player.containerMenu == mc.player.inventoryMenu && RefinedFixture.classicAmount(activeSession.menu(), 33),
                () -> capture("rs-amount-confirm"), 8);
        add("rs-amount-authority", () -> server(() -> RefinedFixture.classicAmount(serverMenu(), 33)
                && player().getInventory().getItem(9).getCount() == 32 && player().inventoryMenu.getCarried().isEmpty()),
                InWorldGameplayHarness::taskDone, () -> check("rs-amount-server", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void clickAmountFilter() {
        var point = slotPoint(RefinedFixture.classicFilter(activeSession.menu()).index);
        clickAt(point[0], point[1]);
    }

    private static void addRefinedTag() {
        add("rs-tag-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {}, 5);
        add("rs-tag-pickup", InWorldGameplayHarness::clickTagSource,
                () -> carried() == 32 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        add("rs-tag-seed", InWorldGameplayHarness::clickTagFilter,
                () -> carried() == 32 && !DesktopContainerClient.hasPendingSlotMutations()
                        && RefinedFixture.filter(currentSession().menu(), RefinedFixture.cableFilter(currentSession().menu()), true),
                () -> capture("rs-tag-seed"), 8);
        add("rs-tag-return", InWorldGameplayHarness::clickTagSource,
                () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        add("rs-tag-open", InWorldGameplayHarness::clickTagFilter,
                () -> nativeScreen() != null && nativeScreen().getClass().getSimpleName().equals("AdvancedFilterScreen"),
                () -> check("rs-tag-owned", mc.player.containerMenu == activeSession.menu()), 8);
        add("rs-tag-select", () -> clickTagControl(false), () -> RefinedFixture.tagSelected(nativeScreen()),
                () -> capture("rs-tag-select"), 5);
        add("rs-tag-confirm", () -> clickTagControl(true), () -> nativeScreen() == screen()
                && sessions().size() == 1 && activeSession.menu() == sessions().get(0).menu()
                && mc.player.containerMenu == mc.player.inventoryMenu && !DesktopContainerClient.hasPendingSlotMutations(),
                () -> capture("rs-tag-confirm"), 8);
        add("rs-tag-authority", () -> server(() -> RefinedFixture.tagged(serverMenu())
                && player().getInventory().getItem(9).getCount() == 32 && player().inventoryMenu.getCarried().isEmpty()),
                InWorldGameplayHarness::taskDone, () -> check("rs-tag-server", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void clickTagSource() {
        focusRefinedInventory();
        var point = slotPoint(0, 9, windowKind("INVENTORY"));
        clickAt(point[0], point[1]);
    }

    private static void clickTagFilter() {
        var point = slotPoint(RefinedFixture.cableFilter(activeSession.menu()));
        clickAt(point[0], point[1]);
    }

    private static void clickTagControl(boolean confirm) {
        var dialog = nativeScreen();
        var widget = RefinedFixture.tagControl(dialog, confirm);
        int x = widget.getX() + 4, y = widget.getY() + 4;
        mouseOn(dialog, "mouseClicked", x, y, left(), 0, 0);
        mouseOn(dialog, "mouseReleased", x, y, left(), 0, 0);
    }

    private static void addStepName() {
        java.util.function.Supplier<Object> owner = () -> field(field(activeWindow, "apiState"), "screen");
        add("rs-step-edit", () -> {
            var button = StepCrafterFixture.editButton(owner.get());
            clickProjected(new DesktopWindowBounds(button.getX() - number(owner.get(), "leftPos"),
                    button.getY() - number(owner.get(), "topPos"), button.getWidth(), button.getHeight()), -1);
        }, () -> StepCrafterFixture.editing(owner.get()), () -> capture("rs-step-edit"), 5);
        add("rs-step-name", () -> StepCrafterFixture.rename(owner.get(), screen(), VersionInfo.MINECRAFT_VERSION),
                () -> StepCrafterFixture.renamed(owner.get()), () -> capture("rs-step-name"), 8);
        add("rs-step-name-check", () -> server(() -> StepCrafterFixture.savedName(serverLevel(player()).getBlockEntity(origin))),
                InWorldGameplayHarness::taskDone, () -> check("rs-step-name-server", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void stepDialogClick(int x, int y) {
        var dialog = nativeScreen();
        mouseOn(dialog, "mouseClicked", x, y, left(), 0, 0);
        mouseOn(dialog, "mouseReleased", x, y, left(), 0, 0);
    }

    private static void addStepPreview() {
        var cell = new DesktopWindowBounds(7, 19, 16, 16);
        add("rs-step-output", () -> {}, () -> refinedGridActive(true), () -> capture("rs-step-output"), 6);
        addStepPoint(cell, "rs-step-point");
        add("rs-step-trial", () -> StepCrafterFixture.request(() -> clickProjected(cell, -1)),
                () -> StepCrafterFixture.preview(nativeScreen()), () -> {}, 5);
        add("rs-step-dismiss", () -> StepCrafterFixture.dismiss((net.minecraft.client.gui.screens.Screen) nativeScreen(),
                InWorldGameplayHarness::stepDialogClick), InWorldGameplayHarness::stepGridRestored, () -> {}, 8);
        addStepQueueCheck("rs-step-dismiss", 0);
        addStepOrder(cell, "rs-step-batch", StepCrafterFixture.BATCH);
        add("rs-step-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {
            var inventory = windowKind("INVENTORY");
            check("rs-step-inventory-clear", number(inventory, "x") + number(inventory, "width") <= number(activeWindow, "x")
                    || number(activeWindow, "x") + number(activeWindow, "width") <= number(inventory, "x")
                    || number(inventory, "y") + number(inventory, "height") <= number(activeWindow, "y")
                    || number(activeWindow, "y") + number(activeWindow, "height") <= number(inventory, "y"));
        }, 5);
        add("rs-step-log", () -> {
            focusRefinedInventory();
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> ((ItemStack)field(screen(), "sharedCarried")).is(Items.OAK_LOG)
                && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        addStepPoint(cell, "rs-step-supply");
        add("rs-step-crafted", () -> clickProjected(cell, -1),
                () -> carried() == 0 && StepCrafterFixture.completed(activeSession.menu()),
                () -> capture("rs-step-crafted"), 12);
        add("rs-step-crafted-check", () -> server(() -> StepCrafterFixture.delivered(player(), serverLevel(player()), origin, false)),
                InWorldGameplayHarness::taskDone, () -> check("rs-step-crafted-server", Boolean.TRUE.equals(task.join())), 4);
        add("rs-step-take", () -> clickProjected(cell, -1),
                () -> StepCrafterFixture.planks((ItemStack)field(screen(), "sharedCarried"))
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        add("rs-step-store", () -> {
            focusRefinedInventory();
            storeInPlayer();
        }, () -> carried() == 0 && StepCrafterFixture.planks(mc.player.getInventory().getItem(9))
                && !DesktopContainerClient.hasPendingSlotMutations(), () -> capture("rs-step-delivered"), 5);
        add("rs-step-delivered-check", () -> server(() -> StepCrafterFixture.delivered(player(), serverLevel(player()), origin, true)),
                InWorldGameplayHarness::taskDone, () -> check("rs-step-delivered-server", Boolean.TRUE.equals(task.join())), 4);
        addStepPoint(cell, "rs-step-repoint");
        addStepOrder(cell, "rs-step", StepCrafterFixture.REQUEST);
    }

    private static void addStepPoint(DesktopWindowBounds cell, String name) {
        add(name, () -> {
            var point = projectedPoint(cell, -1);
            hudPointerAt(point[0], point[1]);
        }, () -> true, () -> {}, 6);
    }

    private static void addStepOrder(DesktopWindowBounds cell, String prefix, int amount) {
        add(prefix + "-request", () -> StepCrafterFixture.request(() -> clickProjected(cell, -1)),
                () -> StepCrafterFixture.preview(nativeScreen()),
                () -> check(prefix + "-grid-owned", mc.player.containerMenu == activeSession.menu()), 5);
        add(prefix + "-preview", () -> StepCrafterFixture.amount((net.minecraft.client.gui.screens.Screen) nativeScreen(),
                        VersionInfo.MINECRAFT_VERSION, amount, InWorldGameplayHarness::stepDialogClick),
                () -> StepCrafterFixture.preview(nativeScreen()), () -> capture(prefix + "-preview"), 5);
        add(prefix + "-start", () -> StepCrafterFixture.start((net.minecraft.client.gui.screens.Screen) nativeScreen(),
                        InWorldGameplayHarness::stepDialogClick),
                InWorldGameplayHarness::stepGridRestored, () -> {}, 12);
        addStepQueueCheck(prefix + "-queued", amount);
    }

    private static boolean stepGridRestored() {
        return nativeScreen() == screen() && mc.player.containerMenu == mc.player.inventoryMenu
                && sessions().size() == 1 && refinedGridActive(true);
    }

    private static void addStepQueueCheck(String label, int pending) {
        add(label + "-authority", () -> server(() -> StepCrafterFixture.queued(serverLevel(player()), origin, pending)),
                InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void addStepCancel() {
        add("rs-step-task", () -> {}, () -> StepCrafterFixture.monitor(activeSession.menu(), true),
                () -> capture("rs-step-task"), 7);
        add("rs-step-cancel", () -> {
            var owner = field(field(activeWindow, "apiState"), "screen");
            var button = StepCrafterFixture.cancel(owner);
            clickProjected(new DesktopWindowBounds(button.getX() - number(owner, "leftPos"),
                    button.getY() - number(owner, "topPos"), button.getWidth(), button.getHeight()), -1);
        }, () -> StepCrafterFixture.monitor(activeSession.menu(), false), () -> capture("rs-step-cancel"), 8);
        addStepQueueCheck("rs-step-cancel", 0);
    }

    private static void addStepEditor(StepCrafterFixture.Device device) {
        var prefix = device.prefix;
        Runnable filter = () -> {
            var point = slotPoint(StepCrafterFixture.index(activeSession.menu()));
            clickAt(point[0], point[1]);
        };
        java.util.function.BiConsumer<Integer, Integer> press = InWorldGameplayHarness::stepDialogClick;
        add(prefix + "-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {}, 5);
        add(prefix + "-pick", InWorldGameplayHarness::clickTagSource, () -> carried() == device.count
                && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        add(prefix + "-filter", filter, () -> carried() == device.remaining() && StepCrafterFixture.template(activeSession.menu(), device)
                && !DesktopContainerClient.hasPendingSlotMutations(), () -> capture(prefix + "-filter"), 7);
        if (device == StepCrafterFixture.Device.REQUESTER)
            add(prefix + "-return", InWorldGameplayHarness::clickTagSource, () -> carried() == 0
                    && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        add(prefix + "-open", () -> device.open(filter), () -> StepCrafterFixture.editor(nativeScreen()),
                () -> check(prefix + "-owned", mc.player.containerMenu == activeSession.menu()), 6);
        add(prefix + "-editor", () -> StepCrafterFixture.edit(nativeScreen(), VersionInfo.MINECRAFT_VERSION, device, press),
                () -> StepCrafterFixture.editor(nativeScreen()), () -> capture(prefix + "-editor"), 5);
        add(prefix + "-confirm", () -> StepCrafterFixture.confirm(nativeScreen(), press),
                () -> nativeScreen() == screen() && sessions().size() == 1 && activeSession.menu() == sessions().get(0).menu()
                        && mc.player.containerMenu == mc.player.inventoryMenu && StepCrafterFixture.configured(activeSession.menu(), device)
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> capture(prefix + "-confirm"), 8);
        add(prefix + "-tooltip", () -> {
            var point = slotPoint(StepCrafterFixture.index(activeSession.menu()));
            hudPointerAt(point[0], point[1]);
        }, () -> StepCrafterFixture.configured(activeSession.menu(), device), () -> capture(prefix + "-tooltip"), 8);
        add(prefix + "-authority", () -> server(() -> StepCrafterFixture.stored(player(), serverMenu(), device)),
                InWorldGameplayHarness::taskDone, () -> check(prefix + "-server", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void addRefinedDetector() {
        add("rs-detector-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && carried() == 0, () -> {}, 5);
        for (boolean set : new boolean[] {true, false}) {
            String name = set ? "rs-detector-filter" : "rs-detector-clear";
            int count = set ? 32 : 0;
            add(name + "-cursor", () -> {
                focusRefinedInventory();
                var point = slotPoint(0, 9, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> carried() == count && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
            add(name, () -> {
                var point = slotPoint(0);
                clickAt(point[0], point[1]);
            }, () -> carried() == count && RefinedFixture.filter(currentSession().menu(), set)
                    && !DesktopContainerClient.hasPendingSlotMutations(), () -> capture(name), 8);
            add(name + "-authority", () -> server(() -> RefinedFixture.filter(serverMenu(), set)
                    && player().inventoryMenu.getCarried().getCount() == count
                    && player().getInventory().getItem(9).getCount() == 32 - count), InWorldGameplayHarness::taskDone,
                    () -> check(name + "-server", Boolean.TRUE.equals(task.join())), 3);
        }
    }

    private static boolean refinedGridActive(boolean populated) {
        var owner = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
                field(field(activeWindow, "apiState"), "screen");
        return owner.getMenu() == currentSession().menu() && RefinedFixture.active(owner, populated);
    }

    private static void addRefinedGrid() {
        add("rs-grid-active", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null && refinedGridActive(false), () -> {}, 6);
        add("rs-grid-pickup", () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == 32 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
        for (boolean deposit : new boolean[] {true, false}) {
            String name = deposit ? "rs-grid-deposit" : "rs-grid-extract";
            double[] point = new double[2];
            add(name + "-hover", () -> {
                Object context = call(screen(), "apiContext", activeWindow, null, 0, 0);
                point[0] = ((Number) call(context, "contentX")).intValue() + 15;
                point[1] = ((Number) call(context, "contentY")).intValue() + 27;
                hudPointerAt(point[0], point[1]);
            }, () -> true, () -> {}, 5);
            add(name, () -> clickAt(point[0], point[1]),
                    () -> carried() == (deposit ? 0 : 32) && refinedGridActive(deposit)
                            && !DesktopContainerClient.hasPendingSlotMutations(), () -> capture(name), 8);
            add(name + "-authority", () -> server(() -> RefinedFixture.stored(serverLevel(player()), origin, deposit ? 32 : 0)
                    && player().inventoryMenu.getCarried().getCount() == (deposit ? 0 : 32)
                    && player().getInventory().getItem(9).isEmpty()), InWorldGameplayHarness::taskDone,
                    () -> check(name + "-server", Boolean.TRUE.equals(task.join())), 3);
        }
        add("rs-grid-return", () -> {
            focusRefinedInventory();
            storeInPlayer();
        }, () -> carried() == 0 && mc.player.getInventory().getItem(9).getCount() == 32
                && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
    }

    private static void addPowahInteraction(PowahFixture.Action action) {
        if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1") && action.bucket()) {
            add(action.label + "-close", () -> {
                check(action.label + "-initial", action.ready(currentSession().menu()));
                closeWindows();
            }, () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 5);
            add(action.label + "-equip", () -> server(() -> {
                PowahFixture.moveBucket(player(), true);
                return null;
            }), () -> taskDone() && mc.player.getMainHandItem().is((net.minecraft.world.item.Item)
                    registryValue("ITEM", action.item)), () -> {}, 5);
            add(action.label + "-fill", () -> PowahFixture.useGenerator(mc, origin),
                    () -> mc.player.getMainHandItem().is(Items.BUCKET), () -> {}, 8);
            add(action.label + "-store", () -> server(() -> {
                PowahFixture.moveBucket(player(), false);
                return null;
            }), () -> taskDone() && mc.player.getMainHandItem().isEmpty()
                    && mc.player.getInventory().getItem(9).is(Items.BUCKET), () -> {}, 5);
            add(action.label, () -> PowahFixture.useGenerator(mc, origin),
                    () -> sessions().size() == 1 && windowSession(sessions().get(0).sessionId()) != null
                            && action.applied(sessions().get(0).menu()) && carried() == 0, () -> {
                activeSession = sessions().get(0);
                activeWindow = windowSession(activeSession.sessionId());
                check(action.label + "-reopened", field(activeWindow, "apiDefinition") != null);
                capture(action.label);
            }, 12);
            add(action.label + "-authority", () -> server(() -> action.applied(serverMenu())
                    && player().getInventory().getItem(9).is(Items.BUCKET) && player().inventoryMenu.getCarried().isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check(action.label + "-server", Boolean.TRUE.equals(task.join())), 3);
            return;
        }
        if (action.item != null) {
            add(action.label + "-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {}, 5);
            add(action.label + "-pickup", () -> {
                double[] point = slotPoint(0, 9, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations() && ((ItemStack) field(screen(), "sharedCarried"))
                    .is((net.minecraft.world.item.Item) registryValue("ITEM", action.item)), () -> {}, 5);
        }
        add(action.label, () -> {
            check(action.label + "-initial", action.ready(currentSession().menu()));
            int x = number(activeWindow, "x"), y = number(activeWindow, "y"), width = number(activeWindow, "width");
            // The two external native buttons start at x=-15 and x=176. SIU attaches
            // them at -14 and width-1. The native panel stays centred in the frame.
            int panel = action == PowahFixture.Action.CABLE_FACE ? 153 : 176;
            int start = action.x < 0 ? 1 : action.x >= 176 ? width - 177 : (width - panel) / 2;
            clickAt(x + start + action.x, y + 25 + action.y);
        }, () -> !DesktopContainerClient.hasPendingSlotMutations() && action.applied(currentSession().menu())
                && (action.bucket() ? ((ItemStack) field(screen(), "sharedCarried")).is(Items.BUCKET) : carried() == 0),
                () -> capture(action.label), 12);
        add(action.label + "-authority", () -> server(() -> action.applied(serverMenu())
                && (action.bucket() ? player().inventoryMenu.getCarried().is(Items.BUCKET)
                        : player().inventoryMenu.getCarried().isEmpty())), InWorldGameplayHarness::taskDone,
                () -> check(action.label + "-server", Boolean.TRUE.equals(task.join())), 3);
        if (action.bucket()) add(action.label + "-return", InWorldGameplayHarness::storeInPlayer,
                () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 5);
    }

    private static int tankAmount(AbstractContainerMenu menu) {
        return ((Number) call(call(menu, "getFluid"), "getAmount")).intValue();
    }

    private static double[] tankGauge() {
        Object context = call(screen(), "apiContext", activeWindow, null, 0, 0);
        return new double[] { ((Number) call(context, "contentX")).intValue() + 9,
            ((Number) call(context, "contentY")).intValue() + 45 };
    }

    private static boolean tankCursor(ItemStack stack, boolean filled) {
        return stack.getCount() == 1 && stack.is(filled ? Items.BUCKET : Items.WATER_BUCKET);
    }

    private static boolean tankClientReady(boolean filled) {
        return !DesktopContainerClient.hasPendingSlotMutations()
            && tankAmount(currentSession().menu()) == (filled ? 1000 : 0)
            && tankCursor((ItemStack) field(screen(), "sharedCarried"), filled);
    }

    private static void addTankTransfer(String label, boolean fill) {
        String action = label + (fill ? "-fill" : "-drain");
        add(action, () -> {
            double[] gauge = tankGauge();
            hudPointerAt(mc.getWindow().getGuiScaledWidth() - 4, 4);
            clickAt(gauge[0], gauge[1]);
        }, () -> tankClientReady(fill), () -> capture(label + (fill ? "-filled" : "-drained")), 8);
        add(action + "-server", () -> server(() -> tankAmount(serverMenu()) == (fill ? 1000 : 0)
                && tankCursor(player().inventoryMenu.getCarried(), fill)),
            InWorldGameplayHarness::taskDone, () -> check(action + "-authority", Boolean.TRUE.equals(task.join())), 3);
    }

    private static void addTankInventory(String label) {
        add(label + "-open-inventory", () -> {
            moveQaWindow(activeWindow, 36, 45);
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null, () -> {
            Object inventory = windowKind("INVENTORY");
            moveQaWindow(inventory, mc.getWindow().getGuiScaledWidth() - number(inventory, "width") - 24, 35);
        }, 8);
    }

    private static net.minecraft.world.item.Item decorationBarrel() {
        return (net.minecraft.world.item.Item) registryValue("ITEM", DecorationFixture.BARREL);
    }

    private static void addDecorationTable() {
        addTankInventory("decoration");
        add("decoration-pickup-barrel", () -> {
            check("decoration-workspace", currentSession().menu().getType() == registryValue("MENU", "sophisticatedstorage:decoration_table")
                    && field(activeWindow, "apiDefinition").getClass().getSimpleName().equals("NativeTemplateWindow"));
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == 1 && DesktopContainerClient.canDispatchOptimisticMutationNow(), () -> {}, 5);
        add("decoration-barrel", () -> clickSlot(DecorationFixture.storage(currentSession().menu()).index, left()),
                () -> carried() == 0 && DesktopContainerClient.canDispatchOptimisticMutationNow()
                        && DecorationFixture.storage(currentSession().menu()).getItem().is(decorationBarrel())
                        && DecorationFixture.inherited(currentSession().menu()), () -> capture("decoration-barrel"), 8);
        double[] picker = new double[2];
        Runnable openPicker = () -> {
            var menu = currentSession().menu();
            var point = slotPoint(0);
            double left = point[0] - menu.getSlot(0).x - 8;
            double top = point[1] - menu.getSlot(0).y - 8;
            // Center on the decoration cells, excluding the detached player inventory.
            picker[0] = left + 125;
            picker[1] = top + (menu.getSlot(0).y + menu.getSlot(3).y + 16 - 84) / 2;
            clickAt(left + menu.getSlot(8).x + 8, top + menu.getSlot(1).y + 8);
        };
        java.util.function.BooleanSupplier pickerOpen = () ->
                DecorationFixture.pickerOpen(field(field(activeWindow, "apiState"), "screen"));
        add("decoration-picker", openPicker, pickerOpen, () -> capture("decoration-picker"), 5);
        add("decoration-modal-slots", () -> {
            // A barrel is visible under the lower frame. The picker owns this hit.
            double x = picker[0] - 17, y = picker[1] + 85;
            check("decoration-picker-masks-barrel", call(screen(), "slotAt", x, y) == null);
            clickAt(x, y);
        }, () -> pickerOpen.getAsBoolean() && carried() == 0
                && DecorationFixture.storage(currentSession().menu()).getItem().is(decorationBarrel()), () -> {}, 4);
        add("decoration-picker-escape", InWorldGameplayHarness::pressEscape,
                () -> !pickerOpen.getAsBoolean() && DecorationFixture.color(currentSession().menu()) == -1, () -> {}, 4);
        add("decoration-open-tint", openPicker, pickerOpen, () -> {}, 4);
        add("decoration-tint", () -> {
            clickAt(picker[0] - 33, picker[1] + 24);
            clickAt(picker[0] - 24, picker[1] + 74);
        }, () -> !pickerOpen.getAsBoolean() && DecorationFixture.color(currentSession().menu()) != -1,
                () -> capture("decoration-tint"), 5);
        add("decoration-tint-check", () -> {
            int color = DecorationFixture.color(currentSession().menu());
            server(() -> color != -1 && DecorationFixture.color(serverMenu()) == color);
        }, InWorldGameplayHarness::taskDone, () -> check("decoration-tint-authority", Boolean.TRUE.equals(task.join())), 3);
        add("decoration-reopen-picker", openPicker, pickerOpen, () -> {}, 5);
        add("decoration-clear", () -> clickAt(picker[0], picker[1] + 74),
                () -> !pickerOpen.getAsBoolean() && DecorationFixture.color(currentSession().menu()) == -1, () -> {}, 5);
        Runnable toggleInheritance = () -> {
            var point = slotPoint(0);
            clickAt(point[0], point[1] + 15);
        };
        add("decoration-toggle", toggleInheritance,
                () -> !DecorationFixture.inherited(currentSession().menu()) && DesktopContainerClient.canDispatchOptimisticMutationNow(),
                () -> capture("decoration-toggle"), 8);
        add("decoration-toggle-check", () -> server(() -> !DecorationFixture.inherited(serverMenu()) && DecorationFixture.color(serverMenu()) == -1),
                InWorldGameplayHarness::taskDone, () -> check("decoration-toggle-authority", Boolean.TRUE.equals(task.join())), 3);
        // The ordinary barrel has no inner trim of its own. Restore the link to the top trim.
        add("decoration-restore", toggleInheritance, () -> DecorationFixture.inherited(currentSession().menu()), () -> {}, 6);
        add("decoration-restore-check", () -> server(() -> DecorationFixture.inherited(serverMenu())),
                InWorldGameplayHarness::taskDone, () -> check("decoration-restore-authority", Boolean.TRUE.equals(task.join())), 3);
        add("decoration-pickup-block", () -> {
            var point = slotPoint(0, 10, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == DecorationFixture.MATERIAL_COUNT && DesktopContainerClient.canDispatchOptimisticMutationNow(), () -> {}, 5);
        add("decoration-preview", () -> clickSlot(0, left()),
                () -> carried() == 0 && DesktopContainerClient.canDispatchOptimisticMutationNow()
                        && DecorationFixture.result(currentSession().menu()).getItem().is(decorationBarrel()),
                () -> capture("decoration-preview"), 8);
        add("decoration-output", () -> clickSlot(DecorationFixture.result(currentSession().menu()).index, left()),
                () -> carried() == 1 && DesktopContainerClient.canDispatchOptimisticMutationNow()
                        && DecorationFixture.consumed(currentSession().menu()), () -> capture("decoration-output"), 8);
        add("decoration-store-output", () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == 0 && DesktopContainerClient.canDispatchOptimisticMutationNow(), () -> {}, 5);
        add("decoration-recipe-check", () -> server(() -> DecorationFixture.consumed(serverMenu())
                && player().inventoryMenu.getCarried().isEmpty() && player().getInventory().getItem(9).is(decorationBarrel())
                && player().getInventory().getItem(10).isEmpty()), InWorldGameplayHarness::taskDone,
                () -> check("decoration-recipe-authority", Boolean.TRUE.equals(task.join())), 3);
    }

    private static void addTankInteractions() {
        addTankInventory("tank");
        add("tank-pickup", () -> {
            check("tank-hosted-layout", field(field(activeWindow, "apiState"), "kind").toString().equals("TANK")
                && currentSession().menu().getClass().getName().equals("net.p3pp3rf1y.sophisticatedstorage.common.gui.TankContainerMenu"));
            check("tank-client-empty", tankAmount(currentSession().menu()) == 0
                && ((Number) call(currentSession().menu(), "getCapacity")).intValue() >= 1000);
            var menu = currentSession().menu();
            var slots = (List<?>) call(menu, "getExtraSlots");
            double[] gauge = tankGauge();
            boolean aligned = slots.size() == 4;
            for (int i = 0; i < slots.size(); i++) {
                Object hit = call(screen(), "slotAt", gauge[0] + 24 + i % 2 * 21, gauge[1] + 4 + i / 2 * 32);
                aligned &= hit != null && ((Number) call(hit, "sessionId")).intValue() == activeSession.sessionId()
                    && com.salts_inventory_update.api.desktop.DesktopMenuBindings.slot(menu,
                        ((Number) call(hit, "slotId")).intValue()) == slots.get(i);
            }
            check("tank-four-slot-targets", aligned);
            double[] point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> tankClientReady(false), () -> check("tank-picked-water", mc.player.inventoryMenu.getSlot(9).getItem().isEmpty()), 6);
        add("tank-cancel", () -> {
            double[] gauge = tankGauge();
            mouse("mouseClicked", gauge[0], gauge[1], left(), 0, 0);
            mouse("mouseDragged", gauge[0] + 24, gauge[1], left(), 24, 0);
            mouse("mouseReleased", gauge[0] + 24, gauge[1], left(), 0, 0);
        }, () -> !DesktopContainerClient.hasPendingSlotMutations(), () -> check("tank-release-outside", tankClientReady(false)), 8);
        addTankTransfer("tank", true);
        // Desktop tooltips are deliberately suppressed while an item is on the cursor.
        add("tank-stow-empty-bucket", InWorldGameplayHarness::storeInPlayer,
            () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                && mc.player.inventoryMenu.getSlot(9).getItem().is(Items.BUCKET), () -> {}, 6);
        add("tank-hover", () -> {
            double[] gauge = tankGauge();
            hudPointerAt(gauge[0], gauge[1]);
            int width = mc.getWindow().getGuiScaledWidth();
            CAPTURE_CHECKS.put("tank-fluid-tooltip", path -> {
                try {
                    var image = javax.imageio.ImageIO.read(path.toFile());
                    // The fluid-name line appears on the blank strip above the bucket cells.
                    int x = (int) gauge[0] + 12, y = (int) gauge[1] - 13;
                    double scale = image.getWidth() / (double) width;
                    assertTextPixels(image, scale, "tank-tooltip-name", x, y, 32, 8, true);
                    assertTextPixels(image, scale, "tank-tooltip-background", x, y, 32, 8, false);
                } catch (java.io.IOException e) {
                    throw new IllegalStateException("Cannot read tank tooltip capture", e);
                }
            });
        }, () -> true, () -> capture("tank-fluid-tooltip"), 8);
        add("tank-retrieve-empty-bucket", () -> {
            double[] point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> tankClientReady(true), () -> {}, 6);
        addTankTransfer("tank", false);
        add("tank-return", InWorldGameplayHarness::storeInPlayer,
            () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
        add("tank-conservation", () -> server(() -> {
            var menu = serverMenu();
            var inventory = player().inventoryMenu;
            return tankAmount(menu) == 0 && inventory.getCarried().isEmpty() && tankCursor(inventory.getSlot(9).getItem(), false)
                && inventory.slots.stream().map(Slot::getItem).mapToInt(ItemStack::getCount).sum() == 1
                && ((List<?>) call(menu, "getExtraSlots")).stream().allMatch(slot -> ((Slot) slot).getItem().isEmpty());
        }), InWorldGameplayHarness::taskDone, () -> check("tank-inventory-conserved", Boolean.TRUE.equals(task.join())), 3);
    }

    private static Slot tankLastUpgrade(AbstractContainerMenu menu) {
        int count = ((Number) call(menu, "getNumberOfUpgradeSlots")).intValue();
        return (Slot) ((List<?>) field(menu, "upgradeSlots")).get(count - 1);
    }

    private static Object tankTabs() {
        return call(call(field(field(activeWindow, "apiState"), "access"), "components"), "sideTabs");
    }

    private static void addUpgradeToggle(String upgrade, int row, boolean enable) {
        String label = upgrade + (enable ? "-enable" : "-disable");
        add(label, () -> {
            Object window = windowSession(currentSession().sessionId());
            Object components = call(field(field(window, "apiState"), "access"), "components");
            var switches = (List<?>) call(components, "upgradeSwitches");
            Object toggle = switches.get(0);
            int x = ((Number) call(toggle, "getX")).intValue(), y = ((Number) call(toggle, "getY")).intValue();
            int width = ((Number) call(toggle, "getWidth")).intValue(), height = ((Number) call(toggle, "getHeight")).intValue();
            var menu = currentSession().menu();
            Slot upgradeSlot = (Slot) ((List<?>) field(menu, "upgradeSlots")).get(row);
            double[] slot = slotPoint(com.salts_inventory_update.api.desktop.DesktopMenuBindings.indexOf(menu, upgradeSlot));
            check(label + "-alignment", switches.size() == 1 && x + width == slot[0] - 10 && y + height / 2 == slot[1]);
            clickAt(x + width / 2.0, y + height / 2.0);
        }, () -> !DesktopContainerClient.hasPendingSlotMutations()
            && (boolean) call(currentSession().menu(), "getUpgradeEnabled", row) == enable,
            () -> { if (!enable) capture(upgrade + "-disabled"); }, 8);
        add(label + "-verify", () -> server(() -> (boolean) call(serverMenu(), "getUpgradeEnabled", row) == enable),
            InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 3);
    }

    private static void addTankPumpInteractions() {
        addTankInventory("tank-pump");
        add("tank-pump-pickup", () -> {
            double[] point = slotPoint(0, 10, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
        add("tank-pump-install", () -> {
            var menu = currentSession().menu();
            int id = com.salts_inventory_update.api.desktop.DesktopMenuBindings.indexOf(menu, tankLastUpgrade(menu));
            double[] point = slotPoint(id);
            check("tank-netherite-rail", ((Number) call(menu, "getNumberOfUpgradeSlots")).intValue() == 5
                && point[0] < number(activeWindow, "x")
                && point[1] + 9 <= number(activeWindow, "y") + number(activeWindow, "height") - 4);
            clickAt(point[0], point[1]);
        }, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
            && !tankLastUpgrade(currentSession().menu()).getItem().isEmpty(), () -> {}, 10);
        add("tank-pump-check", () -> server(() -> tankLastUpgrade(serverMenu()).getItem().getItem()
                == registryValue("ITEM", "sophisticatedstorage:advanced_pump_upgrade")),
            InWorldGameplayHarness::taskDone, () -> check("tank-pump-server", Boolean.TRUE.equals(task.join())), 3);
        addUpgradeToggle("tank-pump", 4, false);
        addUpgradeToggle("tank-pump", 4, true);
        add("tank-pump-tab", () -> {
            Object tab = ((List<?>) call(tankTabs(), "children")).stream()
                .filter(t -> t.getClass().getName().contains("PumpUpgradeTab")).findFirst().orElseThrow();
            clickAt(((Number) call(tab, "getX")).doubleValue() + 8, ((Number) call(tab, "getY")).doubleValue() + 8);
        }, () -> ((Optional<?>) call(tankTabs(), "getOpenTab")).isPresent(), () -> capture("tank-advanced-pump"), 10);
    }

    /** Exercise the same layouts on In Motion entities and on a rotating Create bearing. */
    private static final class MovingStorageProbe {
        private final boolean mounted = SCENARIO.startsWith("mounted");
        private int vehicleId;
        private String storage;
        private BlockPos bearing;

        private void schedule() {
            if (SCENARIO.equals("mountedpack")) {
                barrel("mounted-backpack", "backpack", "MountedBackpack", "STANDARD", "SETTINGS");
                return;
            }
            String prefix = mounted ? "mounted-" : "moving-";
            String menu = mounted ? "Mounted" : "Moving";
            boolean hasTank = !VersionInfo.MINECRAFT_VERSION.equals("1.21.11");
            if (hasTank) tank(prefix + "tank");
            barrel(prefix + "barrel", "barrel", menu + "Storage", "STANDARD", "SETTINGS");
            barrel(prefix + "limited", "limited_barrel_2", menu + "LimitedBarrel", "LIMITED_BARREL", "LIMITED_BARREL_SETTINGS");
            if (mounted) return;
            if (hasTank) horse("horse-tank", "tank", "MovingTankEntityContainerMenu", "TANK");
            horse("horse-barrel", "barrel", "MovingStorageContainerMenu", "STANDARD");
            horse("horse-limited", "limited_barrel_2", "MovingLimitedBarrelContainerMenu", "LIMITED_BARREL");
            // The 26.x saddle repair must leave the separate body equipment branch untouched.
            if (VersionInfo.MINECRAFT_VERSION.startsWith("26.")) {
                horse("llama-barrel", "barrel", "MovingStorageContainerMenu", "STANDARD");
            }
        }

        private void tank(String tank) {
            open(tank, "tank", mounted ? "MountedTankContainerMenu" : "MovingTankEntityContainerMenu", "TANK");
            addTankInventory(tank);
            add(tank + "-water", () -> {
                double[] point = slotPoint(0, 9, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> tankClientReady(false), () -> {}, 6);
            addTankTransfer(tank, true);
            addTankTransfer(tank, false);
            add(tank + "-stow", InWorldGameplayHarness::storeInPlayer,
                () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
            remove(tank);
        }

        private void open(String label, String item, String menuName, String layout) {
            if (mounted) {
                add(label + "-assemble", () -> {
                    closeWindows();
                    storage = MountedStorageFixture.blockId(item);
                    bearing = MountedStorageFixture.bearing(origin, item);
                    server(() -> {
                        MountedStorageFixture.assemble(serverLevel(), player(), bearing, item,
                                id -> (net.minecraft.world.level.block.Block) registryValue("BLOCK", id),
                                id -> (net.minecraft.world.item.Item) registryValue("ITEM", id));
                        return null;
                    });
                }, () -> taskDone() && MountedStorageFixture.rotating(mc, bearing) != null,
                        () -> vehicleId = MountedStorageFixture.rotating(mc, bearing).getId(), 10);
                add(label + "-use", () -> MountedStorageFixture.interact(mc, vehicleId, VersionInfo.MINECRAFT_VERSION),
                        () -> showing(menuName), () -> inspect(label, layout), 12);
                return;
            }
            var kind = MovingStorageFixture.Vehicle.forProbe(label);
            boolean riding = kind != MovingStorageFixture.Vehicle.CART;
            add(label + "-spawn", () -> {
                closeWindows();
                server(() -> MovingStorageFixture.spawn(serverLevel(), player(), origin,
                        (net.minecraft.world.item.Item) registryValue("ITEM", "sophisticatedstorage:" + item),
                        kind, VersionInfo.MINECRAFT_VERSION,
                        id -> (net.minecraft.world.item.Item) registryValue("ITEM", id)));
            }, () -> {
                if (!taskDone() || !mc.player.getMainHandItem().isEmpty()) return false;
                var vehicle = mc.level.getEntity((int) task.join());
                return (!riding || mc.player.getVehicle() == vehicle) && MovingStorageFixture.ready(vehicle,
                        (net.minecraft.world.item.Item) registryValue("ITEM", "sophisticatedstorage:" + item));
            }, () -> vehicleId = (int) task.join(), 10);
            add(label + "-use", () -> {
                if (riding) {
                    check(label + "-mounted-input", InventoryDesktopScreen.openOrToggleRiddenInventory(mc));
                    return;
                }
                var cart = mc.level.getEntity(vehicleId);
                var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
                if (VersionInfo.MINECRAFT_VERSION.startsWith("26.")) {
                    call(mc.gameMode, "interact", mc.player, cart, new net.minecraft.world.phys.EntityHitResult(cart), hand);
                } else {
                    call(mc.gameMode, "interact", mc.player, cart, hand);
                }
            }, () -> showing(menuName), () -> inspect(label, layout), 12);
        }

        private void horse(String label, String item, String menu, String layout) {
            var kind = MovingStorageFixture.Vehicle.forProbe(label);
            var equipment = kind.equipment(id -> (net.minecraft.world.item.Item) registryValue("ITEM", id));
            boolean llama = kind == MovingStorageFixture.Vehicle.LLAMA;
            String action = label + (llama ? "-carpet" : "-saddle");
            open(label, item, menu, layout);
            addTankInventory(label);
            add(label + "-pickup", () -> {
                check(label + "-matched-vehicle", call(screen(), "riddenEntityWindow") == activeWindow);
                double[] point = slotPoint(0, 10, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && ((ItemStack) field(screen(), "sharedCarried")).is(equipment), () -> {}, 5);
            add(action, () -> {
                var model = currentSession().menu();
                var slot = MovingStorageFixture.equipmentSlot(model);
                check(action + "-filter", !slot.mayPlace(new ItemStack(Items.COBBLESTONE))
                        && (!llama || !slot.mayPlace(new ItemStack(Items.SADDLE)))
                        && slot.mayPlace(new ItemStack(equipment)));
                int id = com.salts_inventory_update.api.desktop.DesktopMenuBindings.indexOf(model, slot);
                // Mount equipment on a barrel hangs below the ordinary slot search rectangle.
                // Use the publisher's portrait coordinates for the center of the cell.
                var panel = call(field(field(activeWindow, "apiState"), "screen"), "getHorseControlRectangle");
                double x = ((Number) call(panel, "getX")).intValue() + 16;
                double y = ((Number) call(panel, "getY")).intValue() + 50;
                if (layout.equals("TANK")) {
                    // The tank temporarily moves the native origin while painting.
                    var gauge = tankGauge();
                    x = gauge[0] - 9 + 74 + 16;
                    y = gauge[1] - 45 + 24 + 50;
                }
                Object hit = call(screen(), "slotAt", x, y);
                check(action + "-hit", hit != null && ((Number) call(hit, "sessionId")).intValue() == activeSession.sessionId()
                        && ((Number) call(hit, "slotId")).intValue() == id);
                clickAt(x, y);
            }, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                    && MovingStorageFixture.equipmentSlot(currentSession().menu()).getItem().is(equipment),
                    () -> capture(label + (llama ? "-carpeted" : "-saddled")), 8);
            add(label + "-verify", () -> server(() -> MovingStorageFixture.equipmentSlot(serverMenu()).getItem().is(equipment)
                    && !MovingStorageFixture.equipmentSlot(serverMenu()).mayPlace(new ItemStack(Items.SADDLE))
                    && player().inventoryMenu.getCarried().isEmpty() && player().getInventory().getItem(10).isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 3);
            add(label + "-toggle", () -> check(label + "-toggle-input", InventoryDesktopScreen.openOrToggleRiddenInventory(mc)),
                    () -> sessions().isEmpty(), () -> {}, 6);
            add(label + "-reopen", () -> check(label + "-reopen-input", InventoryDesktopScreen.openOrToggleRiddenInventory(mc)),
                    () -> showing(menu), () -> activeSession = sessions().get(0), 8);
            add(label + "-dismount", () -> server(() -> {
                player().stopRiding();
                return null;
            }), () -> taskDone() && mc.player.getVehicle() == null && sessions().isEmpty(),
                    () -> check(label + "-dismount-nearby", mc.level.getEntity(vehicleId) != null
                        && mc.player.distanceToSqr(mc.level.getEntity(vehicleId)) < 16), 8);
            remove(label);
        }

        private boolean showing(String menuName) {
            return sessions().size() == 1 && sessions().get(0).menu().getClass().getSimpleName().equals(menuName);
        }

        private void inspect(String label, String layout) {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check(label + "-hosted", activeWindow != null && field(activeWindow, "apiDefinition") != null
                && field(field(activeWindow, "apiState"), "kind").toString().equals(layout));
            capture(label);
        }

        private void barrel(String label, String item, String menu, String layout, String settingsLayout) {
            if (item.equals("backpack")) {
                add(label + "-upgrade-inputs", () -> server(() -> {
                    MountedStorageFixture.seedBackpack(player(), id -> (net.minecraft.world.item.Item) registryValue("ITEM", id));
                    return null;
                }), () -> taskDone() && !mc.player.getInventory().getItem(13).isEmpty(), () -> {}, 6);
            }
            add(label + "-seed", () -> server(() -> {
                MovingStorageFixture.seedBarrel(player());
                return null;
            }), () -> taskDone() && MovingStorageFixture.sample(mc.player.getInventory().getItem(11)), () -> {}, 6);
            open(label, item, menu + "ContainerMenu", layout);
            addTankInventory(label);
            add(label + "-pickup", () -> {
                var point = slotPoint(0, 11, windowKind("INVENTORY"));
                clickAt(point[0], point[1]);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && MovingStorageFixture.sample((ItemStack) field(screen(), "sharedCarried")), () -> {}, 6);
            add(label + "-load", () -> clickSlot(0, left()),
                    () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                        && MovingStorageFixture.loaded(currentSession().menu()), () -> capture(label + "-loaded"), 8);
            add(label + "-settings", () -> {
                Object tab = ((List<?>) call(tankTabs(), "children")).stream()
                    .filter(t -> t.getClass().getSimpleName().equals("StorageSettingsTab")).findFirst().orElseThrow();
                clickAt(((Number) call(tab, "getX")).doubleValue() + 8, ((Number) call(tab, "getY")).doubleValue() + 8);
            }, () -> showing(menu + "SettingsContainerMenu"), () -> inspect(label + "-settings", settingsLayout), 12);
            add(label + "-escape", InWorldGameplayHarness::pressEscape,
                () -> showing(menu + "ContainerMenu") && MovingStorageFixture.loaded(sessions().get(0).menu()),
                () -> inspect(label + "-returned", layout), 12);
            add(label + "-persisted", () -> server(() -> MovingStorageFixture.loaded(serverMenu())
                    && player().inventoryMenu.getCarried().isEmpty() && player().getInventory().getItem(11).isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 4);
            if (item.equals("backpack")) nestedBackpack(label);
            remove(label);
        }

        private static void backpackKey() {
            int key = ((Number) field(ClassFor("com.mojang.blaze3d.platform.InputConstants"), "KEY_B")).intValue();
            String version = VersionInfo.MINECRAFT_VERSION;
            if (version.equals("1.20.1") || version.equals("1.21.1")) call(screen(), "keyPressed", key, 0, 0);
            else call(screen(), "keyPressed", construct(ClassFor("net.minecraft.client.input.KeyEvent"), key, 0, 0));
        }

        private static void hoverBackpack(double[] point) {
            hudPointerAt(point[0], point[1]);
            call(screen(), "mouseMoved", point[0], point[1]);
        }

        private static void mouseBackpack(double[] point) {
            Object binding = field(ClassFor("net.p3pp3rf1y.sophisticatedbackpacks.client.KeybindHandler"), "BACKPACK_OPEN_KEYBIND");
            Object old = "fabric".equals(System.getenv("SIU_FUNCTIONAL_TEST_LOADER"))
                    ? field(binding, "key") : call(binding, "getKey");
            int button = 4;
            call(binding, "setKey", call(enumValue("com.mojang.blaze3d.platform.InputConstants$Type", "MOUSE"), "getOrCreate", button));
            try {
                call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
                hoverBackpack(point);
                mouse("mouseClicked", point[0], point[1], button, 0, 0);
                mouse("mouseReleased", point[0], point[1], button, 0, 0);
            } finally {
                call(binding, "setKey", old);
                call(ClassFor("net.minecraft.client.KeyMapping"), "resetMapping");
            }
        }

        private static boolean backpackLocked(net.minecraft.world.entity.player.Player owner) {
            return com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(owner, 9);
        }

        private static Slot wornSlot(AbstractContainerMenu menu) {
            for (Object accessory : (List<?>) call(menu, "displayedSlots")) {
                if ("back".equals(call(field(accessory, "group"), "id")) && number(accessory, "accessoryIndex") == 0)
                    return accessory instanceof Slot slot ? slot : (Slot) field(accessory, "nativeSlot");
            }
            throw new IllegalStateException("Missing Curios back equipment slot");
        }

        private static boolean wornLocked(net.minecraft.world.entity.player.Player player) {
            return (boolean) call(ClassFor("com.salts_inventory_update.compat.curios.CurioItemSources"),
                    "locked", player, "back", 0);
        }

        private void wornPanel(String label) {
            add(label + "-character", () -> {
                if (windowKind("CHARACTER") == null) InventoryDesktopScreen.openOrToggleCharacter(mc);
                accessoryCharacter().moveTo(30, 200);
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
                moveQaWindow(windowKind("INVENTORY"), 335, 250);
            }, () -> windowKind("CHARACTER") != null && windowKind("INVENTORY") != null, () -> {}, 6);
            add(label + "-curios", () -> dispatchMovementKey("KEY_G", "PRESS"),
                    () -> curiosSession() != null, () -> {
                        dispatchMovementKey("KEY_G", "RELEASE");
                        curiosActivate();
                    }, 8);
        }

        private void wornOpen(String label) {
            add(label + "-world", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null && sessions().isEmpty(),
                    () -> {}, 8);
            add(label + "-key", () -> dispatchMovementKey("KEY_B", "PRESS"), () -> showing("BackpackContainer"),
                    () -> {
                        dispatchMovementKey("KEY_B", "RELEASE");
                        inspect(label, "STANDARD");
                        moveQaWindow(activeWindow, 335, 60);
                    }, 12);
        }

        private void wornBackpack() {
            var item = (net.minecraft.world.item.Item) registryValue("ITEM", "sophisticatedbackpacks:backpack");
            add("wornpack-seed", () -> server(() -> {
                command("gamemode survival @a");
                player().getInventory().setItem(9, new ItemStack(item));
                player().inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(9).is(item),
                    () -> check("wornpack-survival", !infiniteItems()), 8);
            wornPanel("wornpack-start");
            add("wornpack-pickup", () -> accessoryPlayerClick(9, left()),
                    () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
            add("wornpack-equip", () -> clickSlot(wornSlot(currentSession().menu()).index, left()),
                    () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                            && wornSlot(currentSession().menu()).getItem().is(item), () -> capture("wornpack-equipped"), 8);
            wornOpen("wornpack");
            wornPanel("wornpack-joined");
            add("wornpack-click", () -> {
                Slot slot = wornSlot(currentSession().menu());
                check("wornpack-source", wornLocked(mc.player) && !slot.mayPickup(mc.player) && !backpackLocked(mc.player));
                clickSlot(slot.index, left());
            }, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                    && wornSlot(currentSession().menu()).getItem().is(item), () -> capture("wornpack-locked"), 8);
            add("wornpack-authority", () -> server(() -> wornLocked(player()) && !wornSlot(serverMenu()).mayPickup(player())
                    && wornSlot(serverMenu()).getItem().is(item) && player().inventoryMenu.getCarried().isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check("wornpack-server-lock", Boolean.TRUE.equals(task.join())), 5);
            add("wornpack-close", () -> {
                activeSession = sessions().stream().filter(s -> s.menu().getClass().getSimpleName().equals("BackpackContainer"))
                        .findFirst().orElseThrow();
                hoverBackpack(slotPoint(0));
                backpackKey();
            }, () -> sessions().size() == 1 && curiosSession() != null, () -> {
                curiosActivate();
                check("wornpack-release", !wornLocked(mc.player) && wornSlot(currentSession().menu()).mayPickup(mc.player));
                capture("wornpack-released");
            }, 8);
            add("wornpack-released-check", () -> server(() -> !wornLocked(player()) && wornSlot(serverMenu()).mayPickup(player())),
                    InWorldGameplayHarness::taskDone, () -> check("wornpack-server-release", Boolean.TRUE.equals(task.join())), 5);
            wornOpen("wornpack-reopened");
            add("wornpack-replacement", () -> server(() -> {
                Object group = ((Optional<?>) call(curiosInventory(player()), "getStacksHandler", "back")).orElseThrow();
                Object backing = call(group, "getStacks");
                ItemStack worn = (ItemStack) call(backing, "getStackInSlot", 0);
                if (!worn.is(item)) throw new IllegalStateException("Missing equipped backpack before replacement");
                player().getInventory().setItem(9, worn.copy());
                call(backing, "setStackInSlot", 0, new ItemStack(item));
                return null;
            }), () -> taskDone() && sessions().isEmpty() && !wornLocked(mc.player), () -> {}, 10);
            add("wornpack-finished", () -> server(() -> !wornLocked(player()) && player().getInventory().getItem(9).is(item)),
                    InWorldGameplayHarness::taskDone, () -> check("wornpack-cleanup", Boolean.TRUE.equals(task.join())), 5);
        }

        private static void stashTarget() {
            hoverBackpack(slotPoint(0, 9, windowKind("INVENTORY")));
        }

        private void stash() {
            add("stash-seed", () -> server(() -> {
                command("gamemode survival @a");
                MountedStorageFixture.seedStash(player(), (net.minecraft.world.item.Item)
                        registryValue("ITEM", "sophisticatedbackpacks:backpack"));
                return null;
            }), () -> taskDone() && !infiniteItems() && mc.player.getInventory().getItem(12).is(Items.DIRT),
                    () -> check("stash-survival", !infiniteItems()), 8);
            add("stash-player", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                    () -> windowKind("INVENTORY") != null, () -> {}, 6);
            for (int index : new int[]{10, 11}) {
                String label = index == 10 ? "stash-space" : "stash-match";
                int amount = index == 10 ? 3 : 5;
                add(label + "-pickup", () -> accessoryPlayerClick(index, left()),
                        () -> carried() == amount && !DesktopContainerClient.hasPendingSlotMutations(), () -> {
                    if (index == 10) {
                        Object window = windowKind("INVENTORY");
                        var context = (DesktopWindowContext<?, ?>) call(screen(), "apiContext", window, null, 0, 0);
                        var bounds = context.builtinSlotBounds(9).orElseThrow();
                        double[] target = slotPoint(0, 9, window);
                        check("stash-space-geometry", bounds.x() + 8 == target[0] && bounds.y() + 8 == target[1]
                                && bounds.width() == 16 && bounds.height() == 16 && context.builtinSlotBounds(0).isEmpty());
                        capture(label);
                    }
                }, 8);
                String hover = index == 10 ? "stash-hint" : "stash-preview";
                add(hover + "-hover", MovingStorageProbe::stashTarget, () -> true, () -> capture(hover), 14);
                if (index == 11) {
                    add(label + "-marker", () -> hoverBackpack(slotPoint(0, 11, windowKind("INVENTORY"))),
                            () -> true, () -> capture(label), 6);
                }
                add(label + "-deposit", () -> accessoryPlayerClick(9, right()),
                        () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                                && mc.player.inventoryMenu.getSlot(9).hasItem() && !mc.player.inventoryMenu.getSlot(index).hasItem(),
                        () -> {}, 8);
            }
            add("stash-reverse-pickup", () -> accessoryPlayerClick(9, left()),
                    () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations(), () -> capture("stash-reverse"), 8);
            add("stash-reverse-deposit", () -> accessoryPlayerClick(12, right()),
                    () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations()
                            && !mc.player.inventoryMenu.getSlot(12).hasItem(), () -> {}, 8);
            add("stash-reverse-return", () -> accessoryPlayerClick(9, left()),
                    () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                            && mc.player.inventoryMenu.getSlot(9).hasItem(), () -> {}, 8);
            stashContents("stash", 7);
            addContainer("stash-chest", "minecraft:chest", 0);
            add("stash-reopen", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                    () -> windowKind("INVENTORY") != null, () -> {}, 6);
            stashContents("stash-chest", 39);
            stashOverlap();
        }

        private static void stashOverlap() {
            addTankInventory("stash-overlap");
            add("stash-spare", () -> server(() -> {
                var bag = (net.minecraft.world.item.Item) registryValue("ITEM", MountedStorageFixture.CHILD);
                player().getInventory().setItem(10, new ItemStack(bag));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.inventoryMenu.getSlot(10).hasItem(), () -> {}, 6);
            add("stash-spare-pickup", () -> accessoryPlayerClick(10, left()),
                    () -> carried() == 1 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
            double[] point = new double[2];
            add("stash-hosted-hover", () -> {
                var target = slotPoint(1);
                point[0] = target[0];
                point[1] = target[1];
                hoverBackpack(point);
            }, () -> carried() == 1, () -> capture("stash-hosted-hover"), 10);
            add("stash-overlap", () -> {
                var inventory = windowKind("INVENTORY");
                var context = (DesktopWindowContext<?, ?>) call(screen(), "apiContext", inventory, null, 0, 0);
                var empty = slotPoint(0, 10, inventory);
                context.windowHandle().moveTo(number(inventory, "x") + (int) (point[0] - empty[0]),
                        number(inventory, "y") + (int) (point[1] - empty[1]));
                hoverBackpack(point);
            }, () -> {
                var hit = call(screen(), "slotAt", point[0], point[1]);
                return hit != null && (int) call(hit, "sessionId") == 0 && (int) call(hit, "slotId") == 10;
            }, () -> {
                check("stash-front-owner", carried() == 1 && !mc.player.inventoryMenu.getSlot(10).hasItem());
                capture("stash-overlap");
            }, 8);
            add("stash-spare-return", () -> accessoryPlayerClick(10, left()),
                    () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                            && mc.player.inventoryMenu.getSlot(10).hasItem(), () -> {}, 6);
            add("stash-overlap-check", () -> server(() -> MountedStorageFixture.stashedContents(serverMenu(), 39)
                            && player().inventoryMenu.getSlot(10).hasItem()), InWorldGameplayHarness::taskDone,
                    () -> check("stash-overlap-authority", Boolean.TRUE.equals(task.join())), 4);
        }

        private void stashContents(String label, int dirt) {
            add(label + "-target", MovingStorageProbe::stashTarget, () -> true, () -> {}, 5);
            add(label + "-open", MovingStorageProbe::backpackKey, () -> showing("BackpackContainer")
                    && MountedStorageFixture.stashedContents(sessions().get(0).menu(), dirt),
                    () -> inspect(label + "-contents", "STANDARD"), 10);
            add(label + "-authority", () -> server(() -> MountedStorageFixture.stashedContents(serverMenu(), dirt)),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-server-contents", Boolean.TRUE.equals(task.join())), 5);
        }

        private static void stashChest() {
            addTankInventory("stash-chest");
            add("stash-chest-pickup", () -> accessoryPlayerClick(9, left()), () -> carried() == 1
                    && !DesktopContainerClient.hasPendingSlotMutations() && currentSession().menu().getSlot(0).getItem().getCount() == 32,
                    () -> {
                var context = (DesktopWindowContext<?, ?>) call(screen(), "apiContext", activeWindow, null, 0, 0);
                var bounds = context.builtinSlotBounds(0).orElseThrow();
                var point = slotPoint(0);
                check("stash-chest-geometry", bounds.x() + 8 == point[0] && bounds.y() + 8 == point[1]);
                capture("stash-chest-marker");
            }, 10);
            add("stash-chest-deposit", () -> clickSlot(0, right()), () -> carried() == 1
                    && !DesktopContainerClient.hasPendingSlotMutations() && !currentSession().menu().getSlot(0).hasItem(), () -> {}, 8);
            add("stash-chest-return", () -> accessoryPlayerClick(9, left()), () -> carried() == 0
                    && !DesktopContainerClient.hasPendingSlotMutations() && mc.player.inventoryMenu.getSlot(9).hasItem(), () -> {}, 8);
            add("stash-chest-empty", () -> server(() -> !serverMenu().getSlot(0).hasItem()),
                    InWorldGameplayHarness::taskDone, () -> check("stash-chest-server-empty", Boolean.TRUE.equals(task.join())), 5);
        }

        private void portableBackpack() {
            add("backpack-seed", () -> server(() -> {
                command("gamemode survival @a");
                var item = (net.minecraft.world.item.Item) registryValue("ITEM", "sophisticatedbackpacks:backpack");
                player().getInventory().setItem(9, new ItemStack(item));
                player().getInventory().setItem(10, new ItemStack((net.minecraft.world.item.Item)
                        registryValue("ITEM", "sophisticatedbackpacks:tank_upgrade")));
                player().getInventory().setItem(11, new ItemStack(Items.WATER_BUCKET));
                MountedStorageFixture.seedBackpack(player(), id -> (net.minecraft.world.item.Item) registryValue("ITEM", id));
                return null;
            }), () -> taskDone() && !infiniteItems() && !mc.player.getInventory().getItem(13).isEmpty(),
                    () -> check("backpack-survival", !infiniteItems() && mc.player.getMainHandItem().isEmpty()), 8);
            add("backpack-player", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                    () -> windowKind("INVENTORY") != null, () -> {}, 6);
            add("backpack-target", () -> hoverBackpack(slotPoint(0, 9, windowKind("INVENTORY"))),
                    () -> true, () -> {}, 5);
            add("backpack-open", MovingStorageProbe::backpackKey, () -> showing("BackpackContainer"), () -> {
                inspect("backpack", "STANDARD");
                check("backpack-locked", backpackLocked(mc.player));
            }, 12);
            addTankInventory("backpack");
            backpackTank();
            nestedBackpack("backpack");
            add("backpack-close-target", () -> hoverBackpack(slotPoint(2)), () -> true, () -> {}, 5);
            add("backpack-close", MovingStorageProbe::backpackKey, () -> sessions().isEmpty(),
                    () -> check("backpack-released", !backpackLocked(mc.player)), 8);
            add("backpack-reopen", () -> mouseBackpack(slotPoint(0, 9, windowKind("INVENTORY"))),
                    () -> showing("BackpackContainer"), () -> {
                        inspect("backpack-mouse", "STANDARD");
                        check("backpack-mouse-contents", backpackLocked(mc.player) && carried() == 0 &&
                                currentSession().menu().getSlot(1).getItem().getItem() == registryValue("ITEM", MountedStorageFixture.CHILD));
                    }, 12);
            add("backpack-aux-child", () -> mouseBackpack(slotPoint(1)), () -> showing("BackpackContainer")
                    && !MountedStorageFixture.firstLevel(sessions().get(0).menu()),
                    () -> check("backpack-mouse-child", backpackLocked(mc.player)), 12);
            add("backpack-aux-return", MovingStorageProbe::backpackKey, () -> showing("BackpackContainer")
                    && MountedStorageFixture.firstLevel(sessions().get(0).menu()), () -> {}, 12);
            add("backpack-mouse-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                    () -> check("backpack-mouse-release", !backpackLocked(mc.player)), 6);
            add("backpack-unlocked", () -> server(() -> !backpackLocked(player()) && player().inventoryMenu.getCarried().isEmpty()
                    && player().getInventory().getItem(9).getItem() == registryValue("ITEM", "sophisticatedbackpacks:backpack")),
                    InWorldGameplayHarness::taskDone, () -> check("backpack-server-release", Boolean.TRUE.equals(task.join())), 4);
            equippedBackpack("backpack-chest", 9, 38, 6);
            equippedBackpack("backpack-offhand", 38, 40, 45);
        }

        private static boolean backpackColumns(AbstractContainerMenu menu, int taken) {
            return (int) call(menu, "getColumnsTaken") == taken
                    && (int) call(menu, "getNumberOfStorageInventorySlots") == (9 - taken) * 3;
        }

        private void backpackTank() {
            var upgradeId = "sophisticatedbackpacks:tank_upgrade";
            add("backpack-tank-pickup", () -> {
                double[] p = slotPoint(0, 10, windowKind("INVENTORY"));
                clickAt(p[0], p[1]);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && ((ItemStack) field(screen(), "sharedCarried")).getItem() == registryValue("ITEM", upgradeId), () -> {}, 6);
            for (boolean install : new boolean[] {true, false}) {
                int columns = install ? 2 : 0;
                String label = install ? "backpack-tank-installed" : "backpack-tank-removed";
                add(label, () -> {
                    var menu = currentSession().menu();
                    var socket = MountedStorageFixture.firstUpgrade(menu);
                    clickSlot(com.salts_inventory_update.api.desktop.DesktopMenuBindings.indexOf(menu, socket), left());
                }, () -> carried() == (install ? 0 : 1) && !DesktopContainerClient.hasPendingSlotMutations()
                        && backpackColumns(currentSession().menu(), columns), () -> {
                            var menu = currentSession().menu();
                            check(label + "-last-cell", slotPoint((9 - columns) * 3 - 1).length == 2);
                            check(label + "-socket", MountedStorageFixture.firstUpgrade(menu).hasItem() == install);
                            capture(label);
                        }, 10);
                add(label + "-verify", () -> server(() -> backpackColumns(serverMenu(), columns)
                        && MountedStorageFixture.firstUpgrade(serverMenu()).hasItem() == install),
                        InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 4);
                if (install) backpackWater();
            }
            add("backpack-tank-return", () -> {
                double[] p = slotPoint(0, 10, windowKind("INVENTORY"));
                clickAt(p[0], p[1]);
            }, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                    && mc.player.getInventory().getItem(10).getItem() == registryValue("ITEM", upgradeId), () -> {}, 8);
        }

        private void backpackWater() {
            boolean fabric = "fabric".equals(System.getenv("SIU_FUNCTIONAL_TEST_LOADER"));
            Runnable bucket = () -> {
                var p = slotPoint(0, 11, windowKind("INVENTORY"));
                clickAt(p[0], p[1]);
            };
            add("backpack-water-pickup", bucket, () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && tankCursor((ItemStack) field(screen(), "sharedCarried"), false), () -> {}, 6);
            for (boolean fill : new boolean[] {true, false}) {
                String label = fill ? "backpack-tank-filled" : "backpack-tank-drained";
                add(label, () -> {
                    // A column change can replace the window without changing its session ID.
                    Object window = windowSession(currentSession().sessionId());
                    Object layout = field(field(window, "apiState"), "layout");
                    var controls = (List<?>) call(layout, "inventoryControls");
                    Object gauge = controls.get(0);
                    int x = (int) call(gauge, "getX"), y = (int) call(gauge, "getY");
                    int width = (int) call(gauge, "getWidth"), height = (int) call(gauge, "getHeight");
                    var last = slotPoint(6);
                    check(label + "-gauge", controls.size() == 1 && width == 18 && height == 54
                            && x == last[0] + 18 && y == last[1] - 9
                            && x + width <= number(window, "x") + number(window, "width"));
                    hudPointerAt(mc.getWindow().getGuiScaledWidth() - 4, 4);
                    clickAt(x + width / 2.0, y + height / 2.0);
                }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                        && tankCursor((ItemStack) field(screen(), "sharedCarried"), fill)
                        && MountedStorageFixture.backpackWater(currentSession().menu(), fabric, fill),
                        () -> capture(label), 10);
                add(label + "-verify", () -> server(() -> MountedStorageFixture.backpackWater(serverMenu(), fabric, fill)
                        && tankCursor(player().inventoryMenu.getCarried(), fill)), InWorldGameplayHarness::taskDone,
                        () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 4);
            }
            add("backpack-water-return", bucket, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                    && mc.player.getInventory().getItem(11).is(Items.WATER_BUCKET), () -> {}, 8);
        }

        private void equippedBackpack(String label, int from, int inventorySlot, int menuSlot) {
            add(label + "-equip", () -> server(() -> {
                var inventory = player().getInventory();
                if (!inventory.getItem(inventorySlot).isEmpty()) throw new IllegalStateException("Occupied equipment slot");
                inventory.setItem(inventorySlot, inventory.removeItemNoUpdate(from));
                inventory.setChanged();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(from).isEmpty()
                    && mc.player.getInventory().getItem(inventorySlot).getItem() == registryValue("ITEM", "sophisticatedbackpacks:backpack"),
                    () -> {}, 8);
            boolean offhand = menuSlot == 45;
            add(label + "-character", () -> {
                if (offhand) {
                    SaltsInventoryConfig.update(config -> config.returnHotbarToInventory = true);
                    accessoryOpen();
                } else InventoryDesktopScreen.openOrToggleCharacter(mc);
            }, () -> windowKind("CHARACTER") != null && (windowKind("INVENTORY") != null) == offhand, () -> {}, 8);
            add(label + "-target", () -> hoverBackpack(slotPoint(0, menuSlot, windowKind("CHARACTER"))),
                    () -> true, () -> {}, 5);
            add(label + "-open", MovingStorageProbe::backpackKey, () -> showing("BackpackContainer"), () -> {
                inspect(label, "STANDARD");
                check(label + "-locked", com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(mc.player, inventorySlot)
                        && !com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(mc.player, from)
                        && currentSession().menu().getSlot(1).getItem().getItem() == registryValue("ITEM", MountedStorageFixture.CHILD));
            }, 12);
            add(label + "-authority", () -> server(() ->
                    com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(player(), inventorySlot)
                    && !com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(player(), from)),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-server-lock", Boolean.TRUE.equals(task.join())), 4);
            add(label + "-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                    () -> check(label + "-released", !com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(mc.player, inventorySlot)), 6);
        }

        private void nestedBackpack(String label) {
            for (String input : List.of(MountedStorageFixture.INCEPTION, MountedStorageFixture.CHILD)) {
                boolean upgrade = input.equals(MountedStorageFixture.INCEPTION);
                String action = label + (upgrade ? "-inception" : "-nested");
                add(action + "-pickup", () -> {
                    var point = slotPoint(0, upgrade ? 12 : 13, windowKind("INVENTORY"));
                    clickAt(point[0], point[1]);
                }, () -> !DesktopContainerClient.hasPendingSlotMutations()
                        && ((ItemStack) field(screen(), "sharedCarried")).getItem() == registryValue("ITEM", input), () -> {}, 6);
                add(action, () -> {
                    var menu = currentSession().menu();
                    var target = upgrade ? MountedStorageFixture.firstUpgrade(menu) : menu.getSlot(1);
                    clickSlot(com.salts_inventory_update.api.desktop.DesktopMenuBindings.indexOf(menu, target), left());
                }, () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                        && (upgrade ? MountedStorageFixture.firstUpgrade(currentSession().menu()) : currentSession().menu().getSlot(1))
                                .getItem().getItem() == registryValue("ITEM", input), () -> capture(action), 8);
                if (upgrade && !mounted) {
                    addUpgradeToggle(action, 0, false);
                    addUpgradeToggle(action, 0, true);
                }
            }
            String container = mounted ? "MountedBackpackContainerMenu" : "BackpackContainer";
            add(label + "-hover-child", () -> hoverBackpack(slotPoint(1)),
                    () -> field(field(field(windowSession(currentSession().sessionId()), "apiState"), "screen"), "hoveredSlot")
                            == currentSession().menu().getSlot(1),
                    () -> {}, 6);
            add(label + "-child", MovingStorageProbe::backpackKey,
                    () -> showing(container) && !MountedStorageFixture.firstLevel(sessions().get(0).menu()),
                    () -> {
                        if (mounted) check(label + "-child-source", activeSession.sourceKey().equals(sessions().get(0).sourceKey()));
                        else check(label + "-child-lock", backpackLocked(mc.player));
                        inspect(label + "-child", "STANDARD");
                    }, 12);
            if (!mounted) {
                add(label + "-child-locked", () -> server(() -> backpackLocked(player())
                        && !MountedStorageFixture.firstLevel(serverMenu())), InWorldGameplayHarness::taskDone,
                        () -> check(label + "-child-server-lock", Boolean.TRUE.equals(task.join())), 4);
            }
            add(label + "-parent", InWorldGameplayHarness::pressEscape,
                    () -> showing(container) && MountedStorageFixture.firstLevel(sessions().get(0).menu())
                            && (!mounted || MovingStorageFixture.loaded(sessions().get(0).menu())),
                    () -> {
                        if (mounted) check(label + "-parent-source", activeSession.sourceKey().equals(sessions().get(0).sourceKey()));
                        else check(label + "-parent-lock", backpackLocked(mc.player));
                        inspect(label + "-parent", "STANDARD");
                    }, 12);
            add(label + "-nested-state", () -> server(() ->
                    MountedStorageFixture.firstUpgrade(serverMenu()).getItem().getItem() == registryValue("ITEM", MountedStorageFixture.INCEPTION)
                    && serverMenu().getSlot(1).getItem().getItem() == registryValue("ITEM", MountedStorageFixture.CHILD)
                    && player().getInventory().getItem(12).isEmpty() && player().getInventory().getItem(13).isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-nested-authority", Boolean.TRUE.equals(task.join())), 5);
        }

        private void remove(String label) {
            add(label + "-remove", () -> server(() -> {
                if (mounted) MountedStorageFixture.disassemble(serverLevel(), bearing);
                else serverLevel().getEntity(vehicleId).discard();
                return null;
            }), () -> taskDone() && sessions().isEmpty() && mc.level.getEntity(vehicleId) == null
                    && (!mounted || mc.level.getBlockState(bearing.above()).getBlock() == registryValue("BLOCK", storage)),
                () -> {
                    check(label + "-source-closed", windowSession(activeSession.sessionId()) == null);
                    if (mounted) check(label + "-restored", mc.level.getBlockState(bearing.above()).getBlock() == registryValue("BLOCK", storage));
                }, 8);
            if (mounted && !label.equals("mounted-tank")) {
                add(label + "-inspect", () -> server(() -> MountedStorageFixture.contentsRestored(serverLevel(), bearing)),
                        InWorldGameplayHarness::taskDone,
                        () -> check(label + "-contents-restored", Boolean.TRUE.equals(task.join())), 4);
            }
        }
    }

    /** Compare the live FTB widget on a vanilla inventory with the movable player window. */
    private static final class FtbProbe {
        private static final Class<?> GROUP = ClassFor("dev.ftb.mods.ftblibrary.sidebar.SidebarGroupGuiButton");
        private static final Class<?> ATTACHMENT = ClassFor("com.salts_inventory_update.compat.nativewindows.FtbSidebar");
        private static final String MAP = "ftbchunks:chunks";
        private Map<String, List<Integer>> original;
        private Object retired;
        private int oldX, oldY;

        private static List<?> attached() {
            return ((List<?>) field(screen(), "windows")).stream()
                .flatMap(w -> ((List<?>) field(w, "builtinAttachments")).stream()).filter(ATTACHMENT::isInstance).toList();
        }

        private static List<?> direct() {
            return ((List<?>) call(nativeScreen(), "children")).stream().filter(GROUP::isInstance).toList();
        }

        private static Object group() {
            var attachments = attached();
            if (attachments.size() != 1) throw new IllegalStateException("FTB sidebar count " + attachments.size());
            return GROUP.cast(Objects.requireNonNull(field(attachments.get(0), "widget"), "No visible FTB sidebar"));
        }

        private static String id(Object button) {
            return call(call(button, "getSidebarButton"), "getId").toString();
        }

        private static Map<String, List<Integer>> layout(Object group) {
            var result = new TreeMap<String, List<Integer>>();
            for (Object button : ((Map<?, ?>) field(group, "realLocationMap")).keySet()) {
                if (result.put(id(button), List.of(number(button, "x"), number(button, "y"))) != null)
                    throw new IllegalStateException("Duplicate FTB control " + id(button));
            }
            return result;
        }

        private int center(int axis) {
            return original.get(MAP).get(axis) + 8;
        }

        private void point() { hudPointerAt(center(0), center(1)); }

        private static boolean mapOpen() {
            var current = nativeScreen();
            return current != null && current.getClass().getName().endsWith(".ScreenWrapper")
                && call(current, "getGui").getClass().getName().endsWith(".LargeMapScreen");
        }

        static void machineOnly() {
            add("ftb-check-furnace", () -> {}, () -> !sessions().isEmpty(), () ->
                check("ftb-machine-only", windowKind("INVENTORY") == null && attached().isEmpty()
                    && direct().isEmpty() && currentSession().menu().getType() == registryValue("MENU", "minecraft:furnace")), 5);
        }

        void schedule() {
            add("ftb-native-open", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    var nativeGroups = direct();
                    if (nativeGroups.size() != 1) throw new IllegalStateException("Native FTB group count " + nativeGroups.size());
                    original = layout(nativeGroups.get(0));
                    record("ftb-native-layout", "INFO", original.toString());
                    check("ftb-native-controls", original.keySet().containsAll(Set.of(MAP, "ftbquests:quests", "ftbteams:my_team")));
                }, 15);
            add("ftb-native-hover", this::point, () -> true, () -> capture("ftb-native"), 10);
            add("ftb-native-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            add("ftb-open", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> windowKind("INVENTORY") != null, () -> {
                check("ftb-single-widget", attached().size() == 1 && direct().isEmpty());
                check("ftb-matches-native", original.equals(layout(group())));
            }, 12);
            add("ftb-sidebar-hover", this::point, () -> true, () -> {
                check("ftb-map-hover", MAP.equals(id(field(group(), "mouseOver"))));
                capture("ftb-inventory");
            }, 10);
            add("ftb-move", () -> {
                Object inventory = windowKind("INVENTORY");
                oldX = number(inventory, "x");
                oldY = number(inventory, "y");
                if ((boolean) field(inventory, "locked")) clickWindowControl(inventory, "LOCK");
                moveQaWindow(inventory, oldX > 120 ? 62 : 240, 108);
            }, () -> true, () -> {
                Object inventory = windowKind("INVENTORY");
                check("ftb-viewport-anchor", (oldX != number(inventory, "x") || oldY != number(inventory, "y"))
                    && original.equals(layout(group())));
                capture("ftb-moved");
            }, 10);
            add("ftb-edit-pointer", this::point, () -> true, () -> {}, 5);
            add("ftb-edit", () -> {
                mouse("mouseClicked", center(0), center(1), right(), 0, 0);
                mouse("mouseReleased", center(0), center(1), right(), 0, 0);
            }, () -> true, () -> {
                check("ftb-edit-mode", (boolean) field(group(), "isEditMode"));
                capture("ftb-edit");
            }, 10);
            add("ftb-edit-pick", () -> {
                var map = layout(group()).get(MAP);
                hudPointerAt(map.get(0) + 8, map.get(1) + 8);
            }, () -> true, () -> {
                var map = layout(group()).get(MAP);
                mouse("mouseClicked", map.get(0) + 8, map.get(1) + 8, left(), 0, 0);
                check("ftb-edit-selection", MAP.equals(id(field(group(), "selectedButton"))));
                retired = attached().get(0);
            }, 6);
            add("ftb-close-pressed", InWorldGameplayHarness::closeWindows, () -> windowKind("INVENTORY") == null,
                () -> check("ftb-cancelled", field(retired, "widget") == null && number(retired, "pressed") == -1), 5);
            add("ftb-reopen", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> windowKind("INVENTORY") != null,
                () -> check("ftb-no-layout-change", !(boolean) field(group(), "isEditMode") && original.equals(layout(group()))), 12);
            add("ftb-return-pointer", this::point, () -> true, () -> {}, 6);
            add("ftb-drag-out", () -> {
                // The release precedes a new hover frame. FTB still remembers its previous target.
                mouse("mouseClicked", center(0), center(1), left(), 0, 0);
                mouse("mouseReleased", mc.getWindow().getGuiScaledWidth() / 2d,
                    mc.getWindow().getGuiScaledHeight() / 2d, left(), 0, 0);
            }, () -> true, () -> check("ftb-release-outside", !mapOpen() && windowKind("INVENTORY") != null
                && number(attached().get(0), "pressed") == -1), 6);
            add("ftb-map-pointer", this::point, () -> true, () -> {}, 6);
            add("ftb-map-open", () -> clickAt(center(0), center(1)), FtbProbe::mapOpen,
                () -> capture("ftb-map"), 20);
            add("ftb-map-return", () -> {
                try { call(nativeScreen(), "keyPressed", 256, 0, 0); }
                catch (IllegalArgumentException modern) {
                    call(nativeScreen(), "keyPressed", construct(ClassFor("net.minecraft.client.input.KeyEvent"), 256, 0, 0));
                }
            }, () -> nativeScreen() == null || nativeScreen() == screen(), () -> {}, 8);
            add("ftb-return-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {
                check("ftb-restored-widget", direct().isEmpty() && original.equals(layout(group())));
                capture("ftb-return");
            }, 12);
            addContainer("ftb-machine", "minecraft:furnace", 0);
        }
    }

    private static final class TrashSlotProbe {
        private static final Class<?> PANEL = ClassFor("com.salts_inventory_update.compat.nativewindows.TrashSlotPanel");
        private static final Class<?> HANDLER = ClassFor("net.blay09.mods.trashslot.client.TrashSlotGuiHandler");
        private static final Class<?> HELPER = ClassFor("net.blay09.mods.trashslot.TrashHelper");
        private static final Class<?> ACTIONS = ClassFor("com.salts_inventory_update.compat.nativewindows.TrashActions");
        private com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks.Lease lease;
        private int oldX, oldY, oldWindowX, oldWindowY;
        private int savedX, savedY;

        private Object panel(String kind) {
            var matches = ((List<?>) field(windowKind(kind), "builtinAttachments")).stream().filter(PANEL::isInstance).toList();
            if (matches.size() != 1) throw new IllegalStateException("TrashSlot attachment count " + matches.size());
            return matches.get(0);
        }
        private Object panel() { return panel("INVENTORY"); }
        private int x() { return (int) call(panel(), "x") + 8; }
        private int y() { return (int) call(panel(), "y") + 8; }
        private int stored() { return ((net.minecraft.world.inventory.Slot) call(HANDLER, "getTrashSlot")).getItem().getCount(); }
        private void captureEmpty() {
            int left = x() - 8, top = y() - 8, screenWidth = mc.getWindow().getGuiScaledWidth();
            CAPTURE_CHECKS.put("trashslot-inventory", path -> {
                try {
                    var image = javax.imageio.ImageIO.read(path.toFile());
                    double scale = (double) image.getWidth() / screenWidth;
                    int glyph = 0, plate = 0;
                    for (int y = 0; y < 16; y++) {
                        for (int x = 0; x < 16; x++) {
                            int color = image.getRGB((int) ((left + x + .5) * scale), (int) ((top + y + .5) * scale));
                            int green = color >> 8 & 255;
                            if (green < 90) glyph++;
                            if (green >= 115 && green < 165) plate++;
                        }
                    }
                    record("trashslot-empty-icon", glyph >= 20 && plate >= 100 ? "PASS" : "FAIL",
                        glyph + " glyph and " + plate + " plate pixels in the visible empty slot");
                } catch (java.io.IOException failure) {
                    throw new IllegalStateException("Cannot read empty trash slot capture", failure);
                }
            });
            capture("trashslot-inventory");
        }
        private int count(int slot) { return mc.player.inventoryMenu.getSlot(slot).getItem().getCount(); }
        private boolean active() {
            Object owner = windowKind("INVENTORY");
            var regions = (List<?>) field(panel(), "regions");
            return (boolean) field(panel(), "visible") && x() >= 8 && y() >= 8
                && regions.size() == 1 && (boolean) call(regions.get(0), "contains", number(owner, "x"), number(owner, "y"),
                    (double) x(), (double) y())
                && x() + 8 <= mc.getWindow().getGuiScaledWidth() && y() + 8 <= mc.getWindow().getGuiScaledHeight()
                && call(screen(), "slotAt", (double) x(), (double) y()) == null;
        }
        private void point(int slot, boolean click) {
            double[] point = slotPoint(0, slot, windowKind("INVENTORY"));
            hudPointerAt(point[0], point[1]);
            if (click) clickAt(point[0], point[1]);
        }
        private void trash(int button) {
            hudPointerAt(x(), y());
            mouse("mouseClicked", x(), y(), button, 0, 0);
            mouse("mouseReleased", x(), y(), button, 0, 0);
        }
        private void key(int code, int modifiers) {
            if (VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) call(screen(), "keyPressed", code, 0, modifiers);
            else call(screen(), "keyPressed", construct(ClassFor("net.minecraft.client.input.KeyEvent"), code, 0, modifiers));
        }
        private void verify(String name, int held, int trash, int dirt) {
            add(name + "-authority", () -> server(() -> {
                var menu = player().inventoryMenu;
                var item = (ItemStack) call(HELPER, "getTrashItem", player());
                return item.getCount() == trash && menu.getCarried().getCount() == held
                    && menu.getSlot(9).getItem().getCount() == dirt && menu.getSlot(12).getItem().getCount() == 4;
            }), InWorldGameplayHarness::taskDone, () -> check(name,
                Boolean.TRUE.equals(task.join()) && carried() == held && stored() == trash && count(9) == dirt && count(12) == 4), 5);
        }
        private void mode(String mode, boolean creative) {
            add("trashslot-mode-" + mode, () -> {
                closeWindows();
                server(() -> { command("gamemode " + mode + " @a"); return null; });
            }, () -> taskDone() && infiniteItems() == creative, () -> {}, 8);
        }

        void schedule() {
            add("trashslot-seed", () -> server(() -> {
                command("gamemode survival @a");
                var owner = player();
                owner.inventoryMenu.getSlot(9).set(new ItemStack(Items.DIRT, 4));
                owner.inventoryMenu.getSlot(10).set(new ItemStack(Items.STONE, 2));
                owner.inventoryMenu.getSlot(11).set(new ItemStack(Items.STONE, 3));
                owner.inventoryMenu.getSlot(12).set(new ItemStack(Items.STONE, 4));
                owner.inventoryMenu.getSlot(13).set(new ItemStack(Items.STONE, 5));
                owner.inventoryMenu.broadcastChanges();
                // A real, reference-counted source lease protects slot 12 from both a targeted
                // shortcut and a bulk delete originating on another matching item.
                var sourceMenu = (net.minecraft.world.inventory.AbstractContainerMenu)
                    call(ClassFor("net.minecraft.world.inventory.ChestMenu"), "threeRows", 314, owner.getInventory());
                com.salts_inventory_update.api.desktop.DesktopItemSources.register(sourceMenu.getType(), (p, menu) ->
                    menu.containerId == 314 ? new com.salts_inventory_update.api.desktop.DesktopItemSources.Source(
                        12, "siu-trashslot-fixture", p.getInventory().getItem(12)) : null);
                lease = com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks.acquire(owner, sourceMenu);
                return com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(owner, 12);
            }), () -> taskDone() && count(9) == 4 && count(12) == 4,
                () -> check("trashslot-lease", Boolean.TRUE.equals(task.join())), 8);
            add("trashslot-first-open", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null,
                () -> { check("trashslot-cold-open", active() && stored() == 0); closeWindows(); }, 10);
            add("trashslot-vanilla", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    check("trashslot-original", (boolean) call(call(HANDLER, "getTrashSlotComponent"), "isVisible"));
                    capture("trashslot-native");
                }, 10);
            add("trashslot-vanilla-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            add("trashslot-open", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> windowKind("INVENTORY") != null,
                () -> { check("trashslot-visible", active() && stored() == 0); captureEmpty(); }, 12);
            add("trashslot-pickup", () -> point(9, true), () -> carried() == 4, () -> {
                var context = (DesktopWindowContext<?, ?>) call(screen(), "apiContext", windowKind("INVENTORY"),
                    null, Integer.MIN_VALUE, Integer.MIN_VALUE);
                check("trashslot-attachment-cursor", context.inventoryAvailable()
                    && context.model() == mc.player.inventoryMenu && context.sessionId() == DesktopPackets.PLAYER_MENU_SESSION
                    && context.menuSlot(9) == mc.player.inventoryMenu.getSlot(9)
                    && context.carriedStack().is(Items.DIRT) && context.carriedStack().getCount() == 4);
            }, 7);
            add("trashslot-right-deposit", () -> trash(right()), () -> carried() == 3 && stored() == 1,
                () -> capture("trashslot-stored"), 7);
            verify("trashslot-deposit-one", 3, 1, 0);
            add("trashslot-return-three", () -> point(9, true), () -> carried() == 0 && count(9) == 3, () -> {}, 6);
            add("trashslot-right-undo", () -> trash(right()), () -> carried() == 1 && stored() == 0, () -> {}, 7);
            verify("trashslot-undo-one", 1, 0, 3);
            add("trashslot-merge", () -> point(9, true), () -> carried() == 0 && count(9) == 4, () -> {}, 6);
            add("trashslot-repick", () -> point(9, true), () -> carried() == 4, () -> {}, 6);
            add("trashslot-left-deposit", () -> trash(left()), () -> carried() == 0 && stored() == 4, () -> {}, 7);
            verify("trashslot-deposit-all", 0, 4, 0);
            add("trashslot-left-undo", () -> trash(left()), () -> carried() == 4 && stored() == 0, () -> {}, 7);
            verify("trashslot-undo-all", 4, 0, 0);
            add("trashslot-put-back", () -> point(9, true), () -> carried() == 0 && count(9) == 4, () -> {}, 6);
            add("trashslot-drag", () -> {
                oldX = x(); oldY = y();
                hudPointerAt(oldX, oldY);
                mouse("mouseClicked", oldX, oldY, left(), 0, 0);
                mouse("mouseDragged", oldX - 44, oldY, left(), -44, 0);
                mouse("mouseReleased", oldX - 44, oldY, left(), 0, 0);
            }, () -> true, () -> {
                check("trashslot-position", active() && x() < oldX - 20 && Math.abs(y() - oldY) < 8
                    && field(panel(), "drag") == null && carried() == 0 && stored() == 0);
                Object owner = windowKind("INVENTORY");
                savedX = x() - number(owner, "x");
                savedY = y() - number(owner, "y");
            }, 7);
            add("trashslot-delete", () -> { point(10, false); key(261, 0); },
                () -> count(10) == 0 && stored() == 2, () -> {}, 8);
            verify("trashslot-key", 0, 2, 4);
            add("trashslot-direct-protected-request", () -> {
                Object context = call(screen(), "apiContext", windowKind("INVENTORY"), null, Integer.MIN_VALUE, Integer.MIN_VALUE);
                Object command = call(ACTIONS, "command", number(ACTIONS, "DELETE"), 12);
                check("trashslot-locked-dispatched", (boolean) call(panel(), "send", context, command));
            }, () -> true, () -> {}, 12);
            verify("trashslot-server-source-rejected", 0, 2, 4);
            add("trashslot-shift-delete", () -> {
                point(11, false);
                setNativeViewShift(true);
                try {
                    check("trashslot-shift-held", (boolean) call(screen(), "isShiftHeld"));
                    key(261, 1);
                } finally { setNativeViewShift(false); }
            }, () -> count(11) == 0 && count(13) == 0,
                () -> check("trashslot-bulk-skip", count(12) == 4 && count(9) == 4), 8);
            verify("trashslot-key-all", 0, 5, 4);
            add("trashslot-toggle-off", () -> key(84, 0), () -> true, () -> {
                check("trashslot-disabled", !(boolean) field(panel(), "visible"));
                Object hint = field(panel(), "hint");
                check("trashslot-toggle-help", hint != null && "toggledOff".equals(call(hint, "id")));
                capture("trashslot-toggle-hint");
            }, 6);
            add("trashslot-toggle-on", () -> key(84, 0), () -> true,
                () -> check("trashslot-reenabled", active()), 7);
            add("trashslot-window-drag", () -> {
                Object owner = windowKind("INVENTORY");
                oldX = x(); oldY = y(); oldWindowX = number(owner, "x"); oldWindowY = number(owner, "y");
                if ((boolean) field(owner, "locked")) clickWindowControl(owner, "LOCK");
                moveQaWindow(owner, 125, 65);
            }, () -> true, () -> {
                Object owner = windowKind("INVENTORY");
                check("trashslot-move", active() && (x() != oldX || y() != oldY)
                    && x() - oldX == number(owner, "x") - oldWindowX && y() - oldY == number(owner, "y") - oldWindowY);
                capture("trashslot-moved");
            }, 8);
            mode("creative", true);
            add("trashslot-creative", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> windowKind("CREATIVE") != null,
                () -> check("trashslot-creative-hidden", !(boolean) field(panel("CREATIVE"), "visible")), 9);
            mode("survival", false);
            add("trashslot-return", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> windowKind("INVENTORY") != null, () -> {
                check("trashslot-restored", active() && stored() == 5 && count(12) == 4);
                Object owner = windowKind("INVENTORY");
                check("trashslot-saved-position", x() - number(owner, "x") == savedX && y() - number(owner, "y") == savedY);
            }, 9);
            add("trashslot-cleanup", () -> {
                closeWindows();
                server(() -> { lease.close(); return !com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(player(), 12); });
            }, InWorldGameplayHarness::taskDone, () -> check("trashslot-lease-released", Boolean.TRUE.equals(task.join())), 5);
        }
    }

    private static void pickPlayer(int slot) {
        double[] p = slotPoint(DesktopPackets.PLAYER_MENU_SESSION, slot, windowKind("INVENTORY"));
        clickAt(p[0], p[1]);
    }

    private static final class EssentialsProbe {
        private static final Class<?> KEYS = ClassFor("net.blay09.mods.inventoryessentials.client.ModKeyMappings");
        private static final Class<?> BINDING = ClassFor("net.blay09.mods.kuma.api.InputBinding");
        private com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks.Lease lease;
        private Object context, channel;

        private static void input(String name, boolean player, int slot) {
            var pos = player ? slotPoint(0, slot, windowKind(slot < 9 ? "CHARACTER" : "INVENTORY")) : slotPoint(slot);
            hudPointerAt(pos[0], pos[1]);
            if (name.equals("SortInventory")) {
                mouse("mouseClicked", pos[0], pos[1], 2, 0, 0);
                mouse("mouseReleased", pos[0], pos[1], 2, 0, 0);
                return;
            }
            // Rebind via Kuma, not SIU. This also covers the normally unbound restock controls.
            var mapping = field(KEYS, "key" + name);
            var before = call(mapping, "getBinding");
            var rebound = call(BINDING, "mouse", 5);
            // The old Kuma API exposes VanillaManagedKeyMapping as read-only. Its actual
            // binding belongs to NeoForge's KeyMapping, the same one edited in Controls.
            var vanilla = mapping.getClass().getName().equals("net.blay09.mods.kuma.VanillaManagedKeyMapping")
                ? field(mapping, "mapping") : null;
            var modifier = vanilla == null ? null : call(vanilla, "getKeyModifier");
            try {
                if (vanilla == null) call(mapping, "setBinding", rebound);
                else call(vanilla, "setKeyModifierAndCode", field(modifier.getClass(), "NONE"), call(rebound, "key"));
                mouse("mouseClicked", pos[0], pos[1], 5, 0, 0);
                mouse("mouseReleased", pos[0], pos[1], 5, 0, 0);
            } finally {
                if (vanilla == null) call(mapping, "setBinding", before);
                else call(vanilla, "setKeyModifierAndCode", modifier, call(before, "key"));
            }
        }

        private static boolean matches(AbstractContainerMenu menu, net.minecraft.world.entity.player.Player owner,
                                       int chest, int dirt, int stone) {
            int inChest = 0, inPlayer = 0, playerStone = 0;
            for (int i = 0; i < 27; i++) {
                var stack = menu.getSlot(i).getItem();
                if (stack.is(Items.DIRT)) inChest += stack.getCount();
            }
            for (int i = 0; i < 36; i++) {
                if (i == 12) continue;
                var stack = owner.getInventory().getItem(i);
                if (stack.is(Items.DIRT)) inPlayer += stack.getCount();
                if (stack.is(Items.STONE)) playerStone += stack.getCount();
            }
            var locked = owner.getInventory().getItem(12);
            return inChest == chest && inPlayer == dirt && playerStone == stone && locked.is(Items.DIRT)
                && locked.getCount() == 2 && owner.inventoryMenu.getCarried().isEmpty();
        }

        private static void verify(String name, Runnable action, int chest, int dirt, int stone) {
            add("essentials-" + name, action,
                () -> matches(activeSession.menu(), mc.player, chest, dirt, stone) && carried() == 0, () -> {}, 9);
            add("essentials-" + name + "-sync", () -> server(() ->
                matches(serverMenu(), player(), chest, dirt, stone)
                    && com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(player(), 12)),
                InWorldGameplayHarness::taskDone,
                () -> check("essentials-" + name + "-server", Boolean.TRUE.equals(task.join())), 3);
        }

        private static void seed(String name, int chest, int first, int second, int stone) {
            add("essentials-" + name + "-seed", () -> server(() -> {
                var menu = serverMenu();
                for (int i = 0; i < 27; i++) menu.getSlot(i).set(ItemStack.EMPTY);
                if (chest > 0) menu.getSlot(0).set(new ItemStack(Items.DIRT, chest));
                var inventory = player().getInventory();
                for (int i = 0; i < 36; i++) if (i != 12) inventory.setItem(i, ItemStack.EMPTY);
                if (first > 0) inventory.setItem(9, new ItemStack(Items.DIRT, first));
                if (second > 0) inventory.setItem(10, new ItemStack(Items.DIRT, second));
                if (stone > 0) inventory.setItem(11, new ItemStack(Items.STONE, stone));
                menu.broadcastFullState();
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && matches(activeSession.menu(), mc.player, chest, first + second, stone),
                () -> call(screen(), "setFocusedWindow", activeWindow), 9);
        }

        private static void drag() {
            double[] from = slotPoint(0, 9, windowKind("INVENTORY"));
            double[] to = slotPoint(0, 10, windowKind("INVENTORY"));
            double[] outside = slotPoint(0, 11, windowKind("INVENTORY"));
            setNativeViewShift(true);
            try {
                mouse("mouseClicked", from[0], from[1], left(), 0, 0);
                mouse("mouseDragged", to[0], to[1], left(), to[0]-from[0], to[1]-from[1]);
                var key = field(screen(), "lastInventoryDragSlot");
                mouse("mouseDragged", to[0]+1, to[1], left(), 1, 0);
                check("essentials-drag-dedup", key != null && key == field(screen(), "lastInventoryDragSlot"));
                mouse("mouseReleased", to[0]+1, to[1], left(), 0, 0);
                mouse("mouseDragged", outside[0], outside[1], left(), 17, 0);
                check("essentials-drag-cancelled", field(screen(), "lastInventoryDragSlot") == null);
            } finally { setNativeViewShift(false); }
        }

        private static int droppedStone() {
            int count = 0;
            for (var object : (List<?>) call(serverLevel(), "getEntitiesOfClass", net.minecraft.world.entity.item.ItemEntity.class,
                    player().getBoundingBox().inflate(16.0D))) {
                var entity = (net.minecraft.world.entity.item.ItemEntity) object;
                if (!entity.getItem().is(Items.STONE)) continue;
                count += entity.getItem().getCount();
                entity.discard();
            }
            return count;
        }

        private static void outside(boolean focused) {
            String name = focused ? "essentials-storage-drop" : "essentials-player-drop";
            add(name + "-seed", () -> server(() -> {
                var inventory = player().getInventory();
                inventory.setItem(10, new ItemStack(Items.STONE, 3));
                inventory.setItem(11, new ItemStack(Items.STONE, 2));
                var chest = serverMenu();
                chest.getSlot(1).set(new ItemStack(Items.STONE, 1));
                chest.broadcastFullState();
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(10).getCount() == 3
                && activeSession.menu().getSlot(1).getItem().is(Items.STONE), () -> {}, 6);
            add(name + "-pickup", () -> pickPlayer(10), () -> carried() == 3, () -> {}, 4);
            add(name, () -> {
                call(screen(), "setFocusedWindow", focused ? activeWindow : windowKind("INVENTORY"));
                check(name + "-outside", call(screen(), "windowAt", 6.0D, 65.0D) == null);
                setNativeViewShift(true);
                try { clickAt(6, 65); }
                finally { setNativeViewShift(false); }
            }, () -> carried() == 0 && mc.player.getInventory().getItem(11).isEmpty()
                && activeSession.menu().getSlot(1).getItem().isEmpty() == focused, () -> {}, 5);
            add(name + "-sync", () -> server(() -> droppedStone() == (focused ? 6 : 5)
                    && matches(serverMenu(), player(), 0, 5, 0)
                    && serverMenu().getSlot(1).getItem().isEmpty() == focused),
                InWorldGameplayHarness::taskDone, () -> check(name + "-server", Boolean.TRUE.equals(task.join())), 3);
        }

        private static void dragBundle(int target, int button) {
            var start = slotPoint(0, 13, windowKind("INVENTORY"));
            var end = slotPoint(0, target, windowKind("INVENTORY"));
            mouse("mouseClicked", start[0], start[1], button, 0, 0);
            mouse("mouseDragged", end[0], end[1], button, end[0] - start[0], end[1] - start[1]);
            mouse("mouseReleased", end[0], end[1], button, 0, 0);
        }

        private static void bundles() {
            add("essentials-bundle-seed", () -> server(() -> {
                player().getInventory().setItem(9, new ItemStack(Items.BUNDLE));
                player().getInventory().setItem(10, new ItemStack(Items.STONE, 5));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(9).is(Items.BUNDLE), () -> {}, 6);
            add("essentials-bundle-pickup", () -> pickPlayer(9), () -> carried() == 1, () -> {}, 5);
            add("essentials-bundle-insert", () -> dragBundle(10, left()),
                () -> carried() == 1 && mc.player.getInventory().getItem(10).isEmpty(), () -> {}, 5);
            add("essentials-bundle-extract", () -> dragBundle(11, right()),
                () -> carried() == 1 && mc.player.getInventory().getItem(11).getCount() == 5, () -> {}, 5);
            add("essentials-bundle-return", () -> pickPlayer(9), () -> carried() == 0, () -> {}, 5);
            add("essentials-bundle-sync", () -> server(() -> player().getInventory().getItem(9).is(Items.BUNDLE)
                    && player().getInventory().getItem(10).isEmpty() && player().getInventory().getItem(13).isEmpty()
                    && player().getInventory().getItem(11).is(Items.STONE) && player().getInventory().getItem(11).getCount() == 5
                    && player().inventoryMenu.getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                () -> check("essentials-bundle-server", Boolean.TRUE.equals(task.join())), 3);
        }

        private static boolean armorState(AbstractContainerMenu menu, boolean equipped) {
            var pieces = List.of(Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS);
            for (int i = 0; i < pieces.size(); i++) {
                var worn = menu.getSlot(i + 5).getItem();
                if (equipped ? !worn.is(pieces.get(i)) : !worn.isEmpty()) return false;
                var piece = pieces.get(i);
                if (menu.slots.stream().filter(slot -> slot.getItem().is(piece)).count() != 1) return false;
            }
            return menu.getSlot(9).getItem().is(Items.DIAMOND_HELMET)
                && menu.getSlot(14).getItem().is(Items.DIAMOND_BOOTS) && menu.getCarried().isEmpty();
        }

        private static void armor() {
            add("essentials-armor-seed", () -> server(() -> {
                var owner = player();
                owner.inventoryMenu.getSlot(5).set(new ItemStack(Items.DIAMOND_HELMET));
                owner.getInventory().setItem(9, new ItemStack(Items.IRON_HELMET));
                owner.getInventory().setItem(10, new ItemStack(Items.IRON_CHESTPLATE));
                owner.getInventory().setItem(11, new ItemStack(Items.IRON_LEGGINGS));
                owner.getInventory().setItem(13, new ItemStack(Items.IRON_BOOTS));
                owner.getInventory().setItem(14, new ItemStack(Items.DIAMOND_BOOTS));
                owner.inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(9).is(Items.IRON_HELMET)
                && mc.player.inventoryMenu.getSlot(5).getItem().is(Items.DIAMOND_HELMET), () -> {}, 6);
            add("essentials-equip", () -> input("BulkTransferAll", true, 9),
                () -> carried() == 0 && armorState(mc.player.inventoryMenu, true), () -> {}, 7);
            add("essentials-equip-sync", () -> server(() -> armorState(player().inventoryMenu, true)),
                InWorldGameplayHarness::taskDone, () -> check("essentials-equip-server", Boolean.TRUE.equals(task.join())), 4);
            add("essentials-character", () -> {
                closeWindows();
                InventoryDesktopScreen.openOrToggleCharacter(mc);
            }, () -> windowKind("CHARACTER") != null && windowKind("INVENTORY") == null,
                () -> capture("essentials-equipped"), 9);
            add("essentials-remove", () -> input("BulkTransferSingle", true, 5),
                () -> carried() == 0 && armorState(mc.player.inventoryMenu, false), () -> capture("essentials-removed"), 7);
            add("essentials-remove-sync", () -> server(() -> armorState(player().inventoryMenu, false)),
                InWorldGameplayHarness::taskDone, () -> check("essentials-remove-server", Boolean.TRUE.equals(task.join())), 4);
        }

        private boolean rejected() {
            java.util.function.Function<Object, byte[]> payload = target -> new byte[]{1, 2, 0, 0};
            return !(boolean) call(context, "sendTransferPayload", 0, channel, payload);
        }

        void schedule() {
            addContainer("essentials-chest", "minecraft:chest", 0);
            var close = STEPS.removeLast();
            add("essentials-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {
                context = call(screen(), "apiContext", activeWindow, null, 0, 0);
                var resource = ClassFor(VersionInfo.MINECRAFT_VERSION.equals("1.21.1")
                    ? "net.minecraft.resources.ResourceLocation" : "net.minecraft.resources.Identifier");
                channel = call(resource, "fromNamespaceAndPath", "salts_inventory_compat", "inventoryessentials/menu");
            }, 5);
            add("essentials-lock", () -> server(() -> {
                var owner = player();
                owner.getInventory().setItem(12, new ItemStack(Items.DIRT, 2));
                var lockedMenu = (AbstractContainerMenu) call(ClassFor("net.minecraft.world.inventory.ChestMenu"),
                    "threeRows", 314, owner.getInventory());
                com.salts_inventory_update.api.desktop.DesktopItemSources.register(lockedMenu.getType(), (p, menu) ->
                    menu.containerId == 314 ? new com.salts_inventory_update.api.desktop.DesktopItemSources.Source(
                        12, "siu-essentials-fixture", p.getInventory().getItem(12)) : null);
                lease = com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks.acquire(owner, lockedMenu);
                owner.inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(12).getCount() == 2, () -> {}, 6);
            seed("initial", 32, 4, 3, 5);
            verify("single", () -> input("SingleTransfer", true, 9), 33, 6, 5);
            verify("reverse", () -> input("SingleTransfer", false, 0), 32, 7, 5);
            verify("type", () -> input("BulkTransfer", true, 9), 39, 0, 5);
            verify("each", () -> input("BulkTransferSingle", false, 0), 38, 1, 5);
            verify("all", () -> input("BulkTransferAll", false, 0), 0, 39, 5);
            add("essentials-empty-frame", () -> {}, () -> carried() == 0, () -> capture("essentials-empty"), 3);
            seed("mixed", 62, 5, 3, 4);
            verify("restock", () -> input("RestockContainer", false, 0), 64, 6, 4);
            verify("dump", () -> input("DumpToContainer", false, 0), 70, 0, 4);
            add("essentials-refill-target", () -> server(() -> {
                player().getInventory().setItem(9, new ItemStack(Items.DIRT, 1));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(9).getCount() == 1, () -> capture("essentials-mixed"), 6);
            verify("refill", () -> input("RestockInventory", false, 0), 7, 64, 4);
            add("essentials-sort-seed", () -> server(() -> {
                var menu = serverMenu();
                menu.getSlot(0).set(new ItemStack(Items.DIRT, 3));
                menu.getSlot(1).set(new ItemStack(Items.DIRT, 4));
                menu.broadcastFullState();
                return null;
            }), () -> taskDone() && activeSession.menu().getSlot(1).getItem().getCount() == 4, () -> {}, 6);
            add("essentials-sort", () -> input("SortInventory", false, 0),
                () -> activeSession.menu().getSlot(0).getItem().getCount() == 7, () -> {}, 7);
            add("essentials-sorted", () -> server(() -> serverMenu().getSlot(0).getItem().getCount() == 7
                && serverMenu().getSlot(1).getItem().isEmpty() && matches(serverMenu(), player(), 7, 64, 4)),
                InWorldGameplayHarness::taskDone, () -> check("essentials-sort-server", Boolean.TRUE.equals(task.join())), 4);
            seed("drag", 0, 5, 3, 4);
            verify("drag", EssentialsProbe::drag, 8, 0, 4);
            seed("blocked", 0, 5, 0, 0);
            add("essentials-fill", () -> server(() -> {
                for (int i = 0; i < 27; i++) serverMenu().getSlot(i).set(new ItemStack(Items.COBBLESTONE, 64));
                serverMenu().broadcastFullState();
                return null;
            }), () -> taskDone() && activeSession.menu().getSlot(26).getItem().getCount() == 64, () -> {}, 6);
            verify("full", () -> input("SingleTransfer", true, 9), 0, 5, 0);
            add("essentials-carried", () -> pickPlayer(9), () -> carried() == 5, () -> {
                check("essentials-rejected", rejected());
                pickPlayer(9);
            }, 7);
            add("essentials-cursor", () -> {}, () -> carried() == 0, () -> capture("essentials-full"), 5);
            outside(false);
            outside(true);
            add("essentials-cursor-sync", () -> server(() -> {
                lease.close();
                return matches(serverMenu(), player(), 0, 5, 0) && serverMenu().getSlot(0).getItem().getCount() == 64;
            }), InWorldGameplayHarness::taskDone, () -> check("essentials-cursor-server", Boolean.TRUE.equals(task.join())), 3);
            STEPS.addLast(close);
            add("essentials-reopen", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> check("essentials-stale-window", rejected()), 6);
            add("essentials-player-transfer", () -> input("SingleTransfer", true, 9),
                () -> mc.player.getInventory().getItem(9).getCount() == 4, () -> capture("essentials-player"), 8);
            add("essentials-player-sync", () -> server(() -> player().getInventory().getItem(0).is(Items.DIRT)
                && player().getInventory().getItem(0).getCount() == 1 && player().getInventory().getItem(9).getCount() == 4
                && player().inventoryMenu.getCarried().isEmpty()), InWorldGameplayHarness::taskDone,
                () -> check("essentials-player-server", Boolean.TRUE.equals(task.join()) && carried() == 0), 4);
            if (VersionInfo.MINECRAFT_VERSION.startsWith("26.")) bundles();
            armor();
            add("essentials-close", InWorldGameplayHarness::closeWindows,
                () -> nativeScreen() == null && sessions().isEmpty() && carried() == 0, () -> {}, 4);
        }
    }

    private static void verifyCellChange(Path path, String baseline, String check, int x0, int y0, int screenWidth) {
        try {
            var before = javax.imageio.ImageIO.read(path.resolveSibling(baseline + ".png").toFile());
            var after = javax.imageio.ImageIO.read(path.toFile());
            double scale = before.getWidth() / (double) screenWidth;
            int changed = 0;
            for (int y = (int) (y0 * scale); y < (y0 + 16) * scale; y++)
                for (int x = (int) (x0 * scale); x < (x0 + 16) * scale; x++)
                    if (before.getRGB(x, y) != after.getRGB(x, y)) changed++;
            record(check, changed > 3 ? "PASS" : "FAIL", changed + " changed cell pixels");
        } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
    }

    private static void clickProjected(DesktopWindowBounds nativeBounds, int slot) {
        var point = projectedPoint(nativeBounds, slot);
        clickAt(point[0], point[1]);
    }

    private static double[] projectedPoint(DesktopWindowBounds nativeBounds, int slot) {
        var definition = field(activeWindow, "apiDefinition");
        var plan = (DesktopNativeLayout) call(definition, "layout");
        var hit = plan.placements(nativeBounds).stream().filter(DesktopNativeLayout.Placement::interactive)
            .findFirst().orElseThrow(() -> new IllegalStateException("Missing interactive native region " + nativeBounds));
        var ctx = (DesktopWindowContext<?, ?>) call(screen(), "apiContext", activeWindow, null, 0, 0);
        int left = hit.exterior() ? ctx.windowX() : ctx.contentX() - (int) field(definition, "scrollX");
        int top = hit.exterior() ? ctx.windowY() : ctx.contentY() - (int) field(definition, "scrollY");
        double x = left + hit.bounds().x() + nativeBounds.width() / 2.0;
        double y = top + hit.bounds().y() + nativeBounds.height() / 2.0;
        if (slot >= 0) {
            var target = call(screen(), "slotAt", x, y);
            if (target == null || (int) call(target, "sessionId") != currentSession().sessionId()
                    || (int) call(target, "slotId") != slot)
                throw new IllegalStateException("Native slot " + slot + " not hittable at " + x + "," + y);
        }
        return new double[]{x, y};
    }

    private static double[] nativeCraftingButton(String label, net.minecraft.world.item.Item result, boolean ready,
            com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer.Action[] transfer) {
        var point = new double[2];
        add(label + "-open", () -> {
            if (windowKind("JEI") == null) InventoryDesktopScreen.openOrToggleJei(mc);
            var access = com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            access.setFilterText("");
            var item = new ItemStack(result);
            call(screen(), "enterJeiRecipeView", windowKind("JEI"), access.entryForItemStack(item),
                com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode.RECIPES);
        }, () -> windowKind("JEI") != null && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 8);
        add(label + "-hover", () -> {
            var window = windowKind("JEI");
            var category = call(screen(), "selectedRecipeBrowserCategory", window);
            var access = com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            for (var placement : (List<?>) call(screen(), "visibleJeiRecipePlacements", window, category)) {
                var recipe = (com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe) call(placement, "recipe");
                var plan = access.recipeTransferPlan(recipe, currentSession().menu());
                if (plan == null || plan.nativeAction() == null || plan.nativeAction().enabled() != ready) continue;
                var rect = call(screen(), "jeiRecipeTransferButtonRect", placement, plan);
                double x = number(rect, "x") + number(rect, "width") / 2.0;
                double y = number(rect, "y") + number(rect, "height") / 2.0;
                var hit = call(screen(), "jeiRecipeTransferButtonAt", window, x, y);
                if (hit == null || (boolean) call(call(hit, "availability"), "craftable") != ready) continue;
                check(label + "-target", call(call(hit, "target"), "menu") == currentSession().menu()
                    && call(screen(), "windowAt", x, y) == window && !plan.nativeAction().tooltip().get().isEmpty());
                point[0] = x;
                point[1] = y;
                transfer[0] = plan.nativeAction();
                hudPointerAt(x, y);
                return;
            }
            throw new IllegalStateException("Missing native recipe action for " + label);
        }, () -> true, () -> capture(label), 6);
        return point;
    }

    private static void occultCrafting(OccultNetwork fixture, com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer.Action[] transfer) {
        add("occnet-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null, () -> {}, 5);
        var point = nativeCraftingButton("occnet-jei", Items.EMERALD_BLOCK, true, transfer);
        add("occnet-fill", () -> clickAt(point[0], point[1]),
            () -> !DesktopContainerClient.hasPendingSlotMutations() && OccultNetwork.emeraldGrid(currentSession().menu()),
            () -> capture("occnet-filled"), 10);
        add("occnet-authority", () -> server(() -> OccultNetwork.emeraldGrid(serverMenu())
            && fixture.conserved(player(), serverLevel(player()), origin, serverMenu(), false)),
            InWorldGameplayHarness::taskDone, () -> check("occnet-jei-server", Boolean.TRUE.equals(task.join())), 8);
        add("occnet-jei-close", () -> InventoryDesktopScreen.openOrToggleJei(mc), () -> windowKind("JEI") == null, () -> {}, 5);
        add("occnet-craft", () -> clickSlot(0, left()), () -> carried() == 1, () -> check("occnet-crafted",
            ((ItemStack) field(screen(), "sharedCarried")).is(Items.EMERALD_BLOCK)), 8);
        add("occnet-store", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
        add("occnet-count", () -> server(() -> fixture.conserved(player(), serverLevel(player()), origin, serverMenu(), true)),
            InWorldGameplayHarness::taskDone, () -> check("occnet-conserved", Boolean.TRUE.equals(task.join())), 8);
    }

    private static Object occultTerminal() {
        return field(field(activeWindow, "apiState"), "screen");
    }

    private static boolean occultInventoryMode() {
        var gui = occultTerminal();
        return VersionInfo.MINECRAFT_VERSION.equals("1.21.1") ? field(gui, "guiMode").toString().equals("INVENTORY")
            : (boolean) call(field(gui, "state"), "isInventoryMode");
    }

    private static void occultControl(String name) {
        var gui = occultTerminal();
        var control = (net.minecraft.client.gui.components.AbstractWidget) field(gui, name);
        // Native mode tabs extend a few pixels under the dark frame. Hit
        // their exposed icon, without waiting for a new hover frame.
        clickProjected(new DesktopWindowBounds(control.getX() - number(gui, "leftPos") + control.getWidth() / 2,
            control.getY() - number(gui, "topPos") + control.getHeight() / 2, 1, 1), -1);
    }

    private static void occultSearch() {
        var classic = VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
        add("occnet-type", () -> {
            occultControl("searchBar");
            var box = (net.minecraft.client.gui.components.EditBox) field(occultTerminal(), "searchBar");
            check("occnet-focus", box.isFocused()
                && ((DesktopNativeTextInput) occultTerminal()).desktopNativeTextInputFocused());
            try { CreativeInput.key(screen(), 69, classic); } // E must not dismiss the desktop.
            catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
            CreativeInput.type(screen(), "emer", classic);
            check("occnet-text", box.getValue().equals("emer"));
        }, () -> sessions().size() == 1 && occultInventoryMode(), () -> {}, 6);
        add("occnet-search", () -> {
            var point = occultFirstCell();
            hudPointerAt(point[0], point[1]);
        }, () -> ((ItemStack) field(occultTerminal(), "stackUnderMouse")).is(Items.EMERALD), () -> {
            check("occnet-filter", OccultNetwork.CONTROLLER.populated(currentSession().menu()) && carried() == 0);
            capture("occnet-filtered");
        }, 6);
        add("occnet-clear", () -> occultControl("clearTextButton"),
            // Classic forceFocus and modern requestSearchFocus both put the
            // caret back into the cleared bar on the following frame.
            () -> ((net.minecraft.client.gui.components.EditBox) field(occultTerminal(), "searchBar")).getValue().isEmpty()
                && ((DesktopNativeTextInput) occultTerminal()).desktopNativeTextInputFocused(),
            () -> check("occnet-refocus", carried() == 0 && OccultNetwork.CONTROLLER.populated(currentSession().menu())), 6);
        add("occnet-machines", () -> occultControl("autocraftingModeButton"), () -> !occultInventoryMode(),
            () -> {
                check("occnet-blur", !((DesktopNativeTextInput) occultTerminal()).desktopNativeTextInputFocused());
                capture("occnet-machines");
            }, 6);
        add("occnet-list", () -> occultControl("inventoryModeButton"), InWorldGameplayHarness::occultInventoryMode,
            () -> check("occnet-restored", sessions().size() == 1 && carried() == 0), 6);
    }

    private static double[] occultFirstCell() {
        var layout = (DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout");
        var area = layout.regions().stream().filter(region -> region.id().equals("terminal")).findFirst().orElseThrow().source();
        return projectedPoint(new DesktopWindowBounds(area.x() + 14, area.y() + 30, 1, 1), -1);
    }

    private static void occultBalance(OccultNetwork fixture, int held) {
        String label = fixture.label + (held > 0 ? "-extracted" : "-restored");
        add(label + "-server", () -> server(() -> {
            var cursor = player().inventoryMenu.getCarried();
            return cursor.getCount() == held && (held == 0 || cursor.is(Items.DIAMOND))
                && fixture.owner(serverLevel(player()), origin, serverMenu(), 7 - held)
                && com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())
                    == (fixture == OccultNetwork.REMOTE);
        }), InWorldGameplayHarness::taskDone, () -> check(label, Boolean.TRUE.equals(task.join())), 8);
    }

    private static boolean boatOpen(int diamonds, int emeralds) {
        if (sessions().size() != 1) return false;
        activeSession = sessions().get(0);
        activeWindow = windowSession(activeSession.sessionId());
        return activeWindow != null && currentSession().menu().getType() == registryValue("MENU", "minecraft:generic_9x3")
            && FireproofBoat.contents(currentSession().menu(), diamonds, emeralds);
    }

    private static void boats() {
        var id = new java.util.concurrent.atomic.AtomicInteger(-1);
        String version = VersionInfo.MINECRAFT_VERSION;
        add("boats-spawn", () -> server(() -> {
            id.set(FireproofBoat.spawn(player(), serverLevel(player()), origin, version));
            return null;
        }), () -> taskDone() && mc.level.getEntity(id.get()) != null
            && mc.player.getInventory().getItem(9).is(Items.EMERALD), () -> {}, 10);
        add("boats-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 7);
        add("boats-sneak", () -> FireproofBoat.interact(mc, id.get(), version), () -> boatOpen(11, 0), () -> {
            mc.options.keyShift.setDown(false);
            check("boats-route", mc.player.getVehicle() == null && carried() == 0);
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, 10);
        add("boats-player", () -> {}, () -> windowKind("INVENTORY") != null, () -> capture("boats-sneak"), 6);
        add("boats-take", () -> accessoryPlayerClick(9, left()), () -> carried() == 7,
            () -> check("boats-carried", ((ItemStack) field(screen(), "sharedCarried")).is(Items.EMERALD)), 6);
        add("boats-place", () -> clickSlot(26, left()), () -> carried() == 0 && boatOpen(11, 7)
            && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 6);
        add("boats-store", () -> server(() -> FireproofBoat.conserved(player(), serverMenu(),
            serverLevel(player()).getEntity(id.get()), false)), InWorldGameplayHarness::taskDone,
            () -> check("boats-authority", Boolean.TRUE.equals(task.join())), 6);
        add("boats-close", InWorldGameplayHarness::closeWindows,
            () -> sessions().isEmpty() && nativeScreen() == null && !mc.player.isCrouching(), () -> {}, 8);
        add("boats-mount", () -> FireproofBoat.interact(mc, id.get(), version),
            () -> mc.player.getVehicle() != null && mc.player.getVehicle().getId() == id.get(), () -> {}, 10);
        add("boats-riding", () -> check("boats-ridden", InventoryDesktopScreen.openOrToggleRiddenInventory(mc)),
            () -> boatOpen(11, 7), () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
                capture("boats-riding");
            }, 9);
        add("boats-transfer", () -> {
            var point = slotPoint(0);
            HostedInput.shiftClick(screen(), VersionInfo.MINECRAFT_VERSION, point[0], point[1]);
        }, () -> carried() == 0 && boatOpen(0, 7) && !DesktopContainerClient.hasPendingSlotMutations(),
            () -> check("boats-quick", mc.player.getVehicle() != null && mc.player.getVehicle().getId() == id.get()), 8);
        add("boats-toggle", () -> check("boats-toggle-rider", InventoryDesktopScreen.openOrToggleRiddenInventory(mc)),
            () -> sessions().isEmpty() && mc.player.getVehicle() != null, () -> {}, 7);
        add("boats-return", () -> check("boats-reopened", InventoryDesktopScreen.openOrToggleRiddenInventory(mc)),
            () -> boatOpen(0, 7), () -> capture("boats-return"), 10);
        add("boats-server", () -> server(() -> FireproofBoat.conserved(player(), serverMenu(),
            serverLevel(player()).getEntity(id.get()), true)), InWorldGameplayHarness::taskDone,
            () -> check("boats-balance", Boolean.TRUE.equals(task.join())), 6);
        add("boats-discard", () -> server(() -> {
            serverLevel(player()).getEntity(id.get()).discard();
            return null;
        }), () -> taskDone() && sessions().isEmpty() && mc.player.getVehicle() == null && mc.level.getEntity(id.get()) == null,
            () -> check("boats-removed", carried() == 0 && mc.player.containerMenu == mc.player.inventoryMenu), 9);
        add("boats-finish", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 6);
    }

    private static void occultGuide(OccultGuide book) {
        String label = book.label;
        var item = (java.util.function.Supplier<net.minecraft.world.item.Item>)
            () -> (net.minecraft.world.item.Item) registryValue("ITEM", book.item);
        add(label + "-seed", () -> server(() -> {
            book.seed(player(), serverLevel(player()), origin, item.get());
            return null;
        }), () -> taskDone() && book.ready(mc, origin, item.get()), () -> {}, 9);
        if (book == OccultGuide.MACHINE) add(label + "-crouch", () -> mc.options.keyShift.setDown(true),
            () -> mc.player.isCrouching(), () -> {}, 5);
        add(label + "-use", () -> book.open(mc, origin), () -> book.displayed(mc, nativeScreen()), () -> {
            mc.options.keyShift.setDown(false);
            // currentWorkspace() is retained for the player's lifetime. A
            // native book must leave it empty, hidden and without a session.
            check(label + "-native", sessions().isEmpty() && !DesktopContainerClient.isDesktopVisible(mc)
                && DesktopClientApi.currentWorkspace().map(w -> w.windows().isEmpty()).orElse(true));
            capture(label);
        }, 10);
        if (book == OccultGuide.DICTIONARY) {
            add("occult-intro-click", () -> {
                var map = nativeScreen();
                mouseOn(map, "mouseClicked", OccultGuide.INTRO_X, OccultGuide.INTRO_Y, left(), 0, 0);
                mouseOn(map, "mouseReleased", OccultGuide.INTRO_X, OccultGuide.INTRO_Y, left(), 0, 0);
            }, () -> OccultGuide.displayed(mc, nativeScreen(), OccultGuide.INTRO_SCREEN), () -> {
                check("occult-intro-native", sessions().isEmpty() && !DesktopContainerClient.isDesktopVisible(mc));
                capture("occult-intro");
            }, 8);
            add("occult-intro-back", () -> ((net.minecraft.client.gui.screens.Screen) nativeScreen()).onClose(),
                () -> book.displayed(mc, nativeScreen()), () -> check("occult-intro-return", sessions().isEmpty()
                    && mc.player.getMainHandItem().is(item.get())), 8);
        }
        add(label + "-escape", () -> {
            try {
                CreativeInput.key((net.minecraft.client.gui.screens.Screen) nativeScreen(), 256,
                    VersionInfo.MINECRAFT_VERSION.equals("1.21.1"));
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        }, () -> nativeScreen() == null && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 8);
        add(label + "-desktop", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
            () -> windowKind("INVENTORY") != null, () -> check(label + "-return", carried() == 0
                && sessions().isEmpty() && mc.player.getMainHandItem().is(item.get())), 8);
        add(label + "-finish", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 6);
    }

    private static void occultSpirit(SpiritFixture fixture) {
        var entity = new java.util.concurrent.atomic.AtomicInteger(-1);
        var label = fixture.label;
        add(label + "-spawn", () -> server(() -> {
            entity.set(fixture.spawn(player(), serverLevel(player()), origin));
            return null;
        }), () -> taskDone() && mc.level.getEntity(entity.get()) != null
            && mc.player.getInventory().getItem(9).is(Items.DIAMOND), () -> {}, 10);
        add(label + "-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 6);
        add(label + "-interact", () -> SpiritFixture.interact(mc, entity.get(), VersionInfo.MINECRAFT_VERSION),
            () -> sessions().size() == 1, () -> {
            mc.options.keyShift.setDown(false);
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            var menu = currentSession().menu();
            check(label + "-route", activeWindow != null && menu.getType() == registryValue("MENU", fixture.menuId)
                && menu.slots.size() == fixture.slots(VersionInfo.MINECRAFT_VERSION));
        }, 12);
        add(label + "-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null, () -> {}, 6);
        add(label + "-take", () -> accessoryPlayerClick(9, left()), () -> carried() == 3, () -> {}, 7);
        add(label + "-store", () -> clickSlot(36, left()),
            () -> carried() == 0 && fixture.stocked(currentSession().menu()), () -> {
                check(label + "-stock", mc.player.getInventory().getItem(9).isEmpty());
                capture(label);
            }, 7);
        if (fixture == SpiritFixture.TRANSPORTER) spiritFilters(entity);
        add(label + "-server", () -> server(() -> fixture.stocked(serverMenu())
            && player().getInventory().getItem(9).isEmpty() && player().inventoryMenu.getCarried().isEmpty()),
            InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 6);
        add(label + "-remove", () -> server(() -> {
            serverLevel(player()).getEntity(entity.get()).discard();
            return null;
        }), () -> taskDone() && sessions().isEmpty() && mc.level.getEntity(entity.get()) == null,
            () -> check(label + "-closed", carried() == 0), 9);
        add(label + "-finish", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 8);
    }

    private static void spiritFilters(java.util.concurrent.atomic.AtomicInteger entity) {
        boolean classic = VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
        add("spirits-emerald", () -> accessoryPlayerClick(10, left()), () -> carried() == 7, () -> {}, 6);
        add("spirits-filter", () -> clickSlot(37, left()),
            () -> !DesktopContainerClient.hasPendingSlotMutations(), () -> {
                var menu = currentSession().menu();
                var slot = menu.getSlot(37);
                check("spirits-filter-rule", com.salts_inventory_update.api.desktop.DesktopMenuBindings.isVirtualSlot(menu, slot)
                    == classic && carried() == 7 && (classic ? slot.getItem().is(Items.EMERALD) : !slot.hasItem()));
            }, 6);
        add("spirits-return", () -> accessoryPlayerClick(10, left()), () -> carried() == 0, () -> {}, 6);
        if (classic) {
            var initial = new boolean[1];
            add("spirits-mode", () -> {
                initial[0] = (boolean) call(mc.level.getEntity(entity.get()), "isFilterBlacklist");
                clickProjected(new DesktopWindowBounds(159, 91, 1, 1), -1);
            }, () -> initial[0] != (boolean) call(mc.level.getEntity(entity.get()), "isFilterBlacklist"), () -> {}, 7);
            add("spirits-tag", () -> {
                clickProjected(new DesktopWindowBounds(19, 126, 1, 1), -1);
                var gui = field(field(activeWindow, "apiState"), "screen");
                var text = (net.minecraft.client.gui.components.EditBox) field(gui, "tagFilterTextField");
                check("spirits-tag-focus", text.isFocused() && ((DesktopNativeTextInput) gui).desktopNativeTextInputFocused());
                CreativeInput.type(screen(), "c:oresx", true);
                call(screen(), "keyPressed", 259, 0, 0);
                check("spirits-tag-edited", text.getValue().equals("c:ores"));
            }, () -> "c:ores".equals(call(mc.level.getEntity(entity.get()), "getTagFilter")),
                () -> capture("spirits-filtered"), 8);
            add("spirits-settings", () -> server(() -> {
                var owner = serverLevel(player()).getEntity(entity.get());
                return (boolean) call(owner, "isFilterBlacklist") != initial[0]
                    && "c:ores".equals(call(owner, "getTagFilter"))
                    && serverMenu().getSlot(37).getItem().is(Items.EMERALD)
                    && player().getInventory().getItem(10).getCount() == 7;
            }), InWorldGameplayHarness::taskDone, () -> check("spirits-filter-server", Boolean.TRUE.equals(task.join())), 6);
            add("spirits-clear", () -> clickSlot(37, left()),
                () -> !currentSession().menu().getSlot(37).hasItem() && !DesktopContainerClient.hasPendingSlotMutations(),
                () -> check("spirits-filter-return", carried() == 0 && mc.player.getInventory().getItem(10).getCount() == 7), 7);
        } else {
            add("spirits-list-seed", () -> server(() -> {
                var filter = (net.minecraft.world.item.Item) registryValue("ITEM", "occultism:list_filter");
                player().getInventory().setItem(11, new ItemStack(filter));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(11).getItem() == registryValue("ITEM", "occultism:list_filter"),
                () -> {}, 7);
            add("spirits-list-pickup", () -> accessoryPlayerClick(11, left()), () -> carried() == 1, () -> {}, 6);
            add("spirits-list-commit", () -> clickSlot(37, left()),
                () -> carried() == 0 && currentSession().menu().getSlot(37).getItem().getItem() == registryValue("ITEM", "occultism:list_filter"),
                () -> capture("spirits-filtered"), 7);
            add("spirits-settings", () -> server(() -> player().getInventory().getItem(11).isEmpty()
                && serverMenu().getSlot(37).getItem().getItem() == registryValue("ITEM", "occultism:list_filter")
                && player().getInventory().getItem(10).getCount() == 7),
                InWorldGameplayHarness::taskDone, () -> check("spirits-filter-server", Boolean.TRUE.equals(task.join())), 6);
            add("spirits-list-take", () -> clickSlot(37, left()), () -> carried() == 1, () -> {}, 6);
            add("spirits-list-return", () -> accessoryPlayerClick(11, left()),
                () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(),
                () -> check("spirits-filter-return", mc.player.getInventory().getItem(11).getItem()
                    == registryValue("ITEM", "occultism:list_filter") && !currentSession().menu().getSlot(37).hasItem()), 7);
        }
    }

    private static void occultStorage(OccultNetwork fixture) {
        String label = fixture.label;
        java.util.function.Function<String, net.minecraft.world.level.block.Block> block =
            id -> (net.minecraft.world.level.block.Block) registryValue("BLOCK", id);
        java.util.function.Function<String, net.minecraft.world.item.Item> item =
            id -> (net.minecraft.world.item.Item) registryValue("ITEM", id);
        add(label + "-seed", () -> server(() -> {
            fixture.seed(player(), serverLevel(player()), origin, block, item);
            return null;
        }), () -> taskDone() && fixture.ready(mc, block, item, origin), () -> {}, 10);
        add(label + "-open", () -> fixture.open(mc, origin), () -> sessions().size() == 1, () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            var menu = currentSession().menu();
            check(label + "-route", activeWindow != null && menu.getType() == registryValue("MENU", fixture.id)
                && menu.slots.size() == 47 && carried() == 0);
        }, 12);
        add(label + "-server", () -> server(() -> fixture.owner(serverLevel(player()), origin, serverMenu())),
            InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 8);
        add(label + "-snapshot", () -> {}, () -> fixture.populated(currentSession().menu()), () -> {
            check(label + "-inventory", fixture.populated(currentSession().menu())
                && com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player)
                    == (fixture == OccultNetwork.REMOTE));
            capture(label);
        }, 10);
        if (fixture == OccultNetwork.CONTROLLER) occultSearch();
        add(label + "-point", () -> {
            var point = occultFirstCell();
            hudPointerAt(point[0], point[1]);
        }, () -> ((ItemStack) field(occultTerminal(), "stackUnderMouse")).is(Items.DIAMOND),
            () -> {}, 8);
        add(label + "-withdraw", () -> {
            var point = occultFirstCell();
            clickAt(point[0], point[1]);
        }, () -> carried() == 7 && fixture.populated(currentSession().menu(), 0), () -> {
            check(label + "-cursor", ((ItemStack) field(screen(), "sharedCarried")).is(Items.DIAMOND));
            capture(label + "-withdrawn");
        }, 10);
        occultBalance(fixture, 7);
        if (fixture == OccultNetwork.CONTROLLER) {
            // Twenty-three emeralds leave room for two diamonds, then none.
            add(label + "-limit", () -> server(() -> {
                call(serverLevel(player()).getBlockEntity(origin), "setStorageLimits", 2, 25L);
                return null;
            }), InWorldGameplayHarness::taskDone, () -> {}, 6);
            add(label + "-partial", () -> {
                var point = occultFirstCell();
                clickAt(point[0], point[1]);
            }, () -> carried() == 5 && fixture.populated(currentSession().menu(), 2),
                () -> capture(label + "-partial"), 10);
            add(label + "-partial-server", () -> server(() -> fixture.owner(serverLevel(player()), origin, serverMenu(), 2)
                && player().inventoryMenu.getCarried().is(Items.DIAMOND)
                && player().inventoryMenu.getCarried().getCount() == 5),
                InWorldGameplayHarness::taskDone, () -> check(label + "-partial-balance", Boolean.TRUE.equals(task.join())), 6);
            add(label + "-full", () -> {
                var point = occultFirstCell();
                clickAt(point[0], point[1]);
            }, () -> !DesktopContainerClient.hasPendingSlotMutations(),
                () -> check(label + "-full-cursor", carried() == 5 && fixture.populated(currentSession().menu(), 2)), 6);
            add(label + "-restore-limits", () -> server(() -> {
                boolean valid = fixture.owner(serverLevel(player()), origin, serverMenu(), 2)
                    && player().inventoryMenu.getCarried().is(Items.DIAMOND)
                    && player().inventoryMenu.getCarried().getCount() == 5;
                call(serverLevel(player()).getBlockEntity(origin), "updateStabilizers");
                return valid;
            }), InWorldGameplayHarness::taskDone, () -> check(label + "-full-balance", Boolean.TRUE.equals(task.join())), 6);
        }
        add(label + "-deposit", () -> {
            var point = occultFirstCell();
            clickAt(point[0], point[1]);
        }, () -> carried() == 0 && fixture.populated(currentSession().menu()), () -> {}, 10);
        occultBalance(fixture, 0);
        var transfer = new com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer.Action[1];
        if (fixture == OccultNetwork.REMOTE) occultCrafting(fixture, transfer);
        add(label + "-close", InWorldGameplayHarness::closeWindows,
            () -> sessions().isEmpty() && nativeScreen() == null,
            () -> check(label + "-closed", carried() == 0
                && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player)), 8);
        if (fixture == OccultNetwork.REMOTE) add("occnet-expired", () -> {
            transfer[0].transfer().accept(false);
            transfer[0] = null;
            server(() -> !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player()));
        }, InWorldGameplayHarness::taskDone, () -> check("occnet-stale",
            Boolean.TRUE.equals(task.join()) && sessions().isEmpty() && carried() == 0), 6);
    }

    private static final class SatchelProbe {
        private static net.minecraft.world.item.Item item(String id) {
            return (net.minecraft.world.item.Item) registryValue("ITEM", id);
        }

        private static boolean beltLocked() {
            var belt = SatchelFixture.BELT;
            return (boolean) call(ClassFor("com.salts_inventory_update.compat.curios.CurioItemSources"),
                "locked", player(), belt.group(), belt.index());
        }

        private static boolean released(net.minecraft.world.entity.player.Player player) {
            return !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player)
                && !com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(player)
                && !com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(player, 11);
        }

        private static boolean held(SatchelFixture fixture, net.minecraft.world.entity.player.Player player) {
            return com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player)
                        == (fixture == SatchelFixture.STORAGE || fixture == SatchelFixture.TABLET || fixture.ritual())
                && com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(player)
                        == fixture.offhand()
                && !com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(player, 11);
        }

        static void schedule(SatchelFixture fixture) {
            var label = fixture.label;
            var ender = fixture == SatchelFixture.ENDER;
            var worn = fixture == SatchelFixture.WORN;
            var restoreLock = new DesktopWindowHandle[1];
            add(label + "-seed", () -> server(() -> {
                fixture.seed(player(), SatchelProbe::item);
                return null;
            }), () -> taskDone() && fixture.ready(mc.player, item(fixture.id)), () -> {}, 10);
            if (fixture.ritual() || fixture.tablet()) add(label + "-crouch", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isCrouching(), () -> {}, 6);
            add(label + "-use", () -> fixture.open(mc), () -> sessions().size() == 1, () -> {
                mc.options.keyShift.setDown(false);
                activeSession = sessions().get(0);
                activeWindow = windowSession(activeSession.sessionId());
                var menu = currentSession().menu();
                int cells = ender ? 27 : fixture.ritual() ? 36 : fixture.tablet() ? 9 :
                    VersionInfo.MINECRAFT_VERSION.equals("1.21.1") ? 117 : 119;
                check(label + "-route", activeWindow != null && menu.slots.size() == cells + 36
                    && menu.getType() == registryValue("MENU", ender ? "minecraft:generic_9x3" : fixture.menuId()));
            }, 12);
            if (!ender) add(label + "-owner", () -> server(() -> held(fixture, player()) && beltLocked() == worn),
                InWorldGameplayHarness::taskDone, () -> check(label + "-source",
                    Boolean.TRUE.equals(task.join()) && held(fixture, mc.player)), 6);
            if (!fixture.persisted()) {
                add(label + "-inventory", () -> {
                    if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
                }, () -> windowKind("INVENTORY") != null, () -> {
                    var inventory = screen().workspaceAccess().windows().stream()
                        .filter(window -> window.kind() == DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY)
                        .findFirst().orElseThrow();
                    var handle = inventory.handle();
                    boolean locked = handle.state().locked();
                    if (locked) {
                        check(label + "-unlock-inventory", handle.request(DesktopWindowAction.UNLOCK));
                        restoreLock[0] = handle;
                    }
                    check(label + "-move", handle.moveTo(215, 283));
                    var moved = handle.state();
                    int x = number(activeWindow, "x"), y = number(activeWindow, "y");
                    check(label + "-separate", moved.x() == 215 && moved.y() == 283
                        && (moved.y() >= y + number(activeWindow, "height") || moved.x() >= x + number(activeWindow, "width")
                            || moved.x() + moved.width() <= x || moved.y() + moved.height() <= y));
                }, 6);
                if (fixture.ritual() || fixture.tablet()) {
                    add(label + "-dirt", () -> accessoryPlayerClick(10, left()), () -> carried() == 4, () -> {}, 6);
                    add(label + "-invalid", () -> clickSlot(0, left()),
                        () -> !DesktopContainerClient.hasPendingSlotMutations(),
                        () -> check(label + "-reject", carried() == 4 && !currentSession().menu().getSlot(0).hasItem()), 6);
                    add(label + "-return", () -> accessoryPlayerClick(10, left()), () -> carried() == 0, () -> {}, 6);
                }
                add(label + "-pickup", () -> accessoryPlayerClick(9, left()), () -> carried() == 1, () -> {}, 6);
                add(label + "-put", () -> clickSlot(SatchelFixture.last(currentSession().menu()), left()),
                    () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 7);
            }
            add(label + "-check", () -> {},
                () -> fixture.balanced(currentSession().menu(), mc.player, item(fixture.content())),
                () -> capture(label), 8);
            add(label + "-server", () -> server(() -> fixture.balanced(serverMenu(), player(), item(fixture.content()))
                    && (ender || held(fixture, player()) && beltLocked() == worn)),
                InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 6);
            // In the default configuration locking resets the window position.
            if (!fixture.persisted()) add(label + "-restore", () -> {
                var handle = restoreLock[0];
                if (handle != null) check(label + "-restore-lock", handle.request(DesktopWindowAction.LOCK)
                    && handle.state().locked());
                restoreLock[0] = null;
            }, () -> true, () -> {}, 3);
            if (worn) add(label + "-replace", () -> server(() -> {
                SatchelFixture.BELT.exchange(player());
                return null;
            }), () -> taskDone() && sessions().isEmpty() && mc.player.getMainHandItem().is(item(fixture.id)),
                () -> check(label + "-replaced", SatchelFixture.BELT.equipped(mc.player).isEmpty()), 9);
            add(label + "-close", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 8);
            add(label + "-unlock", () -> server(() -> !beltLocked() && released(player())),
                InWorldGameplayHarness::taskDone, () -> check(label + "-released",
                    Boolean.TRUE.equals(task.join()) && released(mc.player)), 6);
        }
    }

    private static void apotheosis() {
        boolean classic = VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
        String ench = classic ? "apotheosis:" : "apothic_enchanting:";
        addContainer("apoth-salvaging_table", "apotheosis:salvaging_table", 0, "apotheosis:salvage");
        addContainer("apoth-gem_cutting_table", "apotheosis:gem_cutting_table", 0, "apotheosis:gem_cutting");
        for (String block : List.of("simple_reforging_table", "reforging_table"))
            addContainer("apoth-" + block, "apotheosis:" + block, 0, "apotheosis:reforging");
        addContainer("apoth-augmenting_table", "apotheosis:augmenting_table", 0, "apotheosis:augmenting");
        for (String block : List.of("library", "ender_library"))
            addContainer("apoth-" + block, ench + block, 0, ench + "library");
        addContainer("apoth-vanilla", "minecraft:enchanting_table", 0, ench + "enchanting_table");
        if (classic) {
            addContainer("apoth-fletching", "minecraft:fletching_table", 0, "apotheosis:fletching");
        } else {
            for (String block : List.of("gem_case", "ender_gem_case"))
                addContainer("apoth-" + block, "apotheosis:" + block, 0, "apotheosis:gem_case");
            addContainer("apoth-table", ench + "apothic_enchanting_table", 0, ench + "enchanting_table");
            addContainer("apoth-raven", ench + "raven_enchanting_table", 0, ench + "raven_enchanting_table");
        }
    }

    private static void occultism(OccultismFixture fixture) {
        var name = fixture.label;
        add(name + "-seed", () -> {
            var session = currentSession();
            check(name + "-route", session.menu().getType() == registryValue("MENU", fixture.menu)
                && session.menu().slots.size() == fixture.slots + 36);
            for (int i = 0; i < fixture.slots; i++) {
                var point = slotPoint(i);
                var hit = call(screen(), "slotAt", point[0], point[1]);
                if (hit == null || (int) call(hit, "sessionId") != session.sessionId() || (int) call(hit, "slotId") != i)
                    throw new IllegalStateException(name + " lost machine slot " + i);
            }
            server(() -> {
                fixture.seed(player(), serverMenu());
                return null;
            });
        }, () -> taskDone() && fixture.ready(currentSession().menu()), () -> {
            check(name + "-result", carried() == 0);
            capture(name + "-loaded");
        }, 12);
        add(name + "-transfer", () -> {
            setNativeViewShift(true);
            try { clickSlot(fixture.output, left()); }
            finally { setNativeViewShift(false); }
        }, () -> carried() == 0 && !currentSession().menu().getSlot(fixture.output).hasItem()
            && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 9);
        add(name + "-server", () -> server(() -> fixture.transferred(player(), serverMenu())),
            InWorldGameplayHarness::taskDone, () -> check(name + "-authority", Boolean.TRUE.equals(task.join())), 5);
    }

    private static final class WorkshopProbe {
        private static net.minecraft.world.level.block.Block block(String id) {
            return (net.minecraft.world.level.block.Block) registryValue("BLOCK", id);
        }

        private static Object view() {
            return field(field(activeWindow, "apiState"), "screen");
        }

        static void schedule() {
            for (boolean mat : new boolean[]{true, false}) {
                String id = mat ? WorkshopFixture.MAT : WorkshopFixture.COMPUTER;
                String label = mat ? "workshop-mat" : "workshop-computer";
                var type = WorkshopFixture.SCREEN + (mat ? "DoorMatScreen" : "ComputerScreen");
                add(label + "-fixture", () -> server(() -> {
                    WorkshopFixture.place(player(), serverLevel(), origin, id, WorkshopProbe::block);
                    return null;
                }), () -> taskDone() && (mat ? mc.player.getMainHandItem().is(block(id).asItem())
                    : WorkshopFixture.powered(mc.level, origin, block(id))), () -> {}, 10);
                add(label + "-use", () -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    WorkshopFixture.hit(origin, mat)), () -> nativeScreen() != null
                    && nativeScreen().getClass().getName().equals(type), () -> {
                        check(label + "-standalone", sessions().isEmpty() && mc.player.containerMenu.slots.isEmpty()
                            && mc.player.containerMenu.getType() == registryValue("MENU", id));
                        capture(label);
                    }, 14);
                add(label + "-server", () -> server(() -> player().containerMenu.getType() == registryValue("MENU", id)
                    && player().containerMenu.slots.isEmpty()), InWorldGameplayHarness::taskDone,
                    () -> check(label + "-owner", Boolean.TRUE.equals(task.join())), 4);
                add(label + "-close", () -> call(nativeScreen(), "onClose"),
                    () -> nativeScreen() == null && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 8);
            }
            add("workshop-create", () -> server(() -> {
                WorkshopFixture.place(player(), serverLevel(), WorkshopFixture.mailbox(origin),
                    WorkshopFixture.MOD + "oak_mail_box", WorkshopProbe::block);
                return null;
            }), () -> taskDone() && nativeScreen() != null
                && nativeScreen().getClass().getName().equals(WorkshopFixture.SCREEN + "TextInputScreen"),
                () -> capture("workshop-name"), 8);
            add("workshop-accept", () -> {
                var panel = nativeScreen();
                var button = WorkshopFixture.nameMailbox(panel);
                for (var event : List.of("mouseClicked", "mouseReleased"))
                    mouseOn(panel, event, button.getX() + 5, button.getY() + 5, left(), 0, 0);
            }, () -> nativeScreen() == null, () -> check("workshop-naming", sessions().isEmpty()), 8);
            addContainer("workshop-workbench", WorkshopFixture.TABLE, 0);
            addContainer("workshop-post_box", WorkshopFixture.POST, 0);
        }

        static void controls(String name, boolean bench) {
            add(name + "-ready", () -> {}, () -> activeWindow != null, () -> {
                var session = currentSession();
                var id = bench ? WorkshopFixture.TABLE : WorkshopFixture.POST;
                int slots = bench ? 13 : 6;
                var plan = (DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout");
                check(name + "-route", session.specialKind() == DesktopPackets.SPECIAL_AUTOMATIC_NATIVE
                    && session.menu().getType() == registryValue("MENU", id) && session.menu().slots.size() == slots + 36
                    && plan.regions().stream().anyMatch(region -> region.id().equals(bench ? "workbench" : "parcel")));
                for (int i = 0; i < slots; i++) {
                    var point = slotPoint(i);
                    var hit = call(screen(), "slotAt", point[0], point[1]);
                    if (hit == null || (int) call(hit, "sessionId") != session.sessionId() || (int) call(hit, "slotId") != i)
                        throw new IllegalStateException(name + " lost native slot " + i);
                }
            }, 5);
            if (bench) workbench();
            else post();
        }

        private static void click(int x, int y) {
            clickProjected(new DesktopWindowBounds(x, y, 1, 1), -1);
        }

        private static void workbench() {
            boolean[] initial = new boolean[1];
            add("workshop-toggle", () -> {
                initial[0] = (boolean) WorkshopFixture.read(currentSession().menu(), "shouldSearchNeighbours");
                click(197, 70);
            }, () -> initial[0] != (boolean) WorkshopFixture.read(currentSession().menu(), "shouldSearchNeighbours"),
                () -> capture("workshop-search"), 10);
            add("workshop-occupied", () -> server(() ->
                initial[0] != (boolean) WorkshopFixture.read(serverMenu(), "shouldSearchNeighbours")
                    && WorkshopFixture.read(serverLevel().getBlockEntity(origin), "getUser") == player()),
                InWorldGameplayHarness::taskDone, () -> check("workshop-neighbors", Boolean.TRUE.equals(task.join())), 5);
            add("workshop-filter", () -> {
                if (!(boolean) WorkshopFixture.member(view(), "craftableOnly")) click(197, 52);
                var point = projectedPoint(new DesktopWindowBounds(56, 28, 1, 1), -1);
                hudPointerAt(point[0], point[1]);
            }, () -> (int) WorkshopFixture.member(view(), "hoveredIndex") >= 0, () -> {}, 10);
            add("workshop-make", () -> click(56, 28), () -> currentSession().menu().getSlot(12).hasItem(), () -> {
                hudPointerAt(5, 5);
                check("workshop-recipe", (int) WorkshopFixture.read(currentSession().menu(), "getSelectedRecipeIndex") >= 0);
                capture("workshop-crafted");
            }, 10);
            add("workshop-pickup", () -> clickSlot(12, left()),
                () -> carried() > 0 && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 7);
            add("workshop-consume", () -> server(() -> serverMenu().getSlot(0).getItem().getCount() < 64
                    && !player().inventoryMenu.getCarried().isEmpty()),
                InWorldGameplayHarness::taskDone, () -> check("workshop-take", Boolean.TRUE.equals(task.join())), 6);
            add("workshop-store", () -> clickSlot(1, left()), () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations(),
                () -> {}, 8);
        }

        private static void post() {
            add("workshop-address", () -> {
                check("workshop-mailbox", WorkshopFixture.addressed(currentSession().menu()));
                click(30, 41);
                WorkshopFixture.writeMessage(view());
            }, () -> WorkshopFixture.member(view(), "selected") != null, () -> {
                check("workshop-selected", WorkshopFixture.NOTE.equals(WorkshopFixture.member(view(), "message")));
                capture("workshop-letter");
            }, 8);
            add("workshop-send", () -> click(293, 31), () -> (boolean) WorkshopFixture.member(view(), "responseSuccess")
                && !currentSession().menu().getSlot(0).hasItem(), () -> {
                    var plan = (DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout");
                    check("workshop-reply", "".equals(WorkshopFixture.member(view(), "message"))
                        && plan.regions().stream().anyMatch(region -> region.id().equals("reply")));
                    capture("workshop-sent");
                }, 12);
            add("workshop-delivery", () -> server(() -> WorkshopFixture.delivered(serverLevel(), origin)),
                InWorldGameplayHarness::taskDone, () -> check("workshop-package", Boolean.TRUE.equals(task.join())), 6);
        }
    }

    private static final class ApplianceProbe {
        private static DesktopNativeLayout plan() {
            return (DesktopNativeLayout) call(field(activeWindow, "apiDefinition"), "layout");
        }

        private static boolean bookVisible() {
            return call(screen(), "visibleRecipeBook", activeWindow) != null;
        }

        private static void click(int x, int y) {
            clickProjected(new DesktopWindowBounds(x, y, 1, 1), -1);
        }

        static void controls(ApplianceFixture fixture) {
            String name = fixture.label;
            boolean[] initial = new boolean[1];
            add(name + "-ready", () -> {}, () -> activeWindow != null, () -> {
                var session = currentSession();
                check(name + "-route", session.specialKind() == DesktopPackets.SPECIAL_AUTOMATIC_NATIVE
                    && session.menu().getType() == registryValue("MENU", fixture.menu)
                    && session.menu().slots.size() == fixture.slots + 36);
                for (int i = 0; i < fixture.slots; i++) {
                    var point = slotPoint(i);
                    var hit = call(screen(), "slotAt", point[0], point[1]);
                    if (hit == null || (int) call(hit, "sessionId") != session.sessionId() || (int) call(hit, "slotId") != i)
                        throw new IllegalStateException(name + " lost native slot " + i);
                }
                var layout = plan();
                check(name + "-layout", layout.regions().stream().anyMatch(r -> r.id().equals("machine"))
                    && layout.regions().stream().anyMatch(r -> r.id().equals("power"))
                    && layout.regions().stream().anyMatch(r -> r.id().equals("no-power") && r.exterior() && r.interactive())
                        == (fixture != ApplianceFixture.GENERATOR));
                initial[0] = ApplianceFixture.enabled(session.menu());
            }, 7);
            for (boolean switched : new boolean[]{true, false}) {
                String action = name + (switched ? "-switched" : "-restored");
                add(action, () -> click(159, 11),
                    () -> ApplianceFixture.enabled(currentSession().menu()) == (initial[0] ^ switched), () -> {
                        if (switched) capture(action);
                    }, 9);
                add(action + "-authority", () -> server(() ->
                    ApplianceFixture.enabled(serverMenu()) == (initial[0] ^ switched)
                        && ApplianceFixture.openers(serverLevel(), origin) == 1
                        && fixture.balanced(serverMenu(), player().inventoryMenu.getCarried(), false)),
                    InWorldGameplayHarness::taskDone, () -> check(action + "-server", Boolean.TRUE.equals(task.join())), 6);
            }
            if (fixture.recipes()) {
                for (boolean visible : new boolean[]{true, false}) {
                    String action = name + (visible ? "-open-book" : "-close-book");
                    add(action + "-click", () -> click(fixture.buttonX(), 43), () -> bookVisible() == visible, () -> {
                        check(action, bookVisible() == visible && carried() == 0);
                        if (visible) capture(name + "-book");
                    }, 10);
                }
            }
            if (fixture != ApplianceFixture.GENERATOR) {
                for (boolean held : new boolean[]{true, false}) {
                    String action = name + (held ? "-pickup" : "-return");
                    add(action + "-slot", () -> clickSlot(0, left()), () -> carried() == (held ? 7 : 0)
                        && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 7);
                    add(action + "-server", () -> server(() ->
                        fixture.balanced(serverMenu(), player().inventoryMenu.getCarried(), held)),
                        InWorldGameplayHarness::taskDone, () -> check(action, Boolean.TRUE.equals(task.join())), 5);
                }
            }
            if (fixture == ApplianceFixture.RECYCLER) {
                add(name + "-withdraw", () -> {
                    if (ApplianceFixture.recycled(currentSession().menu()) != 512)
                        throw new IllegalStateException("Missing recycling sample");
                    click(88, 85);
                }, () -> ApplianceFixture.recycled(currentSession().menu()) == 0,
                    () -> capture(name + "-withdrawn"), 10);
                add(name + "-xp", () -> server(() -> ApplianceFixture.recycled(serverMenu()) == 0
                    && fixture.balanced(serverMenu(), player().inventoryMenu.getCarried(), false)),
                    InWorldGameplayHarness::taskDone, () -> check(name + "-server-xp", Boolean.TRUE.equals(task.join())), 6);
            }
        }
    }

    private static final class StationProbe {
        private static void button(net.minecraft.core.Direction side) {
            var definition = field(activeWindow, "apiDefinition");
            var nativeScreen = (net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
                field(field(definition, "initial"), "screen");
            var widget = StationFixture.button(nativeScreen, side);
            var nativeBounds = new DesktopWindowBounds(widget.getX() - (int) field(nativeScreen, "leftPos"),
                widget.getY() - (int) field(nativeScreen, "topPos"), widget.getWidth(), widget.getHeight());
            clickProjected(nativeBounds, -1);
        }

        private static void cell(int index) {
            // The first neighbor column can be over 110 pixels outside the window.
            // Resolve its real projection, including clipping and player-facing hit tests.
            var cell = currentSession().menu().getSlot(index);
            clickProjected(new DesktopWindowBounds(cell.x - 1, cell.y - 1, 18, 18), index);
        }

        private static String state(AbstractContainerMenu menu) {
            return "id=" + menu.containerId + " state=" + menu.getStateId() + " side=" + call(menu, "selectedSide")
                + " revision=" + call(menu, "sidesVersion") + " storage=" + menu.getSlot(10).getItem().getCount()
                + " input=" + menu.getSlot(1).getItem().getCount() + " output=" + menu.getSlot(0).getItem().getCount();
        }

        private static void checkpoint(String stage) {
            add(stage + "-state", () -> server(() -> state(serverMenu())), InWorldGameplayHarness::taskDone, () -> {
                var menu = currentSession().menu();
                boolean hosted = com.salts_inventory_update.api.client.desktop.DesktopClientApi.findHostedMenu(
                    menu.containerId, menu.getType()) == menu;
                SaltsInventoryUpdate.LOGGER.info("SIU_STATION {} client=[{}] hosted={} pending={} server=[{}]",
                    stage, state(menu), hosted, DesktopContainerClient.hasPendingSlotMutations(), task.join());
                check(stage + "-identity", hosted && state(menu).equals(task.join()));
            }, 5);
        }

        private static boolean trapdoor(AbstractContainerMenu menu) {
            int iron = 0;
            for (int index = 1; index <= 9; index++) {
                var stack = menu.getSlot(index).getItem();
                if (stack.isEmpty()) continue;
                if (!stack.is(Items.IRON_INGOT) || stack.getCount() != 1) return false;
                iron++;
            }
            return iron == 4 && menu.getSlot(0).getItem().is(Items.IRON_TRAPDOOR)
                && menu.getSlot(10).getItem().is(Items.IRON_INGOT) && menu.getSlot(10).getItem().getCount() == 1;
        }

        private static void recipe(boolean ready, com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer.Action[] transfer) {
            String label = ready ? "station-jei-ready" : "station-jei-missing";
            var point = nativeCraftingButton(label, ready ? Items.IRON_TRAPDOOR : Items.IRON_BLOCK, ready, transfer);
            add(label + "-click", () -> clickAt(point[0], point[1]),
                () -> !DesktopContainerClient.hasPendingSlotMutations() && (!ready || trapdoor(currentSession().menu())),
                () -> {
                    if (ready) capture("station-jei-filled");
                    else check("station-jei-missing-inert", carried() == 0 && StationFixture.cleared(currentSession().menu())
                        && StationFixture.side(currentSession().menu(), net.minecraft.core.Direction.EAST));
                }, 8);
        }

        static void schedule(boolean slab) {
            var transfer = new com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserNativeTransfer.Action[1];
            String label = slab ? "station-slab" : "station-full";
            addContainer(label, StationFixture.ID + (slab ? "_slab" : ""), 0);
            if (!STEPS.removeLast().name().equals("close-" + label)) throw new IllegalStateException("Expected station close");
            add(label + "-ready", () -> {}, () -> StationFixture.menu(currentSession().menu(), slab), () -> {
                check(label + "-menu", currentSession().menu().getType() == registryValue("MENU", StationFixture.ID));
                var definition = field(activeWindow, "apiDefinition");
                check(label + "-hosted", definition != null && "".equals(field(definition, "layoutError"))
                    && Boolean.FALSE.equals(field(definition, "failed")));
            }, 6);
            if (slab) {
                add("station-take", () -> cell(0), () -> carried() == 4 && StationFixture.cleared(currentSession().menu()),
                    () -> check("station-result-taken", ((ItemStack) field(screen(), "sharedCarried")).is(Items.BIRCH_PLANKS)), 8);
                checkpoint("station-output");
                add("station-store", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
            } else {
                var west = net.minecraft.core.Direction.WEST;
                var east = net.minecraft.core.Direction.EAST;
                add("station-initial", () -> {}, () -> StationFixture.side(currentSession().menu(), west),
                    () -> check("station-west", currentSession().menu().getSlot(10).isActive()), 8);
                add("station-switch", () -> button(east), () -> StationFixture.side(currentSession().menu(), east), () -> {
                    check("station-east-confirmed", currentSession().menu().getSlot(10).isActive());
                    capture("station-east");
                }, 8);
                checkpoint("station-changed");
                add("station-get-iron", () -> cell(10), () -> carried() == 5
                    && !currentSession().menu().getSlot(10).hasItem(),
                    () -> check("station-neighbor-pickup", ((ItemStack) field(screen(), "sharedCarried")).is(Items.IRON_INGOT)), 8);
                add("station-put-iron", () -> cell(10),
                    () -> carried() == 0 && StationFixture.side(currentSession().menu(), east),
                    () -> check("station-neighbor-return", !DesktopContainerClient.hasPendingSlotMutations()), 8);
                add("station-clear", () -> button(null), () -> StationFixture.cleared(currentSession().menu()), () -> {
                    check("station-grid-cleared", carried() == 0);
                    capture("station-cleared");
                }, 9);
            }
            checkpoint(label);
            add(label + "-authority", () -> server(() -> StationFixture.balanced(
                player(), serverMenu(), player().inventoryMenu.getCarried(), slab)),
                InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 5);
            if (!slab) {
                add("station-add-barrel", () -> server(() -> {
                    StationFixture.northBarrel(serverLevel(), origin, true);
                    return null;
                }), () -> taskDone() && StationFixture.northVisible(currentSession().menu()),
                    () -> check("station-north-available", carried() == 0), 8);
                add("station-switch-north", () -> button(net.minecraft.core.Direction.NORTH),
                    () -> StationFixture.northSelected(currentSession().menu()), () -> {
                        check("station-north-selected", carried() == 0);
                        capture("station-north");
                    }, 8);
                add("station-remove-barrel", () -> server(() -> {
                    StationFixture.northBarrel(serverLevel(), origin, false);
                    return null;
                }), () -> taskDone() && StationFixture.rediscovered(currentSession().menu()), () -> {
                    check("station-reselected", carried() == 0 && currentSession().menu().getSlot(10).isActive());
                    capture("station-rediscovered");
                }, 8);
                add("station-rediscovered-authority", () -> server(() ->
                    StationFixture.rediscovered(serverMenu()) && player().inventoryMenu.getCarried().isEmpty()),
                    InWorldGameplayHarness::taskDone, () -> check("station-rediscovered-server", Boolean.TRUE.equals(task.join())), 5);
                var east = net.minecraft.core.Direction.EAST;
                add("station-restore-east", () -> {
                    if (!StationFixture.side(currentSession().menu(), east)) button(east);
                }, () -> StationFixture.side(currentSession().menu(), east), () -> {}, 8);
                recipe(false, transfer);
                recipe(true, transfer);
                add("station-jei-authority", () -> server(() -> trapdoor(serverMenu())
                    && player().inventoryMenu.getCarried().isEmpty()
                    && ((Container) serverLevel().getBlockEntity(origin.east())).getItem(0).getCount() == 1),
                    InWorldGameplayHarness::taskDone, () -> check("station-jei-server", Boolean.TRUE.equals(task.join())), 5);
                add("station-jei-close", () -> InventoryDesktopScreen.openOrToggleJei(mc),
                    () -> windowKind("JEI") == null, () -> {}, 4);
                // The station retains its grid when closed. Finish the craft before the
                // fixture replaces this block, so breaking it cannot drop the four inputs.
                add("station-trapdoor-take", () -> cell(0), () -> carried() == 1 && StationFixture.cleared(currentSession().menu()),
                    () -> check("station-jei-result", ((ItemStack) field(screen(), "sharedCarried")).is(Items.IRON_TRAPDOOR)), 8);
                add("station-trapdoor-put", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
                add("station-trapdoor-authority", () -> server(() -> {
                    var menu = serverMenu();
                    for (int i = 0; i <= 9; i++) if (menu.getSlot(i).hasItem()) return false;
                    int trapdoors = 0;
                    for (int i = 0; i < 36; i++) {
                        var stack = player().getInventory().getItem(i);
                        if (stack.is(Items.IRON_INGOT) || stack.is(Items.COBBLESTONE)) return false;
                        if (stack.is(Items.IRON_TRAPDOOR)) trapdoors += stack.getCount();
                    }
                    var eastStack = ((Container) serverLevel().getBlockEntity(origin.east())).getItem(0);
                    return trapdoors == 1 && eastStack.is(Items.IRON_INGOT) && eastStack.getCount() == 1
                        && player().inventoryMenu.getCarried().isEmpty();
                }), InWorldGameplayHarness::taskDone, () -> check("station-jei-conservation", Boolean.TRUE.equals(task.join())), 5);
            }
            add(label + "-finish", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                () -> check(label + "-closed", nativeScreen() == null && carried() == 0), 6);
            if (!slab) add("station-stale-recipe", () -> {
                if (transfer[0] == null || !transfer[0].enabled()) throw new IllegalStateException("No prior ready recipe");
                transfer[0].transfer().accept(false);
                transfer[0] = null;
                server(() -> ((Container) serverLevel().getBlockEntity(origin.east())).getItem(0).getCount());
            }, InWorldGameplayHarness::taskDone, () -> check("station-jei-closed",
                task.join().equals(1) && sessions().isEmpty() && !DesktopContainerClient.hasPendingSlotMutations()), 5);
        }
    }

    private static final class FastBenchProbe {
        private static void playerRecipe() {
            add("fastbench-seed-grid", () -> server(() -> {
                var menu = player().inventoryMenu;
                menu.getSlot(1).set(new ItemStack(Items.OAK_LOG));
                menu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.inventoryMenu.getSlot(0).getItem().is(Items.OAK_PLANKS)
                    && mc.player.inventoryMenu.getSlot(0).getItem().getCount() == 4,
                () -> capture("fastbench-character-output"), 9);
            add("fastbench-take-grid", () -> {
                var source = slotPoint(0, 0, windowKind("CHARACTER"));
                clickAt(source[0], source[1]);
            }, () -> carried() == 4 && !mc.player.inventoryMenu.getSlot(0).hasItem(), () -> {}, 6);
            add("fastbench-check-grid", () -> server(() -> {
                var menu = player().inventoryMenu;
                return !menu.getSlot(0).hasItem() && !menu.getSlot(1).hasItem()
                    && menu.getCarried().is(Items.OAK_PLANKS) && menu.getCarried().getCount() == 4;
            }), InWorldGameplayHarness::taskDone,
                () -> check("fastbench-character-consumed", Boolean.TRUE.equals(task.join())), 5);
            add("fastbench-store-grid", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
        }

        private static Object rect() { return call(screen(), "recipeBookButtonRect", activeWindow); }
        private static boolean open() { return call(screen(), "visibleRecipeBook", activeWindow) != null; }

        private static void click(Object rect) {
            clickAt(((Number) call(rect, "x")).doubleValue() + 6, ((Number) call(rect, "y")).doubleValue() + 6);
        }

        static void schedule() {
            for (String kind : List.of("character", "crafting", "furnace")) {
                String name = "fastbench-" + kind;
                if (kind.equals("character")) {
                    add(name, () -> { closeWindows(); InventoryDesktopScreen.openOrToggleCharacter(mc); },
                        () -> windowKind("CHARACTER") != null, () -> {
                            activeWindow = windowKind("CHARACTER");
                            capture(name);
                        }, 10);
                } else {
                    addContainer(name, kind.equals("crafting") ? "minecraft:crafting_table" : "minecraft:furnace", 0);
                    if (!STEPS.removeLast().name().equals("close-" + name))
                        throw new IllegalStateException("Expected close step for " + name);
                }
                add(name + "-test-hidden", () -> {
                    check(name + "-suppressed", FastBenchFixture.hidden() && rect() == null && !open());
                    FastBenchFixture.hide(false);
                    Object target = rect();
                    FastBenchFixture.hide(true);
                    click(target);
                }, () -> true, () -> check(name + "-inert", !open() && carried() == 0), 6);
                add(name + "-show", () -> FastBenchFixture.hide(false), () -> true, () -> {
                    check(name + "-restored", rect() != null && !open());
                    capture(name + "-restored");
                }, 8);
                add(name + "-toggle", () -> click(rect()), () -> true, () -> {
                    check(name + "-opens", open());
                    click(rect());
                    check(name + "-closes", !open());
                    FastBenchFixture.hide(true);
                    check(name + "-reset", rect() == null && !open() && carried() == 0);
                }, 6);
                if (kind.equals("character")) playerRecipe();
                if (kind.equals("crafting")) addCrafting();
                if (kind.equals("furnace")) addSmelting();
                add(name + "-close", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null
                        && sessions().isEmpty() && carried() == 0, () -> {}, 6);
            }
        }
    }

    private static final class LootrProbe {
        private final String name;
        private final String block;
        private final LootrFixture snapshot = new LootrFixture();
        private int playerSlot;

        LootrProbe(String kind) {
            name = "loot-" + kind;
            block = (VersionInfo.MINECRAFT_VERSION.equals("1.21.1") ? "lootr:lootr_" : "lootr:") + kind;
        }

        private void openers(String stage, boolean open) {
            String label = name + "-" + stage + (open ? "-open" : "-closed");
            // Count after several native five-tick rechecks, not during the click itself.
            add(label + "-settle", () -> {}, () -> true, () -> {}, open ? 25 : 10);
            add(label + "-server", () -> server(() -> {
                    if (player().containerMenu != player().inventoryMenu)
                        throw new IllegalStateException("Lootr recount leaked a hosted server menu at " + label);
                    return LootrFixture.openers(serverLevel(), origin);
                }),
                InWorldGameplayHarness::taskDone, () -> {
                    int count = (int) task.join();
                    record(label, count == (open ? 1 : 0) ? "PASS" : "FAIL", "Server physical openers " + count);
                }, 4);
        }

        void schedule() {
            addContainer(name, block, 0);
            STEPS.removeLast(); // Retain the actual window for pickup before the normal close.
            openers("first", true);
            add(name + "-authority", () -> server(() -> LootrFixture.real(serverMenu())), InWorldGameplayHarness::taskDone, () -> {
                check(name + "-menu", Boolean.TRUE.equals(task.join()));
                check(name + "-client-marker", LootrFixture.marked(mc.level, origin));
                snapshot.remember(currentSession().menu());
                playerSlot = 9;
                while (playerSlot < 36 && mc.player.inventoryMenu.getSlot(playerSlot).hasItem()) playerSlot++;
                if (playerSlot == 36) throw new IllegalStateException("Lootr requires an empty player slot");
            }, 5);
            add(name + "-take", () -> clickSlot(snapshot.first(), left()), () -> carried() > 0,
                () -> check(name + "-cursor", snapshot.matches(mc.player.inventoryMenu.getCarried())), 7);
            add(name + "-keep", InWorldGameplayHarness::storeInPlayer,
                () -> carried() == 0 && snapshot.matches(mc.player.inventoryMenu.getSlot(playerSlot).getItem()), () -> {}, 8);
            add(name + "-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(), () -> {}, 6);
            openers("first", false);
            add(name + "-reopened", () -> mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(origin),
                    net.minecraft.core.Direction.NORTH, origin, false)), () -> !sessions().isEmpty(), () -> {
                activeSession = sessions().get(sessions().size() - 1);
                activeWindow = windowSession(activeSession.sessionId());
                check(name + "-reopen", activeWindow != null && snapshot.persisted(currentSession().menu())
                    && LootrFixture.marked(mc.level, origin));
                capture(name + "-reopened");
            }, 12);
            openers("reopen", true);
            add(name + "-persist", () -> server(() -> LootrFixture.real(serverMenu()) && snapshot.persisted(serverMenu())
                    && player().inventoryMenu.getCarried().isEmpty()
                    && snapshot.matches(player().inventoryMenu.getSlot(playerSlot).getItem())),
                InWorldGameplayHarness::taskDone, () -> check(name + "-persisted", Boolean.TRUE.equals(task.join())), 6);
            add(name + "-finish", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                () -> check(name + "-session-closed", nativeScreen() == null && carried() == 0), 6);
            openers("reopen", false);
        }
    }

    private static final class WitcheryProbe {
        private static DesktopWindowContext<?, ?> context(String kind) {
            return (DesktopWindowContext<?, ?>) call(screen(), "apiContext", windowKind(kind), null, 0, 0);
        }

        private static void click(int slot) {
            var point = slotPoint(0, slot, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }

        static void schedule() {
            add("witchery-seed", () -> server(() -> { WitcheryFixture.lock(player(), true); return null; }),
                () -> taskDone() && WitcheryFixture.synced(mc.player, true), () -> {}, 8);
            add("witchery-locked", () -> {
                InventoryDesktopScreen.openOrToggleInventory(mc);
                hudPointerAt(4, 4);
            }, () -> windowKind("INVENTORY") != null, () -> {
                var panels = (List<?>) field(windowKind("INVENTORY"), "builtinAttachments");
                check("witchery-registered", panels.stream().filter(p -> p.getClass().getSimpleName().equals("WitcheryInventory")).count() == 1);
                var cell = context("INVENTORY").builtinSlotBounds(WitcheryFixture.TARGET).orElseThrow();
                int width = mc.getWindow().getGuiScaledWidth();
                CAPTURE_CHECKS.put("witchery-unlocked", path ->
                    verifyCellChange(path, "witchery-locked", "witchery-icons", cell.x(), cell.y(), width));
                capture("witchery-locked");
            }, 10);
            add("witchery-pick", () -> click(WitcheryFixture.SOURCE), () -> carried() == 5, () -> {}, 6);
            add("witchery-locked-target", () -> click(WitcheryFixture.TARGET), () -> true, () ->
                check("witchery-refused", carried() == 5 && mc.player.getInventory().getItem(WitcheryFixture.TARGET).isEmpty()), 9);
            add("witchery-return", () -> click(WitcheryFixture.SOURCE), () -> carried() == 0, () -> {}, 7);
            add("witchery-unlocked", () -> {
                hudPointerAt(4, 4);
                server(() -> { WitcheryFixture.lock(player(), false); return null; });
            }, () -> taskDone() && WitcheryFixture.synced(mc.player, false), () -> capture("witchery-unlocked"), 10);
            add("witchery-repick", () -> click(WitcheryFixture.SOURCE), () -> carried() == 5, () -> {}, 6);
            add("witchery-place", () -> click(WitcheryFixture.TARGET), () -> WitcheryFixture.moved(mc.player),
                () -> check("witchery-moved", carried() == 0), 7);
            add("witchery-sync", () -> server(() -> WitcheryFixture.moved(player())), InWorldGameplayHarness::taskDone, () -> {
                check("witchery-server", Boolean.TRUE.equals(task.join()));
                closeWindows();
            }, 7);
            add("witchery-mode", () -> server(() -> { command("gamemode creative @a"); return null; }),
                () -> taskDone() && infiniteItems(), () -> {}, 8);
            add("witchery-open", () -> InventoryDesktopScreen.openOrToggleCreative(mc),
                () -> windowKind("CREATIVE") != null, () -> {}, 10);
            add("witchery-category", () -> selectCreativeCategory(WitcheryFixture.tabId()),
                () -> context("CREATIVE").creativeGrid() != null, () -> {
                    var grid = context("CREATIVE").creativeGrid();
                    check("witchery-tab", grid.tab() == WitcheryFixture.tab() && grid.firstRow() == 0 && grid.maxScrollRow() > 0);
                    capture("witchery-category");
                }, 10);
            add("witchery-scrolled", () -> {
                var grid = context("CREATIVE").creativeGrid();
                scroll(grid.x() + 8, grid.y() + 8, -1);
            }, () -> context("CREATIVE").creativeGrid().firstRow() > 0, () -> {
                check("witchery-wheeled", context("CREATIVE").creativeGrid().tab() == WitcheryFixture.tab());
                capture("witchery-scrolled");
            }, 10);
            addCreativeTabCheck("Search");
            add("witchery-query", () -> {
                var rect = call(screen(), "creativeSearchRect", windowKind("CREATIVE"));
                clickAt(number(rect, "x") + 5, number(rect, "y") + 4);
                CreativeInput.type(screen(), WitcheryFixture.QUERY, VersionInfo.MINECRAFT_VERSION.equals("1.21.1"));
            }, () -> WitcheryFixture.QUERY.equals(field(windowKind("CREATIVE"), "creativeSearch")), () -> {
                int x = (int) call(screen(), "creativePanelX", windowKind("CREATIVE")) + 12;
                int y = (int) call(screen(), "creativePanelY", windowKind("CREATIVE")) + 12;
                var hit = context("CREATIVE").creativeItemAt(x, y);
                check("witchery-result", hit != null && WitcheryFixture.result(hit.stack()));
                hudPointerAt(x, y);
            }, 9);
            add("witchery-search", () -> {}, () -> true, () -> {
                CAPTURE_CHECKS.put("witchery-search", path -> {
                    try {
                        int blue = TooltipsProbe.color(path, 0x5555ff);
                        int purple = TooltipsProbe.color(path, 0xaa00aa);
                        record("witchery-labels", blue > 100 && purple > 100 ? "PASS" : "FAIL",
                            "Creative tab pixels " + blue + ", banner pixels " + purple);
                    } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
                });
                capture("witchery-search");
            }, 9);
            add("witchery-reset", () -> {
                closeWindows();
                server(() -> { command("gamemode survival @a"); return null; });
            }, () -> taskDone() && !infiniteItems() && nativeScreen() == null, () ->
                check("witchery-clean", WitcheryFixture.moved(mc.player)), 8);
        }
    }

    private static final class LightsProbe {
        private final LightsFixture light = new LightsFixture();

        private DesktopWindowContext<?, ?> context() {
            return (DesktopWindowContext<?, ?>) call(screen(), "apiContext", windowKind("CREATIVE"), null, 0, 0);
        }

        private void schedule() {
            add("lights-creative", () -> server(() -> { command("gamemode creative @a"); return null; }),
                () -> taskDone() && infiniteItems(), () -> {}, 8);
            add("lights-open", () -> InventoryDesktopScreen.openOrToggleCreative(mc),
                () -> windowKind("CREATIVE") != null, () -> {
                    var panels = (List<?>) field(windowKind("CREATIVE"), "builtinAttachments");
                    check("lights-bound", panels.stream().filter(p -> p.getClass().getSimpleName().equals("MalisisCatalogue")).count() == 1);
                }, 10);
            add("lights-category", () -> selectCreativeCategory(LightsFixture.TAB + ":" + LightsFixture.TAB),
                () -> context().creativeGrid() != null, () -> {
                    check("lights-tab", context().creativeGrid().tab() == CreativeSectionsFixture.tab(LightsFixture.TAB));
                    capture("lights-category");
                }, 12);
            addCreativeTabCheck("Search");
            add("lights-search", () -> {
                var rect = call(screen(), "creativeSearchRect", windowKind("CREATIVE"));
                clickAt(number(rect, "x") + 5, number(rect, "y") + 4);
                CreativeInput.type(screen(), LightsFixture.QUERY, false);
                hudPointerAt(4, 4);
            }, () -> LightsFixture.QUERY.equals(field(windowKind("CREATIVE"), "creativeSearch")), () -> {
                int x = (int) call(screen(), "creativePanelX", windowKind("CREATIVE")) + 4;
                int y = (int) call(screen(), "creativePanelY", windowKind("CREATIVE")) + 4;
                int width = mc.getWindow().getGuiScaledWidth();
                var hit = context().creativeItemAt(x + 8, y + 8);
                check("lights-result", hit != null && light.lamp(hit.stack()));
                CAPTURE_CHECKS.put("lights-cycle", path -> verifyCellChange(path, "lights-search", "lights-pixel-change", x, y, width));
                light.sample();
                capture("lights-search");
            }, 10);
            add("lights-cycle", () -> {}, light::changed, () -> {
                check("lights-restored", light.outside());
                capture("lights-cycle");
            }, 6);
            add("lights-reset", () -> {
                closeWindows();
                server(() -> { command("gamemode survival @a"); return null; });
            }, () -> taskDone() && !infiniteItems() && nativeScreen() == null, () ->
                check("lights-clean", light.outside() && mc.player.inventoryMenu.getCarried().isEmpty()), 8);
        }
    }

    private static final class ScansProbe {
        private static net.minecraft.world.item.Item tool() {
            return (net.minecraft.world.item.Item) registryValue("ITEM", ScanFixture.TOOL);
        }

        private static double[] cell(int id) { return slotPoint(0, id, windowKind("INVENTORY")); }
        private static void hover(double[] xy) { hudPointerAt(xy[0], xy[1]); }

        private static void toolClick() {
            var p = cell(ScanFixture.HELD);
            hover(p);
            clickAt(p[0], p[1]);
        }

        private static com.salts_inventory_update.api.client.desktop.DesktopInspection sample(double[] xy) {
            return screen().workspaceAccess().inspectionAt(xy[0], xy[1]).orElse(null);
        }

        private static double[] model() {
            var owner = windowKind("CHARACTER");
            return new double[] { ((Number) call(screen(), "characterContentX", owner)).intValue() + 50,
                ((Number) call(screen(), "characterContentY", owner)).intValue() + 39 };
        }

        private static boolean returnTool() {
            return carried() == 0 && mc.player.getInventory().getItem(ScanFixture.HELD).is(tool());
        }

        private static double[] arcaneEntry() {
            var screen = AdvancedAeProbe.content();
            var slot = AdvancedAeProbe.wirelessCell();
            return new double[] { (int) call(screen, "getGuiLeft") + slot.x + 8,
                    (int) call(screen, "getGuiTop") + slot.y + 8 };
        }

        static void arcane() {
            addTankInventory("ae2-arcane");
            add("ae2-arcane-hold", ScansProbe::toolClick, () -> carried() == 1, () -> {}, 7);
            add("ae2-arcane-partial", () -> hover(arcaneEntry()), () -> true, () -> {}, 8);
            add("ae2-arcane-interrupt", () -> hudPointerAt(4, 4), () -> true,
                    () -> check("ae2-arcane-interrupted", !ScanFixture.known(mc.player, Items.CLAY_BALL) && carried() == 1), 27);
            add("ae2-arcane-scan", () -> hover(arcaneEntry()), () -> true, () -> {
                var entry = sample(arcaneEntry());
                check("ae2-arcane-virtual", entry != null && entry.sessionId() == activeSession.sessionId()
                        && entry.catalogRequest() != null && entry.target().is(Items.CLAY_BALL));
                capture("ae2-arcane-scan");
            }, 9);
            add("ae2-arcane-learned", () -> {}, () -> ScanFixture.known(mc.player, Items.CLAY_BALL),
                    () -> capture("ae2-arcane-learned"), 10);
            add("ae2-arcane-sync", () -> server(() -> ScanFixture.known(player(), Items.CLAY_BALL)
                            && player().inventoryMenu.getCarried().is(tool())
                            && player().getInventory().getItem(ScanFixture.CLAY).getCount() == 7
                            && WirelessTerminalFixture.serverStock(mc.getSingleplayerServer(), origin, Items.CLAY_BALL,
                                    WirelessTerminalFixture.STOCK)),
                    InWorldGameplayHarness::taskDone, () -> check("ae2-arcane-scan-authority", Boolean.TRUE.equals(task.join())), 5);
            add("ae2-arcane-put-away", ScansProbe::toolClick, ScansProbe::returnTool, () -> {}, 7);
        }

        static void schedule() {
            add("scans-seed", () -> server(() -> { ScanFixture.seed(player(), tool()); return null; }),
                () -> taskDone() && mc.player.getInventory().getItem(ScanFixture.HELD).is(tool()), () -> {}, 8);
            add("scans-inventory", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> check("scans-no-cursor", sample(cell(ScanFixture.CLAY)) == null), 8);
            add("scans-hold", ScansProbe::toolClick, () -> carried() == 1, () -> {}, 6);
            add("scans-partial", () -> hover(cell(ScanFixture.CLAY)), () -> true, () -> {}, 9);
            add("scans-interrupt", () -> hudPointerAt(4, 4), () -> true,
                () -> check("scans-interrupted", !ScanFixture.known(mc.player, Items.CLAY_BALL) && carried() == 1), 27);
            add("scans-hover", () -> hover(cell(ScanFixture.CLAY)), () -> true, () -> {
                var hit = sample(cell(ScanFixture.CLAY));
                check("scans-player-slot", hit != null && hit.sessionId() == 0 && hit.slotId() == ScanFixture.CLAY
                    && hit.target().is(Items.CLAY_BALL) && hit.target().getCount() == 7);
                capture("scans-hover");
            }, 10);
            add("scans-learned", () -> {}, () -> ScanFixture.known(mc.player, Items.CLAY_BALL),
                () -> capture("scans-learned"), 10);
            add("scans-player-sync", () -> server(() -> ScanFixture.known(player(), Items.CLAY_BALL)
                && player().inventoryMenu.getCarried().is(tool()) && player().getInventory().getItem(ScanFixture.CLAY).getCount() == 7),
                InWorldGameplayHarness::taskDone, () -> check("scans-player-server", Boolean.TRUE.equals(task.join())), 5);
            add("scans-character", () -> {
                if (windowKind("CHARACTER") == null) InventoryDesktopScreen.openOrToggleCharacter(mc);
            }, () -> windowKind("CHARACTER") != null, () -> hover(model()), 7);
            add("scans-self", () -> {}, () -> true, () -> {
                var hit = sample(model());
                check("scans-model", hit != null && hit.slotId() == -1 && hit.target().isEmpty() && hit.sessionId() == 0);
                capture("scans-self");
            }, 10);
            add("scans-return", ScansProbe::toolClick, ScansProbe::returnTool, () -> {}, 7);
            addContainer("scans-storage", "minecraft:chest", 0);
            var close = STEPS.removeLast();
            add("scans-show-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {}, 8);
            add("scans-storage-hold", ScansProbe::toolClick, () -> carried() == 1, () -> {}, 7);
            add("scans-storage-hover", () -> hover(slotPoint(0)), () -> true, () -> {
                var hit = sample(slotPoint(0));
                check("scans-menu-slot", hit != null && hit.sessionId() == activeSession.sessionId()
                    && hit.slotId() == 0 && hit.target().is(Items.DIRT) && hit.target().getCount() == 32);
                capture("scans-storage-hover");
            }, 10);
            add("scans-storage-learned", () -> {}, () -> ScanFixture.known(mc.player, Items.DIRT),
                () -> capture("scans-storage-learned"), 10);
            add("scans-storage-sync", () -> server(() -> ScanFixture.known(player(), Items.DIRT)
                && player().inventoryMenu.getCarried().is(tool()) && serverMenu().getSlot(0).getItem().getCount() == 32),
                InWorldGameplayHarness::taskDone, () -> check("scans-storage-server", Boolean.TRUE.equals(task.join())), 5);
            add("scans-storage-return", ScansProbe::toolClick, ScansProbe::returnTool, () -> {}, 7);
            STEPS.addLast(close);
            add("scans-conserved", () -> server(() -> player().inventoryMenu.getCarried().isEmpty()
                    && player().getInventory().getItem(ScanFixture.HELD).is(tool())
                    && player().getInventory().getItem(ScanFixture.CLAY).getCount() == 7
                    && ScanFixture.known(player(), Items.DIRT) && ScanFixture.known(player(), Items.CLAY_BALL)),
                InWorldGameplayHarness::taskDone, () -> check("scans-conservation", Boolean.TRUE.equals(task.join())), 5);
        }
    }

    private static final class RelicsProbe {
        private net.minecraft.world.item.Item satchel;
        private com.salts_inventory_update.api.client.desktop.DesktopWindowHandle handle;
        private Object bridge;
        private double[] origin;

        private static double[] slot(int index) { return slotPoint(0, index, windowKind("INVENTORY")); }
        private static void point(double[] p) { hudPointerAt(p[0], p[1]); }
        private static void click(double[] p, int button) {
            point(p);
            RelicsFixture.click(mc, button);
        }
        private static boolean noCursor() { return carried() == 0 && mc.player.inventoryMenu.getCarried().isEmpty(); }

        private void verify(String stage, int stored) {
            add("relics-" + stage + "-sync", () -> server(() -> RelicsFixture.conserved(player(), stored)
                    && player().containerMenu == player().inventoryMenu),
                InWorldGameplayHarness::taskDone, () -> check("relics-" + stage + "-server", Boolean.TRUE.equals(task.join())), 5);
        }

        private void distribution() {
            add("relics-large", () -> server(() -> { RelicsFixture.largeEntry(player(), true); return null; }),
                () -> taskDone() && RelicsFixture.stored(mc.player, 72), () -> {}, 9);
            add("relics-large-inventory", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> point(slot(RelicsFixture.BAG)), 8);
            add("relics-large-open", () -> click(slot(RelicsFixture.BAG), 1), RelicsFixture::ready,
                () -> point(RelicsFixture.emptySpace()), 14);
            add("relics-large-move", () -> RelicsFixture.moveFull(mc, screen()), RelicsFixture::ready,
                () -> point(RelicsFixture.icon()), 12);
            add("relics-large-hover", () -> {}, RelicsFixture::hovered, () -> capture("relics-unspread"), 8);
            add("relics-large-hold", () -> click(RelicsFixture.icon(), 0), RelicsFixture::held,
                () -> point(slot(RelicsFixture.SOURCE)), 6);
            add("relics-preview", () -> {
                var first = slot(RelicsFixture.SOURCE);
                var second = slot(RelicsFixture.SOURCE + 1);
                RelicsFixture.button(mc, 0, 1);
                point(second);
                RelicsFixture.crossing(screen(), first, second);
                // Crossing the same cell a second time must not add a third share.
                RelicsFixture.crossing(screen(), first, second);
            }, () -> RelicsFixture.previewing(mc.player), () -> {
                check("relics-preview-only", noCursor());
                var first = slot(RelicsFixture.SOURCE);
                int width = mc.getWindow().getGuiScaledWidth();
                CAPTURE_CHECKS.put("relics-preview", path ->
                    verifyCellChange(path, "relics-unspread", "relics-preview-pixels",
                        (int) first[0] - 8, (int) first[1] - 8, width));
                capture("relics-preview");
            }, 8);
            add("relics-distributed", () -> RelicsFixture.button(mc, 0, 0),
                () -> RelicsFixture.distributed(mc.player) && RelicsFixture.released(), () -> {
                    check("relics-distribution-counts", noCursor());
                    capture("relics-distributed");
                }, 9);
            add("relics-distribution-close", InWorldGameplayHarness::closeWindows,
                () -> nativeScreen() == null && RelicsFixture.clear(), () -> {}, 6);
            add("relics-distribution-sync", () -> server(() -> RelicsFixture.distributed(player())
                    && player().containerMenu == player().inventoryMenu), InWorldGameplayHarness::taskDone,
                () -> check("relics-distribution-server", Boolean.TRUE.equals(task.join()) && field(bridge, "mirror") == null), 5);
        }

        private void astralDrops() {
            var space = ClassFor("it.hurts.sskirillss.relics.client.astral.AstralSpace");
            add("relics-offhand", () -> server(() -> {
                var menu = player().inventoryMenu;
                menu.getSlot(45).set(menu.getSlot(RelicsFixture.BAG).remove(1));
                menu.getSlot(RelicsFixture.SOURCE).set(new ItemStack(Items.STONE, 5));
                menu.broadcastFullState();
                return null;
            }), () -> taskDone() && RelicsFixture.offhandTotal(mc.player, 7, 5, 0), () -> {}, 9);
            add("relics-enter", () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.OFF_HAND),
                () -> Boolean.TRUE.equals(call(space, "isActive")) && Boolean.FALSE.equals(call(space, "isTransitioning")), () -> {}, 8);
            add("relics-inside", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> point(slot(RelicsFixture.SOURCE)), 7);
            add("relics-drop-one", () -> call(screen(), "keyPressed", 81, 0, 0),
                () -> RelicsFixture.offhandTotal(mc.player, 8, 4, 0), () -> check("relics-astral-one", noCursor()), 8);
            add("relics-drop-pick", () -> click(slot(RelicsFixture.SOURCE), 0),
                () -> carried() == 4 && RelicsFixture.offhandTotal(mc.player, 8, 0, 4), () -> {}, 7);
            add("relics-drop-outside", () -> click(new double[] {5, 5}, 1),
                () -> carried() == 3 && RelicsFixture.offhandTotal(mc.player, 9, 0, 3),
                () -> check("relics-astral-outside", Boolean.TRUE.equals(call(space, "isActive"))), 8);
            add("relics-drop-restore", () -> click(slot(RelicsFixture.SOURCE), 0),
                () -> noCursor() && RelicsFixture.offhandTotal(mc.player, 9, 3, 0), () -> {}, 7);
            add("relics-drop-stack", () -> call(screen(), "keyPressed", 81, 0, 2),
                () -> RelicsFixture.offhandTotal(mc.player, 12, 0, 0), () -> capture("relics-astral"), 8);
            add("relics-leave", () -> {
                closeWindows();
                call(space, "exit");
            }, () -> nativeScreen() == null && !((boolean) call(space, "isEngaged")), () -> {}, 8);
            add("relics-astral-sync", () -> server(() -> RelicsFixture.offhandTotal(player(), 12, 0, 0)
                    && player().inventoryMenu.getSlot(RelicsFixture.BAG).getItem().isEmpty()),
                InWorldGameplayHarness::taskDone, () -> check("relics-astral-server", Boolean.TRUE.equals(task.join())), 5);
        }

        private static net.minecraft.world.item.Item necklace() {
            return (net.minecraft.world.item.Item) registryValue("ITEM", RelicsFixture.NECKLACE);
        }

        private void research() {
            add("relics-necklace", () -> server(() -> {
                RelicsFixture.researchItem(player(), necklace());
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(10).is(necklace()), () -> {}, 8);
            add("relics-research-inventory", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> {
                    handle = ((DesktopWindowContext<?, ?>) call(screen(), "apiContext", windowKind("INVENTORY"), null, 0, 0)).windowHandle();
                    point(slot(10));
                }, 8);
            add("relics-hint", () -> {}, () -> true, () -> {
                var lines = (List<?>) call(net.minecraft.client.gui.screens.Screen.class, "getTooltipFromItem",
                    mc, mc.player.getInventory().getItem(10));
                var key = VersionInfo.MINECRAFT_VERSION.equals("1.20.1")
                    ? "tooltip.relics.researching.info" : "relics.description.researching.info";
                check("relics-research-prompt", lines.stream().map(line -> call(line, "getContents"))
                    .filter(text -> text.getClass().getSimpleName().equals("TranslatableContents")
                        && key.equals(call(text, "getKey"))).count() == 1);
                capture("relics-hint");
            }, 8);
            add("relics-hold", () -> setNativeViewShift(true),
                () -> RelicsFixture.progress() > 0, () -> capture("relics-hold"), 6);
            add("relics-interrupt", () -> point(slot(11)), () -> RelicsFixture.progress() == 0, () -> {
                setNativeViewShift(false);
                check("relics-research-interrupted", nativeScreen() == screen() && noCursor());
            }, 5);
            add("relics-resume", () -> {
                point(slot(10));
                setNativeViewShift(true);
            }, () -> RelicsFixture.description(nativeScreen()), () -> {
                setNativeViewShift(false);
                check("relics-research-opened", mc.player.containerMenu == mc.player.inventoryMenu && noCursor());
                capture("relics-research");
            }, 14);
            add("relics-return", () -> call(nativeScreen(), "onClose"),
                () -> nativeScreen() == screen() && windowKind("INVENTORY") != null, () ->
                    check("relics-research-returned", noCursor() && handle.isOpen() && mc.player.getInventory().getItem(10).is(necklace())), 9);
            add("relics-research-cleanup", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 6);
            add("relics-necklace-sync", () -> server(() -> player().getInventory().getItem(10).is(necklace())
                && player().containerMenu == player().inventoryMenu && player().inventoryMenu.getCarried().isEmpty()),
                InWorldGameplayHarness::taskDone, () -> check("relics-necklace-server", Boolean.TRUE.equals(task.join())), 5);
        }

        void schedule() {
            research();
            if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) return;
            add("relics-seed", () -> {
                satchel = (net.minecraft.world.item.Item) registryValue("ITEM", "relics:astral_satchel");
                server(() -> {
                    RelicsFixture.seed(player(), satchel, false);
                    return null;
                });
            }, () -> taskDone() && mc.player.getInventory().getItem(RelicsFixture.BAG).is(satchel), () -> {}, 8);
            add("relics-inventory", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> {
                    var inventory = windowKind("INVENTORY");
                    handle = ((DesktopWindowContext<?, ?>) call(screen(), "apiContext", inventory, null, 0, 0)).windowHandle();
                    var control = ((List<?>) field(inventory, "builtinAttachments")).stream()
                        .filter(a -> a.getClass().getSimpleName().equals("RelicsSatchel")).findFirst().orElseThrow();
                    bridge = field(control, "bridge");
                    var p = slot(RelicsFixture.BAG);
                    check("relics-real-hit", handle.playerSlotAt(p[0], p[1]) == RelicsFixture.BAG);
                    check("relics-outside-hit", handle.playerSlotAt(-1, -1) == -1 && handle.playerSlotAt(Double.NaN, p[1]) == -1);
                    point(p);
                }, 9);
            add("relics-denied", () -> click(slot(RelicsFixture.BAG), 1),
                () -> carried() == 1, () -> check("relics-locked", RelicsFixture.clear()
                    && mc.player.inventoryMenu.getCarried().is(satchel)), 6);
            add("relics-reset", () -> click(slot(RelicsFixture.BAG), 0),
                () -> noCursor() && mc.player.getInventory().getItem(RelicsFixture.BAG).is(satchel), () -> {}, 7);
            add("relics-unlock", () -> server(() -> {
                RelicsFixture.seed(player(), satchel, true);
                return null;
            }), () -> taskDone() && RelicsFixture.eligible(mc.player, satchel), () -> point(slot(RelicsFixture.BAG)), 8);
            add("relics-open", () -> click(slot(RelicsFixture.BAG), 1), RelicsFixture::ready, () -> {
                check("relics-owned", field(bridge, "mirror") != null && nativeScreen() == screen()
                    && mc.player.containerMenu == mc.player.inventoryMenu && noCursor());
                capture("relics-open");
            }, 16);
            add("relics-drag", () -> {
                origin = RelicsFixture.center();
                point(origin);
                RelicsFixture.drag(mc, screen(), origin, new double[] { mc.getWindow().getGuiScaledWidth() - 132, 100 });
            }, RelicsFixture::ready, () -> {
                var target = RelicsFixture.center();
                check("relics-drag-release", RelicsFixture.released() && Math.hypot(target[0] - origin[0], target[1] - origin[1]) > 10);
                capture("relics-dragged");
            }, 9);
            add("relics-pick", () -> click(slot(RelicsFixture.SOURCE), 0), () -> carried() == 7, () -> {}, 6);
            add("relics-deposit", () -> click(RelicsFixture.center(), 0),
                () -> RelicsFixture.ready() && noCursor() && RelicsFixture.conserved(mc.player, 7), () -> {
                    point(slot(RelicsFixture.SOURCE));
                    capture("relics-filled");
                }, 12);
            verify("deposited", 7);
            add("relics-hover", () -> point(RelicsFixture.icon()), RelicsFixture::hovered, () -> capture("relics-hovered"), 8);
            add("relics-withdraw", () -> click(RelicsFixture.icon(), 0),
                () -> carried() == 7 && RelicsFixture.stored(mc.player, 0), () -> {}, 6);
            add("relics-restore", () -> click(slot(RelicsFixture.SOURCE), 0),
                () -> noCursor() && RelicsFixture.conserved(mc.player, 0), () -> {}, 6);
            verify("withdrawn", 0);
            add("relics-quick", () -> {
                setNativeViewShift(true);
                try { click(slot(RelicsFixture.SOURCE), 0); }
                finally { setNativeViewShift(false); }
            }, () -> RelicsFixture.ready() && noCursor() && RelicsFixture.conserved(mc.player, 7), () -> {}, 8);
            verify("quick", 7);
            add("relics-cancel", () -> {
                dispatchMovementKey("KEY_ESCAPE", "PRESS");
                dispatchMovementKey("KEY_ESCAPE", "RELEASE");
            }, RelicsFixture::clear, () -> check("relics-cancelled", field(bridge, "mirror") == null && handle.isOpen()
                && nativeScreen() == screen() && noCursor()), 8);
            add("relics-reopen", () -> click(slot(RelicsFixture.BAG), 1), RelicsFixture::ready, () -> {}, 12);
            add("relics-exit", InWorldGameplayHarness::closeWindows,
                () -> nativeScreen() == null && RelicsFixture.clear(), () -> check("relics-clean",
                    field(bridge, "mirror") == null && noCursor() && sessions().isEmpty()
                        && mc.player.containerMenu == mc.player.inventoryMenu && handle.playerSlotAt(0, 0) == -1), 7);
            verify("final", 7);
            astralDrops();
            distribution();
        }
    }

    private static final class TransmogProbe {
        private static void head() {
            var point = slotPoint(0, 5, windowKind("CHARACTER"));
            clickAt(point[0], point[1]);
        }

        private static void verify(String name, boolean created, boolean returned) {
            add("transmog-" + name + "-sync", () -> server(() -> TransmogFixture.state(serverMenu(), player(), created, returned)),
                InWorldGameplayHarness::taskDone, () -> check("transmog-" + name + "-server", Boolean.TRUE.equals(task.join())), 4);
        }

        private static int gold(Path path, int width, int x, int y, int size) throws java.io.IOException {
            var image = javax.imageio.ImageIO.read(path.toFile());
            double scale = (double) image.getWidth() / width;
            int pixels = 0;
            for (int py = (int) (y * scale); py < (int) ((y + size) * scale); py++) {
                for (int px = (int) (x * scale); px < (int) ((x + size) * scale); px++) {
                    int color = image.getRGB(px, py);
                    int red = color >> 16 & 255, green = color >> 8 & 255, blue = color & 255;
                    if (red >= 125 && green >= 85 && red > blue + 50 && green > blue + 30) pixels++;
                }
            }
            return pixels;
        }

        private static int model(String axis) {
            return (int) call(screen(), "characterContent" + axis, windowKind("CHARACTER"))
                + number(InventoryDesktopScreen.class, "CHARACTER_MODEL_" + axis);
        }

        private static void compareGold(String name) {
            int width = mc.getWindow().getGuiScaledWidth();
            int x = model("X"), y = model("Y");
            var head = slotPoint(0, 5, windowKind("CHARACTER"));
            int sx = (int) head[0] - 8, sy = (int) head[1] - 8;
            CAPTURE_CHECKS.put(name, path -> {
                try {
                    var off = path.resolveSibling("transmog-off.png");
                    var world = path.resolveSibling("transmog-world.png");
                    int modelOff = gold(off, width, x, y, 50);
                    int modelWorld = gold(world, width, x, y, 50);
                    int iconWorld = gold(world, width, sx, sy, 16);
                    int iconEverywhere = gold(path, width, sx, sy, 16);
                    record("transmog-model-change", modelWorld > modelOff + 50 && iconEverywhere > iconWorld + 30
                        ? "PASS" : "FAIL", "Golden pixels on model off/world " + modelOff + "/" + modelWorld
                            + " and head slot world/everywhere " + iconWorld + "/" + iconEverywhere);
                } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
            });
        }

        static void schedule() {
            addContainer("transmog-table", "transmog:transmogrification_table", 0);
            var close = STEPS.removeLast();
            add("transmog-ready", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
                server(() -> {
                    TransmogFixture.seed(player());
                    serverMenu().broadcastFullState();
                    return null;
                });
            }, () -> taskDone() && mc.player.getInventory().getItem(11).is(Items.AMETHYST_SHARD), () -> {
                check("transmog-registered", field(activeWindow, "apiDefinition") != null
                    && currentSession().menu().getType() == registryValue("MENU", "transmog:transmog"));
                check("transmog-owner", windowKind("INVENTORY") != null && activeWindow != windowKind("INVENTORY"));
                var output = currentSession().menu().getSlot(3);
                check("transmog-output-slot", output.index == 3 && !output.mayPlace(new ItemStack(Items.DIAMOND_HELMET))
                    && output.getClass().getSimpleName().equals("TransmogResult"));
            }, 8);
            for (int index : List.of(0, 1, 2)) {
                add("transmog-grab-" + index, () -> pickPlayer(index + 9), () -> carried() == 1, () -> {}, 5);
                add("transmog-insert-" + index, () -> clickSlot(index, left()), () -> carried() == 0, () -> {}, 6);
            }
            add("transmog-output-ready", () -> {}, () -> TransmogFixture.state(currentSession().menu(), mc.player, false, false),
                () -> capture("transmog-preview"), 8);
            verify("preview", false, false);
            for (int index : List.of(3, 1)) {
                add("transmog-grab-table-" + index, () -> clickSlot(index, left()), () -> carried() == 1, () -> {}, 5);
                add("transmog-park-" + index, () -> pickPlayer(index == 3 ? 9 : 10),
                    () -> carried() == 0 && TransmogFixture.state(currentSession().menu(), mc.player, true, index == 1),
                    () -> { if (index == 3) capture("transmog-used"); }, 7);
                verify(index == 3 ? "output" : "return", true, index == 1);
            }
            STEPS.addLast(close);
            add("transmog-character", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
                InventoryDesktopScreen.openOrToggleCharacter(mc);
            }, () -> windowKind("CHARACTER") != null && windowKind("INVENTORY") != null, () -> {}, 8);
            add("transmog-helmet", () -> pickPlayer(9), () -> carried() == 1, () -> {}, 5);
            add("transmog-equip", TransmogProbe::head, () -> carried() == 0 && TransmogFixture.equipped(mc.player, true), () -> {}, 6);
            add("transmog-equip-sync", () -> server(() -> TransmogFixture.equipped(player(), true)), InWorldGameplayHarness::taskDone,
                () -> check("transmog-equipped-server", Boolean.TRUE.equals(task.join())), 3);
            for (String mode : List.of("OFF", "IN_WORLD", "EVERYWHERE")) {
                String name = "transmog-" + (mode.equals("IN_WORLD") ? "world" : mode.toLowerCase(Locale.ROOT));
                add(name, () -> {
                    TransmogFixture.mode(mode);
                    hudPointerAt(model("X") + 25, model("Y") + 27);
                }, () -> TransmogFixture.equipped(mc.player, true), () -> {
                    if (mode.equals("EVERYWHERE")) compareGold(name);
                    capture(name);
                }, 11);
            }
            add("transmog-remove", TransmogProbe::head, () -> carried() == 1, () -> {}, 5);
            add("transmog-restore", () -> pickPlayer(9), () -> carried() == 0 && TransmogFixture.equipped(mc.player, false), () -> {}, 6);
            add("transmog-recover", () -> server(() -> TransmogFixture.equipped(player(), false)), InWorldGameplayHarness::taskDone,
                () -> check("transmog-recovered", Boolean.TRUE.equals(task.join())), 3);
            add("transmog-closed", () -> {
                TransmogFixture.mode("IN_WORLD");
                closeWindows();
            }, () -> nativeScreen() == null && carried() == 0 && sessions().isEmpty(), () -> {}, 6);
        }
    }

    private static final class TooltipsProbe {
        private static DesktopWindowContext<?, ?> context() {
            return (DesktopWindowContext<?, ?>) call(screen(), "apiContext", windowKind("CREATIVE"), null, 0, 0);
        }

        private static int color(Path path, int color) throws java.io.IOException {
            return color(path, color, color == 0x5555ff ? 0 : color == 0xaa00aa ? 10 : 20, color == 0x5555ff ? 19 : 9);
        }

        private static int color(Path path, int color, int offset, int height) throws java.io.IOException {
            // The 1.21.1 font shader shades full-bright glyphs by 252/255. Count only
            // these exact two renderings in the text rows, never gray slot bevels elsewhere.
            int shaded = color == 0x5555ff ? 0x5454fc : color == 0xaa00aa ? 0xa800a8 : 0x545454;
            var image = javax.imageio.ImageIO.read(path.toFile());
            var window = windowKind("CREATIVE");
            int x0 = (int) call(screen(), "creativePanelX", window) + 24;
            int y0 = (int) call(screen(), "creativePanelY", window) + 12 + offset;
            double scale = image.getWidth() / (double) mc.getWindow().getGuiScaledWidth();
            int total = 0;
            for (int y = (int) (y0 * scale); y < (y0 + height) * scale; y++)
                for (int x = (int) (x0 * scale); x < (x0 + 88) * scale; x++) {
                    int pixel = image.getRGB(x, y) & 0xffffff;
                    if (pixel == color || pixel == shaded) total++;
                }
            return total;
        }

        private static void hover(String mode) {
            var owner = windowKind("CREATIVE");
            org.siu.fixture.TooltipFixture.mode(mc, mode);
            int x = (int) call(screen(), "creativePanelX", owner) + 12;
            int y = (int) call(screen(), "creativePanelY", owner) + 12;
            var api = context();
            var hit = api.creativeItemAt(x, y);
            if (hit == null || hit.tab() != call(screen(), "selectedCreativeTab", owner))
                throw new IllegalStateException("No matching creative catalog hit");
            if (mode.equals("search")) {
                var original = hit.stack().copy();
                hit.stack().setCount(0);
                check("tooltips-snapshot", ItemStack.matches(original, api.creativeItemAt(x, y).stack()));
                check("tooltips-no-hit", api.creativeItemAt(api.windowX() + 1, api.windowY() + 1) == null);
            }
            hudPointerAt(x, y);
        }

        static void schedule() {
            add("tooltips-creative", () -> server(() -> { command("gamemode creative @a"); return null; }),
                () -> taskDone() && infiniteItems(), () -> {}, 8);
            add("tooltips-open", () -> InventoryDesktopScreen.openOrToggleCreative(mc),
                () -> windowKind("CREATIVE") != null, () ->
                    check("tooltips-bound", ((List<?>) field(windowKind("CREATIVE"), "builtinAttachments")).stream()
                        .filter(a -> a.getClass().getSimpleName().equals("AdvancedTooltips")).count() == 1), 10);
            for (String mode : org.siu.fixture.TooltipFixture.MODES) {
                if (mode.equals("search")) addCreativeTabCheck("Search");
                String name = "tooltips-" + mode;
                add(name, () -> hover(mode), () -> true, () -> {
                    if (mode.equals("jade")) CAPTURE_CHECKS.put(name, path -> {
                        try {
                            int before = color(path.resolveSibling("tooltips-category.png"), 0x5555ff, 0, 9);
                            int after = color(path, 0x5555ff, 0, 9);
                            record("tooltips-jade-category", after > before + 220 ? "PASS" : "FAIL",
                                "Jade glyph pixels off " + before + " on " + after);
                        } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
                    });
                    if (mode.equals("jade-advanced")) CAPTURE_CHECKS.put(name, path -> {
                        try {
                            boolean modern = !VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
                            int beforeId = color(path, 0x5555ff, 20, 9);
                            int afterId = color(path, 0x5555ff, 30, 9);
                            int identifier = color(path, 0x555555, modern ? 30 : 20, 9);
                            record("tooltips-jade-search", (modern ? beforeId > 220 : beforeId == 0)
                                    && afterId == 0 && identifier > 300 ? "PASS" : "FAIL",
                                "Blue and identifier glyph pixels by search row " + beforeId + "/" + afterId + "/" + identifier);
                        } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
                    });
                    if (mode.equals("hidden")) CAPTURE_CHECKS.put(name, path -> {
                        try {
                            int shown = color(path.resolveSibling("tooltips-search.png"), 0x5555ff);
                            int hidden = color(path, 0x5555ff);
                            record("tooltips-tab-color", shown > hidden + 400 ? "PASS" : "FAIL",
                                "Blue tab glyph pixels visible " + shown + " hidden " + hidden);
                        } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
                    });
                    if (mode.equals("advanced")) CAPTURE_CHECKS.put(name, path -> {
                        try {
                            int before = color(path.resolveSibling("tooltips-search.png"), 0x555555);
                            int advanced = color(path, 0x555555);
                            record("tooltips-advanced-visible", advanced > before + 300 ? "PASS" : "FAIL",
                                "Dark gray identifier glyph pixels normal " + before + " advanced " + advanced);
                        } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
                    });
                    capture(name);
                }, 12);
            }
            add("tooltips-reset", () -> {
                org.siu.fixture.TooltipFixture.mode(mc, "reset");
                closeWindows();
                server(() -> { command("gamemode survival @a"); return null; });
            }, () -> taskDone() && !infiniteItems() && nativeScreen() == null, () ->
                check("tooltips-clean", carried() == 0 && mc.player.inventoryMenu.getCarried().isEmpty()), 8);
        }
    }

    private static final class PatchouliProbe {
        private static final Class<?> BUTTON = ClassFor("vazkii.patchouli.client.gui.GuiButtonInventoryBook");
        private static final Class<?> GUIDE = ClassFor("vazkii.patchouli.client.book.gui.GuiBook");
        private static final Class<?> PANEL = ClassFor("com.salts_inventory_update.compat.nativewindows.PatchouliButton");
        private Object retained;

        private static Object widget() {
            var owner = windowKind("INVENTORY");
            if (owner == null) return null;
            var attached = ((List<?>) field(owner, "builtinAttachments")).stream().filter(PANEL::isInstance).toList();
            return attached.size() == 1 ? field(attached.get(0), "widget") : null;
        }

        private static int center(String axis) { return (int) call(widget(), "get" + axis) + 10; }
        private static boolean ready() { return BUTTON.isInstance(widget()); }
        private static void point() { hudPointerAt(center("X"), center("Y")); }

        private void returnToInventory(String name) {
            add(name + "-exit", () -> call(nativeScreen(), "onClose"), () -> !GUIDE.isInstance(nativeScreen()), () -> {}, 8);
            add(name + "-reopen", () -> {
                if (nativeScreen() == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> nativeScreen() == screen() && ready(), () ->
                check(name + "-return", windowKind("INVENTORY") == retained && carried() == 0), 8);
        }

        void schedule() {
            add("patchouli-ready", () -> InventoryDesktopScreen.openOrToggleInventory(mc), PatchouliProbe::ready, () -> {
                retained = windowKind("INVENTORY");
                check("patchouli-button", center("Y") + 10 <= number(retained, "y") && center("Y") >= 10
                    && (int) call(widget(), "getWidth") == 20 && (int) call(widget(), "getHeight") == 20);
                capture("patchouli-inventory");
            }, 12);
            add("patchouli-point", PatchouliProbe::point, () -> true, () -> capture("patchouli-hover"), 9);
            add("patchouli-seed", () -> {
                var book = ((ItemStack) call(call(widget(), "getBook"), "getBookItem")).copy();
                server(() -> {
                    player().getInventory().setItem(0, book);
                    player().getInventory().setItem(9, new ItemStack(Items.CRAFTING_TABLE));
                    player().inventoryMenu.broadcastChanges();
                    return null;
                });
            }, () -> taskDone() && mc.player.getInventory().getItem(9).is(Items.CRAFTING_TABLE)
                    && !mc.player.getInventory().getItem(0).isEmpty(), () -> {}, 8);
            add("patchouli-grab", () -> pickPlayer(9), () -> carried() == 1, () -> {}, 4);
            add("patchouli-block", () -> clickAt(center("X"), center("Y")), () -> nativeScreen() == screen(), () -> {
                check("patchouli-deny-cursor", carried() == 1);
                pickPlayer(9);
            }, 6);
            add("patchouli-restore", () -> {}, () -> carried() == 0, () -> {}, 5);
            add("patchouli-open", () -> mouse("mouseClicked", center("X"), center("Y"), left(), 0, 0),
                () -> GUIDE.isInstance(nativeScreen()), () -> capture("patchouli-book"), 10);
            returnToInventory("patchouli");
            add("patchouli-hover-slot", () -> {
                var point = slotPoint(0, 9, retained);
                hudPointerAt(point[0], point[1]);
            }, () -> true, () -> capture("patchouli-tooltip"), 10);
            add("patchouli-hold", () -> setNativeViewShift(true), () -> GUIDE.isInstance(nativeScreen()), () -> {
                setNativeViewShift(false);
                check("patchouli-lookup", nativeScreen().getClass().getSimpleName().equals("GuiBookEntry"));
                capture("patchouli-entry");
            }, 15);
            add("patchouli-release", () -> setNativeViewShift(false), () -> true, () ->
                check("patchouli-key-release", !syntheticShiftHeld()), 3);
            returnToInventory("patchouli-entry");
            add("patchouli-authority", () -> server(() -> player().inventoryMenu.getCarried().isEmpty()
                    && player().getInventory().getItem(9).is(Items.CRAFTING_TABLE)
                    && player().getInventory().getItem(9).getCount() == 1 && !player().getInventory().getItem(0).isEmpty()),
                InWorldGameplayHarness::taskDone, () -> check("patchouli-item-conservation", Boolean.TRUE.equals(task.join())), 4);
            add("patchouli-close", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 6);
        }
    }

    private static final class OverlayProbe {
        private static Object browser() { return windowKind("JEI"); }
        private static com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSearchOverlay overlay() {
            return (com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserSearchOverlay) field(screen(), "searchOverlay");
        }
        private static boolean nativeMode() {
            return (boolean) call(field(ClassFor("at.ridgo8.moreoverlays.itemsearch.GuiRenderer"), "INSTANCE"), "isEnabled");
        }
        private static void searchClick() {
            double x = (int) call(screen(), "jeiSearchX", browser()) + 5;
            double y = (int) call(screen(), "jeiSearchY", browser()) + 5;
            hudPointerAt(x, y);
            clickAt(x, y);
        }
        private static void setQuery(String text) { call(screen(), "setJeiSearchText", browser(), text); }
        private static int color(int index) { return overlay().slotColor(mc.player.getInventory().getItem(index)); }
        private static int brightness(java.awt.image.BufferedImage image, int width, double[] center) {
            double scale = image.getWidth() / (double) width;
            int light = 0;
            for (int x = -4; x < 4; x++) for (int y = -4; y < 4; y++) {
                int rgb = image.getRGB((int) ((center[0] + x + .5) * scale), (int) ((center[1] + y + .5) * scale));
                light += (rgb >> 16 & 255) + (rgb >> 8 & 255) + (rgb & 255);
            }
            return light;
        }
        private static void captureFiltered() {
            int width = mc.getWindow().getGuiScaledWidth();
            var dirt = slotPoint(0, 9, windowKind("INVENTORY"));
            var table = slotPoint(0, 10, windowKind("INVENTORY"));
            CAPTURE_CHECKS.put("overlays-filter", path -> {
                try {
                    var before = javax.imageio.ImageIO.read(path.resolveSibling("overlays-empty.png").toFile());
                    var after = javax.imageio.ImageIO.read(path.toFile());
                    double dim = brightness(after, width, dirt) / (double) brightness(before, width, dirt);
                    double match = brightness(after, width, table) / (double) brightness(before, width, table);
                    record("overlays-model-tint", dim > .35 && dim < .65 && match > .95 && match < 1.05 ? "PASS" : "FAIL",
                        "Dirt and crafting table brightness ratios " + dim + " and " + match);
                } catch (java.io.IOException failure) {
                    throw new IllegalStateException("Cannot inspect overlay framebuffer", failure);
                }
            });
            capture("overlays-filter");
        }
        private static void open(String prefix) {
            add(prefix + "-browser", () -> InventoryDesktopScreen.openOrToggleJei(mc),
                () -> browser() != null && overlay() != null && !"".equals(field(browser(), "jeiSelectedTabUid")), () -> {
                    setQuery("");
                    check(prefix + "-provider", !nativeMode() && overlay().frameColor() == 0);
                }, 14);
        }
        private static void schedule() {
            add("overlays-seed", () -> server(() -> {
                player().getInventory().setItem(9, new ItemStack(Items.DIRT, 3));
                player().getInventory().setItem(10, new ItemStack(Items.CRAFTING_TABLE));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(10).is(Items.CRAFTING_TABLE), () -> {}, 8);
            add("overlays-inventory", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind("INVENTORY") != null, () -> {}, 6);
            open("overlays");
            add("overlays-activate", () -> {
                searchClick();
                check("overlays-single", !nativeMode() && field(screen(), "editingJeiSearchWindow") == browser());
                searchClick();
            }, () -> overlay().frameColor() != 0, () -> {
                check("overlays-double", nativeMode() && overlay().frameColor() == 0xffffff00);
                check("overlays-unfiltered", color(9) == 0 && color(10) == 0 && color(11) == 0);
                capture("overlays-empty");
            }, 10);
            add("overlays-type", () -> {
                for (char ch : "crafting table".toCharArray()) {
                    if (VersionInfo.MINECRAFT_VERSION.equals("1.21.1")) call(screen(), "charTyped", ch, 0);
                    else call(screen(), "charTyped", construct(ClassFor("net.minecraft.client.input.CharacterEvent"), (int) ch));
                }
            }, () -> color(9) != 0 && color(10) == 0, () -> {
                check("overlays-typed", "crafting table".equals(com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge
                    .access().filterText()) && color(11) == color(9));
                captureFiltered();
            }, 15);
            add("overlays-grab", () -> pickPlayer(9), () -> carried() == 3, () -> {
                check("overlays-pick", nativeMode() && color(9) != 0);
                pickPlayer(9);
            }, 6);
            add("overlays-reset", () -> { searchClick(); searchClick(); },
                () -> !nativeMode() && overlay().frameColor() == 0 && carried() == 0, () -> {
                    check("overlays-native-mode", color(9) == 0 && color(10) == 0);
                    capture("overlays-off");
                }, 8);
            add("overlays-query", () -> { searchClick(); searchClick(); setQuery("dirt"); },
                () -> color(9) == 0 && color(10) != 0, () -> {
                    check("overlays-change", nativeMode() && color(11) == color(10));
                    capture("overlays-new-query");
                }, 10);
            add("overlays-blank", () -> setQuery(""), () -> color(9) == 0 && color(10) == 0, () ->
                check("overlays-clear", nativeMode() && overlay().frameColor() != 0), 6);
            add("overlays-hide", () -> InventoryDesktopScreen.openOrToggleJei(mc), () -> browser() == null && overlay() == null,
                () -> check("overlays-close", !nativeMode() && windowKind("INVENTORY") != null), 6);
            addContainer("overlays-storage", "minecraft:chest", 0);
            var close = STEPS.removeLast();
            open("overlays-chest");
            add("overlays-container", () -> { searchClick(); searchClick(); setQuery("crafting table"); },
                () -> overlay().slotColor(activeSession.menu().getSlot(0).getItem()) != 0, () -> {
                    check("overlays-storage", nativeMode() && activeSession.menu().getSlot(0).getItem().is(Items.DIRT));
                    capture("overlays-chest");
                }, 10);
            STEPS.addLast(close);
        }
    }

    private static final class FuelProbe {
        private static void schedule() {
            for (String type : List.of("furnace", "smoker", "blast_furnace")) {
                String label = "fuel-" + type;
                addContainer(label, "minecraft:" + type, 0);
                var close = STEPS.removeLast();
                add(label + "-inventory", () -> {
                    if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
                }, () -> windowKind("INVENTORY") != null, () -> {
                    check(label + "-api", field(activeWindow, "apiDefinition") != null);
                    call(screen(), "setFocusedWindow", activeWindow);
                }, 6);
                if (type.equals("furnace")) {
                    // This fixture appends only oak logs to forced_fuels. Both logs can also smelt into charcoal.
                    transfer("fuel-forced", Items.OAK_LOG, Items.AIR, 0, 1);
                    transfer("fuel-normal", Items.BIRCH_LOG, Items.AIR, 0, 0);
                    transfer("fuel-full", Items.OAK_LOG, Items.OAK_LOG, 64, 0);
                    transfer("fuel-other", Items.OAK_LOG, Items.CHARCOAL, 5, 0);
                } else transfer(label + "-coal", Items.COAL, Items.AIR, 0, 1);
                STEPS.addLast(close);
            }
        }

        private static void transfer(String name, net.minecraft.world.item.Item source, net.minecraft.world.item.Item fuel,
                                     int count, int target) {
            add(name + "-seed", () -> server(() -> {
                var menu = serverMenu();
                menu.getSlot(0).set(ItemStack.EMPTY);
                menu.getSlot(1).set(count == 0 ? ItemStack.EMPTY : new ItemStack(fuel, count));
                // Block cooking so an active tick cannot consume the fuel under observation.
                menu.getSlot(2).set(new ItemStack(Items.DIRT));
                player().getInventory().setItem(9, new ItemStack(source, 3));
                menu.broadcastChanges();
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && mc.player.getInventory().getItem(9).is(source)
                && activeSession.menu().getSlot(1).getItem().getCount() == count
                && activeSession.menu().getSlot(0).getItem().isEmpty(), () -> {}, 6);
            add(name + "-shift", () -> {
                setNativeViewShift(true);
                try { pickPlayer(9); }
                finally { setNativeViewShift(false); }
            }, () -> mc.player.getInventory().getItem(9).isEmpty() && activeSession.menu().getSlot(target).getItem().is(source),
                () -> capture(name), 7);
            add(name + "-verify", () -> server(() -> {
                var menu = serverMenu();
                var destination = menu.getSlot(target).getItem();
                var other = menu.getSlot(1 - target).getItem();
                return player().getInventory().getItem(9).isEmpty() && player().inventoryMenu.getCarried().isEmpty()
                    && destination.is(source) && destination.getCount() == 3 && menu.getSlot(2).getItem().is(Items.DIRT)
                    && (count == 0 ? other.isEmpty() : other.is(fuel) && other.getCount() == count);
            }), InWorldGameplayHarness::taskDone,
                () -> check(name + "-server", Boolean.TRUE.equals(task.join()) && carried() == 0), 5);
        }
    }

    private static final class MahouProbe {
        private static net.minecraft.world.item.Item item(String id) {
            return (net.minecraft.world.item.Item) registryValue("ITEM", id);
        }
        private static boolean locked(net.minecraft.world.entity.player.Player player, boolean main) {
            return main ? com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player)
                        : com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(player);
        }
        private static void inventoryCell(int slot) {
            var point = slotPoint(0, slot, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }
        private static void open(String label, boolean main) {
            var hand = main ? net.minecraft.world.InteractionHand.MAIN_HAND : net.minecraft.world.InteractionHand.OFF_HAND;
            add(label + "-sneak", () -> mc.options.keyShift.setDown(true), () -> mc.player.isCrouching(), () -> {}, 6);
            add(label + "-use", () -> mc.gameMode.useItem(mc.player, hand), () -> sessions().size() == 1, () -> {
                mc.options.keyShift.setDown(false);
                activeSession = sessions().get(0);
                activeWindow = windowSession(activeSession.sessionId());
                if (activeWindow == null || field(activeWindow, "apiDefinition") == null
                        || currentSession().menu().getType() != registryValue("MENU", MahouFixture.MENU))
                    throw new IllegalStateException("Expected hosted Mystic Code in " + label);
            }, 10);
            add(label + "-owner", () -> server(() -> locked(player(), main)), InWorldGameplayHarness::taskDone, () -> {
                check(label + "-locked", Boolean.TRUE.equals(task.join()) && locked(mc.player, main));
                if (!label.equals("mahou-reopen")) capture(label);
            }, 6);
        }
        static void schedule() {
            add("mahou-seed", () -> server(() -> {
                MahouFixture.seed(player(), MahouProbe::item);
                for (var effect : MahouFixture.EFFECTS) command(effect);
                return null;
            }), () -> taskDone() && MahouFixture.effects(mc.player)
                && mc.player.getMainHandItem().is(item(MahouFixture.CODE)), () -> {}, 10);
            add("mahou-character", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> {
                    var effects = com.salts_inventory_update.platform.InventoryEffects.sorted(mc.player.getActiveEffects());
                    check("mahou-hidden", MahouFixture.effects(mc.player)
                        && effects.stream().anyMatch(e -> e.getDescriptionId().equals("effect.minecraft.speed"))
                        && effects.stream().noneMatch(e -> e.getDescriptionId().equals("effect.mahoutsukai.ba_cooldown")));
                    capture("mahou-effects");
                }, 10);
            add("mahou-close-character", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 6);
            open("mahou-code", true);
            add("mahou-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {
                var a = slotPoint(0);
                var b = slotPoint(1);
                var d = slotPoint(2);
                check("mahou-layout", a[1] == b[1] && b[1] == d[1] && b[0] - a[0] == 36 && d[0] - b[0] == 36);
                check("mahou-source", locked(mc.player, true) && !locked(mc.player, false));
            }, 8);
            add("mahou-dirt", () -> inventoryCell(9), () -> carried() == 3, () -> {}, 7);
            add("mahou-reject", () -> clickSlot(0, left()), () -> !DesktopContainerClient.hasPendingSlotMutations(),
                () -> check("mahou-invalid", carried() == 3 && !currentSession().menu().getSlot(0).hasItem()), 6);
            add("mahou-put", () -> inventoryCell(9), () -> carried() == 0, () -> {}, 6);
            add("mahou-take", () -> inventoryCell(10), () -> carried() == 1, () -> {}, 6);
            add("mahou-insert", () -> clickSlot(2, left()), () -> carried() == 0 && !DesktopContainerClient.hasPendingSlotMutations()
                && MahouFixture.balanced(currentSession().menu(), mc.player, item(MahouFixture.SCROLL), true),
                () -> capture("mahou-scroll"), 10);
            add("mahou-authority", () -> server(() -> locked(player(), true) && player().inventoryMenu.getCarried().isEmpty()
                && MahouFixture.balanced(serverMenu(), player(), item(MahouFixture.SCROLL), true)),
                InWorldGameplayHarness::taskDone, () -> check("mahou-conservation", Boolean.TRUE.equals(task.join())), 5);
            add("mahou-close-code", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 8);
            add("mahou-unlock", () -> server(() -> !locked(player(), true)), InWorldGameplayHarness::taskDone,
                () -> check("mahou-release", Boolean.TRUE.equals(task.join()) && !locked(mc.player, true)), 5);
            open("mahou-reopen", true);
            add("mahou-saved", () -> server(() -> MahouFixture.balanced(serverMenu(), player(), item(MahouFixture.SCROLL), true)),
                InWorldGameplayHarness::taskDone, () -> check("mahou-persistence", Boolean.TRUE.equals(task.join())
                    && MahouFixture.balanced(currentSession().menu(), mc.player, item(MahouFixture.SCROLL), true)), 5);
            add("mahou-close-again", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 6);
            add("mahou-equip", () -> server(() -> {
                player().getInventory().setItem(11, player().getMainHandItem());
                player().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                player().setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(item(MahouFixture.SPECIAL)));
                player().inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && mc.player.getOffhandItem().is(item(MahouFixture.SPECIAL)), () -> {}, 8);
            open("mahou-offhand", false);
            add("mahou-offhand-confirm", () -> {}, () -> locked(mc.player, false),
                () -> check("mahou-offhand-lock", !locked(mc.player, true) && !currentSession().menu().getSlot(2).hasItem()), 7);
            add("mahou-replace", () -> server(() -> {
                player().setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(item(MahouFixture.SPECIAL)));
                player().inventoryMenu.broadcastFullState();
                return null;
            }), () -> taskDone() && sessions().isEmpty(), () -> check("mahou-replacement",
                !locked(mc.player, false) && mc.player.getOffhandItem().is(item(MahouFixture.SPECIAL))), 10);
            add("mahou-end", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 5);
        }
    }

    private static void starlightChecks(StarlightFixture fixture) {
        var label = fixture.label;
        add(label + "-cells", () -> {}, () -> currentSession().menu().getSlot(fixture.cell).hasItem(), () -> {
            var session = currentSession();
            check(label + "-route", session.menu().getType() == registryValue("MENU", fixture.menu)
                && field(activeWindow, "apiDefinition") != null);
            for (int i = 0; i < fixture.owned; i++) {
                var point = slotPoint(i);
                var hit = call(screen(), "slotAt", point[0], point[1]);
                if (hit == null || (int) call(hit, "sessionId") != session.sessionId() || (int) call(hit, "slotId") != i)
                    throw new IllegalStateException(label + " lost native slot " + i);
            }
            check(label + "-all-slots", session.menu().slots.size() == fixture.owned + 36);
        }, 8);
        if (fixture == StarlightFixture.CRATE) {
            add("crate-open", () -> server(() -> StarlightFixture.openers(serverLevel(), origin)),
                InWorldGameplayHarness::taskDone, () -> check("starlight-crate-recount", task.join().equals(1)), 6);
        }
        for (boolean held : new boolean[] {true, false}) {
            String action = label + (held ? "-pickup" : "-return");
            add(action, () -> clickSlot(fixture.cell, left()), () -> carried() == (held ? 7 : 0)
                && !DesktopContainerClient.hasPendingSlotMutations(), () -> {}, 7);
            add(action + "-server", () -> server(() -> {
                fixture.check(serverMenu(), player().inventoryMenu.getCarried(), held);
                return true;
            }), InWorldGameplayHarness::taskDone, () -> check(action + "-balance", Boolean.TRUE.equals(task.join())), 4);
        }
    }

    private static final class CategoriesProbe {
        private final boolean starlight = VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
        private List<ItemStack> original;
        private int sectionSize;

        private Object owner() { return windowKind("CREATIVE"); }
        private DesktopWindowContext<?, ?> context() {
            return (DesktopWindowContext<?, ?>) call(screen(), "apiContext", owner(), null, 0, 0);
        }
        private DesktopCreativeGrid grid() { return context().creativeGrid(); }
        private int x() { return number(owner(), "x") - 12; }
        private int y(int offset) { return number(owner(), "y") + offset; }
        private int panelOffset() {
            var type = ClassFor("com.salts_inventory_update.compat.nativewindows.FurnitureFilters");
            var panels = ((List<?>) field(owner(), "builtinAttachments")).stream().filter(type::isInstance).toList();
            if (panels.size() != 1) throw new IllegalStateException("Furniture filter count " + panels.size());
            return number(panels.get(0), "offset");
        }
        private void click(int y, boolean shift) {
            hudPointerAt(x(), y(y));
            setNativeViewShift(shift);
            try { clickAt(x(), y(y)); }
            finally { setNativeViewShift(false); }
        }
        private Collection<?> items() { return (Collection<?>) call(screen(), "creativeVisibleItems", owner()); }
        private boolean matches() {
            var display = grid().tab().getDisplayItems();
            return List.copyOf(display).equals(original)
                && items().stream().map(stack -> ((ItemStack) stack).getItem()).toList().equals(CreativeCategoriesFixture.expected());
        }
        private boolean enabled(Integer... indexes) { return CreativeCategoriesFixture.enabled().equals(Set.of(indexes)); }
        private void furniture() { selectCreativeCategory(CreativeCategoriesFixture.FURNITURE); }

        void schedule() {
            add("categories-creative", () -> server(() -> { command("gamemode creative @a"); return null; }),
                () -> taskDone() && infiniteItems(), () -> {}, 8);
            add("categories-open", () -> InventoryDesktopScreen.openOrToggleCreative(mc),
                () -> owner() != null, () -> {}, 10);
            add("categories-furniture", this::furniture,
                () -> grid() != null && grid().tab() == CreativeCategoriesFixture.tab(CreativeCategoriesFixture.FURNITURE),
                () -> {
                    original = List.copyOf(grid().tab().getDisplayItems());
                    check("categories-initial", panelOffset() == 0 && CreativeCategoriesFixture.enabled().size() > 4
                        && matches() && grid().maxScrollRow() > 0);
                    capture("categories-all");
                }, 10);
            add("categories-scroll-grid", () -> scroll(grid().x() + 8, grid().y() + 8, -1), () -> grid().firstRow() > 0,
                () -> check("categories-wheel-grid", panelOffset() == 0), 4);
            add("categories-select", () -> click(18, false), () -> enabled(0), () -> {
                check("categories-single", matches() && grid().firstRow() == 0 && !items().isEmpty());
                capture("categories-first");
            }, 10);
            add("categories-pick", () -> clickAt(grid().x() + 8, grid().y() + 8), () -> carried() == 1, () -> {
                var first = CreativeCategoriesFixture.expected().get(0);
                check("categories-picked", ((ItemStack) field(screen(), "sharedCarried")).is(first));
                clickAt(grid().x() + 8, grid().y() + 8);
            }, 4);
            add("categories-combine", () -> click(47, true), () -> enabled(0, 1), () -> {
                check("categories-combined", matches() && carried() == 0);
                capture("categories-multi");
            }, 8);
            add("categories-wheel", () -> scroll(x(), y(18), -1), () -> panelOffset() == 1, () -> {
                check("categories-wheel-panel", grid().firstRow() == 0 && enabled(0, 1) && matches());
                capture("categories-scrolled");
            }, 8);
            add("categories-previous", () -> click(-8, false), () -> panelOffset() == 0,
                () -> check("categories-prev", enabled(0, 1) && matches()), 4);
            add("categories-following", () -> click(131, false), () -> panelOffset() == 1,
                () -> check("categories-next", enabled(0, 1) && matches()), 4);
            add("categories-isolate", () -> click(18, false), () -> enabled(1), () -> {}, 4);
            add("categories-deselect", () -> click(18, true), this::enabled, () -> {
                check("categories-none", matches() && items().isEmpty() && grid().maxScrollRow() == 0
                    && context().creativeItemAt(grid().x() + 8, grid().y() + 8) == null);
                capture("categories-empty");
            }, 8);
            addCreativeTabCheck("Search");
            add("categories-find", () -> {
                var rect = call(screen(), "creativeSearchRect", owner());
                clickAt(number(rect, "x") + 5, number(rect, "y") + 4);
                CreativeInput.type(screen(), "crafting table", starlight);
                hudPointerAt(4, 4);
            }, () -> "crafting table".equals(field(owner(), "creativeSearch")), () -> {
                check("categories-search-clear", grid() == null && enabled() && carried() == 0);
                check("categories-search-result", items().stream().anyMatch(item -> ((ItemStack) item).is(Items.CRAFTING_TABLE)));
                capture("categories-search");
            }, 8);
            add("categories-return", this::furniture, () -> grid() != null && items().isEmpty(), () -> {
                check("categories-tab-return", enabled() && matches() && panelOffset() == 1);
                click(18, false);
            }, 8);
            add("categories-resource-reload", () -> task = (CompletableFuture<?>) call(mc, "reloadResourcePacks"),
                () -> taskDone() && overlay() == null, () -> {}, 15);
            add("categories-reopen", () -> {
                if (owner() == null) InventoryDesktopScreen.openOrToggleCreative(mc);
            }, () -> owner() != null, () -> {}, 8);
            add("categories-resume", this::furniture, () -> grid() != null && enabled(1), () -> {
                original = List.copyOf(grid().tab().getDisplayItems());
                check("categories-reload", matches() && !items().isEmpty());
            }, 6);
            if (starlight) {
                add("categories-star", () -> selectCreativeCategory(CreativeCategoriesFixture.STARLIGHT),
                    () -> grid() != null && grid().tab() == CreativeCategoriesFixture.tab(CreativeCategoriesFixture.STARLIGHT),
                    () -> {
                        sectionSize = items().size();
                        check("categories-starlight-default", CreativeCategoriesFixture.sections().size() > 1 && sectionSize > 0);
                        capture("categories-starlight");
                    }, 8);
                add("categories-first-section", () -> click(22, false),
                    () -> CreativeCategoriesFixture.sections().equals(Set.of(0)), () -> {
                        check("categories-starlight-selected", !items().isEmpty() && items().size() < sectionSize && grid().firstRow() == 0);
                        sectionSize = items().size();
                        capture("categories-section");
                    }, 8);
                add("categories-second-section", () -> click(50, true),
                    () -> CreativeCategoriesFixture.sections().equals(Set.of(0, 1)), () -> {
                        check("categories-starlight-shift", items().size() > sectionSize && enabled(1) && carried() == 0);
                        capture("categories-section-shift");
                    }, 8);
            }
            add("categories-survival", () -> {
                closeWindows();
                server(() -> { command("gamemode survival @a"); return null; });
            }, () -> taskDone() && !infiniteItems() && nativeScreen() == null,
                () -> check("categories-closed", mc.player.containerMenu == mc.player.inventoryMenu), 8);
        }
    }

    private static final class SectionsProbe {
        private static final Class<?> PANEL = ClassFor("com.salts_inventory_update.compat.nativewindows.FancySections");
        private boolean original;
        private int expandedSize, jump;

        private Object owner() { return windowKind("CREATIVE"); }
        private Object panel() {
            var panels = ((List<?>) field(owner(), "builtinAttachments")).stream().filter(PANEL::isInstance).toList();
            if (panels.size() != 1) throw new IllegalStateException("Creative section panel count " + panels.size());
            return panels.get(0);
        }
        private com.salts_inventory_update.api.client.desktop.DesktopCreativeGrid grid() {
            return ((DesktopWindowContext<?, ?>) call(screen(), "apiContext", owner(), null, 0, 0)).creativeGrid();
        }
        private int headers() { return ((List<?>) field(panel(), "headers")).size(); }
        private boolean displayed() { return number(panel(), "visible") > 0; }
        private int indexX() { return number(owner(), "x") - 14; }
        private int indexY(int row) { return number(owner(), "y") + 16 + row * 20; }
        private void indexClick(int row) {
            hudPointerAt(indexX(), indexY(row));
            clickAt(indexX(), indexY(row));
        }
        private void starcatcher() { selectCreativeCategory("starcatcher:starcatcher"); }
        private void collapse(int index, boolean shift) {
            var grid = grid();
            int x = grid.x() + 152;
            int y = grid.y() + 8 + 18 * (CreativeSectionsFixture.row(index) - grid.firstRow());
            hudPointerAt(x, y);
            setNativeViewShift(shift);
            try { clickAt(x, y); }
            finally { setNativeViewShift(false); }
        }
        private boolean group(boolean collapsed) {
            if (CreativeSectionsFixture.collapsed(0)) return false;
            for (int i = 1; i < headers(); i++) if (CreativeSectionsFixture.collapsed(i) != collapsed) return false;
            return true;
        }
        private void schedule() {
            add("sections-creative", () -> server(() -> { command("gamemode creative @a"); return null; }),
                () -> taskDone() && infiniteItems(), () -> {}, 8);
            add("sections-start", () -> InventoryDesktopScreen.openOrToggleCreative(mc),
                () -> owner() != null, () -> {
                    original = CreativeSectionsFixture.indexExpanded();
                    check("sections-open", grid() != null && headers() == 0);
                }, 10);
            add("sections-bin", () -> selectCreativeCategory("selling_bin:selling_bin"), () -> headers() == 3, () -> {
                check("sections-selling-tab", grid().tab() == CreativeSectionsFixture.tab("selling_bin") && displayed() == original);
                capture("sections-selling");
            }, 12);
            add("sections-fish", this::starcatcher, () -> headers() > 4, () -> {
                expandedSize = grid().tab().getDisplayItems().size();
                check("sections-animated-tab", grid().tab() == CreativeSectionsFixture.tab("starcatcher") &&
                    headers() == CreativeSectionsFixture.sections("starcatcher").size() && group(false));
                capture("sections-animated");
            }, 12);
            add("sections-noncollapsible", () -> collapse(0, false), () -> true, () ->
                check("sections-locked", group(false) && grid().tab().getDisplayItems().size() == expandedSize && carried() == 0), 5);
            add("sections-single-collapse", () -> collapse(1, false), () -> CreativeSectionsFixture.collapsed(1), () -> {
                check("sections-collapse", grid().tab().getDisplayItems().size() < expandedSize && !CreativeSectionsFixture.collapsed(2));
                capture("sections-collapsed");
            }, 10);
            add("sections-single-expand", () -> collapse(1, false), () -> group(false),
                () -> check("sections-expand", grid().tab().getDisplayItems().size() == expandedSize), 5);
            add("sections-group-collapse", () -> collapse(1, true), () -> group(true),
                () -> check("sections-all", grid().tab().getDisplayItems().size() < expandedSize && grid().firstRow() == 0), 6);
            add("sections-group-expand", () -> collapse(1, true), () -> group(false), () -> {
                check("sections-restore", grid().tab().getDisplayItems().size() == expandedSize);
                capture("sections-expanded");
            }, 8);
            add("sections-pick", () -> clickAt(grid().x() + 8, grid().y() + 26), () -> carried() == 1, () -> {
                var rod = grid().tab().getDisplayItems().stream().filter(stack -> !stack.isEmpty()).findFirst().orElseThrow();
                check("sections-item", ((ItemStack) field(screen(), "sharedCarried")).is(rod.getItem()));
                clickAt(grid().x() + 8, grid().y() + 26);
            }, 4);
            add("sections-switch", () -> indexClick(0), () -> displayed() != original, () -> {
                check("sections-index-toggle", CreativeSectionsFixture.indexExpanded() == displayed() && carried() == 0);
                if (!displayed()) indexClick(0);
            }, 6);
            add("sections-index-panel", () -> hudPointerAt(indexX(), indexY(2)), this::displayed,
                () -> capture("sections-index"), 10);
            add("sections-scroll", () -> scroll(indexX(), indexY(2), -1), () -> number(panel(), "offset") == 1,
                () -> check("sections-wheel", grid().firstRow() == 0 && number(panel(), "visible") < headers()), 5);
            add("sections-index-jump", () -> {
                int row = number(panel(), "visible");
                jump = Math.min(grid().maxScrollRow(), CreativeSectionsFixture.row(row));
                indexClick(row);
            }, () -> grid().firstRow() == jump, () -> {
                check("sections-jump-target", jump > 0 && carried() == 0);
                capture("sections-jump");
                if (original) indexClick(0);
            }, 10);
            add("sections-leave", () -> selectCreativeCategory("minecraft:building_blocks"), () -> headers() == 0, () ->
                check("sections-vanilla", !displayed() && ((List<?>) field(panel(), "panel")).isEmpty()), 5);
            add("sections-return", this::starcatcher, () -> headers() > 4, () -> {
                check("sections-persistence", displayed() != original && displayed() == CreativeSectionsFixture.indexExpanded());
                indexClick(0);
            }, 6);
            add("sections-reload", () -> task = (CompletableFuture<?>) call(mc, "reloadResourcePacks"),
                () -> taskDone() && overlay() == null, () -> {}, 15);
            add("sections-reopen", () -> {
                if (owner() == null) InventoryDesktopScreen.openOrToggleCreative(mc);
            }, () -> owner() != null, () -> {}, 8);
            add("sections-reselect", this::starcatcher, () -> headers() > 4, () ->
                check("sections-resource-reload", displayed() == original && grid().tab() == CreativeSectionsFixture.tab("starcatcher")
                    && grid().tab().getDisplayItems().size() == expandedSize && group(false)), 8);
            add("sections-survival", () -> {
                closeWindows();
                server(() -> { command("gamemode survival @a"); return null; });
            }, () -> taskDone() && !infiniteItems() && nativeScreen() == null, () -> {}, 8);
        }
    }

    private static final class RefoxedProbe {
        private static final Class<?> PANEL = ClassFor("com.salts_inventory_update.compat.nativewindows.RefoxedButton");
        private com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks.Lease lease;
        private int oldX, oldY, ownerX, ownerY;

        private Object owner() { return windowKind("INVENTORY"); }
        private Object panel(Object window) {
            var panels = ((List<?>) field(window, "builtinAttachments")).stream().filter(PANEL::isInstance).toList();
            if (panels.size() != 1) throw new IllegalStateException("ReFoxed attachment count " + panels.size());
            return panels.get(0);
        }
        private int coordinate(String axis) {
            var region = ((List<?>) field(panel(owner()), "area")).get(0);
            return number(owner(), axis) + (int) call(region, axis) + (axis.equals("x") ? 7 : 8);
        }
        private int x() { return coordinate("x"); }
        private int y() { return coordinate("y"); }
        private boolean visible() {
            return (boolean) field(panel(owner()), "visible") && x() + 7 <= mc.getWindow().getGuiScaledWidth()
                && y() + 8 <= mc.getWindow().getGuiScaledHeight() && call(screen(), "slotAt", (double) x(), (double) y()) == null;
        }
        private void click() { hudPointerAt(x(), y()); clickAt(x(), y()); }
        private int count(int slot) { return mc.player.inventoryMenu.getSlot(slot).getItem().getCount(); }
        private boolean sorted(net.minecraft.world.entity.player.Player player) {
            var menu = player.inventoryMenu;
            if (!menu.getCarried().isEmpty()) return false;
            for (int i = 9; i <= 44; i++) {
                var stack = menu.getSlot(i).getItem();
                if (i == 9) {
                    if (!stack.is(Items.DIRT) || stack.getCount() != 8) return false;
                } else if (i == 12 || i == 36) {
                    if (!stack.is(Items.STONE) || stack.getCount() != (i == 12 ? 4 : 2)) return false;
                } else if (!stack.isEmpty()) return false;
            }
            return true;
        }
        private boolean seed() {
            var owner = player();
            var menu = owner.inventoryMenu;
            for (int i = 9; i <= 44; i++) menu.getSlot(i).set(ItemStack.EMPTY);
            menu.getSlot(12).set(new ItemStack(Items.STONE, 4));
            menu.getSlot(13).set(new ItemStack(Items.DIRT, 3));
            menu.getSlot(20).set(new ItemStack(Items.DIRT, 5));
            menu.getSlot(36).set(new ItemStack(Items.STONE, 2));
            menu.broadcastChanges();
            return true;
        }
        private boolean seeded() { return taskDone() && count(13) == 3 && count(20) == 5 && count(9) == 0; }
        private void verify(String method, Runnable action) {
            String name = "refoxed-" + method;
            add(name, action, () -> sorted(mc.player), () -> {}, 8);
            add(name + "-server", () -> server(() -> sorted(player())), InWorldGameplayHarness::taskDone,
                () -> check(name + "-synced", Boolean.TRUE.equals(task.join()) && sorted(mc.player) && carried() == 0), 5);
        }
        private int inChest(AbstractContainerMenu menu, net.minecraft.world.item.Item item) {
            return menu.slots.subList(0, 27).stream().map(Slot::getItem).filter(stack -> stack.is(item))
                .mapToInt(ItemStack::getCount).sum();
        }
        private boolean chestState(AbstractContainerMenu chest, AbstractContainerMenu player, int dirt, int gravel) {
            var stored = chest.slots.subList(0, 27).stream().map(Slot::getItem).mapToInt(ItemStack::getCount).sum();
            var carried = player.slots.subList(9, 45).stream().map(Slot::getItem).mapToInt(ItemStack::getCount).sum();
            return inChest(chest, Items.DIRT) == dirt && inChest(chest, Items.GRAVEL) == gravel
                && stored == dirt + gravel && stored + carried == 51
                && player.getSlot(12).getItem().is(Items.STONE) && player.getSlot(12).getItem().getCount() == 4
                && player.getSlot(36).getItem().is(Items.STONE) && player.getSlot(36).getItem().getCount() == 2
                && player.getCarried().isEmpty();
        }
        private void chestAction(int command, boolean shift) {
            var panel = panel(activeWindow);
            var buttons = (List<?>) field(panel, "area");
            var target = (DesktopWindowRegion) buttons.get(command - ((boolean) field(panel, "visible") ? 0 : 1));
            int x = number(activeWindow, "x") + target.x() + 7;
            int y = number(activeWindow, "y") + target.y() + 8;
            hudPointerAt(x, y);
            if (shift) setNativeViewShift(true);
            try { clickAt(x, y); }
            finally { if (shift) setNativeViewShift(false); }
        }
        private void transfer(String label, int command, boolean shift, int dirt, int gravel) {
            add("refoxed-" + label, () -> chestAction(command, shift),
                () -> chestState(activeSession.menu(), mc.player.inventoryMenu, dirt, gravel), () -> {}, 6);
            add("refoxed-" + label + "-verify", () -> server(() -> chestState(serverMenu(), player().inventoryMenu, dirt, gravel)),
                InWorldGameplayHarness::taskDone, () -> check("refoxed-" + label + "-synced",
                    Boolean.TRUE.equals(task.join()) && carried() == 0), 5);
        }
        private void storage() {
            boolean legacy = VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
            addContainer("chest", "minecraft:chest", 0);
            add("refoxed-chest-seed", () -> server(() -> {
                var menu = serverMenu();
                menu.getSlot(7).set(new ItemStack(Items.DIRT, 3));
                menu.getSlot(17).set(new ItemStack(Items.GRAVEL, 2));
                menu.broadcastChanges();
                return null;
            }), () -> taskDone() && chestState(activeSession.menu(), mc.player.inventoryMenu, 35, 2), () -> {
                var tab = panel(activeWindow);
                boolean button = !VersionInfo.MINECRAFT_VERSION.equals("1.21.1");
                check("refoxed-chest-config", (boolean) field(tab, "enabled") && (boolean) field(tab, "quick") == !legacy
                    && (boolean) field(tab, "visible") == button && ((List<?>) field(tab, "area")).size() == (legacy ? 1 : button ? 3 : 2));
                capture("refoxed-storage");
            }, 7);
            add("refoxed-chest-malformed", () -> {
                var context = call(screen(), "apiContext", activeWindow, null, Integer.MIN_VALUE, Integer.MIN_VALUE);
                check("refoxed-chest-dispatched", (boolean) call(panel(activeWindow), "send", context, new byte[]{0, 1}));
            }, () -> true, () -> check("refoxed-chest-rejected", activeSession.menu().getSlot(7).getItem().getCount() == 3), 10);
            add("refoxed-chest-merge", () -> {
                if ((boolean) field(panel(activeWindow), "visible")) chestAction(0, false);
                else clickSlot(7, 2);
            }, () -> !activeSession.menu().getSlot(7).hasItem() && activeSession.menu().getSlot(1).hasItem(),
                () -> check("refoxed-chest-sorted", chestState(activeSession.menu(), mc.player.inventoryMenu, 35, 2)
                    && activeSession.menu().getSlot(0).hasItem() && !activeSession.menu().getSlot(17).hasItem()), 8);
            add("refoxed-chest-authority", () -> server(() -> {
                var chest = serverMenu();
                return chestState(chest, player().inventoryMenu, 35, 2)
                    && chest.getSlot(0).hasItem() && chest.getSlot(1).hasItem()
                    && !chest.getSlot(7).hasItem() && !chest.getSlot(17).hasItem();
            }), InWorldGameplayHarness::taskDone, () -> check("refoxed-chest-synced", Boolean.TRUE.equals(task.join())), 5);
            if (legacy) return; // Forge 1.2.2 predates quick stack.
            transfer("deposit", 1, false, 43, 2);
            add("refoxed-chest-split", () -> server(() -> {
                var chest = serverMenu();
                var slot = chest.getSlot(chest.getSlot(0).getItem().is(Items.DIRT) ? 0 : 1);
                player().inventoryMenu.getSlot(9).set(slot.remove(1));
                chest.broadcastChanges();
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && count(9) == 1 && inChest(activeSession.menu(), Items.DIRT) == 42, () -> {}, 6);
            transfer("withdraw", 2, false, 0, 2);
            transfer("withdraw-all", 2, true, 0, 0);
            transfer("deposit-all", 1, true, 43, 2);
            add("refoxed-end-storage", () -> {}, () -> true, () -> capture("refoxed-quick-stacked"), 7);
        }
        void schedule() {
            add("refoxed-seed", () -> server(() -> {
                command("gamemode survival @a");
                seed();
                var owner = player();
                var menu = (net.minecraft.world.inventory.AbstractContainerMenu)
                    call(ClassFor("net.minecraft.world.inventory.ChestMenu"), "threeRows", 315, owner.getInventory());
                com.salts_inventory_update.api.desktop.DesktopItemSources.register(menu.getType(), (p, m) ->
                    m.containerId == 315 ? new com.salts_inventory_update.api.desktop.DesktopItemSources.Source(
                        12, "siu-refoxed-fixture", p.getInventory().getItem(12)) : null);
                lease = com.salts_inventory_update.internal.desktop.DesktopItemSourceLocks.acquire(owner, menu);
                return com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(owner, 12);
            }), this::seeded, () -> check("refoxed-lease", Boolean.TRUE.equals(task.join())), 8);
            add("refoxed-vanilla", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    var children = (List<?>) call(nativeScreen(), "children");
                    check("refoxed-original", children.stream().anyMatch(c -> c.getClass().getSimpleName().equals("InvTweaksButtonSort")));
                    capture("refoxed-native");
                }, 10);
            add("refoxed-native-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            add("refoxed-open", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> owner() != null,
                () -> { check("refoxed-visible", visible()); capture("refoxed-attached"); }, 10);
            add("refoxed-move-owner", () -> {
                oldX = x(); oldY = y(); ownerX = number(owner(), "x"); ownerY = number(owner(), "y");
                if ((boolean) field(owner(), "locked")) clickWindowControl(owner(), "LOCK");
                moveQaWindow(owner(), 125, 65);
            }, () -> true, () -> {
                check("refoxed-move", visible() && (x() != oldX || y() != oldY)
                    && x() - oldX == number(owner(), "x") - ownerX && y() - oldY == number(owner(), "y") - ownerY);
                hudPointerAt(x(), y());
            }, 8);
            add("refoxed-tooltip", () -> {}, () -> true, () -> capture("refoxed-moved"), 8);
            add("refoxed-pickup", () -> pickPlayer(13), () -> carried() == 3, () -> {}, 6);
            add("refoxed-cursor", this::click, () -> true, () ->
                check("refoxed-cursor-preserved", carried() == 3 && count(20) == 5 && count(9) == 0), 10);
            add("refoxed-return", () -> pickPlayer(13), () -> carried() == 0 && count(13) == 3, () -> {}, 6);
            verify("click", this::click);
            add("refoxed-reseed-key", () -> server(this::seed), this::seeded, () -> {}, 6);
            verify("key", () -> {
                if (VersionInfo.MINECRAFT_VERSION.startsWith("1.")) call(screen(), "keyPressed", 92, 0, 0);
                else call(screen(), "keyPressed", construct(ClassFor("net.minecraft.client.input.KeyEvent"), 92, 0, 0));
            });
            add("refoxed-reseed-middle", () -> server(this::seed), this::seeded, () -> {}, 6);
            verify("middle", () -> {
                var point = slotPoint(0, 20, owner());
                hudPointerAt(point[0], point[1]);
                mouse("mouseClicked", point[0], point[1], 2, 0, 0);
                mouse("mouseReleased", point[0], point[1], 2, 0, 0);
            });
            add("refoxed-result", () -> {}, () -> true, () -> capture("refoxed-sorted"), 5);
            storage();
            add("refoxed-release", () -> {
                closeWindows();
                server(() -> {
                    lease.close();
                    command("gamemode creative @a");
                    return !com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(player(), 12);
                });
            }, () -> taskDone() && infiniteItems(), () -> check("refoxed-source-released", Boolean.TRUE.equals(task.join())), 8);
            add("refoxed-creative", () -> InventoryDesktopScreen.openOrToggleInventory(mc), () -> windowKind("CREATIVE") != null,
                () -> { check("refoxed-creative-hidden", !(boolean) field(panel(windowKind("CREATIVE")), "visible")); closeWindows(); }, 9);
            add("refoxed-survival", () -> server(() -> { command("gamemode survival @a"); return null; }),
                () -> taskDone() && !infiniteItems() && nativeScreen() == null, () -> {}, 8);
        }
    }

    private static final class ToolBeltProbe {
        private static final String ROOT = "dev.gigaherz.toolbelt.";
        private static final Class<?> CONFIG = ClassFor(ROOT + "ConfigData");
        private static final Class<?> FINDER = ClassFor(ROOT + "BeltFinder");
        private static final Class<?> STORAGE = ClassFor(ROOT + "common.BeltContainer");
        private static final Class<?> SLOT = ClassFor(ROOT + "slot.BeltSlotMenu");
        private final boolean standalone;
        private int source;
        private int equipment;

        ToolBeltProbe(boolean standalone) { this.standalone = standalone; }

        private static net.minecraft.world.item.Item belt() {
            return (net.minecraft.world.item.Item) registryValue("ITEM", "toolbelt:belt");
        }

        private static ItemStack equipped(Object owner) {
            var holder = (Optional<?>) call(FINDER, "findBelt", owner);
            return holder.isPresent() ? (ItemStack) call(holder.get(), "getBelt") : ItemStack.EMPTY;
        }

        private static boolean locked(net.minecraft.world.entity.player.Player owner, int slot) {
            return com.salts_inventory_update.api.desktop.DesktopItemSources.isInventorySlotLocked(owner, slot);
        }

        private static boolean swapped(ItemStack held) {
            return held.is(Items.IRON_PICKAXE) || held.is(Items.IRON_AXE);
        }

        private static void activate(Class<?> expected) {
            activeSession = sessions().stream().filter(s -> expected.isInstance(s.menu())).findFirst().orElseThrow();
            activeWindow = windowSession(activeSession.sessionId());
        }

        private void reference() {
            var inventory = mc.player.getInventory();
            // Native client reference only. All interactions below use real server-owned menus.
            Object menu = standalone ? construct(SLOT, 476, inventory)
                : construct(STORAGE, 476, inventory, source, mc.player.getMainHandItem().copy());
            Class<?> screenType = ClassFor(ROOT + (standalone ? "slot.BeltSlotScreen" : "common.BeltScreen"));
            var title = standalone ? net.minecraft.network.chat.Component.translatable("container.crafting")
                : mc.player.getMainHandItem().getHoverName();
            setNativeScreen(construct(screenType, menu, inventory, title));
        }

        void schedule() {
            String prefix = standalone ? "beltslot" : "toolbelt";
            add(prefix + "-seed", () -> {
                closeWindows();
                server(() -> {
                    command("gamemode survival @a");
                    var p = player();
                    p.getInventory().clearContent();
                    p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,
                        standalone ? ItemStack.EMPTY : new ItemStack(belt()));
                    var inventory = p.getInventory();
                    source = -1;
                    for (int i = 0; i < 9; i++) if (inventory.getItem(i).is(belt())) source = i;
                    inventory.setItem(9, new ItemStack(standalone ? belt() : Items.IRON_PICKAXE));
                    inventory.setItem(10, new ItemStack(Items.IRON_AXE));
                    p.inventoryMenu.broadcastFullState();
                    return null;
                });
            }, () -> taskDone() && !infiniteItems() && mc.player.inventoryMenu.getSlot(10).getItem().is(Items.IRON_AXE),
                () -> check(standalone ? "beltslot-standalone" : "toolbelt-curios-coexist",
                    (boolean) field(CONFIG, "customBeltSlotEnabled") && (standalone || source >= 0
                        && "ON".equals(field(CONFIG, "customBeltSlotMode").toString()))), 10);
            add(prefix + "-baseline", this::reference, () -> nativeScreen() != null,
                () -> capture(prefix + "-native"), 10);
            add(prefix + "-baseline-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 6);
            if (standalone) slotRoute();
            else curiosRoute();
        }

        private void slotRoute() {
            add("beltslot-open", () -> dispatchMovementKey("KEY_V", "PRESS"), () -> !sessions().isEmpty(), () -> {
                dispatchMovementKey("KEY_V", "RELEASE");
                activate(SLOT);
                equipment = ((Slot) field(activeSession.menu(), "slotBelt")).index;
                check("beltslot-real-slot", equipment == 46 && slotPoint(equipment) != null
                    && number(activeWindow, "height") < 90);
                capture("beltslot-equipment");
            }, 12);
            inventory("beltslot");
            add("beltslot-bad-pick", () -> pickPlayer(10), () -> carried() == 1, () -> {}, 5);
            add("beltslot-bad-place", () -> clickSlot(equipment, left()), () -> true,
                () -> check("beltslot-refused", carried() == 1 && !activeSession.menu().getSlot(equipment).hasItem()), 8);
            add("beltslot-bad-return", () -> pickPlayer(10), () -> carried() == 0, () -> {}, 6);
            add("beltslot-pick", () -> pickPlayer(9), () -> carried() == 1, () -> {}, 6);
            add("beltslot-place", () -> clickSlot(equipment, left()), () -> carried() == 0, () -> capture("beltslot-equipped"), 8);
            add("beltslot-verify", () -> server(() -> equipped(player()).is(belt())), InWorldGameplayHarness::taskDone,
                () -> check("beltslot-owner", Boolean.TRUE.equals(task.join()) && activeSession.menu().getSlot(equipment).getItem().is(belt())), 6);
            add("beltslot-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 8);
            add("beltslot-reopen", () -> dispatchMovementKey("KEY_V", "PRESS"), () -> !sessions().isEmpty(), () -> {
                dispatchMovementKey("KEY_V", "RELEASE");
                activate(SLOT);
                check("beltslot-persisted", activeSession.menu().getSlot(equipment).getItem().is(belt()));
            }, 10);
            inventory("beltslot-return");
            add("beltslot-unequip", () -> clickSlot(equipment, left()), () -> carried() == 1, () -> {}, 6);
            add("beltslot-store", () -> pickPlayer(9), () -> carried() == 0, () -> {}, 6);
            add("beltslot-authority", () -> server(() -> equipped(player()).isEmpty()
                && player().getInventory().getItem(9).is(belt()) && player().getInventory().getItem(10).is(Items.IRON_AXE)),
                InWorldGameplayHarness::taskDone, () -> check("beltslot-recovered", Boolean.TRUE.equals(task.join())), 6);
        }

        private static void inventory(String label) {
            add(label + "-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {
                var owner = windowKind("INVENTORY");
                if ((boolean) field(owner, "locked")) clickWindowControl(owner, "LOCK");
                moveQaWindow(owner, 410, 65);
            }, 6);
        }

        private static void openStorage() {
            mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
        }

        private void useCurios(String label) {
            add(label + "-character", InWorldGameplayHarness::accessoryOpen, () -> windowKind("CHARACTER") != null, () -> {}, 8);
            add(label + "-panel", () -> dispatchMovementKey("KEY_G", "PRESS"), () -> curiosSession() != null, () -> {
                dispatchMovementKey("KEY_G", "RELEASE");
                curiosActivate();
                var belts = ((List<?>) call(activeSession.menu(), "displayedSlots")).stream()
                    .filter(slot -> call(field(slot, "group"), "id").equals("belt")).toList();
                if (label.equals("toolbelt-first")) check("toolbelt-single-equipment-slot", belts.size() == 1);
                Object displayed = belts.get(0);
                equipment = (displayed instanceof Slot slot ? slot : (Slot) field(displayed, "nativeSlot")).index;
            }, 10);
        }

        private void curiosRoute() {
            add("toolbelt-use", ToolBeltProbe::openStorage, () -> !sessions().isEmpty(), () -> {
                activate(STORAGE);
                check("toolbelt-two-cells", activeSession.menu().slots.size() == 38
                    && slotPoint(1)[0] - slotPoint(0)[0] == 18 && number(activeWindow, "height") < 90);
            }, 12);
            inventory("toolbelt");
            add("toolbelt-source", () -> server(() -> locked(player(), source)), InWorldGameplayHarness::taskDone,
                () -> check("toolbelt-lock-both-sides", Boolean.TRUE.equals(task.join()) && locked(mc.player, source)), 5);
            for (int i = 0; i < 2; i++) {
                int index = i;
                add("toolbelt-pick-" + i, () -> pickPlayer(index + 9), () -> carried() == 1, () -> {}, 6);
                add("toolbelt-place-" + i, () -> clickSlot(index, left()), () -> carried() == 0, () -> {}, 6);
            }
            add("toolbelt-check-items", () -> server(() -> locked(player(), source)
                && player().getInventory().getItem(9).isEmpty() && player().getInventory().getItem(10).isEmpty()),
                InWorldGameplayHarness::taskDone, () -> {
                    check("toolbelt-stored", Boolean.TRUE.equals(task.join()) && locked(mc.player, source)
                        && activeSession.menu().getSlot(0).getItem().is(Items.IRON_PICKAXE)
                        && activeSession.menu().getSlot(1).getItem().is(Items.IRON_AXE));
                    capture("toolbelt-storage");
                }, 8);
            add("toolbelt-close", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null && sessions().isEmpty(), () -> {}, 10);
            add("toolbelt-hand-to-inventory", () -> server(() -> {
                var p = player();
                if (locked(p, source) || !p.getMainHandItem().is(belt()) || !p.getInventory().getItem(9).isEmpty()) return false;
                p.getInventory().setItem(9, p.getMainHandItem());
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_SHOVEL));
                p.inventoryMenu.broadcastFullState();
                return true;
            }), InWorldGameplayHarness::taskDone, () -> check("toolbelt-source-released", Boolean.TRUE.equals(task.join())
                && !locked(mc.player, source) && mc.player.getInventory().getItem(9).is(belt())), 8);
            useCurios("toolbelt-first");
            add("toolbelt-pick-equipped", () -> pickPlayer(9), () -> carried() == 1, () -> {}, 5);
            add("toolbelt-equip", () -> clickSlot(equipment, left()), () -> carried() == 0, () -> {}, 8);
            add("toolbelt-owner", () -> server(() -> equipped(player()).is(belt()) && player().getInventory().getItem(9).isEmpty()),
                InWorldGameplayHarness::taskDone, () -> {
                    check("toolbelt-equipment-owner", Boolean.TRUE.equals(task.join())
                        && activeSession.menu().getSlot(equipment).getItem().is(belt()));
                    capture("toolbelt-equipped");
                }, 8);
            add("toolbelt-world", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null && sessions().isEmpty(), () -> {}, 10);
            // Both exact pack builds default to ON. Curios and the custom V slot are independent.
            add("toolbelt-native-slot", () -> dispatchMovementKey("KEY_V", "PRESS"), () -> !sessions().isEmpty(), () -> {
                dispatchMovementKey("KEY_V", "RELEASE");
                activate(SLOT);
                var slot = (Slot) field(activeSession.menu(), "slotBelt");
                check("toolbelt-independent-slot", slot.index == 46 && !slot.hasItem() && equipped(mc.player).is(belt()));
            }, 12);
            add("toolbelt-native-slot-close", InWorldGameplayHarness::closeWindows,
                () -> nativeScreen() == null && sessions().isEmpty(), () -> {}, 10);
            radial();
            useCurios("toolbelt-second");
            add("toolbelt-unequip", () -> clickSlot(equipment, left()), () -> carried() == 1, () -> {}, 7);
            add("toolbelt-return", () -> pickPlayer(9), () -> carried() == 0, () -> {}, 7);
            add("toolbelt-return-world", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null && sessions().isEmpty(), () -> {}, 10);
            add("toolbelt-inspect", () -> server(() -> {
                var p = player();
                if (!equipped(p).isEmpty() || !swapped(p.getMainHandItem()) || !p.getInventory().getItem(9).is(belt())) return false;
                var previous = p.getMainHandItem();
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, p.getInventory().getItem(9));
                p.getInventory().setItem(9, previous);
                p.inventoryMenu.broadcastFullState();
                return true;
            }), () -> taskDone() && mc.player.getMainHandItem().is(belt()), () -> {}, 7);
            add("toolbelt-reopen", ToolBeltProbe::openStorage, () -> !sessions().isEmpty(), () -> {
                activate(STORAGE);
                var tools = Set.of(activeSession.menu().getSlot(0).getItem().getItem(), activeSession.menu().getSlot(1).getItem().getItem(),
                    mc.player.getInventory().getItem(9).getItem());
                check("toolbelt-reopen-conservation", tools.equals(Set.of(Items.IRON_PICKAXE, Items.IRON_AXE, Items.DIAMOND_SHOVEL))
                    && carried() == 0 && locked(mc.player, source));
                capture("toolbelt-reopened");
            }, 10);
            add("toolbelt-dispose", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty() && nativeScreen() == null,
                () -> check("toolbelt-cleanup", !locked(mc.player, source)), 9);
        }

        private void radial() {
            add("toolbelt-hold", () -> {
                simulatedHeldKey = 82;
                dispatchMovementKey("KEY_R", "PRESS");
            }, () -> nativeScreen() != null && nativeScreen().getClass().getName().equals(ROOT + "client.RadialMenuScreen"),
                () -> {}, 12);
            add("toolbelt-point", () -> {
                var menu = field(nativeScreen(), "menu");
                double radius = ((Number) field(menu, "itemRadius")).doubleValue();
                hudPointerAt(mc.getWindow().getGuiScaledWidth() * 0.5 + radius * 0.7,
                    mc.getWindow().getGuiScaledHeight() * 0.5 - radius * 0.7);
            }, () -> true, () -> {
                var menu = field(nativeScreen(), "menu");
                check("toolbelt-selection", (boolean) call(menu, "isReady") && call(menu, "getHoveredItem") != null);
                capture("toolbelt-radial");
            }, 8);
            add("toolbelt-swap", () -> {
                try {
                    dispatchMovementMouse("PRESS");
                    dispatchMovementMouse("RELEASE");
                } finally {
                    simulatedHeldKey = -1;
                    dispatchMovementKey("KEY_R", "RELEASE");
                }
            }, () -> nativeScreen() == null, () -> {}, 12);
            add("toolbelt-swap-result", () -> server(() -> swapped(player().getMainHandItem()) && equipped(player()).is(belt())),
                InWorldGameplayHarness::taskDone, () -> check("toolbelt-swap-authority",
                    Boolean.TRUE.equals(task.join()) && swapped(mc.player.getMainHandItem())), 5);
        }
    }

    private static final class DarkModeProbe {
        private static final String ROOT = "com.buuz135.darkmodeeverywhere.";
        private static final Class<?> PROXY = ClassFor(ROOT + "ClientProxy");
        private static final Class<?> ATTACHMENT = ClassFor("com.salts_inventory_update.compat.nativewindows.DarkModeButton");
        private Object original, priorSetting;
        private int oldX, oldY;

        private static Object inventory() { return windowKind("INVENTORY"); }

        private Object widget() {
            var tabs = ((List<?>) field(inventory(), "builtinAttachments")).stream().filter(ATTACHMENT::isInstance).toList();
            if (tabs.size() != 1) throw new IllegalStateException("Dark Mode button count " + tabs.size());
            return field(tabs.get(0), "widget");
        }

        private int x() { return (int) call(widget(), "getX") + 30; }
        private int y() { return (int) call(widget(), "getY") + 10; }
        private boolean aligned() {
            return widget() != null && x() == number(inventory(), "x") + 50 + 30
                && y() == number(inventory(), "y") + number(inventory(), "height") + 7 + 10;
        }

        private boolean active(int index) {
            var shaders = (List<?>) field(PROXY, "SHADER_VALUES");
            Object selected = field(PROXY, "SELECTED_SHADER_VALUE");
            return shaders.size() > index && selected == shaders.get(index)
                && (int) call(field(PROXY, "CONFIG"), "getSelectedShaderIndex") == index
                && (index == 0 || (((Map<?, ?>) field(PROXY, "TEX_SHADERS")).containsKey(selected)
                    && ((Map<?, ?>) field(PROXY, "TEX_COLOR_SHADERS")).containsKey(selected)));
        }

        private boolean saved(int index) {
            var file = (java.io.File) field(ClassFor(ROOT + "ShaderConfig"), "configFilePath");
            try {
                return com.google.gson.JsonParser.parseString(Files.readString(file.toPath()))
                    .getAsJsonObject().get("selectedShaderIndex").getAsInt() == index;
            } catch (java.io.IOException failure) {
                throw new IllegalStateException("Cannot read native shader config", failure);
            }
        }

        private static double luminance(int rgb) {
            double l = 0;
            for (int i = 0; i < 3; i++) {
                double s = (rgb >> (i * 8) & 255) / 255.0;
                double linear = s <= 0.04045 ? s / 12.92 : Math.pow((s + 0.055) / 1.055, 2.4);
                l += linear * (i == 0 ? 0.0722 : i == 1 ? 0.7152 : 0.2126);
            }
            return l;
        }

        private void captureTheme(String label) {
            var layout = call(screen(), "titleBarLayout", inventory());
            var close = ((List<?>) call(layout, "controls")).stream()
                .filter(b -> call(b, "control").toString().equals("CLOSE")).findFirst().orElseThrow();
            int x = (int) call(close, "x"), y = (int) call(close, "y");
            int screenWidth = mc.getWindow().getGuiScaledWidth();
            CAPTURE_CHECKS.put(label, path -> {
                try {
                    var image = javax.imageio.ImageIO.read(path.toFile());
                    double scale = (double) image.getWidth() / screenWidth;
                    // Sample the center stroke and its neighboring plate in the 11px close icon,
                    // avoiding the bevel, the border, and the window underneath.
                    int py = (int) ((y + 5.5) * scale);
                    int stroke = image.getRGB((int) ((x + 5.5) * scale), py);
                    int plate = image.getRGB((int) ((x + 3.5) * scale), py);
                    double contrast = (luminance(plate) + 0.05) / (luminance(stroke) + 0.05);
                    record(label + "-control-contrast", contrast >= 3.0 ? "PASS" : "FAIL",
                        String.format(Locale.ROOT, "close glyph #%06x on #%06x, %.2f:1", stroke & 0xffffff,
                            plate & 0xffffff, contrast));
                } catch (java.io.IOException failure) {
                    throw new IllegalStateException("Cannot read shader capture", failure);
                }
            });
            capture(label);
        }

        private void visibility(boolean visible) {
            Object settings = field(ClassFor(ROOT + "DarkConfig"), "CLIENT");
            try {
                var value = settings.getClass().getField("SHOW_BUTTON_IN_INVENTORY");
                if (!visible) priorSetting = value.get(settings);
                value.set(settings, visible ? priorSetting : construct(ClassFor(ROOT + "DarkConfig$SimpleValue"), false));
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot change isolated Dark Mode setting", failure);
            }
        }

        private void reset() {
            setNativeViewShift(true);
            try { clickAt(x(), y()); }
            finally { setNativeViewShift(false); }
        }

        void schedule() {
            add("darkmode-seed", () -> server(() -> {
                command("gamemode survival @a");
                player().getInventory().setItem(9, new ItemStack(Items.DIAMOND, 3));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && !infiniteItems() && mc.player.inventoryMenu.getSlot(9).getItem().is(Items.DIAMOND), () -> {}, 7);
            add("darkmode-native-open", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    String label = net.minecraft.network.chat.Component.translatable("gui.darkmodeeverywhere.dark_mode").getString();
                    var buttons = ((List<?>) call(nativeScreen(), "children")).stream()
                        .filter(w -> w instanceof net.minecraft.client.gui.components.Button b && b.getMessage().getString().equals(label)).toList();
                    check("darkmode-native-button", buttons.size() == 1 && active(0));
                    original = buttons.get(0);
                }, 10);
            add("darkmode-native-point", () -> hudPointerAt((int) call(original, "getX") + 30, (int) call(original, "getY") + 10),
                () -> true, () -> {
                    check("darkmode-native-hover", (boolean) call(original, "isHoveredOrFocused"));
                    capture("darkmode-native");
                }, 8);
            add("darkmode-native-select", () -> pressUiButton(original), () -> true, () -> {
                check("darkmode-native-cycle", active(1) && saved(1));
                capture("darkmode-native-dark");
            }, 14);
            add("darkmode-native-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            add("darkmode-inventory", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> inventory() != null, () -> check("darkmode-attached", aligned() && active(1) && widget() != original), 8);
            add("darkmode-point", () -> hudPointerAt(x(), y()), () -> true, () -> {
                check("darkmode-hover", (boolean) call(widget(), "isHoveredOrFocused"));
                captureTheme("darkmode-dark");
            }, 8);
            add("darkmode-secondary", () -> {
                mouse("mouseClicked", x(), y(), right(), 0, 0);
                mouse("mouseReleased", x(), y(), right(), 0, 0);
            }, () -> true, () -> check("darkmode-right-click", active(1) && aligned()), 5);
            add("darkmode-dimmer", () -> clickAt(x(), y()), () -> true, () -> {
                check("darkmode-second-shader", active(2) && saved(2));
                captureTheme("darkmode-less-perfect");
            }, 14);
            add("darkmode-toast", () -> clickAt(x(), y()), () -> true, () -> {
                check("darkmode-third-shader", active(3) && saved(3));
                captureTheme("darkmode-toasted");
            }, 14);
            add("darkmode-shift", this::reset, () -> true, () -> {
                check("darkmode-reset", active(0) && saved(0));
                captureTheme("darkmode-light");
            }, 14);
            add("darkmode-drag", () -> {
                oldX = x();
                oldY = y();
                if ((boolean) field(inventory(), "locked")) clickWindowControl(inventory(), "LOCK");
                moveQaWindow(inventory(), 120, 155);
            }, () -> true, () -> check("darkmode-move", aligned() && (x() != oldX || y() != oldY)), 8);
            add("darkmode-select", () -> clickAt(x(), y()), () -> true, () -> {
                check("darkmode-cycle", active(1) && saved(1));
                check("darkmode-exclusions", (boolean) call(PROXY, "isElementNameBlacklisted", "renderCrosshair")
                    && (boolean) call(PROXY, "isElementNameBlacklisted", "mezz.jei.common.render.FluidTankRenderer:drawTextureWithMasking")
                    && (boolean) call(PROXY, "isElementNameBlacklisted", "InventoryDesktopScreen:blitWindowControl")
                    && !(boolean) call(PROXY, "isElementNameBlacklisted", "InventoryDesktopScreen:blitRegion"));
            }, 14);
            add("darkmode-close", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 6);
            add("darkmode-reopen", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> inventory() != null, () -> check("darkmode-persistence", active(1) && saved(1) && aligned()), 9);
            add("darkmode-character", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> {}, 9);
            add("darkmode-layer", () -> {
                var character = windowKind("CHARACTER");
                if ((boolean) field(character, "locked")) clickWindowControl(character, "LOCK");
                moveQaWindow(character, number(inventory(), "x") + 110, number(inventory(), "y") - 40);
                hudPointerAt(10, 10);
            }, () -> true, () -> {
                var character = windowKind("CHARACTER");
                check("darkmode-overlapping", aligned() && active(1)
                    && number(character, "x") < number(inventory(), "x") + number(inventory(), "width")
                    && number(character, "y") + number(character, "height") > number(inventory(), "y"));
                capture("darkmode-overlap");
            }, 10);
            add("darkmode-off", () -> visibility(false), () -> true, () -> check("darkmode-hidden", widget() == null && active(1)), 6);
            add("darkmode-on", () -> visibility(true), () -> true, () -> check("darkmode-shown", aligned()), 6);
            add("darkmode-return", this::reset, () -> true, () -> {
                check("darkmode-cleanup", active(0) && saved(0) && aligned()
                    && mc.player.inventoryMenu.getSlot(9).getItem().getCount() == 3);
                capture("darkmode-restored");
            }, 14);
        }
    }

    private static final class AttributeProbe {
        private static final Class<?> GUI = ClassFor("dev.shadowsoffire.apothic_attributes.client.AttributesGui");
        private static final Class<?> CONFIG = ClassFor("dev.shadowsoffire.apothic_attributes.ALConfig");
        private static final Class<?> ATTACHMENT = ClassFor("com.salts_inventory_update.compat.nativewindows.AttributePanel");
        private Object original;
        private int count, wheel, initialX, initialY;

        private Object panel() {
            var attachments = ((List<?>) field(windowKind("CHARACTER"), "builtinAttachments")).stream()
                .filter(ATTACHMENT::isInstance).toList();
            if (attachments.size() != 1) throw new IllegalStateException("Attributes panel count " + attachments.size());
            return field(attachments.get(0), "panel");
        }

        private boolean open() { return panel() != null && (boolean) field(panel(), "open"); }
        private int x() { return number(panel(), "leftPos"); }
        private int y() { return number(panel(), "topPos"); }
        private int entries() { return ((List<?>) field(panel(), "data")).size(); }
        private int index() { return number(panel(), "startIndex"); }
        private int buttonX(String name) { return (int) call(field(panel(), name), "getX") + 5; }
        private int buttonY(String name) { return (int) call(field(panel(), name), "getY") + 5; }
        private void press(String name) { clickAt(buttonX(name), buttonY(name)); }
        private boolean aligned() {
            Object owner = windowKind("CHARACTER");
            return open() && x() >= 0 && y() >= 0 && x() + 133 == number(owner, "x") && y() == number(owner, "y")
                && buttonX("hideUnchangedBtn") == x() + 12 && buttonY("hideUnchangedBtn") == y() + 156
                && buttonX("toggleBtn") > number(owner, "x") && buttonY("toggleBtn") > number(owner, "y");
        }

        private void option(boolean enabled) {
            try {
                CONFIG.getField("enableAttributesGui").setBoolean(null, enabled);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot change the isolated attributes setting", failure);
            }
        }

        private void mode(String name, boolean creative) {
            add("attributes-mode-" + name, () -> {
                closeWindows();
                server(() -> { command("gamemode " + name + " @a"); return null; });
            }, () -> taskDone() && infiniteItems() == creative, () -> {}, 6);
        }

        void schedule() {
            add("attributes-setup", () -> server(() -> {
                command("gamemode survival @a");
                command("effect give @a minecraft:strength infinite 1 true");
                return null;
            }), () -> taskDone() && !infiniteItems(), () -> {}, 8);
            add("attributes-vanilla-open", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    var panels = ((List<?>) call(nativeScreen(), "children")).stream().filter(GUI::isInstance).toList();
                    check("attributes-native-button", panels.size() == 1 && (boolean) field(CONFIG, "enableAttributesGui"));
                    original = panels.get(0);
                }, 12);
            add("attributes-vanilla-expand", () -> pressUiButton(field(original, "toggleBtn")),
                () -> (boolean) field(original, "open"), () -> {
                    count = ((List<?>) field(original, "data")).size();
                    check("attributes-native-data", count > 6 && (boolean) field(GUI, "wasOpen"));
                    capture("attributes-native");
                }, 9);
            add("attributes-vanilla-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            add("attributes-character-open", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> {
                    check("attributes-inherited", open() && panel() != original && entries() == count);
                    check("attributes-alignment", aligned());
                    original = null;
                    capture("attributes-character");
                }, 14);
            add("attributes-hover", () -> hudPointerAt(x() + 45, y() + 24), () -> true, () -> {
                check("attributes-owner-hover", call(panel(), "getHoveredSlot", x() + 45, y() + 24) != null);
                capture("attributes-tooltip");
            }, 8);
            add("attributes-scroll", () -> scroll(x() + 45, y() + 24, -1), () -> true, () -> {
                wheel = index();
                check("attributes-wheel", wheel == 1);
            }, 5);
            add("attributes-unrelated-wheel", () -> scroll(buttonX("toggleBtn"), buttonY("toggleBtn"), -1), () -> true,
                () -> check("attributes-outside-wheel", index() == wheel), 5);
            add("attributes-start-drag", () -> {
                mouse("mouseClicked", x() + 116, y() + 20, left(), 0, 0);
                mouse("mouseDragged", x() + 116, y() + 134, left(), 0, 114);
            }, () -> true, () -> check("attributes-drag", (boolean) field(panel(), "scrolling") && index() > wheel), 5);
            add("attributes-release-outside", () -> mouse("mouseReleased", x() + 145, y() + 120, left(), 0, 0), () -> true,
                () -> check("attributes-release", !(boolean) field(panel(), "scrolling")), 5);
            add("attributes-filter-on", () -> press("hideUnchangedBtn"), () -> true, () -> {
                check("attributes-filter", (boolean) field(GUI, "hideUnchanged") && entries() > 0 && entries() < count);
                capture("attributes-filtered");
            }, 9);
            add("attributes-filter-off", () -> press("hideUnchangedBtn"), () -> true, () ->
                check("attributes-unfilter", !(boolean) field(GUI, "hideUnchanged") && entries() == count), 9);
            add("attributes-drag-owner", () -> {
                Object owner = windowKind("CHARACTER");
                initialX = x(); initialY = y();
                if ((boolean) field(owner, "locked")) clickWindowControl(owner, "LOCK");
                moveQaWindow(owner, 216, 75);
            }, () -> true, () -> {
                check("attributes-move", aligned() && (x() != initialX || y() != initialY));
                capture("attributes-moved");
            }, 9);
            add("attributes-close-panel", () -> press("toggleBtn"), () -> true, () -> {
                check("attributes-collapse", !open() && !(boolean) field(GUI, "wasOpen"));
                wheel = index();
            }, 6);
            add("attributes-closed-scroll", () -> scroll(number(windowKind("CHARACTER"), "x") - 85,
                number(windowKind("CHARACTER"), "y") + 35, 1), () -> true, () -> check("attributes-closed-wheel", index() == wheel), 5);
            add("attributes-open-panel", () -> press("toggleBtn"), () -> true,
                () -> check("attributes-expand", aligned() && carried() == 0), 7);
            add("attributes-setting-off", () -> option(false), () -> true, () -> check("attributes-disabled", panel() == null), 5);
            add("attributes-setting-on", () -> option(true), () -> true, () -> check("attributes-reenabled", aligned()), 6);
            mode("creative", true);
            add("attributes-creative", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER") != null,
                () -> check("attributes-creative-hidden", panel() == null), 8);
            mode("survival", false);
            add("attributes-return", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER") != null,
                () -> check("attributes-restored", aligned() && entries() == count), 10);
            add("attributes-cleanup", () -> {
                closeWindows();
                server(() -> { command("effect clear @a minecraft:strength"); return null; });
            }, () -> taskDone() && nativeScreen() == null && windowKind("CHARACTER") == null
                && sessions().isEmpty() && carried() == 0, () -> {}, 5);
        }
    }

    private static final class AdvancementProbe {
        private static final Class<?> BUTTON = ClassFor("betteradvancements.common.gui.BetterAdvancementsScreenButton");
        private static final Class<?> ATTACHMENT = ClassFor("com.salts_inventory_update.compat.nativewindows.AdvancementTab");
        private Object original;
        private Object retainedOwner;
        private int beforeX, beforeY;

        private Object widget() {
            var tabs = ((List<?>) field(windowKind("CHARACTER"), "builtinAttachments")).stream().filter(ATTACHMENT::isInstance).toList();
            if (tabs.size() != 1) throw new IllegalStateException("Advancement tab count " + tabs.size());
            return field(tabs.get(0), "widget");
        }

        private int center(String axis) { return (int) call(widget(), "get" + axis) + 14; }

        private boolean positioned() {
            Object owner = windowKind("CHARACTER");
            return BUTTON.isInstance(widget()) && center("X") == number(owner, "x") + number(owner, "width") - 14
                && center("Y") == number(owner, "y") - 14 && center("Y") >= 14;
        }

        private void point() { hudPointerAt(center("X"), center("Y")); }

        private void option(boolean enabled) {
            try {
                BUTTON.getField("addToInventory").setBoolean(null, enabled);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot change the isolated Better Advancements setting", failure);
            }
        }

        private static boolean tree() {
            return nativeScreen() != null && nativeScreen().getClass().getName().endsWith(".BetterAdvancementsScreen");
        }

        private void mode(String name, boolean creative) {
            add("advancements-mode-" + name, () -> {
                closeWindows();
                server(() -> { command("gamemode " + name + " @a"); return null; });
            }, () -> taskDone() && infiniteItems() == creative, () -> {}, 6);
        }

        private void resumeInventory(String kind) {
            String label = "advancements-" + kind.toLowerCase(java.util.Locale.ROOT);
            add(label + "-open", () -> {
                closeWindows();
                InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> nativeScreen() == screen() && windowKind(kind) != null,
                () -> retainedOwner = windowKind(kind), 8);
            add(label + "-child", () -> pressUiButton(original), AdvancementProbe::tree, () -> {}, 5);
            add(label + "-back", () -> call(nativeScreen(), "onClose"),
                () -> nativeScreen() == null && windowKind(kind) == retainedOwner, () -> {}, 5);
            add(label + "-resume", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> nativeScreen() == screen() && windowKind(kind) == retainedOwner, () -> {}, 7);
            add(label + "-toggle", () -> InventoryDesktopScreen.openOrToggleInventory(mc),
                () -> windowKind(kind) == null, () -> {}, 8);
        }

        void schedule() {
            add("advancements-seed", () -> server(() -> {
                command("gamemode survival @a");
                command("advancement grant @a until minecraft:story/mine_stone");
                return null;
            }), () -> taskDone() && !infiniteItems(), () -> {}, 8);
            add("advancements-native-open", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    var buttons = ((List<?>) call(nativeScreen(), "children")).stream().filter(BUTTON::isInstance).toList();
                    check("advancements-native-button", buttons.size() == 1 && (boolean) field(BUTTON, "addToInventory"));
                    original = buttons.get(0);
                }, 12);
            add("advancements-native-pointer", () -> hudPointerAt((int) call(original, "getX") + 14,
                (int) call(original, "getY") + 14), () -> true, () -> {
                    check("advancements-native-hover", (boolean) call(original, "isHoveredOrFocused"));
                    capture("advancements-native");
                }, 8);
            add("advancements-native-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            add("advancements-character-open", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> check("advancements-single-tab", positioned() && widget() != original), 10);
            add("advancements-point", this::point, () -> true, () -> {
                check("advancements-tab-hover", (boolean) call(widget(), "isMouseOver", (double) center("X"), (double) center("Y")));
                capture("advancements-character");
            }, 8);
            add("advancements-drag", () -> {
                Object owner = windowKind("CHARACTER");
                beforeX = center("X");
                beforeY = center("Y");
                if ((boolean) field(owner, "locked")) clickWindowControl(owner, "LOCK");
                moveQaWindow(owner, 155, 70);
            }, () -> true, () -> check("advancements-move", positioned() && (center("X") != beforeX || center("Y") != beforeY)), 8);
            add("advancements-after-move", this::point, () -> true, () -> capture("advancements-moved"), 8);
            add("advancements-secondary", () -> {
                mouse("mouseClicked", center("X"), center("Y"), right(), 0, 0);
                mouse("mouseReleased", center("X"), center("Y"), right(), 0, 0);
            }, () -> true, () -> check("advancements-right-click", !tree() && positioned()), 5);
            add("advancements-open", () -> {
                retainedOwner = windowKind("CHARACTER");
                clickAt(center("X"), center("Y"));
            }, AdvancementProbe::tree, () -> {
                check("advancements-populated", !((Map<?, ?>) field(nativeScreen(), "tabs")).isEmpty()
                    && field(nativeScreen(), "selectedTab") != null);
                capture("advancements-tree");
            }, 16);
            add("advancements-return", () -> call(nativeScreen(), "onClose"),
                () -> !tree() && (nativeScreen() == null || nativeScreen() == screen()), () -> {}, 8);
            add("advancements-reopen", () -> {
                if (nativeScreen() == null) InventoryDesktopScreen.openOrToggleCharacter(mc);
            }, () -> nativeScreen() == screen() && windowKind("CHARACTER") == retainedOwner && positioned(), () -> {}, 8);
            add("advancements-disabled", () -> option(false), () -> widget() == null, () -> {}, 5);
            add("advancements-reenabled", () -> option(true), this::positioned, () -> {}, 5);
            add("advancements-character-toggle", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") == null, () -> {}, 8);
            resumeInventory("INVENTORY");
            mode("creative", true);
            resumeInventory("CREATIVE");
            add("advancements-creative", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> check("advancements-creative-hidden", widget() == null), 10);
            mode("survival", false);
            add("advancements-restored", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null && positioned(), () -> {}, 10);
            add("advancements-done", InWorldGameplayHarness::closeWindows, () -> windowKind("CHARACTER") == null, () -> {}, 5);
        }
    }

    private static final class CosmeticArmorProbe {
        private static final Class<?> BUTTON = ClassFor("lain.mods.cos.impl.client.gui.GuiCosArmorButton");
        private static final Class<?> TOGGLE = ClassFor("lain.mods.cos.impl.client.gui.GuiCosArmorToggleButton");
        private static final Class<?> RENDER = ClassFor("lain.mods.cos.impl.client.PlayerRenderHandler");
        private static final Class<?> API = ClassFor("lain.mods.cos.api.CosArmorAPI");
        private static final Class<?> ATTACHMENT = ClassFor("com.salts_inventory_update.compat.nativewindows.CosmeticArmorButton");
        private Object original;

        private Object widget(String name) {
            var list = ((List<?>) field(windowKind("CHARACTER"), "builtinAttachments")).stream()
                .filter(ATTACHMENT::isInstance).toList();
            if (list.size() != 1) throw new IllegalStateException("Cosmetic Armor attachments " + list.size());
            return field(list.get(0), name);
        }

        private void press(String name) {
            Object control = widget(name);
            clickAt((int) call(control, "getX") + 2, (int) call(control, "getY") + 2);
        }

        private boolean position(String name, int x, int y) {
            Object owner = windowKind("CHARACTER"), control = widget(name);
            return (boolean) field(control, "visible")
                && (int) call(control, "getX") == (int) call(screen(), "characterContentX", owner) + x
                && (int) call(control, "getY") == (int) call(screen(), "characterContentY", owner) + y;
        }

        private void character(String label) {
            add(label, () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER") != null, () -> {
                Object owner = windowKind("CHARACTER");
                if ((boolean) field(owner, "locked")) clickWindowControl(owner, "LOCK");
                moveQaWindow(owner, 22, 225);
            }, 10);
        }

        private void openPanel(String label, boolean reopened) {
            add(label + "-open", () -> press("open"), () -> !sessions().isEmpty(), () -> {
                activeSession = sessions().get(sessions().size() - 1);
                activeWindow = windowSession(activeSession.sessionId());
                check(label + "-captured-session", activeWindow != null && sessions().size() == 1);
                check(label + "-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
                check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
                var menu = currentSession().menu();
                check(label + "-menu", menu.getType() == registryValue("MENU", "cosmeticarmorreworked:inventorycosarmor")
                    && menu.slots.size() >= 50);
                if (reopened) {
                    check("cosmetic-reopened", menu.getSlot(46).getItem().is(Items.DIAMOND_HELMET)
                        && (boolean) call(call(API, "getCAStacksClient", mc.player.getUUID()), "isSkinArmor", 3));
                }
            }, 12);
            add(label + "-layout", () -> {
                if ((boolean) field(activeWindow, "locked")) clickWindowControl(activeWindow, "LOCK");
                moveQaWindow(activeWindow, 230, 78);
                hudPointerAt(mc.getWindow().getGuiScaledWidth() - 4, 4);
            }, () -> true, () -> {
                String title = net.minecraft.network.chat.Component.translatable("cos.gui.buttoncos").getString();
                check(label + "-full-title", title.equals(call(call(screen(), "titleBarLayout", activeWindow), "displayTitle")));
                double[] first = slotPoint(46);
                for (int i = 0; i < 4; i++) {
                    double[] cell = slotPoint(46 + i);
                    check(label + "-cell-" + i, cell[0] == first[0] + i * 18 && cell[1] == first[1]
                        && call(screen(), "slotAt", cell[0] - 7, cell[1] - 7) == null);
                }
                check(label + "-single-row", number(activeWindow, "height") < 70);
                if (!reopened) {
                    check("cosmetic-hit-targets", currentSession().menu().getSlot(46).mayPlace(new ItemStack(Items.DIAMOND_HELMET))
                        && !currentSession().menu().getSlot(46).mayPlace(new ItemStack(Items.DIRT)));
                    capture(label);
                }
            }, 8);
        }

        private void playerClick(int id) {
            double[] p = slotPoint(0, id, windowKind("INVENTORY"));
            clickAt(p[0], p[1]);
        }

        private void verify(String label, Supplier<Boolean> condition) {
            add(label + "-verify", () -> server(condition), InWorldGameplayHarness::taskDone,
                () -> check(label, Boolean.TRUE.equals(task.join())), 5);
        }

        private void visibility(String label, boolean hidden) {
            add(label + "-click", () -> {
                double[] p = slotPoint(46);
                clickAt(p[0] - 7, p[1] - 7);
            }, () -> (boolean) call(call(API, "getCAStacksClient", mc.player.getUUID()), "isSkinArmor", 3) == hidden,
                () -> check(label + "-cursor", carried() == 0 && currentSession().menu().getSlot(46).getItem().is(Items.DIAMOND_HELMET)), 6);
            verify(label + "-server", () -> (boolean) call(call(API, "getCAStacks", player().getUUID()), "isSkinArmor", 3) == hidden
                && serverMenu().getSlot(46).getItem().is(Items.DIAMOND_HELMET) && player().inventoryMenu.getCarried().isEmpty());
        }

        void schedule() {
            add("cosmetic-seed", () -> server(() -> {
                command("gamemode survival @a");
                player().inventoryMenu.getSlot(5).set(new ItemStack(Items.IRON_HELMET));
                player().inventoryMenu.getSlot(9).set(new ItemStack(Items.DIRT, 3));
                player().inventoryMenu.getSlot(10).set(new ItemStack(Items.DIAMOND_HELMET));
                player().inventoryMenu.broadcastChanges();
                return null;
            }), () -> taskDone() && !infiniteItems() && mc.player.inventoryMenu.getSlot(10).getItem().is(Items.DIAMOND_HELMET),
                () -> {}, 8);
            add("cosmetic-original", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    var widgets = (List<?>) call(nativeScreen(), "children");
                    var buttons = widgets.stream().filter(BUTTON::isInstance).toList();
                    check("cosmetic-native-buttons", buttons.size() == 1 && widgets.stream().filter(TOGGLE::isInstance).count() == 1);
                    original = buttons.get(0);
                }, 12);
            add("cosmetic-original-hover", () -> hudPointerAt((int) call(original, "getX") + 5,
                (int) call(original, "getY") + 5), () -> true, () -> capture("cosmetic-native"), 8);
            add("cosmetic-original-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            character("cosmetic-character-open");
            add("cosmetic-character-hover", () -> hudPointerAt((int) call(widget("open"), "getX") + 5,
                (int) call(widget("open"), "getY") + 5), () -> true, () -> {
                    check("cosmetic-launchers", BUTTON.isInstance(widget("open")) && TOGGLE.isInstance(widget("toggle"))
                        && position("open", 65, 68) && position("toggle", 60, 72));
                    capture("cosmetic-character");
                }, 8);
            add("cosmetic-toggle-off", () -> press("toggle"), () -> (boolean) field(RENDER, "Disabled"),
                () -> check("cosmetic-disabled", number(widget("toggle"), "state") == 1 && sessions().isEmpty()), 5);
            add("cosmetic-toggle-on", () -> press("toggle"), () -> !(boolean) field(RENDER, "Disabled"),
                () -> check("cosmetic-enabled", number(widget("toggle"), "state") == 0 && sessions().isEmpty()), 5);
            openPanel("cosmetic-armor", false);
            verify("cosmetic-real-menu", () -> serverMenu().getType() == registryValue("MENU", "cosmeticarmorreworked:inventorycosarmor")
                && serverMenu().getSlot(46).getItem().isEmpty());
            add("cosmetic-inventory", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            }, () -> windowKind("INVENTORY") != null, () -> {
                Object inv = windowKind("INVENTORY");
                if ((boolean) field(inv, "locked")) clickWindowControl(inv, "LOCK");
                moveQaWindow(inv, 425, 78);
            }, 8);
            add("cosmetic-dirt", () -> playerClick(9), () -> carried() == 3, () -> {}, 5);
            add("cosmetic-deny", () -> clickSlot(46, left()), () -> !DesktopContainerClient.hasPendingSlotMutations(),
                () -> check("cosmetic-denied-item", carried() == 3 && currentSession().menu().getSlot(46).getItem().isEmpty()), 6);
            verify("cosmetic-denied-server", () -> player().inventoryMenu.getCarried().getCount() == 3
                && player().inventoryMenu.getCarried().is(Items.DIRT) && serverMenu().getSlot(46).getItem().isEmpty());
            add("cosmetic-return-denied", () -> playerClick(9), () -> carried() == 0 && mc.player.inventoryMenu.getSlot(9).getItem().getCount() == 3,
                () -> {}, 6);
            add("cosmetic-pickup", () -> playerClick(10), () -> carried() == 1, () -> {}, 6);
            add("cosmetic-equip", () -> clickSlot(46, left()),
                () -> carried() == 0 && currentSession().menu().getSlot(46).getItem().is(Items.DIAMOND_HELMET),
                () -> capture("cosmetic-equipped"), 10);
            verify("cosmetic-equipped-server", () -> player().inventoryMenu.getSlot(5).getItem().is(Items.IRON_HELMET)
                && serverMenu().getSlot(46).getItem().is(Items.DIAMOND_HELMET) && player().inventoryMenu.getCarried().isEmpty());
            visibility("cosmetic-hide", true);
            add("cosmetic-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                () -> check("cosmetic-armor-session-closed", windowKind("CHARACTER") == null), 6);
            character("cosmetic-character-return");
            openPanel("cosmetic-return", true);
            visibility("cosmetic-show", false);
            add("cosmetic-quick-transfer", () -> {
                setNativeViewShift(true);
                try {
                    check("cosmetic-shift-held", (boolean) call(screen(), "isShiftHeld"));
                    clickSlot(46, left());
                } finally { setNativeViewShift(false); }
            }, () -> currentSession().menu().getSlot(46).getItem().isEmpty() && !DesktopContainerClient.hasPendingSlotMutations(),
                () -> check("cosmetic-empty-cursor", carried() == 0), 8);
            verify("cosmetic-conserved", () -> serverMenu().getSlot(46).getItem().isEmpty()
                && player().inventoryMenu.getCarried().isEmpty() && player().inventoryMenu.getSlot(5).getItem().is(Items.IRON_HELMET)
                && player().inventoryMenu.getSlot(9).getItem().getCount() == 3
                && java.util.stream.IntStream.range(9, 45).filter(i -> player().inventoryMenu.getSlot(i).getItem().is(Items.DIAMOND_HELMET)).count() == 1);
            add("cosmetic-creative-mode", () -> {
                closeWindows();
                server(() -> { command("gamemode creative @a"); return null; });
            }, () -> taskDone() && infiniteItems(), () -> {}, 6);
            character("cosmetic-creative-open");
            add("cosmetic-creative-view", () -> {}, () -> true, () -> {
                check("cosmetic-creative-launcher", position("open", 65, 68) && !(boolean) field(widget("toggle"), "visible"));
                capture("cosmetic-creative");
            }, 8);
            add("cosmetic-survival", () -> {
                closeWindows();
                server(() -> { command("gamemode survival @a"); return null; });
            }, () -> taskDone() && !infiniteItems(), () -> {}, 5);
        }
    }

    private static final class MufflerProbe {
        private final Class<?> type = ClassFor("com.leobeliik.extremesoundmuffler.gui.buttons.ESMInv");
        private final Class<?> attachment = ClassFor("com.salts_inventory_update.compat.nativewindows.MufflerButton");
        private Object original, held;
        private int dropX, dropY;

        private Object widget() {
            var attached = ((List<?>) field(windowKind("CHARACTER"), "builtinAttachments")).stream()
                .filter(attachment::isInstance).toList();
            if (attached.size() != 1) throw new IllegalStateException("ESM attachment count " + attached.size());
            return type.cast(Objects.requireNonNull(field(attached.get(0), "widget")));
        }

        private int center(String axis) { return (int) call(widget(), "get" + axis) + 5; }

        private int origin(String axis) {
            return (int) call(screen(), "characterContent" + axis, windowKind("CHARACTER"));
        }

        private boolean position(int x, int y) {
            return center("X") == origin("X") + x + 5 && center("Y") == origin("Y") + y + 5;
        }

        private boolean configured(boolean creative, int x, int y) {
            Object config = call(ClassFor("com.leobeliik.extremesoundmuffler.CommonConfig"), "get");
            String name = creative ? "creativeInvButton" : "invButton";
            return ((java.util.function.Supplier<?>) call(config, name + "Horizontal")).get().equals(x)
                && ((java.util.function.Supplier<?>) call(config, name + "Vertical")).get().equals(y);
        }

        private void dragTo(int x, int y) {
            held = widget();
            int startX = center("X"), startY = center("Y");
            dropX = origin("X") + x + 5;
            dropY = origin("Y") + y + 5;
            mouse("mouseClicked", startX, startY, right(), 0, 0);
            mouse("mouseDragged", dropX, dropY, right(), dropX - startX, dropY - startY);
            hudPointerAt(dropX, dropY);
        }

        private static boolean editor() {
            return nativeScreen() != null && nativeScreen().getClass().getName().endsWith(".MufflerScreen");
        }

        private void schedule() {
            add("esm-native-open", () -> setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    var buttons = ((List<?>) call(nativeScreen(), "children")).stream().filter(type::isInstance).toList();
                    check("esm-original-widget", buttons.size() == 1 && configured(false, 75, 7));
                    original = buttons.get(0);
                }, 12);
            add("esm-native-pointer", () -> hudPointerAt((int) call(original, "getX") + 5,
                (int) call(original, "getY") + 5), () -> true, () -> {
                    check("esm-native-hover", (boolean) call(original, "isHoveredOrFocused"));
                    capture("esm-native");
                }, 8);
            add("esm-native-close", () -> call(nativeScreen(), "onClose"), () -> nativeScreen() == null, () -> {}, 5);
            add("esm-character-open", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER") != null,
                () -> check("esm-launcher-position", widget() != original && position(75, 7)), 12);
            add("esm-pointer", () -> hudPointerAt(center("X"), center("Y")), () -> true, () -> {
                check("esm-launcher-hover", (boolean) call(widget(), "isHoveredOrFocused"));
                capture("esm-character");
            }, 8);
            add("esm-right-drag", () -> dragTo(82, 38), () -> true, () ->
                check("esm-dragging", (boolean) field(held, "hold") && position(82, 38) && configured(false, 75, 7)), 5);
            add("esm-drop", () -> mouse("mouseReleased", dropX, dropY, right(), 0, 0), () -> true, () -> {
                check("esm-drag-saved", !(boolean) field(held, "hold") && position(82, 38) && configured(false, 82, 38));
                capture("esm-moved");
            }, 8);
            add("esm-close", InWorldGameplayHarness::closeWindows, () -> windowKind("CHARACTER") == null, () -> {}, 5);
            add("esm-reopened", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER") != null,
                () -> check("esm-persisted", held != widget() && position(82, 38)), 12);
            add("esm-open-muffler", () -> clickAt(center("X"), center("Y")), MufflerProbe::editor,
                () -> capture("esm-muffler"), 12);
            add("esm-dismiss", () -> call(nativeScreen(), "onClose"),
                () -> !editor() && (nativeScreen() == null || nativeScreen() == screen()), () -> {}, 8);
            add("esm-creative-mode", () -> {
                closeWindows();
                server(() -> { command("gamemode creative @a"); return null; });
            }, () -> taskDone() && infiniteItems(), () -> {}, 6);
            add("esm-creative-open", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER") != null,
                () -> {
                    check("esm-creative-offset", position(38, 7) && configured(true, 2, 2));
                    capture("esm-creative");
                }, 12);
            add("esm-second-drag", () -> dragTo(80, 34), () -> true,
                () -> check("esm-creative-drag", (boolean) field(held, "hold") && position(80, 34)), 6);
            add("esm-interrupt", InWorldGameplayHarness::closeWindows, () -> windowKind("CHARACTER") == null,
                () -> check("esm-cancelled", !(boolean) field(held, "hold") && configured(true, 2, 2)), 6);
            add("esm-survival-mode", () -> server(() -> { command("gamemode survival @a"); return null; }),
                () -> taskDone() && !infiniteItems(), () -> {}, 5);
            add("esm-restored", () -> InventoryDesktopScreen.openOrToggleCharacter(mc), () -> windowKind("CHARACTER") != null,
                () -> check("esm-survival-restored", position(82, 38) && configured(false, 82, 38)), 12);
            add("esm-done", InWorldGameplayHarness::closeWindows, () -> windowKind("CHARACTER") == null, () -> {}, 5);
        }
    }

    /** Isolated opt-in fixture. The unmodified ATM packs intentionally leave the launcher off. */
    private static final class WaystonesProbe {
        private final Class<?> handler = ClassFor("net.blay09.mods.waystones.client.InventoryButtonGuiHandler");
        private final Class<?> attachment = ClassFor("com.salts_inventory_update.compat.nativewindows.WaystoneButton");
        private Object original;
        private String originalMode;

        private Object widget() {
            var attached = ((List<?>) field(windowKind("CHARACTER"), "builtinAttachments")).stream()
                .filter(attachment::isInstance).toList();
            if (attached.size() != 1) throw new IllegalStateException("Expected one Waystones attachment, got " + attached.size());
            return field(attached.get(0), "button");
        }

        private int center(String axis) {
            return (int) call(widget(), "get" + axis) + 8;
        }

        private boolean position(int x, int y) {
            Object owner = windowKind("CHARACTER");
            return center("X") == (int) call(screen(), "characterContentX", owner) + x + 8
                && center("Y") == (int) call(screen(), "characterContentY", owner) + y + 8;
        }

        private void setting(String target) {
            Object config = call(ClassFor("net.blay09.mods.waystones.config.WaystonesConfig"), "getActive");
            Object options = field(config, "inventoryButton");
            try {
                options.getClass().getField("inventoryButton").set(options, target);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Cannot change the disposable fixture setting", failure);
            }
        }

        private boolean selector() {
            return nativeScreen() != null && nativeScreen().getClass().getName().endsWith(".WaystoneSelectionScreen");
        }

        private void schedule() {
            add("waystones-native-inventory", () ->
                setNativeScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player)),
                () -> nativeScreen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen, () -> {
                    original = field(handler, "warpButton");
                    Object config = call(ClassFor("net.blay09.mods.waystones.config.WaystonesConfig"), "getActive");
                    originalMode = (String) field(field(config, "inventoryButton"), "inventoryButton");
                    check("waystones-any-mode", (boolean) call(call(config, "getInventoryButtonMode"), "isReturnToAny"));
                    check("waystones-native-widget", original != null
                        && ((List<?>) call(nativeScreen(), "children")).contains(original));
                }, 12);
            add("waystones-native-pointer", () -> hudPointerAt((int) call(original, "getX") + 8,
                (int) call(original, "getY") + 8), () -> true, () -> {
                    check("waystones-native-hover", (boolean) call(original, "isHoveredOrFocused"));
                    capture("waystones-native");
                }, 10);
            add("waystones-native-close", () -> call(nativeScreen(), "onClose"),
                () -> nativeScreen() == null, () -> {}, 5);
            add("waystones-open", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> check("waystones-launcher-position", position(58, 60)), 12);
            add("waystones-pointer", () -> hudPointerAt(center("X"), center("Y")), () -> true, () -> {
                check("waystones-launcher-hover", (boolean) call(widget(), "isHoveredOrFocused"));
                check("waystones-restore-native-widget", field(handler, "warpButton") == original);
                capture("waystones-character");
            }, 10);
            add("waystones-right-click", () -> {
                mouse("mouseClicked", center("X"), center("Y"), right(), 0, 0);
                mouse("mouseReleased", center("X"), center("Y"), right(), 0, 0);
            }, () -> true, () -> check("waystones-right-click-ignored", windowKind("CHARACTER") != null
                && mc.player.containerMenu == mc.player.inventoryMenu && !selector()), 8);
            add("waystones-launch", () -> clickAt(center("X"), center("Y")), this::selector, () -> {
                check("waystones-native-menu", mc.player.containerMenu.getType() == registryValue("MENU", "waystones:inventory_selection")
                    && sessions().isEmpty());
                capture("waystones-selection");
            }, 12);
            add("waystones-authority", () -> server(() -> player().containerMenu.getType()
                == registryValue("MENU", "waystones:inventory_selection")), InWorldGameplayHarness::taskDone,
                () -> check("waystones-server-menu", Boolean.TRUE.equals(task.join())), 2);
            add("waystones-dismiss", () -> call(nativeScreen(), "onClose"),
                () -> !selector() && mc.player.containerMenu == mc.player.inventoryMenu, () -> {}, 5);
            add("waystones-mode", () -> {
                closeWindows();
                server(() -> { command("gamemode creative @a"); return null; });
            }, () -> taskDone() && infiniteItems(), () -> {}, 6);
            add("waystones-reopen", () -> InventoryDesktopScreen.openOrToggleCharacter(mc),
                () -> windowKind("CHARACTER") != null, () -> {
                    check("waystones-creative-offset", position(52, 54));
                    capture("waystones-creative");
                }, 12);
            add("waystones-disabled", () -> setting(""), () -> widget() == null, () -> {}, 4);
            add("waystones-reenabled", () -> setting(originalMode), () -> widget() != null && position(52, 54), () -> {}, 4);
            add("waystones-survival", () -> {
                closeWindows();
                server(() -> { command("gamemode survival @a"); return null; });
            }, () -> taskDone() && !infiniteItems(), () -> {}, 5);
        }
    }

    private static void addIntegrations(){
        if(SCENARIO.equals("core"))return;
        add("extension-loaded",()->{},()->true,()->{
            check("extension-present",com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("salts_inventory_compat"));
            String expectedMod=switch(SCENARIO) {
                case "browser-jei" -> "jei";case "browser-rei" -> "roughlyenoughitems";case "browser-emi" -> "emi";
                case "toms" -> "toms_storage";case "sophisticated" -> "sophisticatedcore";case "ae2","ae2-atlas" -> "ae2";default -> null;
            };
            if(expectedMod!=null) {
                boolean present=com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded(expectedMod);
                check("requested-upstream-mod-present",present);
                if(!present){finish();return;}
            }
            if(SCENARIO.equals("extension-empty")){
                for(String id:List.of("ae2","toms_storage","sophisticatedbackpacks","sophisticatedstorage","jei","emi","roughlyenoughitems","modmenu"))
                    check("optional-absent-"+id,!com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded(id));
            }
        },3);
        if(SCENARIO.startsWith("browser-"))addRecipeBrowser();
        if(isStagedClient()) addStagedClientInteractions();
        if(SCENARIO.equals("ae2")) {
            add("ae2-installed",()->{},()->true,()->check("ae2-present",
                    com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("ae2")),3);
            for(String id:List.of("sky_stone_chest","drive","cell_workbench","inscriber"))
                addContainer("ae2-"+id,"ae2:"+id,0);
        }
        if(SCENARIO.equals("toms")){
            add("toms-connected-storage-fixture",()->server(()->{
                Object terminal=registryValue("BLOCK","toms_storage:storage_terminal");
                Object direction=call(call(terminal,"defaultBlockState"),"getValue",field(ClassFor("com.tom.storagemod.block.AbstractStorageTerminalBlock"),"FACING"));
                networkStoragePos=(BlockPos)call(origin,"relative",direction,2);
                for(int i=1;i<=2;i++){
                    Object b=registryValue("BLOCK",i==1?"toms_storage:inventory_connector":"minecraft:chest");
                    serverLevel().setBlock((BlockPos)call(origin,"relative",direction,i),(net.minecraft.world.level.block.state.BlockState)call(b,"defaultBlockState"),3);
                    BlockPos pos=(BlockPos)call(origin,"relative",direction,i);
                    call(b,"setPlacedBy",serverLevel(),pos,serverLevel().getBlockState(pos),player(),new ItemStack((net.minecraft.world.item.Item)call(b,"asItem")));
                }
                Container c=(Container)serverLevel().getBlockEntity(networkStoragePos);
                c.setItem(0,new ItemStack(Items.DIRT,32));c.setItem(1,new ItemStack(Items.OAK_PLANKS,32));c.setChanged();return null;
            }),InWorldGameplayHarness::taskDone,()->{},40);
            if (TOMS_PICKUP_ONLY) {
                for (String id : List.of("storage_terminal", "crafting_terminal"))
                    addContainer("toms-" + id, "toms_storage:" + id, 0);
                return;
            }
            boolean legacy=VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
            for(String id:legacy?List.of("storage_terminal","crafting_terminal","level_emitter","inventory_cable_connector_filtered"):List.of("storage_terminal","crafting_terminal","level_emitter","filing_cabinet"))
                addContainer("toms-"+id,"toms_storage:"+id,0);
            for(String id:legacy?List.of("item_filter","tag_item_filter"):List.of("item_filter","tag_item_filter","inventory_configurator"))addItemIntegration("toms-"+id,"toms_storage:"+id);
            addContainer("toms-inventory_cable_connector","toms_storage:inventory_cable_connector",0);
        }
        if(SCENARIO.equals("sophisticated")){
            addItemIntegration("sophisticated-backpack","sophisticatedbackpacks:backpack");
            for(String id:List.of("chest","barrel","limited_barrel_1"))addContainer("sophisticated-"+id,"sophisticatedstorage:"+id,0);
        }
    }
    private static void addMount(String id){
        add("open-mount-"+id,()->{
            closeWindows();server(()->{
                Object type=registryValue("ENTITY_TYPE","minecraft:"+id);Object entity;
                try{entity=call(type,"create",serverLevel());}
                catch(IllegalArgumentException modern){entity=call(type,"create",serverLevel(),enumValue("net.minecraft.world.entity.EntitySpawnReason","COMMAND"));}
                call(entity,"setPos",(double)origin.getX(),(double)origin.getY(),(double)origin.getZ());call(entity,"setNoAi",true);
                call(entity,"setTamed",true);if(id.equals("donkey")||id.equals("llama"))call(entity,"setChest",true);
                call(serverLevel(),"addFreshEntity",entity);call(entity,"openCustomInventoryScreen",player());return null;
            });
        },()->taskDone()&&!sessions().isEmpty(),()->{
            activeSession=sessions().get(sessions().size()-1);check(id+"-mount-session",activeSession.isMountSession());capture("mount-"+id);
        },12);
        add("close-mount-"+id,InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->{},5);
    }
    private static void insertAndReopen(String label, String device, BooleanSupplier ready) {
        String insert = EnergizedFixture.insert(device);
        BooleanSupplier stored = () -> currentSession().menu().getSlot(36).getItem().getItem() == registryValue("ITEM", insert)
                && mc.player.getInventory().getItem(9).isEmpty() && carried() == 0 && ready.getAsBoolean();
        addTankInventory(label);
        add(label + "-pickup", () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> !DesktopContainerClient.hasPendingSlotMutations() && carried() == 1, () -> {}, 5);
        add(label + "-insert", () -> clickSlot(36, left()),
                () -> !DesktopContainerClient.hasPendingSlotMutations() && stored.getAsBoolean(), () -> {}, 8);
        add(label + "-save", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 8);
        boolean sneak = device.equals(EnergizedFixture.TELEPORTER);
        if (sneak) add(label + "-resneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        add(label + "-reopen", () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                () -> sessions().size() == 1, () -> {
                    if (sneak) mc.options.keyShift.setDown(false);
                    activeSession = sessions().get(0);
                    activeWindow = windowSession(activeSession.sessionId());
                    check(label + "-restored", stored.getAsBoolean() && currentSession().menu().getType()
                            == registryValue("MENU", device));
                    capture(label + "-loaded");
                }, 12);
        add(label + "-verify", () -> server(() -> {
            ItemStack stack = serverMenu().getSlot(36).getItem();
            return stack.getCount() == 1 && stack.getItem() == registryValue("ITEM", insert)
                    && player().getInventory().getItem(9).isEmpty()
                    && com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player());
        }), InWorldGameplayHarness::taskDone, () -> check(label + "-server-restored", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void enderBundle() {
        var bundle = new Bundle();
        add("eio-bundle-place", () -> server(() -> {
            bundle.place(serverLevel(), player(), origin,
                    (net.minecraft.world.level.block.Block) registryValue("BLOCK", "enderio:conduit"),
                    (net.minecraft.world.level.block.Block) registryValue("BLOCK", "enderio:alloy_smelter"),
                    (net.minecraft.world.item.Item) registryValue("ITEM", Bundle.FILTER));
            return null;
        }), () -> taskDone() && mc.level.getBlockState(origin).getBlock() == registryValue("BLOCK", "enderio:conduit"),
                () -> {}, 16);
        add("eio-bundle-open", () -> bundle.open(mc), () -> bundleWindow("Item"), () -> {
            bundle.remember(activeSession.menu());
            capture("eio-conduit-item");
        }, 10);
        add("eio-bundle-toggle", () -> clickAt(number(activeWindow, "x") + 32, number(activeWindow, "y") + 31),
                () -> bundle.changed(currentSession().menu()), () -> {}, 8);
        add("eio-bundle-server", () -> server(() -> bundle.changed(serverMenu())), InWorldGameplayHarness::taskDone,
                () -> check("eio-bundle-authority", Boolean.TRUE.equals(task.join())), 5);
        for (String kind : List.of("Energy", "Item")) {
            add("eio-tab-" + kind, () -> clickAt(number(activeWindow, "x") + 219,
                    number(activeWindow, "y") + 32 + 24 * Bundle.otherTab(currentSession().menu())),
                    () -> bundleWindow(kind), () -> {
                if (kind.equals("Energy")) capture("eio-conduit-energy");
                else check("eio-bundle-retained", bundle.changed(activeSession.menu()));
            }, 10);
        }
        add("eio-bundle-enable", () -> {
            if (!Bundle.inserting(currentSession().menu()))
                clickAt(number(activeWindow, "x") + 32, number(activeWindow, "y") + 31);
        }, () -> Bundle.inserting(currentSession().menu()), () -> {}, 8);
        add("eio-bundle-edit", () -> clickAt(number(activeWindow, "x") + 33, number(activeWindow, "y") + 113),
                () -> bundleWindow("Filter"), () -> capture("eio-conduit-filter"), 10);
        add("eio-bundle-back", () -> clickAt(number(activeWindow, "x") + 14, number(activeWindow, "y") + 48),
                () -> bundleWindow("Item"), () -> {
            check("eio-bundle-return", Bundle.inserting(activeSession.menu()) && sessions().size() == 1);
            capture("eio-conduit-return");
        }, 10);
        add("eio-bundle-close", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 6);
    }

    private static boolean bundleWindow(String kind) {
        var windows = sessions();
        if (windows.size() != 1) return false;
        var session = windows.get(0);
        if (kind.equals("Filter") ? session.menu().getType() != registryValue("MENU", Bundle.FILTER)
                : !Bundle.is(session.menu(), kind)) return false;
        activeSession = session;
        activeWindow = windowSession(session.sessionId());
        return activeWindow != null;
    }

    private static void enderCoordinates() {
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var selector = (net.minecraft.world.item.Item) registryValue("ITEM", EnderIoFixture.SELECTOR);
        var printout = (net.minecraft.world.item.Item) registryValue("ITEM", EnderIoFixture.PRINTOUT);
        add("eio-paper", () -> server(() -> {
            EnderIoFixture.prepareSelector(player(), selector);
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().is(selector), () -> {}, 8);
        add("eio-coordinate-open", () -> EnderIoFixture.useSelector(mc, origin), () -> sessions().size() == 1, () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check("eio-coordinate-source", activeSession.menu().getType() == registryValue("MENU", "enderio:coordinate")
                    && com.salts_inventory_update.api.desktop.DesktopItemSources.isHandLocked(mc.player, hand));
        }, 10);
        add("eio-coordinate-type", () -> {
            int x = number(activeWindow, "x") + number(activeWindow, "width") / 2;
            clickAt(x, number(activeWindow, "y") + 46);
            EnderIoFixture.typeName(screen(), "Home");
        }, () -> !DesktopContainerClient.hasPendingSlotMutations(), () -> capture("eio-coordinate"), 9);
        add("eio-coordinate-sync", () -> server(() -> EnderIoFixture.named(serverMenu(), origin)),
                InWorldGameplayHarness::taskDone, () -> check("eio-coordinate-server", Boolean.TRUE.equals(task.join())), 5);
        add("eio-coordinate-ok", () -> clickAt(number(activeWindow, "x") + number(activeWindow, "width") / 2 + 68,
                number(activeWindow, "y") + 112), () -> sessions().isEmpty() && EnderIoFixture.printed(mc.player, printout),
                () -> check("eio-coordinate-release", mc.player.getMainHandItem().is(selector)
                        && !com.salts_inventory_update.api.desktop.DesktopItemSources.isHandLocked(mc.player, hand)), 10);
        add("eio-coordinate-consume", () -> server(() -> EnderIoFixture.printed(player(), printout)),
                InWorldGameplayHarness::taskDone, () -> check("eio-coordinate-balance", Boolean.TRUE.equals(task.join())), 5);
        add("eio-coordinate-close", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 4);
        add("eio-sheet", () -> server(() -> {
            EnderIoFixture.holdPrintout(player(), printout, true);
            return null;
        }), () -> taskDone() && mc.player.getMainHandItem().is(printout) && mc.player.getOffhandItem().is(printout),
                () -> {}, 8);
        add("eio-crouch", () -> mc.options.keyShift.setDown(true), () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        add("eio-rename", () -> mc.gameMode.useItem(mc.player, hand), () -> sessions().size() == 1, () -> {
            mc.options.keyShift.setDown(false);
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check("eio-sheet-source", activeSession.menu().getType() == registryValue("MENU", "enderio:coordinate")
                    && com.salts_inventory_update.api.desktop.DesktopItemSources.isHandLocked(mc.player, hand)
                    && !com.salts_inventory_update.api.desktop.DesktopItemSources.isOffhandSlotLocked(mc.player));
        }, 10);
        add("eio-suffix", () -> {
            clickAt(number(activeWindow, "x") + number(activeWindow, "width") / 2 + 33,
                    number(activeWindow, "y") + 46);
            EnderIoFixture.typeName(screen(), "2");
        }, () -> EnderIoFixture.renamed(mc.player, true), () -> capture("eio-printout"), 9);
        add("eio-sheet-ok", () -> clickAt(number(activeWindow, "x") + number(activeWindow, "width") / 2 + 68,
                number(activeWindow, "y") + 112), () -> sessions().isEmpty(),
                () -> check("eio-sheet-release", !com.salts_inventory_update.api.desktop.DesktopItemSources.isHandLocked(mc.player, hand)), 8);
        add("eio-sheet-stored", () -> server(() -> EnderIoFixture.renamed(player(), true)),
                InWorldGameplayHarness::taskDone, () -> check("eio-sheet-balance", Boolean.TRUE.equals(task.join())), 5);
        add("eio-sheet-close", InWorldGameplayHarness::closeWindows, () -> nativeScreen() == null, () -> {}, 4);
    }

    private static void editEnderFilter(String label, EnderIoFixture.Edit edit) {
        addTankInventory(label);
        Runnable sample = () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        };
        add(label + "-sample", sample, () -> carried() == edit.sample().getCount(), () -> {}, 6);
        add(label + "-copy", () -> clickSlot(0, left()),
                () -> !DesktopContainerClient.hasPendingSlotMutations() && edit.matches(currentSession().menu()),
                () -> check(label + "-cursor-intact", carried() == edit.sample().getCount()), 8);
        add(label + "-return", sample, () -> carried() == 0, () -> {}, 5);
        add(label + "-deny", () -> {
            var first = slotPoint(0);
            clickAt(first[0] + edit.toggleX() - 22, first[1] + 18 * edit.rows() + 1);
        }, () -> edit.saved(currentSession().menu()), () -> {}, 8);
        add(label + "-save", InWorldGameplayHarness::closeWindows,
                () -> sessions().isEmpty() && nativeScreen() == null, () -> {}, 8);
        add(label + "-resneak", () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        add(label + "-restore", () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                () -> sessions().size() == 1 && edit.saved(sessions().get(0).menu()), () -> {
                    mc.options.keyShift.setDown(false);
                    activeSession = sessions().get(0);
                    activeWindow = windowSession(activeSession.sessionId());
                    capture(label + "-loaded");
                }, 12);
        add(label + "-verify", () -> server(() -> edit.saved(serverMenu())),
                InWorldGameplayHarness::taskDone, () -> check(label + "-server-restored", Boolean.TRUE.equals(task.join())), 5);
        add(label + "-back", () -> {
            var first = slotPoint(0);
            clickAt(first[0] - 1, first[1] + 18 * edit.rows() + 1);
        }, () -> sessions().isEmpty(), () -> check(label + "-back-closed", sessions().isEmpty()), 6);
    }

    private static void addEnderSmelter() {
        // The 176px texture is centered after dropping the original title and 4px sides.
        java.util.function.IntSupplier x = () -> number(activeWindow, "x")
                + (number(activeWindow, "width") - 176) / 2 + EnderIoFixture.BUTTON_X;
        boolean forge = VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
        java.util.function.IntSupplier top = () -> number(activeWindow, "y") + 20 - (forge ? 4 : 17);
        if (!forge) for (var setting : EnderIoFixture.settings()) {
            add(setting.name, () -> {
                setting.start(currentSession().menu());
                scroll(x.getAsInt(), top.getAsInt() + setting.y, -1);
            }, () -> setting.changed(currentSession().menu()), () -> capture(setting.name), 10);
            add(setting.name + "-authority", () -> server(() -> setting.stored(serverMenu())),
                    InWorldGameplayHarness::taskDone, () -> check(setting.name + "-server", Boolean.TRUE.equals(task.join())), 3);
        }
        if (!forge) {
            BooleanSupplier popup = () -> !((List<?>) field(activeWindow, "apiPopups")).isEmpty();
            var mode = EnderIoFixture.settings().get(0);
            add("eio-picker", () -> {
                moveQaWindow(activeWindow, 32, 42);
                clickAt(x.getAsInt(), top.getAsInt() + mode.y);
            }, popup, () -> capture("eio-picker"), 8);
            add("eio-pick", () -> {
                mode.start(currentSession().menu());
                clickAt(x.getAsInt() + mode.optionOffset(), top.getAsInt() + mode.y + 29);
            }, () -> mode.changed(currentSession().menu()), () -> {}, 8);
            add("eio-picker-authority", () -> server(() -> mode.stored(serverMenu())), InWorldGameplayHarness::taskDone,
                    () -> check("eio-picked-server", Boolean.TRUE.equals(task.join())), 5);
            add("eio-dismiss", InWorldGameplayHarness::pressEscape,
                    () -> sessions().size() == 1 && !popup.getAsBoolean(),
                    () -> check("eio-owner-retained", windowSession(currentSession().sessionId()) != null), 6);
        }
        int[] compact = new int[1];
        for (boolean open : new boolean[]{true, false}) {
            String name = EnderIoFixture.PANEL + (open ? "" : "-closed");
            add(name, () -> {
                if (open) compact[0] = number(activeWindow, "height");
                clickAt(x.getAsInt(), top.getAsInt() + (forge ? 32 : EnderIoFixture.IO_Y));
            }, () -> (forge ? Boolean.FALSE.equals(call(currentSession().menu(), "getPlayerInvVisible"))
                    : call(currentSession().menu(), "siu$panelBounds") != null) == open, () -> {
                int height = number(activeWindow, "height");
                check(name + "-extent", open ? height >= compact[0] + (forge ? 80 : 87) : height == compact[0]);
                if (open && !forge) checkEnderScene(name);
                capture(name);
            }, 10);
        }
    }

    private static void checkEnderScene(String name) {
        int centerX = number(activeWindow, "x") + number(activeWindow, "width") / 2;
        int centerY = number(activeWindow, "y") + number(activeWindow, "height") - 6 - 87 / 2;
        int width = mc.getWindow().getGuiScaledWidth();
        CAPTURE_CHECKS.put(name, path -> {
            try {
                var image = javax.imageio.ImageIO.read(path.toFile());
                double scale = image.getWidth() / (double) width;
                // A blank target or the underlying player grid can have the right
                // extent. Require the dark scene AND a shaded block at its center.
                int black = 0, block = 0;
                for (int y = -15; y < 15; y++) for (int x = -65; x < 65; x++) {
                    int rgb = image.getRGB((int) ((centerX + x) * scale), (int) ((centerY + y) * scale)) & 0xffffff;
                    if (Math.abs(x) > 28 && rgb == 0) black++;
                    if (Math.abs(x) < 9 && Math.abs(y) < 9 && rgb != 0) block++;
                }
                record(name + "-scene", black > 1800 && block > 80 ? "PASS" : "FAIL",
                        black + " backdrop and " + block + " center model pixels");
            } catch (java.io.IOException failure) {
                throw new IllegalStateException("Cannot inspect Ender IO scene", failure);
            }
        });
    }

    private static com.salts_inventory_update.api.client.desktop.DesktopNativeLayout machineLayout() {
        return (com.salts_inventory_update.api.client.desktop.DesktopNativeLayout)
                call(field(activeWindow, "apiDefinition"), "layout");
    }

    private static void machineTab(int sourceX, int sourceY) {
        var button = machineLayout().regions().stream().filter(r -> r.exterior()
                && r.source().x() == sourceX && r.source().y() == sourceY).findFirst().orElseThrow();
        clickAt(number(activeWindow, "x") + button.x() + button.source().width() / 2,
                number(activeWindow, "y") + button.y() + button.source().height() / 2);
    }

    private static void machineClick(int x, int y) {
        var machine = machineLayout().regions().stream().filter(r -> r.id().equals("machine")).findFirst().orElseThrow();
        if (!machine.contains(x, y)) throw new IllegalStateException("Missing machine control at " + x + "," + y);
        var context = call(screen(), "apiContext", activeWindow, null, 0, 0);
        clickAt((int) call(context, "contentX") + machine.x() + x - machine.source().x(),
                (int) call(context, "contentY") + machine.y() + y - machine.source().y());
    }

    private static void machinePage(String name, Runnable press, String target) {
        int[] previous = new int[1];
        add(name, () -> {
            previous[0] = currentSession().sessionId();
            press.run();
        }, () -> sessions().size() == 1 && sessions().get(0).sessionId() != previous[0]
                && sessions().get(0).menu().getType() == registryValue("MENU", target), () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            if (name.startsWith("mek-portable-"))
                check(name + "-retained", com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player));
            check(name + "-replaced", activeWindow != null && windowSession(previous[0]) == null
                    && machineLayout().regions().stream().anyMatch(r -> r.id().equals("machine")));
            capture(name);
        }, 8);
        add(name + "-server", () -> server(() -> serverMenu().getType() == registryValue("MENU", target)
                        && player().containerMenu == player().inventoryMenu),
                InWorldGameplayHarness::taskDone, () -> check(name + "-authority", Boolean.TRUE.equals(task.join())), 4);
    }

    private static void mekanismSeparator() {
        for (var side : List.of("dumpLeft", "dumpRight")) {
            var step = "mek-separator-" + side;
            Object[] previous = new Object[1];
            add(step, () -> {
                previous[0] = field(call(currentSession().menu(), "getTileEntity"), side);
                machineClick(side.equals("dumpLeft") ? 12 : 164, 77);
            }, () -> previous[0] != field(call(currentSession().menu(), "getTileEntity"), side), () -> {
                var body = machineLayout().regions().stream().filter(r -> r.id().equals("machine")).findFirst().orElseThrow();
                var context = call(screen(), "apiContext", activeWindow, null, 0, 0);
                int x = (int) call(context, "contentX") + body.x() - body.source().x();
                int y = (int) call(context, "contentY") + body.y() - body.source().y();
                int guiWidth = (int) call(mc.getWindow(), "getGuiScaledWidth");
                CAPTURE_CHECKS.put(step, path -> {
                    try {
                        var image = javax.imageio.ImageIO.read(path.toFile());
                        // Exclude button frames, tank outlines and the bottom bevel.
                        assertTextPixels(image, image.getWidth() / (double) guiWidth, step + "-text",
                                x + (side.equals("dumpLeft") ? 19 : 92), y + 73, 65, 8, false);
                    } catch (java.io.IOException failure) {
                        throw new IllegalStateException("Cannot inspect separator text", failure);
                    }
                });
                capture(step);
            }, 7);
            add(step + "-sync", () -> server(() -> field(call(serverMenu(), "getTileEntity"), side)),
                    InWorldGameplayHarness::taskDone, () -> check(step + "-authority", previous[0] != task.join()
                            && task.join() == field(call(currentSession().menu(), "getTileEntity"), side)), 4);
        }
    }

    private static final int QIO_TYPES = 832;
    private static final int QIO_STACK = 37;

    private static void prepareQio(BlockPos pos) {
        var level = serverLevel();
        var drivePos = pos.south();
        var block = (net.minecraft.world.level.block.Block) registryValue("BLOCK", "mekanism:qio_drive_array");
        level.setBlock(drivePos, block.defaultBlockState(), 3);
        call(block, "setPlacedBy", level, drivePos, level.getBlockState(drivePos), player(), new ItemStack(block.asItem()));
        var array = level.getBlockEntity(drivePos);
        call(array, "createFrequency", "SIU QA");
        var drive = (net.minecraft.world.item.Item) registryValue("ITEM", "mekanism:qio_drive_supermassive");
        call(((List<?>) call(array, "getDriveSlots")).get(0), "setStack", new ItemStack(drive));
        var dashboard = level.getBlockEntity(pos);
        call(dashboard, "setFrequency", "SIU QA");
        var frequency = call(dashboard, "getFrequency");
        var name = field(ClassFor("net.minecraft.core.component.DataComponents"), "CUSTOM_NAME");
        var materials = List.of(Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.DIAMOND);
        // Distinct names and UUIDs force the initial inventory past a single 32 KiB message.
        for (int i = 0; i < QIO_TYPES; i++) {
            var stack = new ItemStack(materials.get(i % materials.size()), QIO_STACK);
            call(stack, "set", name, net.minecraft.network.chat.Component.literal("Warehouse sample " + (1000 + i)));
            if (!((ItemStack) call(frequency, "addItem", stack)).isEmpty())
                throw new IllegalStateException("QIO drive rejected sample " + i);
        }
    }

    private static long qioCount() {
        return ((Number) call(currentSession().menu(), "getTotalItems")).longValue();
    }

    private static void qioTransfers() {
        long total = QIO_TYPES * QIO_STACK;
        add("mek-qio-initial", () -> {}, () -> qioCount() == total, () -> {
            check("mek-qio-all-types", ((java.util.Map<?, ?>) field(currentSession().menu(), "cachedInventory")).size() == QIO_TYPES);
            capture("mek-qio-snapshot");
        }, 8);
        for (boolean take : new boolean[]{true, false}) {
            String step = take ? "mek-qio-take" : "mek-qio-return";
            long expected = take ? total - QIO_STACK : total;
            int cursor = take ? QIO_STACK : 0;
            add(step, () -> machineClick(16, 52), () -> qioCount() == expected && carried() == cursor,
                    () -> capture(step), 8);
            add(step + "-server", () -> server(() -> {
                var frequency = call(serverMenu(), "getFrequency");
                return ((Number) call(frequency, "getTotalItemCount")).longValue() == expected
                        && player().inventoryMenu.getCarried().getCount() == cursor
                        && serverMenu().getCarried().isEmpty();
            }), InWorldGameplayHarness::taskDone, () -> check(step + "-balance", Boolean.TRUE.equals(task.join())), 4);
        }
        add("mek-qio-search", () -> {
            machineClick(70, 35);
            for (char ch : "1000".toCharArray()) call(screen(), "charTyped", ch, 0);
        }, () -> qioResults() == 1, () -> capture("mek-qio-search"), 7);
        int[] id = new int[1], height = new int[1];
        for (boolean expand : new boolean[]{true, false}) {
            String step = expand ? "mek-qio-expand" : "mek-qio-shrink";
            add(step, () -> {
                if (expand) {
                    id[0] = currentSession().sessionId();
                    height[0] = qioHeight();
                }
                var control = machineLayout().regions().stream().filter(r -> r.exterior() && r.source().height() == 40)
                        .findFirst().orElseThrow();
                clickAt(number(activeWindow, "x") + control.x() + 13,
                        number(activeWindow, "y") + control.y() + (expand ? 9 : 30));
            }, () -> screen() != null && !sessions().isEmpty() && qioHeight() == height[0] + (expand ? 18 : 0), () -> {
                check(step + "-preserved", currentSession().sessionId() == id[0] && qioCount() == total && qioResults() == 1);
                capture(step);
            }, 7);
        }
    }

    private static int qioHeight() {
        return ((com.salts_inventory_update.api.client.desktop.DesktopNativeView)
                field(field(activeWindow, "apiDefinition"), "view")).imageBounds().height();
    }

    private static int qioResults() {
        return ((List<?>) call(currentSession().menu(), "getQIOItemList")).size();
    }

    private static void mekanismSort() {
        Object[] previous = new Object[1];
        for (boolean restore : new boolean[]{false, true}) {
            var step = restore ? "mek-sort-restore" : "mek-sort-toggle";
            add(step, () -> {
                if (!restore) previous[0] = call(currentSession().menu(), "getSortDirection");
                var view = (com.salts_inventory_update.api.client.desktop.DesktopNativeView)
                        field(field(activeWindow, "apiDefinition"), "view");
                var box = view.widgets().stream().filter(w -> w.type().endsWith("GuiDigitalIconToggle"))
                        .findFirst().orElseThrow().bounds();
                machineClick(box.x() + box.width() / 2, box.y() + box.height() / 2);
            }, () -> (call(currentSession().menu(), "getSortDirection") == previous[0]) == restore,
                    () -> capture(step), 6);
        }
    }

    private static void mekanismSmelter() {
        // Two upgrade cells precede the first physical machine slot. A slot
        // background widget must not intercept the real pickup at (64,17).
        int input = 2;
        add("mek-smelter-seed", () -> server(() -> {
            var cell = serverMenu().getSlot(input);
            var sample = new ItemStack(Items.COBBLESTONE, 12);
            if (cell.x != 64 || cell.y != 17 || !cell.mayPlace(sample))
                throw new IllegalStateException("Expected an unpowered smelter input");
            cell.set(sample);
            return true;
        }), () -> taskDone() && currentSession().menu().getSlot(input).getItem().getCount() == 12, () -> {}, 6);
        for (boolean take : new boolean[]{true, false}) {
            String step = take ? "mek-smelter-pickup" : "mek-smelter-return";
            add(step, () -> clickSlot(input, left()),
                    () -> !DesktopContainerClient.hasPendingSlotMutations() && carried() == (take ? 12 : 0),
                    () -> {}, 6);
            add(step + "-server", () -> server(() -> {
                var source = serverMenu().getSlot(input).getItem();
                var cursor = player().inventoryMenu.getCarried();
                var stack = take ? cursor : source;
                return stack.is(Items.COBBLESTONE) && stack.getCount() == 12 && (take ? source : cursor).isEmpty();
            }), InWorldGameplayHarness::taskDone, () -> check(step + "-balance", Boolean.TRUE.equals(task.join())), 4);
        }
        Object[] previous = new Object[1];
        add("mek-smelter-toggle", () -> {
            previous[0] = call(call(currentSession().menu(), "getTileEntity"), "getControlType");
            machineTab(176, 137);
        }, () -> previous[0] != call(call(currentSession().menu(), "getTileEntity"), "getControlType"),
                () -> capture("mek-smelter-redstone"), 8);
        add("mek-smelter-sync", () -> server(() -> call(call(serverMenu(), "getTileEntity"), "getControlType")),
                InWorldGameplayHarness::taskDone, () -> check("mek-smelter-redstone-server",
                        previous[0] != task.join() && call(call(currentSession().menu(), "getTileEntity"),
                                "getControlType") == task.join()), 4);
        add("mek-smelter-panel", () -> machineTab(176, 6),
                () -> machineLayout().regions().stream().anyMatch(r -> r.id().equals("mek-window-0")), () -> {
                    slotPoint(0);
                    slotPoint(1);
                    check("mek-upgrade-window", "UPGRADE".equals(String.valueOf(field(
                            call(currentSession().menu(), "getSelectedWindow"), "type"))));
                    capture("mek-smelter-panel");
                }, 8);
        // The machine installs eight upgrades. The ninth must remain a real,
        // transferable stack in the floating input after the progress cycle.
        add("mek-upgrade-feed", () -> server(() -> {
            var menu = serverMenu();
            var selected = call(menu, "getSelectedWindow", player().getUUID());
            if (selected == null || !"UPGRADE".equals(String.valueOf(field(selected, "type")))
                    || !((java.util.Map<?, ?>)field(menu, "specificTrackedData")).containsKey(2))
                throw new IllegalStateException("Server did not attach the upgrade tracker");
            var speed = (net.minecraft.world.item.Item) registryValue("ITEM", "mekanism:upgrade_speed");
            var stack = new ItemStack(speed, 9);
            if (!menu.getSlot(0).mayPlace(stack)) throw new IllegalStateException("Not an upgrade input");
            menu.getSlot(0).set(stack);
            return true;
        }), () -> taskDone() && currentSession().menu().getSlot(0).getItem().getCount() == 1,
                () -> capture("mek-smelter-installed"), 6);
        for (boolean take : new boolean[]{true, false}) {
            var step = take ? "mek-upgrade-take" : "mek-upgrade-return";
            add(step, () -> clickSlot(0, left()), () -> !DesktopContainerClient.hasPendingSlotMutations()
                    && carried() == (take ? 1 : 0), () -> {}, 6);
            add(step + "-server", () -> server(() -> {
                var cell = serverMenu().getSlot(0).getItem();
                var cursor = player().inventoryMenu.getCarried();
                var stack = take ? cursor : cell;
                return (take ? cell : cursor).isEmpty() && stack.getCount() == 1
                        && stack.getItem() == registryValue("ITEM", "mekanism:upgrade_speed");
            }), InWorldGameplayHarness::taskDone, () -> check(step + "-balance", Boolean.TRUE.equals(task.join())), 4);
        }
        add("mek-panel-dismiss", () -> {
            var panel = machineLayout().regions().stream().filter(r -> r.id().equals("mek-window-0")).findFirst().orElseThrow();
            var context = call(screen(), "apiContext", activeWindow, null, 0, 0);
            clickAt((int) call(context, "contentX") + panel.x() + 10, (int) call(context, "contentY") + panel.y() + 12);
        }, () -> machineLayout().regions().stream().noneMatch(r -> r.id().startsWith("mek-window-")),
                () -> slotPoint(input), 6);
        add("mek-panel-closed", () -> server(() -> call(serverMenu(), "getSelectedWindow", player().getUUID()) == null
                        && !((java.util.Map<?, ?>) field(serverMenu(), "specificTrackedData")).containsKey(2)),
                InWorldGameplayHarness::taskDone, () -> check("mek-upgrade-untracked", Boolean.TRUE.equals(task.join())), 4);
    }

    private static String meterMode(AbstractContainerMenu menu, boolean legacy) {
        return ((Enum<?>) (legacy ? call(call(menu, "getEntity"), "getMode") : call(menu, "getTransferMode"))).name();
    }

    private static void meterActions() {
        boolean legacy = VersionInfo.MINECRAFT_VERSION.equals("1.20.1");
        String changed = legacy ? "CONSUMER" : "TRANSFER";
        String initial = legacy ? "TRANSFER" : "SPLIT";
        add("meter-mode", () -> machineClick(legacy ? 167 : 129, legacy ? 96 : 61),
                () -> changed.equals(meterMode(currentSession().menu(), legacy)), () -> capture("meter-transfer"), 8);
        add("meter-verify", () -> server(() -> changed.equals(meterMode(serverMenu(), legacy))),
                InWorldGameplayHarness::taskDone, () -> check("meter-server", Boolean.TRUE.equals(task.join())), 4);
        add("meter-restore", () -> machineClick(legacy ? 167 : 129, legacy ? 96 : 47),
                () -> initial.equals(meterMode(currentSession().menu(), legacy)), () -> {}, 8);
        add("meter-restored", () -> server(() -> initial.equals(meterMode(serverMenu(), legacy))),
                InWorldGameplayHarness::taskDone, () -> check("meter-server-restored", Boolean.TRUE.equals(task.join())), 4);
        if (legacy) return;
        meterTab("GRAPH", 140);
        meterTab("REDSTONE", 167);
        meterTab("CONFIGURATION", 114);
    }

    private static void meterTab(String tab, int x) {
        String name = "meter-" + tab.toLowerCase(java.util.Locale.ROOT);
        add(name + "-open", () -> machineClick(x, -9),
                () -> tab.equals(((Enum<?>) field(field(field(activeWindow, "apiState"), "screen"), "currentTab")).name()),
                () -> capture(name), 6);
    }

    private static String pylonState(AbstractContainerMenu menu, String getter) {
        return ((net.minecraft.network.chat.Component) call(menu, getter)).getString();
    }

    private static void pylonActions(String label) {
        var state = new String[2];
        add(label + "-disable", () -> {
            state[0] = pylonState(currentSession().menu(), "getWorkComponent");
            machineClick(154, 14);
        }, () -> !state[0].equals(pylonState(currentSession().menu(), "getWorkComponent")),
                () -> capture(label + "-disabled"), 6);
        if (label.equals("pylon-harvester")) {
            add(label + "-range", () -> {
                state[1] = pylonState(currentSession().menu(), "getRangeComponent");
                machineClick(127, 14);
            }, () -> !state[1].equals(pylonState(currentSession().menu(), "getRangeComponent")), () -> {}, 6);
            add(label + "-hoe", () -> {
                if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
                server(() -> {
                    player().getInventory().setItem(9, new ItemStack(Items.IRON_HOE));
                    player().inventoryMenu.broadcastChanges();
                    return null;
                });
            }, () -> taskDone() && windowKind("INVENTORY") != null && mc.player.getInventory().getItem(9).is(Items.IRON_HOE),
                    () -> {}, 6);
            add(label + "-focus", () -> screen().workspaceAccess().windows().stream().map(DesktopWorkspaceWindow::handle)
                    .filter(handle -> handle.state().instanceId().equals(field(activeWindow, "apiInstanceId")))
                    .findFirst().orElseThrow().request(DesktopWindowAction.FOCUS),
                    () -> call(screen(), "focusedWindow") == activeWindow, () -> {}, 4);
            add(label + "-insert", () -> {
                var point = slotPoint(0, 9, windowKind("INVENTORY"));
                HostedInput.shiftClick(screen(), VersionInfo.MINECRAFT_VERSION, point[0], point[1]);
            }, () -> currentSession().menu().getSlot(0).getItem().is(Items.IRON_HOE)
                    && mc.player.getInventory().getItem(9).isEmpty() && carried() == 0, () -> capture(label + "-tool"), 7);
        }
        add(label + "-sync", () -> server(() -> {
            var menu = serverMenu();
            return !state[0].equals(pylonState(menu, "getWorkComponent"))
                    && (state[1] == null || (!state[1].equals(pylonState(menu, "getRangeComponent"))
                    && menu.getSlot(0).getItem().is(Items.IRON_HOE) && player().getInventory().getItem(9).isEmpty()));
        }), InWorldGameplayHarness::taskDone, () -> check(label + "-authority", Boolean.TRUE.equals(task.join())), 5);
        if (label.equals("pylon-harvester")) {
            add(label + "-extract", () -> {
                var point = slotPoint(0);
                HostedInput.shiftClick(screen(), VersionInfo.MINECRAFT_VERSION, point[0], point[1]);
            }, () -> !currentSession().menu().getSlot(0).hasItem() && carried() == 0
                    && mc.player.getInventory().countItem(Items.IRON_HOE) == 1, () -> {}, 6);
        }
        add(label + "-enable", () -> machineClick(154, 14),
                () -> state[0].equals(pylonState(currentSession().menu(), "getWorkComponent")), () -> {}, 6);
    }

    private static void autoCarvingActions() {
        add("carving-auto-load", () -> server(() -> {
            var menu = serverMenu();
            menu.getSlot(12).set(new ItemStack(Items.STONE));
            menu.getSlot(13).set(new ItemStack((net.minecraft.world.item.Item) registryValue("ITEM", "chisel:chisel_iron")));
            menu.broadcastChanges();
            return true;
        }), () -> taskDone() && currentSession().menu().getSlot(12).getItem().is(Items.STONE)
                && currentSession().menu().getSlot(13).hasItem(), () -> {}, 6);
        add("carving-auto-picker", () -> machineClick(88, 15),
                () -> machineLayout().regions().stream().anyMatch(r -> r.id().equals("picker")),
                () -> capture("carving-picker"), 10);
        add("carving-auto-select", () -> {
            var picker = machineLayout().regions().stream().filter(r -> r.id().equals("picker")).findFirst().orElseThrow();
            double x = number(activeWindow, "x") + picker.x() + 48;
            double y = number(activeWindow, "y") + picker.y() + 44;
            check("carving-picker-visible", x >= 0 && y >= 0 && x < number(screen(), "width") && y < number(screen(), "height"));
            clickAt(x, y);
        }, () -> {
            var template = currentSession().menu().getSlot(12).getItem();
            return template.getCount() == 1 && !template.is(Items.STONE);
        }, () -> capture("carving-template"), 10);
        var result = new ItemStack[1];
        add("carving-auto-confirm", () -> {
            result[0] = currentSession().menu().getSlot(12).getItem().copy();
            server(() -> serverMenu().getSlot(12).getItem().is(result[0].getItem())
                    && serverMenu().getSlot(12).getItem().getCount() == 1
                    && serverMenu().getSlot(13).getItem().getDamageValue() == 1);
        }, InWorldGameplayHarness::taskDone, () -> check("carving-template-server", Boolean.TRUE.equals(task.join())), 5);
        add("carving-picker-close", () -> machineClick(88, 15),
                () -> machineLayout().regions().stream().noneMatch(r -> r.id().equals("picker")), () -> {}, 6);
        add("carving-narrow", () -> {
            call(mc.getWindow(), "setWindowed", 1080, 780);
            mc.options.guiScale().set(3);
            resizeHudGui();
        }, () -> mc.getWindow().getGuiScaledWidth() < 379, () -> {}, 10);
        add("carving-narrow-open", () -> machineClick(88, 15),
                () -> machineLayout().regions().stream().anyMatch(r -> r.id().equals("picker")), () -> {}, 10);
        java.util.function.Supplier<net.minecraft.client.gui.components.EditBox> search = () ->
                (net.minecraft.client.gui.components.EditBox) field(field(field(activeWindow, "apiState"), "screen"), "searchBox");
        add("carving-narrow-search", () -> {
            var picker = machineLayout().regions().stream().filter(r -> r.id().equals("picker")).findFirst().orElseThrow();
            double x = number(activeWindow, "x") + picker.x();
            double y = number(activeWindow, "y") + picker.y();
            check("carving-narrow-visible", x >= 0 && y >= 0 && x + picker.source().width() <= number(activeWindow, "x")
                    && y + picker.source().height() <= number(screen(), "height"));
            clickAt(x + 46, y + 21);
            CreativeInput.type(screen(), "stone", VersionInfo.MINECRAFT_VERSION.equals("1.21.1"));
        }, () -> search.get().getValue().equals("stone"), () -> capture("carving-narrow-search"), 8);
        add("carving-resize-open", () -> {
            call(mc.getWindow(), "setWindowed", 1280, 900);
            mc.options.guiScale().set(2);
            resizeHudGui();
        }, () -> mc.getWindow().getGuiScaledWidth() == 640 && search.get().isVisible()
                && search.get().getValue().equals("stone")
                && machineLayout().regions().stream().anyMatch(r -> r.id().equals("picker")),
                () -> capture("carving-resize-open"), 10);
        add("carving-resized-close", () -> machineClick(88, 15),
                () -> machineLayout().regions().stream().noneMatch(r -> r.id().equals("picker")),
                () -> check("carving-resize-balance", currentSession().menu().getSlot(13).getItem().getDamageValue() == 1
                        && currentSession().menu().getSlot(12).getItem().is(result[0].getItem()) && carried() == 0), 6);
    }

    private static void carvingActions(boolean team) {
        int input = team ? 54 : 0, variant = team ? 1 : 2;
        add("carving-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null, () -> {}, 5);
        add("carving-take", () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == 13, () -> {}, 6);
        add("carving-loaded", () -> clickSlot(input, 0), () -> carried() == 0
                && currentSession().menu().getSlot(input).getItem().getCount() == 13
                && currentSession().menu().getSlot(variant).hasItem(), () -> capture("carving-loaded"), 12);
        var selected = new ItemStack[1];
        add("carving-select", () -> {
            selected[0] = currentSession().menu().getSlot(variant).getItem().copy();
            clickSlot(variant, 0);
        }, () -> team ? currentSession().menu().getSlot(input).getItem().is(selected[0].getItem())
                      : carried() == 13, () -> capture("carving-selected"), 10);
        if (!team) add("carving-store", InWorldGameplayHarness::storeInPlayer, () -> carried() == 0, () -> {}, 6);
        add("carving-verify", () -> server(() -> {
            var in = serverMenu().getSlot(input).getItem();
            var result = team ? in : player().getInventory().getItem(9);
            return result.getCount() == 13 && result.is(selected[0].getItem()) && !result.is(Items.STONE)
                    && (team || in.isEmpty()) && player().getInventory().getItem(10).getCount() == 5;
        }), InWorldGameplayHarness::taskDone, () -> check("carving-server", Boolean.TRUE.equals(task.join())), 5);
    }

    private static void chiselActions(String label) {
        boolean chipped = label.equals("pack-chipped");
        boolean create = label.equals("pack-create");
        String query = chipped ? "stone mini tiles" : create ? "cut limestone bricks" : "";
        String result = chipped ? "chipped:stone_mini_tiles" : create ? "create:cut_limestone_bricks"
                : "minecraft:stone_bricks";
        add(label + "-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
        }, () -> windowKind("INVENTORY") != null, () -> {}, 5);
        add(label + "-take", () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        }, () -> carried() == 13, () -> {}, 6);
        add(label + "-loaded", () -> machineClick(194, 121), () -> carried() == 0
                && currentSession().menu().getSlot(0).getItem().getCount() == 13, () -> capture(label + "-loaded"), 10);
        boolean classic = Set.of("1.20.1", "1.21.1").contains(VersionInfo.MINECRAFT_VERSION);
        String filter = query.isEmpty() ? "stone bricks" : query;
        add(label + "-search", () -> {
            machineClick(38, 25);
            CreativeInput.type(screen(), filter, classic);
        }, () -> filter.equals(field(ClassFor("com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen"),
                "searchText")), () -> capture(label + "-search"), 8);
        if (query.isEmpty()) clearChiselSearch(label, filter, classic);
        String selection = label + (query.isEmpty() ? "-bricks" : "-selected");
        add(selection, () -> {
            int index = query.isEmpty() ? 1 : 0;
            if (chipped) {
                // "Smooth Stone Mini Tiles" also matches this query. Press the
                // actual Stone Mini Tiles button regardless of recipe order.
                var root = call(field(field(activeWindow, "apiState"), "screen"), "getWidget");
                var entries = (List<?>) field(root, "visibleEntries");
                var target = registryValue("ITEM", result);
                while (index < entries.size()) {
                    var entry = entries.get(index);
                    if (Boolean.TRUE.equals(call(entry, "hasItem", false))
                            && call(call(entry, "getItem", false), "item") == target) break;
                    index++;
                }
                if (index >= Math.min(30, entries.size()))
                    throw new IllegalStateException("No visible " + result + " in " + entries.size() + " matches");
            }
            machineClick(20 + 20 * (index % 6), 46 + 22 * (index / 6));
        },
                () -> currentSession().menu().getSlot(0).getItem().getItem() == registryValue("ITEM", result),
                () -> capture(selection), 8);
        add(label + "-all", () -> machineClick(167, 121),
                () -> mc.player.getInventory().getItem(10).getItem() == registryValue("ITEM", result),
                () -> capture(label + "-all"), 8);
        add(label + "-verify", () -> server(() -> {
            var selected = serverMenu().getSlot(0).getItem();
            var converted = player().getInventory().getItem(10);
            var item = registryValue("ITEM", result);
            return selected.getItem() == item && selected.getCount() == 13
                    && converted.getItem() == item && converted.getCount() == 5
                    && serverMenu().getCarried().isEmpty();
        }), InWorldGameplayHarness::taskDone, () -> check(label + "-server", Boolean.TRUE.equals(task.join())), 4);
        if (!query.isEmpty()) clearChiselSearch(label, filter, classic);
    }

    private static void clearChiselSearch(String label, String query, boolean classic) {
        add(label + "-clear", () -> {
            machineClick(38, 25);
            try {
                CreativeInput.key(screen(), 269, classic);
                for (int i = 0; i < query.length(); i++) CreativeInput.key(screen(), 259, classic);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException("Could not clear chisel search", failure);
            }
        }, () -> "".equals(field(ClassFor("com.supermartijn642.rechiseled.screen.BaseChiselingContainerScreen"),
                "searchText")), () -> capture(label + "-clear"), 5);
    }

    private static void magnetActions(String label, boolean held) {
        int[] before = new int[1];
        for (boolean restore : new boolean[]{false, true}) {
            String action = restore ? "restore" : "change";
            add(label + "-" + action, () -> {
                if (!restore) before[0] = MagnetFixture.value(mc.level, origin, mc.player, held);
                machineClick(MagnetFixture.x(held), MagnetFixture.y(held, restore));
            }, () -> (MagnetFixture.value(mc.level, origin, mc.player, held) == before[0]) == restore, () -> {
                if (!restore) capture(label + "-changed");
            }, 9);
            add(label + "-sync-" + action, () -> server(() -> MagnetFixture.value(serverLevel(), origin, player(), held)),
                    InWorldGameplayHarness::taskDone, () -> check(label + "-server-" + action,
                            task.join().equals(MagnetFixture.value(mc.level, origin, mc.player, held))
                                    && (task.join().equals(before[0]) == restore) && carried() == 0), 5);
        }
    }

    private static void magnetFilter(String label) {
        add(label + "-inventory", () -> {
            if (windowKind("INVENTORY") == null) InventoryDesktopScreen.openOrToggleInventory(mc);
            server(() -> {
                player().getInventory().setItem(9, new ItemStack(Items.DIRT, 13));
                player().inventoryMenu.broadcastFullState();
                return null;
            });
        }, () -> taskDone() && windowKind("INVENTORY") != null && mc.player.getInventory().getItem(9).getCount() == 13,
                () -> {}, 8);
        Runnable sample = () -> {
            var point = slotPoint(0, 9, windowKind("INVENTORY"));
            clickAt(point[0], point[1]);
        };
        add(label + "-take", sample, () -> carried() == 13, () -> {}, 6);
        add(label + "-set", () -> clickSlot(0, left()), () -> !DesktopContainerClient.hasPendingSlotMutations()
                && currentSession().menu().getSlot(0).getItem().is(Items.DIRT), () -> {
            check(label + "-filter-copy", carried() == 13 && currentSession().menu().getSlot(0).getItem().getCount() == 1);
            capture(label + "-filter");
        }, 6);
        add(label + "-return", sample, () -> carried() == 0, () -> {}, 6);
        add(label + "-verify", () -> server(() -> serverMenu().getSlot(0).getItem().is(Items.DIRT)
                && player().getInventory().getItem(9).getCount() == 13), InWorldGameplayHarness::taskDone,
                () -> check(label + "-filter-server", Boolean.TRUE.equals(task.join())), 5);
        add(label + "-clear", () -> clickSlot(0, left()), () -> !DesktopContainerClient.hasPendingSlotMutations()
                && !currentSession().menu().getSlot(0).hasItem(), () -> {}, 6);
        add(label + "-verify-clear", () -> server(() -> !serverMenu().getSlot(0).hasItem()
                && player().getInventory().getItem(9).getCount() == 13), InWorldGameplayHarness::taskDone,
                () -> check(label + "-filter-clear", Boolean.TRUE.equals(task.join()) && carried() == 0), 5);
    }

    private static void addModuleTweaker() {
        var tool = (net.minecraft.world.item.Item) registryValue("ITEM", "mekanism:meka_tool");
        var helmet = (net.minecraft.world.item.Item) registryValue("ITEM", "mekanism:mekasuit_helmet");
        add("mek-equip", () -> server(() -> {
            MekanismDevices.equip(player(), tool, helmet);
            return null;
        }), () -> taskDone() && nativeScreen() == null && MekanismDevices.equipped(mc.player, tool, helmet), () -> {}, 6);
        add("mek-module", MekanismDevices::moduleKey, () -> sessions().size() == 1, () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check("mek-module-captured-session", activeWindow != null && mc.player.containerMenu == mc.player.inventoryMenu);
            check("mek-module-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
            check("mek-module-api-definition", field(activeWindow, "apiDefinition") != null);
            check("mek-module-menu", activeSession.menu().getType() == registryValue("MENU", "mekanism:module_tweaker"));
            capture("mek-module");
        }, 10);
        add("mek-options", () -> {
            machineClick(84, 169);
            machineClick(90, 145);
        }, () -> machineLayout().regions().stream().anyMatch(r -> r.id().equals("mek-window-0")),
                () -> capture("mek-options"), 8);
        add("mek-module-check", () -> server(() -> MekanismDevices.equipped(player(), tool, helmet)),
                InWorldGameplayHarness::taskDone, () -> check("mek-module-select-only", Boolean.TRUE.equals(task.join())
                        && MekanismDevices.equipped(mc.player, tool, helmet) && carried() == 0), 3);
        add("mek-module-close", InWorldGameplayHarness::closeWindows, () -> sessions().isEmpty(),
                () -> check("mek-module-session-closed", mc.player.containerMenu == mc.player.inventoryMenu
                        && carried() == 0 && MekanismDevices.equipped(mc.player, tool, helmet)), 6);
    }

    private static void addRobit() {
        var entity = new java.util.concurrent.atomic.AtomicInteger(-1);
        add("mek-deploy", () -> server(() -> MekanismDevices.deploy(serverLevel(), player(), origin,
                (net.minecraft.world.level.block.Block) registryValue("BLOCK", "mekanism:chargepad"),
                (net.minecraft.world.item.Item) registryValue("ITEM", MekanismDevices.ROBIT))),
                () -> taskDone() && mc.player.getMainHandItem().isEmpty() && mc.level.getEntity((int) task.join()) != null,
                () -> entity.set((int) task.join()), 10);
        add("mek-robit", () -> MekanismDevices.interact(mc, entity.get()), () -> sessions().size() == 1, () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check("mek-robit-captured-session", activeWindow != null && mc.player.containerMenu == mc.player.inventoryMenu);
            check("mek-robit-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
            check("mek-robit-api-definition", field(activeWindow, "apiDefinition") != null);
            check("mek-robit-menu", activeSession.menu().getType() == registryValue("MENU", "mekanism:main_robit"));
            capture("mek-robit");
        }, 12);
        boolean[] before = new boolean[1];
        add("mek-robit-drop", () -> {
            before[0] = MekanismDevices.pickup(mc.level, entity.get());
            machineClick(161, 44);
        }, () -> MekanismDevices.pickup(mc.level, entity.get()) != before[0], () -> capture("mek-robit-drop"), 8);
        add("mek-robit-sync", () -> server(() -> MekanismDevices.pickup(serverLevel(), entity.get())),
                InWorldGameplayHarness::taskDone, () -> check("mek-robit-drop-server", !task.join().equals(before[0])), 4);
        for (var page : MekanismStructures.pages("mek-robit")) {
            machinePage(page.label(), () -> {
                var bar = machineLayout().regions().stream().filter(r -> r.exterior()
                        && r.source().x() == 176 && r.source().y() == 6).findFirst().orElseThrow();
                clickAt(number(activeWindow, "x") + bar.x() + page.x() - bar.source().x(),
                        number(activeWindow, "y") + bar.y() + page.y() - bar.source().y());
            }, page.menu());
        }
        add("mek-robit-remove", () -> server(() -> {
            serverLevel().getEntity(entity.get()).discard();
            return null;
        }), () -> taskDone() && sessions().isEmpty() && mc.level.getEntity(entity.get()) == null,
                () -> check("mek-robit-session-closed", mc.player.containerMenu == mc.player.inventoryMenu), 8);
    }

    private static void addBatteryCart(EnergizedFixture.Cart cart) {
        String label = cart.label;
        var entity = new java.util.concurrent.atomic.AtomicInteger(-1);
        add("place-" + label, () -> server(() -> cart.place(serverLevel(), player(), origin)),
                () -> taskDone() && mc.player.getMainHandItem().isEmpty() && mc.level.getEntity((int) task.join()) != null,
                () -> entity.set((int) task.join()), 8);
        add("use-" + label, () -> {
            var vehicle = mc.level.getEntity(entity.get());
            call(mc.gameMode, "interact", mc.player, vehicle, new net.minecraft.world.phys.EntityHitResult(vehicle),
                    net.minecraft.world.InteractionHand.MAIN_HAND);
        }, () -> sessions().size() == 1, () -> {
            activeSession = sessions().get(0);
            activeWindow = windowSession(activeSession.sessionId());
            check(label + "-captured-session", activeWindow != null && mc.player.containerMenu == mc.player.inventoryMenu);
            check(label + "-menu-type", currentSession().menu().getType() == registryValue("MENU", cart.menu));
            check(label + "-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
            check(label + "-api-definition", field(activeWindow, "apiDefinition") != null);
            capture(label);
        }, 12);
        add("remove-" + label, () -> server(() -> {
            serverLevel().getEntity(entity.get()).discard();
            return null;
        }), () -> taskDone() && sessions().isEmpty() && mc.level.getEntity(entity.get()) == null,
                () -> check(label + "-session-closed", mc.player.containerMenu == mc.player.inventoryMenu), 7);
    }

    private static void addItemIntegration(String label,String itemId){
        boolean energy = SCENARIO.equals("energized");
        boolean filter = SCENARIO.equals("endfilter");
        boolean device = SCENARIO.equals("mekdevices");
        boolean magnet = itemId.equals(MagnetFixture.ITEM);
        boolean chisel = itemId.equals("rechiseled:chisel");
        boolean carving = label.equals("carving-tool");
        boolean book = label.startsWith("cookbook-");
        boolean learner = itemId.equals(NeuralFixture.LEARNER);
        boolean protect = energy || filter || device || magnet || chisel || carving || learner || book;
        boolean sneak = magnet || filter || itemId.equals(EnergizedFixture.TELEPORTER) || itemId.equals(MekanismDevices.DICTIONARY);
        boolean aeTool = AE_ADDONS;
        boolean mounted = aeTool && (label.startsWith("ae2-part-") || itemId.equals(AeKeyFixture.SOULS));
        BooleanSupplier ready = () -> {
            var item = (net.minecraft.world.item.Item) registryValue("ITEM", itemId);
            return mounted ? AePartFixture.ready(mc, AeRequesterFixture.part(origin, itemId), item) : mc.player.getMainHandItem().getItem() == item;
        };
        add("seed-"+label,()->{
            closeWindows();server(()->{
                var p=player();Object item=registryValue("ITEM",itemId);
                if(item==null)throw new IllegalStateException("Missing fixture item "+itemId);
                if (mounted && itemId.equals(AeKeyFixture.SOULS)) {
                    AeKeyFixture.connectLaser(mc.getSingleplayerServer(), p, origin, AeNetworkProbe::item);
                    return null;
                }
                if (mounted) {
                    AePartFixture.mount(mc.getSingleplayerServer(), p, AeRequesterFixture.part(origin, itemId), itemId,
                            id -> (net.minecraft.world.item.Item) registryValue("ITEM", id));
                    return null;
                }
                if (aeTool && (AeKeyFixture.portable(itemId) || itemId.equals(AeRequesterFixture.WIRELESS) || SCENARIO.equals("aearcane")
                        || WirelessTerminalFixture.items(VersionInfo.MINECRAFT_VERSION, AE_FABRIC).contains(itemId))) {
                    WirelessTerminalFixture.prepare(mc.getSingleplayerServer(), p, origin, itemId, label,
                            VersionInfo.MINECRAFT_VERSION, true,
                            id -> (net.minecraft.world.item.Item) registryValue("ITEM", id));
                    return null;
                }
                ItemStack stack=new ItemStack((net.minecraft.world.item.Item)item);
                if (itemId.equals(MekanismDevices.READER))
                    MekanismDevices.powerReader(serverLevel(p), p, stack,
                            (net.minecraft.world.level.block.Block) registryValue("BLOCK", "mekanism:seismic_vibrator"));
                if (filter && EnderIoFixture.edit(itemId) != null)
                    p.getInventory().setItem(9, EnderIoFixture.edit(itemId).sample());
                if (book) KitchenFixture.ingredients(p);
                if (chisel || carving) {
                    var block = label.equals("pack-create")
                            ? (net.minecraft.world.item.Item) registryValue("ITEM", "create:limestone") : Items.STONE;
                    p.getInventory().setItem(9, new ItemStack(block, 13));
                    p.getInventory().setItem(10, new ItemStack(block, 5));
                }
                if (energy) p.getInventory().setItem(9, new ItemStack(
                        (net.minecraft.world.item.Item) registryValue("ITEM", EnergizedFixture.insert(itemId))));
                if(label.equals("sophisticated-backpack")){
                    Class<?> wrapperType=ClassFor("net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.BackpackWrapper");
                    Object wrapper;
                    try { wrapper=call(wrapperType,"fromStack",stack); }
                    catch(IllegalArgumentException legacy) { wrapper=construct(wrapperType,stack); }
                    call(wrapper,"getInventoryHandler");
                    if(((Optional<?>)call(wrapper,"getContentsUuid")).isEmpty())call(wrapper,"setContentsUuid",UUID.randomUUID());
                }
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,stack);
                p.inventoryMenu.broadcastFullState();return null;
            });
        },()->taskDone() && ready.getAsBoolean(),
                ()->{},mounted ? 14 : WirelessTerminalFixture.startsGrid(itemId) ? 35 : 8);
        // A new unowned device claims its user on first use and opens on second use.
        if (device && MekanismDevices.claim(itemId)) add("claim-" + label,
                () -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND),
                () -> sessions().isEmpty() && ready.getAsBoolean(), () -> {}, 10);
        if (sneak) add("sneak-" + label, () -> mc.options.keyShift.setDown(true),
                () -> mc.player.isShiftKeyDown(), () -> {}, 6);
        add("open-"+label,()->{
            if (aeTool || protect) {
                if (mounted) AePartFixture.use(mc, AeRequesterFixture.part(origin, itemId));
                else mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
                return;
            }
            server(()->{
                var p=player();Object item=p.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND).getItem();
                if(label.equals("toms-inventory_configurator"))call(item,"onRightClick",p,p.getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND),networkStoragePos,net.minecraft.world.InteractionHand.MAIN_HAND);
                else call(item,"use",serverLevel(p),p,net.minecraft.world.InteractionHand.MAIN_HAND);return null;
            });
        },()->taskDone()&&!sessions().isEmpty(),()->{
            activeSession=sessions().get(sessions().size()-1);activeWindow=windowSession(activeSession.sessionId());
            if (sneak) mc.options.keyShift.setDown(false);
            if (protect) {
                check(label + "-client-lock", com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player));
            }
            if (aeTool || protect) {
                check(label + "-captured-session", activeWindow != null && currentSession().menu() != null);
                String menu = SCENARIO.equals("aekeys") ? AeKeyFixture.menu(itemId)
                        : SCENARIO.equals("aearcane") ? AeKeyFixture.arcaneMenu(itemId)
                        : carving ? (itemId.equals("chisel:chisel") ? "chisel:chisel_screen_handler" : "chisel:chisel")
                        : chisel ? "rechiseled:chisel_container"
                        : book ? itemId.replace("no_filter_edition", "no_filter_book")
                        : magnet ? "simplemagnets:container"
                        : device ? MekanismDevices.menu(itemId)
                        : filter ? EnderIoFixture.filterMenu(itemId) : (energy || learner) ? itemId : mounted ? AePartFixture.menu(itemId, VersionInfo.MINECRAFT_VERSION)
                        : WirelessTerminalFixture.menu(itemId, VersionInfo.MINECRAFT_VERSION);
                check(label + (protect ? "-menu-type" : "-item-menu"), currentSession().menu().getType() == registryValue("MENU", menu)
                        && ready.getAsBoolean());
                if (label.equals("ae2-part-active_formation_plane")) {
                    check(label + "-placement-mode", call(currentSession().menu(), "getPlaceMode") instanceof Enum<?>);
                }
                check(label + "-window-size-positive", number(activeWindow, "width") > 0 && number(activeWindow, "height") > 0);
            }
            check(label+"-api-definition",field(activeWindow,"apiDefinition")!=null);
            if(label.equals("toms-tag_item_filter")) {
                Object context=call(screen(),"apiContext",activeWindow,null,0,0);
                check("tag-filter-panels-inside-frame",((Number)call(context,"contentX")).doubleValue()+164<=number(activeWindow,"x")+number(activeWindow,"width")-4
                    && ((Number)call(context,"contentY")).doubleValue()+60<=number(activeWindow,"y")+number(activeWindow,"height")-4);
            }
            capture(label);
        },15);
        if (protect) add("source-" + label, () -> server(() ->
                com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(player())),
                InWorldGameplayHarness::taskDone, () -> check(label + "-server-lock", Boolean.TRUE.equals(task.join())), 4);
        if (filter && EnderIoFixture.edit(itemId) != null)
            editEnderFilter(label, EnderIoFixture.edit(itemId));
        if (carving) carvingActions(itemId.equals("chisel:chisel_iron"));
        if (chisel) chiselActions(label);
        if (magnet) {
            magnetActions(label, true);
            magnetFilter(label);
        }
        if (filter) for (var signal : EnderIoFixture.signals(label)) {
            add(signal.label, () -> {
                var menu = currentSession().menu();
                signal.start(menu);
                int x = number(activeWindow, "x") + number(activeWindow, "width") / 2 - 81 + signal.x;
                int y = number(activeWindow, "y") + 20 + signal.y;
                if (signal.number()) {
                    clickAt(x + 25, y);
                    EnderIoFixture.typeName(screen(), "7");
                    clickAt(x, y + 21);
                } else {
                    scroll(x, y, -1.0);
                }
            }, () -> signal.changed(currentSession().menu()) && !DesktopContainerClient.hasPendingSlotMutations(),
                    () -> capture(signal.label), 8);
            add(signal.label + "-sync", () -> server(() -> signal.stored(serverMenu())), InWorldGameplayHarness::taskDone,
                    () -> check(signal.label + "-server", Boolean.TRUE.equals(task.join())), 6);
        }
        if (itemId.equals(MekanismDevices.DASHBOARD)) {
            machinePage("mek-portable-frequency", () -> machineTab(-26, 6), "mekanism:qio_frequency_select_item");
            machinePage("mek-portable-return", () -> machineClick(13, 13), "mekanism:portable_qio_dashboard");
        }
        if (book) addCookbookControls(label);
        if (learner) addNeuralControls(label, itemId);
        if (energy) insertAndReopen(label, itemId, ready);
        if (label.equals("ae2-pattern_modifier")) AdvancedAeProbe.patternPages(itemId);
        if (label.equals("ae2-void_cell")) AdvancedAeProbe.voidMode();
        for (var edit : AePartFixture.flowEdits(itemId)) {
            add(edit.label, () -> edit.press((net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>)
                    AdvancedAeProbe.content(), (x, y) -> {
                check(edit.label + "-hit", call(screen(), "windowAt", x.doubleValue(), y.doubleValue()) == activeWindow);
                clickAt(x, y);
            }), () -> edit.changed(currentSession().menu()), () -> capture(edit.label), 7);
            add(edit.label + "-server", () -> server(() -> edit.stored(serverMenu())), InWorldGameplayHarness::taskDone,
                    () -> check(edit.label + "-authority", Boolean.TRUE.equals(task.join())), 3);
        }
        if (AePartFixture.FLOW_TERMINAL.equals(itemId)) {
            add(label + "-refresh", () -> {}, () -> AePartFixture.receivedFlowSnapshot(AdvancedAeProbe.content()),
                    () -> check(label + "-snapshot", sessions().size() == 1
                            && mc.player.containerMenu == mc.player.inventoryMenu), 6);
            AdvancedAeProbe.flowHistory();
        }
        if (aeTool) AdvancedAeProbe.checkHeader(label);
        if (SCENARIO.equals("aekeys") || itemId.equals(AeKeyFixture.ESSENTIA)) AdvancedAeProbe.keyCatalog(label, itemId);
        if (itemId.equals(AeKeyFixture.ARCANE_WT)) ScansProbe.arcane();
        if (SCENARIO.equals("aearcane")) AdvancedAeProbe.arcaneActions(itemId);
        if (aeTool) AdvancedAeProbe.wirelessActions(label, itemId);
        if(label.equals("sophisticated-backpack")){
            addDrag("backpack-left-drag",left(),30,List.of(10,10,10));
            addDrag("backpack-right-drag",right(),30,List.of(1,1,1));
            addSophisticatedUpgrade();
            addSophisticatedSettings();
        }
        add("close-"+label,InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->{
            if (aeTool || protect) check(label + "-session-closed", sessions().isEmpty());
            if (protect) check(label + "-released", ready.getAsBoolean() && carried() == 0
                    && !com.salts_inventory_update.api.desktop.DesktopItemSources.isSelectedSlotLocked(mc.player));
        },5);
    }
    private static void addSophisticatedUpgrade(){
        add("backpack-crafting-upgrade-seed",()->server(()->{
            var item=(net.minecraft.world.item.Item)registryValue("ITEM","sophisticatedbackpacks:crafting_upgrade");
            if(item==null)throw new IllegalStateException("Crafting upgrade fixture missing");
            player().getInventory().setItem(9,new ItemStack(item));player().inventoryMenu.broadcastFullState();return null;
        }),()->taskDone()&&mc.player.inventoryMenu.getSlot(9).getItem().getItem()==registryValue("ITEM","sophisticatedbackpacks:crafting_upgrade"),()->{},8);
        add("backpack-crafting-upgrade-pickup",()->{
            if(windowKind("INVENTORY")==null)InventoryDesktopScreen.openOrToggleInventory(mc);
            Object w=windowKind("INVENTORY");double x=number(w,"x")+22,y=number(w,"y")+5;
            double dx=16-number(w,"x"),dy=260-number(w,"y");
            mouse("mouseClicked",x,y,left(),0,0);mouse("mouseDragged",x+dx,y+dy,left(),dx,dy);mouse("mouseReleased",x+dx,y+dy,left(),0,0);
            var point=slotPoint(0,9,w);clickAt(point[0],point[1]);
        },()->carried()==1,()->{},8);
        add("backpack-crafting-upgrade-install",()->{
            Slot slot=(Slot)((List<?>)field(currentSession().menu(),"upgradeSlots")).get(0);
            int id=com.salts_inventory_update.api.desktop.DesktopMenuBindings.indexOf(currentSession().menu(),slot);clickSlot(id,left());
        },()->carried()==0&&DesktopContainerClient.canDispatchOptimisticMutationNow(),()->{
            check("upgrade-client-logical-slot",!com.salts_inventory_update.api.desktop.DesktopMenuBindings.slot(currentSession().menu(),
                com.salts_inventory_update.api.desktop.DesktopMenuBindings.indexOf(currentSession().menu(),(Slot)((List<?>)field(currentSession().menu(),"upgradeSlots")).get(0))).getItem().isEmpty());
            var actual=server(()->!((Slot)((List<?>)field(serverMenu(),"upgradeSlots")).get(0)).getItem().isEmpty());
            addFirst("backpack-upgrade-authoritative",()->{},actual::isDone,()->check("upgrade-installed-on-server",(Boolean)actual.join()),3);capture("backpack-upgrade-installed");
        },12);
        add("backpack-crafting-upgrade-tab",()->{
            Object state=field(windowSession(activeSession.sessionId()),"apiState");Object tabs=call(call(field(state,"access"),"components"),"sideTabs");
            Object tab=((List<?>)call(tabs,"children")).stream().filter(t->t.getClass().getSimpleName().contains("CraftingUpgradeTab")).findFirst().orElseThrow();
            clickAt(((Number)call(tab,"getX")).doubleValue()+8,((Number)call(tab,"getY")).doubleValue()+8);
        },()->{
            Object state=field(windowSession(activeSession.sessionId()),"apiState");Object tabs=call(call(field(state,"access"),"components"),"sideTabs");
            return ((Optional<?>)call(tabs,"getOpenTab")).isPresent();
        },()->{
            check("crafting-tab-hosted-position-hook",ClassFor("com.salts_inventory_update.compat.sophisticated.client.SophisticatedHostedPositionAccess").isInstance(sophisticatedCraftingTab()));
            capture("backpack-crafting-upgrade-panel");
        },12);
        if(VersionInfo.MINECRAFT_VERSION.equals("26.1.2")) addSophisticatedPopupGeometry();
    }
    private static Object sophisticatedCraftingTab(){
        Object state=field(windowSession(activeSession.sessionId()),"apiState");
        Object tabs=call(call(field(state,"access"),"components"),"sideTabs");
        return ((List<?>)call(tabs,"children")).stream().filter(t->t.getClass().getSimpleName().contains("CraftingUpgradeTab")).findFirst().orElseThrow();
    }
    @SuppressWarnings("unchecked")
    private static void addSophisticatedPopupGeometry(){
        var previous=new java.util.concurrent.atomic.AtomicReference<List<ItemStack>>();
        add("crafting-result-popup-preview-fixture",()->{
            // UI-only native preview data: no recipes, inventory stacks or server outputs are fabricated.
            List<ItemStack> results=(List<ItemStack>)call(call(sophisticatedCraftingTab(),"getContainer"),"getMatchedCraftingResults");
            previous.set(List.copyOf(results));results.clear();
            results.add(new ItemStack(Items.DIAMOND));results.add(new ItemStack(Items.IRON_INGOT));
        },()->((List<?>)call(call(sophisticatedCraftingTab(),"getContainer"),"getMatchedCraftingResults")).size()==2,()->{},4);
        add("crafting-result-popup-open",()->{
            Object button=field(sophisticatedCraftingTab(),"selectResultButton");
            clickAt(((Number)call(button,"getX")).doubleValue()+4,((Number)call(button,"getY")).doubleValue()+4);
        },()->Boolean.TRUE.equals(field(sophisticatedCraftingTab(),"resultSelectionShown"))
            && field(sophisticatedCraftingTab(),"resultListPositionDimensions")!=null
            && ((List<?>)field(sophisticatedCraftingTab(),"resultChoicePositions")).size()==2,()->{
            Object tab=sophisticatedCraftingTab();Object bounds=field(tab,"resultListPositionDimensions");
            Object point=call(bounds,bounds.getClass().getName().equals("net.minecraft.util.Tuple")?"getA":"getFirst");
            int x=((Number)call(point,"x")).intValue(),y=((Number)call(point,"y")).intValue();
            List<?> positions=(List<?>)field(tab,"resultChoicePositions");
            List<int[]> original=positions.stream().map(p->new int[]{((Number)call(p,"x")).intValue(),((Number)call(p,"y")).intValue()}).toList();
            int dx=83,dy=47;
            call(tab,"salts_inventory_update$translateHostedPosition",dx,dy);
            Object moved=field(tab,"resultListPositionDimensions");
            Object movedPoint=call(moved,moved.getClass().getName().equals("net.minecraft.util.Tuple")?"getA":"getFirst");
            check("crafting-popup-native-bounds-translated",((Number)call(movedPoint,"x")).intValue()==x+dx&&((Number)call(movedPoint,"y")).intValue()==y+dy);
            for(int i=0;i<positions.size();i++){
                Object choice=positions.get(i);
                check("crafting-popup-native-choice-translated-"+i,((Number)call(choice,"x")).intValue()==original.get(i)[0]+dx&&((Number)call(choice,"y")).intValue()==original.get(i)[1]+dy);
            }
            check("crafting-popup-native-hit-follows-translation",((Optional<?>)call(tab,"getResultChoiceHovered",original.get(0)[0]+dx+8,original.get(0)[1]+dy+8)).map(value->value.equals(0)).orElse(false));
            call(tab,"salts_inventory_update$translateHostedPosition",-dx,-dy);
            check("crafting-popup-native-hit-restored",((Optional<?>)call(tab,"getResultChoiceHovered",original.get(0)[0]+8,original.get(0)[1]+8)).map(value->value.equals(0)).orElse(false));
            capture("crafting-result-popup-before-window-move");
        },10);
        add("crafting-result-popup-window-drag",()->{
            Object window=windowSession(activeSession.sessionId());beforeX=number(window,"x");beforeY=number(window,"y");
            double x=beforeX+24,y=beforeY+5;
            mouse("mouseClicked",x,y,left(),0,0);mouse("mouseDragged",x+24,y+12,left(),24,12);mouse("mouseReleased",x+24,y+12,left(),0,0);
        },()->number(windowSession(activeSession.sessionId()),"x")==beforeX+24&&number(windowSession(activeSession.sessionId()),"y")==beforeY+12,()->{
            check("crafting-popup-remains-open-after-window-drag",Boolean.TRUE.equals(field(sophisticatedCraftingTab(),"resultSelectionShown")));
            capture("crafting-result-popup-after-window-move");
        },10);
        add("crafting-result-popup-preview-cleanup",()->{
            List<ItemStack> results=(List<ItemStack>)call(call(sophisticatedCraftingTab(),"getContainer"),"getMatchedCraftingResults");
            results.clear();results.addAll(previous.get());
        },()->!Boolean.TRUE.equals(field(sophisticatedCraftingTab(),"resultSelectionShown")),()->{},4);
    }
    private static void addTomLegacyConnectorControls() {
        var expected=new java.util.concurrent.atomic.AtomicBoolean();
        add("legacy-connector-allowlist-click",()->{
            check("legacy-connector-nine-filter-slots",currentSession().menu().slots.stream().filter(slot->!(slot.container instanceof net.minecraft.world.entity.player.Inventory)).count()==9);
            expected.set(!(Boolean)field(currentSession().menu(),"allowList"));
            Object context=call(screen(),"apiContext",windowSession(activeSession.sessionId()),null,0,0);
            clickAt(((Number)call(context,"contentX")).doubleValue()+16,((Number)call(context,"contentY")).doubleValue()+16);
        },()->((Boolean)field(currentSession().menu(),"allowList"))==expected.get(),()->{
            var actual=server(()->call(field(serverMenu(),"te"),"isAllowList"));
            addFirst("legacy-connector-authoritative",()->{},actual::isDone,()->check("legacy-connector-native-filter-updated",actual.join().equals(expected.get())),3);
            capture("toms-legacy-connector-filter-updated");
        },8);
    }
    private static void addTomLegacyEmitterControls() {
        var expected=new java.util.concurrent.atomic.AtomicInteger();
        add("legacy-emitter-increase-click",()->{
            Object state=field(windowSession(activeSession.sessionId()),"apiState");expected.set(((Number)field(state,"count")).intValue()+1);
            Object context=call(screen(),"apiContext",windowSession(activeSession.sessionId()),null,0,0);
            clickAt(((Number)call(context,"contentX")).doubleValue()+24,((Number)call(context,"contentY")).doubleValue()+12);
        },()->((Number)field(field(windowSession(activeSession.sessionId()),"apiState"),"count")).intValue()==expected.get(),()->{
            var actual=server(()->call(field(serverMenu(),"te"),"getCount"));
            addFirst("legacy-emitter-authoritative",()->{},actual::isDone,()->check("legacy-emitter-native-count-updated",actual.join().equals(expected.get())),3);
            capture("toms-legacy-emitter-updated");
        },12);
    }

    private static void addTerminalInteractions(String prefix){
        add(prefix+"-network-snapshot",()->{},()->!((List<?>)field(field(windowSession(activeSession.sessionId()),"apiState"),"entries")).isEmpty(),
            ()->{check(prefix+"-two-item-types",((List<?>)field(field(windowSession(activeSession.sessionId()),"apiState"),"entries")).size()==2);capture(TOMS_PICKUP_ONLY?prefix+"-connected":"toms-connected-terminal");},5);
        if (!TOMS_PICKUP_ONLY && VersionInfo.MINECRAFT_VERSION.equals("1.20.1")
            && "fabric".equalsIgnoreCase(System.getenv("SIU_FUNCTIONAL_TEST_LOADER")))
            new TerminalSearchReload().schedule();
        add(prefix+"-withdraw-click",()->{
            Object w=windowSession(activeSession.sessionId());Object c=call(screen(),"apiContext",w,null,0,0);
            clickAt(((Number)call(c,"contentX")).doubleValue()+8,((Number)call(c,"contentY")).doubleValue()+27);
        },()->carried()==32 || TOMS_PICKUP_ONLY,()->{
            var value=server(()->{
                Container c=(Container)serverLevel().getBlockEntity(networkStoragePos);int n=0;
                for(int i=0;i<c.getContainerSize();i++)n+=c.getItem(i).getCount();return List.of(n,player().inventoryMenu.getCarried().getCount());
            });addFirst(prefix+"-authoritative-withdraw",()->{},value::isDone,()->{
                record(prefix+"-withdraw-conservation",value.join().equals(List.of(32,32))?"PASS":"FAIL","storage/canonical cursor="+value.join());
                check(prefix+"-client-cursor-has-stack",carried()==32);
                capture(prefix+"-picked-up");
                if (TOMS_PICKUP_ONLY && (!value.join().equals(List.of(32,32)) || carried()!=32)) STEPS.clear();
            },3);
        },TOMS_PICKUP_ONLY?20:8);
        add(prefix+"-deposit-click",()->{
            Object w=windowSession(activeSession.sessionId());Object c=call(screen(),"apiContext",w,null,0,0);
            clickAt(((Number)call(c,"contentX")).doubleValue()+8,((Number)call(c,"contentY")).doubleValue()+27);
        },()->carried()==0,()->{
            var value=server(()->{
                Container c=(Container)serverLevel().getBlockEntity(networkStoragePos);int n=0;
                for(int i=0;i<c.getContainerSize();i++)n+=c.getItem(i).getCount();return n;
            });addFirst(prefix+"-authoritative-deposit",()->{},value::isDone,()->check(prefix+"-deposit-conservation",value.join()==64),3);
            capture(TOMS_PICKUP_ONLY?prefix+"-deposit":"toms-terminal-deposit");
        },8);
    }
    /** Keep the query untouched through both reloads. Inspect the rows the renderer
     * used rather than asking the view to recompute them during the assertion. */
    private static final class TerminalSearchReload {
        private String originalLanguage, originalQuery, translatedQuery;

        void schedule() {
            add("terminal-search-original", () -> {
                originalLanguage = mc.getLanguageManager().getSelected();
                originalQuery = dirtName();
                search(originalQuery);
            }, () -> true, () -> verifyRows("original", originalQuery, 1), 10);
            reload(false);
            add("terminal-search-translated", () -> {
                translatedQuery = dirtName();
                check("terminal-dirt-label-translated", !translatedQuery.equals(originalQuery));
                search(translatedQuery);
            }, () -> true, () -> {
                verifyRows("translated", translatedQuery, 1);
                capture("terminal-search-translated");
            }, 10);
            reload(true);
            add("terminal-search-clear", () -> search(""), () -> true,
                () -> verifyRows("cleared", "", 2), 10);
            add("terminal-search-reload-verified", () -> server(() -> {
                Container storage = (Container)serverLevel().getBlockEntity(networkStoragePos);
                boolean intact = storage.getItem(0).is(Items.DIRT) && storage.getItem(0).getCount() == 32
                    && storage.getItem(1).is(Items.OAK_PLANKS) && storage.getItem(1).getCount() == 32;
                for (int i = 2; i < storage.getContainerSize(); i++) intact &= storage.getItem(i).isEmpty();
                return intact && player().inventoryMenu.getCarried().isEmpty();
            }), InWorldGameplayHarness::taskDone, () -> {
                check("terminal-search-stock-preserved", Boolean.TRUE.equals(task.join()));
                check("terminal-search-language-restored", originalLanguage.equals(mc.getLanguageManager().getSelected())
                    && originalQuery.equals(dirtName()));
            }, 2);
        }

        private static String dirtName() {
            return new ItemStack(Items.DIRT).getHoverName().getString().toUpperCase(Locale.ROOT);
        }

        private void reload(boolean restore) {
            String phase = restore ? "restore" : "switch";
            add("terminal-search-" + phase, () -> {
                String alternate = "de_de".equals(originalLanguage) ? "en_us" : "de_de";
                mc.getLanguageManager().setSelected(restore ? originalLanguage : alternate);
                task = (CompletableFuture<?>)call(mc, "reloadResourcePacks");
            }, () -> taskDone() && overlay() == null,
                () -> verifyRows(phase, restore ? translatedQuery : originalQuery, 0), 15);
        }

        private void search(String query) {
            var context = call(screen(), "apiContext", activeWindow, null, 0, 0);
            double x = ((Number)call(context, "contentX")).doubleValue() + 8;
            double y = ((Number)call(context, "contentY")).doubleValue() + 7;
            // Tom's right-click gesture clears the existing query and focuses the box.
            mouse("mouseClicked", x, y, right(), 0, 0);
            mouse("mouseReleased", x, y, right(), 0, 0);
            for (char letter : query.toCharArray()) call(screen(), "charTyped", letter, 0);
        }

        private void verifyRows(String phase, String query, int count) {
            String name = "terminal-search-" + phase;
            check(name + "-session", currentSession() == activeSession && windowSession(activeSession.sessionId()) == activeWindow
                && nativeScreen() == screen() && carried() == 0);
            Object state = field(activeWindow, "apiState"), view = field(state, "view");
            check(name + "-query", query.equals(field(state, "search")) && query.equals(field(view, "search")));
            List<?> rows = (List<?>)field(view, "visible");
            Set<Object> items = new HashSet<>();
            boolean quantities = true;
            for (Object row : rows) {
                items.add(((ItemStack)call(row, "stack")).getItem());
                quantities &= ((Number)call(row, "quantity")).longValue() == 32;
            }
            check(name + "-rows", ((List<?>)field(state, "entries")).size() == 2 && rows.size() == count && quantities
                && (count == 0 || items.contains(Items.DIRT)) && (count < 2 || items.contains(Items.OAK_PLANKS)));
        }
    }

    private static void addSophisticatedSettings(){
        add("backpack-source-lock",()->{},()->true,()->{
            var menu=currentSession().menu();
            check("backpack-held-item-cannot-be-picked-up",menu.slots.stream().filter(s->s.getItem().getItem()==registryValue("ITEM","sophisticatedbackpacks:backpack")).anyMatch(s->!s.mayPickup(mc.player)));
        },3);
        add("backpack-settings-click",()->{
            Object state=field(windowSession(activeSession.sessionId()),"apiState");
            Object components=call(field(state,"access"),"components");Object tabs=call(components,"sideTabs");
            Object tab=((List<?>)call(tabs,"children")).stream().filter(t->t.getClass().getSimpleName().equals("StorageSettingsTab")).findFirst().orElseThrow();
            clickAt(((Number)call(tab,"getX")).doubleValue()+8,((Number)call(tab,"getY")).doubleValue()+8);
        },()->sessions().stream().anyMatch(s->s.menu().getClass().getSimpleName().contains("Settings")),()->{
            activeSession=sessions().get(sessions().size()-1);capture("backpack-settings");
            Object state=field(windowSession(activeSession.sessionId()),"apiState");Object tabs=call(call(field(state,"access"),"components"),"sideTabs");
            List<?> children=(List<?>)call(tabs,"children");check("settings-tabs-present",children.size()>=4);
            for(Object child:children){
                if(!child.getClass().getSimpleName().contains("SettingsTab"))continue;
                String name=child.getClass().getSimpleName();
                addFirst("settings-tab-"+name,()->clickAt(((Number)call(child,"getX")).doubleValue()+8,((Number)call(child,"getY")).doubleValue()+8),()->true,()->capture("settings-"+name),5);
            }
        },15);
        add("backpack-settings-back",InWorldGameplayHarness::pressEscape,
            ()->sessions().stream().anyMatch(s->s.menu().getClass().getSimpleName().equals("BackpackContainer")),()->{
                activeSession=sessions().get(sessions().size()-1);check("settings-back-session-preserved",windowSession(activeSession.sessionId())!=null);capture("backpack-returned");
            },10);
        // Reuse the exact contents left by the right drag. A replacement menu can
        // look correct while its slot bindings still refer to the settings session.
        add("backpack-return-stock", () -> {}, () -> DesktopContainerClient.canDispatchOptimisticMutationNow(), () -> {
            check("backpack-return-restored-items", backpackStock(currentSession().menu(), false) && carried() == 0);
            check("backpack-return-source-locked", currentSession().menu().slots.stream()
                .anyMatch(s -> s.getItem().getItem() == registryValue("ITEM", "sophisticatedbackpacks:backpack")
                    && !s.mayPickup(mc.player)));
        }, 4);
        add("backpack-return-pickup", () -> clickSlot(1, left()),
            () -> carried() == 1 && DesktopContainerClient.canDispatchOptimisticMutationNow(),
            () -> check("backpack-return-picked-one", !currentSession().menu().getSlot(1).hasItem()), 3);
        add("backpack-return-deposit", () -> clickSlot(0, left()),
            () -> carried() == 0 && DesktopContainerClient.canDispatchOptimisticMutationNow(), () -> {
                check("backpack-return-client-stock", backpackStock(currentSession().menu(), true));
                var stored = server(() -> backpackStock(serverMenu(), true) && player().inventoryMenu.getCarried().isEmpty()
                    && player().getItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND).getItem()
                        == registryValue("ITEM", "sophisticatedbackpacks:backpack"));
                addFirst("backpack-return-server", () -> {}, stored::isDone,
                    () -> check("backpack-return-authoritative-stock", stored.join()), 3);
            }, 3);
    }

    private static boolean backpackStock(AbstractContainerMenu menu, boolean moved) {
        for (int i = 0; i < 4; ++i) {
            var stack = menu.getSlot(i).getItem();
            int expected = i == 0 ? 27 : 1;
            if (moved && i < 2) expected += i == 0 ? 1 : -1;
            if (stack.getCount() != expected || (expected > 0 && !stack.is(Items.DIRT))) return false;
        }
        return true;
    }
    private static void addRecipeBrowser(){
        addInstructionsChecks();
        add("recipe-browser-open",()->{closeWindows();InventoryDesktopScreen.openOrToggleJei(mc);},
            ()->windowKind("JEI")!=null,()->{
                var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
                check("recipe-provider-available",access.isAvailable());record("recipe-provider","PASS",access.source().id());access.setFilterText("");
                String expected=SCENARIO.equals("browser-rei")?"roughlyenoughitems":SCENARIO.substring("browser-".length());
                check("requested-provider-active",expected.equals(access.source().id()));
            },15);
        add("recipe-browser-item-tab",()->{
            var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();var tabs=access.tabs();Object w=windowKind("JEI");
            int index=-1;for(int i=0;i<tabs.size();i++)if(tabs.get(i).uid().toLowerCase(Locale.ROOT).contains("item")&&tabs.get(i).kind()==com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserTabKind.INGREDIENTS){index=i;break;}
            if(index<0)throw new IllegalStateException("Item ingredient tab not found: "+tabs);
            double x=((Number)call(screen(),"jeiRecipeTopTabsX",w)).doubleValue()+index*(((Number)field(InventoryDesktopScreen.class,"JEI_RECIPE_TAB_SIZE")).intValue()+((Number)field(InventoryDesktopScreen.class,"JEI_RECIPE_TAB_GAP")).intValue())+8;
            double y=((Number)call(screen(),"jeiRecipeTopTabsY",w)).doubleValue()+8;clickAt(x,y);
            check("item-tab-selected",field(w,"jeiSelectedTabUid").equals(tabs.get(index).uid()));
        },()->true,()->{
                var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();capture("recipe-browser");
                access.setFilterText("crafting table");
            },8);
        add("recipe-browser-search",()->{},()->true,()->{
            var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            var selected=access.tabs().stream().filter(t->t.uid().equals(field(windowKind("JEI"),"jeiSelectedTabUid"))).findFirst().orElseThrow();
            check("recipe-search-nonempty",!access.filteredEntries(selected).isEmpty());capture("recipe-search");
            var entry=access.entryForItemStack(new ItemStack(Items.CRAFTING_TABLE));
            check("recipe-entry-present",entry!=null);call(screen(),"enterJeiRecipeView",windowKind("JEI"),entry,com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode.RECIPES);
        },10);
        add("recipe-view",()->{},()->true,()->{
            var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            var entry=access.entryForItemStack(new ItemStack(Items.CRAFTING_TABLE));
            var cats=access.recipeCategories(entry,com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode.RECIPES);
            check("recipe-categories",!cats.isEmpty());
            var recipes=access.recipes(entry,com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode.RECIPES,cats.get(0));
            check("recipe-results",!recipes.isEmpty());capture("recipe-view");
            var recipe=recipes.get(0);
            if(access.canBookmarkRecipe(recipe)){
                boolean before=access.isRecipeBookmarked(recipe);access.toggleRecipeBookmark(recipe);
                check("recipe-bookmark-toggle",access.isRecipeBookmarked(recipe)!=before);access.toggleRecipeBookmark(recipe);
            }
        },10);
        if (VersionInfo.MINECRAFT_VERSION.equals("1.20.1")) addPublicTooltipApiProbe();
        addRecipeBrowserTransfer();
        add("recipe-browser-close",InWorldGameplayHarness::closeWindows,()->true,()->{},3);
        if(com.salts_inventory_update.api.integration.DesktopEnvironment.isModLoaded("modmenu")) {
            add("modmenu-config-factory",()->{
                Object plugin=construct(ClassFor("com.salts_inventory_update.compat.modmenu.SaltsInventoryModMenu"));
                Object factory=call(plugin,"getModConfigScreenFactory");
                setNativeScreen(call(factory,"create",(Object)null));
            },()->nativeScreen()!=null,()->capture("modmenu-configuration"),8);
            add("modmenu-config-close",()->call(nativeScreen(),"onClose"),()->nativeScreen()==null,()->{},3);
        }
    }

    /** Exercises the public legacy native-component tooltip API during a real recipe render. */
    private static void addPublicTooltipApiProbe() {
        add("public-tooltip-api-probe",()->{
            tooltipProbeOriginal=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            TOOLTIP_PROBE_DRAWS.set(0);
            var api=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess.class;
            var probe=(com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess)Proxy.newProxyInstance(
                api.getClassLoader(),new Class<?>[]{api},(proxy,method,args)->{
                    Object result;
                    try { result=method.invoke(tooltipProbeOriginal,args); }
                    catch(InvocationTargetException failure) { throw failure.getCause(); }
                    if(method.getName().equals("renderRecipe")) {
                        Object component=call(ClassFor("net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent"),"create",
                            net.minecraft.network.chat.Component.literal("Public API tooltip components").getVisualOrderText());
                        call(args[0],"setClientTooltipForNextFrame",mc.font,List.of(component),24,80);
                        TOOLTIP_PROBE_DRAWS.incrementAndGet();
                    }
                    return result;
                });
            com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.install(probe);
        },()->TOOLTIP_PROBE_DRAWS.get()>0,()->{
            check("native-tooltip-invoker-resolves",TOOLTIP_PROBE_DRAWS.get()>0);
            capture("public-api-tooltip-probe");
        },4);
        add("public-tooltip-api-restore",()->
            com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.install(tooltipProbeOriginal),
            ()->true,()->{},2);
    }

    /** Uses a visible provider transfer button, then checks native server crafting and the shared cursor. */
    private static void addRecipeBrowserTransfer() {
        add("recipe-transfer-fixture", () -> {
            closeWindows();
            server(() -> {
                var player=player();var level=serverLevel(player);
                player.getInventory().clearContent();player.getInventory().setItem(0,new ItemStack(Items.OAK_PLANKS,4));
                player.inventoryMenu.setCarried(ItemStack.EMPTY);player.inventoryMenu.broadcastFullState();
                level.setBlock(origin,net.minecraft.world.level.block.Blocks.CRAFTING_TABLE.defaultBlockState(),3);
                player.openMenu((net.minecraft.world.MenuProvider)call(level.getBlockState(origin),"getMenuProvider",level,origin));
                return null;
            });
        }, () -> taskDone() && sessions().stream().anyMatch(s -> s.menu() instanceof net.minecraft.world.inventory.CraftingMenu), () -> {
            activeSession=sessions().stream().filter(s -> s.menu() instanceof net.minecraft.world.inventory.CraftingMenu).findFirst().orElseThrow();
            moveQaWindow(windowSession(activeSession.sessionId()),12,50);
        },12);
        add("recipe-transfer-open-browser", () -> {
            InventoryDesktopScreen.openOrToggleJei(mc);
            var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            access.setFilterText("");
            Object window=windowKind("JEI");
            call(screen(),"enterJeiRecipeView",window,access.entryForItemStack(new ItemStack(Items.CRAFTING_TABLE)),
                com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserMode.RECIPES);
            moveQaWindow(window,Math.max(8,number(screen(),"width")-number(window,"width")-8),20);
        }, () -> windowKind("JEI")!=null, () -> capture("recipe-transfer-ready"),12);
        add("recipe-transfer-click", () -> {
            Object window=windowKind("JEI");
            Object category=call(screen(),"selectedRecipeBrowserCategory",window);
            var access=com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserBridge.access();
            for(Object placement:(List<?>)call(screen(),"visibleJeiRecipePlacements",window,category)) {
                var recipe=(com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserRecipe)call(placement,"recipe");
                var plan=access.recipeTransferPlan(recipe,currentSession().menu());
                if(plan==null)continue;
                Object rect=call(screen(),"jeiRecipeTransferButtonRect",placement,plan);
                double x=((Number)call(rect,"x")).doubleValue()+((Number)call(rect,"width")).doubleValue()/2;
                double y=((Number)call(rect,"y")).doubleValue()+((Number)call(rect,"height")).doubleValue()/2;
                Object hit=call(screen(),"jeiRecipeTransferButtonAt",window,x,y);
                if(hit==null || !Boolean.TRUE.equals(call(call(hit,"availability"),"craftable")))continue;
                check("provider-transfer-plan-present",!plan.requirements().isEmpty());
                clickAt(x,y);return;
            }
            throw new IllegalStateException("No craftable provider transfer button for four oak planks");
        }, () -> currentSession().menu().getSlot(0).getItem().is(Items.CRAFTING_TABLE) && DesktopContainerClient.canDispatchOptimisticMutationNow(), () -> {
            var state=server(() -> {
                var menu=serverMenu();int grid=0,inventory=0;
                for(int i=1;i<=9;i++)grid+=menu.getSlot(i).getItem().getCount();
                for(int i=0;i<player().getInventory().getContainerSize();i++)
                    if(player().getInventory().getItem(i).is(Items.OAK_PLANKS))inventory+=player().getInventory().getItem(i).getCount();
                return List.of(grid,inventory,menu.getSlot(0).getItem().is(Items.CRAFTING_TABLE)?1:0);
            });
            addFirst("recipe-transfer-authoritative",()->{},state::isDone,()->{
                check("recipe-transfer-server-grid-and-conservation",state.join().equals(List.of(4,0,1)));
                capture("recipe-transferred");
            },3);
        },12);
        add("recipe-transfer-close-browser",()->InventoryDesktopScreen.openOrToggleJei(mc),()->windowKind("JEI")==null,()->{},3);
        add("recipe-transfer-craft-result",()->clickSlot(0,left()),()->carried()==1,()->{
            var state=server(()->{
                var menu=serverMenu();boolean empty=true;
                for(int i=1;i<=9;i++)empty &= menu.getSlot(i).getItem().isEmpty();
                return empty && player().inventoryMenu.getCarried().is(Items.CRAFTING_TABLE);
            });
            addFirst("recipe-transfer-crafted-authoritative",()->{},state::isDone,()->check("recipe-transfer-crafted-on-server",state.join()),3);
        },8);
        add("recipe-transfer-store-output",InWorldGameplayHarness::storeInPlayer,()->carried()==0,()->capture("recipe-transfer-complete"),8);
    }

    private static void moveQaWindow(Object window,int targetX,int targetY) {
        double x=number(window,"x")+25,y=number(window,"y")+5;
        double dx=targetX-number(window,"x"),dy=targetY-number(window,"y");
        mouse("mouseClicked",x,y,left(),0,0);
        mouse("mouseDragged",x+dx,y+dy,left(),dx,dy);
        mouse("mouseReleased",x+dx,y+dy,left(),0,0);
    }

    private static void addChestInteractions() {
        add("chest-pickup", () -> clickSlot(0,left()), () -> carried()==32,
            () -> assertContainer("pickup-server",0,0,32), 3);
        add("chest-place", () -> clickSlot(1,left()), () -> carried()==0,
            () -> assertContainer("place-server",1,32,0), 3);
        add("chest-right-split", () -> clickSlot(1,right()), () -> carried()==16,
            () -> assertContainer("right-split-server",1,16,16), 3);
        add("chest-right-place-one", () -> clickSlot(2,right()), () -> carried()==15,
            () -> assertContainer("right-place-server",2,1,15), 3);
        add("chest-merge-remainder", () -> clickSlot(1,left()), () -> carried()==0,
            () -> { assertContainer("merge-server",1,31,0); capture("chest-interactions"); },3);
        addDrag("left-drag",left(),30,List.of(10,10,10));
        addDrag("right-drag",right(),30,List.of(1,1,1));
        addWindowControls();
        add("chest-close",InWorldGameplayHarness::closeWindows,()->sessions().isEmpty(),()->{},5);
    }
    private static void addWindowControls() {
        add("window-move",()->{
            Object w=windowSession(activeSession.sessionId());beforeX=number(w,"x");beforeY=number(w,"y");
            double x=beforeX+25,y=beforeY+5;
            mouse("mouseClicked",x,y,left(),0,0);mouse("mouseDragged",x+60,y+25,left(),60,25);mouse("mouseReleased",x+60,y+25,left(),0,0);
        },()->true,()->{
            Object w=windowSession(activeSession.sessionId());check("window-position-changed",number(w,"x")!=beforeX||number(w,"y")!=beforeY);capture("window-moved");
        },5);
        add("window-resize",()->{
            Object w=windowSession(activeSession.sessionId());beforeWidth=number(w,"width");beforeHeight=number(w,"height");
            double x=number(w,"x")+beforeWidth-2,y=number(w,"y")+beforeHeight-2;
            mouse("mouseClicked",x,y,left(),0,0);mouse("mouseDragged",x-54,y-18,left(),-54,-18);mouse("mouseReleased",x-54,y-18,left(),0,0);
        },()->true,()->{Object w=windowSession(activeSession.sessionId());check("window-size-changed",number(w,"width")!=beforeWidth||number(w,"height")!=beforeHeight);capture("window-resized");},5);
        add("window-lock",()->clickControl("LOCK"),()->Boolean.TRUE.equals(field(windowSession(activeSession.sessionId()),"locked")),()->capture("window-locked"),3);
        add("window-unlock",()->clickControl("LOCK"),()->!Boolean.TRUE.equals(field(windowSession(activeSession.sessionId()),"locked")),()->{},3);
        add("window-pin",()->clickControl("PIN"),()->!field(windowSession(activeSession.sessionId()),"pinMode").toString().equals("UNPINNED"),()->capture("window-pinned"),5);
        add("window-unpin",()->clickControl("PIN"),()->field(windowSession(activeSession.sessionId()),"pinMode").toString().equals("UNPINNED"),()->{},5);
    }
    private static void addDrag(String label,int button,int count,List<Integer> expected) {
        add(label+"-seed",()->server(()->{
            var menu=serverMenu();for(int i=0;i<4;i++)menu.getSlot(i).set(ItemStack.EMPTY);
            menu.getSlot(0).set(new ItemStack(Items.DIRT,count));menu.broadcastFullState();
            player().inventoryMenu.setCarried(ItemStack.EMPTY); return null;
        }),InWorldGameplayHarness::taskDone,()->{},10);
        add(label+"-pickup",()->clickSlot(0,left()),()->carried()==count,()->{},3);
        add(label+"-preview",()->{
            var first=slotPoint(1); mouse("mouseClicked",first[0],first[1],button,0,0);
            double[] previous=first;
            for(int i=2;i<=3;i++) {var next=slotPoint(i); mouse("mouseDragged",next[0],next[1],button,next[0]-previous[0],next[1]-previous[1]);previous=next;}
        },()->field(screen(),"dragDistribution")!=null,()->capture(label+"-preview"),3);
        add(label+"-commit",()->{var p=slotPoint(3);mouse("mouseReleased",p[0],p[1],button,0,0);},
            ()->DesktopContainerClient.canDispatchOptimisticMutationNow(),()->{
                var actual=server(()->{
                    var c=serverMenu();
                    return List.of(c.getSlot(1).getItem().getCount(),c.getSlot(2).getItem().getCount(),c.getSlot(3).getItem().getCount(),player().inventoryMenu.getCarried().getCount());
                });
                addFirst(label+"-authoritative",()->{},actual::isDone,()->{
                    List<Integer> value=(List<Integer>)actual.join();
                    check(label+"-slot-distribution",value.subList(0,3).equals(expected));
                    check(label+"-item-conservation",value.stream().mapToInt(Integer::intValue).sum()==count);
                    capture(label+"-committed");
                },3);
            },8);
        add(label+"-reset-cursor",()->{
            if(carried()>0) clickSlot(0,left());
        },()->carried()==0,()->{},4);
    }

    // The game loop cannot report its own deadline if a mod stalls during join.
    // Keep stack locations, lock owners and thread IDs only. No command lines or JVM properties.
    private static void captureStall(int sample, long seconds) {
        var dump = new StringBuilder("Seconds without a client tick: ").append(seconds).append('\n');
        var bean = java.lang.management.ManagementFactory.getThreadMXBean();
        long[] cycle = bean.findDeadlockedThreads();
        if (cycle != null) dump.append("Deadlocked thread IDs ").append(Arrays.toString(cycle)).append('\n');
        for (var thread : bean.dumpAllThreads(true, true, 85)) {
            var name = thread.getThreadName();
            boolean main = name.equals("Render thread") || name.equals("Server thread");
            if (!main && cycle == null && thread.getThreadState() != Thread.State.BLOCKED
                    && thread.getLockOwnerId() < 0 && thread.getThreadState() != Thread.State.RUNNABLE) continue;
            dump.append(main ? name : "Worker").append(" id=").append(thread.getThreadId())
                    .append(" state=").append(thread.getThreadState()).append(" waiting on=")
                    .append(thread.getLockInfo()).append(" owner=").append(thread.getLockOwnerId()).append('\n');
            for (var frame : thread.getStackTrace()) dump.append("  ").append(frame).append('\n');
        }
        try {
            Files.writeString(output.resolve("pack-stall-" + sample + ".log"), dump);
        } catch (java.io.IOException failure) {
            SaltsInventoryUpdate.LOGGER.error("Unable to save hosted stall diagnostic", failure);
        }
    }

    private static void tick(Minecraft client) {
        if (SCENARIO.equals("atm10") || SCENARIO.equals("atm11")) lastClientTick = System.nanoTime();
        if(finished||!clientReady) return;
        mc=client; elapsedTicks++;
        for(var action:new ArrayList<>(spatialActions))if(System.currentTimeMillis()>=action.at()){
            spatialActions.remove(action);action.action().run();
        }
        spatialObserveManualHold();
        if(wallsObserveTransition) {
            wallsTransitionSamples.add(((Number)call(ClassFor("com.salts_inventory_update.spatial.SpatialMovementTransition"),"blend")).doubleValue());
            wallsCameraSamples.add(((net.minecraft.world.phys.Vec3)spatialCameraPosition()).distanceTo(mc.player.getEyePosition()));
        }
        clearQaToasts.run();
        if(Files.exists(output.resolve("abort.request"))){record("suite-aborted","FAIL","Explicit QA abort requested");finish();return;}
        if(elapsedTicks<15) return;
        // Creating a world while the initial splash overlay is still present leaves
        // Minecraft's synchronous world-load loop waiting for an unrendered overlay.
        if(active==null && mc.player==null && overlay()!=null) return;
        long deadline=Long.parseLong(System.getenv().getOrDefault("SIU_QA_SUITE_TIMEOUT_MS","1200000"));
        if(!MANUAL_MOUSE_TWEAKS && System.currentTimeMillis()-startedAt>deadline){record("suite-timeout","FAIL","Configured gameplay fixture deadline exceeded");finish();return;}
        try {
            if(active==null) {
                if(STEPS.isEmpty()){
                    if(MANUAL_MOUSE_TWEAKS){
                        manualMouseTweaksObserve();
                        if(Files.exists(output.resolve("manual-finish.request")))finish();
                        return;
                    }
                    if (SCENARIO.equals("ae2-atlas")) {
                        Path atlas = output.resolve("atlas");
                        if (Files.exists(atlas.resolve("failed.txt"))) {
                            record("ae2-atlas", "FAIL", Files.readString(atlas.resolve("failed.txt"))); finish();
                        } else if (Files.exists(atlas.resolve("completed.txt"))) {
                            if (System.getenv("SIU_AE2_ATLAS_FOCUS") != null) {
                                check("ae2-atlas-focused-container", Files.readString(atlas.resolve("completed.txt")).strip().equals("Registered containers: 1"));
                                finish(); return;
                            }
                            check("ae2-atlas-40-containers", Files.readString(atlas.resolve("completed.txt")).strip().equals("Registered containers: 40"));
                            call(ClassFor("com.salts_inventory_update.compat.ae2.qa.NativeAtlasCoverage"),
                                    "verify", atlas, VersionInfo.MINECRAFT_VERSION);
                            check("ae2-atlas-native-presentations", true);
                            finish();
                        } else call(ClassFor("com.salts_inventory_update.compat.ae2.qa.DesktopAtlasQa"), "tick", mc);
                    } else if(PENDING_CAPTURES.get()==0)finish();
                    return;
                }
                active=STEPS.removeFirst(); stepStarted=System.currentTimeMillis();settle=-1;
                SaltsInventoryUpdate.LOGGER.info("SIU_GAMEPLAY_STEP name={} status=START",active.name());active.start().run();
                if (WINDOW_CONTROLS_ONLY) {
                    // Yield after changing screens so framebuffer evidence captures a rendered UI.
                    stepStarted = System.currentTimeMillis();
                    return;
                }
            }
            if (WINDOW_CONTROLS_ONLY && System.currentTimeMillis() - stepStarted < 500L) return;
            boolean ready=active.ready().getAsBoolean();
            if(ready) {
                if(settle<0) settle=active.settleTicks();
                if(settle--<=0) {
                    if(SPATIAL_REPORT && active.name().startsWith("spatial-"))capture("report-"+active.name());
                    active.verify().run();record(active.name(),"PASS","completed in-world stage");active=null;
                }
            } else {
                settle=-1;
                // Every full-pack recipe index is rebuilt on world join and resource reload.
                boolean packLoading = (SCENARIO.equals("atm10") || SCENARIO.equals("atm11"))
                    && switch (active.name()) {
                        case "desktop-handshake", "world-fixture", "resource-pack-reload" -> true;
                        default -> false;
                    };
                long stageLimit=packLoading || active.name().equals("world-create-and-connect")
                    ? Long.parseLong(System.getenv().getOrDefault("SIU_QA_WORLD_TIMEOUT_MS","45000"))
                    : (active.name().equals("spatial-manual-review")||active.name().equals("walls-manual")) ? 1800000L
                    : MOUSE_TWEAKS_ONLY && active.name().startsWith("mt-") ? 8000L : 45000L;
                if(System.currentTimeMillis()-stepStarted>stageLimit) throw new IllegalStateException("Stage timed out; screen="+(nativeScreen()==null?"none":nativeScreen().getClass().getName())+", sessions="+sessions().size()+", carried="+carried());
            }
        } catch(Throwable e) {
            boolean requiredHandshakeFailed = active != null && active.name().equals("desktop-handshake");
            SaltsInventoryUpdate.LOGGER.error("SIU_GAMEPLAY_STEP failure "+(active==null?"unknown":active.name()),e);
            record(active==null?"suite":active.name(),"FAIL",e.toString());
            try{capture("failure-"+(active==null?"suite":active.name()));}catch(Throwable ignored){}
            active=null;
            if(DESKTOP_LOAD || DESKTOP_LIFECYCLE || mc.player==null || requiredHandshakeFailed || SCENARIO.equals("ae2-atlas")){finish();}
        }
    }
    private static void createWorld() {
        mc.options.pauseOnLostFocus=false;
        mc.options.renderDistance().set(2);
        mc.options.simulationDistance().set(5);
        try {call(mc.getWindow(),"setWindowed",1280,SCENARIO.equals("ae2-atlas") ? 960 : 900);} catch(Throwable ignored){}
        mc.options.guiScale().set(2);
        try { call(mc,"resizeDisplay"); } catch(IllegalArgumentException ignored) { }
        try { call(call(mc,"getTutorial"),"setStep",enumValue("net.minecraft.client.tutorial.TutorialSteps","NONE")); } catch(Throwable ignored) { }
        for(String getter:List.of("getToasts","getToastManager")) {
            try {
                Object manager=call(mc,getter);Method clear=manager.getClass().getMethod("clear");
                clearQaToasts=()->{try{clear.invoke(manager);}catch(ReflectiveOperationException failure){throw new IllegalStateException(failure);}};
                break;
            } catch(ReflectiveOperationException|IllegalArgumentException ignored) { }
        }
        if (!isStagedClient()) SaltsInventoryConfig.update(config->{config.enableMod=true;config.openUnlocked=true;config.allowResizing=true;config.expandableInventory=true;if(MANUAL_MOUSE_TWEAKS)config.hasSeenInstructionsWindow=true;});
        else SaltsInventoryConfig.update(config -> config.hasSeenInstructionsWindow = true);
        if (SCENARIO.equals("tanks") || SCENARIO.startsWith("mounted") || SCENARIO.equals("mobile")
                || SCENARIO.equals("backpack") || SCENARIO.equals("wornpack") || SCENARIO.equals("stash") || SCENARIO.equals("decoration")) {
            SaltsInventoryConfig.update(config -> config.openUnlocked = true);
        }
        if (SCENARIO.equals("ae2-atlas")) SaltsInventoryConfig.update(config -> {
            config.openUnlocked=false;  config.expandableInventory=false;
            config.hasSeenInstructionsWindow=true;
        });
        String name="siu-qa-"+System.currentTimeMillis();
        Object config=field(ClassFor("net.minecraft.world.level.WorldDataConfiguration"),"DEFAULT");
        Object settings;
        try{
            Object difficulty=construct(ClassFor("net.minecraft.world.level.LevelSettings$DifficultySettings"),enumValue("net.minecraft.world.Difficulty","PEACEFUL"),false,false);
            settings=construct(ClassFor("net.minecraft.world.level.LevelSettings"),"SIU disposable QA",enumValue("net.minecraft.world.level.GameType","SURVIVAL"),difficulty,true,config);
        }catch(IllegalStateException|IllegalArgumentException legacy){
            Object rules;
            try { rules=construct(ClassFor("net.minecraft.world.level.GameRules")); }
            catch(IllegalStateException modern) {
                rules=construct(ClassFor("net.minecraft.world.level.gamerules.GameRules"),call(config,"enabledFeatures"));
            }
            settings=construct(ClassFor("net.minecraft.world.level.LevelSettings"),"SIU disposable QA",enumValue("net.minecraft.world.level.GameType","SURVIVAL"),false,enumValue("net.minecraft.world.Difficulty","PEACEFUL"),true,rules,config);
        }
        Object options=construct(ClassFor("net.minecraft.world.level.levelgen.WorldOptions"),424242L,false,false);
        Function<Object,Object> dimensions=registries->{
            try {
                Object key=field(ClassFor("net.minecraft.core.registries.Registries"),"WORLD_PRESET");
                Object lookup;
                try{lookup=call(registries,"lookupOrThrow",key);}catch(Throwable ignored){lookup=call(registries,"registryOrThrow",key);}
                Object preset;
                try{preset=call(call(lookup,"getOrThrow",field(ClassFor("net.minecraft.world.level.levelgen.presets.WorldPresets"),"FLAT")),"value");}
                catch(Throwable ignored){preset=call(lookup,"getOrThrow",field(ClassFor("net.minecraft.world.level.levelgen.presets.WorldPresets"),"FLAT"));}
                return call(preset,"createWorldDimensions");
            } catch(Throwable failure) { return call(ClassFor("net.minecraft.world.level.levelgen.presets.WorldPresets"),"createNormalWorldDimensions",registries); }
        };
        Object flows=call(mc,"createWorldOpenFlows");
        try{call(flows,"createFreshLevel",name,settings,options,dimensions,null);}catch(IllegalArgumentException missing){call(flows,"createFreshLevel",name,settings,options,dimensions);}
    }

    private static <T> CompletableFuture<T> server(Supplier<T> action) {
        CompletableFuture<T> future=new CompletableFuture<>();task=future;
        mc.getSingleplayerServer().execute(()->{try{future.complete(action.get());}catch(Throwable error){future.completeExceptionally(error);}});
        return future;
    }
    private static net.minecraft.server.level.ServerPlayer player(){return mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);}
    private static net.minecraft.server.level.ServerLevel serverLevel(){return serverLevel(player());}
    private static net.minecraft.server.level.ServerLevel serverLevel(Object p){try{return (net.minecraft.server.level.ServerLevel)call(p,"serverLevel");}catch(IllegalArgumentException modern){return (net.minecraft.server.level.ServerLevel)call(p,"level");}}
    private static boolean taskDone(){if(task==null)return false;if(task.isCompletedExceptionally())task.join();return task.isDone();}
    private static void command(String value){var s=mc.getSingleplayerServer();s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(),value);}
    private static InventoryDesktopScreen screen(){return InventoryDesktopScreen.current(mc);}
    private static Object nativeScreen(){try{return field(mc,"screen");}catch(IllegalArgumentException modern){return call(field(mc,"gui"),"screen");}}
    private static void setNativeScreen(Object target){try{call(mc,"setScreen",target);}catch(IllegalArgumentException modern){call(field(mc,"gui"),"setScreen",target);}}
    private static Object overlay(){try{return call(mc,"getOverlay");}catch(IllegalArgumentException modern){return call(field(mc,"gui"),"overlay");}}
    private static Object renderTarget(){try{return call(mc,"getMainRenderTarget");}catch(IllegalArgumentException modern){return call(field(mc,"gameRenderer"),"mainRenderTarget");}}
    private static void scroll(double x,double y,double amount){try{call(screen(),"mouseScrolled",x,y,0D,amount);}catch(IllegalArgumentException legacy){call(screen(),"mouseScrolled",x,y,amount);}}
    private static List<DesktopContainerSession> sessions(){var s=screen();return s==null?List.of():(List<DesktopContainerSession>)field(s,"sessions");}
    private static Object windowKind(String kind){var s=screen();if(s==null)return null;for(Object w:(List<?>)field(s,"windows"))if(field(w,"kind").toString().equals(kind))return w;return null;}
    private static DesktopContainerSession currentSession(){
        if(activeSession==null)throw new IllegalStateException("No active session");
        return sessions().stream().filter(s->s.sessionId()==activeSession.sessionId()).findFirst().orElseThrow();
    }
    private static Object windowSession(int id){var s=screen();if(s==null)return null;for(Object w:(List<?>)field(s,"windows")){Object session=field(w,"session");if(session instanceof DesktopContainerSession ds&&ds.sessionId()==id)return w;}return null;}
    private static boolean infiniteItems(){try{return (Boolean)call(mc.gameMode,"hasInfiniteItems");}catch(IllegalArgumentException modern){return (Boolean)call(mc.player,"hasInfiniteMaterials");}}
    private static int carried(){var s=screen();return s==null?0:((ItemStack)field(s,"sharedCarried")).getCount();}
    private static void closeWindows(){var s=screen();if(s!=null)InventoryDesktopScreen.permanentlyCloseAllOpenWindows(mc);else setNativeScreen(null);}
    private static void clickSlot(int slot,int button){var p=slotPoint(slot);mouse("mouseClicked",p[0],p[1],button,0,0);mouse("mouseReleased",p[0],p[1],button,0,0);}
    private static void clickAt(double x,double y){mouse("mouseClicked",x,y,left(),0,0);mouse("mouseReleased",x,y,left(),0,0);}
    private static int number(Object object,String name){return ((Number)field(object,name)).intValue();}
    private static void clickControl(String name){
        clickWindowControl(windowSession(activeSession.sessionId()),name);
    }
    private static void clickWindowControl(Object w,String name){
        Object layout=call(screen(),"titleBarLayout",w);
        List<?> rects=(List<?>)call(layout,"controls");Object selected=null;
        for(Object rect:rects) if(call(rect,"control").toString().equals(name))selected=rect;
        if(selected==null){
            for(Object rect:rects)if(field(screen(),"popupWindow") != w && call(rect,"control").toString().equals("ELLIPSIS")){
                double x=((Number)call(rect,"x")).doubleValue()+4,y=((Number)call(rect,"y")).doubleValue()+4;
                mouse("mouseClicked",x,y,left(),0,0);mouse("mouseReleased",x,y,left(),0,0);
            }
            check("overflow-popup-open-before-"+name,field(screen(),"popupWindow") == w);
            for(Object rect:(List<?>)call(screen(),"popupControlRects",w,call(screen(),"popupRect",w)))if(call(rect,"control").toString().equals(name))selected=rect;
        }
        if(selected==null)throw new IllegalStateException("Control not exposed: "+name);
        double x=((Number)call(selected,"x")).doubleValue()+((Number)call(selected,"width")).doubleValue()/2,
            y=((Number)call(selected,"y")).doubleValue()+((Number)call(selected,"height")).doubleValue()/2;
        mouse("mouseClicked",x,y,left(),0,0);mouse("mouseReleased",x,y,left(),0,0);
    }
    private static double[] slotPoint(int slot){
        if(activeSession==null)throw new IllegalStateException("No active desktop session");
        return slotPoint(activeSession.sessionId(),slot,windowSession(activeSession.sessionId()));
    }
    private static void storeInPlayer(){
        if(windowKind("INVENTORY")==null)InventoryDesktopScreen.openOrToggleInventory(mc);
        int empty=-1;for(int i=9;i<36;i++)if(mc.player.inventoryMenu.getSlot(i).getItem().isEmpty()){empty=i;break;}
        if(empty<0)throw new IllegalStateException("Fixture requires an empty player slot");
        var point=slotPoint(0,empty,windowKind("INVENTORY"));clickAt(point[0],point[1]);
    }
    private static double[] slotPoint(int sessionId,int slot,Object w){
        var s=screen();if(s==null||w==null)throw new IllegalStateException("No visible desktop window");
        int x=((Number)field(w,"x")).intValue(),y=((Number)field(w,"y")).intValue(),width=((Number)field(w,"width")).intValue(),height=((Number)field(w,"height")).intValue();
        for(int py=y-40;py<y+height+40;py+=4)for(int px=x-80;px<x+width+120;px+=4){
            Object hit=call(s,"slotAt",(double)px,(double)py);
            if(hit!=null&&((Number)call(hit,"sessionId")).intValue()==sessionId&&((Number)call(hit,"slotId")).intValue()==slot)
                return new double[]{((Number)call(hit,"x")).doubleValue()+8,((Number)call(hit,"y")).doubleValue()+8};
        }
        throw new IllegalStateException("Visible slot not found: "+slot);
    }
    private static void mouse(String name,double x,double y,int button,double dx,double dy){
        mouseOn(screen(),name,x,y,button,dx,dy);
    }
    private static void mouseOn(Object s,String name,double x,double y,int button,double dx,double dy){
        call(s,"mouseMoved",x,y);
        try{
            if(name.equals("mouseDragged"))call(s,name,x,y,button,dx,dy);else call(s,name,x,y,button);
        }catch(IllegalArgumentException modern){
            Object info=construct(ClassFor("net.minecraft.client.input.MouseButtonInfo"),button,syntheticShift?1:0);
            Object event=construct(ClassFor("net.minecraft.client.input.MouseButtonEvent"),x,y,info);
            if(name.equals("mouseDragged"))call(s,name,event,dx,dy);else if(name.equals("mouseClicked"))call(s,name,event,false);else call(s,name,event);
        }
    }
    private static int left(){try{return ((Number)field(ClassFor("com.mojang.blaze3d.platform.InputConstants"),"MOUSE_BUTTON_LEFT")).intValue();}catch(Throwable ignored){return 0;}}
    private static int right(){try{return ((Number)field(ClassFor("com.mojang.blaze3d.platform.InputConstants"),"MOUSE_BUTTON_RIGHT")).intValue();}catch(Throwable ignored){return 1;}}
    private static void pressEscape(){try{call(screen(),"keyPressed",256,0,0);}catch(IllegalArgumentException modern){call(screen(),"keyPressed",construct(ClassFor("net.minecraft.client.input.KeyEvent"),256,0,0));}}
    private static void assertContainer(String name,int index,int count,int cursor){
        var future=server(()->{
            var container=(Container)serverLevel().getBlockEntity(origin);
            return List.of(container.getItem(index).getCount(),player().inventoryMenu.getCarried().getCount());
        });
        addFirst(name,()->{},future::isDone,()->{List<Integer> actual=(List<Integer>)future.join();check(name,actual.equals(List.of(count,cursor)));},2);
    }
    private static void capture(String label){
        try {
            Path p=output.resolve("screenshots").resolve(label.replaceAll("[^A-Za-z0-9._-]","-")+".png");
            try{
                Object image=call(ClassFor("net.minecraft.client.Screenshot"),"takeScreenshot",renderTarget());
                writeCapture(image,p,label);
            }catch(IllegalArgumentException modern){
                PENDING_CAPTURES.incrementAndGet();
                Consumer<Object> callback=image->{try{writeCapture(image,p,label);}catch(Throwable e){record(label+"-framebuffer","FAIL",e.toString());}finally{PENDING_CAPTURES.decrementAndGet();}};
                call(ClassFor("net.minecraft.client.Screenshot"),"takeScreenshot",renderTarget(),callback);
            }
        }catch(Throwable e){throw new IllegalStateException("Framebuffer capture failed",e);}
    }
    private static void writeCapture(Object image,Path p,String label){
        try{try{call(image,"writeToFile",p);}catch(IllegalArgumentException legacy){call(image,"writeToFile",p.toFile());}}
        finally{call(image,"close");}
        Consumer<Path> verify=CAPTURE_CHECKS.remove(label);if(verify!=null)verify.accept(p);
        Map<String,Object> result=new LinkedHashMap<>();result.put("name",label+"-framebuffer");result.put("status","CAPTURED");result.put("path",p.toString());RESULTS.add(result);
    }
    private static void registerEmitterPixelChecks(Object context,String label){
        int x=((Number)call(context,"contentX")).intValue(),y=((Number)call(context,"contentY")).intValue();
        int titleX=((Number)call(context,"windowX")).intValue()+5,titleY=((Number)call(context,"windowY")).intValue()+4;
        int guiWidth=((Number)call(mc.getWindow(),"getGuiScaledWidth")).intValue();
        CAPTURE_CHECKS.put(label,path->{
            try{
                var image=javax.imageio.ImageIO.read(path.toFile());
                double scale=image.getWidth()/(double)guiWidth;
                assertTextPixels(image,scale,"toms-emitter-label-visible",titleX,titleY,84,9,false);
                assertTextPixels(image,scale,"toms-emitter-count-visible",x+65,y+27,57,8,true);
                int[] buttonX={14,39,69,104},buttonWidth={20,25,30,35};
                for(int row=0;row<2;row++)for(int i=0;i<4;i++)assertTextPixels(image,scale,"toms-emitter-adjustment-"+(row*4+i)+"-visible",x+buttonX[i]+3,y+8+row*40,buttonWidth[i]-6,8,true);
            }catch(java.io.IOException failure){throw new IllegalStateException("Cannot inspect emitter framebuffer",failure);}
        });
    }
    private static void assertTextPixels(java.awt.image.BufferedImage image,double scale,String name,int x,int y,int width,int height,boolean light){
        int pixels=0;
        for(int py=Math.max(0,(int)Math.floor(y*scale));py<Math.min(image.getHeight(),(int)Math.ceil((y+height)*scale));py++)
            for(int px=Math.max(0,(int)Math.floor(x*scale));px<Math.min(image.getWidth(),(int)Math.ceil((x+width)*scale));px++){
                int rgb=image.getRGB(px,py),r=(rgb>>16)&255,g=(rgb>>8)&255,b=rgb&255;
                if(light?r>225&&g>225&&b>225:r<100&&g<100&&b<100)pixels++;
            }
        record(name,pixels>8?"PASS":"FAIL","visible text pixels="+pixels);
    }
    private static void check(String name,boolean condition){record(name,condition?"PASS":"FAIL",condition?"assertion true":"assertion false");}
    private static void record(String name,String status,String details){
        RESULTS.add(new LinkedHashMap<>(Map.of("name",name,"status",status,"details",details,"elapsedMs",System.currentTimeMillis()-startedAt)));
        SaltsInventoryUpdate.LOGGER.info("SIU_GAMEPLAY_CHECK name={} status={} details={}",name,status,details);
    }
    private static void finish(){
        finished=true;
        long failures=RESULTS.stream().filter(r->"FAIL".equals(r.get("status"))).count();
        Map<String,Object> report=new LinkedHashMap<>();report.put("scenario",SCENARIO);report.put("minecraft",VersionInfo.MINECRAFT_VERSION);report.put("loader",System.getenv("SIU_FUNCTIONAL_TEST_LOADER"));report.put("results",RESULTS);report.put("failures",failures);report.put("elapsedMs",System.currentTimeMillis()-startedAt);
        report.put("coreCodeSource",SaltsInventoryUpdate.class.getProtectionDomain().getCodeSource().getLocation().toString());
        report.put("runDirectory",Path.of("").toAbsolutePath().toString());
        report.put("completeCoreFeatureSuite", FULL_CORE);
        if (DESKTOP_LOAD) report.put("scope", "desktop-load");
        if (DESKTOP_LIFECYCLE) report.put("scope", "desktop-lifecycle");
        if(!ACCESSORY.isEmpty())report.put("nativeAccessoryFixture",ACCESSORY);
        if ("true".equalsIgnoreCase(System.getenv("SIU_QA_CHEST_CLOSE_ONLY"))) report.put("scope", "chest-close-issue-15");
        if (TOMS_PICKUP_ONLY) report.put("scope", "toms-pickup-issue-17");
        if (WINDOW_CONTROLS_ONLY) report.put("scope", "recipe-book-and-movement-controls");
        if ("true".equalsIgnoreCase(System.getenv("SIU_QA_NATIVE_VIEW"))) report.put("scope", "native-view-and-top-tab");
        if ("true".equalsIgnoreCase(System.getenv("SIU_QA_NATIVE_VIEW_PLAYER_ONLY"))) report.put("scope", "native-player-inventory-periodic-sync");
        if (INVENTORY_SORT_ONLY) report.put("scope", "in-place-inventory-sorting");
        if (MOUSE_TWEAKS_ONLY) report.put("scope","mouse-tweaks-core-only");
        if (MANUAL_MOUSE_TWEAKS) report.put("scope","mouse-tweaks-computer-use-fixture");
        if (KEYBINDS_ONLY) report.put("scope", "key-bindings-and-inventory-hold");
        if (BROWSER_SEARCH_ONLY) report.put("scope", "ancient-remnants-browser-search");
        if (RAISED_ONLY) report.put("scope", "raised-hud-interoperability");
        if (HUD_VISIBILITY_ONLY) report.put("scope", "window-hosted-hud-visibility");
        if (HUD_MOVEMENT_ONLY) report.put("scope", "window-hosted-hud-movement");
        if (SPATIAL_ONLY) report.put("scope", "spatial-gui-"+VersionInfo.MINECRAFT_VERSION+"-"+System.getenv("SIU_FUNCTIONAL_TEST_LOADER"));
        Map<String,String> mods=loadedMods();report.put("loadedMods",mods);
        if(mods.containsKey("salts_inventory_compat"))report.put("compatibilityCodeSource",ClassFor("com.salts_inventory_update.compat.CompatibilityBootstrap").getProtectionDomain().getCodeSource().getLocation().toString());
        try{Files.writeString(output.resolve("results.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));}catch(Exception e){SaltsInventoryUpdate.LOGGER.error("Cannot save QA result",e);}
        SaltsInventoryUpdate.LOGGER.info("SIU_GAMEPLAY_SUMMARY status={} failures={} records={} output={}",failures==0?"PASS":"FAIL",failures,RESULTS.size(),output);
        mc.stop();
    }
    private static Map<String,String> loadedMods(){
        Map<String,String> result=new TreeMap<>();
        try{
            Object loader=call(ClassFor("net.fabricmc.loader.api.FabricLoader"),"getInstance");
            for(Object c:(Collection<?>)call(loader,"getAllMods")){Object metadata=call(c,"getMetadata");result.put(call(metadata,"getId").toString(),call(call(metadata,"getVersion"),"getFriendlyString").toString());}
        }catch(Throwable absentFabric){
            try{Object list;try{list=call(ClassFor("net.neoforged.fml.ModList"),"get");}catch(Throwable absentNeo){list=call(ClassFor("net.minecraftforge.fml.ModList"),"get");}
                for(Object m:(List<?>)call(list,"getMods"))result.put(call(m,"getModId").toString(),call(m,"getVersion").toString());
            }catch(Throwable e){result.put("discovery-error",e.toString());}
        }return result;
    }
    private static void add(String n,Runnable s,BooleanSupplier r,Runnable v,int t){STEPS.addLast(new Step(n,s,r,v,t));}
    private static void addFirst(String n,Runnable s,BooleanSupplier r,Runnable v,int t){STEPS.addFirst(new Step(n,s,r,v,t));}
    private static Object registryValue(String registry,String id){if(VersionInfo.MINECRAFT_VERSION.equals("1.20.1")&&id.startsWith("toms_storage:")&&!id.startsWith("toms_storage:ts."))id=id.replace("toms_storage:","toms_storage:ts.");Object values=field(ClassFor("net.minecraft.core.registries.BuiltInRegistries"),registry);for(Object value:(Iterable<?>)values)if(id.equals(call(values,"getKey",value).toString()))return value;return null;}
    private static Class<?> ClassFor(String name){try{return Class.forName(name);}catch(Exception e){throw new IllegalStateException(e);}}
    private static Object enumValue(String type,String name){return Enum.valueOf((Class)ClassFor(type),name);}
    private static Object construct(Class<?> type,Object...args){for(Constructor<?> c:type.getDeclaredConstructors())if(matches(c.getParameterTypes(),args)){try{c.setAccessible(true);return c.newInstance(args);}catch(ReflectiveOperationException e){throw new IllegalStateException(e);}}throw new IllegalArgumentException("Constructor not found: "+type);}
    private static Object field(Object target,String name){Class<?> cls=target instanceof Class<?> type?type:target.getClass();for(Class<?> c=cls;c!=null;c=c.getSuperclass())try{Field f=c.getDeclaredField(name);f.setAccessible(true);return f.get(target instanceof Class<?>?null:target);}catch(NoSuchFieldException e){}catch(Exception e){throw new IllegalStateException(e);}throw new IllegalArgumentException("Field not found: "+cls+"."+name);}
    private static Object call(Object target,String name,Object...args){
        Class<?> cls=target instanceof Class<?> type?type:target.getClass();
        for(Class<?> c=cls;c!=null;c=c.getSuperclass())for(Method m:c.getDeclaredMethods())if(m.getName().equals(name)&&matches(m.getParameterTypes(),args))try{m.setAccessible(true);return m.invoke(target instanceof Class<?>?null:target,args);}catch(InvocationTargetException e){throw new IllegalStateException(e.getCause());}catch(Exception e){throw new IllegalStateException(e);}
        for(Method m:cls.getMethods())if(m.getName().equals(name)&&matches(m.getParameterTypes(),args))try{return m.invoke(target instanceof Class<?>?null:target,args);}catch(Exception e){throw new IllegalStateException(e);}
        throw new IllegalArgumentException("Method not found: "+cls+"."+name+"/"+args.length);
    }
    private static boolean matches(Class<?>[] types,Object[] args){if(types.length!=args.length)return false;for(int i=0;i<types.length;i++){if(args[i]==null){if(types[i].isPrimitive())return false;}else if(!box(types[i]).isInstance(args[i]))return false;}return true;}
    private static Class<?> box(Class<?> c){if(!c.isPrimitive())return c;if(c==int.class)return Integer.class;if(c==long.class)return Long.class;if(c==double.class)return Double.class;if(c==float.class)return Float.class;if(c==boolean.class)return Boolean.class;if(c==byte.class)return Byte.class;if(c==short.class)return Short.class;if(c==char.class)return Character.class;return c;}
}
