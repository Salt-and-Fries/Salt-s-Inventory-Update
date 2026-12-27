package com.salts_inventory_update.compat.enderio.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.enderio.enderio.client.content.filters.fluid.EnderFluidFilterScreen", remap = false)
abstract class FluidFilterLayerMixin {
    // The water has already been blended with the opaque slot. Retain that slot's coverage.
    @WrapOperation(method = "renderSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIFFIIII)V"),
            require = 1, allow = 1)
    private void siu$sample(GuiGraphics graphics, ResourceLocation atlas, int x, int y, int w, int h,
                            float u, float v, int uw, int vh, int width, int height, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, atlas, x, y, w, h, u, v, uw, vh, width, height);
    }
}
