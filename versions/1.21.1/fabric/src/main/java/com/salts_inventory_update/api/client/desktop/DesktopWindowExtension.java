package com.salts_inventory_update.api.client.desktop;

import java.util.Objects;

/**
 * A single exterior part in window-local GUI pixels. Keep the full bounds for placement.
 * Use {@link #visibleRegion} for pointer ownership and {@link #render} for the same
 * portion of the original artwork. A retracted rim reveals the owner on hover and
 * is never a live slot. Pass false for a part that must remain usable at all times.
 */
public record DesktopWindowExtension(Edge edge, DesktopWindowBounds bounds, boolean canRetract) {
    public static final int PEEK = 4;
    public enum Edge { LEFT, RIGHT, TOP, BOTTOM }

    public DesktopWindowExtension {
        Objects.requireNonNull(edge);
        Objects.requireNonNull(bounds);
    }

    public boolean retracted(DesktopWindowContext<?, ?> context) {
        return canRetract && context.extensionsRetracted();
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

    /** Draw once using the original absolute coordinates, with no change to the native widget. */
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
        context.withClip(context.windowX() + rim.x(), context.windowY() + rim.y(), rim.width(), rim.height(),
            () -> context.withTransform(dx, dy, 1, draw));
    }
}
