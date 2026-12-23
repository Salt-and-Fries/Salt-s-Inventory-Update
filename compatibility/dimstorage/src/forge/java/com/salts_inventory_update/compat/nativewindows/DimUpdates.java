package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import edivad.dimstorage.container.ContainerDimChest;
import edivad.dimstorage.container.ContainerDimTank;
import edivad.dimstorage.network.packet.UpdateDimBase;
import edivad.dimstorage.network.packet.UpdateDimChest;
import edivad.dimstorage.network.packet.UpdateDimTank;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class DimUpdates {
    private DimUpdates() {}

    static void register(MenuType<AbstractContainerMenu> type, boolean chest) {
        DesktopServerApi.registerNativePayload(type, ResourceIds.of(DimMenus.MOD, "network"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var owner = chest && context.menu() instanceof ContainerDimChest c ? c.owner
                    : !chest && context.menu() instanceof ContainerDimTank t ? t.owner : null;
            if (owner == null || !owner.canAccess(player)) {
                context.reject("Dimensional storage owner unavailable");
                return;
            }
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                // PacketHandler registers four messages on this channel, with
                // client-bound animations at 1 and 3. Only accept the matching edit.
                if (buffer.readVarInt() != (chest ? 0 : 2)) {
                    context.reject("Wrong dimensional storage message");
                    return;
                }
                buffer.markReaderIndex();
                var pos = buffer.readBlockPos();
                buffer.resetReaderIndex();
                UpdateDimBase update = chest ? new UpdateDimChest(buffer) : new UpdateDimTank(buffer);
                if (buffer.isReadable()) {
                    context.reject("Trailing dimensional storage data");
                    return;
                }
                DimMenus.update(context, owner, pos, () -> update.customHandle(player.level(), player));
            } finally {
                buffer.release();
            }
        });
    }
}
