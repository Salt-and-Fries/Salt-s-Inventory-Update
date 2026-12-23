package com.salts_inventory_update.compat.circuitry;

import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.nativewindows.NativeMenuSupport;
import io.netty.buffer.ByteBuf;
import java.util.function.ToIntFunction;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;
import net.swedz.little_big_redstone.gui.logicconfig.LogicConfigMenu;
import net.swedz.little_big_redstone.gui.microchip.MicrochipMenu;
import net.swedz.little_big_redstone.network.LBRCustomPacket;
import net.swedz.little_big_redstone.network.LBRPackets;
import net.swedz.little_big_redstone.network.packet.DyeMicrochipObjectPacket;
import net.swedz.little_big_redstone.network.packet.OpenLogicConfigPacket;
import net.swedz.little_big_redstone.network.packet.PlaceTakeMicrochipObjectPacket;
import net.swedz.little_big_redstone.network.packet.PlaceTakeMicrochipWirePacket;
import net.swedz.little_big_redstone.network.packet.QuickGrabMicrochipWireItemPacket;
import net.swedz.little_big_redstone.network.packet.ReturnToMicrochipMenuPacket;
import net.swedz.little_big_redstone.network.packet.WriteLogicConfigPacket;
import net.swedz.tesseract.neoforge.packet.PacketContext;

/** Keep board edits, wiring and nested save/cancel transitions inside the
 * publisher's own packet handlers and the originating desktop session. */
public final class LogicMenus {
    static final String ID = "little_big_redstone";
    static final String BOARD = ID + ":microchip";
    static final String ARRAY = ID + ":logic_array";
    static final String CONFIG = ID + ":logic_config";

    private LogicMenus() {}

    public static void bind() {
        bind(ARRAY);
        var board = bind(BOARD);
        if (board != null) {
            route(board, PlaceTakeMicrochipObjectPacket.class, PlaceTakeMicrochipObjectPacket.STREAM_CODEC,
                    PlaceTakeMicrochipObjectPacket::containerId);
            route(board, PlaceTakeMicrochipWirePacket.class, PlaceTakeMicrochipWirePacket.STREAM_CODEC,
                    PlaceTakeMicrochipWirePacket::containerId);
            route(board, QuickGrabMicrochipWireItemPacket.class, QuickGrabMicrochipWireItemPacket.STREAM_CODEC,
                    QuickGrabMicrochipWireItemPacket::containerId);
            route(board, DyeMicrochipObjectPacket.class, DyeMicrochipObjectPacket.STREAM_CODEC,
                    DyeMicrochipObjectPacket::containerId);
            route(board, OpenLogicConfigPacket.class, OpenLogicConfigPacket.STREAM_CODEC,
                    OpenLogicConfigPacket::containerId);
        }
        var config = bind(CONFIG);
        if (config != null) {
            route(config, WriteLogicConfigPacket.class, WriteLogicConfigPacket.STREAM_CODEC, null);
            route(config, ReturnToMicrochipMenuPacket.class, ReturnToMicrochipMenuPacket.STREAM_CODEC, null);
        }
    }

    private static MenuType<AbstractContainerMenu> bind(String id) {
        var type = NativeMenuSupport.type(id);
        if (type == null) return null;
        NativeMenuSupport.bindNative(type, true);
        DesktopMenuBindings.registerStorage(type, (menu, slot) -> false);
        return type;
    }

    private static <P extends LBRCustomPacket> void route(MenuType<AbstractContainerMenu> type,
            Class<P> packetClass, StreamCodec<ByteBuf, P> codec, ToIntFunction<P> owner) {
        var channel = LBRPackets.getType(packetClass).id();
        DesktopServerApi.registerNativePayload(type, channel,
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
            P packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            if (owner != null ? !(menu instanceof MicrochipMenu) || owner.applyAsInt(packet) != menu.containerId
                    : !(menu instanceof LogicConfigMenu)) {
                context.reject("Mismatched circuit editor");
                return;
            }
            var transport = new PacketContext(packetClass, new ServerPayloadContext(player.connection, channel));
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                if (menu instanceof LogicConfigMenu || packet instanceof OpenLogicConfigPacket) {
                    packet.handle(transport);
                    return;
                }
                menu.setCarried(context.carriedStack());
                try {
                    packet.handle(transport);
                    context.setCarriedStack(menu.getCarried());
                } finally {
                    menu.setCarried(ItemStack.EMPTY);
                }
            });
            context.broadcastChanges();
        });
    }
}
