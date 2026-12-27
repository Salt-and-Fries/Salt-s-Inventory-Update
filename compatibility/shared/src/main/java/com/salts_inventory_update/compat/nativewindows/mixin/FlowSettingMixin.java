package com.salts_inventory_update.compat.nativewindows.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.salts_inventory_update.api.client.desktop.DesktopNativeRenderTarget;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

/** Legacy icons are drawn on the opaque settings panel. The disabled arrow
 * contains partially transparent pixels along its border and inside the glyph. */
@Pseudo
@Mixin(targets = "dev.technici4n.moderndynamics.client.screen.CycleSettingButton", remap = false)
abstract class FlowSettingMixin {
    @WrapOperation(method = {"renderWidget", "method_48579"}, require = 1, allow = 1, at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/class_332;method_25302(Lnet/minecraft/class_2960;IIIIII)V")
    })
    private void siu$paintIcon(@Coerce Object graphics, @Coerce Object atlas, int x, int y, int u, int v,
                               int width, int height, Operation<Void> draw) {
        if (DesktopNativeRenderTarget.current().isEmpty()) {
            draw.call(graphics, atlas, x, y, u, v, width, height);
            return;
        }
        // Both publishers set defaultBlendFunc immediately before this blit.
        // Keep its RGB blend but retain the panel alpha during the single draw.
        GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ZERO, GL11.GL_ONE);
        try {
            draw.call(graphics, atlas, x, y, u, v, width, height);
        } finally {
            GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        }
    }
}
