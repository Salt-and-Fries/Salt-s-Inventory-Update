package com.salts_inventory_update.compat.cyclops;

import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import java.util.Locale;
import java.util.function.BiPredicate;
import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.cyclops.cyclopscore.network.PacketBase;
import org.cyclops.cyclopscore.network.packet.ButtonClickPacket;

/** Forge's Cyclops channel multiplexes unrelated world and inventory actions.
 * Claim only the message classes explicitly bound to this menu. The publisher
 * codecs supply the payload, without its connection-local discriminator. */
public final class CyclopsWire {
    private CyclopsWire() {}

    static void buttons(MenuType<AbstractContainerMenu> type) {
        route(type, ButtonClickPacket::new);
    }

    public static ResourceLocation channel(PacketBase packet) {
        return ResourceIds.of("salts_inventory_compat",
                "cyclops/" + packet.getClass().getSimpleName().toLowerCase(Locale.ROOT));
    }

    public static byte[] encode(PacketBase packet) {
        var buf = new FriendlyByteBuf(Unpooled.buffer(128, DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES));
        try {
            packet.encode(buf);
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return bytes;
        } finally {
            buf.release();
        }
    }

    static <P extends PacketBase> P read(FriendlyByteBuf buf, Supplier<P> factory) {
        try {
            var packet = factory.get();
            packet.decode(buf);
            if (buf.isReadable()) throw new IllegalArgumentException("Trailing Cyclops payload bytes");
            return packet;
        } finally {
            buf.release();
        }
    }

    static void route(MenuType<AbstractContainerMenu> type, Supplier<? extends PacketBase> factory) {
        route(type, factory, (menu, packet) -> true);
    }

    static <P extends PacketBase> void route(MenuType<AbstractContainerMenu> type, Supplier<P> factory,
            BiPredicate<AbstractContainerMenu, P> valid) {
        DesktopServerApi.registerNativePayload(type, channel(factory.get()),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) return;
            P packet = read(new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data())), factory);
            if (!valid.test(menu, packet)) {
                context.reject("Invalid Cyclops editor control");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(),
                    () -> packet.actionServer(player.level(), player));
            context.broadcastChanges();
        });
    }
}
