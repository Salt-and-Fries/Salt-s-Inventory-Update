package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import net.minecraft.world.inventory.Slot;

/** Native artwork is scoped to the screen that owns this window and its slots. */
public final class NativeSlotDecorations {
    private NativeSlotDecorations() {}

    public static boolean capture(Object screen, Slot slot) {
        return screen instanceof DesktopNativeSlotDecorations decorations
            && accepts(decorations, slot.index, slot.hasItem());
    }

    public static boolean captured(Object state, Slot slot) {
        return state instanceof AutomaticNativeWindow.State owner && capture(owner.screen, slot);
    }

    public static boolean renderOccupied(Object state, DesktopRenderContext<?, ?> context, int index, int x, int y) {
        return state instanceof AutomaticNativeWindow.State owner && paint(owner.screen, context, index, x, y);
    }

    static boolean paint(Object screen, DesktopRenderContext<?, ?> context, int index, int x, int y) {
        return screen instanceof DesktopNativeSlotDecorations decorations
                && decorations.desktopRenderOccupiedSlot(context, index, x, y);
    }

    static boolean accepts(DesktopNativeSlotDecorations screen, int index, boolean occupied) {
        return !occupied && screen.desktopDecorateEmptySlot(index);
    }
}
