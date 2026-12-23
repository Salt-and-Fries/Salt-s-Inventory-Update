package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.mekanism.mixin.GuiInteractionAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import mekanism.common.content.miner.ThreadMinerSearch;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.ISecurityContainer;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import mekanism.common.network.to_client.container.PacketUpdateContainer;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketWindowSelect;
import mekanism.common.network.to_server.PacketUpdateModuleSettings;
import mekanism.common.network.to_server.button.PacketTileButtonPress;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.tile.qio.TileEntityQIOComponent;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.ISideConfiguration;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

/** Bind each actual menu type once. Tiered machines share the upstream factory. */
public final class MekanismMachines {
    private static final RegistrationSet<MenuType<?>> BOUND = RegistrationSet.identity();
    private static final List<String> TILES = List.of(
            "crusher", "enrichment_chamber", "energized_smelter", "precision_sawmill", "combiner",
            "metallurgic_infuser", "purification_chamber", "osmium_compressor", "chemical_injection_chamber",
            "chemical_crystallizer", "chemical_dissolution_chamber", "chemical_infuser", "chemical_oxidizer",
            "chemical_washer", "electrolytic_separator", "isotopic_centrifuge", "pressurized_reaction_chamber",
            "rotary_condensentrator", "solar_neutron_activator", "antiprotonic_nucleosynthesizer",
            "pigment_extractor", "pigment_mixer", "painting_machine", "nutritional_liquifier",
            "energy_cube", "fluid_tank", "chemical_tank",
            "factory",
            "fuelwood_heater", "resistive_heater", "laser_amplifier", "laser_tractor_beam",
            "electric_pump", "fluidic_plenisher", "formulaic_assemblicator", "oredictionificator",
            "personal_storage_block", "security_desk", "modification_station", "logistical_sorter",
            "dimensional_stabilizer", "digital_miner", "seismic_vibrator", "quantum_entangloporter",
            "teleporter", "qio_drive_array", "qio_importer", "qio_exporter", "qio_redstone_adapter", "qio_dashboard",
            "digital_miner_config", "qio_frequency_select_tile", "dynamic_tank", "thermal_evaporation_controller",
            "sps_casing", "induction_matrix", "matrix_stats", "thermoelectric_boiler", "boiler_stats");

    private static final List<String> GENERATORS = List.of(
            "advanced_solar_generator", "bio_generator", "gas_burning_generator", "heat_generator",
            "solar_generator", "wind_generator", "industrial_turbine", "turbine_stats",
            "fission_reactor", "fission_reactor_logic_adapter", "fission_reactor_stats",
            "fusion_reactor_controller", "fusion_reactor_fuel", "fusion_reactor_heat",
            "fusion_reactor_logic_adapter", "fusion_reactor_stats");
    private static final List<String> MORE_MACHINES = List.of(
            "advanced_factory", "factory", "chemical_tank", "ambient_gas_collector", "chemical_replicator",
            "cnc_lathe", "cnc_rolling_mill", "cnc_stamper", "fluid_replicator", "planting_station", "presser",
            "recycler", "replicator", "solar_heat_generator", "large_antiprotonic_nucleosynthesizer",
            "large_chemical_infuser", "large_electrolytic_separator", "large_gas_burning_generator",
            "large_heat_generator", "large_pigment_mixer", "large_rotary_condensentrator",
            "large_solar_neutron_activator", "large_wind_generator", "wireless_charging_station",
            "wireless_transmission_station", "wireless_transmission_station_config");

    private MekanismMachines() {}

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server ->
                CompatibilityRegistrations.register("mekanism", MekanismMachines::bind));
    }

    static TileEntityMekanism owner(AbstractContainerMenu menu) {
        if (menu instanceof MekanismTileContainer<?> tile) return tile.getTileEntity();
        if (menu instanceof QIODashboardContainer dashboard) return dashboard.getTileEntity();
        return null;
    }

    public static boolean isRegisteredMachine(AbstractContainerMenu menu) {
        return menu instanceof ISecurityContainer && BOUND.contains(menu.getType());
    }

    static boolean accessible(ServerPlayer player, AbstractContainerMenu menu) {
        var tile = owner(menu);
        if (tile == null) return HeldDevices.accessible(player, menu);
        return !tile.isRemoved() && tile.getLevel() == player.level() && menu.stillValid(player)
                && tile.getBlockPos().closerToCenterThan(player.position(), 8)
                && ((MekanismContainer) menu).canPlayerAccess(player);
    }

    static boolean requiresOpeningData(MenuType<?> type) {
        return type != mekanism.common.registries.MekanismContainerTypes.MODULE_TWEAKER.get();
    }

    static Set<MenuType<?>> bind() {
        Set<MenuType<?>> types = new LinkedHashSet<>();
        bind("mekanism", TILES, types);
        bind("mekanism", HeldDevices.MENUS, types);
        bind("mekanism", RobitMenus.MENUS, types);
        bind("mekanism", List.of("module_tweaker"), types);
        bind("mekanismgenerators", GENERATORS, types);
        bind("mekmm", MORE_MACHINES, types);
        return types;
    }

    private static void bind(String namespace, List<String> paths, Set<MenuType<?>> types) {
        for (String path : paths) {
            var type = NativeMenuSupport.type(namespace + ":" + path);
            if (type == null || !types.add(type) || !BOUND.add(type)) continue;
            // PacketOpenGui opens the tweaker with the ordinary two-argument
            // menu factory. It has no tile, hand or entity opening bytes.
            NativeMenuSupport.bindNative(type, requiresOpeningData(type), new DesktopMenuBindings.SlotAccess() {
                @Override public int size(AbstractContainerMenu menu) { return menu.slots.size(); }
                @Override public boolean isVirtualSlot(AbstractContainerMenu menu, Slot slot) {
                    return slot instanceof VirtualInventoryContainerSlot;
                }
            }, null);
            if (namespace.equals("mekanism") && RobitMenus.MENUS.contains(path)) {
                RobitMenus.bind(type, path);
                continue;
            }
            if (path.equals("module_tweaker")) {
                bindModuleTweaker(type);
                continue;
            }
            bindWindowSelection(type);
            if (namespace.equals("mekanism") && HeldDevices.MENUS.contains(path)) {
                HeldDevices.bind(type, path);
                continue;
            }
            if (path.equals("qio_dashboard")) QioDashboard.bind(type);
            else DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
                @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                    return accessible(player, menu);
                }
                @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }
            });
            bindControls(type);
            bindNavigation(type, path);
            if (namespace.equals("mekanismgenerators")) GeneratorControls.bind(type, path);
        }
    }

    private static void bindModuleTweaker(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerWindow(type, new DesktopServerWindowHandler<AbstractContainerMenu, Void>() {
            @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
                return menu instanceof ModuleTweakerContainer && ModuleTweakerContainer.hasTweakableItem(player);
            }
        });
        DesktopServerApi.registerNativePayload(type, PacketUpdateModuleSettings.TYPE.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !(context.menu() instanceof ModuleTweakerContainer menu)) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketUpdateModuleSettings.STREAM_CODEC,
                    context.data());
            // This packet carries the inventory index, not a menu slot ID. Only the equipped,
            // offhand and hotbar selectors shown by this window can change settings.
            boolean selectable = menu.slots.stream().anyMatch(slot -> slot.getContainerSlot() == packet.slotId()
                    && slot.container == player.getInventory() && ModuleTweakerContainer.isTweakableItem(slot.getItem()));
            if (!selectable || DesktopItemSources.isInventorySlotLocked(player, packet.slotId())) {
                context.reject("The module item is no longer available");
                return;
            }
            packet.handle(new ServerPayloadContext(player.connection, packet.type().id()));
            context.broadcastChanges();
        });
    }

    private static void bindNavigation(MenuType<AbstractContainerMenu> type, String path) {
        // Each menu exposes at most one base Mekanism button. Keep the tile's own
        // provider and extra opening bytes, and replace only its source session.
        PacketTileButtonPress.ClickedTileButton next = switch (path) {
            case "digital_miner" -> PacketTileButtonPress.ClickedTileButton.DIGITAL_MINER_CONFIG;
            case "qio_drive_array", "qio_dashboard", "qio_importer", "qio_exporter", "qio_redstone_adapter" ->
                    PacketTileButtonPress.ClickedTileButton.QIO_FREQUENCY_SELECT;
            case "digital_miner_config", "qio_frequency_select_tile", "fusion_reactor_heat",
                    "fusion_reactor_fuel", "fusion_reactor_stats" -> PacketTileButtonPress.ClickedTileButton.BACK_BUTTON;
            case "thermoelectric_boiler", "induction_matrix" -> PacketTileButtonPress.ClickedTileButton.TAB_STATS;
            case "boiler_stats", "matrix_stats" -> PacketTileButtonPress.ClickedTileButton.TAB_MAIN;
            default -> null;
        };
        if (next == null) return;
        DesktopServerApi.registerNativePayload(type, PacketTileButtonPress.TYPE.id(), context -> {
            var player = context.player();
            if (!context.visible() || !accessible(player, context.menu())) return;
            var tile = owner(context.menu());
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketTileButtonPress.STREAM_CODEC, context.data());
            if (packet.buttonClicked() != next || !tile.getBlockPos().equals(packet.pos())) {
                context.reject("Navigation outside the active machine");
                return;
            }
            if (next == PacketTileButtonPress.ClickedTileButton.DIGITAL_MINER_CONFIG
                    && (!(tile instanceof TileEntityDigitalMiner miner) || miner.searcher.state != ThreadMinerSearch.State.IDLE))
                return;
            if (next == PacketTileButtonPress.ClickedTileButton.QIO_FREQUENCY_SELECT && !(tile instanceof TileEntityQIOComponent))
                return;
            var provider = next.getProvider(tile);
            if (provider == null) return;
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> player.openMenu(provider, buf -> {
                buf.writeBlockPos(packet.pos());
                if (next == PacketTileButtonPress.ClickedTileButton.BACK_BUTTON && tile.hasGui())
                    tile.encodeExtraContainerData(buf);
            }));
        });
    }

    private static void bindWindowSelection(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, PacketWindowSelect.TYPE.id(), (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || !accessible(player, context.menu())) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketWindowSelect.STREAM_CODEC, context.data());
            ((MekanismContainer) context.menu()).setSelectedWindow(player.getUUID(), packet.selectedWindow());
        });
    }

    private static void bindControls(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, PacketGuiInteract.TYPE.id(), (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !accessible(player, context.menu())) return;
            var tile = owner(context.menu());
            var packet = (GuiInteractionAccess) DesktopPayloadCodecs.decode(player.registryAccess(),
                    PacketGuiInteract.STREAM_CODEC, context.data());
            if (!tile.getBlockPos().equals(packet.siu$position())) {
                context.reject("Mekanism action outside the owning tile");
                return;
            }
            // Mekanism consults player.containerMenu for auxiliary window trackers.
            // Do not let arbitrary tracker keys grow the per-menu tracking table.
            var action = packet.siu$action();
            if (action != null) {
                int key = packet.siu$value();
                boolean allowed = switch (action) {
                    case CONTAINER_TRACK_EJECTOR -> key == MekanismContainer.TRANSPORTER_CONFIG_WINDOW && tile instanceof ISideConfiguration;
                    case CONTAINER_TRACK_SIDE_CONFIG -> key == MekanismContainer.SIDE_CONFIG_WINDOW && tile instanceof ISideConfiguration;
                    case CONTAINER_TRACK_UPGRADES -> key == MekanismContainer.UPGRADE_WINDOW && tile.supportsUpgrades();
                    case CONTAINER_STOP_TRACKING -> key == MekanismContainer.TRANSPORTER_CONFIG_WINDOW
                            || key == MekanismContainer.SIDE_CONFIG_WINDOW || key == MekanismContainer.UPGRADE_WINDOW;
                    default -> true;
                };
                if (!allowed) {
                    context.reject("Invalid machine tracker");
                    return;
                }
                DesktopSessions.withSessionTransition(player, context.sessionId(), () -> action.consume(tile, player, key));
            } else if (packet.siu$itemAction() != null) {
                packet.siu$itemAction().consume(tile, player, packet.siu$stack());
            } else {
                context.reject("Expected a tile action");
                return;
            }
            context.broadcastChanges();
        });
    }

    public static boolean forward(ServerPlayer player, AbstractContainerMenu menu, PacketUpdateContainer update) {
        if (DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !BOUND.contains(menu.getType()) || update.windowId() != menu.containerId) return false;
        var bytes = DesktopPayloadCodecs.encode(player.registryAccess(), PacketUpdateContainer.STREAM_CODEC, update);
        return DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player), update.type().id(), bytes);
    }
}
