package com.salts_inventory_update.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.content.menu.BlockMenu;
import com.leclowndu93150.thaumaturge.content.golem.logistics.MenuGolemLogistics;
import com.leclowndu93150.thaumaturge.network.ServerboundDeconCollectPayload;
import com.leclowndu93150.thaumaturge.network.ServerboundGolemPressPayload;
import com.leclowndu93150.thaumaturge.network.ServerboundLogisticsRequestPayload;
import com.leclowndu93150.thaumaturge.network.ServerboundLogisticsSearchPayload;
import com.leclowndu93150.thaumaturge.network.ServerboundTableCombinePayload;
import com.leclowndu93150.thaumaturge.network.ServerboundTableDuplicatePayload;
import com.leclowndu93150.thaumaturge.network.ServerboundTablePlaceAspectPayload;
import com.leclowndu93150.thaumaturge.network.ServerboundThaumatoriumTogglePayload;
import com.leclowndu93150.thaumaturge.registry.TTMenus;
import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

/** Route the publisher's block and bell actions through their owning desktop sessions. */
final class ThaumActions {
    private ThaumActions() {}

    static void bind() {
        logistics(ServerboundLogisticsSearchPayload.TYPE, ServerboundLogisticsSearchPayload.STREAM_CODEC,
                (menu, message) -> menu.setSearchText(message.text()));
        logistics(ServerboundLogisticsRequestPayload.TYPE, ServerboundLogisticsRequestPayload.STREAM_CODEC,
                (menu, message) -> menu.request(message.stack(), message.amount()));
        route(TTMenus.DECONSTRUCTION_TABLE.get(), ServerboundDeconCollectPayload.TYPE,
                ServerboundDeconCollectPayload.STREAM_CODEC, ServerboundDeconCollectPayload::pos,
                ServerboundDeconCollectPayload::handle);
        route(TTMenus.GOLEM_BUILDER.get(), ServerboundGolemPressPayload.TYPE,
                ServerboundGolemPressPayload.STREAM_CODEC, ServerboundGolemPressPayload::pos,
                ServerboundGolemPressPayload::handle);
        route(TTMenus.THAUMATORIUM.get(), ServerboundThaumatoriumTogglePayload.TYPE,
                ServerboundThaumatoriumTogglePayload.STREAM_CODEC, ServerboundThaumatoriumTogglePayload::pos,
                ServerboundThaumatoriumTogglePayload::handle);
        var research = TTMenus.RESEARCH_TABLE.get();
        route(research, ServerboundTableCombinePayload.TYPE, ServerboundTableCombinePayload.STREAM_CODEC,
                ServerboundTableCombinePayload::pos, ServerboundTableCombinePayload::handle);
        route(research, ServerboundTableDuplicatePayload.TYPE, ServerboundTableDuplicatePayload.STREAM_CODEC,
                ServerboundTableDuplicatePayload::pos, ServerboundTableDuplicatePayload::handle);
        route(research, ServerboundTablePlaceAspectPayload.TYPE, ServerboundTablePlaceAspectPayload.STREAM_CODEC,
                ServerboundTablePlaceAspectPayload::pos, ServerboundTablePlaceAspectPayload::handle);
    }

    private static <P extends CustomPacketPayload> void logistics(CustomPacketPayload.Type<P> channel,
            StreamCodec<RegistryFriendlyByteBuf, P> codec, BiConsumer<MenuGolemLogistics, P> action) {
        DesktopServerApi.registerNativePayload(TTMenus.GOLEM_LOGISTICS.get(), channel.id(),
                (DesktopServerPayloadHandler.Ordered<MenuGolemLogistics>) context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !menu.stillValid(player)) {
                context.reject("Unavailable Golem Logistics window");
                return;
            }
            // Upstream's packet handler finds the menu through player.containerMenu.
            // Use the authenticated recipient directly. Its request method checks
            // components and limits the amount to the stock visible to this owner.
            action.accept(menu, DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data()));
            context.broadcastChanges();
        });
    }

    private static <M extends AbstractContainerMenu, P extends CustomPacketPayload> void route(MenuType<M> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<RegistryFriendlyByteBuf, P> codec,
            Function<P, BlockPos> position, IPayloadHandler<P> handler) {
        DesktopServerApi.registerNativePayload(type, channel.id(), (DesktopServerPayloadHandler.Ordered<M>) context -> {
            var player = context.player();
            var menu = context.menu();
            if (!context.visible() || player.isSpectator() || !(menu instanceof BlockMenu<?> source)) {
                context.reject("Unavailable Thaumaturge window");
                return;
            }
            var request = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            var block = source.blockEntity();
            var pos = position.apply(request);
            if (block == null || block.isRemoved() || block.getLevel() != player.level()
                    || !block.getBlockPos().equals(pos) || !player.level().hasChunkAt(pos)
                    || player.level().getBlockEntity(pos) != block || !menu.stillValid(player)) {
                context.reject("Invalid Thaumaturge block owner");
                return;
            }
            DesktopSessions.withSessionTransition(player, context.sessionId(), () ->
                    handler.handle(request, new ServerPayloadContext(player.connection, channel.id())));
            context.broadcastChanges();
        });
    }
}
