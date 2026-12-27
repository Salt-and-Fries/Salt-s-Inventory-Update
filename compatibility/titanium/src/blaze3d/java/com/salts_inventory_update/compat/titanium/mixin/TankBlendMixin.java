package com.salts_inventory_update.compat.titanium.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.compat.nativewindows.LegacyFluidLayer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/** The fluid is already blended against the opaque machine panel. Keep its
 * coverage through the desktop composite, leaving the later scale untouched. */
@Pseudo
@Mixin(targets = "com.hrznstudio.titanium.client.screen.addon.TankScreenAddon", remap = false)
abstract class TankBlendMixin {
    @WrapOperation(method = "drawBackgroundLayer", at = {
        @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V"),
        @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;m_280159_(IIIIILnet/minecraft/client/renderer/texture/TextureAtlasSprite;)V")
    })
    private void siu$fluid(GuiGraphics graphics, int x, int y, int z, int width, int height, TextureAtlasSprite sprite,
                            Operation<Void> draw) {
        LegacyFluidLayer.blended(true, draw, graphics, x, y, z, width, height, sprite);
    }
}

