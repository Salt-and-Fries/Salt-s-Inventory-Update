package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.common.support.packet.PacketHandler;
import com.refinedmods.refinedstorage.common.support.packet.s2c.*;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Resource updates can run inside another network's action, or outside any menu tick.
 * Associate each callback with its originating watcher, without retaining menus or players. */
public final class RefinedUpdates {
    public interface InterdimensionalTransmitter {
        void setActive(boolean active);
    }

    private record Update<P extends CustomPacketPayload>(
            CustomPacketPayload.Type<P> type, Class<P> message, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            PacketHandler<P> receiver) {
        void send(ServerPlayer player, int sessionId, CustomPacketPayload packet) {
            var data = DesktopPayloadCodecs.encode(player.registryAccess(), codec, message.cast(packet));
            DesktopSessions.sendSessionPayload(player, sessionId, type.id(), data);
        }

        void apply(Player player, byte[] data) {
            receiver.handle(DesktopPayloadCodecs.decode(player.registryAccess(), codec, data), () -> player);
        }
    }

    static final String FILTER_REPLY = "cabletiers:should_open_advanced_filter";
    private static final ThreadLocal<AbstractContainerMenu> WATCHER = new ThreadLocal<>();
    private static final Map<String, Update<?>> UPDATES = new HashMap<>();
    static {
        register(GridUpdatePacket.PACKET_TYPE, GridUpdatePacket.class,
                GridUpdatePacket.STREAM_CODEC, GridUpdatePacket::handle);
        register(GridActivePacket.PACKET_TYPE, GridActivePacket.class,
                GridActivePacket.STREAM_CODEC, GridActivePacket::handle);
        register(GridClearPacket.PACKET_TYPE, GridClearPacket.class,
                GridClearPacket.STREAM_CODEC, (packet, ctx) -> GridClearPacket.handle(ctx));
        register(ResourceSlotUpdatePacket.PACKET_TYPE, ResourceSlotUpdatePacket.class,
                ResourceSlotUpdatePacket.STREAM_CODEC, ResourceSlotUpdatePacket::handle);
        register(PatternGridAllowedAlternativesUpdatePacket.PACKET_TYPE, PatternGridAllowedAlternativesUpdatePacket.class,
                PatternGridAllowedAlternativesUpdatePacket.STREAM_CODEC, PatternGridAllowedAlternativesUpdatePacket::handle);
        register(EnergyInfoPacket.PACKET_TYPE, EnergyInfoPacket.class,
                EnergyInfoPacket.STREAM_CODEC, EnergyInfoPacket::handle);
        register(ExportingIndicatorUpdatePacket.PACKET_TYPE, ExportingIndicatorUpdatePacket.class,
                ExportingIndicatorUpdatePacket.STREAM_CODEC, ExportingIndicatorUpdatePacket::handle);
        register(NetworkTransmitterStatusPacket.PACKET_TYPE, NetworkTransmitterStatusPacket.class,
                NetworkTransmitterStatusPacket.STREAM_CODEC, NetworkTransmitterStatusPacket::handle);
        register(WirelessTransmitterDataPacket.PACKET_TYPE, WirelessTransmitterDataPacket.class,
                WirelessTransmitterDataPacket.STREAM_CODEC, (packet, context) -> {
                    // The add-on sends the base packet but has a separate menu.
                    // RS's receiver accepts only its own finite-range transmitter.
                    if (context.getPlayer().containerMenu instanceof InterdimensionalTransmitter transmitter)
                        transmitter.setActive(packet.active());
                    else WirelessTransmitterDataPacket.handle(packet, context);
                });
        register(AutocrafterLockedUpdatePacket.PACKET_TYPE, AutocrafterLockedUpdatePacket.class,
                AutocrafterLockedUpdatePacket.STREAM_CODEC, AutocrafterLockedUpdatePacket::handle);
        register(AutocrafterManagerActivePacket.PACKET_TYPE, AutocrafterManagerActivePacket.class,
                AutocrafterManagerActivePacket.STREAM_CODEC, AutocrafterManagerActivePacket::handle);
        register(AutocrafterNameUpdatePacket.PACKET_TYPE, AutocrafterNameUpdatePacket.class,
                AutocrafterNameUpdatePacket.STREAM_CODEC, AutocrafterNameUpdatePacket::handle);
        register(AutocraftingMonitorActivePacket.PACKET_TYPE, AutocraftingMonitorActivePacket.class,
                AutocraftingMonitorActivePacket.STREAM_CODEC, AutocraftingMonitorActivePacket::handle);
        register(AutocraftingMonitorTaskAddedPacket.PACKET_TYPE, AutocraftingMonitorTaskAddedPacket.class,
                AutocraftingMonitorTaskAddedPacket.STREAM_CODEC, AutocraftingMonitorTaskAddedPacket::handle);
        register(AutocraftingMonitorTaskRemovedPacket.PACKET_TYPE, AutocraftingMonitorTaskRemovedPacket.class,
                AutocraftingMonitorTaskRemovedPacket.STREAM_CODEC, AutocraftingMonitorTaskRemovedPacket::handle);
        register(AutocraftingMonitorTaskStatusChangedPacket.PACKET_TYPE, AutocraftingMonitorTaskStatusChangedPacket.class,
                AutocraftingMonitorTaskStatusChangedPacket.STREAM_CODEC, AutocraftingMonitorTaskStatusChangedPacket::handle);
        RefinedVersion.registerUpdates();
        com.salts_inventory_update.compat.CompatibilityBootstrap.initialize("refinedtypes",
                "com.salts_inventory_update.compat.refined.RefinedTypes", "updates");
        com.salts_inventory_update.compat.CompatibilityBootstrap.initialize("extrastorage",
                "com.salts_inventory_update.compat.refined.RefinedExtraStorage", "updates");
        if (DesktopEnvironment.isModLoaded("cabletiers")) RefinedCables.updates();
        if (DesktopEnvironment.isModLoaded("stepcrafter")) RefinedSteps.updates();
        if (DesktopEnvironment.isModLoaded("universalgrid")) RefinedUniversal.updates();
        if (DesktopEnvironment.isModLoaded("refinedflowanalytics")) RefinedFlow.updates();
        if (DesktopEnvironment.isModLoaded("rsinsertexportupgrade")) RefinedWireless.updates();
    }

    private RefinedUpdates() {}

    static <P extends CustomPacketPayload> void register(CustomPacketPayload.Type<P> type, Class<P> message,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec, PacketHandler<P> receiver) {
        UPDATES.put(type.id().toString(), new Update<>(type, message, codec, receiver));
    }

    public static void watch(AbstractContainerMenu menu, Runnable action) {
        var previous = WATCHER.get();
        WATCHER.set(menu);
        try {
            action.run();
        } finally {
            if (previous == null) WATCHER.remove();
            else WATCHER.set(previous);
        }
    }

    public static boolean send(ServerPlayer player, CustomPacketPayload packet) {
        var owner = WATCHER.get();
        if (owner == null) owner = DesktopSessions.activeNetworkMenu(player).orElse(null);
        if (owner == null) return false;
        var update = UPDATES.get(packet.type().id().toString());
        if (update == null || !DesktopSessions.hasOpenSessionMatching(player, owner::equals)) return false;
        update.send(player, owner.containerId, packet);
        return true;
    }

    static void apply(Player player, AbstractContainerMenu owner, String channel, byte[] data) {
        var update = UPDATES.get(channel);
        if (update == null) return;
        // The reply consults the client's Shift state, then sends a change
        // or opens a local editor. Keep the desktop's real previous menu
        // available to the host for restoration when that editor closes.
        if (FILTER_REPLY.equals(channel)) {
            update.apply(player, data);
            return;
        }
        var previous = player.containerMenu;
        player.containerMenu = owner;
        try {
            update.apply(player, data);
        } finally {
            player.containerMenu = previous;
        }
    }
}
