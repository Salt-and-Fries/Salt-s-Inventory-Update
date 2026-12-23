package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityForge;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

final class MiningControls {
    private MiningControls() {}

    static AbstractContainerMenu createFilter(MenuType<AbstractContainerMenu> type, int id,
            net.minecraft.world.entity.player.Inventory player, byte[] bytes) {
        if (bytes.length != 0) throw new IllegalArgumentException("Unexpected Mining Gadgets opening data");
        return type.create(id, player);
    }

    static void bindFilter(MenuType<AbstractContainerMenu> type) {
        MiningFilter.bind(type, SaltsInventoryCompatibilityForge.ITEM_SLOTS, false);
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        SaltsInventoryCompatibilityForge.ITEM_SLOTS.bind(type);
        DesktopServerApi.registerNativePayload(type, ResourceIds.of(GadgetMenus.MINING, "main_network_channel"),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                // Only the table messages in the 1.15 SimpleChannel discriminator list.
                switch (buffer.readVarInt()) {
                    case 0 -> {
                        int length = buffer.readInt();
                        var position = buffer.readBlockPos();
                        String name = buffer.readUtf(100);
                        if (name.length() == length && !buffer.isReadable()) MiningTable.extract(context, position, name);
                    }
                    case 13 -> {
                        var position = buffer.readBlockPos();
                        var stack = buffer.readItem();
                        if (!buffer.isReadable()) MiningTable.insert(context, position, stack);
                    }
                    default -> context.reject("Unknown modification table control");
                }
            } finally {
                buffer.release();
            }
        });
    }
}
