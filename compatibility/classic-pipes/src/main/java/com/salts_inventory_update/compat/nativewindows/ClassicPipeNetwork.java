package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.server.desktop.DesktopServerSessionContext;
import com.salts_inventory_update.api.server.desktop.DesktopServerWindowHandler;
import com.salts_inventory_update.compat.SessionFragments;
import jagm.classicpipes.blockentity.NetworkedPipeEntity;
import jagm.classicpipes.inventory.menu.RequestMenu;
import jagm.classicpipes.util.PipeNetwork;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** The publisher refreshes only players whose vanilla menu is a request terminal.
 * Mirror its cache flushes for the specific attached desktop terminal. */
public final class ClassicPipeNetwork implements DesktopServerWindowHandler<AbstractContainerMenu, ClassicPipeNetwork.State> {
    public interface Revisions {
        long siu$pipeRevision();
    }

    static final class State {
        private PipeNetwork source;
        private long revision;

        boolean changed(PipeNetwork network) {
            long current = ((Revisions) (Object) network).siu$pipeRevision();
            if (source == network && revision == current) return false;
            source = network;
            revision = current;
            return true;
        }
    }

    private static PipeNetwork network(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        if (!(context.menu() instanceof RequestMenu menu) || !menu.stillValid(context.player())) return null;
        if (!(context.player().level().getBlockEntity(menu.getRequestPos()) instanceof NetworkedPipeEntity requester)
                || !requester.hasNetwork() || !requester.getNetwork().getPos().equals(menu.getNetworkPos())) return null;
        return requester.getNetwork();
    }

    @Override public boolean usesNativeOpening() { return true; }

    @Override public State createState(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        var state = new State();
        var network = network(context);
        // The native opening payload already contains this snapshot.
        if (network != null) state.changed(network);
        return state;
    }

    @Override public void tick(DesktopServerSessionContext<AbstractContainerMenu, State> context) {
        if (!context.visible()) return;
        var network = network(context);
        if (network == null || !context.state().changed(network)) return;
        var update = network.requestItemList(((RequestMenu) context.menu()).getRequestPos());
        var data = ClassicPipeMessages.encode(context.player(), update);
        SessionFragments.send(data, part -> ClassicPipeMessages.send(context.player(), context.sessionId(), part));
    }
}
