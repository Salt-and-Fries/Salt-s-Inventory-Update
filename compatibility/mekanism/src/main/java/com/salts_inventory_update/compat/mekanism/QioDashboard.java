package com.salts_inventory_update.compat.mekanism;

import com.salts_inventory_update.api.server.desktop.DesktopServerApi;
import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.Set;
import mekanism.common.content.qio.QIOFrequency;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.inventory.container.item.PortableQIODashboardContainer;
import mekanism.common.inventory.container.tile.QIODashboardContainer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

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
            return QioControls.canRead(player, frequency);
        }

        public boolean live() {
            // Hidden windows still own their grids and must see deltas before resuming.
            return !player.hasDisconnected() && menu.stillValid(player);
        }
    }

    static void bind(MenuType<AbstractContainerMenu> type) {
        DesktopServerApi.registerWindow(type, new QioDashboard());
        QioControls.bind(type);
    }

    static void interact(DesktopServerPayloadContext<AbstractContainerMenu> context, Runnable action) {
        var player = context.player();
        if (!context.visible() || player.isSpectator() || !(context.state() instanceof Viewer viewer)
                || viewer.menu() != context.menu() || !viewer.live()) return;
        DesktopSessions.withSessionTransition(player, context.sessionId(), () -> {
            var menu = viewer.menu();
            var previous = menu.getCarried();
            menu.setCarried(context.carriedStack());
            try {
                action.run();
                // The session owns cleanup as well as the resulting cursor.
                context.setCarriedStack(menu.getCarried());
            } catch (RuntimeException | Error failure) {
                menu.setCarried(previous);
                throw failure;
            }
        });
        context.broadcastChanges();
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
