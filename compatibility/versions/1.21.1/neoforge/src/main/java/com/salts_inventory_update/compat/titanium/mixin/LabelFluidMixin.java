package com.salts_inventory_update.compat.titanium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** Transfer Labels blits directly onto its opaque filter square before drawing the count. */
@Pseudo
@Mixin(targets = "com.buuz135.transfer_labels.gui.filter.FluidFilterScreenAddon", remap = false)
abstract class LabelFluidMixin {
    @WrapOperation(method = "drawBackgroundLayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"))
    private void siu$sample(GuiGraphics graphics, int x, int y, int z, int width, int height, TextureAtlasSprite sprite,
                            Operation<Void> draw) {
        LegacyFluidLayer.cutout(draw, graphics, x, y, z, width, height, sprite);
    }
}
