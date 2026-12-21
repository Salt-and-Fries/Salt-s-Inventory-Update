package com.salts_inventory_update.api.client.desktop;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Immutable detached HUD geometry: all nine hotbar slots and one offhand slot, each exactly once,
 * plus optional physical player-inventory equipment cells.
 * List order is paint order; pointer lookup traverses it in reverse. Hide slots instead of removing them.
 * Window-hosted hotbars and character slots do not use this layout.
 */
public record DesktopHudLayout(List<DesktopHudSlot> slots) {
    // Only the immutable vanilla geometry is reusable. Providers can move each slot every frame.
    private record Standard(int width, int height, int gap, DesktopHudLayout layout) { }
    private static volatile Standard lastStandard;

    public DesktopHudLayout {
        slots = List.copyOf(slots);
        int hotbar = 0;
        boolean offhand = false;
        BitSet equipment = null;
        for (DesktopHudSlot slot : slots) {
            switch (slot.kind()) {
                case HOTBAR -> {
                    int bit = 1 << slot.index();
                    if ((hotbar & bit) != 0) throw new IllegalArgumentException("Duplicate HUD slot");
                    hotbar |= bit;
                }
                case OFFHAND -> {
                    if (offhand) throw new IllegalArgumentException("Duplicate HUD slot");
                    offhand = true;
                }
                case PLAYER_INVENTORY -> {
                    if (equipment == null) equipment = new BitSet();
                    if (equipment.get(slot.index())) throw new IllegalArgumentException("Duplicate HUD slot");
                    equipment.set(slot.index());
                }
            }
        }
        if (!offhand) throw new IllegalArgumentException("A HUD layout requires offhand");
        if (hotbar != (1 << 9) - 1) throw new IllegalArgumentException("A HUD layout requires every hotbar slot");
    }

    /** The existing vanilla-spaced item origins; offhandGap is the gap between 18-unit slot targets. */
    public static DesktopHudLayout standard(int width, int height, int offhandGap) {
        if (width < 0 || height < 0 || offhandGap < 0) throw new IllegalArgumentException("Invalid HUD dimensions");
        Standard cached = lastStandard;
        if (cached != null && cached.width == width && cached.height == height && cached.gap == offhandGap) {
            return cached.layout;
        }
        var slots = new ArrayList<DesktopHudSlot>(10);
        int firstX = width / 2 - 88, y = height - 19;
        slots.add(new DesktopHudSlot(DesktopHudSlot.Kind.OFFHAND, 0,
            new DesktopTransform(firstX - 18.0 - offhandGap, y, 1), true, true));
        for (int index = 0; index < 9; index++) slots.add(new DesktopHudSlot(DesktopHudSlot.Kind.HOTBAR, index,
            new DesktopTransform(firstX + index * 20, y, 1), true, true));
        DesktopHudLayout layout = new DesktopHudLayout(slots);
        lastStandard = new Standard(width, height, offhandGap, layout);
        return layout;
    }

    public DesktopHudLayout mapSlots(UnaryOperator<DesktopHudSlot> mapper) {
        Objects.requireNonNull(mapper, "mapper");
        var mapped = new ArrayList<DesktopHudSlot>(slots.size());
        for (var slot : slots) mapped.add(mapper.apply(slot));
        return new DesktopHudLayout(mapped);
    }

    /** Transforms every slot around the screen origin. Use mapSlots for independent placement/scale. */
    public DesktopHudLayout transformed(DesktopTransform transform) {
        Objects.requireNonNull(transform, "transform");
        return mapSlots(slot -> slot.transformed(transform));
    }

    public DesktopHudLayout translated(double x, double y) { return transformed(new DesktopTransform(x, y, 1)); }
}
