package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import java.util.function.BiConsumer;
import me.almana.logisticsnetworks.component.RecipeCardData;
import me.almana.logisticsnetworks.network.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import io.netty.buffer.Unpooled;
import me.almana.logisticsnetworks.network.codec.RegistryFriendlyByteBuf;
import me.almana.logisticsnetworks.network.codec.StreamCodec;
import me.almana.logisticsnetworks.network.payload.CustomPacketPayload;
import me.almana.logisticsnetworks.network.payload.IPayloadContext;
import net.minecraft.world.entity.player.Player;

final class LogisticsWire {
    private LogisticsWire() {}

    static void clipboard(MenuType<AbstractContainerMenu> type) {
        LogisticsWire.bind(type, SetClipboardSettingsPayload.TYPE, SetClipboardSettingsPayload.STREAM_CODEC,
                ServerPayloadHandler::handleSetClipboardSettings);
        LogisticsWire.bind(type, AddClipboardFilterItemPayload.TYPE, AddClipboardFilterItemPayload.STREAM_CODEC,
                ServerPayloadHandler::handleAddClipboardFilterItem);
    }

    static void store(ItemStack card, RecipeCardData data) {
        if (data.ingredients().isEmpty()) RecipeCardData.clear(card);
        else RecipeCardData.set(card, data);
    }

    static int filterIndex(Object packet) {
        if (packet instanceof SetFilterEntryAmountPayload p) return p.entryIndex();
        if (packet instanceof SetFilterEntryTagPayload p) return p.entryIndex();
        if (packet instanceof SetFilterEntryDurabilityPayload p) return p.entryIndex();
        return -1;
    }

    private record Context(Player player) implements IPayloadContext {
        @Override public void enqueueWork(Runnable work) { work.run(); }
    }

    static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> type, CustomPacketPayload.Type<P> id,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec, BiConsumer<P, IPayloadContext> handler) {
        DesktopServerApi.registerNativePayload(type, id.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var bytes = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(context.data()));
            try {
                var packet = codec.decode(bytes);
                if (bytes.isReadable()) return;
                var nativeContext = new Context(context.player());
                LogisticsActions.apply(context, packet, () -> handler.accept(packet, nativeContext));
            } finally {
                bytes.release();
            }
        });
    }
}
