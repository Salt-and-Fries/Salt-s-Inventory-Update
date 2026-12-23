package com.salts_inventory_update.compat.logistics;

import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopSessions;
import java.util.Objects;
import java.util.UUID;
import me.almana.logisticsnetworks.data.NetworkRegistry;
import me.almana.logisticsnetworks.entity.LogisticsNodeEntity;
import me.almana.logisticsnetworks.menu.ClipboardMenu;
import me.almana.logisticsnetworks.menu.NodeMenu;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The upstream broadcasts enumerate vanilla menus only. Observe the same
 * invalidations per entity and per network, without keeping a player list. */
public final class LogisticsState {
    public interface Revisions {
        long siu$logisticsRevision(int index);
        void siu$logisticsChanged(int index);
    }

    private boolean opened;
    private UUID networkId;
    private Revisions network;
    private long labels;
    private long[] channels;

    void tick(DesktopServerSessionContext<AbstractContainerMenu, LogisticsState> context) {
        if (!context.visible()) return;
        var player = context.player();
        var menu = context.menu();
        int session = context.sessionId();
        boolean first = !opened;
        opened = true;
        if (first) LogisticsWire.deferred(player, session, menu);
        if (menu instanceof ClipboardMenu clipboard) {
            if (first) DesktopSessions.withSessionTransition(player, session, () -> {
                NodeMenu.sendAvailableNetworkListToClient(player);
                UUID id = clipboard.getClipboard().getNetworkId();
                if (id != null) LogisticsWire.request(player, id, true);
            });
        } else if (menu instanceof NodeMenu editor && editor.getNode() != null) {
            var node = editor.getNode();
            if (first || !Objects.equals(networkId, node.getNetworkId())) {
                networkId = node.getNetworkId();
                network = networkId == null ? null
                        : (Revisions) (Object) NetworkRegistry.get((ServerLevel) player.level()).getNetwork(networkId);
                first = true;
            }
            if (first || network != null && labels != network.siu$logisticsRevision(0)) {
                if (network != null) labels = network.siu$logisticsRevision(0);
                DesktopSessions.withSessionTransition(player, session, () -> {
                    editor.sendNetworkListToClient(player);
                    if (networkId != null) LogisticsWire.request(player, networkId, false);
                });
            }
            boolean initial = channels == null;
            if (initial) channels = new long[LogisticsNodeEntity.CHANNEL_COUNT];
            var source = (Revisions) (Object) node;
            for (int i = 0; i < channels.length; i++) {
                long revision = source.siu$logisticsRevision(i);
                if (!initial && channels[i] != revision)
                    LogisticsUpdates.send(player, session, LogisticsWire.channel(node, i));
                channels[i] = revision;
            }
        }
    }
}
