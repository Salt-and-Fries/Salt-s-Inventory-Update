package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.integration.DesktopEnvironment;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Method;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Forge multiplexes requests and replies on one SimpleChannel. Fabric gives each its own ID. */
final class StationPackets {
    static final Class<?> BUFFER = FriendlyByteBuf.class;
    private StationPackets() {}

    static FriendlyByteBuf buffer(byte[] bytes, RegistryAccess registries) {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
    }

    static void register(MenuType<AbstractContainerMenu> menu) throws ReflectiveOperationException {
        var decode = Class.forName(StationSupport.ROOT + "net.PacketCodec").getMethod("decode", BUFFER);
        var view = codec("ViewPayload");
        var fill = codec("FillRecipePayload");
        var fragment = codec("ViewFragmentPayload");
        if (DesktopEnvironment.isModLoaded("fabricloader")) {
            DesktopServerApi.registerNativePayload(menu, ResourceIds.of(StationSupport.MOD, "view"), handler(decode, b -> view));
            DesktopServerApi.registerNativePayload(menu, ResourceIds.of(StationSupport.MOD, "fill_recipe"), handler(decode, b -> fill));
            DesktopServerApi.registerNativePayload(menu, ResourceIds.of(StationSupport.MOD, "view_fragment"), handler(decode, b -> fragment));
        } else {
            DesktopServerApi.registerNativePayload(menu, ResourceIds.of(StationSupport.MOD, "main"),
                handler(decode, b -> switch (b.readVarInt()) {
                    case 0 -> view;
                    case 1 -> fill;
                    case 5 -> fragment;
                    default -> throw new IllegalArgumentException("Unexpected station request");
                }));
        }
    }

    private static Object codec(String name) throws ReflectiveOperationException {
        return Class.forName(StationSupport.ROOT + "net." + name).getField("STREAM_CODEC").get(null);
    }

    // A filter can span multiple upstream fragments. Preserve their order through pending acknowledgements.
    private static DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler(
            Method decode, java.util.function.Function<FriendlyByteBuf, Object> codec) {
        return context -> {
            var data = buffer(context.data(), context.player().registryAccess());
            try {
                var packet = decode.invoke(codec.apply(data), data);
                if (data.isReadable()) throw new IllegalArgumentException("Trailing station request data");
                StationSupport.receive(context, packet);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalArgumentException("Invalid station request", failure);
            } finally { data.release(); }
        };
    }
}
