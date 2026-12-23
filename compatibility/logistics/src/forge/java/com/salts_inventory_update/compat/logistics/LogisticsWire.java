package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import java.util.function.BiConsumer;
import me.almana.logisticsnetworks.entity.LogisticsNodeEntity;
import me.almana.logisticsnetworks.menu.NodeMenu;
import net.minecraft.server.level.ServerPlayer;
import me.almana.logisticsnetworks.menu.ClipboardMenu;
import me.almana.logisticsnetworks.menu.FilterMenu;
import me.almana.logisticsnetworks.menu.NodeMenuSync;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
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

    static RegistryFriendlyByteBuf buffer(ByteBuf bytes, Player player) {
        return new RegistryFriendlyByteBuf(bytes);
    }

    static void request(ServerPlayer player, UUID id, boolean channels) {
        if (channels) ServerPayloadHandler.handleRequestChannelList(new RequestChannelListPayload(id),
                new Context(player));
        else ServerPayloadHandler.handleRequestNetworkLabels(new RequestNetworkLabelsPayload(id),
                new Context(player));
    }

    static SyncChannelDataPayload channel(LogisticsNodeEntity node, int index) {
        return new SyncChannelDataPayload(node.getId(), index,
                nbt(node.getChannel(index).save(node.level().registryAccess())), true, false);
    }

    static void applyChannel(Player player, NodeMenu menu, SyncChannelDataPayload packet) {
        var channel = menu.getNode().getChannel(packet.channelIndex());
        if (channel != null) channel.load(nbt(packet.channelBytes()), player.level().registryAccess());
    }

    private static byte[] nbt(CompoundTag tag) {
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buffer.writeNbt(tag);
            var bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return bytes;
        } finally {
            buffer.release();
        }
    }

    static CompoundTag nbt(byte[] bytes) {
        var buffer = new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
        try {
            var tag = buffer.readNbt();
            if (tag == null || buffer.isReadable()) throw new IllegalArgumentException("Invalid logistics tag");
            return tag;
        } finally {
            buffer.release();
        }
    }

    // The original Forge menu omits large stacks, clipboards and channels from
    // the 30 kB open buffer. Its follow-up checks player.containerMenu.
    static void deferred(ServerPlayer player, int session, AbstractContainerMenu menu) {
        if (menu instanceof FilterMenu filter && filter.isBoundFilter()) {
            ItemStack stack = filter.getOpenedStack();
            if (!NodeMenuSync.fitsOpenBuffer(bytes -> bytes.writeItem(stack)))
                LogisticsUpdates.send(player, session, new SyncOpenFilterPayload(menu.containerId, stack));
        } else if (menu instanceof ClipboardMenu clipboard) {
            var tag = clipboard.getClipboard().save(player.level().registryAccess());
            if (!NodeMenuSync.fitsOpenBuffer(bytes -> bytes.writeNbt(tag)))
                LogisticsUpdates.send(player, session, new SyncClipboardPayload(nbt(tag), true, false));
        } else if (menu instanceof NodeMenu node && node.getNode() != null) {
            // The menu doesn't retain its inline flag. Send each channel once.
            for (int i = 0; i < LogisticsNodeEntity.CHANNEL_COUNT; i++)
                LogisticsUpdates.send(player, session, channel(node.getNode(), i));
        }
    }

    static void encodeDeferred(RegistryFriendlyByteBuf buffer, Object packet) {
        if (packet instanceof SyncOpenFilterPayload filter) {
            buffer.writeByte(7);
            SyncOpenFilterPayload.STREAM_CODEC.encode(buffer, filter);
        } else if (packet instanceof SyncClipboardPayload clipboard) {
            buffer.writeByte(8);
            SyncClipboardPayload.STREAM_CODEC.encode(buffer, clipboard);
        } else throw new IllegalArgumentException("Unknown logistics reply");
    }

    static Object decodeDeferred(int type, RegistryFriendlyByteBuf buffer) {
        return switch (type) {
            case 7 -> SyncOpenFilterPayload.STREAM_CODEC.decode(buffer);
            case 8 -> SyncClipboardPayload.STREAM_CODEC.decode(buffer);
            default -> throw new IllegalArgumentException("Unknown logistics reply " + type);
        };
    }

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
