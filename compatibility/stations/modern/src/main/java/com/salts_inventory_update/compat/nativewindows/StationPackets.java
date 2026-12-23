package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class StationPackets {
    static final Class<?> BUFFER = RegistryFriendlyByteBuf.class;
    private StationPackets() {}

    static RegistryFriendlyByteBuf buffer(byte[] bytes, RegistryAccess registries) {
        return NativePayloads.buffer(bytes, registries);
    }

    static void register(MenuType<AbstractContainerMenu> menu) throws ReflectiveOperationException {
        for (String name : new String[]{"ViewPayload", "FillRecipePayload"}) {
            var packet = Class.forName(StationSupport.ROOT + "net." + name);
            var id = ((CustomPacketPayload.Type<?>) packet.getField("TYPE").get(null)).id();
            var codec = (StreamCodec<?, ?>) packet.getField("STREAM_CODEC").get(null);
            DesktopServerApi.registerNativePayload(menu, id, c ->
                StationSupport.receive(c, NativePayloads.decode(codec, c.data(), c.player())));
        }
    }
}
