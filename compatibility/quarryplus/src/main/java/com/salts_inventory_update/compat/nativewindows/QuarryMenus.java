package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopNativeBlockSource;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.CompatibilityRegistrations;
import com.salts_inventory_update.compat.RegistrationSet;
import com.yogpc.qp.machine.advpump.AdvPumpOpenModuleMessage;
import com.yogpc.qp.machine.advpump.AdvPumpSettingsMessage;
import com.yogpc.qp.machine.advquarry.AdvActionActionMessage;
import com.yogpc.qp.machine.advquarry.AdvActionSyncMessage;
import com.yogpc.qp.machine.marker.ChunkMarkerMessage;
import com.yogpc.qp.machine.marker.FlexibleMarkerMessage;
import com.yogpc.qp.machine.mover.MoverMessage;
import com.yogpc.qp.machine.placer.RemotePlacerMessage;
import com.yogpc.qp.packet.OnReceiveWithLevel;
import com.yogpc.qp.packet.YSetterMessage;
import io.netty.buffer.Unpooled;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The two loaders use the same controls except for the base quarry itself. */
public final class QuarryMenus {
    static final String MOD = "quarryplus";
    static final List<String> NAMES = List.of(QuarryPlatform.BASE, "mover", "placer_plus", "remote_placer",
            "solid_fuel_quarry", "adv_pump", "adv_quarry", "chunk_marker", "flexible_marker",
            "debug_storage", "y_setter", "filter_module");
    private static final RegistrationSet<MenuType<?>> INSTALLED = RegistrationSet.identity();

    private QuarryMenus() {}

    public interface Owner extends DesktopNativeBlockSource {
        void siu$quarryPosition(BlockPos pos);
    }

    public static void initializeCommon() {
        DesktopEnvironment.onServerStarting(server -> CompatibilityRegistrations.register(MOD, QuarryMenus::install));
    }

    static synchronized void install() {
        for (String name : NAMES) {
            var type = NativeMenuSupport.type(MOD + ":gui_" + name);
            if (type == null || !INSTALLED.add(type)) continue;
            NativeMenuSupport.bindNative(type, true);
            DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
            switch (name) {
                case "mover" -> action(type, MoverMessage.TYPE, MoverMessage.STREAM_CODEC);
                case "remote_placer" -> action(type, RemotePlacerMessage.TYPE, RemotePlacerMessage.STREAM_CODEC);
                case "chunk_marker" -> action(type, ChunkMarkerMessage.TYPE, ChunkMarkerMessage.STREAM_CODEC);
                case "flexible_marker" -> action(type, FlexibleMarkerMessage.TYPE, FlexibleMarkerMessage.STREAM_CODEC);
                case "y_setter" -> action(type, YSetterMessage.TYPE, YSetterMessage.STREAM_CODEC);
                case "adv_pump" -> {
                    action(type, AdvPumpSettingsMessage.TYPE, AdvPumpSettingsMessage.STREAM_CODEC);
                    action(type, AdvPumpOpenModuleMessage.TYPE, AdvPumpOpenModuleMessage.STREAM_CODEC);
                }
                case "adv_quarry" -> {
                    action(type, AdvActionSyncMessage.TYPE, AdvActionSyncMessage.STREAM_CODEC);
                    action(type, AdvActionActionMessage.TYPE, AdvActionActionMessage.STREAM_CODEC);
                }
                case QuarryPlatform.BASE -> QuarryPlatform.bind(type);
            }
        }
    }

    static <P extends CustomPacketPayload & OnReceiveWithLevel> void action(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<? super RegistryFriendlyByteBuf, P> codec) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !(context.menu() instanceof Owner owner)) return;
            var position = owner.desktopSourcePosition();
            if (position == null || !player.level().isLoaded(position)) return;
            // Every supported publisher message prefixes the control data with its
            // machine and dimension. Only the exact session target may be changed.
            var buffer = DesktopPayloadCodecs.wrap(Unpooled.wrappedBuffer(context.data()), player.registryAccess());
            P packet;
            try {
                if (!position.equals(buffer.readBlockPos())
                        || !player.level().dimension().equals(buffer.readResourceKey(Registries.DIMENSION))) return;
                buffer.readerIndex(0);
                packet = codec.decode(buffer);
                if (buffer.isReadable()) return;
            } finally {
                buffer.release();
            }
            if (packet instanceof AdvPumpOpenModuleMessage || packet instanceof AdvActionActionMessage) {
                DesktopSessions.withSessionTransition(player, context.sessionId(),
                        () -> packet.onReceive(player.level(), player));
            } else {
                packet.onReceive(player.level(), player);
                context.broadcastChanges();
            }
        };
        DesktopServerApi.registerNativePayload(type, channel.id(), handler);
    }
}
