package com.salts_inventory_update.compat.nativewindows;

import com.salts_inventory_update.api.client.desktop.*;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Keep each tool and all of its variant cells together. The player tray is
 * separate even in the compact Chisel Reborn layout, which puts input beside it. */
class CarvingWindow implements DesktopNativeTemplate<AbstractContainerMenu, Void> {
    private final String menu;

    CarvingWindow(String menu) { this.menu = menu; }

    @Override public DesktopNativeLayout nativeLayout(DesktopNativeContext<AbstractContainerMenu, Void> context) {
        var view = context.nativeView();
        var layout = DesktopNativeLayout.builder();
        if (menu.equals(CarvingControls.REBORN)) {
            var input = view.slots().get(0).bounds();
            var grid = DesktopNativeView.union(view.slots().subList(1, 61).stream()
                    .map(DesktopNativeView.Slot::bounds).toList()).orElseThrow();
            // A separate region also leaves out the second title below the well.
            boolean compact = input.y() > grid.y() + grid.height();
            var well = compact ? input : new DesktopWindowBounds(input.x() - 16, input.y() - 16, 50, 50);
            layout.keep("input", well, 0, compact ? (grid.height() - well.height()) / 2 : 0)
                    .keep("variants", grid, well.width() + 4, 0);
        } else if (menu.equals(CarvingControls.TEAM)) {
            layout.keep("tool", new DesktopWindowBounds(5, 4, view.imageBounds().width() - 10, 132), 0, 0);
        } else {
            // The recipe book and the upgrades straddle the native labels.
            layout.keep("machine", new DesktopWindowBounds(5, 5, 166, 109), 0, 0)
                    .hide(new DesktopWindowBounds(5, 5, 69, 12))
                    .hide(new DesktopWindowBounds(5, 103, 85, 11));
            for (var widget : view.widgets()) {
                if (!widget.visible() || widget.bounds().x() >= 0 || widget.bounds().width() < 60) continue;
                var b = widget.bounds();
                layout.exterior("picker", new DesktopWindowBounds(b.x() - 25, b.y() - 13, 147, 166), -147, 0);
                break;
            }
        }
        return NativeBatchLayouts.center(layout.build(), context.fontWidth(context.originalTitle()) + 72);
    }

    /** Chisel 3 uses a variant action for left clicks and shift bulk conversion.
     * Never issue ordinary pickup, swap or drag operations on those choices. */
    final int variantAt(DesktopInputContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (!(c instanceof DesktopNativeContext<?, ?> context)) return -1;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return -1;
        for (int i = 0; i < 54; i++) {
            var cell = context.nativeView().slots().get(i);
            if (cell.active() && DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y())) return i;
        }
        return -1;
    }

    @Override public DesktopSlotHit slotAt(DesktopSlotContext<AbstractContainerMenu, Void> c, double x, double y) {
        if (menu.equals(CarvingControls.AUTO) || !(c instanceof DesktopNativeContext<?, ?> context)) return null;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return null;
        int index = menu.equals(CarvingControls.TEAM) ? 54 : 0;
        var slot = c.model().getSlot(index);
        int pad = index == 54 ? 3 : slot.x == 24 ? 17 : 1;
        if (point.x() < slot.x - pad || point.x() >= slot.x + 16 + pad
                || point.y() < slot.y - pad || point.y() >= slot.y + 16 + pad) return null;
        return DesktopSlotHit.of(index, (int) Math.round(x - point.x()) + slot.x,
                (int) Math.round(y - point.y()) + slot.y);
    }
}
