package com.salts_inventory_update.compat.mekanism;

import com.jerry.mekmm.common.network.to_server.PacketGuiSetDoubleValue;
import com.jerry.mekmm.common.network.to_server.PacketGuiSetIntValue;
import com.jerry.mekmm.common.network.to_server.PacketGuiSetLongValue;
import com.jerry.mekmm.common.network.to_server.PacketViewConnection;
import com.jerry.mekmm.common.network.to_server.button.MoreMachinePacketTileButtonPress;
import com.jerry.mekmm.common.tile.machine.TileEntityWirelessTransmissionStation;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import mekanism.common.network.IMekanismPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

import static com.jerry.mekmm.common.network.to_server.button.MoreMachinePacketTileButtonPress.MoreMachineClickedTileButton.WIRELESS_TRANSMISSION_STATION_CONFIG;

/** Loaded only when a wireless transmission station menu is actually registered. */
final class MoreMachineControls {
    private MoreMachineControls() {}

    static void bindStation(MenuType<AbstractContainerMenu> type) {
        var channel = MoreMachinePacketTileButtonPress.TYPE.id();
        DesktopServerApi.registerNativePayload(type, channel, context -> {
            var station = station(context);
            if (station == null) return;
            var player = context.player();
            var packet = DesktopPayloadCodecs.decode(player.registryAccess(),
                    MoreMachinePacketTileButtonPress.STREAM_CODEC, context.data());
            if (packet.buttonClicked() != WIRELESS_TRANSMISSION_STATION_CONFIG
                    || !station.getBlockPos().equals(packet.pos())) {
                context.reject("Invalid wireless station settings page");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> packet.handle(new ServerPayloadContext(player.connection, channel)));
        });
    }

    static void bindSettings(MenuType<AbstractContainerMenu> type) {
        edit(type, PacketGuiSetIntValue.TYPE, PacketGuiSetIntValue.STREAM_CODEC);
        edit(type, PacketGuiSetLongValue.TYPE, PacketGuiSetLongValue.STREAM_CODEC);
        edit(type, PacketGuiSetDoubleValue.TYPE, PacketGuiSetDoubleValue.STREAM_CODEC);
        edit(type, PacketViewConnection.TYPE, PacketViewConnection.STREAM_CODEC);
    }

    private static TileEntityWirelessTransmissionStation station(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !MekanismMachines.accessible(player, context.menu())
                || !(MekanismMachines.owner(context.menu()) instanceof TileEntityWirelessTransmissionStation station)
                || player.level().getBlockEntity(station.getBlockPos()) != station) return null;
        return station;
    }

    private static <P extends IMekanismPacket> void edit(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<? super RegistryFriendlyByteBuf, P> codec) {
        DesktopServerApi.registerNativePayload(type, channel.id(), (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var station = station(context);
            if (station == null) return;
            var player = context.player();
            IMekanismPacket packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            var pos = station.getBlockPos();
            boolean allowed = switch (packet) {
                case PacketGuiSetIntValue p -> pos.equals(p.pos()) && p.value() >= 0;
                case PacketGuiSetLongValue p -> pos.equals(p.pos()) && p.value() >= 0;
                case PacketGuiSetDoubleValue p -> pos.equals(p.pos()) && Double.isFinite(p.value()) && p.value() >= 0;
                // Despite the name, this packet deletes an existing connection.
                case PacketViewConnection p -> pos.equals(p.pos())
                        && station.getConnectManager().getAllConnections().contains(p.config());
                default -> false;
            };
            if (!allowed) {
                context.reject("Invalid wireless station edit");
                return;
            }
            // Keep More Machine's configured transfer limits and connection cleanup.
            packet.handle(new ServerPayloadContext(player.connection, channel.id()));
            station.setChanged();
            context.broadcastChanges();
        });
    }
}
