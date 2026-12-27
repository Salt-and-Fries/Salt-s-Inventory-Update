package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.ultramega.refinedflowanalytics.network.MenuStateUpdateMessage;

/** Implemented by the client Flow Grid menu. Its own screen, not the desktop
 * or another open grid, must receive each response. */
public interface RefinedFlowSession {
    interface Receiver {
        void siu$flowUpdate(MenuStateUpdateMessage packet);
        boolean siu$flowDetails();
    }

    void siu$attachFlow(Receiver receiver);
    boolean siu$showingFlowDetails();
    void siu$receiveFlow(MenuStateUpdateMessage packet);
    void siu$flushFlow(DesktopInputContext<?, ?> context);
}
