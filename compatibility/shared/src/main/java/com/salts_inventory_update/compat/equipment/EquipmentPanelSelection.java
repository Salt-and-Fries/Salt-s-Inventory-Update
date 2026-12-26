package com.salts_inventory_update.compat.equipment;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;
import com.salts_inventory_update.api.client.desktop.DesktopClientApi;
import com.salts_inventory_update.api.client.desktop.DesktopWindowHandle;
import com.salts_inventory_update.api.client.desktop.DesktopWorkspaceWindow;

/** One selected equipment view per Character, including requests still in flight. */
public final class EquipmentPanelSelection<P> {
    public enum Kind { CURIOS, ACCESSORIES }
    public static final EquipmentPanelSelection<DesktopWindowHandle> DESKTOP =
        new EquipmentPanelSelection<>(DesktopWindowHandle::isOpen, DesktopWindowHandle::close);
    private static final long RETRY_NANOS = 2_000_000_000L;
    private final Map<UUID, Selection<P>> selections = new HashMap<>();
    private final Predicate<P> isOpen;
    private final Consumer<P> close;

    public EquipmentPanelSelection(Predicate<P> isOpen, Consumer<P> close) {
        this.isOpen = isOpen;
        this.close = close;
    }

    /** A world shortcut resumes a dismissed workspace before selecting its equipment view. */
    public static boolean openFromNative(Kind kind, Consumer<DesktopWindowHandle> toggle) {
        var workspace = DesktopClientApi.currentWorkspace().orElse(null);
        boolean opening = workspace == null || !workspace.isNativeScreenActive();
        if (opening) {
            DesktopClientApi.openPlayerWorkspace();
            workspace = DesktopClientApi.currentWorkspace().orElse(null);
            if (workspace == null) return false;
        }
        var owner = workspace.ensureWindow(DesktopWorkspaceWindow.Kind.CHARACTER);
        // The retained panel is already visible again. Toggling it would close that session.
        if (!opening || !DESKTOP.selected(owner.instanceId(), kind)) toggle.accept(owner);
        return true;
    }

    boolean selected(UUID owner, Kind kind) {
        Selection<P> current = selections.get(owner);
        return current != null && current.kind == kind && current.panel != null && isOpen.test(current.panel);
    }

    /** Returns true only when the caller should send a new menu-open request. */
    public boolean request(UUID owner, Kind kind, long now) {
        Selection<P> previous = selections.get(owner);
        if (previous != null && previous.kind == kind) {
            if (previous.panel != null && isOpen.test(previous.panel)) {
                close(owner, kind);
                return false;
            }
            if (previous.pending && now - previous.requestedAt < RETRY_NANOS) return false;
        }
        // Select first: closing the old window can synchronously call closed().
        selections.put(owner, new Selection<>(kind, now));
        if (previous != null && previous.panel != null && isOpen.test(previous.panel)) close.accept(previous.panel);
        return true;
    }

    /** A delayed response must never replace the view selected more recently. */
    public boolean accept(UUID owner, Kind kind, P panel) {
        Selection<P> selection = selections.get(owner);
        if (selection == null || selection.kind != kind) return false;
        P previous = selection.panel;
        selection.pending = false;
        selection.panel = panel;
        if (previous != null && previous != panel && isOpen.test(previous)) close.accept(previous);
        return true;
    }

    public void closed(UUID owner, Kind kind, P panel) {
        Selection<P> selection = selections.get(owner);
        // A topology change closes the old session before opening the replacement. Release
        // its handle immediately, keeping the selected kind until the owner closes or switches.
        if (selection != null && selection.kind == kind && selection.panel == panel) selection.panel = null;
    }

    public void close(UUID owner, Kind kind) {
        Selection<P> selection = selections.get(owner);
        if (selection != null && selection.kind == kind) close(owner);
    }

    /** A different Character subview takes over, including while an open response is in flight. */
    public void close(UUID owner) {
        Selection<P> selection = selections.remove(owner);
        if (selection != null && selection.panel != null && isOpen.test(selection.panel)) close.accept(selection.panel);
    }

    public void clear() { selections.clear(); }

    private static final class Selection<P> {
        final Kind kind;
        final long requestedAt;
        boolean pending = true;
        P panel;
        Selection(Kind kind, long requestedAt) { this.kind = kind; this.requestedAt = requestedAt; }
    }
}
