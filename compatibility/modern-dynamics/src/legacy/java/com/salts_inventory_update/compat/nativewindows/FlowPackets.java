package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import dev.technici4n.moderndynamics.gui.menu.AttachedIoMenu;
import io.netty.buffer.Unpooled;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Fabric 0.7 uses fixed-width ids and numbers, but VarInt enum ordinals. */
final class FlowPackets {
    private FlowPackets() {}

    static void setting(MenuType<AbstractContainerMenu> type, String path, boolean ordinal,
                        BiConsumer<AttachedIoMenu<?>, Integer> change) {
        route(type, path, buf -> ordinal ? buf.readVarInt() : buf.readInt(), change);
    }

    static <T> void route(MenuType<AbstractContainerMenu> type, String path, Function<FriendlyByteBuf, T> read,
                          BiConsumer<AttachedIoMenu<?>, T> apply) {
        DesktopServerApi.registerNativePayload(type, ResourceIds.of(FlowMenus.MOD, path),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                if (!FlowMenus.accepts(context, buf.readInt())) return;
                T value = read.apply(buf);
                if (buf.isReadable()) {
                    context.reject("Trailing attachment data");
                    return;
                }
                apply.accept((AttachedIoMenu<?>) context.menu(), value);
            } finally {
                buf.release();
            }
        });
    }
}
