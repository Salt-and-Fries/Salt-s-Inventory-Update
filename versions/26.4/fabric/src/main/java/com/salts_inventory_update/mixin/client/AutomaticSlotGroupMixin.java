package com.salts_inventory_update.mixin.client;

import com.salts_inventory_update.client.automatic.AutomaticNativeScope;
import com.salts_inventory_update.client.automatic.NativeSlotDecorations;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(SlotGroup.class)
public abstract class AutomaticSlotGroupMixin {
    @Redirect(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/components/inventory/SlotWidget;extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void salts$slot(SlotWidget widget, GuiGraphicsExtractor graphics) {
        var frame = AutomaticNativeScope.current();
        if (frame == null || (AutomaticNativeScope.capturingSlots(frame.screen())
                && NativeSlotDecorations.capture(frame.screen(), widget.slot()))) {
            widget.extractRenderState(graphics);
        } else {
            AutomaticNativeScope.renderSlot(frame.screen(), graphics, widget.slot());
        }
    }
}
