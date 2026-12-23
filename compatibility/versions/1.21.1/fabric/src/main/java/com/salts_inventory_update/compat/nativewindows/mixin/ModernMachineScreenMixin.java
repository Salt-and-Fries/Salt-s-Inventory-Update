package com.salts_inventory_update.compat.nativewindows.mixin;
import com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationClient;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import net.minecraft.client.gui.GuiGraphics;
import com.salts_inventory_update.api.client.desktop.DesktopRenderContext;
import net.minecraft.world.inventory.Slot;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="aztech.modern_industrialization.client.machines.gui.MachineScreen",remap=false)
public abstract class ModernMachineScreenMixin implements DesktopNativeSlotDecorations {
    // These cells have no vanilla item stack while displaying a real fluid,
    // an input lock or an AE2 channel. Keep the machine's own renderSlot pass.
    @Override public boolean desktopDecorateEmptySlot(int index) {
        var menu = ((AbstractContainerScreen<?>)(Object)this).getMenu();
        String type = menu.getSlot(index).getClass().getName();
        return type.endsWith("$ConfigurableFluidSlot") || type.endsWith("$ConfigurableItemSlot")
                || type.endsWith(".MEHatchConfigSlot");
    }

    @Unique private boolean siu$meHatch;
    @Shadow(remap=false) protected abstract void renderSlot(GuiGraphics graphics, Slot slot);

    @Override public boolean desktopRenderOccupiedSlot(DesktopRenderContext<?, ?> context, int index, int x, int y) {
        if (!siu$meHatch) return false;
        var slot = context.menuSlot(index);
        if (slot == null || !slot.getClass().getName().endsWith("$ConfigurableItemSlot")) return false;
        // The ME stock cell uses AE2 amount formatting and a channel lock frame.
        GuiGraphics graphics = context.nativeGraphics();
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(x - slot.x, y - slot.y, 0);
            renderSlot(graphics, slot);
            return true;
        } finally {
            graphics.pose().popPose();
        }
    }

    @Inject(method={"renderLabels","method_2388","m_280003_"},at=@At("HEAD"),cancellable=true,require=0,remap=false)
    private void salts$labels(GuiGraphics graphics,int x,int y,CallbackInfo ci){
        // Newer MI overrides the base label renderer. Suppress only that
        // duplicate title/Inventory text, keeping component artwork intact.
        if(DesktopNativeRenderTarget.current().isPresent())ci.cancel();
    }
    @Inject(method={"init","method_25426","m_7856_"},at=@At("RETURN"),require=0,remap=false)
    private void salts$controlRow(CallbackInfo ci){
        var screen=(AbstractContainerScreen<?>)(Object)this;
        siu$meHatch = screen.getMenu().slots.stream().anyMatch(slot -> slot.getClass().getName().endsWith(".MEHatchConfigSlot"));
        if(ModernIndustrializationClient.hosted(screen.getMenu()))ModernIndustrializationClient.prepare(screen.getMenu());
    }
}
