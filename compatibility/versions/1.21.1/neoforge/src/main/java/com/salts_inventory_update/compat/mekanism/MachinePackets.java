package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopItemSources;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.mekanism.mixin.GuiInteractionAccess;
import mekanism.common.content.miner.ThreadMinerSearch;
import mekanism.common.inventory.container.MekanismContainer;
import mekanism.common.inventory.container.ISecurityContainer;
import mekanism.common.inventory.container.ModuleTweakerContainer;
import mekanism.common.network.to_client.container.PacketUpdateContainer;
import mekanism.common.network.to_server.PacketGuiInteract;
import mekanism.common.network.to_server.PacketWindowSelect;
import mekanism.common.network.to_server.PacketUpdateModuleSettings;
import mekanism.common.network.to_server.button.PacketTileButtonPress;
import mekanism.common.tile.machine.TileEntityDigitalMiner;
import mekanism.common.tile.qio.TileEntityQIOComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

import static com.salts_inventory_update.compat.mekanism.MekanismMachines.accessible;
import static com.salts_inventory_update.compat.mekanism.MekanismMachines.owner;

public final class MachinePackets {
    private MachinePackets() {}

    static boolean canAccess(ServerPlayer player, ISecurityContainer menu) {
        return menu.canPlayerAccess(player);
    }

    static void bindModuleTweaker(MenuType<AbstractContainerMenu> type) {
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

    static void bindNavigation(MenuType<AbstractContainerMenu> type, String path) {
        if (path.equals("wireless_transmission_station")) MoreMachineControls.bindStation(type);
        if (path.equals("wireless_transmission_station_config")) MoreMachineControls.bindSettings(type);
        // Each menu exposes at most one base Mekanism button. Keep the tile's own
        // provider and extra opening bytes, and replace only its source session.
        PacketTileButtonPress.ClickedTileButton next = switch (path) {
            case "digital_miner" -> PacketTileButtonPress.ClickedTileButton.DIGITAL_MINER_CONFIG;
            case "qio_drive_array", "qio_dashboard", "qio_importer", "qio_exporter", "qio_redstone_adapter" ->
                    PacketTileButtonPress.ClickedTileButton.QIO_FREQUENCY_SELECT;
            case "digital_miner_config", "wireless_transmission_station_config", "qio_frequency_select_tile", "fusion_reactor_heat",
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

    static void bindWindowSelection(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, PacketWindowSelect.TYPE.id(), (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || !accessible(player, context.menu())) return;
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(), PacketWindowSelect.STREAM_CODEC, context.data());
            ((MekanismContainer) context.menu()).setSelectedWindow(player.getUUID(), packet.selectedWindow());
        });
    }

    static void bindControls(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, PacketGuiInteract.TYPE.id(), (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !accessible(player, context.menu())) return;
            var packet = (GuiInteractionAccess) DesktopPayloadCodecs.decode(player.registryAccess(),
                    PacketGuiInteract.STREAM_CODEC, context.data());
            MekanismMachines.handleTile(context, packet);
        });
    }

    public static boolean forward(ServerPlayer player, AbstractContainerMenu menu, PacketUpdateContainer update) {
        if (DesktopSessions.activeNetworkMenu(player).orElse(null) != menu
                || !MekanismMachines.isRegisteredMachine(menu) || update.windowId() != menu.containerId) return false;
        var bytes = DesktopPayloadCodecs.encode(player.registryAccess(), PacketUpdateContainer.STREAM_CODEC, update);
        return DesktopSessions.sendSessionPayload(player, DesktopSessions.activeNetworkSessionId(player), update.type().id(), bytes);
    }
}
