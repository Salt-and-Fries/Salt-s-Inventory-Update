package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.salts_inventory_update.compat.mekanism.mixin.GuiInteractionAccess;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.ISecurityContainer;
import mekanism.common.inventory.container.slot.VirtualInventoryContainerSlot;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.interfaces.ISideConfiguration;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;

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
                && MachinePackets.canAccess(player, (ISecurityContainer) menu);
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
                MachinePackets.bindModuleTweaker(type);
                continue;
            }
            MachinePackets.bindWindowSelection(type);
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
            MachinePackets.bindControls(type);
            MachinePackets.bindNavigation(type, path);
            if (namespace.equals("mekanismgenerators")) GeneratorControls.bind(type, path);
        }
    }

    static void handleTile(DesktopServerPayloadContext<AbstractContainerMenu> context,
                           GuiInteractionAccess packet) {
        var player = context.player();
        var tile = owner(context.menu());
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
    }
}
