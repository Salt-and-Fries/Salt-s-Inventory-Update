package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** MI blits an opaque slot first, then draws its fluid sprite directly into that well. */
@Pseudo
@Mixin(targets = {
        "aztech.modern_industrialization.pipes.fluid.FluidPipeScreen$NetworkFluidButton",
        "aztech.modern_industrialization.client.pipes.fluid.FluidPipeScreen$NetworkFluidButton",
        "aztech.modern_industrialization.machines.gui.MachineScreen",
        "aztech.modern_industrialization.client.machines.gui.MachineScreen",
        "aztech.modern_industrialization.machines.guicomponents.NuclearReactorGuiClient$Renderer",
        "aztech.modern_industrialization.client.machines.guicomponents.NuclearReactorGuiClient$Renderer"
}, remap = false)
abstract class ModernFluidWellMixin {
    @WrapOperation(method = {"renderWidget", "method_48579", "renderSlot", "renderFluidSlots", "renderBackground"},
            require = 1, allow = 1, at = {
            @At(value = "INVOKE", target = "Laztech/modern_industrialization/util/RenderHelper;drawFluidInGui"),
            @At(value = "INVOKE", target = "Laztech/modern_industrialization/client/util/RenderHelper;drawFluidInGui")
    })
    private void siu$fluidWell(@Coerce Object graphics, @Coerce Object fluid, int x, int y, Operation<Void> draw) {
        LegacyFluidLayer.cutout(draw, graphics, fluid, x, y);
    }
}
