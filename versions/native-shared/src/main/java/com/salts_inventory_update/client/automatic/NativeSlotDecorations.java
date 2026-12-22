package com.salts_inventory_update.client.automatic;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import net.minecraft.world.inventory.Slot;

/** A captured empty slot must not be painted over by the ordinary placeholder. */
public final class NativeSlotDecorations {
    private NativeSlotDecorations() {}

    public static boolean capture(Object screen, Slot slot) {
        return screen instanceof DesktopNativeSlotDecorations decorations
            && accepts(decorations, slot.index, slot.hasItem());
    }

    public static boolean captured(Object state, Slot slot) {
        return state instanceof AutomaticNativeWindow.State owner && capture(owner.screen, slot);
    }

    static boolean accepts(DesktopNativeSlotDecorations screen, int index, boolean occupied) {
        return !occupied && screen.desktopDecorateEmptySlot(index);
    }
}
