package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Each modern Occultism action owns a distinct payload id. */
final class OccultWire {
    static final String HANDLER = OccultStorage.ROOT + "integration.jei.impl.StorageControllerRecipeTransferHandler";
    static final String PACKETS = OccultStorage.ROOT + "network.messages.";
    static final Class<?> BUFFER = RegistryFriendlyByteBuf.class;
    private static final CustomPacketPayload.Type<?> SNAPSHOT = type("MessageUpdateStacks");
    private static final CustomPacketPayload.Type<?> REFRESH = type(OccultStorage.Action.REFRESH.name);

    static void refresh(com.salts_inventory_update.api.client.desktop.DesktopInputContext<?, ?> input) {
        input.sendPayload(REFRESH.id(), new byte[0]);
    }

    private OccultWire() {}

    private static CustomPacketPayload.Type<?> type(String name) {
        try {
            return (CustomPacketPayload.Type<?>) Class.forName(PACKETS + name).getField("TYPE").get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Missing Occultism payload " + name, e);
        }
    }

    static void register(MenuType<AbstractContainerMenu> menu) {
        for (var action : OccultStorage.Action.values()) {
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
                var data = buffer(Unpooled.wrappedBuffer(context.data()), context.player());
                try {
                    OccultStorage.receive(context, action, data);
                } finally {
                    data.release();
                }
            };
            DesktopServerApi.registerNativePayload(menu, type(action.name).id(), handler);
        }
    }

    static RegistryFriendlyByteBuf buffer(ByteBuf data, Player player) {
        return DesktopPayloadCodecs.wrap(data, player.registryAccess());
    }

    static boolean same(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameComponents(first, second);
    }

    static boolean send(ServerPlayer player, int session, byte[] fragment) {
        return DesktopSessions.sendSessionPayload(player, session, SNAPSHOT.id(), fragment);
    }

    static boolean snapshot(Object key) { return SNAPSHOT.id().equals(key); }

    static void received(Object packet, String name, Class<?> first, Object a, Class<?> second, Object b) {
        try {
            packet.getClass().getMethod(name, first, second).invoke(packet, a, b);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Occultism handler failed for " + packet.getClass().getSimpleName(), e);
        }
    }
}
