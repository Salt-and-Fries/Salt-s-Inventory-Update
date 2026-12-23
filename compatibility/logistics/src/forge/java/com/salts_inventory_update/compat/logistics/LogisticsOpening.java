package com.salts_inventory_update.compat.logistics;

import me.almana.logisticsnetworks.client.screen.ClipboardScreen;
import me.almana.logisticsnetworks.client.screen.FilterScreen;
import me.almana.logisticsnetworks.data.NodeClipboardConfig;
import me.almana.logisticsnetworks.network.SyncClipboardPayload;
import me.almana.logisticsnetworks.network.SyncOpenFilterPayload;
import net.minecraft.client.gui.screens.Screen;

final class LogisticsOpening {
    private LogisticsOpening() {}

    static void apply(Screen screen, Object update) {
        if (screen instanceof FilterScreen filter && update instanceof SyncOpenFilterPayload p
                && p.containerId() == filter.getMenu().containerId && filter.getMenu().isBoundFilter()) {
            filter.getMenu().applySyncedFilter(p.filter());
        } else if (screen instanceof ClipboardScreen clipboard && update instanceof SyncClipboardPayload p) {
            var config = NodeClipboardConfig.load(LogisticsWire.nbt(p.clipboardBytes()), null);
            if (config != null) {
                clipboard.getMenu().setClipboard(config);
                clipboard.requestChannelNames();
            }
        }
    }
}
