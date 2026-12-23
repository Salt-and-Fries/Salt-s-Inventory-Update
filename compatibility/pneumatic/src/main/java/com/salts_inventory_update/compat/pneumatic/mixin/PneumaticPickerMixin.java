package com.salts_inventory_update.compat.pneumatic.mixin;

import com.salts_inventory_update.api.client.desktop.DesktopNativeContext;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotGeometry;
import com.salts_inventory_update.api.client.desktop.DesktopNativeWidgetInput;
import com.salts_inventory_update.compat.pneumatic.PneumaticPickers;
import me.desht.pneumaticcraft.client.gui.semiblock.AbstractLogisticsScreen;
import me.desht.pneumaticcraft.client.gui.widget.WidgetFluidStack;
import me.desht.pneumaticcraft.common.inventory.slot.PhantomSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.desht.pneumaticcraft.client.gui.semiblock.AbstractLogisticsScreen", remap = false)
abstract class PneumaticPickerMixin implements DesktopNativeWidgetInput {
    // Real carried stacks stay in the desktop click lane, even when the
    // publisher's local copy of the cursor is empty.
    @Override public boolean desktopWidgetPressed(DesktopNativeContext<?, ?> context, double x, double y, int button) {
        if ((button != 0 && button != 1) || !context.carriedStack().isEmpty()) return false;
        var point = context.nativeSourceAt(x, y).orElse(null);
        if (point == null) return false;
        var screen = (AbstractLogisticsScreen<?>) (Object) this;
        int index = ((DesktopNativeSlotGeometry) this).desktopSlotAt(point.x(), point.y());
        if (index < 0) return false;
        var slot = screen.getMenu().getSlot(index);
        if (!(slot instanceof PhantomSlot) || slot.hasItem()) return false;
        PneumaticPickers.items(screen, slot.getSlotIndex());
        return true;
    }

    // Also reached when scrolling over an empty filter, and by the full native view.
    @Inject(method = {"slotClicked", "m_6597_"}, at = @At("HEAD"), cancellable = true)
    private void siu$itemSearch(Slot slot, int index, int button, ClickType type, CallbackInfo ci) {
        var screen = (AbstractLogisticsScreen<?>) (Object) this;
        if (slot instanceof PhantomSlot && !slot.hasItem() && (button == 0 || button == 1)
                && screen.getMenu().getCarried().isEmpty() && PneumaticPickers.hosted(screen)) {
            PneumaticPickers.items(screen, slot.getSlotIndex());
            ci.cancel();
        }
    }

    // Only replace the branch that opens the picker. Existing fluid filters,
    // mouse-wheel adjustments and the native fluid-container path run as usual.
    @Inject(method = "fluidClicked", at = @At(value = "NEW",
            target = "me/desht/pneumaticcraft/client/gui/semiblock/LogisticsLiquidFilterScreen"), cancellable = true)
    private void siu$fluidSearch(WidgetFluidStack widget, int slot, CallbackInfo ci) {
        var screen = (AbstractLogisticsScreen<?>) (Object) this;
        if (PneumaticPickers.hosted(screen)) {
            PneumaticPickers.fluids(screen, slot);
            ci.cancel();
        }
    }
}
