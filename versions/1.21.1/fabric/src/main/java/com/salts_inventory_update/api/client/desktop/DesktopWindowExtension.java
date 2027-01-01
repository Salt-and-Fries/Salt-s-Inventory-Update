package com.salts_inventory_update.api.client.desktop;

import java.util.Objects;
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

    public DesktopWindowRegion visibleRegion(DesktopWindowContext<?, ?> context) {
        if (!retracted(context))
            return DesktopWindowRegion.visualAndInteractive(bounds.x(), bounds.y(), bounds.width(), bounds.height());
        int w = context.windowWidth(), h = context.windowHeight();
        int x = Math.max(0, bounds.x()), y = Math.max(0, bounds.y());
        int width = Math.max(0, Math.min(w, bounds.x() + bounds.width()) - x);
        int height = Math.max(0, Math.min(h, bounds.y() + bounds.height()) - y);
        int dx = Math.min(PEEK, bounds.width()), dy = Math.min(PEEK, bounds.height());
        return switch (edge) {
            case LEFT -> DesktopWindowRegion.visualAndInteractive(-dx, y, dx, height);
            case RIGHT -> DesktopWindowRegion.visualAndInteractive(w, y, dx, height);
            case TOP -> DesktopWindowRegion.visualAndInteractive(x, -dy, width, dy);
            case BOTTOM -> DesktopWindowRegion.visualAndInteractive(x, h, width, dy);
        };
    }

    /**
     * Draw behind the owning frame at the original absolute widget coordinates.
     * Only the outer rim owns hover. The frame's alpha masks the inner overlap.
     */
    public void render(DesktopRenderContext<?, ?> context, Runnable draw) {
        if (!retracted(context)) {
            draw.run();
            return;
        }
        var rim = visibleRegion(context);
        if (rim.width() == 0 || rim.height() == 0) return;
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
        int overlapX = edge == Edge.LEFT || edge == Edge.RIGHT ? Math.min(FRAME_OVERLAP, context.windowWidth()) : 0;
        int overlapY = edge == Edge.TOP || edge == Edge.BOTTOM ? Math.min(FRAME_OVERLAP, context.windowHeight()) : 0;
        context.withClip(context.windowX() + rim.x() - (edge == Edge.RIGHT ? overlapX : 0),
            context.windowY() + rim.y() - (edge == Edge.BOTTOM ? overlapY : 0),
            rim.width() + overlapX, rim.height() + overlapY,
            () -> context.withTransform(dx, dy, 1, draw));
    }
}
