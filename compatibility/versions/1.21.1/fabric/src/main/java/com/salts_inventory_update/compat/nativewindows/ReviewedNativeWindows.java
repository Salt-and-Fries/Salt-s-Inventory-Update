package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.api.client.input.MouseButtonEvent;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.GuiGraphics;
import com.google.gson.Gson;
import com.salts_inventory_update.api.client.desktop.*;
import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Reviewed live compositions. Original menus, renderers and server actions remain authoritative. */
public final class ReviewedNativeWindows {
    static final net.minecraft.resources.ResourceLocation CRAFTING_TWEAKS =
            ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "craftingtweaks/table");
    public static final boolean REBORN_VARIANT_COUNTS = false;
    private static final String CATALOG = "/salts_inventory_compat/native-windows/project-everything.json";
    private static final RegistrationSet<String> REGISTERED = new RegistrationSet<>();
    private static final Set<String> NATIVE_ONLY = NativeOnlyMenus.IDS;
    private static Profile[] profiles;
    private ReviewedNativeWindows() { }

    public static void initializeCommon() {
        LinkedMachines.initialize();
        EnderMenus.initialize();
        FtbTrash.initialize();
        if (DesktopEnvironment.isModLoaded("ftbessentials"))
            CompatibilityRegistrations.register("ftbessentials", () -> DesktopServerApi.registerPlayerMenu(
                ResourceLocation.fromNamespaceAndPath("ftbessentials", "trashcan"), FtbTrash::disposable));
        if (DesktopEnvironment.isModLoaded("cosmeticarmorreworked"))
            CompatibilityRegistrations.register("cosmeticarmorreworked", () -> DesktopServerApi.registerPlayerMenu(
                ResourceLocation.fromNamespaceAndPath("cosmeticarmorreworked", "inventorycosarmor"),
                provider -> provider.getClass().getName().equals("lain.mods.cos.impl.inventory.InventoryCosArmor")));
        if (DesktopEnvironment.isModLoaded("fastbench"))
            CompatibilityRegistrations.register("fastbench", FastWorkbenchResults::initialize);
        CompactMachineRooms.initialize();
        FishingMenus.initialize();
        MythMenus.initialize(false);
        BiblioMenus.initialize(false);
        GaloreMenus.initialize();
        TempadMenus.initialize();
        ProductiveMenus.initialize();
        MobGrindingMenus.initialize(false);
        ModularBeeMenus.initialize();
        ForceCraftMenus.initialize(ForceCardMessages::bind);
        WitcheryMachines.initialize();
        AgritechMenus.initialize();
        EquipmentMenus.initialize();
        SolderingActions.initialize(net.minecraft.resources.ResourceLocation::tryParse);
        SilentGearMenus.initialize(SilentGearMenus.WorkChannel.WORK_MODE);
        TheurgyMenus.initialize(TheurgyMenus.LEGACY);
        StellarMenus.initialize(false);
        if (DesktopEnvironment.isModLoaded(StellarMenus.MOD))
            DesktopEnvironment.onServerStarting(server -> StellarVehicleSources.install());
        ArsenalMenus.initialize();
        ReliquaryMenus.initialize(true);
        ActuallyMenus.initialize();
        McJtyMenus.initializeCommon();
        ColonyMenus.initialize(ColonySamples::read);
        if (DesktopEnvironment.isModLoaded(UncraftingControls.MOD))
            DesktopEnvironment.onServerStarting(server -> bindUncrafting());
        CompatibilityRegistrations.register(OccultStorage.MOD, () -> {
            OccultStorage.initialize();
            LegacySpiritFilters.initialize();
        });
        if (DesktopEnvironment.isModLoaded(StationSupport.MOD))
            CompatibilityRegistrations.register(StationSupport.MOD, StationSupport::initialize);
        CompatibilityRegistrations.register("transmog", TransmogOpening::initialize);
        if (DesktopEnvironment.isModLoaded("fuelgoeshere"))
            CompatibilityRegistrations.register("fuelgoeshere", FuelRouting::install);
        if (DesktopEnvironment.isModLoaded("eternal_starlight"))
            DesktopEnvironment.onServerStarting(server -> bindAlloyFurnace());
        if (DesktopEnvironment.isModLoaded("craftingtweaks")) CompatibilityRegistrations.register("craftingtweaks", () -> {
            var actions = CraftingGridActions.bind(net.minecraft.world.entity.player.Player.class);
            DesktopServerApi.registerPayload(MenuType.CRAFTING, CRAFTING_TWEAKS, actions);
            DesktopServerApi.registerPlayerPayload(CRAFTING_TWEAKS, actions::player);
        });
        CompatibilityRegistrations.register("energizedpower", EnergizedPowerSources::initialize);
        CompatibilityRegistrations.register("toolbelt", ToolBeltSources::initialize);
        if (DesktopEnvironment.isModLoaded(FurnitureAppliance.MOD))
            DesktopEnvironment.onServerStarting(server -> bindAppliances());
        if (DesktopEnvironment.isModLoaded(DisenchantMenus.MOD))
            DesktopEnvironment.onServerStarting(server -> bindDisenchanting());
        if (DesktopEnvironment.isModLoaded(TrashCanMenus.MOD))
            DesktopEnvironment.onServerStarting(server -> bindTrashCans());
        if (DesktopEnvironment.isModLoaded(MagnetControls.MOD))
            DesktopEnvironment.onServerStarting(server -> bindMagnets());
        if (DesktopEnvironment.isModLoaded(CollectorControls.MOD))
            DesktopEnvironment.onServerStarting(server -> bindCollectors());
        if (DesktopEnvironment.isModLoaded(CarvingControls.MOD))
            DesktopEnvironment.onServerStarting(server -> bindCarving());
        if (DesktopEnvironment.isModLoaded(ChiselControls.MOD))
            DesktopEnvironment.onServerStarting(server -> bindChisels());
        if (DesktopEnvironment.isModLoaded(MeterControls.MOD))
            DesktopEnvironment.onServerStarting(server -> bindMeters());
        CompatibilityRegistrations.register(ArtificeSelections.MOD, ArtificeSelections::initialize);
        CompatibilityRegistrations.register(SpellStations.MOD, () -> SpellStations.initialize(false));
        ArsMenus.initialize();
        if (DesktopEnvironment.isModLoaded(AuraCrates.MOD))
            DesktopEnvironment.onServerStarting(server -> AuraCrates.register());
        if (DesktopEnvironment.isModLoaded(AstralMenus.MOD))
            DesktopEnvironment.onServerStarting(server -> AstralMenus.register());
        CompatibilityRegistrations.register(MysticCodeSources.MOD, MysticCodeSources::initialize);
        CompatibilityRegistrations.register("energizedpower", EnergizedPowerActions::initialize);
        if (DesktopEnvironment.isModLoaded("invtweaks")) CompatibilityRegistrations.register("invtweaks", () -> {
            var playerSort = RefoxedSort.bind(false, DesktopItemSources::isFavorite);
            DesktopServerApi.registerPlayerPayload(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/player"), playerSort::handle);
            DesktopServerApi.registerStorageAction(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/storage"),
                RefoxedStorage.bind(false, playerSort));
        });
        if (DesktopEnvironment.isModLoaded("inventoryessentials")) CompatibilityRegistrations.register("inventoryessentials", () -> {
            var rules = EssentialsActions.bind(net.minecraft.world.item.ItemStack::isSameItemSameComponents, DesktopItemSources::isFavorite);
            DesktopServerApi.registerStorageAction(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "inventoryessentials/menu"), rules);
            DesktopServerApi.registerPlayerPayload(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "inventoryessentials/armor"),
                (player, data) -> rules.equip(player, data, (slot, item) -> slot.setByPlayer(item, slot.getItem().copy())));
        });
        if (DesktopEnvironment.isModLoaded("trashslot")) CompatibilityRegistrations.register("trashslot", () ->
            DesktopServerApi.registerPlayerPayload(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "trashslot/inventory"),
                TrashActions.bind(TrashActions.Release.COMPONENTS,
                    net.minecraft.world.item.ItemStack::isSameItemSameComponents)::handle));
        CompatibilityRegistrations.register("easyanvils", EasyAnvilsActions::initialize);
        CompatibilityRegistrations.register("exposure", ExposureRenameActions::initialize);
        CompatibilityRegistrations.register("gallery", GalleryItemSources::initialize);
        CompatibilityRegistrations.register("spawn", SpawnInventoryBridge::initializeCommon);
        ReviewedEntityInventories.initializeCommon();
        CompatibilityRegistrations.register("supplementaries", SupplementariesTrading::initializeCommon);
        CompatibilityRegistrations.register("mowziesmobs", MowzieInventories::initializeCommon);
        CompatibilityRegistrations.register("mowziesmobs", MowzieTradeActions::initialize);
        CompatibilityRegistrations.register("smallships", SmallShipsActions::initialize);
        DesktopEnvironment.onServerStarting(server -> NativeOnlyMenus.install());
    }
    // Fuel and coolant must take precedence over the nine unrestricted ingredient slots.
    private static void bindAlloyFurnace() {
        CompatibilityRegistrations.register("eternal_starlight", () ->
                FuelRouting.bind(NativeMenuSupport.type("eternal_starlight:alloy_furnace")));
    }

    private static void bindAppliances() {
        CompatibilityRegistrations.register(FurnitureAppliance.MOD, () -> {
            var channel = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "refurbished_furniture/machine");
            FurnitureAppliance.bind((type, action) -> DesktopServerApi.registerNativePayload(type, channel, action));
            WorkshopActions.bind((type, action) -> DesktopServerApi.registerNativePayload(type, channel, action),
                (player, session, data) -> com.salts_inventory_update.api.server.desktop.DesktopSessions
                    .sendSessionPayload(player, session, channel, data));
        });
    }

    private static void bindCarving() {
        CompatibilityRegistrations.register(CarvingControls.MOD, () -> {
            CarvingControls.bindReborn();
            TeamChisel.install((type, channel, action) -> DesktopServerApi.registerNativePayload(type,
                    ResourceLocation.fromNamespaceAndPath(CarvingControls.MOD, channel), action));
        });
    }

    private static void bindMeters() {
        CompatibilityRegistrations.register(MeterControls.MOD, () -> MeterControls.bind(false, (type, action) ->
            DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath(MeterControls.MOD, "client_action"), action)));
    }

    private static void bindChisels() {
        CompatibilityRegistrations.register(ChiselControls.MOD, () -> ChiselControls.bind((type, action) ->
            DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath(ChiselControls.MOD, "main"), action)));
    }

    private static void bindDisenchanting() {
        CompatibilityRegistrations.register(DisenchantMenus.MOD, DisenchantMenus::legacy);
    }

    private static void bindTrashCans() {
        CompatibilityRegistrations.register(TrashCanMenus.MOD, () -> TrashCanMenus.bind(
            (type, action) -> DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath(TrashCanMenus.MOD, "main"), action),
            (bytes, player) -> NativePayloads.buffer(bytes, player.registryAccess())));
    }

    private static void bindCollectors() {
        CompatibilityRegistrations.register(CollectorControls.MOD, () -> CollectorControls.bind((type, action) ->
            DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath(CollectorControls.MOD, "main"), action)));
    }

    private static void bindMagnets() {
        CompatibilityRegistrations.register(MagnetControls.MOD, () -> MagnetControls.bind((type, action) ->
            DesktopServerApi.registerNativePayload(type, ResourceLocation.fromNamespaceAndPath(MagnetControls.MOD, "main"), action)));
    }

    private static void bindUncrafting() {
        CompatibilityRegistrations.register(UncraftingControls.MOD, () -> UncraftingControls.bind(false, (type, action) ->
                DesktopServerApi.registerNativePayload(type,
                        ResourceLocation.fromNamespaceAndPath(UncraftingControls.MOD, "switch_uncrafting_operation"), action)));
    }

    public static void initializeClient() {
        if (DesktopEnvironment.isModLoaded("keybindbundles")) CompatibilityRegistrations.register("keybindbundles",
                () -> DesktopClientApi.onClientStarted(client -> KeybindBundleFocus.install("ModKeyBindBundles")));
        WorkstationWindows.install();
        EnderWindows.install();
        CompactMachineWindow.install();
        FishingWindows.install();
        MythWindow.install(false);
        BiblioWindow.install(false);
        GaloreWindow.install(types -> DesktopClientApi.registerNativeMatcher(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "generatorgalore/generators"),
                0, types, lookup -> true, lookup -> new GaloreWindow()));
        TempadWindows.install();
        ProductiveWindow.install();
        MobGrindingWindow.install(false);
        ModularBeeWindow.install();
        ForceCraftWindow.install(ForceCardMessages::bind);
        WitcheryWindow.install();
        AgritechWindow.install();
        EquipmentWindow.install();
        SilentGearWindow.install();
        TheurgyWindow.install(TheurgyMenus.LEGACY);
        StellarWindow.install(false);
        ArsenalWindows.install();
        ActuallyWindow.install();
        if (DesktopEnvironment.isModLoaded(UncraftingControls.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindUncrafting());
            UncraftingWindow.install();
        }
        McJtyWindows.initializeClient(128);
        ColonyWindows.install(ColonySamples::read);
        NativeWindowPolish.installTemplate("torchmaster", "torchmaster:feral_flare_lantern", LanternWindow::new);
        PylonWindow.install();
        if (DesktopEnvironment.isModLoaded(MeterControls.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindMeters());
            MeterWindow.install();
        }
        OccultismWindow.install();
        HeartCanisterWindow.install(false);
        ReliquaryWindow.install(true);
        ArtificeWindow.install();
        SpellStationWindow.install();
        ArsWindows.install();
        if (DesktopEnvironment.isModLoaded(AuraCrates.MOD)) {
            com.salts_inventory_update.api.client.desktop.DesktopClientApi.onClientStarted(client -> AuraCrates.register());
            for (String id : AuraCrates.TYPES)
                NativeWindowPolish.install(AuraCrates.MOD, id, NativeWindowPolish::slots);
        }
        if (DesktopEnvironment.isModLoaded(AstralMenus.MOD)) AstralWindows.install();
        if (DesktopEnvironment.isModLoaded(VestMenus.MOD)) {
            for (String path : VestMenus.paths())
                NativeWindowPolish.install(VestMenus.MOD, VestMenus.MOD + ":" + path, NativeWindowPolish::slots);
        }
        if (DesktopEnvironment.isModLoaded(SpellStations.MOD))
            DesktopClientApi.onClientStarted(client -> SpellStations.register(false));
        if (DesktopEnvironment.isModLoaded(ArtificeSelections.MOD))
            DesktopClientApi.onClientStarted(client -> DesktopEnvironment.registerIntegration(
                ArtificeSelections.MOD, ArtificeSelections::install));
        if (DesktopEnvironment.isModLoaded(OccultStorage.MOD))
            DesktopClientApi.onClientStarted(client -> {
                LegacySpiritFilters.register();
                OccultCapacity.install(client);
            });
        OccultStorageWindow.install(() -> new OccultStorageWindow() {
            @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, com.salts_inventory_update.compat.SessionFragments> c,
                                                ResourceLocation key, byte[] data) {
                receive(c, key, data);
            }
        });
        if (DesktopEnvironment.isModLoaded(FurnitureAppliance.MOD)) CompatibilityRegistrations.register(FurnitureAppliance.MOD, () -> {
            DesktopClientApi.onClientStarted(client -> bindAppliances());
            var channel = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "refurbished_furniture/machine");
            for (var id : List.of(WorkshopActions.TABLE, WorkshopActions.POST))
                NativeWindowPolish.installTemplate(FurnitureAppliance.MOD, id,
                    () -> new WorkshopWindow((input, bytes) -> input.sendPayload(channel, bytes)) {
                        @Override public void customPayload(DesktopWindowContext<AbstractContainerMenu, Controls> c,
                                                            ResourceLocation key, byte[] data) {
                            if (key.equals(channel)) receive(c, data);
                        }
                    });
            for (var appliance : FurnitureAppliance.values())
                NativeWindowPolish.installTemplate(FurnitureAppliance.MOD, appliance.id, () -> new ApplianceWindow(appliance) {
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        int operation = action(c, event.x(), event.y(), event.button());
                        if (operation < 0) return false;
                        if (c.sendPayload(channel, new byte[]{(byte) operation})) play(c);
                        return true;
                    }
                });
            var bindings = FurnitureFilters.Bindings.bind(false);
            DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "refurbished_furniture/filters"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new FurnitureFilters(bindings) {
                    @Override protected void draw(Button button, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        button.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        return click(c, event.x(), event.y(), event.button());
                    }
                });
        });
        if (DesktopEnvironment.isModLoaded("eternal_starlight")) {
            DesktopClientApi.onClientStarted(client -> bindAlloyFurnace());
            CompatibilityRegistrations.register("eternal_starlight", () -> DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "eternal_starlight/sections"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, StarlightSections.bind()));
        }
        if (DesktopEnvironment.isModLoaded(StationSupport.MOD))
            CompatibilityRegistrations.register(StationSupport.MOD, StationWindows::initialize);
        if (DesktopEnvironment.isModLoaded("fastbench"))
            CompatibilityRegistrations.register("fastbench", FastWorkbenchButtons::initialize);
        if (DesktopEnvironment.isModLoaded("malisisswitchesreborn"))
            CompatibilityRegistrations.register("malisisswitchesreborn", () -> DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "malisisswitchesreborn/catalogue"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, MalisisCatalogue.bind()));
        if (DesktopEnvironment.isModLoaded("fancytabsections")) CompatibilityRegistrations.register("fancytabsections", () -> {
            var bindings = FancySections.Bindings.bind(GuiGraphics.class);
            var textures = new EnumMap<FancySections.Art, ResourceLocation>(FancySections.Art.class);
            for (var art : FancySections.Art.values())
                textures.put(art, ResourceLocation.fromNamespaceAndPath("fancytabsections", art.path));
            DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "creative/sections"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new FancySections(bindings) {
                    @Override protected void draw(DesktopRenderContext<AbstractContainerMenu, Void> c, Art art,
                                                  int x, int y, int size, int source) {
                        c.texture(textures.get(art), x, y, 0, 0, size, size, source, source, source, source);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        return click(c, event.x(), event.y(), event.button());
                    }
                });
        });
        if (DesktopEnvironment.isModLoaded("craftingtweaks")) CompatibilityRegistrations.register("craftingtweaks", () ->
            CraftingControls.install(CRAFTING_TWEAKS,
                ResourceLocation.fromNamespaceAndPath("craftingtweaks", "gui.png")));
        boolean xycraftSearch = DesktopEnvironment.isModLoaded("xycraft_core");
        if (xycraftSearch || DesktopEnvironment.isModLoaded("allthetweaks")) {
            CompatibilityRegistrations.register(xycraftSearch ? "xycraft_core" : "allthetweaks", () ->
                DesktopClientApi.registerBuiltinAttachment(
                    ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "creative/search"),
                    DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new DesktopBuiltinAttachment() {
                        @Override public boolean manualCreativeSearchFocus() { return true; }
                        @Override public boolean clearCreativeSearchOnRightClick() { return xycraftSearch; }
                    }));
        }
        CompatibilityRegistrations.register("toolbelt", ToolBeltWindows::install);
        if (DesktopEnvironment.isModLoaded(CarvingControls.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindCarving());
            NativeWindowPolish.installTemplate(CarvingControls.MOD, CarvingControls.REBORN,
                    () -> new CarvingWindow(CarvingControls.REBORN));
            var selection = ResourceLocation.fromNamespaceAndPath(CarvingControls.MOD, "selection");
            NativeWindowPolish.installTemplate(CarvingControls.MOD, CarvingControls.TEAM,
                    () -> new CarvingWindow(CarvingControls.TEAM) {
                        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> context,
                                MouseButtonEvent event, boolean twice) {
                            int choice = variantAt(context, event.x(), event.y());
                            if (choice < 0) return false;
                            // The selection index is a one-byte VarInt for every visible cell.
                            if (event.button() == 0 && context.model().getSlot(choice).hasItem())
                                context.sendPayload(selection, new byte[] {(byte) choice, (byte) (context.shiftDown() ? 1 : 0)});
                            return true;
                        }
                    });
            NativeWindowPolish.installTemplate(CarvingControls.MOD, CarvingControls.AUTO,
                    () -> new CarvingWindow(CarvingControls.AUTO));
        }
        if (DesktopEnvironment.isModLoaded(ChiselControls.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindChisels());
            NativeWindowPolish.installTemplate(ChiselControls.MOD, ChiselControls.MENU, ChiselWindow::new);
        }
        if (DesktopEnvironment.isModLoaded(DisenchantMenus.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindDisenchanting());
            NativeWindowPolish.install(DisenchantMenus.MOD, DisenchantMenus.TABLE, DisenchantWindow::layout);
            NativeWindowPolish.install(DisenchantMenus.MOD, DisenchantMenus.MANUAL, DisenchantWindow::layout);
        }
        if (DesktopEnvironment.isModLoaded(TrashCanMenus.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindTrashCans());
            TrashCanWindow.install();
        }
        if (DesktopEnvironment.isModLoaded(MagnetControls.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindMagnets());
            MagnetWindow.install();
        }
        if (DesktopEnvironment.isModLoaded(CollectorControls.MOD)) {
            DesktopClientApi.onClientStarted(client -> bindCollectors());
            CollectorWindow.install();
        }
        if (DesktopEnvironment.isModLoaded(MysticCodeSources.MOD)) {
            DesktopClientApi.onClientStarted(client -> DesktopEnvironment.registerIntegration(
                MysticCodeSources.MOD, MysticCodeSources::install));
            NativeWindowPolish.install(MysticCodeSources.MOD, MysticCodeSources.MENU, NativeWindowPolish::slots);
        }
        CompatibilityRegistrations.register("computercraft", ComputerCraftWindows::install);
        if (DesktopEnvironment.isModLoaded("energizedpower"))
            DesktopClientApi.onClientStarted(client -> CompatibilityRegistrations.register(
                    "energizedpower", EnergizedPowerActions::install));
        SolderingWindow.install(net.minecraft.resources.ResourceLocation::tryParse,
                recipe -> ((net.minecraft.world.item.crafting.RecipeHolder<?>) recipe).id());
        EnergizedPowerWindows.install(types -> DesktopClientApi.registerNativeMatcher(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "energizedpower/machines"),
                0, types, lookup -> true, lookup -> EnergizedPowerWindows.create(lookup.menu().getClass())));
        CompatibilityRegistrations.register("easyanvils", () -> {
            EasyAnvilsActions.install();
            DesktopClientApi.onClientStarted(client -> EasyAnvilsActions.install());
        });
        CompatibilityRegistrations.register("exposure", () -> {
            ExposureRenameActions.install();
            DesktopClientApi.onClientStarted(client -> ExposureRenameActions.install());
        });
        CompatibilityRegistrations.register("spawn", SpawnInventoryBridge::initializeClient);
        ReviewedEntityInventories.initializeClient();
        CompatibilityRegistrations.register("supplementaries", SupplementariesTrading::initializeClient);
        CompatibilityRegistrations.register("mowziesmobs", MowzieInventories::initializeClient);
        for (String mod : NativeOnlyMenus.SCRIPT_MODS) {
            if (DesktopEnvironment.isModLoaded(mod))
                CompatibilityRegistrations.register(mod, () ->
                    NativeWindowPolish.install(mod, mod + ":menu", NativeWindowPolish::slots));
        }
        // Safe uses the vanilla chest screen with a custom menu type. Match
        // the exact menu, not Minecraft's mapping-dependent screen class name.
        CompatibilityRegistrations.register("supplementaries", () ->
            NativeWindowPolish.install("supplementaries","supplementaries:safe",NativeWindowPolish::slots));
        // Visual Workbench owns a separate menu type even though its screen is
        // vanilla crafting. Give it an explicit composition rather than bars.
        CompatibilityRegistrations.register("visualworkbench", () ->
            NativeWindowPolish.install("visualworkbench","visualworkbench:crafting",NativeBatchLayouts::visualWorkbench));
        CompatibilityRegistrations.register("sophisticatedstorage", () ->
            NativeWindowPolish.install("sophisticatedstorage","sophisticatedstorage:decoration_table",NativeMachineLayouts::decorationTable));
        CompatibilityRegistrations.register("niftycarts", () ->
            NativeWindowPolish.install("niftycarts","niftycarts:seed_drill",NativeWindowPolish::slots));
        CompatibilityRegistrations.register("niftycarts", () -> {
            for (String menu : List.of("chest_four_rows", "chest_eight_rows", "chest_quad"))
                NativeWindowPolish.install("niftycarts","niftycarts:"+menu,NativeWindowPolish::slots);
        });
        CompatibilityRegistrations.register("waystones", () ->
            NativeWindowPolish.install("waystones","waystones:waystone_modifiers",WaystoneLayout::modifiers));
        if (DesktopEnvironment.isModLoaded("ftblibrary")) {
            CompatibilityRegistrations.register("ftblibrary", () -> {
                var bindings = FtbSidebar.Bindings.bind(false);
                DesktopClientApi.registerBuiltinAttachment(
                    ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "ftblibrary/sidebar"),
                    DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new FtbSidebar(bindings) {
                        @Override protected void draw(AbstractWidget widget, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                            widget.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
                        }
                        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                              MouseButtonEvent event, boolean twice) {
                            var widget = press(c, event.x(), event.y(), event.button());
                            return widget != null && accepted(widget.mouseClicked(event.x(), event.y(), event.button()));
                        }
                        @Override public boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                               MouseButtonEvent event) {
                            var widget = release(event.button(), event.x(), event.y());
                            return widget != null && widget.mouseReleased(event.x(), event.y(), event.button());
                        }
                    });
            });
        }
        if (DesktopEnvironment.isModLoaded("invtweaks")) CompatibilityRegistrations.register("invtweaks", () -> {
            var atlas = ResourceLocation.fromNamespaceAndPath("invtweaks", "textures/gui/button_sprites.png");
            var bindings = RefoxedButton.Bindings.bind(false);
            var storageChannel = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/storage");
            for (boolean storage : new boolean[]{false, true}) {
                var channel = storage ? storageChannel : ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/player");
                java.util.function.Supplier<DesktopBuiltinAttachment> buttons =
                    () -> new RefoxedButton(bindings, storage) {
                        @Override protected boolean replaceButtons(AbstractContainerMenu menu) {
                            return DesktopClientApi.replacesInventoryControls(menu);
                        }
                        @Override protected void draw(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y, int u, boolean hover) {
                            c.texture(atlas, x, y, u, hover ? 16 : 0, 14, 16, 14, 16, 256, 256);
                        }
                        @Override protected boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data) {
                            return c.sendPayload(channel, data);
                        }
                        @Override public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                                     int id, com.salts_inventory_update.api.client.input.KeyEvent event) {
                            if (event.hasControlDown() && event.hasShiftDown() && c.minecraft().options.keyDrop.matches(event.key(), event.scancode())
                                    && canThrowAll(c, id))
                                return c.sendPayload(storageChannel, new byte[]{RefoxedStorage.DROP, (byte) (id >>> 8), (byte) id});
                            return shortcut(c, id, com.mojang.blaze3d.platform.InputConstants.getKey(event.key(), event.scancode()));
                        }
                        @Override public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                                       int id, MouseButtonEvent event) {
                            return shortcut(c, id, com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(event.button()));
                        }
                        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                              MouseButtonEvent event, boolean twice) {
                            return click(c, event.x(), event.y(), event.button());
                        }
                    };
                DesktopClientApi.registerBuiltinAttachment(channel, storage
                    ? DesktopWorkspaceWindow.Kind.STORAGE : DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, buttons);
                if (storage && DesktopEnvironment.isModLoaded("computercraft"))
                    DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/printer"),
                        DesktopWorkspaceWindow.Kind.OTHER, RefoxedStorage::printer, buttons);
                if (storage && DesktopEnvironment.isModLoaded("ironfurnaces"))
                    DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/factory"),
                        DesktopWorkspaceWindow.Kind.OTHER, RefoxedStorage::furnace, buttons);
                if (storage) {
                    DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/workbench"),
                        DesktopWorkspaceWindow.Kind.CRAFTING, RefoxedStorage::grid, buttons);
                    DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "invtweaks/crafter"),
                        DesktopWorkspaceWindow.Kind.OTHER, RefoxedStorage::grid, buttons);
                }
            }
        });
        if (DesktopEnvironment.isModLoaded("patchouli")) CompatibilityRegistrations.register("patchouli", () -> {
            var bindings = PatchouliButton.Bindings.bind(net.minecraft.resources.ResourceLocation::tryParse);
            DesktopClientApi.registerBuiltinAttachment(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "patchouli/inventory"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, menu -> bindings.configuredBook() != null,
                () -> new PatchouliButton(bindings) {
                    @Override protected void draw(Button widget, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        widget.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        var widget = hit(c, event.x(), event.y());
                        return widget != null && widget.mouseClicked(event.x(), event.y(), event.button());
                    }
                });
        });
        if (DesktopEnvironment.isModLoaded("inventoryessentials")) CompatibilityRegistrations.register("inventoryessentials", () -> {
            var channel = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "inventoryessentials/menu");
            var bindings = EssentialsControls.Bindings.bind(net.minecraft.world.item.ItemStack::isSameItemSameComponents,
                null);
            var equipment = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "inventoryessentials/armor");
            for (var kind : java.util.List.of(DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY,
                    DesktopWorkspaceWindow.Kind.STORAGE, DesktopWorkspaceWindow.Kind.CHARACTER)) {
                String owner = kind == DesktopWorkspaceWindow.Kind.STORAGE ? "storage" :
                    kind == DesktopWorkspaceWindow.Kind.CHARACTER ? "character" : "player";
                var id = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "inventoryessentials/" + owner);
                DesktopClientApi.registerBuiltinAttachment(id, kind,
                    () -> new EssentialsControls(bindings) {
                        @Override protected boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data) {
                            return c.sendPayload(channel, data);
                        }
                        @Override protected boolean transfer(DesktopInputContext<AbstractContainerMenu, Void> c, int slot,
                                java.util.function.Function<DesktopInputContext.TransferTarget, byte[]> data) {
                            return c.sendTransferPayload(slot, channel, data);
                        }
                        @Override public boolean inventoryOutsidePressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                MouseButtonEvent event) {
                            return outside(c, event, event.button());
                        }
                        @Override protected boolean armor(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, byte op) {
                            return c.sendTransferPayload(slot, equipment, target -> target == DesktopInputContext.TransferTarget.STORAGE
                                ? null : new byte[]{op, (byte) slot});
                        }
                        @Override protected boolean drop(DesktopInputContext<AbstractContainerMenu, Void> c, int slot) {
                            var target = c.menuSlot(slot);
                            return target != null && !DesktopItemSources.isFavorite(target.getItem())
                                && c.clickSlot(slot, 1, net.minecraft.world.inventory.ClickType.THROW);
                        }
                        @Override protected boolean pick(DesktopInputContext<AbstractContainerMenu, Void> c, int slot, int button) {
                            return c.clickSlot(slot, button, net.minecraft.world.inventory.ClickType.PICKUP);
                        }
                        @Override public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                int slot, com.salts_inventory_update.api.client.input.KeyEvent event) {
                            return shortcut(c, slot, false, event, event.key(), event.scancode(), event.modifiers());
                        }
                        @Override public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                int slot, MouseButtonEvent event) {
                            return shortcut(c, slot, true, event, event.button(), 0, 0);
                        }
                        @Override public boolean inventoryMouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c,
                                int slot, MouseButtonEvent event) {
                            return drag(c, slot, event.button());
                        }
                    });
            }
        });
        if (DesktopEnvironment.isModLoaded("trashslot")) CompatibilityRegistrations.register("trashslot", () -> {
            var channel = ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "trashslot/inventory");
            var bindings = TrashBindings.bind(TrashActions.Release.COMPONENTS, GuiGraphics.class,
                null);
            DesktopClientApi.registerBuiltinAttachment(channel, DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY,
                () -> new TrashSlotPanel(bindings) {
                    @Override protected void emptyIcon(DesktopRenderContext<AbstractContainerMenu, Void> c, int x, int y) {
                        // TrashSlot draws its plate at +1 on the legacy depth buffer.
                        var pose = c.nativeGraphics().pose();
                        pose.pushPose();
                        try {
                            pose.translate(0, 0, 2);
                            c.texture(ResourceLocation.fromNamespaceAndPath("trashslot", "textures/item/trashcan.png"), x, y,
                                0, 0, 16, 16, 16, 16, 16, 16);
                        } finally { pose.popPose(); }
                    }
                    @Override protected boolean send(DesktopInputContext<AbstractContainerMenu, Void> c, byte[] data) {
                        return c.sendPayload(channel, data);
                    }
                    @Override public boolean inventoryKeyPressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                                 int slotId, com.salts_inventory_update.api.client.input.KeyEvent event) {
                        return shortcut(c, slotId, false, event, event.key(), event.scancode(), event.modifiers());
                    }
                    @Override public boolean inventoryMousePressed(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                                   int slotId, MouseButtonEvent event) {
                        return shortcut(c, slotId, true, event, event.button(), 0, 0);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        return click(c, event.x(), event.y(), event.button());
                    }
                    @Override public boolean mouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, double dx, double dy) {
                        return event.button() == 0 && move(event.x(), event.y(), true);
                    }
                    @Override public boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event) {
                        return event.button() == 0 && move(event.x(), event.y(), false);
                    }
                });
        });
        if (DesktopEnvironment.isModLoaded("darkmodeeverywhere")) CompatibilityRegistrations.register("darkmodeeverywhere", () -> {
            var theme = DarkModeButton.Bindings.bind(false);
            DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "darkmodeeverywhere/inventory"),
                DesktopWorkspaceWindow.Kind.PLAYER_INVENTORY, () -> new DarkModeButton(theme) {
                    @Override protected void draw(AbstractWidget widget, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        widget.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        var widget = hit(c, event.x(), event.y());
                        return widget != null && widget.mouseClicked(event.x(), event.y(), event.button());
                    }
                });
        });
        var launchers = new CharacterLaunchers();
        launchers.advancements(bindings -> {
            DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "betteradvancements/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new AdvancementTab(bindings) {
                    @Override protected void draw(AbstractWidget widget, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        // The inline tooltip cannot be emitted inside the tab's backing clip.
                        widget.render(c.nativeGraphics(), Integer.MIN_VALUE, Integer.MIN_VALUE, 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        var widget = hit(c, event.x(), event.y());
                        return widget != null && widget.mouseClicked(event.x(), event.y(), event.button());
                    }
                });
        });
        launchers.waystones(GuiGraphics.class, true, bindings -> {
            DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "waystones/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new WaystoneButton(bindings) {
                    @Override protected void draw(Button widget, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        widget.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        var widget = hit(c, event.x(), event.y());
                        return widget != null && c.carriedStack().isEmpty()
                            && widget.mouseClicked(event.x(), event.y(), event.button());
                    }
                });
        });
        launchers.muffler(false, (bindings, waystones) -> {
            DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "extremesoundmuffler/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new MufflerButton(bindings, waystones) {
                    @Override protected void draw(AbstractWidget widget, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        widget.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        var widget = press(c, event.x(), event.y(), event.button());
                        return widget != null && (event.button() == 1 || widget.mouseClicked(event.x(), event.y(), event.button()));
                    }
                    @Override public boolean mouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, double dx, double dy) {
                        return drag(c, event.x(), event.y(), event.button());
                    }
                    @Override public boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event) {
                        return release(c, event.x(), event.y(), event.button());
                    }
                });
        });
        CompatibilityRegistrations.register("botania", () ->
            NativeWindowPolish.install("botania","botania:hand_of_ender",NativeWindowPolish::slots));
        launchers.cosmetics((bindings, waystones) -> {
            DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "cosmeticarmorreworked/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new CosmeticArmorButton(bindings, waystones) {
                    @Override protected boolean toggleExisting() {
                        var type = NativeMenuSupport.type(CosmeticArmorPanel.MENU);
                        return type != null && DesktopClientApi.toggleHostedMenu(type);
                    }
                    @Override protected void draw(Button widget, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        widget.render(c.nativeGraphics(), c.mouseX(), c.mouseY(), 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        var widget = hit(c, event.x(), event.y());
                        return widget != null && c.carriedStack().isEmpty()
                            && widget.mouseClicked(event.x(), event.y(), event.button());
                    }
                });
        });
        launchers.attributes("apothic_attributes", GuiGraphics.class, bindings -> {
            DesktopClientApi.registerBuiltinAttachment(
                ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "apothic_attributes/character"),
                DesktopWorkspaceWindow.Kind.CHARACTER, () -> new AttributePanel(bindings) {
                    @Override protected void draw(Renderable part, DesktopRenderContext<AbstractContainerMenu, Void> c) {
                        part.render(c.nativeGraphics(), pointerX(part, c), c.mouseY(), 0f);
                    }
                    @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, boolean twice) {
                        var part = hit(c, event.x(), event.y());
                        return part != null && part.mouseClicked(event.x(), event.y(), event.button());
                    }
                    @Override public boolean mouseDragged(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                          MouseButtonEvent event, double dx, double dy) {
                        var part = drag(c);
                        return part != null && part.mouseDragged(event.x(), event.y(), event.button(), dx, dy);
                    }
                    @Override public boolean mouseReleased(DesktopInputContext<AbstractContainerMenu, Void> c, MouseButtonEvent event) {
                        cancelPointer(c);
                        return false;
                    }
                    @Override public boolean mouseScrolled(DesktopInputContext<AbstractContainerMenu, Void> c,
                                                           double x, double y, double dx, double dy) {
                        var part = scroll(c, x, y);
                        return part != null && part.mouseScrolled(x, y, dx, dy);
                    }
                });
        });
        CompatibilityRegistrations.register("salts_inventory_compat:catalog", ReviewedNativeWindows::install);
        DesktopClientApi.onClientStarted(client -> install());
    }
    private static synchronized Profile[] catalog() {
        if (profiles == null) {
            try (var stream = ReviewedNativeWindows.class.getResourceAsStream(CATALOG)) {
                if (stream == null) throw new IllegalStateException("Missing reviewed native-window catalog");
                profiles = new Gson().fromJson(new InputStreamReader(stream, StandardCharsets.UTF_8), Profile[].class);
            } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
        }
        return profiles;
    }
    private static synchronized void install() {
        var selected = Arrays.stream(catalog()).filter(p -> Arrays.stream(p.mods).anyMatch(DesktopEnvironment::isModLoaded)).toList();
        boolean moonlight = DesktopEnvironment.isModLoaded("moonlight");
        for (MenuType<?> type : BuiltInRegistries.MENU) {
            var id = BuiltInRegistries.MENU.getKey(type);
            // Includes native vanilla-shaped inventories such as the Safe, which
            // need opening bytes but deliberately keep SIU's existing layout.
            if(id!=null&&!NATIVE_ONLY.contains(id.toString())&&!id.toString().equals("supplementaries:red_merchant")
                && moonlight) CompatibilityRegistrations.register("moonlight", () -> MoonlightMenuFactories.register(type));
            if (id == null || REGISTERED.contains(id.toString()) || NATIVE_ONLY.contains(id.toString()) || id.toString().equals("supplementaries:red_merchant")) continue;
            var matching = selected.stream().filter(p -> accepts(p,id)).toList();
            if (matching.isEmpty()) continue;
            // Existing direct definitions (including AE2's authenticated native host) win.
            String owner = Arrays.stream(matching.get(0).mods).filter(DesktopEnvironment::isModLoaded).findFirst().orElseThrow();
            CompatibilityRegistrations.register(owner, () -> {
                if (id.toString().equals("transmog:transmog")) TransmogResult.register(type);
                DesktopClientApi.registerNativeMatcher(ResourceLocation.fromNamespaceAndPath("salts_inventory_compat", "reviewed/"+id.getNamespace()+"/"+id.getPath()),
                    -100, Set.of(type), lookup -> true, lookup -> new Template(matching));
                REGISTERED.add(id.toString());
            });
        }
    }

    static final class Region { int[] source, at; int[][] cutouts; }
    static boolean accepts(Profile profile,ResourceLocation id) {
        return id.toString().equals(profile.menu)
            || profile.menus!=null&&Arrays.asList(profile.menus).contains(id.toString());
    }
    static final class Profile {
        String id, screen, menu, title;
        String[] mods, menus, screens;
        Region[] regions;
        int[] canvas, color;
        int[][] clean;
        boolean recipeBook, machineUtility, playerSlots, darkFrame;
    }
    static DesktopWindowBounds box(int[] r) { return new DesktopWindowBounds(r[0],r[1],r[2]-r[0],r[3]-r[1]); }
    static boolean covers(DesktopNativeLayout layout, DesktopWindowBounds bounds) { return !layout.placements(bounds).isEmpty(); }

    static DesktopNativeLayout compose(Profile p, DesktopNativeView view) {
        if(p.id.equals("bf-warp-plate")&&(view.screenType().endsWith(".WaystoneContainerScreen")||view.screenType().endsWith(".WarpPlateScreen")))return WaystoneLayout.modifiers(view);
        if("net.satisfy.vinery.client.gui.FermentationBarrelGui".equals(p.screen)) {
            var fermentation=fermentationLayout(view);
            if(fermentation!=null)return fermentation;
        }
        if(p.screen!=null&&p.screen.equals("com.talhanation.smallships.client.gui.screens.inventory.ShipContainerScreen"))return shipLayout(view);
        if(p.screen!=null&&p.screen.endsWith(".VariableSizeContainerScreen"))return NativeWindowPolish.slots(view);
        var b = DesktopNativeLayout.builder().canvas(p.canvas[0],p.canvas[1]);
        for (int i=0;i<p.regions.length;i++) {
            var r=p.regions[i];var region=new DesktopNativeRegion("body/"+i,box(r.source),r.at[0],r.at[1]);
            if(r.cutouts!=null)for(int[] hole:r.cutouts)region=region.cut(box(hole));
            b.region(region);
        }
        // The native guide is render-only, so widget discovery cannot retain it.
        // Its hover coordinates still go through the ordinary native region map.
        if(p.id.equals("minecraft-anvil")&&view.screenType().contains("easyanvils"))
            b.keep("formatting-guide",new DesktopWindowBounds(155,6,15,12),115,0);
        for (int[] hole:p.clean) b.hide(box(hole));
        // The native options strip can contain real menu slots as well as
        // buttons. Map it before finding unplaced slots so each stays here.
        if(p.machineUtility)b.exterior("machine-options",
            new DesktopWindowBounds(0,-34,view.imageBounds().width(),34),0,-36);
        var base=b.build();
        // Newly visible mount cargo/upgrade sockets are real state, never disposable whitespace.
        var missing=view.slots().stream().filter(s->!s.player()&&s.active()&&!covers(base,s.bounds())).toList();
        if (!missing.isEmpty()) {
            var bounds=DesktopNativeView.union(missing.stream().map(DesktopNativeView.Slot::bounds).toList()).orElseThrow();
            // A changed native geometry must remain usable, rather than painting half a cell.
            for(var slot:missing)b.hide(slot.bounds());
            b.keep("additional-owned-slots",bounds,base.width()+6,0);
        }
        var result=b.build();
        // Native controls outside a body chunk (search, capacity, machine configuration) retain
        // a single complete paint and hit region. Invisible widgets do not reserve empty columns.
        int extraY=0, extraX=result.width()+6;
        for(var w:view.widgets()) {
            if(!w.visible()||covers(result,w.bounds()))continue;
            var r=w.bounds();
            var image=view.imageBounds();
            if(!DesktopNativeRegion.intersects(r,new DesktopWindowBounds(-40,-40,image.width()+80,image.height()+80)))continue;
            // Never reintroduce an unrelated player-inventory sorting widget.
            int playerTop=view.slots().stream().filter(DesktopNativeView.Slot::player).mapToInt(s->s.bounds().y()).min().orElse(Integer.MAX_VALUE);
            if(r.y()>=playerTop&& !p.id.contains("wands"))continue;
            boolean partial=result.regions().stream().anyMatch(a->DesktopNativeRegion.intersects(a.source(),r));
            if(partial)b.hide(r);
            if(p.screen!=null&&p.screen.endsWith(".GuiUmvuthiTrade") && r.width()>100) {
                // After the first payment the native UI replaces the input row
                // with a wider Replenish button. Keep it in that row rather
                // than adding an empty extra column beside the portrait.
                b.keep("native-replenish",r,64,47);result=b.build();continue;
            }
            if(p.machineUtility&&r.y()<0) {
                b.exterior("utility/"+w.id(),r,6+extraY,-r.height());extraY+=r.width()+2;
            } else {
                b.keep("widget/"+w.id(),r,extraX,extraY);extraY+=r.height()+3;
            }
            result=b.build();
        }
        // DoAPI's live recipe drawer is painted by the source screen rather than a child widget.
        if(p.recipeBook&&view.automaticBounds().x()<0) {
            var a=view.automaticBounds();int width=-a.x();
            b.exterior("recipe-drawer",new DesktopWindowBounds(a.x(),Math.min(0,a.y()),width,
                Math.max(view.imageBounds().height(),a.height())), -width-3,20);
        }
        result=b.build();
        for(var slot:view.slots())if(!slot.player()&&slot.active()&&result.placements(slot.bounds()).size()!=1)
            return NativeWindowPolish.machine(view);
        return result;
    }

    /** Vinery's later 1.4.x release keeps four bottle outputs underneath its pipes.
     * The same class in the older release paints a two-by-two aging barrel. */
    static DesktopNativeLayout fermentationLayout(DesktopNativeView view) {
        var cells=view.slots().stream().filter(s->!s.player()&&s.active()).map(DesktopNativeView.Slot::bounds).toList();
        if(cells.size()!=6)return null;
        int bottom=cells.stream().mapToInt(DesktopWindowBounds::y).max().orElseThrow();
        if(cells.stream().filter(b->b.y()==bottom).count()!=4)return null;
        var bounds=DesktopNativeView.union(cells).orElseThrow();
        var artwork=new DesktopWindowBounds(bounds.x()-2,bounds.y()-2,bounds.width()+4,bounds.height()+4);
        var layout=DesktopNativeLayout.builder().keep("fermentation-machine",artwork,0,0);
        int playerTop=view.slots().stream().filter(DesktopNativeView.Slot::player).mapToInt(s->s.bounds().y()).min().orElse(Integer.MAX_VALUE);
        if(playerTop!=Integer.MAX_VALUE) {
            int bottlesLeft=cells.stream().filter(b->b.y()==bottom).mapToInt(DesktopWindowBounds::x).min().orElseThrow();
            // The lower bottle row shares native Y coordinates with the
            // Inventory label at its left. Keep bottles, omit that label.
            layout.hide(new DesktopWindowBounds(0,playerTop-12,bottlesLeft,12));
        }
        return layout.build();
    }

    static DesktopNativeLayout shipLayout(DesktopNativeView view) {
        var cargo=DesktopNativeView.union(view.slots().stream().filter(s->!s.player()&&s.active()).map(DesktopNativeView.Slot::bounds).toList());
        if(cargo.isEmpty())return NativeWindowPolish.machine(view);
        var grid=cargo.get();
        var b=DesktopNativeLayout.builder().keep("cargo",grid,0,0)
            .keep("statistics",new DesktopWindowBounds(177,17,79,108),grid.width()+6,0);
        int pagerY=grid.y()+grid.height();
        b.keep("pager",new DesktopWindowBounds(114,pagerY,56,12),Math.max(0,grid.width()-56),grid.height()+4);
        return b.build();
    }

    private static final class Template implements DesktopNativeTemplate<AbstractContainerMenu,Void> {
        private final List<Profile> candidates;
        Template(List<Profile> candidates) { this.candidates=candidates; }
        private Profile profile(DesktopNativeView view) {
            return candidates.stream().filter(p->(p.screen.equals(view.screenType())||p.screens!=null&&Arrays.asList(p.screens).contains(view.screenType()))).findFirst().orElse(null);
        }
        @Override public DesktopWindowSurface surface(DesktopWindowContext<AbstractContainerMenu,Void> c) {
            return new DesktopWindowSurface(DesktopSurfaceMode.SALT,new DesktopInsets(6,20,6,6),true,List.of(),DesktopViewportPolicy.CLAMP);
        }
        @Override public DesktopWindowDecoration<AbstractContainerMenu,Void> decoration(DesktopWindowContext<AbstractContainerMenu,Void> c) {
            var p=profile(((DesktopNativeContext<?,?>)c).nativeView());
            return p!=null&&p.darkFrame?(render,controls)->ReviewedDarkChrome.paint(render,controls,title(c),p.color):null;
        }
        @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu,Void> c) {
            var p=profile(c.nativeView());
            var layout=p==null?NativeWindowPolish.machine(c.nativeView()):compose(p,c.nativeView());
            var centered=NativeBatchLayouts.center(layout,c.fontWidth(title(c))+30);
            if(p!=null&&p.machineUtility)return new DesktopNativeLayout(centered.regions().stream()
                .map(r->r.id().equals("machine-options")?r.at(centered.width()+12-r.source().width(),r.y()):r).toList(),
                centered.padding(),centered.minimumWidth(),centered.minimumHeight(),centered.scrollable());
            return centered;
        }
        @Override public void renderNativeUnderlay(DesktopRenderContext<AbstractContainerMenu,Void> c) {
            var p=profile(((DesktopNativeContext<?,?>)c).nativeView());
            if(p!=null)c.fill(c.contentX(),c.contentY(),c.contentX()+c.contentWidth(),c.contentY()+c.contentHeight(),
                0xFF000000|(p.color[0]<<16)|(p.color[1]<<8)|p.color[2]);
        }
        @Override public void render(DesktopRenderContext<AbstractContainerMenu,Void> c) {
            var context=(DesktopNativeContext<AbstractContainerMenu,Void>)c;
            var p=profile(context.nativeView());
            if(p==null)return;
            if(p.id.equals("item-botania-flower-bag"))ReviewedPouchFlowers.render(c,nativeLayout(context));
            if(p.id.equals("exposure-film-rename")) {
                // The original display slot sits on an external tab. Keep the
                // real slot/input mapping, but present its item without that tab.
                var layout=nativeLayout(context);
                for(var slot:context.nativeView().slots())if(!slot.player())for(var place:layout.placements(slot.bounds())) {
                    var b=place.bounds();int x=c.contentX()+b.x(),y=c.contentY()+b.y();
                    c.fill(x,y,x+b.width(),y+b.height(),0xFFC6C6C6);
                    c.texturelessSlot(slot.menuSlotId(),x+1,y+1);
                }
            }
        }
        @Override public String layoutRevision(DesktopWindowContext<AbstractContainerMenu,Void> c) { return "project-everything-56-3"; }
        @Override public net.minecraft.network.chat.Component title(DesktopWindowContext<AbstractContainerMenu,Void> c) {
            var p=profile(((DesktopNativeContext<?,?>)c).nativeView());
            return p!=null&&c.originalTitle().getString().isBlank()?net.minecraft.network.chat.Component.literal(p.title):c.originalTitle();
        }
        @Override public boolean retainPlayerSlot(DesktopNativeContext<AbstractContainerMenu,Void> c,int id) {
            var p=profile(c.nativeView());return p!=null&&p.playerSlots;
        }
        @Override public void closed(DesktopWindowContext<AbstractContainerMenu,Void> c){MowzieTradeActions.forget(c.model());GallerySelectionActions.forget(c.model());}
        @Override public boolean mouseClicked(DesktopInputContext<AbstractContainerMenu,Void> c,
                com.salts_inventory_update.api.client.input.MouseButtonEvent e,boolean twice) {
            GallerySelectionActions.remember(c);
            var p=profile(((DesktopNativeContext<?,?>)c).nativeView());
            if(p!=null&&(p.screen.endsWith(".GuiSculptorTrade")||p.screen.endsWith(".GuiUmvuthiTrade")))return MowzieTradeActions.clicked(c,e);
            return p!=null&&p.screen.equals("com.talhanation.smallships.client.gui.screens.inventory.ShipContainerScreen")&&SmallShipsActions.clicked(c,e);
        }
    }
}
