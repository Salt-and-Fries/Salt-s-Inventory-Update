package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import dev.technici4n.moderndynamics.gui.menu.AttachedIoMenu;
import io.netty.buffer.ByteBuf;
import java.util.function.BiConsumer;
import java.util.function.ToIntFunction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class FlowPackets {
    private FlowPackets() {}

    // The publisher's package-private SetInt and SetEnum both write two
    // VarInts (container id then value or ordinal). Check the ordinal before
    // dispatch. Sample payloads use the publisher's public resource codecs.
    private record Value(int syncId, int value) {
        static final StreamCodec<ByteBuf, Value> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Value::syncId, ByteBufCodecs.VAR_INT, Value::value, Value::new);
    }

    static void setting(MenuType<AbstractContainerMenu> type, String path, boolean ordinal,
                        BiConsumer<AttachedIoMenu<?>, Integer> change) {
        route(type, path, Value.CODEC, Value::syncId, (menu, packet) -> change.accept(menu, packet.value()));
    }

    static <P> void route(MenuType<AbstractContainerMenu> type,
            String path, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            ToIntFunction<P> owner, BiConsumer<AttachedIoMenu<?>, P> apply) {
        DesktopServerApi.registerNativePayload(type, FlowSamples.channel(path),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            P packet = DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data());
            if (FlowMenus.accepts(context, owner.applyAsInt(packet)))
                apply.accept((AttachedIoMenu<?>) context.menu(), packet);
        });
    }
}
