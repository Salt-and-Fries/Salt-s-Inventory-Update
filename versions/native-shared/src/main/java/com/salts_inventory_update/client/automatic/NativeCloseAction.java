package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.integration.DesktopDiagnostics;
import com.salts_inventory_update.client.DesktopContainerClient;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/** An opt-in native edit has to precede, rather than queue behind, the close packet. */
public final class NativeCloseAction {
    private final DesktopWindowContext<?, ?> owner;
    private final Runnable edit;
    private final Runnable close;

    private NativeCloseAction(DesktopWindowContext<?, ?> owner, Runnable edit, Runnable close) {
        this.owner = owner;
        this.edit = edit;
        this.close = close;
    }

    @SuppressWarnings("unchecked")
    public static @Nullable NativeCloseAction prepare(
            NativeTemplateWindow window, DesktopWindowContext<?, ?> owner, Runnable close) {
        if (window.failed || window.template == null || NativeTemplateContexts.inputFrame(owner) == null) return null;
        try {
            var edit = window.template.userCloseAction((AbstractContainerMenu) owner.model());
            return edit == null ? null : new NativeCloseAction(owner, edit, close);
        } catch (RuntimeException failure) {
            report(owner, "Could not prepare native close action", failure);
            return null;
        }
    }

    /** True once the request is either dispatched or no longer valid. */
    public boolean finishIfReady() {
        if (AutomaticNativeScope.current() != null || DesktopContainerClient.awaitingMutationAck()) return false;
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
