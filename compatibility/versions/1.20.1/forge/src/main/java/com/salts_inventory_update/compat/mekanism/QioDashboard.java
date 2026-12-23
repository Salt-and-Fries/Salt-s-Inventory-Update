package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.network.to_client.PacketQIOItemViewerGuiSync;
import mekanism.common.network.to_server.PacketQIOClearCraftingWindow;
import mekanism.common.network.to_server.PacketQIOFillCraftingWindow;
import mekanism.common.network.to_server.PacketQIOItemViewerSlotInteract;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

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
            if (menu.getFrequency() != frequency || !MachinePackets.canAccess(player, menu)) return false;
            if (menu instanceof QIODashboardContainer placed) {
                var tile = placed.getTileEntity();
                if (tile.getLevel() != player.level() || tile.isRemoved()
                        || !tile.getBlockPos().closerToCenterThan(player.position(), 8)) return false;
            } else if (!(menu instanceof PortableQIODashboardContainer portable)
                    || player.getItemInHand(portable.getHand()) != portable.getStack()) return false;
            if (frequency == null) return true;
            if (!frequency.isValid() || frequency.isRemoved()) return false;
            return frequency.isPublic() || frequency.ownerMatches(player.getUUID());
        }

        public boolean live() {
            // Hidden windows still own their grids and must see deltas before resuming.
            return !player.hasDisconnected() && menu.stillValid(player);
        }

        public void update(PacketQIOItemViewerGuiSync update) {
            QioStream.send(player, sessionId, update);
        }
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        // Forge opens the viewer with a position or held stack only. The
        // session takes over the subsequent bulk request in opened().
        DesktopServerApi.registerWindow(type, new QioDashboard());
        action(type, PacketQIOItemViewerSlotInteract.class, PacketQIOItemViewerSlotInteract::decode);
        action(type, PacketQIOClearCraftingWindow.class, PacketQIOClearCraftingWindow::decode);
        action(type, PacketQIOFillCraftingWindow.class, PacketQIOFillCraftingWindow::decode);
    }

    private static <P extends IMekanismPacket> void action(MenuType<AbstractContainerMenu> type,
            Class<P> packetType, Function<FriendlyByteBuf, P> decoder) {
        MachinePackets.bind(type, packetType, decoder, (context, packet) -> {
            var player = context.player();
            if (!(context.state() instanceof Viewer viewer) || viewer.menu() != context.menu() || !viewer.live()) return;
            DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
                var menu = viewer.menu();
                menu.setCarried(context.carriedStack());
                try {
                    MachinePackets.invoke(player, packet);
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
