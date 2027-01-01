package com.salts_inventory_update.api.client.desktop;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;

/**
 * A single exterior part in window-local GUI pixels. Keep the full bounds for placement.
 * Use {@link #visibleRegion} for pointer ownership and {@link #render} for the same
 * portion of the original artwork. A retracted rim reveals the owner on hover and
 * is never a live slot. Pass false for a part that must remain usable at all times.
 */
public record DesktopWindowExtension(Edge edge, DesktopWindowBounds bounds, boolean canRetract) {
    public static final int PEEK = 4;
    // The Salt frame uses a five-pixel nine-slice border with transparent corners.
    private static final int FRAME_OVERLAP = 5;
    private static final int HANDLE_SIZE = PEEK + FRAME_OVERLAP;
    private static final ResourceLocation HANDLE = ResourceLocation.fromNamespaceAndPath(
        "salts_inventory_update", "textures/gui/window_tab_handle.png");
    public enum Edge { LEFT, RIGHT, TOP, BOTTOM }

    public DesktopWindowExtension {
        Objects.requireNonNull(edge);
        Objects.requireNonNull(bounds);
    }

    public boolean retracted(DesktopWindowContext<?, ?> context) {
        return canRetract && context.extensionsRetracted();
    }

    /**
     * Resolve the supporting edge from a window-local rectangle. Allow the tab's
     * connector to overlap the border, but never classify interior controls as tabs.
     * A diagonal rectangle has no join with the frame.
     */
    public static @Nullable Edge supportingEdge(int width, int height, int x, int y, int w, int h) {
        if (w <= 0 || h <= 0) return null;
        long right = (long) x + w, bottom = (long) y + h;
        if (bottom > 0 && y < height) {
            if (x < 0 && right <= FRAME_OVERLAP) return Edge.LEFT;
            if (right > width && x >= width - FRAME_OVERLAP) return Edge.RIGHT;
        }
        if (right > 0 && x < width) {
            if (y < 0 && bottom <= FRAME_OVERLAP) return Edge.TOP;
            if (bottom > height && y >= height - FRAME_OVERLAP) return Edge.BOTTOM;
        }
        return null;
    }

    /** Reserve the same footprint when folded, without invisible click targets or controller stops. */
    public static DesktopWindowRegion placementOnly(DesktopWindowRegion full) {
        return new DesktopWindowRegion(full.x(), full.y(), full.width(), full.height(),
            false, false, full.constrainsWindow(), DesktopHitRole.NONE);
    }

    private boolean vertical() { return edge == Edge.LEFT || edge == Edge.RIGHT; }
    private int start() { return vertical() ? bounds.y() : bounds.x(); }
    private int length() { return vertical() ? bounds.height() : bounds.width(); }

    /** One shared layout for drawing and hit testing. A group has only one visible handle. */
    public record Fold(DesktopWindowExtension part, DesktopWindowRegion region, boolean handle) {
        private int start() { return part.vertical() ? region.y() : region.x(); }
        private int length() { return part.vertical() ? region.height() : region.width(); }

        public void addRim(List<DesktopWindowRegion> regions) {
            if (region.visual()) regions.add(region.transientRegion());
        }

        public void render(DesktopRenderContext<?, ?> context, Runnable draw) {
            if (!region.visual()) return;
            if (!part.retracted(context)) draw.run();
            else if (handle) part.paintHandle(context, region);
            else part.paintRim(context, region, draw);
        }
    }

    private Fold rim(DesktopWindowContext<?, ?> c, int start, int length, boolean handle) {
        int depth = handle ? PEEK : Math.min(PEEK, vertical() ? bounds.width() : bounds.height());
        var region = switch (edge) {
            case LEFT -> DesktopWindowRegion.visualAndInteractive(-depth, start, depth, length);
            case RIGHT -> DesktopWindowRegion.visualAndInteractive(c.windowWidth(), start, depth, length);
            case TOP -> DesktopWindowRegion.visualAndInteractive(start, -depth, length, depth);
            case BOTTOM -> DesktopWindowRegion.visualAndInteractive(start, c.windowHeight(), length, depth);
        };
        return new Fold(this, region, handle);
    }

    private Fold handle(DesktopWindowContext<?, ?> c, int from, int to) {
        int limit = vertical() ? c.windowHeight() : c.windowWidth();
        int size = Math.min(limit, HANDLE_SIZE);
        int origin = Math.max(0, Math.min(limit - size, from + (to - from - size) / 2));
        return rim(c, origin, size, true);
    }

    private Fold fold(DesktopWindowContext<?, ?> c) {
        if (!retracted(c)) return new Fold(this, DesktopWindowRegion.visualAndInteractive(
            bounds.x(), bounds.y(), bounds.width(), bounds.height()), false);
        int limit = vertical() ? c.windowHeight() : c.windowWidth();
        int from = Math.clamp(start(), 0, limit), to = Math.clamp(start() + length(), 0, limit);
        if (to - from < length() && to - from < 2 * FRAME_OVERLAP) return handle(c, from, to);
        return rim(c, from, to - from, false);
    }

    /** Resolve all parts of a window together. Keep every key for masking the original input. */
    public static <K> Map<K, Fold> layout(DesktopWindowContext<?, ?> c, Map<K, DesktopWindowExtension> parts) {
        if (parts.isEmpty()) return Map.of();
        var result = new LinkedHashMap<K, Fold>();
        parts.forEach((key, part) -> result.put(key, part.fold(c)));
        if (!c.extensionsRetracted() || parts.size() < 2) return result;
        var keys = new ArrayList<>(parts.keySet());
        keys.removeIf(key -> !parts.get(key).canRetract());
        keys.sort(Comparator.<K, Edge>comparing(key -> parts.get(key).edge())
            .thenComparingInt(key -> result.get(key).start()));
        for (int i = 0; i < keys.size();) {
            K key = keys.get(i++);
            var first = result.get(key);
            int end = first.start() + first.length();
            int next = i;
            while (i < keys.size()) {
                var other = result.get(keys.get(i));
                if (other.part.edge != first.part.edge || other.start() >= end) break;
                end = Math.max(end, other.start() + other.length());
                result.put(keys.get(i++), new Fold(other.part, placementOnly(other.region), false));
            }
            if (i > next) result.put(key, first.part.handle(c, first.start(), end));
        }
        return result;
    }

    public DesktopWindowRegion visibleRegion(DesktopWindowContext<?, ?> context) {
        return fold(context).region();
    }

    /** Draw artwork behind the frame. A trimmed rim draws two disjoint slices at native scale. */
    public void render(DesktopRenderContext<?, ?> context, Runnable draw) {
        fold(context).render(context, draw);
    }

    private void paintHandle(DesktopRenderContext<?, ?> c, DesktopWindowRegion r) {
        int x = c.windowX() + r.x() - (edge == Edge.RIGHT ? FRAME_OVERLAP : 0);
        int y = c.windowY() + r.y() - (edge == Edge.BOTTOM ? FRAME_OVERLAP : 0);
        c.texture(HANDLE, x, y, (edge == Edge.RIGHT || edge == Edge.BOTTOM) ? HANDLE_SIZE : 0,
            vertical() ? 0 : HANDLE_SIZE, vertical() ? HANDLE_SIZE : r.width(), vertical() ? r.height() : HANDLE_SIZE,
            HANDLE_SIZE, HANDLE_SIZE, HANDLE_SIZE * 2, HANDLE_SIZE * 2);
    }

    private void paintRim(DesktopRenderContext<?, ?> context, DesktopWindowRegion rim, Runnable draw) {
        int dx = switch (edge) {
            case LEFT -> rim.x() - bounds.x();
            case RIGHT -> rim.x() + rim.width() - bounds.x() - bounds.width();
            default -> 0;
        };
        int dy = switch (edge) {
            case TOP -> rim.y() - bounds.y();
            case BOTTOM -> rim.y() + rim.height() - bounds.y() - bounds.height();
            default -> 0;
        };
        int origin = vertical() ? rim.y() : rim.x();
        int available = vertical() ? rim.height() : rim.width();
        int removed = length() - available;
        // Preserve the anchored end. Bring the opposite bevel up to the edge of the frame.
        int split = removed == 0 ? available : start() < 0 ? FRAME_OVERLAP : available - FRAME_OVERLAP;
        slice(context, rim, dx, dy, 0, split, origin - start(), draw);
        if (removed > 0) slice(context, rim, dx, dy, split, available - split, origin - start() - removed, draw);
    }

    private void slice(DesktopRenderContext<?, ?> c, DesktopWindowRegion r, int dx, int dy,
                       int offset, int size, int shift, Runnable draw) {
        int x = c.windowX() + r.x() - (edge == Edge.RIGHT ? FRAME_OVERLAP : 0);
        int y = c.windowY() + r.y() - (edge == Edge.BOTTOM ? FRAME_OVERLAP : 0);
        if (vertical()) c.withClip(x, y + offset, r.width() + FRAME_OVERLAP, size,
            () -> c.withTransform(dx, dy + shift, 1, draw));
        else c.withClip(x + offset, y, size, r.height() + FRAME_OVERLAP,
            () -> c.withTransform(dx + shift, dy, 1, draw));
    }
}
