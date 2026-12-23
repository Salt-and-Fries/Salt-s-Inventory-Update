package com.salts_inventory_update.compat.ae2.nativeview;

import appeng.api.stacks.AEItemKey;
import appeng.client.gui.me.common.RepoSlot;
import appeng.menu.AEBaseMenu;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopInspection;
import java.util.function.LongPredicate;
import org.jspecify.annotations.Nullable;

/** A row can be reused while the catalog updates. Resolve the native serial again at send time. */
final class ArcaneInspection {
    private ArcaneInspection() { }

    static @Nullable DesktopInspection sample(DesktopInputContext<AEBaseMenu, AEWindow.State> context,
            double x, double y, LongPredicate send) {
        var screen = context.state().content;
        if (!context.visible() || screen.getMenu() != context.model()
                || !(screen.desktopSlotAt(x, y) instanceof RepoSlot slot) || !screen.desktopSlotVisible(slot)) return null;
        var entry = slot.getEntry();
        if (entry == null || entry.getStoredAmount() <= 0 || !(entry.getWhat() instanceof AEItemKey key)) return null;
        long serial = entry.getSerial();
        return new DesktopInspection(context.sessionId(), slot.index, key.toStack(), context.windowY(), serial, () -> {
            if (!context.windowHandle().isOpen() || !context.visible() || context.state().content != screen
                    || screen.getMenu() != context.model() || screen.desktopSlotAt(x, y) != slot
                    || !screen.desktopSlotVisible(slot)) return false;
            var current = slot.getEntry();
            return current != null && current.getSerial() == serial && current.getStoredAmount() > 0
                    && key.equals(current.getWhat()) && send.test(serial);
        });
    }
}
