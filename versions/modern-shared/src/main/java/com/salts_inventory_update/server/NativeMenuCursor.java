package com.salts_inventory_update.server;

import com.salts_inventory_update.api.server.desktop.DesktopServerPayloadContext;
import net.minecraft.world.item.ItemStack;

/** A native packet may call broadcastChanges while its result lives only on the menu. */
final class NativeMenuCursor {
    private NativeMenuCursor() {}

    static void apply(DesktopServerPayloadContext<?> context, Runnable receiver) {
        var menu = context.menu();
        var carried = context.carriedStack();
        var previous = menu.getCarried();
        ItemStack result;
        try {
            menu.setCarried(carried);
            DesktopContainerSessions.withCursorMutation(menu, receiver);
            result = menu.getCarried();
        } finally {
            menu.setCarried(previous);
        }
        // A failed callback leaves the player cursor untouched. The context
        // revalidates ownership before writing and queues a single final sync.
        context.setCarriedStack(result);
        context.broadcastChanges();
    }
}
