package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class StationPackets {
    static final Class<?> BUFFER = RegistryFriendlyByteBuf.class;
    private StationPackets() {}

    static RegistryFriendlyByteBuf buffer(byte[] bytes, Player player) {
        return NativePayloads.buffer(bytes, player.registryAccess());
    }

    static void send(DesktopInputContext<?, ?> input, Object packet) {
        var payload = (CustomPacketPayload) packet;
        input.sendPayload(payload.type().id(), NativePayloads.bytes(payload, input.minecraft().player.registryAccess()));
    }

    static void register(MenuType<AbstractContainerMenu> menu) throws ReflectiveOperationException {
        for (String name : new String[]{"ViewPayload", "FillRecipePayload"}) {
            var packet = Class.forName(StationSupport.ROOT + "net." + name);
            var id = ((CustomPacketPayload.Type<?>) packet.getField("TYPE").get(null)).id();
            var codec = (StreamCodec<?, ?>) packet.getField("STREAM_CODEC").get(null);
            DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = c ->
                StationSupport.receive(c, NativePayloads.decode(codec, c.data(), c.player()));
            DesktopServerApi.registerNativePayload(menu, id, handler);
        }
    }
}
