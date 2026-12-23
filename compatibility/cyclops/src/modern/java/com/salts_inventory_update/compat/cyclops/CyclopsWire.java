package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.function.BiPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ButtonClickPacket;

final class CyclopsWire {
    private CyclopsWire() {}

    static void buttons(MenuType<AbstractContainerMenu> type) {
        route(type, ButtonClickPacket.TYPE, ButtonClickPacket.CODEC);
    }

    static <P extends CustomPacketPayload> void route(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<RegistryFriendlyByteBuf, P> codec) {
        route(type, channel, codec, (menu, packet) -> true);
    }

    static <P extends CustomPacketPayload> void route(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<RegistryFriendlyByteBuf, P> codec,
            BiPredicate<AbstractContainerMenu, P> valid) {
        DesktopServerApi.registerNativePayload(type, channel.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
            P packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            if (!(packet instanceof PacketBase<?> message) || !valid.test(menu, packet)) {
                context.reject("Invalid Cyclops editor control");
                return;
            }
            // Publisher handlers read player.containerMenu. Expose this exact
            // authenticated menu only for the duration of that synchronous call.
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> message.actionServer(player.level(), player));
            context.broadcastChanges();
        });
    }
}
