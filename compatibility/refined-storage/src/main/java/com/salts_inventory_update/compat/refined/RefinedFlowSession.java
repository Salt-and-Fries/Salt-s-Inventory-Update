package com.salts_inventory_update.compat.refined;

import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.ultramega.refinedflowanalytics.network.MenuStateUpdateMessage;
import java.util.function.Consumer;

/** Implemented by the client Flow Grid menu. Its own screen, not the desktop
 * or another open grid, must receive each response. */
public interface RefinedFlowSession {
    void siu$attachFlow(Consumer<MenuStateUpdateMessage> receiver);
    void siu$receiveFlow(MenuStateUpdateMessage packet);
    void siu$flushFlow(DesktopInputContext<?, ?> context);
}
