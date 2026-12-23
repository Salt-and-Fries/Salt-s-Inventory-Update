package com.salts_inventory_update.compat.nativewindows;

import com.direwolf20.laserio.common.network.data.*;
import com.direwolf20.laserio.common.network.handler.*;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.compat.SaltsInventoryCompatibilityNeoForge;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class LaserMessages {
    private LaserMessages() {}

    static WrappedInventorySlots inventory() { return SaltsInventoryCompatibilityNeoForge.ITEM_SLOTS; }

    static void bind(String name, MenuType<AbstractContainerMenu> type) {
        boolean node = name.equals("laser_node");
        boolean filterCard = LaserActions.filters(name);
        if (node) {
            bind(type, ChangeColorPayload.TYPE, ChangeColorPayload.STREAM_CODEC, PacketChangeColor.get()::handle,
                    (context, packet) -> LaserActions.color(context.menu(), packet.sourcePos(), packet.wrenchAlpha()));
            bind(type, ToggleParticlesPayload.TYPE, ToggleParticlesPayload.STREAM_CODEC, PacketToggleParticles.get()::handle);
            bind(type, OpenCardPayload.TYPE, OpenCardPayload.STREAM_CODEC, PacketOpenCard.get()::handle,
                    (context, packet) -> LaserActions.card(context.menu(), packet.slotNumber(), packet.sourcePos()));
            bind(type, CopyPasteCardPayload.TYPE, CopyPasteCardPayload.STREAM_CODEC, PacketCopyPasteCard.get()::handle,
                    (context, packet) -> LaserActions.cloner(context, packet.slot()));
        }
        if (node || filterCard || name.equals("card_energy") || name.equals("card_redstone"))
            bind(type, OpenNodePayload.TYPE, OpenNodePayload.STREAM_CODEC, PacketOpenNode.get()::handle,
                    (context, packet) -> LaserActions.node(context, packet.sourcePos(), packet.side()));
        if (filterCard || name.equals("card_energy"))
            bind(type, UpdateCardPayload.TYPE, UpdateCardPayload.STREAM_CODEC, PacketUpdateCard.get()::handle);
        if (name.equals("card_redstone"))
            bind(type, UpdateRedstoneCardPayload.TYPE, UpdateRedstoneCardPayload.STREAM_CODEC, PacketUpdateRedstoneCard.get()::handle);
        if (filterCard)
            bind(type, OpenFilterPayload.TYPE, OpenFilterPayload.STREAM_CODEC, PacketOpenFilter.get()::handle,
                    (context, packet) -> LaserActions.filter(context.menu(), packet.slotNumber()));
        if (filterCard || name.startsWith("filter_"))
            bind(type, GhostSlotPayload.TYPE, GhostSlotPayload.STREAM_CODEC, PacketGhostSlot.get()::handle,
                    (context, packet) -> LaserActions.ghost(context.menu(), packet.slotNumber()));
        if (filterCard || name.equals("filter_basic") || name.equals("filter_count"))
            bind(type, UpdateFilterPayload.TYPE, UpdateFilterPayload.STREAM_CODEC, PacketUpdateFilter.get()::handle);
        if (name.equals("filter_tag") || name.equals("filter_nbt"))
            bind(type, UpdateFilterTagPayload.TYPE, UpdateFilterTagPayload.STREAM_CODEC, PacketUpdateFilterTag.get()::handle);
    }

    private static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> menu,
            CustomPacketPayload.Type<P> id, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            BiConsumer<P, IPayloadContext> handle) {
        bind(menu, id, codec, handle, (context, message) -> true);
    }

    private static <P extends CustomPacketPayload> void bind(MenuType<AbstractContainerMenu> menu,
            CustomPacketPayload.Type<P> id, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            BiConsumer<P, IPayloadContext> handle,
            BiPredicate<DesktopServerPayloadContext<AbstractContainerMenu>, P> matches) {
        DesktopServerApi.registerNativePayload(menu, id.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var message = DesktopPayloadCodecs.decode(context.player().registryAccess(), codec, context.data());
            if (!matches.test(context, message)) return;
            var packet = new ServerPayloadContext(context.player().connection, id.id());
            LaserActions.apply(context, message instanceof CopyPasteCardPayload, () -> handle.accept(message, packet));
        });
    }
}
