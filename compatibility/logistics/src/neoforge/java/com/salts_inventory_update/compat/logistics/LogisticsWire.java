package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import java.util.function.BiConsumer;
import me.almana.logisticsnetworks.entity.LogisticsNodeEntity;
import me.almana.logisticsnetworks.menu.NodeMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import me.almana.logisticsnetworks.component.RecipeCardData;
import me.almana.logisticsnetworks.network.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import me.almana.logisticsnetworks.component.LogisticsDataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class LogisticsWire {
    private LogisticsWire() {}

    static RegistryFriendlyByteBuf buffer(ByteBuf bytes, Player player) {
        return DesktopPayloadCodecs.wrap(bytes, player.registryAccess());
    }

    static void request(ServerPlayer player, UUID id, boolean channels) {
        if (channels) ServerPayloadHandler.handleRequestChannelList(new RequestChannelListPayload(id),
                new ServerPayloadContext(player.connection, RequestChannelListPayload.TYPE.id()));
        else ServerPayloadHandler.handleRequestNetworkLabels(new RequestNetworkLabelsPayload(id),
                new ServerPayloadContext(player.connection, RequestNetworkLabelsPayload.TYPE.id()));
    }

    static SyncChannelDataPayload channel(LogisticsNodeEntity node, int index) {
        return new SyncChannelDataPayload(node.getId(), index, node.getChannel(index));
    }

    static void applyChannel(Player player, NodeMenu menu, SyncChannelDataPayload packet) {
        var channel = menu.getNode().getChannel(packet.channelIndex());
        if (channel != null) channel.copyFrom(packet.channelData());
    }

    // NeoForge includes every stack and channel in its opening codec.
    static void deferred(ServerPlayer player, int session, AbstractContainerMenu menu) {}

    static void encodeDeferred(RegistryFriendlyByteBuf buffer, Object packet) {
        throw new IllegalArgumentException("Unknown logistics reply");
    }

    static Object decodeDeferred(int type, RegistryFriendlyByteBuf buffer) {
        throw new IllegalArgumentException("Unknown logistics reply " + type);
    }

    static void clipboard(MenuType<AbstractContainerMenu> type) {
        LogisticsWire.bind(type, SetComputerWrenchClipboardPayload.TYPE, SetComputerWrenchClipboardPayload.STREAM_CODEC,
                ServerPayloadHandler::handleSetComputerWrenchClipboard);
    }

    static void store(ItemStack card, RecipeCardData data) {
        var recipe = LogisticsDataComponents.RECIPE_CARD.get();
        if (data.ingredients().isEmpty()) card.remove(recipe);
        else card.set(recipe, data);
    }

    static int filterIndex(Object packet) {
        if (packet instanceof SetFilterEntryAmountPayload p) return p.slot();
        if (packet instanceof SetFilterEntryTagPayload p) return p.slot();
        if (packet instanceof SetFilterEntryDurabilityPayload p) return p.slot();
        return -1;
    }

    static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> type, CustomPacketPayload.Type<P> id,
            StreamCodec<? super RegistryFriendlyByteBuf, P> codec, BiConsumer<P, IPayloadContext> handler) {
        DesktopServerApi.registerNativePayload(type, id.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var packet = DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data());
            var nativeContext = new ServerPayloadContext(context.player().connection, id.id());
            LogisticsActions.apply(context, packet, () -> handler.accept(packet, nativeContext));
        });
    }
}
