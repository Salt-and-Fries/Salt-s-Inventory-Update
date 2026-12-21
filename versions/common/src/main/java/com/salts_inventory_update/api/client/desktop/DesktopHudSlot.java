package com.salts_inventory_update.api.client.desktop;

import java.util.Objects;

/**
 * One detached player HUD item. Transform maps its local 16x16 item origin to GUI coordinates.
 * The target is [-1,17) on each local axis. Hidden items are excluded from pointer hit testing.
 * This adapts Salt's overlays and interactions, not Minecraft's underlying HUD renderer.
 */
public record DesktopHudSlot(Kind kind, int index, DesktopTransform transform, boolean visible, boolean interactive) {
    public enum Kind { HOTBAR, OFFHAND, PLAYER_INVENTORY }

    public DesktopHudSlot {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(transform, "transform");
        int limit = switch (kind) { case HOTBAR -> 9; case OFFHAND -> 1; case PLAYER_INVENTORY -> 256; };
        if (index < 0 || index >= limit) {
            throw new IllegalArgumentException("Invalid HUD slot index");
        }
        // Native pose stacks use floats. Reject values that cannot be represented safely there.
        double scale = transform.scale();
        checkEdge(transform.screenX(-4));
        checkEdge(transform.screenX(32));
        checkEdge(transform.screenY(-4));
        checkEdge(transform.screenY(32));
        if ((float) scale == 0 || !Float.isFinite((float) scale)) {
            throw new IllegalArgumentException("HUD scale exceeds native pose range");
        }
    }

    private static void checkEdge(double edge) {
        if (Math.abs(edge) > Integer.MAX_VALUE / 2.0 || !Double.isFinite(edge)) {
            throw new IllegalArgumentException("HUD transform exceeds GUI coordinate range");
        }
    }

    public boolean contains(double screenX, double screenY) {
        double x = transform.localX(screenX), y = transform.localY(screenY);
        return visible && interactive && x >= -1 && x < 17 && y >= -1 && y < 17;
    }

    public DesktopHudSlot withTransform(DesktopTransform next) {
        return new DesktopHudSlot(kind, index, next, visible, interactive);
    }

    public DesktopHudSlot withVisibility(boolean next) {
        return new DesktopHudSlot(kind, index, transform, next, interactive);
    }

    public DesktopHudSlot withInteraction(boolean next) {
        return new DesktopHudSlot(kind, index, transform, visible, next);
    }

    /** Composes a screen-space transform after this slot's local transform. */
    public DesktopHudSlot transformed(DesktopTransform outer) {
        return withTransform(new DesktopTransform(outer.screenX(transform.x()), outer.screenY(transform.y()),
            outer.scale() * transform.scale()));
    }
}
