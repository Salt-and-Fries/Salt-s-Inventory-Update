package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopWindowContext;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserAccess;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserEntry;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets.Drag;
import com.salts_inventory_update.api.client.recipebrowser.RecipeBrowserGhostTargets.Target;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.client.DesktopContainerClient;
import com.salts_inventory_update.debug.DesktopDebug;
import com.salts_inventory_update.mixin.client.AutomaticContainerScreenAccessor;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

/** A catalog press remains a click until it moves past the drag threshold.
 * Only the opted-in, already open native screens can receive the sample. */
public final class NativeIngredientDrag<W> implements AutoCloseable {
    private final W source;
    private final RecipeBrowserGhostTargets provider;
    private final RecipeBrowserEntry entry;
    private final double startX, startY;
    private final List<NativeTemplateWindow> owners;
    private final Map<NativeTemplateWindow, Drag> active = new IdentityHashMap<>();
    private boolean dragging;
    private boolean closed;

    private NativeIngredientDrag(W source, RecipeBrowserGhostTargets provider, RecipeBrowserEntry entry,
                                 double x, double y, List<NativeTemplateWindow> owners) {
        this.source = source;
        this.provider = provider;
        this.entry = entry;
        this.startX = x;
        this.startY = y;
        this.owners = owners;
    }

    public static <W> @Nullable NativeIngredientDrag<W> press(W source, RecipeBrowserAccess access,
            RecipeBrowserEntry entry, double x, double y, List<NativeTemplateWindow> candidates) {
        if (!(access instanceof RecipeBrowserGhostTargets provider) || candidates.isEmpty()) return null;
        try {
            var owners = candidates.stream().filter(NativeIngredientDrag::live)
                    .filter(owner -> provider.offersGhost(owner.initial.screen, entry)).toList();
            return owners.isEmpty() ? null : new NativeIngredientDrag<>(source, provider, entry, x, y, owners);
        } catch (RuntimeException | LinkageError failure) {
            DesktopDebug.warn("catalog sample query failed: {}", failure.toString());
            return null;
        }
    }

    private static boolean live(NativeTemplateWindow owner) {
        if (owner.template == null || owner.failed || owner.inspecting || !owner.template.supportsGhostIngredients()
                || NativeModalLayer.bounds(owner.initial.screen) != null) return false;
        var menu = owner.initial.screen.getMenu();
        return DesktopContainerClient.hostedMenu(menu.containerId) == menu && menu.getCarried().isEmpty();
    }

    public W source() { return source; }
    public RecipeBrowserEntry entry() { return entry; }
    public boolean dragging() { return dragging; }
    public boolean current(RecipeBrowserAccess access) {
        return !closed && provider == access && provider.isAvailable() && owners.stream().allMatch(NativeIngredientDrag::live);
    }

    static boolean beyondClick(double dx, double dy) {
        return dx * dx + dy * dy > 16;
    }

    public void move(double x, double y) {
        if (closed || dragging || !beyondClick(x - startX, y - startY)) return;
        dragging = true;
        try {
            for (var owner : owners) {
                if (!live(owner)) continue;
                provider.beginGhost(owner.initial.screen, entry).ifPresent(drag -> active.put(owner, drag));
            }
        } catch (RuntimeException | LinkageError failure) {
            DesktopDebug.warn("catalog sample drag failed: {}", failure.toString());
            close();
        }
    }

    static @Nullable Target findTarget(List<Target> targets, double x, double y) {
        for (var target : targets) if (DesktopNativeRegion.contains(target.bounds(), x, y)) return target;
        return null;
    }

    /** The host has already selected the topmost non-occluded slot at this pointer.
     * Intersect its clipped native projection with the provider's current destination. */
    public boolean over(NativeTemplateWindow owner, DesktopWindowContext<?, ?> context, AbstractContainerMenu menu,
                        Slot slot, double x, double y, boolean release) {
        Drag drag = active.get(owner);
        if (drag == null || closed || !live(owner) || context.state() != owner.initial
                || context.model() != menu || menu != owner.initial.screen.getMenu() || !slot.isActive()
                || !DesktopMenuBindings.isVirtualSlot(menu, slot)) return false;
        var point = owner.sourceAt(context, x, y).orElse(null);
        if (point == null) return false;
        var view = (AutomaticContainerScreenAccessor) owner.initial.screen;
        try {
            var target = findTarget(drag.targets(), point.x() + view.salts_inventory_update$nativeLeft(),
                    point.y() + view.salts_inventory_update$nativeTop());
            if (target == null) return false;
            if (release) NativeTemplateContexts.runNativeAction(context, screen -> {
                if (screen == owner.initial.screen) drag.accept(target);
            });
            return target.highlight();
        } catch (RuntimeException | LinkageError failure) {
            DesktopDebug.warn("catalog sample target failed: {}", failure.toString());
            close();
            return false;
        }
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        for (var drag : active.values()) {
            try {
                drag.close();
            } catch (RuntimeException | LinkageError failure) {
                DesktopDebug.warn("catalog sample cleanup failed: {}", failure.toString());
            }
        }
        active.clear();
    }
}
