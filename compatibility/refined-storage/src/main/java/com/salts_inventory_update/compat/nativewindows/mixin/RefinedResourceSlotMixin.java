package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.support.AbstractBaseScreen;
import com.refinedmods.refinedstorage.common.support.containermenu.AbstractResourceContainerMenu;
import com.refinedmods.refinedstorage.common.support.containermenu.ResourceSlot;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.compat.refined.RefinedClient;
import com.salts_inventory_update.compat.refined.RefinedStepInput;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Ghost filters are real menu slots but use the publisher's resource protocol.
 * Resolve the current pointer rather than relying on the last rendered hover. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.AbstractBaseScreen", remap = false)
abstract class RefinedResourceSlotMixin implements DesktopNativeWidgetInput {
    @Shadow protected abstract boolean canInteractWithResourceSlot(ResourceSlot slot, double x, double y);
    @Shadow private boolean tryOpenResourceAmountScreen(ResourceSlot slot) { throw new AssertionError(); }

    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var screen = (AbstractBaseScreen<?>) (Object) this;
        var menu = screen.getMenu();
        boolean step = menu.getClass().getName().startsWith("com.ultramega.stepcrafter.common.");
        if (!step && !(menu instanceof AbstractResourceContainerMenu)) return false;
        if (button == 0 && RefinedClient.editor(menu) && RefinedClient.back(context, x, y)) {
            screen.onClose();
            return true;
        }
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        for (var widget : context.nativeView().widgets())
            if (widget.visible() && widget.active()
                    && DesktopNativeRegion.contains(widget.bounds(), point.x(), point.y())) return false;
        for (var cell : context.nativeView().slots()) {
            if (cell.player() || !cell.active() || !DesktopNativeRegion.contains(cell.bounds(), point.x(), point.y()))
                continue;
            if (step) return RefinedStepInput.press(screen, cell.menuSlotId(), button);
            if (!(menu.getSlot(cell.menuSlotId()) instanceof ResourceSlot slot) || slot.supportsItemSlotInteractions())
                return false;
            if (!slot.isDisabled() && canInteractWithResourceSlot(slot,
                    screen.getLeftPos() + point.x(), screen.getTopPos() + point.y())
                    && !tryOpenResourceAmountScreen(slot)) {
                ((AbstractResourceContainerMenu) menu).sendResourceSlotChange(cell.menuSlotId(), button == 1);
            }
            return true;
        }
        return false;
    }
}
