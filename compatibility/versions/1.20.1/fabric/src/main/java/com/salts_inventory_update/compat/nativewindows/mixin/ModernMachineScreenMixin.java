package com.salts_inventory_update.compat.nativewindows.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import com.salts_inventory_update.compat.modernindustrialization.ModernIndustrializationClient;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="aztech.modern_industrialization.machines.gui.MachineScreen",remap=false)
public abstract class ModernMachineScreenMixin {
    // MI 1.8.6 draws configurable fluids with blending enabled over the slot icon.
    // Preserve that tint as well as the opaque background for the desktop composite.
    @WrapOperation(method = "renderFluidSlots", at = @At(value = "INVOKE",
            target = "Laztech/modern_industrialization/util/RenderHelper;drawFluidInGui"), require = 1, allow = 1)
    private void siu$fluidWell(GuiGraphics graphics, @Coerce Object fluid, int x, int y, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, fluid, x, y);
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
