package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;

final class ColonySamples {
    private ColonySamples() {}

    static ColonyLessons.Samples read(DesktopServerPayloadContext<AbstractContainerMenu> context) {
        var input = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
        try {
            return ColonyLessons.Samples.read(input, input.readInt(), input::readItem);
        } finally {
            input.release();
        }
    }
}
