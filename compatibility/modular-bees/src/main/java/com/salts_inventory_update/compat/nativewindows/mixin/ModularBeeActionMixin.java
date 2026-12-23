package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.api.desktop.DesktopMenuBindings;
import com.salts_inventory_update.compat.nativewindows.ModularBeeWindow;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.glodblock.github.modularbees.client.gui.MBBaseGui", remap = false)
abstract class ModularBeeActionMixin implements DesktopNativeWidgetInput {
    // Ordinary slot clicks are handled by the desktop before MBBaseGui.slotClicked.
    // Preserve the publisher's special display_slot_click for filter cells only.
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        var screen = (AbstractContainerScreen<?>) (Object) this;
        var menu = screen.getMenu();
        for (var slot : menu.slots) {
            if (point.x() < slot.x - 1 || point.x() >= slot.x + 17
                    || point.y() < slot.y - 1 || point.y() >= slot.y + 17
                    || !slot.isActive() || !DesktopMenuBindings.isVirtualSlot(menu, slot)) continue;
            if (button == 0 || button == 1)
                ModularBeeWindow.send(screen, "display_slot_click", new Object[]{slot.index});
            return true;
        }
        return false;
    }

    @Inject(method = "sendAction", at = @At("HEAD"), cancellable = true, remap = false)
    private void siu$filter(String action, Object[] args, CallbackInfo ci) {
        if (ModularBeeWindow.send((AbstractContainerScreen<?>) (Object) this, action, args)) ci.cancel();
    }
}
