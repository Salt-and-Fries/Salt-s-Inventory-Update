package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import com.salts_inventory_update.client.DesktopContainerClient;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** Send a final native edit after earlier gestures settle and before the close packet. */
public final class NativeCloseAction {
    private final DesktopWindowContext<?, ?> owner;
    private final AbstractContainerMenu menu;
    private final Runnable edit;
    private final Runnable close;
    private boolean finished;

    private NativeCloseAction(DesktopWindowContext<?, ?> owner, AbstractContainerMenu menu, Runnable edit, Runnable close) {
        this.owner = owner;
        this.menu = menu;
        this.edit = edit;
        this.close = close;
    }

    @SuppressWarnings("unchecked")
    public static @Nullable NativeCloseAction prepare(
            NativeTemplateWindow window, DesktopWindowContext<?, ?> owner, Runnable close) {
        if (window.failed || window.template == null || NativeTemplateContexts.inputFrame(owner) == null) return null;
        try {
            var menu = (AbstractContainerMenu) owner.model();
            var edit = window.template.userCloseAction(menu);
            return edit == null ? null : new NativeCloseAction(owner, menu, edit, close);
        } catch (RuntimeException failure) {
            report(owner, "Could not prepare native close action", failure);
            return null;
        }
    }

    /** True once the request is either dispatched or no longer valid. */
    public boolean finishIfReady() {
        if (finished) return true;
        if (AutomaticNativeScope.current() != null || DesktopContainerClient.awaitingMutationAck()) return false;
        finished = true;
        if (owner.model() != menu) return true;
        var frame = NativeTemplateContexts.inputFrame(owner);
        if (frame == null) return true;
        try {
            if (DesktopContainerClient.canDispatchOptimisticMutationNow()) {
                NativeTemplateContexts.invokeAction(frame, screen -> edit.run());
            } else {
                report(owner, "Native close action cancelled because the mutation queue is blocked", null);
            }
        } catch (RuntimeException failure) {
            report(owner, "Could not apply native close action", failure);
        }
        close.run();
        return true;
    }

    private static void report(DesktopWindowContext<?, ?> owner, String message, @Nullable RuntimeException error) {
        DesktopDiagnostics.report(DesktopDiagnostics.Level.WARNING, owner.model().getClass().getName(),
                "user-close", message, error);
    }
}
