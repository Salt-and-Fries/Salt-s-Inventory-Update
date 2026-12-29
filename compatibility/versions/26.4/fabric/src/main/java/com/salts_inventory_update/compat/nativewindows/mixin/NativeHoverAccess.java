package com.salts_inventory_update.compat.nativewindows.mixin;

import com.salts_inventory_update.api.client.gui.WidgetCoordinates;
import com.salts_inventory_update.compat.nativewindows.NativeHoverOverride;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class NativeHoverAccess implements NativeHoverOverride {
    @Unique private SlotWidget salts$forwardedSlot;

    @Override public Slot salts_inventory_compat$hoveredSlot() {
        return salts$forwardedSlot == null ? null : salts$forwardedSlot.slot();
    }

    @Override public void salts_inventory_compat$hoveredSlot(Slot slot) {
        salts$forwardedSlot = slot == null ? null : WidgetCoordinates.slot(slot);
    }

    @Inject(method = "getHoveredSlot", at = @At("HEAD"), cancellable = true)
    private void salts$forwardHover(CallbackInfoReturnable<SlotWidget> result) {
        if (salts$forwardedSlot != null) result.setReturnValue(salts$forwardedSlot);
    }
}
