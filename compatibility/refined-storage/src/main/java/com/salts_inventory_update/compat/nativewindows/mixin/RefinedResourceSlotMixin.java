package com.salts_inventory_update.compat.nativewindows.mixin;

import com.refinedmods.refinedstorage.common.api.autocrafting.PatternOutputRenderingScreen;
import com.refinedmods.refinedstorage.common.api.autocrafting.PatternProviderItem;
import com.refinedmods.refinedstorage.common.autocrafting.PatternRendering;
import com.refinedmods.refinedstorage.common.support.AbstractBaseScreen;
import com.refinedmods.refinedstorage.common.support.containermenu.AbstractResourceContainerMenu;
import com.refinedmods.refinedstorage.common.support.containermenu.ResourceSlot;
import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRegion;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import com.salts_inventory_update.compat.refined.RefinedClient;
import com.salts_inventory_update.compat.refined.RefinedStepSlots;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/** Ghost filters are real menu slots but use the publisher's resource protocol.
 * Resolve the current pointer rather than relying on the last rendered hover. */
@Pseudo
@Mixin(targets = "com.refinedmods.refinedstorage.common.support.AbstractBaseScreen", remap = false)
abstract class RefinedResourceSlotMixin implements DesktopNativeWidgetInput, DesktopNativeSlotDecorations {
    @Shadow protected abstract boolean canInteractWithResourceSlot(ResourceSlot slot, double x, double y);
    @Shadow private boolean tryOpenResourceAmountScreen(ResourceSlot slot) { throw new AssertionError(); }

    @Override public boolean desktopDecorateEmptySlot(int index) { return false; }

    // PatternRendering normally asks Minecraft.screen whether to show the
    // output. Here the owner is the specific grid or machine on the desktop.
    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int index, int x, int y) {
        if (!((Object) this instanceof PatternOutputRenderingScreen owner)) return false;
        var slot = context.menuSlot(index);
        if (slot == null) return false;
        var stack = slot.getItem();
        if (!(stack.getItem() instanceof PatternProviderItem) || !owner.canDisplayOutput(stack)) return false;
        var output = PatternRendering.getOutput(stack).orElse(null);
        if (output == null || output.isEmpty()) return false;
        context.item(output.getCount() == 1 ? output : output.copyWithCount(1), x, y, index);
        if (getClass().getName().startsWith("com.ultramega.stepcrafter.common.")) {
            RefinedStepSlots.overlay(context, slot, x, y);
        }
        return true;
    }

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
            if (step) return RefinedStepSlots.press(screen, cell.menuSlotId(), button);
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
