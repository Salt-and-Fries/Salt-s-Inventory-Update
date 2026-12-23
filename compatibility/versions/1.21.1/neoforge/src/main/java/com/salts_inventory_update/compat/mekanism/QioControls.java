package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import io.netty.buffer.ByteBuf;
import mekanism.api.security.SecurityMode;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.to_client.qio.BulkQIOData;
import mekanism.common.network.to_server.qio.PacketQIOClearCraftingWindow;
import mekanism.common.network.to_server.qio.PacketQIOFillCraftingWindow;
import mekanism.common.network.to_server.qio.PacketQIOItemViewerSlotPlace;
import mekanism.common.network.to_server.qio.PacketQIOItemViewerSlotShiftTake;
import mekanism.common.network.to_server.qio.PacketQIOItemViewerSlotTake;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

final class QioControls {
    private QioControls() {}

    static boolean canRead(ServerPlayer player, QIOFrequency frequency) {
        if (frequency.getSecurity() == SecurityMode.PUBLIC || frequency.ownerMatches(player.getUUID())) return true;
        if (frequency.getSecurity() != SecurityMode.TRUSTED) return false;
        var security = FrequencyType.SECURITY.getManager(null, SecurityMode.PUBLIC).getFrequency(frequency.getOwner());
        return security != null && security.isTrusted(player.getUUID());
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        // Keep opening data constant size. A populated network can exceed the desktop
        // opening packet limit. Its initial contents follow the menu snapshot.
        DesktopServerApi.registerOpeningData(type, (player, menu, buffer) -> {
            if (menu instanceof PortableQIODashboardContainer portable) {
                buffer.writeEnum(portable.getHand());
                ItemStack.STREAM_CODEC.encode(buffer, portable.getStack());
            } else {
                buffer.writeBlockPos(((QIODashboardContainer) menu).getTileEntity().getBlockPos());
            }
            BulkQIOData.encodeToPacket(buffer, null);
        });
        action(type, PacketQIOItemViewerSlotPlace.TYPE, PacketQIOItemViewerSlotPlace.STREAM_CODEC);
        action(type, PacketQIOItemViewerSlotTake.TYPE, PacketQIOItemViewerSlotTake.STREAM_CODEC);
        action(type, PacketQIOItemViewerSlotShiftTake.TYPE, PacketQIOItemViewerSlotShiftTake.STREAM_CODEC);
        action(type, PacketQIOClearCraftingWindow.TYPE, PacketQIOClearCraftingWindow.STREAM_CODEC);
        action(type, PacketQIOFillCraftingWindow.TYPE, PacketQIOFillCraftingWindow.STREAM_CODEC);
    }

    private static <P extends IMekanismPacket> void action(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<ByteBuf, P> codec) {
        DesktopServerApi.registerNativePayload(type, channel.id(), context -> QioDashboard.interact(context, () -> {
            var player = context.player();
            P packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            packet.handle(new ServerPayloadContext(player.connection, channel.id()));
        }));
    }
}
