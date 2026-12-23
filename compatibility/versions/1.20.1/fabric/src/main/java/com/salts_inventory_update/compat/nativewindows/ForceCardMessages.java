package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.ResourceIds;
import io.netty.buffer.Unpooled;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

final class ForceCardMessages {
    private ForceCardMessages() {}

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerPayloadHandler.Ordered<AbstractContainerMenu> handler = context -> {
            var input = new FriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                int message = input.readVarInt();
                if (message != 1 && message != 2) throw new IllegalArgumentException("Unknown card action");
                ForceCard.apply(context, input, message == 2, input::readItem);
            } finally {
                input.release();
            }
        };
        DesktopServerApi.registerNativePayload(type, ResourceIds.of("forcecraft", "main"), handler);
    }

    static void save(ItemStack card, NonNullList<ItemStack> samples, ItemStack result) {
        var tag = new CompoundTag();
        for (int i = 0; i < samples.size(); i++) tag.put("slot_" + i, samples.get(i).save(new CompoundTag()));
        tag.put("result", result.save(new CompoundTag()));
        card.getOrCreateTag().put("RecipeContents", tag);
    }
}
