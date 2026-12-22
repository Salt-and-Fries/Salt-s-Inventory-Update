package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import io.netty.buffer.Unpooled;
import java.util.function.BiPredicate;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.DecorationTableMenu;

final class DecorationSync {
    private DecorationSync() {}

    static void register(MenuType<DecorationTableMenu> type, ResourceLocation channel,
                         BiPredicate<DecorationTableMenu, Integer> active) {
        DesktopServerApi.registerNativePayload(type, channel, context -> {
            var menu = context.menu();
            if (!menu.stillValid(context.player())) return;
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                // Both 1.20.1 channels multiplex messages. Only discriminator zero
                // (SyncContainerClientDataMessage) belongs to a decoration table.
                if (!buffer.isReadable() || buffer.readUnsignedByte() != 0) return;
                var data = buffer.readNbt();
                if (buffer.isReadable() || !DecorationAction.valid(data, slot -> active.test(menu, slot))) return;
                menu.handleMessage(data);
                context.broadcastChanges();
            } finally {
                buffer.release();
            }
        });
    }
}
