package com.salts_inventory_update.compat.apotheosis;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.compat.ResourceIds;
import com.salts_inventory_update.compat.nativewindows.ForeignMenuAccess;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Apotheosis 7 uses Placebo's multiplexed SimpleChannel on Forge. */
final class ApothNetwork {
    static final boolean CLASSIC = true;
    private static final String BASE = ApothMenus.ROOT + "apotheosis.";
    static final String STATS = BASE + "ench.table.StatsMessage";
    static final String CLUE = BASE + "ench.table.ClueMessage";
    static final String REROLL = BASE + "adventure.affix.augmenting.RerollResultMessage";
    private static final String[] REPLIES = {STATS, CLUE, REROLL};
    private static final net.minecraft.resources.ResourceLocation REPLY =
        ResourceIds.of("salts_inventory_compat", "apotheosis/reply");

    private ApothNetwork() {}

    static void register(ApothMenus.Handler handler, MenuType<AbstractContainerMenu> menu) {
        var route = handler.route();
        if (route != ApothMenus.LIBRARY) return;
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> action = context -> {
            // Placebo.setup registers ButtonClickMessage as id zero, then a signed 32-bit id.
            var bytes = context.data();
            if (bytes.length != 5 || bytes[0] != 0) return;
            handler.button(context, java.nio.ByteBuffer.wrap(bytes).getInt(1));
        };
        DesktopServerApi.registerNativePayload(menu, ResourceIds.of("placebo", "placebo"), action);
    }

    private static Object provider(String name) {
        try {
            return Class.forName(name + "$Provider").getConstructor().newInstance();
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Missing Apotheosis message provider for " + name, error);
        }
    }

    static void send(DesktopServerSessionContext<AbstractContainerMenu, Void> context, Object packet) {
        var data = new FriendlyByteBuf(Unpooled.buffer(256, 16384));
        try {
            String name = packet.getClass().getName();
            data.writeByte(java.util.List.of(REPLIES).indexOf(name));
            ForeignMenuAccess.invoke(provider(name), "write", new Class<?>[]{packet.getClass(), FriendlyByteBuf.class},
                packet, data);
            byte[] result = new byte[data.readableBytes()];
            data.readBytes(result);
            context.sendToClient(REPLY, result);
        } finally {
            data.release();
        }
    }

    static Object decode(Player player, ApothMenus route, Object channel, byte[] bytes) {
        if (!REPLY.equals(channel)) return null;
        var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try {
            int kind = data.readUnsignedByte();
            if (kind >= REPLIES.length || (kind == 2 ? route != ApothMenus.AUGMENTING : !route.table()))
                throw new IllegalArgumentException("Unexpected Apotheosis message");
            Object message = ForeignMenuAccess.invoke(provider(REPLIES[kind]), "read", new Class<?>[]{FriendlyByteBuf.class}, data);
            if (data.isReadable()) throw new IllegalArgumentException("Trailing Apotheosis message data");
            return message;
        } finally {
            data.release();
        }
    }
}
