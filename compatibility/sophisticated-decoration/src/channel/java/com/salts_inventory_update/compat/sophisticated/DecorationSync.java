package com.salts_inventory_update.compat.sophisticated;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import io.netty.buffer.Unpooled;
import java.util.function.BiPredicate;
import java.util.function.IntPredicate;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.MenuType;
import net.p3pp3rf1y.sophisticatedstorage.common.gui.DecorationTableMenu;

final class DecorationSync {
    private DecorationSync() {}

    static void register(MenuType<DecorationTableMenu> type, ResourceLocation channel, IntPredicate containerSync,
                         BiPredicate<DecorationTableMenu, Integer> active) {
        DesktopServerApi.registerNativePayload(type, channel, context -> {
            var menu = context.menu();
            if (!menu.stillValid(context.player())) return;
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                // The two loaders register different messages first on this channel.
                if (!buffer.isReadable() || !containerSync.test(buffer.readUnsignedByte())) return;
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
