package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadHandler;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.geforcemods.securitycraft.network.server.SetGhostSlot;
import net.geforcemods.securitycraft.network.server.SetKeycardUses;
import net.geforcemods.securitycraft.network.server.SyncKeycardSettings;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class DeviceMessages {
    private DeviceMessages() {}

    static void scanner(MenuType<AbstractContainerMenu> type) {
        var id = SetGhostSlot.TYPE.id();
        DesktopServerApi.registerNativePayload(type, id,
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var sample = DesktopPayloadCodecs.decode(player.registryAccess(), SetGhostSlot.STREAM_CODEC, context.data());
            if (sample.stack().isEmpty()) {
                context.reject("Expected a scanner sample");
                return;
            }
            SecurityCraftMenus.scanner(context, sample.slotIndex(), () ->
                    new SetGhostSlot(sample.slotIndex(), sample.stack().copyWithCount(1))
                            .handle(new ServerPayloadContext(player.connection, id)));
        });
    }

    static void reader(MenuType<AbstractContainerMenu> type) {
        register(type, SetKeycardUses.TYPE, SetKeycardUses.STREAM_CODEC, SetKeycardUses::pos, SetKeycardUses::handle);
        register(type, SyncKeycardSettings.TYPE, SyncKeycardSettings.STREAM_CODEC,
                SyncKeycardSettings::pos, SyncKeycardSettings::handle);
    }

    private static <P extends CustomPacketPayload> void register(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> id, StreamCodec<? super RegistryFriendlyByteBuf, P> codec,
            Function<P, BlockPos> position, BiConsumer<P, IPayloadContext> handler) {
        DesktopServerApi.registerNativePayload(type, id.id(),
                (DesktopServerPayloadHandler.Ordered<AbstractContainerMenu>) context -> {
            var player = context.player();
            var message = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            SecurityCraftMenus.reader(context, position.apply(message), () ->
                    handler.accept(message, new ServerPayloadContext(player.connection, id.id())));
        });
    }
}
