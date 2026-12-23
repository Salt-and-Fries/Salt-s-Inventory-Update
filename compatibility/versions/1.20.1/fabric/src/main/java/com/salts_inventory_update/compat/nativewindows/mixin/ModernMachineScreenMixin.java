package com.salts_inventory_update.compat.nativewindows.mixin;
import com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationClient;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import com.salts_inventory_update.api.client.desktop.DesktopNativeSlotDecorations;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="aztech.modern_industrialization.machines.gui.MachineScreen",remap=false)
public abstract class ModernMachineScreenMixin implements DesktopNativeSlotDecorations {
    // These cells have no vanilla item stack while displaying a real fluid,
    // or an input lock. Keep the machine's own renderSlot pass.
    @Override public boolean desktopDecorateEmptySlot(int index) {
        var menu = ((AbstractContainerScreen<?>)(Object)this).getMenu();
        String type = menu.getSlot(index).getClass().getName();
        return type.endsWith("$ConfigurableFluidSlot") || type.endsWith("$ConfigurableItemSlot");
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
        if(ModernIndustrializationClient.hosted(screen.getMenu()))ModernIndustrializationClient.prepare(screen.getMenu());
    }
}
