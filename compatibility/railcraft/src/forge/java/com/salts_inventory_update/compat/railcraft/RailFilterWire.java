package com.salts_inventory_update.compat.railcraft;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import io.netty.buffer.Unpooled;
import mods.railcraft.network.play.SetFilterSlotMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class RailFilterWire {
    public static final ResourceLocation FILTER = ResourceLocation.tryParse("railcraft:set_filter_slot");

    private RailFilterWire() {}

    public static byte[] encode(SetFilterSlotMessage update) {
        var data = new FriendlyByteBuf(Unpooled.buffer());
        try {
            update.encode(data);
            byte[] bytes = new byte[data.readableBytes()];
            data.readBytes(bytes);
            return bytes;
        } finally {
            data.release();
        }
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerNativePayload(type, FILTER,
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
                    var data = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
                    try {
                        var update = SetFilterSlotMessage.decode(data);
                        if (data.isReadable()) context.reject("Trailing Railcraft filter data");
                        else RailMenus.sample(context, update.slotIndex(), update.stack());
                    } finally {
                        data.release();
                    }
                });
    }
}
