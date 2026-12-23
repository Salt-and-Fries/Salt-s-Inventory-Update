package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Forge 1.20.1 multiplexes messages through one SimpleChannel. Only the
 * storage actions in OccultismPackets.registerMessages are allowed through. */
final class OccultWire {
    static final String HANDLER = OccultStorage.ROOT + "integration.jei.StorageControllerRecipeTransferHandler";
    static final String PACKETS = OccultStorage.ROOT + "network.";
    static final Class<?> BUFFER = FriendlyByteBuf.class;
    private static final ResourceLocation SNAPSHOT = new ResourceLocation("salts_inventory_compat", "occultism/snapshot");

    private OccultWire() {}

    static void refresh(com.salts_inventory_update.api.client.desktop.DesktopInputContext<?, ?> input) {
        input.sendPayload(channel(), new byte[] {(byte) OccultStorage.Action.REFRESH.legacy});
    }

    private static ResourceLocation channel() {
        try {
            return (ResourceLocation) Class.forName(PACKETS + "OccultismPackets").getField("CHANNEL").get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Occultism packet channel", e);
        }
    }

    static void register(MenuType<AbstractContainerMenu> menu) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
                var data = buffer(Unpooled.wrappedBuffer(context.data()), context.player());
                try {
                    int id = data.readVarInt();
                    for (var action : OccultStorage.Action.values()) {
                        if (action.legacy == id) {
                            OccultStorage.receive(context, action, data);
                            return;
                        }
                    }
                } finally {
                    data.release();
                }
        };
        DesktopServerApi.registerNativePayload(menu, channel(), handler);
    }

    static FriendlyByteBuf buffer(ByteBuf data, Player player) { return new FriendlyByteBuf(data); }

    static boolean same(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameTags(first, second);
    }

    static boolean send(ServerPlayer player, int session, byte[] fragment) {
        return DesktopSessions.sendSessionPayload(player, session, SNAPSHOT, fragment);
    }

    static boolean snapshot(Object key) { return SNAPSHOT.equals(key); }

    static void received(Object packet, String name, Class<?> first, Object a, Class<?> second, Object b) {
        try {
            var type = Class.forName("net.minecraftforge.network.NetworkEvent$Context");
            // Storage receivers are synchronous and take the server/player directly.
            packet.getClass().getMethod(name, first, second, type).invoke(packet, a, b, null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Occultism handler failed for " + packet.getClass().getSimpleName(), e);
        }
    }
}
