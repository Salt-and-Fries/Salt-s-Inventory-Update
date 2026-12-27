package com.salts_inventory_update.compat.fieldnet;

import com.salts_inventory_update.api.desktop.DesktopPayloadLimits;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import dev.su5ed.mffs.network.SetItemInSlotPacket;
import dev.su5ed.mffs.network.ToggleModePacket;
import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class FieldWire {
    public static final ResourceLocation MODE = ResourceIds.of("salts_inventory_compat", "mffs/mode");
    public static final ResourceLocation SAMPLE = ResourceIds.of("salts_inventory_compat", "mffs/sample");

    private FieldWire() {}

    static void install(MenuType<AbstractContainerMenu> type) {
        if (BatterySync.needed()) DesktopServerApi.registerWindow(type, new BatterySync());
        route(type, MODE, ToggleModePacket::decode);
        route(type, SAMPLE, SetItemInSlotPacket::decode);
    }

    private static void route(MenuType<AbstractContainerMenu> type, ResourceLocation channel,
                              Function<FriendlyByteBuf, ?> decoder) {
        DesktopServerApi.registerNativePayload(type, channel,
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var bytes = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                var packet = decoder.apply(bytes);
                if (bytes.isReadable()) throw new IllegalArgumentException("Trailing MFFS payload bytes");
                FieldMenus.handle(context, packet);
            } finally {
                bytes.release();
            }
        });
    }

    public static byte[] encode(Consumer<FriendlyByteBuf> writer) {
        var bytes = new FriendlyByteBuf(Unpooled.buffer(64, DesktopPayloadLimits.MAX_CUSTOM_DATA_BYTES));
        try {
            writer.accept(bytes);
            byte[] data = new byte[bytes.readableBytes()];
            bytes.readBytes(data);
            return data;
        } finally {
            bytes.release();
        }
    }
}
