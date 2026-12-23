package com.salts_inventory_update.compat.refined;

import com.refinedmods.refinedstorage.container.*;
import com.refinedmods.refinedstorage.network.*;
import com.refinedmods.refinedstorage.network.craftingmonitor.*;
import com.refinedmods.refinedstorage.network.grid.*;
import com.refinedmods.refinedstorage.network.sync.*;
import io.netty.buffer.Unpooled;
import java.lang.reflect.Constructor;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

/** The two directions have independent allowlists. Use the publisher's codecs
 * and public handlers without accepting raw Forge messages or split packets. */
final class ClassicPackets {
    private ClassicPackets() {}

    private static final Constructor<NetworkEvent.Context> CONTEXT = contextConstructor();
    private static Constructor<NetworkEvent.Context> contextConstructor() {
        try {
            var constructor = NetworkEvent.Context.class.getDeclaredConstructor(Connection.class, NetworkDirection.class, int.class);
            constructor.setAccessible(true);
            return constructor;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Forge message context is unavailable", e);
        }
    }

    record Packet<P>(Class<? extends BaseContainerMenu> owner, Class<P> type, BiConsumer<P, FriendlyByteBuf> encoder,
                     Function<FriendlyByteBuf, P> decoder, BiConsumer<P, Supplier<NetworkEvent.Context>> handler,
                     BiPredicate<BaseContainerMenu, FriendlyByteBuf> guard) {
        void receive(FriendlyByteBuf data, Connection connection, NetworkDirection direction) {
            P packet = decoder.apply(data);
            if (data.isReadable()) throw new IllegalArgumentException("Trailing Refined Storage packet bytes");
            try {
                var context = CONTEXT.newInstance(connection, direction, 0);
                // Desktop dispatch already runs on the receiving game thread.
                // Forge enqueueWork runs inline here, inside the menu scope.
                handler.accept(packet, () -> context);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Unable to construct Forge message context", e);
            }
        }

        byte[] encode(int id, Object message) {
            var buffer = new FriendlyByteBuf(Unpooled.buffer());
            try {
                buffer.writeByte(id);
                encoder.accept(type.cast(message), buffer);
                var bytes = new byte[buffer.readableBytes()];
                buffer.readBytes(bytes);
                return bytes;
            } finally {
                buffer.release();
            }
        }
    }

    private static <P> Packet<P> packet(Class<? extends BaseContainerMenu> owner, Class<P> type,
            BiConsumer<P, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, P> decoder,
            BiConsumer<P, Supplier<NetworkEvent.Context>> handler) {
        return new Packet<>(owner, type, encoder, decoder, handler, (menu, data) -> true);
    }

    static int find(List<Packet<?>> packets, Object message) {
        for (int i = 0; i < packets.size(); ++i)
            if (packets.get(i).type == message.getClass()) return i;
        return -1;
    }

    private static final List<Packet<?>> BASE_ACTIONS = List.of(
            packet(GridContainerMenu.class, GridItemPullMessage.class,
                    GridItemPullMessage::encode, GridItemPullMessage::decode, GridItemPullMessage::handle),
            packet(GridContainerMenu.class, GridItemGridScrollMessage.class,
                    GridItemGridScrollMessage::encode, GridItemGridScrollMessage::decode, GridItemGridScrollMessage::handle),
            packet(GridContainerMenu.class, GridItemInventoryScrollMessage.class,
                    GridItemInventoryScrollMessage::encode, GridItemInventoryScrollMessage::decode, GridItemInventoryScrollMessage::handle),
            packet(GridContainerMenu.class, GridItemInsertHeldMessage.class,
                    GridItemInsertHeldMessage::encode, GridItemInsertHeldMessage::decode, GridItemInsertHeldMessage::handle),
            packet(GridContainerMenu.class, GridClearMessage.class,
                    (packet, buffer) -> {}, buffer -> new GridClearMessage(), (packet, ctx) -> GridClearMessage.handle(ctx)),
            packet(GridContainerMenu.class, GridPatternCreateMessage.class,
                    GridPatternCreateMessage::encode, GridPatternCreateMessage::decode, GridPatternCreateMessage::handle),
            packet(GridContainerMenu.class, GridFluidInsertHeldMessage.class,
                    (packet, buffer) -> {}, buffer -> new GridFluidInsertHeldMessage(), (packet, ctx) -> GridFluidInsertHeldMessage.handle(ctx)),
            packet(GridContainerMenu.class, GridFluidPullMessage.class,
                    GridFluidPullMessage::encode, GridFluidPullMessage::decode, GridFluidPullMessage::handle),
            packet(GridContainerMenu.class, GridTransferMessage.class,
                    GridTransferMessage::encode, GridTransferMessage::decode, GridTransferMessage::handle),
            packet(GridContainerMenu.class, GridProcessingTransferMessage.class,
                    GridProcessingTransferMessage::encode, GridProcessingTransferMessage::decode, GridProcessingTransferMessage::handle),
            packet(GridContainerMenu.class, WirelessGridSettingsUpdateMessage.class,
                    WirelessGridSettingsUpdateMessage::encode, WirelessGridSettingsUpdateMessage::decode, WirelessGridSettingsUpdateMessage::handle),
            packet(GridContainerMenu.class, WirelessFluidGridSettingsUpdateMessage.class,
                    WirelessFluidGridSettingsUpdateMessage::encode, WirelessFluidGridSettingsUpdateMessage::decode, WirelessFluidGridSettingsUpdateMessage::handle),
            packet(GridContainerMenu.class, PortableGridSettingsUpdateMessage.class,
                    PortableGridSettingsUpdateMessage::encode, PortableGridSettingsUpdateMessage::decode, PortableGridSettingsUpdateMessage::handle),
            packet(GridContainerMenu.class, GridCraftingPreviewRequestMessage.class,
                    GridCraftingPreviewRequestMessage::encode, GridCraftingPreviewRequestMessage::decode, GridCraftingPreviewRequestMessage::handle),
            packet(GridContainerMenu.class, GridCraftingStartRequestMessage.class,
                    GridCraftingStartRequestMessage::encode, GridCraftingStartRequestMessage::decode, GridCraftingStartRequestMessage::handle),
            packet(CraftingMonitorContainerMenu.class, CraftingMonitorCancelMessage.class,
                    CraftingMonitorCancelMessage::encode, CraftingMonitorCancelMessage::decode, CraftingMonitorCancelMessage::handle),
            packet(CraftingMonitorContainerMenu.class, WirelessCraftingMonitorSettingsUpdateMessage.class,
                    WirelessCraftingMonitorSettingsUpdateMessage::encode, WirelessCraftingMonitorSettingsUpdateMessage::decode, WirelessCraftingMonitorSettingsUpdateMessage::handle),
            packet(FilterContainerMenu.class, FilterUpdateMessage.class,
                    FilterUpdateMessage::encode, FilterUpdateMessage::decode, FilterUpdateMessage::handle),
            packet(SecurityManagerContainerMenu.class, SecurityManagerUpdateMessage.class,
                    SecurityManagerUpdateMessage::encode, SecurityManagerUpdateMessage::decode, SecurityManagerUpdateMessage::handle),
            packet(BaseContainerMenu.class, BlockEntitySynchronizationParamaterUpdateMessage.class,
                    BlockEntitySynchronizationParamaterUpdateMessage::encode, BlockEntitySynchronizationParamaterUpdateMessage::decode, BlockEntitySynchronizationParamaterUpdateMessage::handle),
            packet(BaseContainerMenu.class, SetFilterSlotMessage.class,
                    SetFilterSlotMessage::encode, SetFilterSlotMessage::decode, SetFilterSlotMessage::handle),
            packet(BaseContainerMenu.class, SetFluidFilterSlotMessage.class,
                    SetFluidFilterSlotMessage::encode, SetFluidFilterSlotMessage::decode, SetFluidFilterSlotMessage::handle));

    static final Map<Integer, Packet<?>> ACTIONS = actions();

    private static Map<Integer, Packet<?>> actions() {
        var actions = new LinkedHashMap<Integer, Packet<?>>();
        for (int i = 0; i < BASE_ACTIONS.size(); i++) actions.put(i, BASE_ACTIONS.get(i));
        ClassicTiers.addActions(actions);
        return Map.copyOf(actions);
    }

    static int actionId(Object message) {
        for (var action : ACTIONS.entrySet())
            if (action.getValue().type() == message.getClass()) return action.getKey();
        return -1;
    }

    static final List<Packet<?>> UPDATES = List.of(
            packet(GridContainerMenu.class, GridItemUpdateMessage.class,
                    GridItemUpdateMessage::encode, GridItemUpdateMessage::decode, GridItemUpdateMessage::handle),
            packet(GridContainerMenu.class, GridItemDeltaMessage.class,
                    GridItemDeltaMessage::encode, GridItemDeltaMessage::decode, GridItemDeltaMessage::handle),
            packet(GridContainerMenu.class, GridFluidUpdateMessage.class,
                    GridFluidUpdateMessage::encode, GridFluidUpdateMessage::decode, GridFluidUpdateMessage::handle),
            packet(GridContainerMenu.class, GridFluidDeltaMessage.class,
                    GridFluidDeltaMessage::encode, GridFluidDeltaMessage::decode, GridFluidDeltaMessage::handle),
            packet(GridContainerMenu.class, PortableGridItemUpdateMessage.class,
                    PortableGridItemUpdateMessage::encode, PortableGridItemUpdateMessage::decode, PortableGridItemUpdateMessage::handle),
            packet(GridContainerMenu.class, PortableGridItemDeltaMessage.class,
                    PortableGridItemDeltaMessage::encode, PortableGridItemDeltaMessage::decode, PortableGridItemDeltaMessage::handle),
            packet(GridContainerMenu.class, PortableGridFluidUpdateMessage.class,
                    PortableGridFluidUpdateMessage::encode, PortableGridFluidUpdateMessage::decode, PortableGridFluidUpdateMessage::handle),
            packet(GridContainerMenu.class, PortableGridFluidDeltaMessage.class,
                    PortableGridFluidDeltaMessage::encode, PortableGridFluidDeltaMessage::decode, PortableGridFluidDeltaMessage::handle),
            packet(GridContainerMenu.class, GridCraftingPreviewResponseMessage.class,
                    GridCraftingPreviewResponseMessage::encode, GridCraftingPreviewResponseMessage::decode, GridCraftingPreviewResponseMessage::handle),
            packet(GridContainerMenu.class, GridCraftingStartResponseMessage.class,
                    (packet, buffer) -> {}, buffer -> new GridCraftingStartResponseMessage(), (packet, ctx) -> GridCraftingStartResponseMessage.handle(ctx)),
            packet(CraftingMonitorContainerMenu.class, CraftingMonitorUpdateMessage.class,
                    CraftingMonitorUpdateMessage::encode, CraftingMonitorUpdateMessage::decode, CraftingMonitorUpdateMessage::handle),
            packet(BaseContainerMenu.class, BlockEntitySynchronizationParameterMessage.class,
                    BlockEntitySynchronizationParameterMessage::encode, BlockEntitySynchronizationParameterMessage::decode,
                    (message, context) -> BlockEntitySynchronizationParameterMessage.handle(context)),
            packet(BaseContainerMenu.class, FluidFilterSlotUpdateMessage.class,
                    FluidFilterSlotUpdateMessage::encode, FluidFilterSlotUpdateMessage::decode, FluidFilterSlotUpdateMessage::handle));
}
