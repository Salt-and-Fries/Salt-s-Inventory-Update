package com.salts_inventory_update.compat.thaumaturge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Only the filter frames have opaque wax underneath. The title can extend beyond the seal. */
@Pseudo
@Mixin(targets = "com.leclowndu93150.thaumaturge.client.screen.golem.SealScreen", remap = false)
abstract class ThaumSealWellsMixin {
    @WrapOperation(method = "renderBackgroundOverlay", at = @At(value = "INVOKE", ordinal = 1,
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"),
            require = 1)
    private void siu$keepWax(GuiGraphics graphics, ResourceLocation texture, int x, int y, float u, float v,
                             int w, int h, int tw, int th, Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, texture, x, y, u, v, w, h, tw, th);
    }
}
