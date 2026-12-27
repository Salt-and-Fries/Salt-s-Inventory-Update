package com.salts_inventory_update.compat.neovitae.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeModal;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeView;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.api.client.desktop.DesktopWindowBounds;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.nativewindows.NativePointer;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/** The node treats a click as a sample, fluid, rule picker or erase depending
 * on the active tab. Only its original screen knows which payload to send. */
@Pseudo
@Mixin(targets = "com.breakinblocks.neovitae.client.screen.RoutingNodeScreen", remap = false)
abstract class VitaeRoutingMixin extends AbstractContainerScreen<AbstractContainerMenu>
        implements DesktopNativeWidgetInput, DesktopNativeSlotGeometry, DesktopNativeModal {
    @Shadow private int componentPickerSlot;
    @Shadow protected abstract int pickerLeft();
    @Shadow protected abstract int pickerTop();
    @Shadow protected abstract int pickerHeight();

    protected VitaeRoutingMixin(AbstractContainerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override public DesktopWindowBounds desktopNativeModalBounds() {
        if (componentPickerSlot < 0) return null;
        return new DesktopWindowBounds(pickerLeft() - leftPos - 1, pickerTop() - topPos - 1,
                192, pickerHeight() + 2);
    }

    @Override public List<DesktopNativeView.Widget> prepareDesktopPanels() {
        var bounds = desktopNativeModalBounds();
        return bounds == null ? List.of() : List.of(new DesktopNativeView.Widget(
                "vitae/components", "editor", Component.empty(), bounds, true, true));
    }

    @Override public DesktopWindowBounds desktopSlotBounds(int id, DesktopWindowBounds original) {
        return componentPickerSlot < 0 ? original : null;
    }

    @Override public int desktopSlotAt(double x, double y) {
        // Pointer actions go through desktopWidgetPressed first. A browser drop
        // must still resolve to a live virtual cell, never a slotless widget.
        if (componentPickerSlot >= 0) return -1;
        for (var slot : menu.slots) {
            if (x >= slot.x && x < slot.x + 16 && y >= slot.y && y < slot.y + 16
                    && slot.isActive() && DesktopMenuBindings.isVirtualSlot(menu, slot)) return slot.index;
        }
        return -1;
    }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        return siu$sample(context, x, y, button, 0, 0);
    }

    @Override public boolean desktopWidgetScrolled(DesktopNativeContext<?, ?> context, double x, double y,
                                                   double dx, double dy) {
        return siu$sample(context, x, y, -1, dx, dy);
    }

    @Unique
    private boolean siu$sample(DesktopNativeContext<?, ?> context, double x, double y, int button,
                               double dx, double dy) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null || context.model() != menu) return false;
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y()))
                continue;
            var previous = hoveredSlot;
            hoveredSlot = menu.getSlot(cell.menuSlotId());
            try {
                double sx = leftPos + point.x(), sy = topPos + point.y();
                if (button == -1) return NativePointer.scroll(this, sx, sy, dx, dy);
                if (button == InputConstants.MOUSE_BUTTON_LEFT || button == InputConstants.MOUSE_BUTTON_RIGHT)
                    NativePointer.click(this, sx, sy, button, false);
                return true;
            } finally {
                hoveredSlot = previous;
            }
        }
        // The node reads the last rendered hover before dispatching buttons.
        // A pointer can leave the sampled cell and click a tab in one frame.
        hoveredSlot = null;
        return false;
    }
}
