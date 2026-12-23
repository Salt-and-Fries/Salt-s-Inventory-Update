package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.desktop.DesktopPayloadCodecs;
import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import io.netty.buffer.ByteBuf;
import java.util.Set;
import mekanism.api.security.SecurityMode;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import mekanism.common.lib.frequency.FrequencyType;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.to_client.qio.BulkQIOData;
import mekanism.common.network.to_client.qio.PacketUpdateItemViewer;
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

/** A QIO subscription belongs to a single live menu, even with several dashboards on one frequency. */
public final class QioDashboard implements DesktopServerWindowHandler<AbstractContainerMenu, QioDashboard.Viewer> {
    public interface Listeners {
        Set<Viewer> siu$viewers();
    }

    public interface Subscription {
        void siu$bind(Viewer viewer);
    }

    public record Viewer(ServerPlayer player, int sessionId, QIOItemViewerContainer menu, QIOFrequency frequency) {
        public boolean valid() {
            if (menu.getFrequency() != frequency || !menu.canPlayerAccess(player)) return false;
            if (menu instanceof QIODashboardContainer placed) {
                var tile = placed.getTileEntity();
                if (tile.getLevel() != player.level() || tile.isRemoved()
                        || !tile.getBlockPos().closerToCenterThan(player.position(), 8)) return false;
            } else if (!(menu instanceof PortableQIODashboardContainer portable)
                    || player.getItemInHand(portable.getHand()) != portable.getStack()) return false;
            if (frequency == null) return true;
            if (!frequency.isValid() || frequency.isRemoved()) return false;
            if (frequency.getSecurity() == SecurityMode.PUBLIC || frequency.ownerMatches(player.getUUID())) return true;
            if (frequency.getSecurity() != SecurityMode.TRUSTED) return false;
            var security = FrequencyType.SECURITY.getManager(null, SecurityMode.PUBLIC).getFrequency(frequency.getOwner());
            return security != null && security.isTrusted(player.getUUID());
        }

        public boolean live() {
            // Hidden windows still own their grids and must see deltas before resuming.
            return !player.hasDisconnected() && menu.stillValid(player);
        }

        public void update(PacketUpdateItemViewer update) {
            QioStream.send(player, sessionId, update);
        }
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
        DesktopServerApi.registerWindow(type, new QioDashboard());
        action(type, PacketQIOItemViewerSlotPlace.TYPE, PacketQIOItemViewerSlotPlace.STREAM_CODEC);
        action(type, PacketQIOItemViewerSlotTake.TYPE, PacketQIOItemViewerSlotTake.STREAM_CODEC);
        action(type, PacketQIOItemViewerSlotShiftTake.TYPE, PacketQIOItemViewerSlotShiftTake.STREAM_CODEC);
        action(type, PacketQIOClearCraftingWindow.TYPE, PacketQIOClearCraftingWindow.STREAM_CODEC);
        action(type, PacketQIOFillCraftingWindow.TYPE, PacketQIOFillCraftingWindow.STREAM_CODEC);
    }

    private static <P extends IMekanismPacket> void action(MenuType<AbstractContainerMenu> type,
            CustomPacketPayload.Type<P> channel, StreamCodec<ByteBuf, P> codec) {
        DesktopServerApi.registerNativePayload(type, channel.id(), context -> {
            var player = context.player();
            if (!context.visible() || player.isSpectator() || !(context.state() instanceof Viewer viewer)
                    || viewer.menu() != context.menu() || !viewer.live()) return;
            P packet = DesktopPayloadCodecs.decode(player.registryAccess(), codec, context.data());
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                var menu = viewer.menu();
                menu.setCarried(context.carriedStack());
                try {
                    packet.handle(new ServerPayloadContext(player.connection, channel.id()));
                    context.setCarriedStack(menu.getCarried());
                } finally {
                    menu.setCarried(ItemStack.EMPTY);
                }
            });
            context.broadcastChanges();
        });
    }

    @Override public boolean supports(ServerPlayer player, AbstractContainerMenu menu) {
        return menu instanceof QIOItemViewerContainer dashboard && dashboard.stillValid(player)
                && new Viewer(player, -1, dashboard, dashboard.getFrequency()).valid();
    }

    @Override public boolean usesNativePlayerInventoryQuickMove(AbstractContainerMenu menu) { return true; }

    @Override public Viewer createState(DesktopServerSessionContext<AbstractContainerMenu, Viewer> context) {
        var menu = (QIOItemViewerContainer) context.menu();
        var viewer = new Viewer(context.player(), context.sessionId(), menu, menu.getFrequency());
        ((Subscription) menu).siu$bind(viewer);
        return viewer;
    }

    @Override public void opened(DesktopServerSessionContext<AbstractContainerMenu, Viewer> context) {
        var viewer = context.state();
        var frequency = viewer.frequency();
        if (frequency == null) return;
        // The publisher tracks one vanilla menu per player and evicts detached
        // viewers on its next tick. Move just this menu to the session set.
        frequency.closeItemViewer(context.player());
        ((Listeners) frequency).siu$viewers().add(viewer);
        QioStream.initial(viewer);
    }

    @Override public void closed(DesktopServerSessionContext<AbstractContainerMenu, Viewer> context) {
        var viewer = context.state();
        if (viewer == null) return;
        ((Subscription) viewer.menu()).siu$bind(null);
        if (viewer.frequency() instanceof Listeners listeners) listeners.siu$viewers().remove(viewer);
    }
}
