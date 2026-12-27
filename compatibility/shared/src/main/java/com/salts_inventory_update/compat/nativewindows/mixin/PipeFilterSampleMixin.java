package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/** Pipez 1.20.1 and 1.21.1 expose one JEI sample widget outside the slot list. */
@Pseudo
@Mixin(targets = "de.maxhenkel.pipez.gui.FilterScreen", remap = false)
abstract class PipeFilterSampleMixin implements DesktopNativeSlotGeometry {
    @Override public DesktopWindowBounds desktopSlotBounds(int slot, DesktopWindowBounds original) { return original; }
    @Override public int desktopSlotAt(double x, double y) { return -1; }

    @Override public boolean desktopGhostWidget(DesktopWindowBounds bounds) {
        return bounds.x() == 8 && bounds.y() == 18 && bounds.width() == 16 && bounds.height() == 16;
    }
}
