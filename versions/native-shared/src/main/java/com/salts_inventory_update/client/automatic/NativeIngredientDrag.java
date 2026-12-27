package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeLayout;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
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

    /** Placement needs the window's opt-in before an ingredient has been chosen. */
    public static boolean supportsSamples(RecipeBrowserAccess access, NativeTemplateWindow owner) {
        return access instanceof RecipeBrowserGhostTargets && optedIn(owner);
    }

    private static boolean optedIn(NativeTemplateWindow owner) {
        if (owner.template == null || owner.failed || owner.inspecting) return false;
        try {
            return owner.template.supportsGhostIngredients();
        } catch (RuntimeException | LinkageError failure) {
            DesktopDebug.warn("catalog sample support query failed: {}", failure.toString());
            return false;
        }
    }

    private static boolean live(NativeTemplateWindow owner) {
        if (!optedIn(owner) || NativeModalLayer.bounds(owner.initial.screen) != null) return false;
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

    static boolean acceptsSlot(AbstractContainerMenu menu, Slot slot, Drag drag, Target target, int left, int top) {
        if (!slot.isActive()) return false;
        if (DesktopMenuBindings.isVirtualSlot(menu, slot)) return true;
        // A live physical cell may double as a publisher's lock. Its declared
        // sample target must coincide with that entire cell in native space.
        var box = target.bounds();
        return slot.index >= 0 && slot.index < menu.slots.size() && menu.getSlot(slot.index) == slot
                && box.x() == left + slot.x && box.y() == top + slot.y && box.width() == 16 && box.height() == 16
                && drag.supportsSlotSample(target, slot);
    }

    static boolean acceptsWidget(DesktopNativeSlotGeometry geometry, DesktopNativeView view, DesktopNativeLayout layout,
                                 String region, DesktopWindowBounds bounds) {
        if (!geometry.desktopGhostWidget(bounds)) return false;
        for (var slot : view.slots())
            if (slot.active() && DesktopNativeRegion.intersects(slot.bounds(), bounds)) return false;
        for (var part : layout.regions())
            if (part.id().equals(region)) return part.interactive() && part.covers(bounds);
        return false;
    }

    /** The desktop has already selected the topmost window and tested its controls.
     * A slotless sample needs the screen's explicit agreement on the exact target.
     * A rejected physical slot never falls through to the widget path. */
    public @Nullable DesktopWindowBounds over(NativeTemplateWindow owner, DesktopWindowContext<?, ?> context,
            @Nullable Slot slot, @Nullable DesktopWindowBounds highlight, double x, double y, boolean release) {
        Drag drag = active.get(owner);
        var screen = owner.initial.screen;
        var menu = screen.getMenu();
        if (drag == null || closed || !live(owner) || context.state() != owner.initial || context.model() != menu
                || !context.visible()) return null;
        if (slot == null && !(screen instanceof DesktopNativeSlotGeometry)) return null;
        var point = owner.sourceAt(context, x, y).orElse(null);
        if (point == null) return null;
        var view = (AutomaticContainerScreenAccessor) screen;
        try {
            int left = view.salts_inventory_update$nativeLeft(), top = view.salts_inventory_update$nativeTop();
            var target = findTarget(drag.targets(), point.x() + left, point.y() + top);
            if (target == null || (slot != null && !acceptsSlot(menu, slot, drag, target, left, top))) return null;
            if (slot == null) {
                var box = target.bounds();
                var bounds = new DesktopWindowBounds(box.x() - left, box.y() - top, box.width(), box.height());
                if (!acceptsWidget((DesktopNativeSlotGeometry) screen, owner.view, owner.layout(), point.regionId(), bounds))
                    return null;
                int dx = (int) Math.round(x - point.x()) + bounds.x();
                int dy = (int) Math.round(y - point.y()) + bounds.y();
                // Both ends must still be inside the same scrolled viewport.
                if (!inside(owner, context, point.regionId(), dx, dy) || !inside(owner, context, point.regionId(),
                        dx + box.width() - 1, dy + box.height() - 1)) return null;
                highlight = new DesktopWindowBounds(dx, dy, box.width(), box.height());
            }
            if (release) NativeTemplateContexts.runNativeAction(context, activeScreen -> {
                if (activeScreen == screen) drag.accept(target);
            });
            return target.highlight() ? highlight : null;
        } catch (RuntimeException | LinkageError failure) {
            DesktopDebug.warn("catalog sample target failed: {}", failure.toString());
            close();
            return null;
        }
    }

    private static boolean inside(NativeTemplateWindow owner, DesktopWindowContext<?, ?> context, String region,
                                  int x, int y) {
        var point = owner.sourceAt(context, x, y).orElse(null);
        return point != null && point.regionId().equals(region);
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
