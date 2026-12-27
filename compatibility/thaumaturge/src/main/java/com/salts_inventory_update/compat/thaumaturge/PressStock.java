package com.salts_inventory_update.compat.thaumaturge;

import com.leclowndu93150.thaumaturge.network.ServerboundGolemPressPayload;
import com.salts_inventory_update.api.client.desktop.DesktopInputContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeTemplate.NativeScope;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Client-thread only. The press asks for stock during init, before the
 * authenticated session is available to the native input bridge. */
public final class PressStock {
    private static PressStock current;
    private AbstractContainerMenu owner;
    private ServerboundGolemPressPayload pending;

    NativeScope enter(AbstractContainerMenu menu) {
        if (current == this) return null;
        var previous = current;
        owner = menu;
        current = this;
        return () -> current = previous;
    }

    public static boolean defer(AbstractContainerMenu menu, ServerboundGolemPressPayload query) {
        if (current == null || current.owner != menu || query.craft()) return false;
        // A resize or another selection supersedes the previous read-only
        // request. The publisher's reply has no selection identifier.
        current.pending = query;
        return true;
    }

    void flush(DesktopWindowContext<?, ?> context) {
        if (pending != null && context.model() == owner && context.visible()
                && context instanceof DesktopInputContext<?, ?> input
                && input.sendPayload(pending.type().id(), pending, ServerboundGolemPressPayload.STREAM_CODEC)) {
            pending = null;
        }
    }
}
